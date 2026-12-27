/**
 * @File Name		: AgentAuthServiceImpl.java
 * @Package   	: com.fanglin.agent.service.impl
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具登录授权与网关准入
 */

package com.fanglin.agent.service.impl;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.agent.dao.AgentLoginDao;
import com.fanglin.agent.po.AgentLoginPO;
import com.fanglin.agent.service.AgentAuthService;
import com.fanglin.agent.utils.AgentOperation;
import com.fanglin.agent.utils.AgentTextUtil;
import com.fanglin.agent.vo.AgentCommandVO;
import com.fanglin.agent.vo.AgentLoginVO;
import com.fanglin.agent.vo.AgentSessionVO;
import com.fanglin.core.interceptor.AuthResolver;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.IpRateLimiter;
import com.fanglin.core.security.Sha256Helper;
import com.fanglin.core.vo.Authentication;
import com.fanglin.factory.dao.AuthTokenDao;
import com.fanglin.factory.po.AuthTokenPO;
import com.fanglin.log.context.ActionLogContext;
import com.fanglin.personel.dao.UserCompanyDao;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.dao.UserRoleDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.personel.po.UserRolePO;
import com.fanglin.system.dao.CompanyDao;
import com.fanglin.system.dao.OperationDao;
import com.fanglin.system.dao.RoleOperationDao;
import com.fanglin.system.dao.SystemConfigDao;
import com.fanglin.system.po.CompanyPO;
import com.fanglin.system.po.OperationPO;
import com.fanglin.system.po.RolePO;
import com.fanglin.system.po.SystemConfigPO;
import com.fanglin.system.vo.OperationVO;
import com.fanglin.utils.DateUtil;

@Service("agentAuthService")
@Transactional(readOnly = true)
public class AgentAuthServiceImpl implements AgentAuthService {

	private static final Logger logger = LoggerFactory.getLogger(AgentAuthServiceImpl.class);

	/** 总开关: communion.systemconfig(company=0), 缺行或非 true 均视为关闭, 改库即生效 */
	private static final String CONFIG_ENABLED_STR = "agentGatewayEnabled";

	/** 登录申请有效期 5min */
	private static final long LOGIN_MILLIS = 5 * 60 * 1000L;

	/** 令牌硬顶 12h */
	private static final long HARD_MILLIS = 12 * 60 * 60 * 1000L;

	/** 令牌闲置 2h 失效 */
	private static final long SLIDE_MILLIS = 2 * 60 * 60 * 1000L;

	/** lastActive 续期节流: ≥60s 才写库 */
	private static final long RENEW_THROTTLE_MILLIS = 60 * 1000L;

	/** 授权码字符集: 去除易混淆的 0/O/1/I/L */
	private static final String CODE_CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";

	private static final int CODE_LENGTH = 8;

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	/** 每人每分钟 60 次(单实例口径) */
	private static final IpRateLimiter CALL_LIMITER = new IpRateLimiter(60, 60 * 1000L);

	/** 同 IP 每分钟申请 30 次(办公网共用出口, 不宜过低) */
	private static final IpRateLimiter ADD_LIMITER = new IpRateLimiter(30, 60 * 1000L);

	/** 同一申请每分钟轮询 40 次 */
	private static final IpRateLimiter POLL_LIMITER = new IpRateLimiter(40, 60 * 1000L);

	/** 每人 10 分钟确认/拒绝 10 次 */
	private static final IpRateLimiter CODE_LIMITER = new IpRateLimiter(10, 10 * 60 * 1000L);

	@Autowired
	private AgentLoginDao agentLoginDao;

	@Autowired
	private AuthTokenDao authTokenDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private UserRoleDao userRoleDao;

	@Autowired
	private UserCompanyDao userCompanyDao;

	@Autowired
	private OperationDao operationDao;

	@Autowired
	private RoleOperationDao roleOperationDao;

	@Autowired
	private SystemConfigDao systemConfigDao;

	@Autowired
	private CompanyDao companyDao;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Authentication checkAgent(String token, OperationVO operationVO) throws Exception {

		checkEnabled();

		AuthTokenPO authTokenPO = queryToken(token);

		if (authTokenPO == null) {
			throw new FLException(110005, "登陆超时");
		}

		UserPO userPO = userDao.queryUserByUserId(authTokenPO.getUid());

		// 每次调用都重新核对账号与公司, 离职/禁用/换公司关系后立即失效
		if (!isUserValid(userPO) || !isCompanyValid(userPO, authTokenPO.getCompanyId())) {
			throw new FLException(110005, "登陆超时");
		}

		ActionLogContext.bindUser(userPO);

		if (CALL_LIMITER.hit(userPO.getUserId())) {
			throw new FLException(110055, "AI工具调用过于频繁,请稍后再试");
		}

		if (AgentOperation.isCommand(operationVO.getOperation()) && !isOperationAllowed(userPO, operationVO.getOid(), authTokenPO.getCompanyId())) {
			logger.warn("agent operation denied userId={} company={} operation={}", userPO.getUserId(), authTokenPO.getCompanyId(), operationVO.getOperation());
			throw new FLException(110054, "无该AI命令权限,请联系管理员在角色权限中开通");
		}

		long now = System.currentTimeMillis();

		if (now - authTokenPO.getLastActive() >= RENEW_THROTTLE_MILLIS) {
			authTokenPO.setLastActive(now);
			authTokenDao.update(authTokenPO);
		}

		return new Authentication(userPO.getUserId(), userPO.getCurrentName(), userPO.getRole().getRid(), now, false, authTokenPO.getCompanyId(), userPO.getFreedom());
	}

	@Override
	public AgentSessionVO queryAgentSession(Authentication authentication) {

		UserPO userPO = userDao.queryUserByUserId(authentication.getUserId());
		CompanyPO companyPO = companyDao.get(authentication.getCompany());

		AgentSessionVO agentSessionVO = new AgentSessionVO();

		agentSessionVO.setUserId(userPO.getUserId());
		agentSessionVO.setUserName(userPO.getCurrentName());
		agentSessionVO.setCompanyName(companyPO == null ? null : companyPO.getName());

		List<AgentCommandVO> agentCommandVOs = new ArrayList<AgentCommandVO>();

		for (Map.Entry<String, String[]> entry : AgentOperation.getCommands().entrySet()) {

			OperationPO operationPO = operationDao.queryOperationByOperation(entry.getKey());

			AgentCommandVO agentCommandVO = new AgentCommandVO();

			agentCommandVO.setOperation(entry.getKey());
			agentCommandVO.setCommand(entry.getValue()[0]);
			agentCommandVO.setDescription(entry.getValue()[1]);
			agentCommandVO.setAllowed(operationPO != null && isOperationAllowed(userPO, operationPO.getOid(), authentication.getCompany()));

			agentCommandVOs.add(agentCommandVO);
		}

		agentSessionVO.setCommands(agentCommandVOs);

		return agentSessionVO;
	}

	@Override
	public AgentLoginVO queryAgentLoginForConfirm(AgentLoginVO agentLoginVO) {

		checkEnabled();

		AgentLoginPO agentLoginPO = queryAgentLoginForInit(agentLoginVO);

		AgentLoginVO result = new AgentLoginVO();

		result.setUserCode(agentLoginPO.getUserCode());
		result.setDeviceName(agentLoginPO.getDeviceName());
		result.setIp(agentLoginPO.getIp());
		result.setCreateTime(DateUtil.getDateToDateString(new Date(agentLoginPO.getCreateTime()), "yyyy-MM-dd HH:mm:ss"));

		return result;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public AgentLoginVO queryAgentLogin(AgentLoginVO agentLoginVO, String ip) throws Exception {

		checkEnabled();

		if (agentLoginVO == null || isEmpty(agentLoginVO.getDeviceSecret())) {
			throw new FLException(110053, "授权码无效或已过期");
		}

		String secretHash = Sha256Helper.sha256Hex(agentLoginVO.getDeviceSecret());

		if (POLL_LIMITER.hit(secretHash)) {
			throw new FLException(110055, "AI工具调用过于频繁,请稍后再试");
		}

		AgentLoginPO agentLoginPO = agentLoginDao.queryAgentLoginBySecretHash(secretHash);

		long now = System.currentTimeMillis();

		if (agentLoginPO == null || agentLoginPO.getExpireTime() <= now || agentLoginPO.getStatus() == AgentLoginPO.STATUS_FINISH_INT) {
			throw new FLException(110053, "授权码无效或已过期");
		}

		AgentLoginVO result = new AgentLoginVO();

		result.setStatus(agentLoginPO.getStatus());

		if (agentLoginPO.getStatus() != AgentLoginPO.STATUS_CONFIRM_INT) {
			return result;
		}

		// 条件更新保证只领取一次, 并发/多节点下只有一个请求能拿到令牌
		if (agentLoginDao.finishAgentLogin(agentLoginPO.getAlid(), now) != 1) {
			throw new FLException(110053, "授权码无效或已过期");
		}

		UserPO userPO = userDao.queryUserByUserId(agentLoginPO.getUserId());

		if (!isUserValid(userPO) || !isCompanyValid(userPO, agentLoginPO.getCompany())) {
			throw new FLException(110052, "该账号不能授权给AI工具");
		}

		byte[] random = new byte[32];
		SECURE_RANDOM.nextBytes(random);

		String token = TOKEN_PREFIX + Base64.encodeBase64URLSafeString(random);

		authTokenDao.save(new AuthTokenPO(Sha256Helper.sha256Hex(token), userPO.getUserId(), agentLoginPO.getCompany(), AuthTokenPO.CLIENT_AGENT_INT, cut(ip, 45), cut("agent:" + agentLoginPO.getDeviceName(), 64), now, now, now + HARD_MILLIS));

		logger.warn("agent token issued userId={} company={} device={} ip={}", userPO.getUserId(), agentLoginPO.getCompany(), agentLoginPO.getDeviceName(), ip);

		result.setStatus(AgentLoginPO.STATUS_FINISH_INT);
		result.setToken(token);
		result.setExpiresIn((int) (HARD_MILLIS / 1000));

		return result;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public AgentLoginVO addAgentLogin(AgentLoginVO agentLoginVO, String ip) throws Exception {

		checkEnabled();

		if (ADD_LIMITER.hit(ip)) {
			throw new FLException(110055, "AI工具调用过于频繁,请稍后再试");
		}

		long now = System.currentTimeMillis();

		agentLoginDao.deleteAgentLoginByExpireTime(now - LOGIN_MILLIS);

		byte[] random = new byte[32];
		SECURE_RANDOM.nextBytes(random);

		String deviceSecret = Base64.encodeBase64URLSafeString(random);
		String deviceName = agentLoginVO == null || isEmpty(agentLoginVO.getDeviceName()) ? "未命名设备" : AgentTextUtil.clean(agentLoginVO.getDeviceName());

		AgentLoginPO agentLoginPO = new AgentLoginPO();

		agentLoginPO.setUserCode(makeUserCode());
		agentLoginPO.setSecretHash(Sha256Helper.sha256Hex(deviceSecret));
		agentLoginPO.setDeviceName(cut(deviceName, 50));
		agentLoginPO.setIp(cut(ip, 45));
		agentLoginPO.setStatus(AgentLoginPO.STATUS_INIT_INT);
		agentLoginPO.setCreateTime(now);
		agentLoginPO.setExpireTime(now + LOGIN_MILLIS);

		agentLoginDao.save(agentLoginPO);

		AgentLoginVO result = new AgentLoginVO();

		result.setUserCode(agentLoginPO.getUserCode());
		result.setDeviceSecret(deviceSecret);
		result.setExpiresIn((int) (LOGIN_MILLIS / 1000));

		return result;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int confirmAgentLogin(AgentLoginVO agentLoginVO, String userId, String credential) throws Exception {

		checkEnabled();
		checkCodeLimit(userId);

		AuthTokenPO authTokenPO = querySelfToken(credential, userId);
		UserPO userPO = userDao.queryUserByUserId(userId);

		ActionLogContext.bindUser(userPO);

		if (authTokenPO == null || !isUserValid(userPO) || !isCompanyValid(userPO, authTokenPO.getCompanyId())) {
			logger.warn("agent login confirm denied userId={}", userId);
			throw new FLException(110052, "该账号不能授权给AI工具");
		}

		updateAgentLogin(agentLoginVO, AgentLoginPO.STATUS_CONFIRM_INT, userId, authTokenPO.getCompanyId());

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int rejectAgentLogin(AgentLoginVO agentLoginVO, String userId) {

		checkEnabled();
		checkCodeLimit(userId);

		ActionLogContext.bindUser(userDao.queryUserByUserId(userId));

		updateAgentLogin(agentLoginVO, AgentLoginPO.STATUS_REJECT_INT, userId, 0);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteAgentSession(String token) throws Exception {

		if (token == null || !token.startsWith(TOKEN_PREFIX)) {
			return 0;
		}

		return authTokenDao.revokeByTokenHash(Sha256Helper.sha256Hex(token), "agentLogout");
	}

	private void checkEnabled() {

		SystemConfigPO systemConfigPO = systemConfigDao.querySystemConfig(CONFIG_ENABLED_STR, 0);

		if (systemConfigPO == null || systemConfigPO.getValue() == null || !"true".equalsIgnoreCase(systemConfigPO.getValue().trim())) {
			throw new FLException(110056, "AI工具接入未开放");
		}
	}

	private void checkCodeLimit(String userId) {

		if (CODE_LIMITER.hit(userId)) {
			throw new FLException(110055, "AI工具调用过于频繁,请稍后再试");
		}
	}

	/**
	 * 令牌校验: 前缀 + 类型 + 吊销 + 硬顶 + 闲置; 不做本地缓存, 吊销即时生效
	 */
	private AuthTokenPO queryToken(String token) throws Exception {

		if (token == null || !token.startsWith(TOKEN_PREFIX)) {
			return null;
		}

		AuthTokenPO authTokenPO = authTokenDao.queryByTokenHash(Sha256Helper.sha256Hex(token));

		long now = System.currentTimeMillis();

		if (authTokenPO == null || authTokenPO.getClientType() != AuthTokenPO.CLIENT_AGENT_INT || authTokenPO.getRevokeFlag() == 1) {
			return null;
		}

		if (now > authTokenPO.getExpireTime() || now - authTokenPO.getLastActive() > SLIDE_MILLIS) {
			return null;
		}

		return authTokenPO;
	}

	/**
	 * 授权人凭证: 必须是本人登录得到的 T1- 会话; 集成方令牌(含代用户出票)、服务代理令牌、受限令牌均不可授权
	 */
	private AuthTokenPO querySelfToken(String credential, String userId) throws Exception {

		if (credential == null || userId == null || !credential.startsWith(AuthResolver.TOKEN_PREFIX)) {
			return null;
		}

		AuthTokenPO authTokenPO = authTokenDao.queryByTokenHash(Sha256Helper.sha256Hex(credential.replaceAll("=+$", "")));

		if (authTokenPO == null || !userId.equals(authTokenPO.getUid()) || authTokenPO.getRevokeFlag() == 1 || System.currentTimeMillis() > authTokenPO.getExpireTime()) {
			return null;
		}

		if (!isEmpty(authTokenPO.getAppId()) || authTokenPO.getRestricted() != 0) {
			return null;
		}

		int clientType = authTokenPO.getClientType();

		return clientType == AuthTokenPO.CLIENT_PC_INT || clientType == AuthTokenPO.CLIENT_H5_INT || clientType == AuthTokenPO.CLIENT_MINI_INT ? authTokenPO : null;
	}

	/**
	 * 可使用 AI 工具的账号: 在职内部员工; 改密未完成、root、超级角色恒拒(与集成方代用户出票的特权保护同口径)
	 */
	private boolean isUserValid(UserPO userPO) {

		if (userPO == null || userPO.getStatus() != UserPO.STATUS_ONJOB_INT || userPO.getType() != UserPO.TYPE_USER_INT || userPO.getRole() == null) {
			return false;
		}

		return userPO.getPwdreset() != 1 && !UserPO.SUPER_USERID_STR.equals(userPO.getUserId()) && !RolePO.SUPER_NO_STR.equals(userPO.getRole().getNo());
	}

	private boolean isCompanyValid(UserPO userPO, int company) {
		return userPO.getCompany() == company || userCompanyDao.queryUserCompany(userPO.getUid(), company) != null;
	}

	/**
	 * 人-角-权-司: 用户的主角色与附加角色, 在当前公司(或全局 company=0)对该命令有授权行才放行。
	 * 与 OperationServiceImpl.checkOperation 的差异: 未登记接口不放行; 点名位(rollcall)不反转结果, 点名账号直接不放行
	 */
	private boolean isOperationAllowed(UserPO userPO, Integer oid, int company) {

		if (oid == null || (userPO.getFreedom() & UserPO.FREEDOM_ROLLCALL_INT) == UserPO.FREEDOM_ROLLCALL_INT) {
			return false;
		}

		List<Integer> rids = new ArrayList<Integer>(Arrays.asList(userPO.getRole().getRid()));

		for (UserRolePO userRolePO : userRoleDao.queryUserRole(userPO.getUid())) {
			rids.add(userRolePO.getRole().getRid());
		}

		return roleOperationDao.queryRoleOperation(rids, oid.intValue(), company) != null;
	}

	private AgentLoginPO queryAgentLoginForInit(AgentLoginVO agentLoginVO) {

		AgentLoginPO agentLoginPO = agentLoginVO == null || isEmpty(agentLoginVO.getUserCode()) ? null : agentLoginDao.queryAgentLoginByUserCode(formatUserCode(agentLoginVO.getUserCode()));

		if (agentLoginPO == null || agentLoginPO.getStatus() != AgentLoginPO.STATUS_INIT_INT || agentLoginPO.getExpireTime() <= System.currentTimeMillis()) {
			throw new FLException(110053, "授权码无效或已过期");
		}

		return agentLoginPO;
	}

	private void updateAgentLogin(AgentLoginVO agentLoginVO, short status, String userId, int company) {

		AgentLoginPO agentLoginPO = queryAgentLoginForInit(agentLoginVO);

		if (agentLoginDao.updateAgentLogin(agentLoginPO.getAlid(), status, userId, company, System.currentTimeMillis()) != 1) {
			throw new FLException(110053, "授权码无效或已过期");
		}
	}

	private static String makeUserCode() {

		StringBuilder userCode = new StringBuilder();

		for (int i = 0; i < CODE_LENGTH; i++) {
			userCode.append(CODE_CHARS.charAt(SECURE_RANDOM.nextInt(CODE_CHARS.length())));
		}

		return userCode.toString();
	}

	private static String formatUserCode(String userCode) {
		return userCode.replaceAll("[^0-9A-Za-z]", "").toUpperCase();
	}

	private static String cut(String value, int length) {
		return value == null ? "" : value.length() > length ? value.substring(0, length) : value;
	}

	private static boolean isEmpty(String value) {
		return value == null || value.trim().isEmpty();
	}

}

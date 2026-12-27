/**
 * @File Name		: AuthTokenServiceImpl.java
 * @Package   	: com.fanglin.factory.service.impl
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: T1- 会话令牌服务实现
 *                  签发: SecureRandom 32字节 → base64url(43字符), 服务端只落 SHA-256(token)
 *                  解析: 查表 + revoke/硬顶/滑动校验 + last_active ≥60s 节流续期 + 本地缓存60s
 *                  全踢: revoke_flag=1 + 缓存按 uid 清除(生效延迟 ≤60s)
 *                  随机源 SecureRandom; JDK1.7 兼容(commons-codec base64url, MessageDigest SHA-256)
 */

package com.fanglin.factory.service.impl;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.AuthResolver;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.Sha256Helper;
import com.fanglin.core.vo.Authentication;
import com.fanglin.factory.dao.AuthTokenDao;
import com.fanglin.factory.dao.ServiceAppDao;
import com.fanglin.factory.po.AuthTokenPO;
import com.fanglin.factory.po.ServiceAppPO;
import com.fanglin.factory.service.AuthTokenService;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.system.po.RolePO;
import com.fanglin.utils.SystemConfig;

@Service("authTokenService")
@Transactional(readOnly = true)
public class AuthTokenServiceImpl implements AuthTokenService {

	private static final Logger logger = LoggerFactory.getLogger(AuthTokenServiceImpl.class);

	/** 硬顶: PC 12h */
	private static final long HARD_PC_MILLIS = 12 * 60 * 60 * 1000L;

	/** 硬顶: 移动端 30d */
	private static final long HARD_MOBILE_MILLIS = 30 * 24 * 60 * 60 * 1000L;

	/** 滑动窗口: PC 120min(并行期对齐现网 cookieOvertime 缺省 120, 避免上线即频繁掉线; 收紧另行拍板) */
	private static final long SLIDE_PC_MILLIS = 120 * 60 * 1000L;

	/** 滑动窗口: 移动端 7d */
	private static final long SLIDE_MOBILE_MILLIS = 7 * 24 * 60 * 60 * 1000L;

	/** 服务端代理(CLIENT_PROXY): 硬顶=滑动=5min, 调用方用后即吊销(E2: 防代理令牌进日志后长期可用) */
	private static final long PROXY_MILLIS = 5 * 60 * 1000L;

	/** last_active 续期节流: ≥60s 才写库 */
	private static final long RENEW_THROTTLE_MILLIS = 60 * 1000L;


	/** 老串白名单缓存 TTL: 60s */
	private static final long LEGACY_POLICY_TTL_MILLIS = 60 * 1000L;


	/**
	 * 老串白名单 loginId 集合(2026-12-06 用户点名): fanglincommon/memberserver/finaceserver/flconstruction/flnerp;
	 * 不按 user.type=2 判定(该类型另含 wechat/alipay/test/test1, 用户拍板不放行)。flnerp 当前 communion.user 无此账号,
	 * 留名单位置供其接入; 集成方新增账号需在此登记。
	 */
	private static final java.util.Set<String> LEGACY_ALLOWED_LOGIN_IDS = java.util.Collections.unmodifiableSet(
			new java.util.HashSet<String>(java.util.Arrays.asList(
					"fanglincommon", "memberserver", "finaceserver", "flconstruction", "flnerp")));

	/** 本地缓存 TTL 60s(吊销生效延迟上限) */
	private static final long CACHE_TTL_MILLIS = 60 * 1000L;

	/** 本地缓存容量护栏(超限整体清空, 下次请求重灌) */
	private static final int CACHE_MAX_ENTRIES = 80000;

	@Autowired
	private AuthTokenDao authTokenDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private ServiceAppDao serviceAppDao;


	/** 老串白名单缓存: uid -> [allowed(1/0), expireAt]; 60s TTL, 与 T1- 本地缓存同款节流 */
	private final java.util.concurrent.ConcurrentHashMap<String, long[]> legacyPolicyCache = new java.util.concurrent.ConcurrentHashMap<String, long[]>();

	/** 集成方服务令牌有效期护栏: 最短 5min, 最长 12h, 未配置默认 2h */
	private static final int SERVICE_TTL_MIN_SECONDS = 5 * 60;

	private static final int SERVICE_TTL_MAX_SECONDS = 12 * 60 * 60;

	private static final int SERVICE_TTL_DEFAULT_SECONDS = 2 * 60 * 60;

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	/** authtoken.restricted 位: 仅限改密(密码加固§3.4) */
	private static final int RESTRICTED_PASSWORD = 1;

	/** authtoken.restricted 位: 登录短信二验未完成 */
	private static final int RESTRICTED_SMS = 2;

	/** authtoken.restricted 位: 集成方代用户出票(issueUserToken)——resolve 时不挂 operations/ip 白名单, 票权限=目标用户本人完整权限 */
	private static final int RESTRICTED_SERVICE_USER = 4;

	// 本地缓存: tokenHash -> CachedAuth(认证上下文 + 缓存时刻)
	private static final Map<String, CachedAuth> CACHE = new ConcurrentHashMap<String, CachedAuth>();

	private static final class CachedAuth {

		private final Authentication authentication;

		private final long cachedAt;

		private CachedAuth(Authentication authentication, long cachedAt) {
			this.authentication = authentication;
			this.cachedAt = cachedAt;
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String issue(Authentication authentication, int clientType, String loginIp, String userAgent) throws Exception {
		return issue(authentication, clientType, loginIp, userAgent, false);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String issue(Authentication authentication, int clientType, String loginIp, String userAgent, boolean restricted) throws Exception {
		return issue(authentication, clientType, loginIp, userAgent, restricted, false);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String issue(Authentication authentication, int clientType, String loginIp, String userAgent, boolean restricted, boolean smsPending) throws Exception {

		String token = newToken();

		long now = System.currentTimeMillis();

		long hardMillis = hardMillis(clientType);

		AuthTokenPO authTokenPO = new AuthTokenPO(Sha256Helper.sha256Hex(token), authentication.getUserId(), authentication.getCompany(), clientType, loginIp == null ? "" : userAgentFp(loginIp, 45), userAgentFp(userAgent, 64), now, now, now + hardMillis);

		// 密码加固§3.4: 受限令牌仅限改密白名单(AccessInterceptor 按 authentication.restricted 拦截)
		// 按位: 1=仅限改密, 2=短信待验(两者可并存, 短信先验)
		authTokenPO.setRestricted((short) ((restricted ? RESTRICTED_PASSWORD : 0) | (smsPending ? RESTRICTED_SMS : 0)));

		authTokenDao.save(authTokenPO);

		return token;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String exchangeSmsVerified(String token, String uid) throws Exception {

		if (token == null || !token.startsWith(AuthResolver.TOKEN_PREFIX) || uid == null) {
			return null;
		}

		String tokenHash = Sha256Helper.sha256Hex(token);

		AuthTokenPO oldPO = authTokenDao.queryByTokenHash(tokenHash);

		long now = System.currentTimeMillis();

		if (oldPO == null || oldPO.getRevokeFlag() == 1 || now > oldPO.getExpireTime() || !uid.equals(oldPO.getUid())) {
			return null;
		}

		if ((oldPO.getRestricted() & RESTRICTED_SMS) == 0) {
			return token;
		}

		String newToken = newToken();

		// 硬顶沿用原令牌(二验不延长会话寿命); 来源指纹沿用登录时记录
		AuthTokenPO newPO = new AuthTokenPO(Sha256Helper.sha256Hex(newToken), oldPO.getUid(), oldPO.getCompanyId(), oldPO.getClientType(), oldPO.getLoginIp(), oldPO.getUaFp(), now, now, oldPO.getExpireTime());

		newPO.setRestricted((short) (oldPO.getRestricted() & ~RESTRICTED_SMS));

		authTokenDao.save(newPO);

		authTokenDao.revokeByTokenHash(tokenHash, "smsVerified");

		CACHE.remove(tokenHash);

		return newToken;
	}

	private static String newToken() {

		byte[] random = new byte[32];
		SECURE_RANDOM.nextBytes(random);

		return AuthResolver.TOKEN_PREFIX + Base64.encodeBase64URLSafeString(random);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Authentication resolve(String token) throws Exception {

		if (token == null || !token.startsWith(AuthResolver.TOKEN_PREFIX)) {
			return null;
		}

		// 签发串=base64url 43 字符(无 padding), 合法令牌不含 '='——剥掉传输层误补的尾部 padding 再比对;
		// standalone 跳板页旧版按老 AES 串惯例给免登透传串补 '=='(standalone.html), 字面值污染致 X-Auth-Token
		// 链路查表必 miss(-2 无操作权限), cookie 链路靠下游隐式剥 '=' 侥幸可用, 2026-12-27 入口归一化统一容错
		token = token.replaceAll("=+$", "");

		String tokenHash = Sha256Helper.sha256Hex(token);
		long now = System.currentTimeMillis();

		// 本地缓存 60s: 命中且未过 TTL 直接返回(吊销经 revokeAllByUid 清缓存, 生效延迟 ≤60s)
		CachedAuth cached = CACHE.get(tokenHash);

		if (cached != null && now - cached.cachedAt < CACHE_TTL_MILLIS) {
			return cached.authentication;
		}

		if (CACHE.size() > CACHE_MAX_ENTRIES) {
			CACHE.clear();
		}

		AuthTokenPO authTokenPO = authTokenDao.queryByTokenHash(tokenHash);

		if (authTokenPO == null || authTokenPO.getRevokeFlag() == 1) {
			return null;
		}

		// 硬顶(签发起算, 不可续)
		if (now > authTokenPO.getExpireTime()) {
			return null;
		}

		// 滑动窗口(按客户端类型)
		long slideMillis = slideMillis(authTokenPO.getClientType());

		if (now - authTokenPO.getLastActive() > slideMillis) {
			return null;
		}

		// 滑动续期: 距上次写入 ≥60s 才落库(避免每请求一次主库写)
		if (now - authTokenPO.getLastActive() >= RENEW_THROTTLE_MILLIS) {
			authTokenPO.setLastActive(now);
			authTokenDao.update(authTokenPO);
		}

		// 令牌表不存 userName/roleId/freedom: 按 uid 现查用户补齐, 与老串签发口径一致(LoginAction: currentName/role.rid/freedom);
		// freedom 承载 timeout 豁免位与 rollcall 位(checkOperation 按 rollcall 反转判定), 缺失会改变权限语义, 必须补齐;
		// 结果随令牌进 60s 本地缓存, 不增加每请求查询
		UserPO userPO = userDao.queryUserByUserId(authTokenPO.getUid());

		if (userPO == null) {
			return null;
		}

		Integer roleId = userPO.getRole() != null ? Integer.valueOf(userPO.getRole().getRid()) : null;

		Authentication authentication = new Authentication(authTokenPO.getUid(), userPO.getCurrentName(), roleId, authTokenPO.getLastActive(), false, authTokenPO.getCompanyId(), userPO.getFreedom());

		// 密码加固§3.4: 受限标记随认证上下文回填(随令牌进本地缓存, 零额外查询)
		authentication.setRestricted((authTokenPO.getRestricted() & RESTRICTED_PASSWORD) != 0);
		authentication.setSmsPending((authTokenPO.getRestricted() & RESTRICTED_SMS) != 0);

		// 集成方令牌: 回填接口/IP白名单; 集成方已停用或配置被删 → 令牌即刻失效(本地缓存 ≤60s, 急停手段保留)
		// 两种票型共用本分支: issueServiceToken(固定身份, uid=serviceapp.uid)与 issueUserToken(代用户出票,
		// uid=目标用户) —— 不校验 uid 与 serviceapp.uid 等值(代用户票天然不等), 身份以 authtoken.uid 为准;
		// 代用户票(restricted 位4)不回填 operations/ip 白名单 —— 票权限=目标用户本人完整权限, 等同本人登录态;
		// 固定身份票(issueServiceToken)照常回填, 调用面仍受 operations 白名单约束;
		// userScope='ALL'(2026-12-07 用户拍板): 完全放开——服务票无角色概念, 回填 serviceAll 标记,
		// AccessInterceptor 跳过 through=0 的 roleoperation 强校验; 改回 COMPANY 即恢复全部验证
		if (authTokenPO.getAppId() != null && !authTokenPO.getAppId().isEmpty()) {

			ServiceAppPO serviceAppPO = serviceAppDao.queryServiceApp(authTokenPO.getAppId());

			if (serviceAppPO == null || serviceAppPO.getStatus() != ServiceAppPO.STATUS_ENABLE_INT) {
				return null;
			}

			if ((authTokenPO.getRestricted() & RESTRICTED_SERVICE_USER) == 0) {
				authentication.setServiceAppId(serviceAppPO.getAppId());
				authentication.setServiceOperations(splitToSet(serviceAppPO.getOperations()));
				authentication.setServiceIps(splitToSet(serviceAppPO.getIpWhitelist()));
			}

			if (ServiceAppPO.SCOPE_ALL_STR.equalsIgnoreCase(serviceAppPO.getUserScope() == null ? "" : serviceAppPO.getUserScope().trim())) {
				authentication.setServiceAll(true);
			}
		}

		CACHE.put(tokenHash, new CachedAuth(authentication, now));

		return authentication;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int revokeAllByUid(String uid, String reason) throws Exception {

		int count = authTokenDao.revokeAllByUid(uid, reason);

		// 同步清本地缓存中该 uid 的条目(其他节点 ≤60s TTL 自然过期)
		Iterator<Map.Entry<String, CachedAuth>> iterator = CACHE.entrySet().iterator();

		while (iterator.hasNext()) {

			Authentication authentication = iterator.next().getValue().authentication;

			if (uid.equals(authentication.getUserId())) {
				iterator.remove();
			}
		}

		return count;
	}

	// REQUIRES_NEW: 代理令牌在外层 readOnly 事务的 finally 中吊销, 须独立提交
	@Override
	@Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
	public int revoke(String token, String reason) throws Exception {

		if (token == null || !token.startsWith(AuthResolver.TOKEN_PREFIX)) {
			return 0;
		}

		String tokenHash = Sha256Helper.sha256Hex(token);

		CACHE.remove(tokenHash);

		return authTokenDao.revokeByTokenHash(tokenHash, reason);
	}

	private static long hardMillis(int clientType) {

		if (clientType == AuthTokenPO.CLIENT_PROXY_INT) {
			return PROXY_MILLIS;
		}

		return clientType == AuthTokenPO.CLIENT_PC_INT ? HARD_PC_MILLIS : HARD_MOBILE_MILLIS;
	}

	private static long slideMillis(int clientType) {

		if (clientType == AuthTokenPO.CLIENT_PROXY_INT) {
			return PROXY_MILLIS;
		}

		// 集成方服务令牌只看硬顶(签发时按 serviceapp.tokenTtl 落 expireTime), 不做滑动
		if (clientType == AuthTokenPO.CLIENT_SERVICE_INT) {
			return SERVICE_TTL_MAX_SECONDS * 1000L;
		}

		return clientType == AuthTokenPO.CLIENT_PC_INT ? SLIDE_PC_MILLIS : SLIDE_MOBILE_MILLIS;
	}

	// REQUIRES_NEW: 调用方(resetPassword/Assassin.proxy)处于外层事务(含 readOnly), 令牌必须在跨 war HTTP 调用前独立提交, 否则目标 war 查不到
	@Override
	@Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
	public String issueProxy(String userId, String loginIp) throws Exception {

		UserPO userPO = userId == null ? null : userDao.queryUserByUserId(userId);

		if (userPO == null || userPO.getStatus() != UserPO.STATUS_ONJOB_INT || userPO.getRole() == null) {
			return null;
		}

		Authentication authentication = new Authentication(userPO.getUserId(), userPO.getCurrentName(), userPO.getRole().getRid(), System.currentTimeMillis(), false, userPO.getCompany(), userPO.getFreedom());

		return issue(authentication, AuthTokenPO.CLIENT_PROXY_INT, loginIp, "server-proxy");
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String[] issueService(String appId, String appSecret, String ip) throws Exception {

		if (appId == null || appId.trim().isEmpty() || appSecret == null || appSecret.isEmpty()) {
			throw new FLException(110041, "集成方凭证无效");
		}

		ServiceAppPO serviceAppPO = serviceAppDao.queryServiceApp(appId.trim());

		// 不存在/停用/secret 不符统一 110041, 不区分细节防探测; secretHash 常量时间比较
		if (serviceAppPO == null || serviceAppPO.getStatus() != ServiceAppPO.STATUS_ENABLE_INT || serviceAppPO.getSecretHash() == null || !MessageDigest.isEqual(Sha256Helper.sha256Hex(appSecret).getBytes("UTF-8"), serviceAppPO.getSecretHash().trim().toLowerCase().getBytes("UTF-8"))) {
			throw new FLException(110041, "集成方凭证无效");
		}

		Set<String> ips = splitToSet(serviceAppPO.getIpWhitelist());

		if (!ips.isEmpty() && (ip == null || !ips.contains(ip))) {
			logger.warn("service token denied by ip whitelist appId={} ip={}", appId, ip);
			throw new FLException(110042, "来源IP不在集成方白名单内");
		}

		UserPO userPO = serviceAppPO.getUid() == null ? null : userDao.queryUserByUserId(serviceAppPO.getUid());

		if (userPO == null || userPO.getStatus() != UserPO.STATUS_ONJOB_INT || userPO.getRole() == null) {
			logger.warn("service token bound account unavailable appId={} uid={}", appId, serviceAppPO.getUid());
			throw new FLException(110041, "集成方凭证无效");
		}

		int ttl = serviceAppPO.getTokenTtl() <= 0 ? SERVICE_TTL_DEFAULT_SECONDS : Math.max(SERVICE_TTL_MIN_SECONDS, Math.min(SERVICE_TTL_MAX_SECONDS, serviceAppPO.getTokenTtl()));

		byte[] random = new byte[32];
		SECURE_RANDOM.nextBytes(random);

		String token = AuthResolver.TOKEN_PREFIX + Base64.encodeBase64URLSafeString(random);

		long now = System.currentTimeMillis();

		AuthTokenPO authTokenPO = new AuthTokenPO(Sha256Helper.sha256Hex(token), userPO.getUserId(), userPO.getCompany(), AuthTokenPO.CLIENT_SERVICE_INT, ip == null ? "" : userAgentFp(ip, 45), userAgentFp("service:" + serviceAppPO.getAppId(), 64), now, now, now + ttl * 1000L);

		// userScope=ALL(2026-12-07 用户拍板): 该应用完全放开——固定票同样免 operations/ip 白名单
		// (位4 标记与代用户票同语义, resolve 侧既有逻辑), 可配置开关: 改回 COMPANY 即恢复白名单约束
		if (ServiceAppPO.SCOPE_ALL_STR.equalsIgnoreCase(serviceAppPO.getUserScope() == null ? "" : serviceAppPO.getUserScope().trim())) {
			authTokenPO.setRestricted((short) RESTRICTED_SERVICE_USER);
		}

		authTokenPO.setAppId(serviceAppPO.getAppId());

		authTokenDao.save(authTokenPO);

		return new String[] { token, String.valueOf(ttl) };
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String[] issueUser(String appId, String appSecret, String userId, String ip) throws Exception {

		// 凭证校验与 issueService 同口径(不区分细节防探测): appId/appSecret/userId 任一缺参统一 110041
		if (appId == null || appId.trim().isEmpty() || appSecret == null || appSecret.isEmpty() || userId == null || userId.trim().isEmpty()) {
			throw new FLException(110041, "集成方凭证无效");
		}

		ServiceAppPO serviceAppPO = serviceAppDao.queryServiceApp(appId.trim());

		if (serviceAppPO == null || serviceAppPO.getStatus() != ServiceAppPO.STATUS_ENABLE_INT || serviceAppPO.getSecretHash() == null || !MessageDigest.isEqual(Sha256Helper.sha256Hex(appSecret).getBytes("UTF-8"), serviceAppPO.getSecretHash().trim().toLowerCase().getBytes("UTF-8"))) {
			throw new FLException(110041, "集成方凭证无效");
		}

		Set<String> ips = splitToSet(serviceAppPO.getIpWhitelist());

		if (!ips.isEmpty() && (ip == null || !ips.contains(ip))) {
			logger.warn("service user token denied by ip whitelist appId={} userId={} ip={}", appId, userId, ip);
			throw new FLException(110042, "来源IP不在集成方白名单内");
		}

		// 出票范围: userScope 缺省 COMPANY=仅绑定账号同公司(需绑定账号可用作公司基准); ALL=不限公司(不依赖绑定账号)
		String scope = serviceAppPO.getUserScope() == null ? ServiceAppPO.SCOPE_COMPANY_STR : serviceAppPO.getUserScope().trim();

		// 出票目标用户: 在职+有角色
		UserPO userPO = userDao.queryUserByUserId(userId.trim());

		if (userPO == null || userPO.getStatus() != UserPO.STATUS_ONJOB_INT || userPO.getRole() == null) {
			throw new FLException(110004, "该用户不能登陆系统");
		}

		// 特权保护: 拒签名单/root/超级角色恒拒(出票权在应用凭证侧, 比个人换票严一档, 不走 authcodeDenyPrivileged 开关)
		if (isDenyUser(userPO)) {
			logger.warn("service user token denied privileged appId={} userId={}", appId, userId);
			throw new FLException(110008, "验证信息错误");
		}

		// COMPANY 模式: 需绑定账号在职可用作公司基准(未建专用账号 → 110041, 引导配 ALL 或建号);
		// ALL 模式: 绑定账号不参与(其语义属 issueServiceToken 固定身份票), 任意在职 userId 可出票
		if (!ServiceAppPO.SCOPE_ALL_STR.equalsIgnoreCase(scope)) {

			UserPO boundPO = serviceAppPO.getUid() == null ? null : userDao.queryUserByUserId(serviceAppPO.getUid());

			if (boundPO == null || boundPO.getStatus() != UserPO.STATUS_ONJOB_INT || boundPO.getRole() == null) {
				logger.warn("service user token denied bound account unavailable appId={} uid={}", appId, serviceAppPO.getUid());
				throw new FLException(110041, "集成方凭证无效");
			}

			if (userPO.getCompany() != boundPO.getCompany()) {
				logger.warn("service user token denied by scope appId={} userId={} scope={}", appId, userId, scope);
				throw new FLException(110049, "出票用户不在集成方授权范围内");
			}
		}

		int ttl = serviceAppPO.getTokenTtl() <= 0 ? SERVICE_TTL_DEFAULT_SECONDS : Math.max(SERVICE_TTL_MIN_SECONDS, Math.min(SERVICE_TTL_MAX_SECONDS, serviceAppPO.getTokenTtl()));

		byte[] random = new byte[32];
		SECURE_RANDOM.nextBytes(random);

		String token = AuthResolver.TOKEN_PREFIX + Base64.encodeBase64URLSafeString(random);

		long now = System.currentTimeMillis();

		AuthTokenPO authTokenPO = new AuthTokenPO(Sha256Helper.sha256Hex(token), userPO.getUserId(), userPO.getCompany(), AuthTokenPO.CLIENT_SERVICE_INT, ip == null ? "" : userAgentFp(ip, 45), userAgentFp("service:" + serviceAppPO.getAppId(), 64), now, now, now + ttl * 1000L);

		// 位4=代用户出票标记: resolve 回填时不挂 operations/ip 白名单(票权限=目标用户本人完整权限, 等同本人登录态)
		authTokenPO.setRestricted((short) RESTRICTED_SERVICE_USER);

		authTokenPO.setAppId(serviceAppPO.getAppId());

		authTokenDao.save(authTokenPO);

		// 审计: 结构化 warn, 可 grep "service user token issued" 追溯"哪个 appId 替哪个 userId 出的票"
		logger.warn("service user token issued appId={} userId={} company={} ip={}", serviceAppPO.getAppId(), userPO.getUserId(), userPO.getCompany(), ip);

		return new String[] { token, String.valueOf(ttl) };
	}

	/**
	 * 出票特权保护: authcodeDenyUsers 名单恒生效 + root/超级角色恒拒。
	 * 与 LoginServiceImpl.isAuthCodeDenied 的差异: 不受 authcodeDenyPrivileged 开关控制(缺省关),
	 * 应用凭证批量出票场景特权账号一律封死, 不留"开关未开=可冒充 root"的敞口。
	 */
	private boolean isDenyUser(UserPO userPO) {

		String denyUsers = SystemConfig.getString("authcodeDenyUsers", "");

		if (denyUsers != null && denyUsers.trim().length() > 0) {

			for (String denyUser : denyUsers.split(",")) {

				if (denyUser.trim().equals(userPO.getUserId())) {
					return true;
				}
			}
		}

		if (UserPO.SUPER_USERID_STR.equals(userPO.getUserId())) {
			return true;
		}

		return userPO.getRole() != null && RolePO.SUPER_NO_STR.equals(userPO.getRole().getNo());
	}

	/**
	 * 逗号分隔配置转集合(去空白/去空项); 空配置返回空集合
	 */
	private static Set<String> splitToSet(String value) {

		if (value == null || value.trim().isEmpty()) {
			return Collections.emptySet();
		}

		Set<String> result = new HashSet<String>();

		for (String part : value.split(",")) {

			String item = part.trim();

			if (!item.isEmpty()) {
				result.add(item);
			}
		}

		return result;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int purgeExpired(int retentionDays) throws Exception {
		return authTokenDao.deleteExpiredBefore(System.currentTimeMillis() - retentionDays * 24L * 60 * 60 * 1000);
	}

	/**
	 * 字段指纹化: 截断到 maxLen(UA/IP 落库防超长)
	 */
	private static String userAgentFp(String value, int maxLen) {

		if (value == null) {
			return "";
		}

		return value.length() > maxLen ? value.substring(0, maxLen) : value;
	}

	/**
	 * 老串白名单判定(2026-12-06 泄露止损): 仅 user.type=2(TYPE_MERCHANT_INT 机器/集成服务账号)可持自包含老串,
	 * 自然人账号的老串一律拒 —— 自包含串无吊销能力, 账号停用亦拦不住, 按账号类型在解析期拒绝。60s 本地缓存。
	 */
	@Override
	public boolean legacyAuthAllowed(String userId) {

		if (userId == null || userId.trim().isEmpty()) {
			return false;
		}

		long now = System.currentTimeMillis();

		long[] cached = legacyPolicyCache.get(userId);

		if (cached != null && now < cached[1]) {
			return cached[0] == 1L;
		}

		UserPO userPO = userDao.queryUserByUserId(userId);

		boolean allowed = userPO != null && LEGACY_ALLOWED_LOGIN_IDS.contains(userPO.getLoginId());

		legacyPolicyCache.put(userId, new long[] { allowed ? 1L : 0L, now + LEGACY_POLICY_TTL_MILLIS });

		return allowed;
	}

	/**
	 * T1- 令牌切公司(换发模式): resolve 校验(失效/吊销/过期=110005)后签发新令牌(companyId=目标公司)
	 * 并吊销原令牌, 返回新串;
	 *
	 * 为什么换发而不改库换绑(2026-12-07): resolve 的 60s 缓存是每实例本地 Map, 改 companyId 只清处理请求
	 * 的那一台实例, 多实例轮询下另一台最长 60s 仍按旧公司命中缓存对象=切完查询依旧按旧公司过滤;
	 * 换发新串对所有实例必然缓存 miss, 切完立即生效; 前端切公司成功回调本就用返回串替换本地凭证,
	 * 令牌串变更无感; 旧串即时吊销更安全。
	 *
	 * 硬顶/来源指纹/受限与短信位沿用原令牌(切公司不得延长会话寿命或脱出受限状态), 同 exchangeSmsVerified 模式。
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public String changeCompany(String token, int companyId) throws Exception {

		if (resolve(token) == null) {
			throw new FLException(110005, "登陆超时");
		}

		String tokenHash = Sha256Helper.sha256Hex(token);

		AuthTokenPO oldPO = authTokenDao.queryByTokenHash(tokenHash);

		if (oldPO == null) {
			throw new FLException(110005, "登陆超时");
		}

		String newToken = newToken();

		long now = System.currentTimeMillis();

		AuthTokenPO newPO = new AuthTokenPO(Sha256Helper.sha256Hex(newToken), oldPO.getUid(), companyId, oldPO.getClientType(), oldPO.getLoginIp(), oldPO.getUaFp(), now, now, oldPO.getExpireTime());

		newPO.setRestricted(oldPO.getRestricted());

		authTokenDao.save(newPO);

		authTokenDao.revokeByTokenHash(tokenHash, "changeCompany");

		CACHE.remove(tokenHash);

		return newToken;
	}

}

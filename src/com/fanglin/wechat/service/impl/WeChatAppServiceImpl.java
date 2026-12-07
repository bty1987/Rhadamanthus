/**
 * @File Name		: WeChatAppServiceImpl.java
 * @Package   	: com.fanglin.wechat.service.impl
 * @Version		: 1.0
 * @Date			: 2017-5-14
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 微信小程序服务实现类
 */

package com.fanglin.wechat.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Authentication;
import com.fanglin.dingding.utils.HttpHelper;
import com.fanglin.factory.po.AuthTokenPO;
import com.fanglin.factory.service.AuthTokenService;
import com.fanglin.factory.service.BindTokenService;
import com.fanglin.log.service.LoginLogService;
import com.fanglin.log.po.LoginLogPO;
import com.fanglin.log.vo.LoginLogVO;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.system.dao.SystemConfigDao;
import com.fanglin.system.po.SystemConfigPO;
import com.fanglin.utils.FormatUtil;
import com.fanglin.wechat.dao.WeChatAppSessionDao;
import com.fanglin.wechat.dao.WeChatOpenUnionDao;
import com.fanglin.wechat.dao.WeChatUserBindDao;
import com.fanglin.wechat.po.WeChatUserBindPO;
import com.fanglin.wechat.po.WeChatAppSessionPO;
import com.fanglin.wechat.po.WeChatOpenUnionPO;
import com.fanglin.wechat.service.WeChatAccessTokenService;
import com.fanglin.wechat.service.WeChatAppService;
import com.fanglin.wechat.utils.AES;
import com.fanglin.wechat.utils.WeChatApi;
import com.fanglin.wechat.utils.WxPKCS7Encoder;
import com.fanglin.wechat.vo.WeChatGroupInfoVO;
import com.fanglin.wechat.vo.WeChatPhoneInfoVO;
import com.fanglin.wechat.vo.WeChatUserInfoVO;
import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.fanglin.utils.DateUtil;

/**
 * 微信小程序服务实现
 */
@Service("weChatAppService")
@Transactional(readOnly = true)
public class WeChatAppServiceImpl implements WeChatAppService {

	private static final Logger log = LoggerFactory.getLogger(WeChatAppServiceImpl.class);

	/** 小程序 stable_token 进程内缓存(按公司); stable_token 普通模式各节点取到同一枚, 不会互相顶掉 */
	private static final Map<Integer, CachedToken> MINI_TOKEN_CACHE = new ConcurrentHashMap<Integer, CachedToken>();

	private static final class CachedToken {

		private final String token;

		private final long expireAt;

		private CachedToken(String token, long expireAt) {
			this.token = token;
			this.expireAt = expireAt;
		}
	}

	@Autowired
	private WeChatAccessTokenService accessTokenService;

	@Autowired
	private SystemConfigDao systemConfigDao;

	@Autowired
	private WeChatAppSessionDao weChatAppSessionDao;

	@Autowired
	private WeChatUserBindDao weChatUserBindDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private AuthTokenService authTokenService;

	@Autowired
	private BindTokenService bindTokenService;

	@Autowired
	private LoginLogService loginLogService;

	@Autowired
	private WeChatOpenUnionDao weChatOpenUnionDao;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public WeChatUserInfoVO makeSession(String code, String company) throws FLException {

		int $company = FormatUtil.decodeCompany(company);

		WeChatUserInfoVO userInfoVO = null;

		// 检查 session 是否已存在
		WeChatAppSessionPO wxAppSessionPO = weChatAppSessionDao.queryWeChatAppSessionByCode(code);
		if (wxAppSessionPO != null) {
			throw new FLException(910116, "Session信息已存在");
		}

		// 获取小程序配置（type=1 表示小程序）
		SystemConfigPO wapi = systemConfigDao.querySystemConfig("WECHAT_WXAPI_PATH_STR");
		SystemConfigPO appid = systemConfigDao.querySystemConfig("WECHAT_APPID_1", $company);
		SystemConfigPO appsecret = systemConfigDao.querySystemConfig("WECHAT_SECRET_1", $company);

		// 前置校验(2026-12-04): 微信配置缺失时明确报错, 不再 NPE 进 110000 吞栈(合并: 采用上游判定口径, 码统一为分步码 910142)
		if (wapi == null || appid == null || appsecret == null || appid.getValue() == null || appsecret.getValue() == null) {
			log.error("wechat session config missing: company={} hasWapi={} hasAppid={} hasSecret={}", $company, wapi != null, appid != null, appsecret != null);
			throw new FLException(910142, "小程序配置缺失,请检查 WECHAT_APPID_1/WECHAT_SECRET_1");
		}

		String url = String.format(WeChatApi.WAAPI_GET_SESSION_STR, wapi.getValue(), appid.getValue(), appsecret.getValue(), code);

		JSONObject response = HttpHelper.httpGet(url);

		// 微信接口无响应(超时/网络/非200)显式报错(原 else 分支 response.toJSONString() 空指针)
		if (response == null) {
			log.error("makeSession WeChat API no response company={}", $company);
			throw new FLException(910143, "微信接口无响应");
		}

		if (response.containsKey("session_key")) {

			String sessionKey = response.getString("session_key");
			String openId = response.getString("openid");
			String unionId = response.getString("unionid");

			if (openId == null || unionId == null) return userInfoVO;

			// 保存 session 信息
			wxAppSessionPO = new WeChatAppSessionPO(code, sessionKey, openId, new Date().getTime());

			weChatAppSessionDao.save(wxAppSessionPO);

			userInfoVO = new WeChatUserInfoVO(openId, unionId);

			// 保存 OpenID 与 UnionID 的关联关系
			WeChatOpenUnionPO wxOpenUnionPO = weChatOpenUnionDao.queryWeChatOpenUnion(openId);

			if (wxOpenUnionPO == null || wxOpenUnionPO.getCompany() != $company) {

				wxOpenUnionPO = new WeChatOpenUnionPO();
				wxOpenUnionPO.setUnionId(unionId);
				wxOpenUnionPO.setOpenId(openId);
				wxOpenUnionPO.setType(WeChatOpenUnionPO.TYPE_APPLET_INT);
				wxOpenUnionPO.setCompany($company);

				weChatOpenUnionDao.save(wxOpenUnionPO);
			}
		} else {
			log.warn("WeChat API failed, url: {}, response: {}", url, response.toJSONString());
		}

		return userInfoVO;
	}

	@Override
	public WeChatUserInfoVO queryUserInfo(String code, String encryptedData, String iv, String company) throws FLException {

		int $company = FormatUtil.decodeCompany(company);

		// 获取小程序配置（type=1 表示小程序）
		SystemConfigPO wapi = systemConfigDao.querySystemConfig("WECHAT_WXAPI_PATH_STR");
		SystemConfigPO appid = systemConfigDao.querySystemConfig("WECHAT_APPID_1", $company);
		SystemConfigPO appsecret = systemConfigDao.querySystemConfig("WECHAT_SECRET_1", $company);

		// 前置校验(2026-12-04): 微信配置缺失时明确报错, 不再 NPE 进 110000 吞栈
		if (wapi == null || appid == null || appsecret == null || appid.getValue() == null || appsecret.getValue() == null) {
			log.error("wechat session config missing: company={} hasAppid={} hasSecret={}", $company, appid != null, appsecret != null);
			throw new FLException(110000, "小程序配置缺失,请检查 WECHAT_APPID_1/WECHAT_SECRET_1");
		}

		String url = String.format(WeChatApi.WAAPI_GET_SESSION_STR, wapi.getValue(), appid.getValue(), appsecret.getValue(), code);

		JSONObject response = HttpHelper.httpGet(url);

		if (response == null || !response.containsKey("session_key")) {
			throw new FLException(910117, "获取用户信息失败");
		}

		String sessionKey = response.getString("session_key");

		AES aes = new AES();

		try {
			byte[] resultByte = aes.decrypt(Base64.decodeBase64(encryptedData), Base64.decodeBase64(sessionKey), Base64.decodeBase64(iv));

			if (null != resultByte && resultByte.length > 0) {
				String userInfo = new String(WxPKCS7Encoder.decode(resultByte));
				return JSONObject.parseObject(userInfo, WeChatUserInfoVO.class);
			}
		} catch (Exception e) {
			throw new FLException(910117, "获取用户信息失败");
		}

		return null;
	}

	@Override
	public WeChatUserInfoVO queryUserInfo(String code, String encryptedData, String iv) throws FLException {

		// 从数据库查询 session 信息
		WeChatAppSessionPO wxAppSessionPO = weChatAppSessionDao.queryWeChatAppSessionByCode(code);
		if (wxAppSessionPO == null) {
			throw new FLException(910118, "Session信息不存在");
		}

		// 使用缓存的 sessionKey 解密
		WeChatUserInfoVO userInfoVO = null;
		AES aes = new AES();
		try {
			byte[] resultByte = aes.decrypt(Base64.decodeBase64(encryptedData), Base64.decodeBase64(wxAppSessionPO.getSessionKey()), Base64.decodeBase64(iv));
			if (null != resultByte && resultByte.length > 0) {
				String userInfo = new String(WxPKCS7Encoder.decode(resultByte));
				userInfoVO = JSONObject.parseObject(userInfo, WeChatUserInfoVO.class);
			}
		} catch (Exception e) {
			throw new FLException(910117, "获取用户信息失败");
		}

		return userInfoVO;
	}

	@Override
	public WeChatGroupInfoVO queryGroupInfo(String code, String encryptedData, String iv) throws FLException {

		// 从数据库查询 session 信息
		WeChatAppSessionPO wxAppSessionPO = weChatAppSessionDao.queryWeChatAppSessionByCode(code);
		if (wxAppSessionPO == null) {
			throw new FLException(910118, "Session信息不存在");
		}

		// 使用缓存的 sessionKey 解密
		WeChatGroupInfoVO groupInfoVO = null;
		AES aes = new AES();
		try {
			byte[] resultByte = aes.decrypt(Base64.decodeBase64(encryptedData), Base64.decodeBase64(wxAppSessionPO.getSessionKey()), Base64.decodeBase64(iv));
			if (null != resultByte && resultByte.length > 0) {
				String groupInfo = new String(WxPKCS7Encoder.decode(resultByte));
				groupInfoVO = JSONObject.parseObject(groupInfo, WeChatGroupInfoVO.class);
			}
		} catch (Exception e) {
			throw new FLException(910131, "获取群信息失败");
		}

		return groupInfoVO;
	}

	@Override
	public WeChatPhoneInfoVO queryPhoneInfo(String code, String company) throws FLException {

		// 获取 AccessToken
		String accessToken = accessTokenService.queryAccessToken(company).getAccesstoken();

		// 获取微信 API 配置
		SystemConfigPO wapi = systemConfigDao.querySystemConfig("WECHAT_WXAPI_PATH_STR");

		String url = String.format(WeChatApi.WXAPI_GET_PHONE_INFO_STR, wapi.getValue(), accessToken);

		Map<String, String> params = new HashMap<String, String>();
		params.put("code", code);

		JSONObject response = HttpHelper.httpPost(url, params);

		WeChatPhoneInfoVO phoneInfoVO = null;

		if (response == null) {
			throw new FLException(910117, "获取用户信息失败");
		}

		if (response.containsKey("errcode") && response.getInteger("errcode") != 0) {
			log.warn("Get user info failed, response: {}", response.toJSONString());
			throw new FLException(910117, "获取用户信息失败");
		}

		phoneInfoVO = JSONObject.parseObject(JSONObject.toJSONString(response.get("phone_info")), WeChatPhoneInfoVO.class);

		return phoneInfoVO;
	}

	// noRollbackFor FLException: 业务拒绝(未绑定/停用)时提交事务, 失败审计随之落库(此时尚未签发令牌);
	// 非预期异常在 catch 中显式标记回滚, 避免已签发令牌在报错时被提交
	@Override
	@Transactional(rollbackFor = Exception.class, noRollbackFor = FLException.class)
	public void saveWxOpenUnion(WeChatOpenUnionPO wxOpenUnion) throws FLException {

		if (wxOpenUnion == null || wxOpenUnion.getOpenId() == null || "".equals(wxOpenUnion.getOpenId()) || wxOpenUnion.getUnionId() == null || "".equals(wxOpenUnion.getUnionId())) {
			throw new FLException(110040, "请求参数格式不正确");
		}

		// 已绑定的 openId 不覆盖不重复插入(防伪造请求改写既有绑定, 也防同 openId 多行致按 openId 查询歧义)
		if (weChatOpenUnionDao.queryWeChatOpenUnion(wxOpenUnion.getOpenId()) != null) {
			return;
		}

		// 只取四个业务字段新建, 忽略客户端传入的主键 wouId 等(防参数绑定改写任意行)
		weChatOpenUnionDao.save(new WeChatOpenUnionPO(wxOpenUnion.getUnionId(), wxOpenUnion.getOpenId(), wxOpenUnion.getType(), wxOpenUnion.getCompany()));
	}

	// 类级 readOnly=true 的方法级覆盖: 本方法含 issue 令牌签发/免登审计落库/自调用 makeSession 的 session 落库,
	// 只读事务下这些写全被静默吞(FlushMode=MANUAL), 与 LoginServiceImpl.changeAuthCode 同款雷
	@Transactional(rollbackFor = Exception.class)
	public String loginByCode(String code, String company, String loginIp, String userAgent) throws FLException {

		String ip = loginIp == null ? "" : loginIp;

		// 分步错误码: 每步非预期异常映射独立码并记堆栈(带 step 标记), 返回码即可定位失败环节, 不向客户端暴露异常细节
		String step = "makeSession";

		try {

			// wx 一次性 code → openId/unionId(makeSession 内含 session 落库与 company 解码)
			WeChatUserInfoVO userInfoVO = makeSession(code, company);

			// code 无效/已用(微信 errcode)或小程序未绑定开放平台(无 unionid)
			if (userInfoVO == null || userInfoVO.getUnionid() == null) {
				throw new FLException(910144, "微信登录凭证无效或未获取到UnionID");
			}

			String unionId = userInfoVO.getUnionid();

			// unionId → 绑定工号(hades.puser, 与 ISV queryPuser 同源); 只取启用绑定, 多行取最新, 结果确定
			// 未绑定/绑定禁用走专用码 910140 — 首次使用需在首页以账号密码登录建立绑定(index→addPuser, 不经本接口),
			// 前端凭该码引导用户去绑定页; 与停用账号(110004)区分, 避免误导
			step = "queryBind";

			WeChatUserBindPO bindPO = weChatUserBindDao.queryEnabledWeChatUserBind(unionId);

			if (bindPO == null || bindPO.getUserId() == null) {
				recordLoginFail("wxapp:unbound", ip, unionId, 910140, "微信账号未绑定");
				throw new FLException(910140, "微信账号未绑定,请先在首页使用账号密码登录完成绑定");
			}

			step = "queryUser";

			UserPO userPO = userDao.queryUserByUserId(bindPO.getUserId());

			if (userPO == null || userPO.getStatus() != UserPO.STATUS_ONJOB_INT || userPO.getRole() == null) {
				recordLoginFail(bindPO.getUserId(), ip, unionId, 110004, "该用户不能登陆系统");
				throw new FLException(110004, "该用户不能登陆系统");
			}

			step = "issueToken";

			Authentication authentication = new Authentication(userPO.getUserId(), userPO.getCurrentName(), userPO.getRole().getRid(), new Date().getTime(), true, userPO.getCompany(), userPO.getFreedom());

			String token = authTokenService.issue(authentication, AuthTokenPO.CLIENT_MINI_INT, ip, userAgent);

			// 免登审计(消除小程序免登无登录日志盲区)
			step = "recordLogin";

			LoginLogVO loginLogVO = new LoginLogVO(userPO.getUserId(), ip, DateUtil.getDateToTimestamp(new Date()));
			loginLogVO.setOperateType(LoginLogPO.OPERATETYPE_WXAPP);
			loginLogVO.setCompanyId(userPO.getCompany());
			loginLogService.recordLogin(loginLogVO, true, null, null);

			return token;

		} catch (FLException e) {
			// 失败审计(recordLogin 参与本事务)若内部异常会置全局 rollback-only, 此时 noRollbackFor 照常提交将抛
			// UnexpectedRollbackException → Action 兜底 110000, 业务码(910140/110004)丢失; 改标本地回滚, 静默回滚并保留业务码
			org.springframework.transaction.TransactionStatus status = TransactionAspectSupport.currentTransactionStatus();

			if (status.isRollbackOnly()) {
				status.setRollbackOnly();
			}

			throw e;
		} catch (Exception e) {
			// 显式标记本地回滚: 参与事务(issue/recordLogin)抛异常已置全局 rollback-only, 不标本地回滚则提交时抛
			// UnexpectedRollbackException, 越过本方法的错误码映射在 Action 兜底成 110000
			TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
			log.error("loginByCode failed step={}", step, e);
			throw new FLException(stepErrorCode(step), "系统繁忙,请稍后重试(" + step + ")");
		}

	}

	private static int stepErrorCode(String step) {

		if ("makeSession".equals(step)) {
			return 910141;
		} else if ("queryBind".equals(step)) {
			return 910145;
		} else if ("queryUser".equals(step)) {
			return 910146;
		} else if ("issueToken".equals(step)) {
			return 910147;
		} else if ("recordLogin".equals(step)) {
			return 910148;
		} else if ("consumeBind".equals(step)) {
			return 910152;
		} else if ("savePuser".equals(step)) {
			return 910153;
		}

		return 110000;
	}

	/**
	 * 免登失败审计: traceId 只记 unionId 尾 8 位(可关联排查, 不落完整标识); 审计失败不影响主流程
	 */
	private void recordLoginFail(String loginId, String ip, String unionId, int errorCode, String errorMsg) {

		try {
			LoginLogVO loginLogVO = new LoginLogVO(loginId, ip, DateUtil.getDateToTimestamp(new Date()));
			loginLogVO.setOperateType(LoginLogPO.OPERATETYPE_WXAPP);
			loginLogVO.setTraceId("unionid:" + unionId.substring(Math.max(0, unionId.length() - 8)));
			loginLogService.recordLogin(loginLogVO, false, errorCode, errorMsg);
		} catch (Throwable t) {
			log.warn("loginByCode fail-audit error", t);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String createBindTokenImage(String userId, int companyId, String ip) throws FLException {

		// 在职校验(绑定授权对象必须是在编员工)
		UserPO userPO = userDao.queryUserByUserId(userId);

		if (userPO == null || userPO.getStatus() != UserPO.STATUS_ONJOB_INT) {
			throw new FLException(110004, "该用户不能登陆系统");
		}

		// 签发一次性绑定令牌(5分钟, 服务端落 SHA-256, 客户端不可指定 userId)
		String bindToken;

		try {
			bindToken = bindTokenService.create(userId, ip);
		} catch (FLException e) {
			throw e;
		} catch (Exception e) {
			log.error("createBindToken failed uid={}", userId, e);
			throw new FLException(110000, "系统繁忙,请稍后重试");
		}

		// 调微信生成小程序码(scene=bindToken); 任何失败都抛出, 整个事务回滚, 令牌行不落库, 无需另行回收
		// 日志只记工号, 不记 bindToken 原文(原文即授权凭证)
		try {
			return getWxaCodeBase64(bindToken, companyId);
		} catch (FLException e) {
			log.error("getWxaCode failed uid={} code={} msg={}", userId, e.getCode(), e.getErrorMessage());
			throw e;
		} catch (Exception e) {
			log.error("getWxaCode failed uid={}", userId, e);
			throw new FLException(910154, "生成小程序码失败,请稍后重试");
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class, noRollbackFor = FLException.class)
	public String loginByBindToken(String code, String bindToken, String company, String loginIp, String userAgent) throws FLException {

		String step = "makeSession";

		try {

			// wx code → openId/unionId
			WeChatUserInfoVO userInfoVO = makeSession(code, company);

			if (userInfoVO == null || userInfoVO.getUnionid() == null) {
				throw new FLException(910144, "微信登录凭证无效或未获取到UnionID");
			}

			String unionId = userInfoVO.getUnionid();

			// bindToken 校验(一次性/未过期) → 关联工号(服务端落库, 客户端不可指定)
			step = "consumeBind";

			String userId = bindTokenService.consume(bindToken);

			step = "queryUser";

			UserPO userPO = userDao.queryUserByUserId(userId);

			if (userPO == null || userPO.getStatus() != UserPO.STATUS_ONJOB_INT || userPO.getRole() == null) {
				recordLoginFail(userId, loginIp, unionId, 110004, "该用户不能登陆系统");
				throw new FLException(110004, "该用户不能登陆系统");
			}

			// 写 puser 绑定: 本微信已启用绑定到其他工号则拒绝;
			// 一个工号只保留一个绑定 — 先按工号删除旧绑定再写入(与 addUserBind 同口径), 防止被旁人扫码后悄悄多出一个长期免登的微信
			step = "savePuser";

			WeChatUserBindPO exists = weChatUserBindDao.queryEnabledWeChatUserBind(unionId);

			if (exists != null && !userId.equals(exists.getUserId())) {
				recordLoginFail(userId, loginIp, unionId, 910151, "该微信已绑定其他工号");
				throw new FLException(910151, "该微信已绑定其他工号");
			}

			weChatUserBindDao.deleteWeChatUserBind(userId);
			weChatUserBindDao.save(new WeChatUserBindPO(unionId, userId));

			log.info("puser bind by token uid={} unionId=...{}", userId, unionId.length() > 8 ? unionId.substring(unionId.length() - 8) : unionId);

			// 签发小程序 T1-
			step = "issueToken";

			Authentication authentication = new Authentication(userPO.getUserId(), userPO.getCurrentName(), userPO.getRole().getRid(), new Date().getTime(), true, userPO.getCompany(), userPO.getFreedom());

			String token = authTokenService.issue(authentication, AuthTokenPO.CLIENT_MINI_INT, loginIp, userAgent);

			// 免登审计
			step = "recordLogin";

			LoginLogVO loginLogVO = new LoginLogVO(userPO.getUserId(), loginIp == null ? "" : loginIp, DateUtil.getDateToTimestamp(new Date()));
			loginLogVO.setOperateType(LoginLogPO.OPERATETYPE_WXAPP);
			loginLogVO.setCompanyId(userPO.getCompany());
			loginLogService.recordLogin(loginLogVO, true, null, null);

			return token;

		} catch (FLException e) {

			org.springframework.transaction.TransactionStatus status = TransactionAspectSupport.currentTransactionStatus();

			if (status.isRollbackOnly()) {
				status.setRollbackOnly();
			}

			throw e;

		} catch (Exception e) {

			TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
			log.error("loginByBindToken failed step={}", step, e);
			throw new FLException(stepErrorCode(step), "系统繁忙,请稍后重试(" + step + ")");
		}

	}

	/**
	 * 调微信 getwxacodeunlimit 生成小程序码(POST JSON, 成功响应为图片字节, 失败为 JSON)
	 * access_token 用小程序自身的 stable_token(WECHAT_APPID_1/SECRET_1), 不用 hades.waccesstoken(不分应用类型, 可能是公众号的)
	 */
	private String getWxaCodeBase64(String scene, int companyId) throws Exception {

		String accessToken = queryMiniStableToken(companyId);

		String url = String.format(WeChatApi.WAAPI_GET_WXA_CODE_UNLIMIT_STR, apiBase(), accessToken);

		JSONObject body = new JSONObject();
		body.put("page", "pages/index/index");
		body.put("scene", scene);
		body.put("width", 280);
		body.put("check_path", false);

		byte[] image = postJson(url, body.toJSONString());

		// 失败响应为 JSON(以 { 开头), 成功为图片二进制
		if (image.length == 0 || image[0] == '{') {

			JSONObject error = image.length == 0 ? new JSONObject() : JSONObject.parseObject(new String(image, "UTF-8"));
			Integer errcode = error.getInteger("errcode");

			// 令牌失效(40001 无效 / 42001 过期)时丢弃缓存, 下次重新获取
			if (errcode != null && (errcode == 40001 || errcode == 42001)) {
				MINI_TOKEN_CACHE.remove(companyId);
			}

			log.error("getWxaCode error company={} errcode={} errmsg={}", companyId, errcode, error.getString("errmsg"));
			throw new FLException(910154, "生成小程序码失败,请稍后重试");
		}

		return Base64.encodeBase64String(image);
	}

	/**
	 * 小程序 stable_token(cgi-bin/stable_token, force_refresh=false):
	 * 与 cgi-bin/token 获取的凭证相互隔离, 不会顶掉外部系统正在用的 access_token; 多节点各自获取得到同一枚
	 */
	private String queryMiniStableToken(int companyId) throws Exception {

		long now = System.currentTimeMillis();

		CachedToken cached = MINI_TOKEN_CACHE.get(companyId);

		if (cached != null && cached.expireAt > now) {
			return cached.token;
		}

		SystemConfigPO appid = systemConfigDao.querySystemConfig("WECHAT_APPID_1", companyId);
		SystemConfigPO appsecret = systemConfigDao.querySystemConfig("WECHAT_SECRET_1", companyId);

		if (appid == null || appsecret == null || appid.getValue() == null || appsecret.getValue() == null) {
			log.error("wechat mini config missing: company={} hasAppid={} hasSecret={}", companyId, appid != null, appsecret != null);
			throw new FLException(910142, "小程序配置缺失,请检查 WECHAT_APPID_1/WECHAT_SECRET_1");
		}

		JSONObject body = new JSONObject();
		body.put("grant_type", "client_credential");
		body.put("appid", appid.getValue());
		body.put("secret", appsecret.getValue());
		body.put("force_refresh", false);

		// 不走 HttpHelper: 其成功响应(无 errcode)也会整段打日志, 会把 access_token 写进日志
		byte[] raw = postJson(String.format(WeChatApi.WXAPI_GET_STABLE_TOKEN_STR, apiBase()), body.toJSONString());

		JSONObject response = raw.length == 0 ? new JSONObject() : JSONObject.parseObject(new String(raw, "UTF-8"));

		String token = response.getString("access_token");

		if (token == null) {
			log.error("stable_token failed company={} errcode={} errmsg={}", companyId, response.get("errcode"), response.get("errmsg"));
			throw new FLException(910154, "生成小程序码失败,请稍后重试");
		}

		long expiresIn = response.getLongValue("expires_in");

		if (expiresIn <= 0) expiresIn = 7200;

		// 提前 5 分钟过期, 留出刷新余量
		MINI_TOKEN_CACHE.put(companyId, new CachedToken(token, now + Math.max(60L, expiresIn - 300L) * 1000L));

		return token;
	}

	/**
	 * 微信 API 根地址(去掉结尾斜杠, 避免拼出 //cgi-bin 之类的双斜杠)
	 */
	private String apiBase() throws FLException {

		SystemConfigPO wapi = systemConfigDao.querySystemConfig("WECHAT_WXAPI_PATH_STR");

		if (wapi == null || wapi.getValue() == null) {
			throw new FLException(910142, "小程序配置缺失,请检查 WECHAT_WXAPI_PATH_STR");
		}

		String base = wapi.getValue().trim();

		while (base.endsWith("/")) {
			base = base.substring(0, base.length() - 1);
		}

		return base;
	}

	/**
	 * POST JSON 并读回原始字节; 非 200 抛异常(异常信息不含 URL, URL 里带 access_token)
	 */
	private static byte[] postJson(String url, String body) throws Exception {

		java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();

		try {
			conn.setRequestMethod("POST");
			conn.setDoOutput(true);
			conn.setConnectTimeout(10000);
			conn.setReadTimeout(15000);
			conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

			java.io.OutputStream os = conn.getOutputStream();

			try {
				os.write(body.getBytes("UTF-8"));
				os.flush();
			} finally {
				os.close();
			}

			int status = conn.getResponseCode();

			if (status != 200) {
				throw new java.io.IOException("wechat http status " + status);
			}

			java.io.InputStream in = conn.getInputStream();
			java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();

			try {
				byte[] buffer = new byte[4096];
				int len;

				while ((len = in.read(buffer)) != -1) {
					out.write(buffer, 0, len);
				}
			} finally {
				in.close();
			}

			return out.toByteArray();
		} finally {
			conn.disconnect();
		}
	}

	@Override
	// 类级 readOnly=true 的方法级覆盖: session 清理删除为写操作
	@Transactional(rollbackFor = Exception.class)
	public int deleteSession() {
		// 删除过期的 session（超过 24 小时的）
		long expireTime = new Date().getTime() - (24 * 60 * 60 * 1000);
		return weChatAppSessionDao.deleteWeChatAppSession(expireTime);
	}

}

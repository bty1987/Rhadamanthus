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

import com.fanglin.utils.DateUtil;

/**
 * 微信小程序服务实现
 */
@Service("weChatAppService")
@Transactional(readOnly = true)
public class WeChatAppServiceImpl implements WeChatAppService {

	private static final Logger log = LoggerFactory.getLogger(WeChatAppServiceImpl.class);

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
	@Transactional(rollbackFor = Exception.class, noRollbackFor = FLException.class)
	public String createBindTokenImage(String userId, int companyId, String ip) throws FLException {

		// 在职校验(绑定授权对象必须是在编员工)
		UserPO userPO = userDao.queryUserByUserId(userId);

		if (userPO == null || userPO.getStatus() != UserPO.STATUS_ONJOB_INT) {
			throw new FLException(110004, "该用户不能登陆系统");
		}

		// 签发一次性绑定令牌(30分钟, 服务端落 SHA-256, 客户端不可指定 userId)
		String bindToken;

		try {
			bindToken = bindTokenService.create(userId, ip);
		} catch (Exception e) {
			log.error("createBindToken failed uid={}", userId, e);
			throw new FLException(110000, "系统繁忙,请稍后重试");
		}

		// 调微信生成小程序码(scene=bindToken), 失败则回收令牌并明确报错
		String imageBase64;

		try {
			imageBase64 = getWxaCodeBase64(bindToken, FormatUtil.encodeCompany(companyId));
		} catch (Exception e) {
			log.error("getWxaCode failed bindToken={}", bindToken, e);
			try {
				bindTokenService.recycle(bindToken);
			} catch (Exception recycleError) {
				log.warn("recycle bindToken failed", recycleError);
			}
			throw new FLException(110000, "系统繁忙,请稍后重试");
		}

		return imageBase64;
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

			// 写 puser 绑定(unionId↔userId, 已绑定则幂等校验一致)
			step = "savePuser";

			WeChatUserBindPO exists = weChatUserBindDao.queryWeChatUserBind(unionId);

			if (exists == null) {
				weChatUserBindDao.save(new WeChatUserBindPO(unionId, userId));
			} else if (!userId.equals(exists.getUserId())) {
				recordLoginFail(userId, loginIp, unionId, 910151, "该微信已绑定其他工号");
				throw new FLException(910151, "该微信已绑定其他工号");
			}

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
	 */
	private String getWxaCodeBase64(String scene, String company) throws Exception {

		String accessToken = accessTokenService.queryAccessToken(company).getAccesstoken();

		SystemConfigPO wapi = systemConfigDao.querySystemConfig("WECHAT_WXAPI_PATH_STR");

		if (wapi == null || wapi.getValue() == null) {
			throw new FLException(910142, "小程序配置缺失,请检查 WECHAT_WXAPI_PATH_STR");
		}

		String url = String.format(WeChatApi.WAAPI_GET_WXA_CODE_UNLIMIT_STR, wapi.getValue(), accessToken);

		java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();

		java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
		conn.setRequestMethod("POST");
		conn.setDoOutput(true);
		conn.setConnectTimeout(10000);
		conn.setReadTimeout(15000);
		conn.setRequestProperty("Content-Type", "application/json");

		String body = String.format("{\"page\":\"pages/index/index\",\"scene\":\"%s\",\"width\":280,\"check_path\":false}", scene.replace("\\", "\\\\"));

		java.io.OutputStream os = conn.getOutputStream();
		os.write(body.getBytes("UTF-8"));
		os.flush();
		os.close();

		java.io.InputStream in = conn.getInputStream();

		byte[] buffer = new byte[4096];
		int len;

		while ((len = in.read(buffer)) != -1) {
			out.write(buffer, 0, len);
		}

		in.close();
		conn.disconnect();

		byte[] image = out.toByteArray();

		// 失败响应为 JSON(以 { 开头), 成功为图片二进制
		if (image.length > 0 && image[0] == '{') {
			String error = new String(image, "UTF-8");
			log.error("getWxaCode error response: {}", error);
			throw new FLException(110000, "系统繁忙,请稍后重试");
		}

		return org.apache.commons.codec.binary.Base64.encodeBase64String(image);
	}

	@Override
	public int deleteSession() {
		// 删除过期的 session（超过 24 小时的）
		long expireTime = new Date().getTime() - (24 * 60 * 60 * 1000);
		return weChatAppSessionDao.deleteWeChatAppSession(expireTime);
	}

}

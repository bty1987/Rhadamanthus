/**
 * @File Name	: LoginAction.java
 * @Package		：com.fanglin.action 
 * @Version		: 1.0
 * @Date		: 2014-7-7
 * @Copyright	: Copyright Creators 2014
 * @Author		: bty1987
 * @Email		: 
 * Describing	: 登陆相关action
 */

package com.fanglin.common.action;

import java.util.Date;
import java.util.Deque;
import java.util.LinkedList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.common.service.LoginService;
import com.fanglin.common.service.UsedSecurityCodeService;
import com.fanglin.information.service.SmsCodeService;
import com.fanglin.core.action.BaseListAction;
import com.fanglin.core.interceptor.AuthResolver;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.AESHelper;
import com.fanglin.core.security.AuthKeyManager;
import com.fanglin.core.security.SensitiveDataHelper;
import com.fanglin.core.security.Sha256Helper;
import com.fanglin.core.vo.Authentication;
import com.fanglin.factory.po.AuthTokenPO;
import com.fanglin.factory.service.AuthTokenService;
import com.fanglin.log.service.LoginLogService;
import com.fanglin.log.vo.LoginLogVO;
import com.fanglin.personel.po.UserPO;
import com.fanglin.personel.service.UserService;
import com.fanglin.personel.vo.UserVO;
import com.fanglin.system.service.SystemConfigService;
import com.fanglin.system.vo.SystemConfigVO;
import com.fanglin.system.service.CompanyService;
import com.fanglin.system.service.impl.CompanyServiceImpl;
import com.fanglin.system.vo.CompanyVO;
import com.fanglin.utils.Constant;
import com.fanglin.utils.CookieUtil;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.IPUtil;
import com.fanglin.utils.LogUtils;
import com.fanglin.utils.SystemConfig;

@ParentPackage("base")
@Namespace("/")
@Controller
public class LoginAction extends BaseListAction {

	private static final long serialVersionUID = 597878314944213650L;

	// AUTHCODE 路径失败限速: 同ip 5分钟内失败≥5次直接拒绝(内存版,单实例部署;按ip聚合防爆破/防码枚举)
	private static final Map<String, Deque<Long>> AUTH_FAIL_LOG = new ConcurrentHashMap<String, Deque<Long>>();

	private static final int AUTH_FAIL_LIMIT = 5;

	private static final long AUTH_FAIL_WINDOW = 5 * 60 * 1000L;

	private static boolean isAuthRateLimited(String ip) {

		Deque<Long> fails = AUTH_FAIL_LOG.get(ip);

		if (fails == null) {
			return false;
		}

		long now = System.currentTimeMillis();

		synchronized (fails) {

			while (!fails.isEmpty() && now - fails.peekFirst() > AUTH_FAIL_WINDOW) {
				fails.pollFirst();
			}

			return fails.size() >= AUTH_FAIL_LIMIT;
		}
	}

	private static void recordAuthFail(String ip) {

		if (AUTH_FAIL_LOG.size() > 10000) {
			AUTH_FAIL_LOG.clear(); // 防极端源ip数撑爆内存,清空仅影响限速计数
		}

		Deque<Long> fails = AUTH_FAIL_LOG.get(ip);

		if (fails == null) {

			fails = new LinkedList<Long>();

			Deque<Long> old = ((ConcurrentHashMap<String, Deque<Long>>) AUTH_FAIL_LOG).putIfAbsent(ip, fails);

			if (old != null) {
				fails = old;
			}
		}

		synchronized (fails) {
			fails.addLast(System.currentTimeMillis());
		}
	}

	private static void clearAuthFail(String ip) {
		AUTH_FAIL_LOG.remove(ip);
	}

	protected Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private UserService userService;

	@Autowired
	private SystemConfigService systemConfigService;

	@Autowired
	private CompanyService companyService;

	@Autowired
	private LoginService loginService;

	@Autowired
	private LoginLogService loginLogService;

	@Autowired
	private AuthTokenService authTokenService;

	@Autowired
	private UsedSecurityCodeService usedSecurityCodeService;

	@Autowired
	private SmsCodeService smsCodeService;

	private String authentication;

	/** doLogin 响应: true=本次登录须短信二验(令牌为短信待验令牌, 须 sendSmsCode/verifySmsCode 换发正常令牌) */
	private boolean smsVerify;

	/** doLogin 响应(2026-12-09): true=受限令牌(默认/弱/临时密码账号, 仅放行改密白名单)——前端零二次请求直判跳改密页 */
	private boolean restricted;

	private UserVO user;

	private String current;

	private String company;

	@Action(value = "doLogin", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String doLogin() {

		String inputCode = request.getParameter("verifyCode");
		String loginId = request.getParameter("userId");
		String password = request.getParameter("password");
		String securityCode = request.getParameter("securityCode");
		String ip = IPUtil.getIpAddr(request);

		// Phase 8: 统一登录日志上下文（含 operateType/resultState 等新字段）
		LoginLogVO loginLogVO = new LoginLogVO(loginId, ip, DateUtil.getDateToTimestamp(new Date()));
		loginLogVO.setOperateType(com.fanglin.log.po.LoginLogPO.OPERATETYPE_PASSWORD);

		try {

			// P1a(2026-12-03): 同 IP 失败限速扩展至 doLogin — 12-03 攻击者 90 次/日的撞库节奏, uid 维度
			// 防爆破(isCanLogin)拦不住多账号横扫, IP 维度兜底
			if (isAuthRateLimited(ip)) {
				throw new FLException(110003, "密码输入错误次数过多,拒绝登陆");
			}

			if (SystemConfig.getString("disable") != null && !SystemConfig.getString("disable").equals(loginId)) {
				throw new FLException(110018, "平台暂停使用");
			}

			// P1b(2026-12-03): 验证码密文改 verifyKey 域解密(queryVode 同步), 与会话/数据密钥分离;
			// 且 securityCode 经客户端透传, 必须一次性消费 — 同密文二次提交直接拒(防重放)
			String verifyCode = AESHelper.decrypt(securityCode, AuthKeyManager.getVerifyKey(), AuthKeyManager.getVerifyIv());

			if (verifyCode == null) {
				throw new FLException(110001, "验证码错误");
			}

			String securityCodeHash = Sha256Helper.sha256Hex(securityCode);

			if (usedSecurityCodeService.isConsumed(securityCodeHash)) {
				throw new FLException(110001, "验证码错误");
			}

			usedSecurityCodeService.record(securityCodeHash);

			if (!verifyCode.equals(inputCode)) {
				throw new FLException(110001, "验证码错误");
			}

			// Phase 8: 预检查防爆破（快速拒绝已锁定用户，避免消耗 DB 查询）
			int times = loginLogService.isCanLogin(loginLogVO);
			if (times == -1) {
				throw new FLException(110003, "密码输入错误次数过多,拒绝登陆");
			}

			UserVO user = null;

			if (password != null && !password.trim().isEmpty()) {
				// 密码验证(前端提交 MD5(密码), 服务端 normalize 归一; 挑战-响应死代码已删, 方案§3.8)
				user = userService.validateUser(loginId, password);
			} else {
				throw new FLException(110002, "请提供密码");
			}

			if (user == null) {
				// Phase 8: 原子化写入失败日志（FOR UPDATE 串行化，防并发爆破）
				int remain = loginLogService.recordLogin(loginLogVO, false, 110002, "用户名或者密码错误");
				String errorMessage = String.format("用户名或者密码错误,还可以尝试%s次输入", String.valueOf(remain));
				throw new FLException(110002, errorMessage);
			}

			if ((user.getIsLogin() & UserPO.ISLOGIN_FIP_INT) != UserPO.ISLOGIN_FIP_INT) {
				throw new FLException(110004, "该用户不能登陆系统");
			}

			companyService.validateCompany(new CompanyVO(CompanyServiceImpl.encode(Integer.parseInt(user.getCompanys()))));

			Authentication authenticationUtil = new Authentication(user.getUserId(), user.getCurrentName(), user.getRole().getRid(), (new Date()).getTime(), false, Integer.parseInt(user.getCompanys()), user.getFreedom());

			// P2b(2026-12-03): 登录签发 T1- 服务端可吊销令牌(authtoken 表, 改密即全踢)替代自包含加密串;
			// 移动 UA 走 7d 滑动档, PC 30min 滑动/12h 硬顶; cookie maxAge 与硬顶对齐(空闲判定在服务端滑动窗口)
			String userAgent = request.getHeader("User-Agent");
			boolean mobile = userAgent != null && userAgent.contains("Mobile");

			// 密码加固§3.4: 默认密码(validateUser 标记 resetPassword)或 pwdreset=1(弱/临时密码) → 受限令牌, 仅限改密白名单
			boolean restricted = "resetPassword".equals(user.getPassword()) || Boolean.TRUE.equals(user.getPwdreset());

			// 登录短信二验(sysconfig loginSmsVerify): off=不验(缺省) / mobile=移动端登录须验 / all=全部须验;
			// 须验时签发短信待验令牌, 仅可发码/验码/退出, verifySmsCode 通过换发正常令牌
			String ua = request.getHeader("User-Agent");
			boolean microMessenger = ua != null && ua.contains("MicroMessenger");

			smsVerify = requireSmsVerify(microMessenger, mobile, user, loginId);

			authentication = authTokenService.issue(authenticationUtil, mobile ? AuthTokenPO.CLIENT_H5_INT : AuthTokenPO.CLIENT_PC_INT, ip, userAgent, restricted, smsVerify);

			// restricted 位随响应回传(2026-12-09): 前端登录成功即直判, 免二次探测请求(时序/字段差异不再可能跑偏)
			this.restricted = restricted;

			// 并行期 httpOnly=false: 前端(login.js 写 Cookie / index.html 读 window.authentication / nw.js 初始化)依赖 JS 可读写同名 Cookie,
			// HttpOnly 会使 JS 写入被浏览器拒绝、读取为空; 令牌本身已随 JSON 返回给 JS, HttpOnly 增益有限。P4 前端 Header 化后再开启
			CookieUtil.addCookie(response, Constant.COOKIE_AUTHENTICATION, authentication, mobile ? 30 * 24 * 60 * 60 : 12 * 60 * 60, false);

			// Phase 8: 原子化写入成功日志（同时写 successFlag=1 和 resultState=0）
			loginLogVO.setCompanyId(Integer.parseInt(user.getCompanys()));
			loginLogService.recordLogin(loginLogVO, true, null, null);

			// P1a: 登录成功清除 IP 失败计数
			clearAuthFail(ip);
		} catch (FLException e) {
			setErrorCode(e.getCode());
			setErrorMsg(e.getErrorMessage());

			// P1a: 登录相关失败计入 IP 限速(验证码错/密码错/锁定)
			if (e.getCode() == 110001 || e.getCode() == 110002 || e.getCode() == 110003) {
				recordAuthFail(ip);
			}

			// Phase 8: FLException 也记录到登录日志（除已记录的 110002/110004 外）
			// 避免重复记录：110002 已在上方 recordLogin 记录
			if (e.getCode() != 110002 && e.getCode() != 110003) {
				try {
					loginLogService.recordLogin(loginLogVO, false, e.getCode(), e.getErrorMessage());
				} catch (Throwable ignore) {
				}
			}
		} catch (Exception e) {

			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");

			// Phase 8: 系统异常也记录到登录日志（resultState=2 异常）
			try {
				loginLogVO.setResultState(com.fanglin.log.po.LoginLogPO.RESULTSTATE_ERROR);
				loginLogService.recordLogin(loginLogVO, false, 110000, "系统繁忙,请稍后重试");
			} catch (Throwable ignore) {
			}

			LogUtils.logging(logger, e, "doLogin", "common", ip);
		}

		return SUCCESS;
	}

	/**
	 * 免密短信登录发码(2026-12-07): 手机号+图形验证码 → 向绑定手机发登录验证码, 无需先密码登录;
	 * 图形验证码校验与 doLogin 同款(verifyKey 域解密+一次性消费防重放), 防脚本轰炸短信通道;
	 * 频控/日限/IP限速/用户定位在 SmsCodeService
	 */
	@Action(value = "sendSmsCodeForLogin", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String sendSmsCodeForLogin() throws Exception {

		String phone = request.getParameter("phone");
		String inputCode = request.getParameter("verifyCode");
		String securityCode = request.getParameter("securityCode");

		String verifyCode = AESHelper.decrypt(securityCode, AuthKeyManager.getVerifyKey(), AuthKeyManager.getVerifyIv());

		if (verifyCode == null) {
			throw new FLException(110001, "验证码错误");
		}

		String securityCodeHash = Sha256Helper.sha256Hex(securityCode);

		if (usedSecurityCodeService.isConsumed(securityCodeHash)) {
			throw new FLException(110001, "验证码错误");
		}

		usedSecurityCodeService.record(securityCodeHash);

		if (!verifyCode.equals(inputCode)) {
			throw new FLException(110001, "验证码错误");
		}

		smsCodeService.sendSmsCodeForLogin(phone, IPUtil.getIpAddr(request));

		return SUCCESS;
	}

	/**
	 * 免密短信登录: 手机号+短信验证码 → 直接签发 T1- 令牌(无需密码);
	 * 照 doLogin 风格本地 catch(LoginAction 在登录类豁免清单): 失败记登录日志+IP 限速, 成功写 Cookie+成功日志
	 */
	@Action(value = "loginBySmsCode", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String loginBySmsCode() {

		String phone = request.getParameter("phone");
		String code = request.getParameter("code");
		String ip = IPUtil.getIpAddr(request);

		// loginlog 是明文审计表: 手机号按前三后四掩码落库(对齐客户电话脱敏口径), 库中不落全号;
		// 非 11 位输入原样记录(与 doLogin loginId 原样行为一致, 垃圾串无脱敏意义)
		String maskedPhone = phone != null && phone.length() == 11 ? phone.substring(0, 3) + "****" + phone.substring(7) : phone;

		LoginLogVO loginLogVO = new LoginLogVO(maskedPhone, ip, DateUtil.getDateToTimestamp(new Date()));
		loginLogVO.setOperateType(com.fanglin.log.po.LoginLogPO.OPERATETYPE_AUTHCODE);

		try {

			if (isAuthRateLimited(ip)) {
				throw new FLException(110003, "密码输入错误次数过多,拒绝登陆");
			}

			String userAgent = request.getHeader("User-Agent");

			authentication = smsCodeService.loginBySmsCode(phone, code, ip, userAgent);

			// Cookie 与 doLogin 同款(并行期 httpOnly=false); 小程序不依赖 Cookie, 采用响应令牌
			boolean mobile = userAgent != null && userAgent.contains("Mobile");
			CookieUtil.addCookie(response, Constant.COOKIE_AUTHENTICATION, authentication, mobile ? 30 * 24 * 60 * 60 : 12 * 60 * 60, false);

			clearAuthFail(ip);
			loginLogService.recordLogin(loginLogVO, true, null, null);
		} catch (FLException e) {
			setErrorCode(e.getCode());
			setErrorMsg(e.getErrorMessage());

			// 验码错/限速计入 IP 失败限速(110004 用户定位拒绝不计, 可能是未绑定正常员工)
			if (e.getCode() == 110003 || e.getCode() == 330010) {
				recordAuthFail(ip);
			}

			try {
				loginLogService.recordLogin(loginLogVO, false, e.getCode(), e.getErrorMessage());
			} catch (Throwable ignore) {
			}
		} catch (Exception e) {
			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");

			try {
				loginLogVO.setResultState(com.fanglin.log.po.LoginLogPO.RESULTSTATE_ERROR);
				loginLogService.recordLogin(loginLogVO, false, 110000, "系统繁忙,请稍后重试");
			} catch (Throwable ignore) {
			}

			LogUtils.logging(logger, e, "loginBySmsCode", "common", ip);
		}

		return SUCCESS;
	}

	/**
	 * 受限会话免旧密改密(2026-12-09): 免密短信登录的默认/弱密码账号拿受限令牌后, 小程序端无旧密码可输,
	 * 走本通道改密——四道安全闸: ①仅受限令牌(正常令牌一律拒, 防扩权); ②短信验码二次确认手机持有权
	 * (码发往会话用户绑定手机, 服务端解出, 不信任前端传参); ③新密码强度校验(服务端); ④改密成功全踢令牌重登解除;
	 * 照 loginBySmsCode 家法本地 catch(LoginAction 登录类豁免清单)
	 */
	@Action(value = "changePasswordForRestricted", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String changePasswordForRestricted() {

		String newPassword = request.getParameter("newPassword");
		String code = request.getParameter("code");
		String ip = IPUtil.getIpAddr(request);

		try {

			Authentication authenticationUtil = authentication();

			String userId = authenticationUtil.getUserId();

			UserVO userVO = userService.queryUserByUserId(new UserVO(userId));

			// 闸1: 仅强制改密中的账号——受限令牌, 或账号 pwdreset=1(2026-12-11: 钉钉/企微免登 issueTokenForUser
			// 签发的是正常令牌, 但 pwdreset=1 时首页 index.js 同样引导到 password-change.html, 原先只认令牌受限位
			// 致这类用户走短信改密恒报 110050); 已正常改过密的账号仍无免旧密改密资格(防扩权), 且在发短信验码前拦下
			if (!authenticationUtil.isRestricted() && !Boolean.TRUE.equals(userVO.getPwdreset())) {
				throw new FLException(110050, "请使用修改密码功能或重新登录");
			}

			// 闸2: 短信验码——手机号服务端从会话用户绑定手机解出(库列密文), 不信任前端传参

			if (userVO == null || userVO.getPhone() == null) {
				throw new FLException(110021, "电话不匹配");
			}

			String bindPhone = SensitiveDataHelper.decrypt(userVO.getPhone());

			if (bindPhone == null || bindPhone.isEmpty()) {
				throw new FLException(110021, "电话不匹配");
			}

			smsCodeService.verifySmsCodeForAction(userId, bindPhone, code, ip);

			// 闸3+4: 强度校验+落库+pwdreset 解除+全踢(Service 内复核 pwdreset=1 双保险)
			userService.updateUserForPasswordRestricted(userId, newPassword);

		} catch (FLException e) {
			setErrorCode(e.getCode());
			setErrorMsg(e.getErrorMessage());
		} catch (Exception e) {
			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");

			LogUtils.logging(logger, e, "changePasswordForRestricted", "common", ip);
		}

		return SUCCESS;
	}

	// 主动退出: 服务端吊销当前 T1- 令牌 + 服务端删 Cookie(HttpOnly Cookie 前端 JS 无法删除, 必须走此接口)
	// 返回 JSON 供前端同步调用(原 dispatcher 跳转无前端引用)
	@Action(value = "logout", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String logout() {

		try {
			authTokenService.revoke(com.fanglin.core.interceptor.AuthResolver.resolveRaw(request), "logout");
		} catch (Exception e) {
			// 吊销失败不阻断退出(令牌仍受滑动/硬顶过期约束), 记日志排查
			LogUtils.logging(logger, e, "logout", "common", IPUtil.getIpAddr(request));
		}

		CookieUtil.delCookie(request, response, Constant.COOKIE_AUTHENTICATION);

		return SUCCESS;
	}

	@Action(value = "requestAuthCode", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String requestAuthCode() throws FLException {

		String userId = request.getParameter("userId");
		String ip = IPUtil.getIpAddr(request);

		// Phase 8: 补登录日志（原代码完全不记录验证码登录路径）
		LoginLogVO loginLogVO = new LoginLogVO(userId, ip, DateUtil.getDateToTimestamp(new Date()));
		loginLogVO.setOperateType(com.fanglin.log.po.LoginLogPO.OPERATETYPE_AUTHCODE);

		try {
			String code = request.getParameter("code");
			String secret = request.getParameter("secret");

			// 审计: traceId 记通行码尾6位,滥用可追溯到具体码
			loginLogVO.setTraceId("authcode:" + (code == null ? "null" : code.substring(Math.max(0, code.length() - 6))));

			// 加固: 同ip失败限速,窗口内超限直接拒绝(含真实校验前的枚举防护)
			if (isAuthRateLimited(ip)) {
				throw new FLException(110008, "验证信息错误");
			}

			if (SystemConfig.getString("disable") != null && !SystemConfig.getString("disable").equals(userId)) {
				throw new FLException(110018, "平台暂停使用");
			}

			setAuthentication(loginService.requestAuthCode(userId, code, secret));

			// 成功
			clearAuthFail(ip);
			loginLogService.recordLogin(loginLogVO, true, null, null);
		} catch (FLException e) {
			setErrorCode(e.getCode());
			setErrorMsg(e.getErrorMessage());
			recordAuthFail(ip);
			try {
				loginLogService.recordLogin(loginLogVO, false, e.getCode(), e.getErrorMessage());
			} catch (Throwable ignore) {
			}
		} catch (Exception e) {
			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");
			recordAuthFail(ip);
			try {
				loginLogVO.setResultState(com.fanglin.log.po.LoginLogPO.RESULTSTATE_ERROR);
				loginLogService.recordLogin(loginLogVO, false, 110000, "系统繁忙,请稍后重试");
			} catch (Throwable ignore) {
			}

			LogUtils.logging(logger, e, "requestAuthCode", "common");
		}

		return SUCCESS;
	}

	/**
	 * 已停用(2026-12-05): 平台 queryVode 不再下发短信, 客户端持密文回执的旧链路可被重放/绕过;
	 * 登录短信二验改走 doLogin(短信待验令牌) → sendSmsCode → verifySmsCode(换发正常令牌)
	 */
	@Action(value = "phoneAuthCode", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String phoneAuthCode() throws FLException {

		setErrorCode(110018);
		setErrorMsg("该登录方式已停用,请升级客户端");

		return SUCCESS;
	}

	@Action(value = "changeAuthCode", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String changeAuthCode() throws FLException {

		try {
			// 凭证取值与拦截器同口径(Header → parameter → Cookie → attribute): 前端切 X-Auth-Token 后 Struts 字段绑定恒空
			String authentication = AuthResolver.resolveRaw(request);

			if (authentication == null) {
				throw new FLException(110008, "验证信息错误");
			}

			companyService.validateCompany(new CompanyVO(getCompany()));

			setAuthentication(loginService.changeAuthCode(authentication, getCompany()));
		} catch (FLException e) {
			setErrorCode(e.getCode());
			setErrorMsg(e.getErrorMessage());
		} catch (Exception e) {
			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");

			LogUtils.logging(logger, e, "changeAuthCode", "common");
		}

		return SUCCESS;
	}

	@Action(value = "updateAuthCode", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String updateAuthCode() {

		try {
			// 凭证取值与拦截器同口径(Header → parameter → Cookie → attribute): 前端切 X-Auth-Token 后 Struts 字段绑定恒空
			String authentication = AuthResolver.resolveRaw(request);

			if (authentication == null) {
				throw new FLException(110008, "验证信息错误");
			}

			if (user == null) {
				throw new FLException(110008, "验证信息错误");
			}

			// 锁屏解锁失败限速: 按令牌计(非按ip, 避免同一出口ip的办公室互相连坐), 5分钟内密码错误≥5次拒绝;
			// 此前仅前端计数(刷新即清零), 持有令牌者可无限试密码
			String unlockKey = "unlock:" + Integer.toHexString(authentication.hashCode()) + ":" + authentication.length();

			if (isAuthRateLimited(unlockKey)) {
				throw new FLException(110003, "密码输入错误次数过多,拒绝登陆");
			}

			try {
				setAuthentication(loginService.updateAuthCode(authentication, user.getPassword()));
				clearAuthFail(unlockKey);
			} catch (FLException e) {
				// 仅密码错误计数; 会话失效(110005)等不计
				if (e.getCode() == 110011) {
					recordAuthFail(unlockKey);
				}
				throw e;
			}
		} catch (FLException e) {
			setErrorCode(e.getCode());
			setErrorMsg(e.getErrorMessage());
		}

		return SUCCESS;
	}

	@Action(value = "ping", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String ping() throws FLException {
		return SUCCESS;
	}

	@Action(value = "current", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String current() throws FLException {

		current = DateUtil.current(current == null ? "yyyy-MM-dd hh:mm:ss" : current);

		return SUCCESS;
	}

	public boolean isSmsVerify() {
		return smsVerify;
	}

	public boolean isRestricted() {
		return restricted;
	}

	/**
	 * 登录短信二验策略: loginSmsVerify=off(缺省)/mobile/all。
	 * 注意 mobile 按 UA 判定, 可被伪造 UA 绕过, 仅作灰度过渡; 防撞库须用 all。
	 * 未绑定手机的账号无法二验, 放行并告警(须尽快补绑定)
	 */
	private boolean requireSmsVerify(boolean microMessenger, boolean mobile, UserVO user, String loginId) {

		// 策略走 communion.systemconfig 表(键 loginSmsVerify, company=0, 改库即生效无需重启):
		// off(缺省)=不验 / mobile=移动UA / all=全部 / office=微信/小程序端(MicroMessenger)固定二验
		SystemConfigVO query = new SystemConfigVO();

		query.setKey("loginSmsVerify");

		SystemConfigVO policyConfig = systemConfigService.querySystemConfigByKey(query, 0);

		String policy = policyConfig == null || policyConfig.getValue() == null ? "off" : policyConfig.getValue().trim();

		boolean required = "all".equalsIgnoreCase(policy) || "mobile".equalsIgnoreCase(policy) && mobile || "office".equalsIgnoreCase(policy) && microMessenger;

		if (required && (user.getPhone() == null || user.getPhone().trim().isEmpty())) {
			logger.warn("login sms verify skipped, no bound phone: loginId={}", loginId);
			return false;
		}

		return required;
	}

	public String getAuthentication() {
		return authentication;
	}

	public void setAuthentication(String authentication) {
		this.authentication = authentication;
	}

	public UserVO getUser() {
		return user;
	}

	public void setUser(UserVO user) {
		this.user = user;
	}

	public String getCurrent() {
		return current;
	}

	public void setCurrent(String current) {
		this.current = current;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

}

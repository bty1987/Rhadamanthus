package com.fanglin.core.interceptor;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts2.StrutsStatics;
import org.apache.struts2.dispatcher.HttpParameters;
import org.apache.struts2.dispatcher.Parameter;
import org.hibernate.exception.LockAcquisitionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.fanglin.core.security.AESHelper;
import com.fanglin.core.security.AuthKeyManager;
import com.fanglin.core.security.IpRateLimiter;
import com.fanglin.core.vo.Authentication;
import com.fanglin.core.vo.Duthentication;
import com.fanglin.factory.dao.AuthRevokeDao;
import com.fanglin.factory.service.AuthTokenService;
import com.fanglin.log.recorder.ActionLogRecorder;
import com.fanglin.log.service.LogService;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.service.UserService;
import com.fanglin.personel.vo.UserVO;
import com.fanglin.system.dao.SystemConfigDao;
import com.fanglin.system.po.OperationPO;
import com.fanglin.system.po.SystemConfigPO;
import com.fanglin.system.service.OperationService;
import com.fanglin.system.service.SystemConfigService;
import com.fanglin.system.service.impl.CompanyServiceImpl;
import com.fanglin.system.vo.OperationVO;
import com.fanglin.system.vo.SystemConfigVO;
import com.fanglin.utils.Constant;
import com.fanglin.utils.CookieUtil;
import com.fanglin.utils.IPUtil;
import com.fanglin.utils.LogUtils;
import com.fanglin.utils.SystemConfig;
import com.opensymphony.xwork2.Action;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.interceptor.AbstractInterceptor;
import com.opensymphony.xwork2.util.ValueStack;

public class AccessInterceptor extends AbstractInterceptor {

	private static final long serialVersionUID = -1754802896214390640L;

	/** 大批量查询判定: rows 超过该值或 noPage=1 */
	private static final int BULK_ROWS = 100;

	/** 大批量查询按用户限速: 10 分钟 30 次 */
	private static final IpRateLimiter BULK_LIMITER = new IpRateLimiter(30, 10 * 60 * 1000L);

	protected Logger logger = LoggerFactory.getLogger(getClass());

	/** 密码加固§3.4: 受限令牌(pwdreset=1 账号)可用的白名单 — 改密/退出/取当前用户信息/菜单加载/公司信息 + 登录族二维码(2026-12-08: PC webview 残留受限令牌时登录页 QRCode.do 被 110022 拦 → 钉钉/微信二维码不显示) + 受限会话免旧密改密族(2026-12-09: 小程序免密登录默认密码账号无旧密可输, sendSmsCode 发码验码后免旧密改密) */
	private static final Set<String> RESTRICTED_ALLOW = new HashSet<String>(Arrays.asList("changePassword", "logout", "queryUserForSelfByUserId", "queryModuleForLogin", "queryCompanyByCid", "QRCode", "queryLoginInfoByLoginFlag", "changePasswordForRestricted", "sendSmsCode"));

	/** 登录短信二验未完成(短信待验令牌)可用的白名单 — 发码/验码/退出 + 登录族二维码(同上残留场景) */
	private static final Set<String> SMS_PENDING_ALLOW = new HashSet<String>(Arrays.asList("sendSmsCode", "verifySmsCode", "logout", "QRCode", "queryLoginInfoByLoginFlag"));

	/** 只验登录档 AES(userId) 裸串凭证的观察日志: 同 uid+action 每小时至多一条 */
	private static final Map<String, Long> BARE_CREDENTIAL_AUDIT = new ConcurrentHashMap<String, Long>();

	private static final long BARE_CREDENTIAL_AUDIT_MILLIS = 60 * 60 * 1000L;

	/** query 串携带凭证的审计聚合: 每 60s 至多一条 INFO, 避免灰度期日志风暴 */
	private static volatile long queryAuditWindow = 0L;

	private static volatile int queryAuditCount = 0;

	@Autowired
	private OperationService operationService;

	@Autowired
	private SystemConfigService systemConfigService;

	@Autowired
	private UserService userService;

	@Autowired
	private LogService logService;

	@Autowired
	private UserDao userDao;

	@Autowired
	private SystemConfigDao systemConfigDao;

	@Autowired
	private AuthTokenService authTokenService;

	@Autowired
	private AuthRevokeDao authRevokeDao;

	/** Phase 1: 操作日志落库辅助类，延迟初始化 */
	private ActionLogRecorder actionLogRecorder;

	@Override
	public String intercept(ActionInvocation invocation) throws Exception {

		ActionContext ctx = invocation.getInvocationContext();
		HttpServletRequest request = (HttpServletRequest) ctx.get(StrutsStatics.HTTP_REQUEST);
		HttpServletResponse response = (HttpServletResponse) ctx.get(StrutsStatics.HTTP_RESPONSE);

		String userId = "base";
		String actionName = invocation.getProxy().getActionName();
		String ip = IPUtil.getIpAddr(request);

		ValueStack stack = invocation.getStack();

		// 参数适配(2026-12-24): JS端undefined/NaN字面量免疫 — 调用方无法即时发版时(小程序payoff页漏传枚举参数),
		// wx/H5会把JS的undefined序列化成 paytran.type=undefined 这类字面量, XWork数值绑定失败路由input
		// 抛"No result defined ... input"; 在Action绑定前从已打包参数中剔除值恰为"undefined"的参数,
		// VO字段保持null由DAO空过滤容忍(queryPaytran等退化按pid/orderId查空列表), 其余任何值不触碰,
		// 真脏数据照常走转换失败链路留给global input兜底; 只删参数不记转换错, 全站接口一次免疫
		HttpParameters packedParameters = ctx.getParameters();

		if (packedParameters != null) {

			Set<String> undefinedParams = new HashSet<String>();

			for (Map.Entry<String, Parameter> entry : packedParameters.entrySet()) {

				for (String value : entry.getValue().getMultipleValues()) {

					if ("undefined".equals(value) || "NaN".equals(value)) {
						undefinedParams.add(entry.getKey());
						break;
					}
				}
			}

			if (!undefinedParams.isEmpty()) {

				packedParameters.remove(undefinedParams);
				logger.info("param sanitize drop undefined action={} params={}", actionName, undefinedParams);
			}
		}

		// P2a(2026-12-03): query 串携带凭证审计 — 灰度观察面, 60s 聚合一条日志; P4 收口时据此强拒
		auditQueryCredential(request, actionName);

		// Phase 1: 操作日志记录初始化
		long startTime = System.currentTimeMillis();
		Authentication authenticationRef = null; // 解密后的 Authentication 引用，供 recorder 使用
		Throwable caughtException = null; // 拦截器捕获的异常（用于区分 fail/error）
		// Phase 5: operation.logFlag 引用，用数组包装以便在 try 块内赋值、finally 块内读取
		// （Java 的 final 局部变量约束：lambda/匿名类要求，这里只是普通局部变量也不影响）
		Short logFlag = null;

		// P2-7: 显式初始化 ActionLogContext（供业务侧 bind 调用填充 businessId 等）
		// 即便业务侧没 bind，recorder 的 finally 块也会 clear，避免 ThreadLocal 泄漏
		com.fanglin.log.context.ActionLogContext.begin();

		try {

			OperationVO operationVO = operationService.checkOperation(new OperationVO(actionName));

			// Phase 5: 把 operation 的 logFlag 记录下来，供 finally 块 recorder 判断用
			// 通过引用捕获（在 finally 块里读取，避免与 operationVO 的作用域冲突）
			logFlag = operationVO != null ? operationVO.getLogFlag() : null;

			// P2a(2026-12-03): write 守卫 — operation.write=1 且免检(PASS)时必须有有效凭证
			// 开关 sysconfig authWriteGuard(默认关); 先加列标只读观察, 全量后开启, 兜住"免检写接口"病灶
			if (isWriteGuardHit(operationVO)) {

				Authentication guardAuth = resolveAuthentication(request);

				if (guardAuth == null) {
					throw new FLException(110005, "登陆超时");
				}
			}

			if (operationVO.getThrough() != null && operationVO.getThrough() == OperationPO.THROUGH_PASS_INT) {

				// 先尽力解析凭证再执行业务: 业务侧 queryUserId() 依赖 FL_AUTH, T1- 令牌无法在 BaseAction 兜底解密;
				// PASS 通道不因凭证问题拦截(解析异常吞掉, 与改造前一致)
				Authentication authentication = null;

				try {
					authentication = resolveAuthentication(request);
				} catch (Exception e) {
					logger.warn("pass-through auth resolve failed action={}", actionName, e);
				}

				// 密码加固§3.4: PASS 档只拦受限令牌调用显式写接口(operation.write=1); 读接口与登录族(write=0)照常放行,
				// 避免受限账号带着旧 Cookie 重新登录/取验证码被误拦
				if (authentication != null && operationVO.getWrite() != null && operationVO.getWrite().shortValue() == OperationPO.WRITE_INT) {
					checkRestricted(authentication, actionName);
				}

				// 异常日志归属(2026-12-20): PASS 通道尽力补记真实用户(有解析结果才赋值, 未认证保持 base 默认签名)
				if (authentication != null) {
					userId = authentication.getUserId();
				}

				String result = invocation.invoke();

				// P2a(2026-12-03): 统一解析(AuthResolver, T1-/老串双轨+authKey 域), PASS 通道只做尽力补种
				if (authentication == null) return result;

				if (authentication.getUserId() != null && authentication.getRoleId() != null) {
					operationService.fillOperation(authentication.getUserId(), authentication.getRoleId(), authentication.getCompany(), actionName);
				}

				return result;
			} else if (operationVO.getThrough() != null && operationVO.getThrough() == OperationPO.THROUGH_COMMON_INT) {

				// P2a(2026-12-03): 统一解析替代本地解密(T1-/老串双轨)
				Authentication authentication = resolveAuthentication(request);

				if (authentication == null) {
					throw new FLException(-2, "无操作权限");
				}

				checkRevoke(request, authentication);

				// 集成方服务令牌: 接口白名单 + 来源IP白名单
				checkServiceScope(authentication, actionName, request);

				if (authentication.getUserId() == null) {

					// AES(userId) 裸串凭证: 以解密后的明文作 userId 反查(与改造前口径一致; 不可传未解密的原串)
					String plainUserId = AuthResolver.legacyDecryptString(AuthResolver.resolveRaw(request));

					if (plainUserId == null) {
						throw new FLException(-2, "无操作权限");
					}

					// 裸串永不过期且无法单独吊销: sysconfig authBareCredentialReject=true 后一律拒绝(集成方改用 issueServiceToken);
					// 开关关闭期间按 uid+action 记观察日志, 用于盘点仍在使用裸串的集成方
					auditBareCredential(plainUserId, actionName, request);

					// 裸串收口二段(2026-12-08): authBareType2Only=true 后裸串仅限集成接口(operation.type=2, 12号SQL
					// seiya/NERP 同步接口的登记标记)使用, type≠2(含 null)的 through=2 业务接口一律拒 —
					// 堵"持 encryptKey 自签裸串打业务查询接口"(sysconfig 整表泄露已定性); 表驱动判定, 不硬编码接口名;
					// 与 authBareCredentialReject 并列生效(任一命中即拒)
					// 开关取值改走 communion.systemconfig 表(loginSmsVerify 同款): 改库即生效免重启, sysconfig.properties
					// 文件不再作为开关源; 表键缺省时回退读文件键(部署过渡期双源兼容, 插键后以表为准)
					boolean bareReject = SystemConfig.getBoolean("authBareCredentialReject", false) || isSysConfigOn("authBareCredentialReject");
					boolean bareType2Only = (SystemConfig.getBoolean("authBareType2Only", false) || isSysConfigOn("authBareType2Only"))
							&& (operationVO.getType() == null || operationVO.getType() != 2);

					if (bareReject || bareType2Only) {
						logger.warn("bare credential rejected action={} type={} reject={}", actionName, operationVO.getType(), bareReject ? "all" : "type2Only");
						throw new FLException(110005, "登陆超时");
					}

					UserVO userVO = userService.queryUserByUserId(new UserVO(plainUserId));

					authentication.setUserId(userVO.getUserId());
					authentication.setCompany(CompanyServiceImpl.decode(userVO.getCompanyNo()));
					authentication.setRoleId(userVO.getRole().getRid());
				}

				if (authentication.getUserId() == null) {
					throw new FLException(-2, "无操作权限");
				}

				// 密码加固§3.4: COMMON 档(仅验登录)同样受限令牌白名单外一律 110022
				checkRestricted(authentication, actionName);

				// 补齐后的上下文写回 FL_AUTH, 供 BaseAction 等免二次解密
				request.setAttribute(AuthResolver.ATTR_AUTH_CONTEXT, authentication);

				authenticationRef = authentication; // Phase 1: 供 recorder 使用

				// 异常日志归属(2026-12-20): 主链原漏赋值致 COMMON 通道动作异常的 Exception User 恒为 base 默认签名
				userId = authentication.getUserId();

				return invocation.invoke();

			} else if (request.getHeader("x-ddpaas-signature") != null && operationVO.getThrough() != null && operationVO.getThrough() == OperationPO.THROUGH_DINGTALK_INT) {

				new Duthentication().check(request.getHeader("x-ddpaas-signature"), request.getHeader("x-ddpaas-signature-timestamp"));

				userId = request.getParameter("userId");

				if (userId == null) {
					throw new FLException(110005, "登陆超时");
				}

				UserVO userVO = userService.queryUserByUserId(new UserVO(userId));

				Authentication authentication = new Authentication(userId, userVO.getCurrentName(), userVO.getRole().getRid(), 0l, false, CompanyServiceImpl.decode(userVO.getCompanyNo()), Authentication.TIMEOUT_INT);

				authenticationRef = authentication; // Phase 1: 供 recorder 使用

				// P2a(2026-12-03): 钉钉签发串切 authKey 会话密钥域
				request.setAttribute("authentication", AESHelper.encrypt(authentication.getAuthenticationStr(), AuthKeyManager.getAuthKey(), AuthKeyManager.getAuthIv()));

				return invocation.invoke();

			} else {

				if (operationVO.getThrough() != null && operationVO.getThrough() == OperationPO.THROUGH_COMMUNION_INT && SystemConfig.getString("communion") == null) {
					throw new FLException(-1, "无操作权限");
				}

				// P2a(2026-12-03): 统一解析替代本地解密(T1- 走 authtoken 表可吊销; 老串走 authKey)
				Authentication authentication = resolveAuthentication(request);

				if (authentication == null) {
					LogUtils.logging(logger, actionName, 0, "aseerror", ip);
					throw new FLException(110005, "登陆超时");
				}

				authenticationRef = authentication; // Phase 1: 供 recorder 使用

				// Timestamp authStartTime = DateUtil.getDateToTimestamp(new Date());

				if (authentication.getUserId() != null) {

					userId = authentication.getUserId();

					LogUtils.logging(logger, authentication.getUserId(), actionName, authentication.getCompany(), ip);

					// P1c(2026-12-03): 老格式吊销比对 — 签发时间早于改密/禁用吊销时间点即拒(T1- 在 authtoken 表侧已校验)
					checkRevoke(request, authentication);

					checkBulkQuery(request, authentication.getUserId(), actionName, ip);

					if (authentication.getUpdateTime() == -1) {
						CookieUtil.delCookie(request, response, Constant.COOKIE_AUTHENTICATION);
						throw new FLException(110005, "登陆超时");
					}

					// E1(2026-12-04): T1- 的滑动/硬顶已由 authtoken 表按客户端类型判定(移动端 7d/30d), 此处不再叠加 cookieOvertime,
					// 否则移动端 T1- 闲置 120min 即被截断; 老串行为不变
					String rawCredential = AuthResolver.resolveRaw(request);
					boolean tokenCredential = rawCredential != null && rawCredential.startsWith(AuthResolver.TOKEN_PREFIX);

					if (!tokenCredential && authentication.getTimout() != Authentication.TIMEOUT_INT && authentication.isOverTime(readCookieOvertime())) {
						throw new FLException(110005, "登陆超时");
					}

					// 密码加固§3.4: 受限令牌(弱/默认/临时密码账号)白名单外一律 110022, 改密成功重新登录后解除
					checkRestricted(authentication, actionName);

					// 集成方服务令牌: 接口白名单 + 来源IP白名单
					checkServiceScope(authentication, actionName, request);

					// 集成方完全放开(serviceapp.userScope='ALL', 2026-12-07 用户拍板): 服务票无角色概念,
					// 跳过 through=0 的 roleoperation 强校验——票权限=uid 本人全部能力, 不做接口级授权验证;
					// 可配置开关: userScope 改回 COMPANY 即恢复全部验证(≤60s 缓存窗生效); 急停仍走 status=1
					if (authentication.isServiceAll()) {
						return invocation.invoke();
					}

					if (operationService.checkOperation(authentication.getUserId(), actionName, authentication.getRollcall())) {

						// through=0 强权限纯验证不补种(2026-11-24守卫恢复, 前版随拉取丢失): 补种按用户全部角色写入roleoperation,
						// 持有白名单+泛角色的用户会把泛角色重新种回, 59号SQL类收窄被影子收集逐步还原;
						// 授权只走显式配置, 采集职责保留在through=1(PASS)分支
						// operationService.fillOperation(authentication.getUserId(), authentication.getRoleId(), authentication.getCompany(), actionName);

						return invocation.invoke();
					} else {
						throw new FLException(-2, "无操作权限");
					}
				} else {
					throw new FLException(110005, "登陆超时");
				}

				// 以下代码已不可达（所有路径都 return 或 throw）
				// 原慢接口日志逻辑保留注释作为历史参考
				// Timestamp endTime = DateUtil.getDateToTimestamp(new Date());
				// if ((Integer) stack.findValue("errorCode") != null) {
				// Long runTime = endTime.getTime() - authStartTime.getTime();
				// if (runTime > 5000) {
				// LogUtils.logging(logger, actionName, runTime, ip);
				// }
				// }
			}
		} catch (LockAcquisitionException e) {
			caughtException = e;
			stack.setValue("errorCode", "-2");
			stack.setValue("errorMsg", "数据冲突,请重新再试!");
		} catch (FLException e) {
			caughtException = e;
			stack.setValue("errorCode", e.getCode());
			stack.setValue("errorMsg", e.getErrorMessage());
		} catch (Exception e) {
			caughtException = e;
			stack.setValue("errorCode", "110000");
			stack.setValue("errorMsg", "系统繁忙,请稍后重试");

			LogUtils.logging(logger, e, actionName, userId, ip);
		} finally {
			// Phase 1: 统一记录操作日志（吞异常，不影响主流程）
			try {
				long endTime = System.currentTimeMillis();
				Object errCode = stack.findValue("errorCode");
				Object errMsg = stack.findValue("errorMsg");
				// Phase 5: 把 operation.logFlag 传给 recorder，由它按优先级链判断是否记录
				recorder().record(request, actionName, authenticationRef, startTime, endTime, errCode, errMsg, caughtException, logFlag);
			} catch (Throwable t) {
				logger.error("[actionLog] intercept record failed action={}", actionName, t);
			}
		}

		return Action.SUCCESS;
	}

	/**
	 * 延迟初始化 ActionLogRecorder，避免在构造期触发循环依赖。 recorder 依赖 LogService 与 UserDao，二者均由 @Autowired 注入。
	 */
	private ActionLogRecorder recorder() {
		if (actionLogRecorder == null) {
			synchronized (this) {
				if (actionLogRecorder == null) {
					actionLogRecorder = new ActionLogRecorder(logService, userDao);
				}
			}
		}
		return actionLogRecorder;
	}

	// 登录时长(分钟): communion.systemconfig 全局行(key=cookieOvertime, company=0), 库中未配置缺省120; 改库即生效免重启
	private int readCookieOvertime() {

		try {

			SystemConfigPO cookieOvertime = systemConfigDao.querySystemConfig("cookieOvertime", 0);

			return cookieOvertime == null ? 120 : Integer.parseInt(cookieOvertime.getValue().trim());

		} catch (Exception e) {
			return 120;
		}
	}

	/**
	 * P2a(2026-12-03) 统一解析: T1- 走 authtoken 表(可吊销), 其余走 authKey 老串 — 双轨唯一入口(AuthResolver) 解析成功写入 FL_AUTH attribute, 供 BaseAction/Recorder 等免二次解密
	 */
	private Authentication resolveAuthentication(HttpServletRequest request) throws Exception {
		return AuthResolver.resolve(request, authTokenService);
	}

	/**
	 * P1c(2026-12-03) 老格式吊销比对: 老串签发时间(updateTime) 早于 改密/禁用吊销时间点 即拒 T1- 令牌在 authtoken 表侧已含 revokeFlag, 无需重复比对; 查询带 60s 缓存, 高频请求零额外压力
	 */
	private void checkRevoke(HttpServletRequest request, Authentication authentication) throws FLException {

		if (authentication.getUserId() == null) {
			return;
		}

		// T1- 令牌: authtoken.revokeFlag 已覆盖, 跳过时间点比对
		String raw = AuthResolver.resolveRaw(request);

		if (raw != null && raw.startsWith(AuthResolver.TOKEN_PREFIX)) {
			return;
		}

		// 老串白名单(2026-12-06 泄露止损): 仅 user.type=2(TYPE_MERCHANT 机器/集成服务账号)可持自包含老串,
		// 自然人账号老串一律拒(FL-11930 泄露串拖库实锤) —— 110005 按登陆超时口径, 不向攻击者暴露判定细节
		if (!authTokenService.legacyAuthAllowed(authentication.getUserId())) {
			throw new FLException(110005, "登陆超时");
		}

		try {

			Long revokeTime = authRevokeDao.queryRevokeTime(authentication.getUserId());

			if (revokeTime != null && authentication.getUpdateTime() >= 0 && authentication.getUpdateTime() < revokeTime.longValue()) {
				throw new FLException(110005, "登陆超时");
			}

		} catch (FLException e) {
			throw e;
		} catch (Exception e) {
			logger.warn("authrevoke check failed, fallback allow uid={}", authentication.getUserId(), e);
		}
	}

	/**
	 * P2a(2026-12-03) write 守卫判定: authWriteGuard 开启 + 免检(PASS) + write=1(缺省视同写, 宁严勿松)
	 */
	/**
	 * 密码加固§3.4: 受限令牌(弱/默认/临时密码账号)仅放行 RESTRICTED_ALLOW 白名单, 其余 110022; 改密成功全踢重登后解除; 短信待验令牌仅放行 SMS_PENDING_ALLOW, 其余 110045; verifySmsCode 通过换发不带待验位的新令牌
	 */
	/**
	 * 大数据量查询降权: 带 paging.noPage=1 或 paging.rows>100 的请求按用户限速(10 分钟 30 次, 110048), 每次记审计日志
	 */
	private void checkBulkQuery(HttpServletRequest request, String userId, String actionName, String ip) throws FLException {

		String noPage = request.getParameter("paging.noPage");
		String rows = request.getParameter("paging.rows");

		boolean bulk = "1".equals(noPage) || rows != null && rows.matches("\\d{1,9}") && Integer.parseInt(rows) > BULK_ROWS;

		if (!bulk) {
			return;
		}

		logger.warn("[bulkQuery] userId={} action={} ip={} noPage={} rows={}", userId, actionName, ip, noPage, rows);

		if (BULK_LIMITER.hit("u:" + userId)) {
			throw new FLException(110048, "大批量查询过于频繁, 请稍后再试");
		}
	}

	private void checkRestricted(Authentication authentication, String actionName) throws FLException {

		// 短信二验先于改密: 待验令牌只放行发码/验码/退出, 验过换发新令牌后再进改密受限判定
		if (authentication != null && authentication.isSmsPending() && !SMS_PENDING_ALLOW.contains(actionName)) {
			throw new FLException(110045, "请先完成短信验证");
		}

		if (authentication != null && authentication.isRestricted() && !RESTRICTED_ALLOW.contains(actionName)) {
			throw new FLException(110022, "请先修改密码");
		}
	}

	/**
	 * 集成方服务令牌(authtoken.appId 非空): 只能调 serviceapp.operations 内的接口(110043), 来源IP须在 ipWhitelist 内(110042, 空=不限)
	 */
	private void checkServiceScope(Authentication authentication, String actionName, HttpServletRequest request) throws FLException {

		if (authentication == null || authentication.getServiceAppId() == null) {
			return;
		}

		Set<String> operations = authentication.getServiceOperations();

		if (operations == null || !operations.contains(actionName)) {
			logger.warn("service token scope denied appId={} action={}", authentication.getServiceAppId(), actionName);
			throw new FLException(110043, "集成方无该接口权限");
		}

		Set<String> ips = authentication.getServiceIps();

		if (ips != null && !ips.isEmpty()) {

			String ip = IPUtil.getIpAddr(request);

			if (ip == null || !ips.contains(ip)) {
				logger.warn("service token ip denied appId={} action={} ip={}", authentication.getServiceAppId(), actionName, ip);
				throw new FLException(110042, "来源IP不在集成方白名单内");
			}
		}
	}

	/**
	 * 读 communion.systemconfig 布尔开关(改库即生效免重启, loginSmsVerify 同款): key 缺行/值非 true 返回 false;
	 * 必须走 systemConfigService 代理事务(拦截器直调 Dao 会炸 No Hibernate Session, 78号SQL前车之鉴);
	 * 表查询失败降级为 false(关闭态), 不阻断请求
	 */
	private boolean isSysConfigOn(String key) {

		try {
			SystemConfigVO query = new SystemConfigVO();
			query.setKey(key);
			SystemConfigVO config = systemConfigService.querySystemConfigByKey(query, 0);
			return config != null && "true".equalsIgnoreCase(config.getValue() == null ? "" : config.getValue());
		} catch (Exception e) {
			logger.warn("read systemconfig flag failed key={}", key, e);
			return false;
		}
	}

	/**
	 * 裸串凭证观察日志(盘点集成方): 同 uid+action 每小时至多一条 WARN
	 */
	private void auditBareCredential(String userId, String actionName, HttpServletRequest request) {

		String key = userId + "|" + actionName;
		long now = System.currentTimeMillis();

		Long last = BARE_CREDENTIAL_AUDIT.get(key);

		if (last != null && now - last.longValue() < BARE_CREDENTIAL_AUDIT_MILLIS) {
			return;
		}

		if (BARE_CREDENTIAL_AUDIT.size() > 10000) {
			BARE_CREDENTIAL_AUDIT.clear();
		}

		BARE_CREDENTIAL_AUDIT.put(key, Long.valueOf(now));

		logger.warn("bare credential used uid={} action={} ip={}", userId, actionName, IPUtil.getIpAddr(request));
	}

	private boolean isWriteGuardHit(OperationVO operationVO) {

		if (!SystemConfig.getBoolean("authWriteGuard", false)) {
			return false;
		}

		if (operationVO.getThrough() == null || operationVO.getThrough().shortValue() != OperationPO.THROUGH_PASS_INT) {
			return false;
		}

		return operationVO.getWrite() == null || operationVO.getWrite().shortValue() == OperationPO.WRITE_INT;
	}

	/**
	 * P2a(2026-12-03) query 串携带凭证审计(灰度观察面): 60s 聚合至多一条 INFO, 收敛后 P4 强拒
	 */
	private void auditQueryCredential(HttpServletRequest request, String actionName) {

		try {

			String queryString = request.getQueryString();

			if (queryString == null) {
				return;
			}

			String lower = queryString.toLowerCase();

			if (lower.indexOf("authentication=") == -1 && lower.indexOf("password=") == -1 && lower.indexOf("secret=") == -1) {
				return;
			}

			synchronized (AccessInterceptor.class) {

				queryAuditCount++;

				long now = System.currentTimeMillis();

				if (now - queryAuditWindow >= 60 * 1000L) {

					logger.info("[auth-audit] query-string carried credential: {} times in window, sample action={}", queryAuditCount, actionName);

					queryAuditWindow = now;
					queryAuditCount = 0;
				}
			}

		} catch (Throwable t) {
			// 审计失败不影响主流程
		}
	}

}

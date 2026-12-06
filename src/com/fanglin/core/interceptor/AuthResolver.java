package com.fanglin.core.interceptor;

/**
 * @File Name	: AuthResolver.java
 * @Package   	: com.fanglin.core.interceptor
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 认证统一解析器 — 双轨期新老凭证的唯一解析入口(方案 §3.1.1 认证上下文收口)
 *
 * 新凭证: T1- 前缀随机令牌(communion.authtoken 表, AuthTokenService 查表校验, 可吊销)
 * 老凭证: AES(authKey/authIv) 自包含加密串(灰度期原逻辑保留, P4 下线)
 *
 * 解析成功后写入 request attribute(FL_AUTH), 业务侧经 get(request) 直接取用,
 * 不再各自解密 — 全仓 new Authentication( 仅允许出现在 AuthResolver 与登录签发处(P2a 验收项)。
 *
 * 取值顺序: Header(X-Auth-Token) → parameter(authentication) → Cookie → attribute(authentication)
 * (Cookie/参数为现网通道保留; Header 为前端改造后优先通道; attribute 承接钉钉分支签发串)
 *
 * JDK1.7 兼容。
 */
import javax.servlet.http.HttpServletRequest;

import com.fanglin.core.security.AESHelper;
import com.fanglin.core.security.AuthKeyManager;
import com.fanglin.core.vo.Authentication;
import com.fanglin.factory.service.AuthTokenService;
import com.fanglin.utils.Constant;
import com.fanglin.utils.CookieUtil;

public class AuthResolver {

	/** 新令牌前缀 — AuthTokenService 签发 */
	public static final String TOKEN_PREFIX = "T1-";

	/** 解析结果 request attribute key — 业务侧 getContext 取用 */
	public static final String ATTR_AUTH_CONTEXT = "FL_AUTH";

	private AuthResolver() {
	}

	/**
	 * 取原始凭证串(不解析): Header → parameter → Cookie → attribute
	 */
	public static String resolveRaw(HttpServletRequest request) {

		if (request == null) {
			return null;
		}

		String raw = request.getHeader("X-Auth-Token");

		if (isEmpty(raw)) {
			raw = request.getParameter("authentication");
		}

		if (isEmpty(raw)) {
			try {
				raw = CookieUtil.getCookie(request, Constant.COOKIE_AUTHENTICATION);
			} catch (Throwable t) {
				raw = null;
			}
		}

		if (isEmpty(raw)) {
			Object attr = request.getAttribute("authentication");
			raw = attr instanceof String ? (String) attr : null;
		}

		return isEmpty(raw) ? null : raw;
	}

	/**
	 * 完整解析(拦截器主入口): T1- 走令牌表, 其余走老加密串(authKey)。
	 * 解析成功后写入 FL_AUTH attribute, 供 BaseAction/Recorder 等直接取用。
	 *
	 * @param request       当前请求
	 * @param tokenService  令牌服务(AccessInterceptor 注入传入; 传 null 时 T1- 视为解析失败)
	 * @return 解析出的 Authentication; 无凭证/解析失败返回 null(调用方按未登录处置)
	 * @throws Exception 令牌查表异常上抛(拦截器统一转 110000; 表缺失属部署事故不静默)
	 */
	public static Authentication resolve(HttpServletRequest request, AuthTokenService tokenService) throws Exception {

		String raw = resolveRaw(request);

		if (isEmpty(raw)) {
			return null;
		}

		Authentication authentication = null;

		if (raw.startsWith(TOKEN_PREFIX)) {

			if (tokenService != null) {
				authentication = tokenService.resolve(raw); // 令牌侧已含 expire/revoke 校验
			}

		} else {
			authentication = legacyDecrypt(raw);
		}

		if (authentication != null && authentication.getUserId() != null) {
			request.setAttribute(ATTR_AUTH_CONTEXT, authentication);
		}

		return authentication;
	}

	/**
	 * 业务侧取已解析上下文(拦截器已 resolve 的场景零开销)
	 */
	public static Authentication get(HttpServletRequest request) {

		if (request == null) {
			return null;
		}

		Object attr = request.getAttribute(ATTR_AUTH_CONTEXT);

		return attr instanceof Authentication ? (Authentication) attr : null;
	}

	/**
	 * 老格式解密(灰度兜底路径, authKey 域): 供 FL_AUTH 缺失时(未经拦截器栈的入口)兜底
	 */
	public static Authentication legacyDecrypt(String raw) {

		String decryptString = legacyDecryptString(raw);

		if (isEmpty(decryptString)) {
			return null;
		}

		try {
			Authentication authentication = new Authentication(decryptString);

			// 应急止损(2026-12-06): 泄露时代老串一网打尽——签名时间早于 cutoff(T1- 上线前)的自包含串一律拒收,
			// 该代串无吊销能力且已被外部持续利用(拖库 2.9GB), 阈值可经 -Dfanglin.auth.legacyCutoff 调整(epoch 秒)
			long cutoff = Long.getLong("fanglin.auth.legacyCutoff", LEGACY_CUTOVER_EPOCH);

			if (authentication.getUpdateTime() < cutoff) { // getUpdateTime 原始long: 无时间戳的异常串=0 亦落拒收区间
				return null;
			}

			return authentication;
		} catch (Throwable t) {
			return null;
		}
	}

	/**
	 * 老格式解密为明文串(authKey 域), 不解析。
	 * COMMON 通道存在"AES(userId) 裸串"凭证(集成方), 解析后 userId 为空, 需以明文串作 userId 反查用户。
	 * T1- 令牌/空值/解密失败返回 null。
	 */
	public static String legacyDecryptString(String raw) {

		if (isEmpty(raw) || raw.startsWith(TOKEN_PREFIX)) {
			return null;
		}

		try {
			String decryptString = AESHelper.decrypt(raw, AuthKeyManager.getAuthKey(), AuthKeyManager.getAuthIv());

			return isEmpty(decryptString) ? null : decryptString;
		} catch (Throwable t) {
			return null;
		}
	}

	/** 泄露时代老串拒收阈值: 2026-12-05 00:00 CST(epoch 秒)——T1- 上线(12-05 密码加固批)前签发的自包含串默认全拒 */
	private static final long LEGACY_CUTOVER_EPOCH = 1796400000L;

	private static boolean isEmpty(String str) {
		return str == null || str.trim().isEmpty();
	}
}

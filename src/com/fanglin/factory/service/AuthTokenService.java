/**
 * @File Name		: AuthTokenService.java
 * @Package   	: com.fanglin.factory.service
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: T1- 会话令牌服务 — 签发/解析(滑动续期+硬顶+吊销)/按用户全踢
 */

package com.fanglin.factory.service;

import com.fanglin.core.vo.Authentication;

public interface AuthTokenService {

	/**
	 * 签发 T1- 令牌
	 *
	 * @param authentication 已登录认证上下文
	 * @param clientType     客户端类型(AuthTokenPO.CLIENT_*)
	 * @param loginIp        登录IP
	 * @param userAgent      UA(取前64字符做指纹)
	 * @return T1- 前缀令牌原文(客户端持有); 服务端只落 SHA-256
	 */
	String issue(Authentication authentication, int clientType, String loginIp, String userAgent) throws Exception;

	/**
	 * 签发受限 T1- 令牌(密码加固§3.4: pwdreset=1 账号仅限改密, 拦截器白名单外接口 110022)
	 *
	 * @param restricted true=仅限改密令牌
	 */
	String issue(Authentication authentication, int clientType, String loginIp, String userAgent, boolean restricted) throws Exception;

	/**
	 * 签发 T1- 令牌, 可同时带改密受限与短信待验标记(authtoken.restricted 按位: 1=仅限改密, 2=短信待验)
	 *
	 * @param smsPending true=登录短信二验未完成, 拦截器仅放行发码/验码/退出(110045)
	 */
	String issue(Authentication authentication, int clientType, String loginIp, String userAgent, boolean restricted, boolean smsPending) throws Exception;

	/**
	 * 短信二验通过换发令牌: 旧令牌须属 uid、有效且带短信待验位; 换发去掉待验位的新令牌(保留改密受限位、客户端类型与原硬顶, 不延长), 旧令牌吊销。
	 * 旧令牌本不带待验位时原样返回(幂等); 旧令牌无效/不属该用户返回 null
	 */
	String exchangeSmsVerified(String token, String uid) throws Exception;

	/**
	 * 解析 T1- 令牌(查表+吊销/硬顶/滑动校验+节流续期+本地缓存60s)
	 *
	 * @return 有效返回认证上下文; 无效/过期/吊销返回 null
	 */
	Authentication resolve(String token) throws Exception;

	/**
	 * 按用户全踢(改密/禁用/重置) — revoke_flag=1; 本地缓存同步清除
	 *
	 * @return 吊销令牌数
	 */
	int revokeAllByUid(String uid, String reason) throws Exception;

	/**
	 * 吊销单个令牌(主动退出) — 仅作用于 T1- 令牌, 其他格式忽略; 本地缓存同步清除
	 *
	 * @return 吊销令牌数(0/1)
	 */
	int revoke(String token, String reason) throws Exception;

	/**
	 * 服务端代理令牌(CLIENT_PROXY, 5min): 替代内部自调 requestAuthCode+静态 secret;
	 * 用户须在职; 调用方必须在 finally 中 revoke
	 *
	 * @return T1- 令牌; 用户不存在/非在职返回 null
	 */
	String issueProxy(String userId, String loginIp) throws Exception;

	/**
	 * 集成方服务令牌: appId + appSecret 校验(常量时间比较) + 来源IP白名单 → 签发绑定专用账号的短时 T1- 令牌
	 *
	 * @return [0]=令牌 [1]=有效期秒数
	 * @throws FLException 110041 凭证无效/停用, 110042 来源IP不允许
	 */
	String[] issueService(String appId, String appSecret, String ip) throws Exception;

	/**
	 * 集成方代用户出票(免登语义, 替代逐人发码的 requestAuthCode): appId + appSecret + userId →
	 * 签发该 userId 本人身份的短时 T1- 令牌。安全闸: serviceapp.userScope 范围(缺省 COMPANY=仅绑定账号同公司)
	 * + authcodeDenyUsers 拒签名单/root/超级角色恒拒 + operations 白名单与 ipWhitelist 照常在拦截器生效。
	 *
	 * @return [0]=令牌 [1]=有效期秒数
	 * @throws FLException 110041 凭证无效/停用, 110042 来源IP不允许, 110004 用户不可用,
	 *                     110049 用户不在集成方授权范围, 110008 命中拒签名单/特权账号
	 */
	String[] issueUser(String appId, String appSecret, String userId, String ip) throws Exception;

	/**
	 * 老串白名单判定(2026-12-06 泄露止损): 仅 user.type=2(TYPE_MERCHANT_INT 机器/集成服务账号)可持自包含老串,
	 * 自然人账号(type=0 等)的老串一律拒 —— 自包含串无吊销能力, 账号停用亦拦不住, 按账号类型在解析期拒绝。
	 * 60s 本地缓存(T1- 同款节流), uid 点查。
	 */
	boolean legacyAuthAllowed(String userId);

	/**
	 * T1- 令牌切公司(换发模式): 校验令牌有效后签发新令牌(companyId=目标公司)并吊销原令牌, 返回新串;
	 * 失效/吊销令牌抛 110005
	 *
	 * 为什么换发而不改库换绑(2026-12-07): resolve 的 60s 缓存是每实例本地 Map, 改 companyId 只清处理请求
	 * 的那一台实例, 多实例轮询下另一台最长 60s 仍按旧公司命中缓存对象; 换发新串对所有实例必然缓存 miss,
	 * 切完立即生效; 前端切公司成功回调本就用返回串替换本地凭证, 令牌串变更无感; 旧串即时吊销更安全。
	 */
	String changeCompany(String token, int companyId) throws Exception;

	/**
	 * 清理硬顶已过 retentionDays 天的令牌行(E9); 吊销行同样保留到硬顶后再清, 供审计追溯
	 *
	 * @return 删除行数
	 */
	int purgeExpired(int retentionDays) throws Exception;

}

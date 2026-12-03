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

}

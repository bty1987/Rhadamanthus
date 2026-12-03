/**
 * @File Name		: AuthRevokeService.java
 * @Package   	: com.fanglin.factory.service
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 会话吊销服务 — 改密/禁用/重置统一入口: 老格式吊销清单 + T1- 令牌全踢
 */

package com.fanglin.factory.service;

import com.fanglin.core.interceptor.FLException;

public interface AuthRevokeService {

	/**
	 * 按用户吊销全部形态会话(authrevoke 时间点 + authtoken 全踢)
	 */
	void revokeUser(String uid, String reason) throws FLException;

	/**
	 * 查询用户当前吊销时间点(无吊销返回 null)
	 */
	Long queryRevokeTime(String uid) throws FLException;

}

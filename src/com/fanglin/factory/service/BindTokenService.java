/**
 * @File Name		: BindTokenService.java
 * @Package   	: com.fanglin.factory.service
 * @Version		: 1.0
 * @Date			: 2026-12-04
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 小程序绑定令牌服务 — PC 登录态签发一次性绑定码 / 扫码消费完成 unionId↔工号 绑定
 */

package com.fanglin.factory.service;

public interface BindTokenService {

	/**
	 * 为当前登录用户签发一次性绑定令牌(22 字符 base64url, TTL 30 分钟, 一次性)
	 *
	 * @param userId 已认证的工号(由服务端登录态取, 客户端不可指定)
	 * @param ip     签发IP(审计)
	 * @return 绑定令牌原文(作为小程序码 scene)
	 */
	String create(String userId, String ip) throws Exception;

	/**
	 * 消费绑定令牌: 校验(存在/未过期/未使用)并标记已用
	 *
	 * @return 令牌关联的工号; 令牌无效时抛 910150
	 */
	String consume(String token) throws Exception;

	/**
	 * 回收令牌(生成小程序码失败等场景), 按原文删除
	 */
	void recycle(String token) throws Exception;

}

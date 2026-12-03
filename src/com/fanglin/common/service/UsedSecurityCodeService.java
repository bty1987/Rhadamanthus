/**
 * @File Name		: UsedSecurityCodeService.java
 * @Package   	: com.fanglin.common.service
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 验证码一次性消费服务
 */

package com.fanglin.common.service;

public interface UsedSecurityCodeService {

	/**
	 * 该 securityCode 密文是否已被消费(消费过的验证码二次提交一律拒绝)
	 */
	boolean isConsumed(String codeHash) throws Exception;

	/**
	 * 登记 consumption(校验后调用, 无论登录成败 — 防同密文重放)
	 */
	void record(String codeHash) throws Exception;

}

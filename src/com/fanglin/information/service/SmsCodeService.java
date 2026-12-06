package com.fanglin.information.service;

import com.fanglin.core.interceptor.FLException;

public interface SmsCodeService {

	/**
	 * 发送登录短信验证码(密码登录后二验): 归属校验(phone==绑定手机)+60s频控+5min有效+单次使用
	 */
	public void sendSmsCode(String userId, String phone) throws FLException;

	/**
	 * 校验短信验证码: 归属校验+最新未用未过期记录匹配, 命中置已用(错误累计 5 次该码作废);
	 * 通过后换发不带短信待验位的新令牌(旧令牌吊销)
	 *
	 * 同 IP / 同用户 10 分钟内失败 ≥10 次拒绝(110003)
	 *
	 * @param token 当前请求的 T1- 令牌原文
	 * @param ip 请求来源 IP(失败限速)
	 * @return 换发后的令牌(当前令牌本不带待验位时原样返回)
	 */
	public String verifySmsCode(String userId, String phone, String code, String token, String ip) throws Exception;

}

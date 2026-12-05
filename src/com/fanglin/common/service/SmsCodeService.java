package com.fanglin.common.service;

import com.fanglin.core.interceptor.FLException;

public interface SmsCodeService {

	/**
	 * 发送登录短信验证码(密码登录后二验): 归属校验(phone==绑定手机)+60s频控+5min有效+单次使用
	 */
	public void sendSmsCode(String userId, String phone) throws FLException;

	/**
	 * 校验短信验证码: 归属校验+最新未用未过期记录匹配, 命中置已用
	 */
	public void verifySmsCode(String userId, String phone, String code) throws FLException;

}

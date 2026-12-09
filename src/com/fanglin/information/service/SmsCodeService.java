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

	/**
	 * 免密短信登录发码(2026-12-07): 按手机号直接发登录验证码, 无需先密码登录;
	 * 手机号须唯一绑定在职且允许登录的系统用户(统一 110004 防手机号枚举), 叠加同 IP 发码限速+60s 频控+24h 上限
	 */
	public void sendSmsCodeForLogin(String phone, String ip) throws FLException;

	/**
	 * 免密短信登录: 校验登录验证码, 通过后按手机号定位用户直接签发 T1- 令牌(无需密码);
	 * 默认密码/pwdreset=1 账号签发受限令牌(仅限改密), 与密码登录 restricted 语义一致;
	 * 失败限速同 verifySmsCode(同 IP / 同手机号 10 分钟内失败 ≥10 次拒绝 110003)
	 *
	 * @param ip 请求来源 IP(失败限速+令牌签发记录)
	 * @param userAgent 请求 UA(判定客户端类型 H5/PC 滑动档)
	 * @return 签发的 T1- 令牌原文
	 */
	public String loginBySmsCode(String phone, String code, String ip, String userAgent) throws Exception;

	/**
	 * 受限会话改密验码(2026-12-09): 校验短信验证码仅消费不换发令牌——
	 * 供 changePasswordForRestricted(受限令牌免旧密改密)在改密前二次确认手机持有权;
	 * 归属校验(手机号==当前用户绑定手机)+失败限速与 verifySmsCode 同款
	 *
	 * @param userId 当前受限会话用户(服务端从令牌解析, 不信任前端传参)
	 */
	public void verifySmsCodeForAction(String userId, String phone, String code, String ip) throws FLException;

}

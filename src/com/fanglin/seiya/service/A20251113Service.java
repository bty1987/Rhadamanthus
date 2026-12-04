package com.fanglin.seiya.service;

import com.fanglin.core.interceptor.FLException;

public interface A20251113Service {

	public String registAuthCode(String osstoken) throws FLException;

	/**
	 * SSO 回跳换票(dlogin ssoToken, 含 SSO 页企微扫码): 解 ssoToken 取工号→在职校验→服务端签发 T1-(CLIENT_H5)+SSO 审计
	 * 2026-12-04 由老格式 AES 自包含串切 T1-(可吊销/改密即踢)
	 */
	public String exchangeAuthCode(String osstoken, String loginIp, String userAgent) throws FLException;

	public String exchangeAuthCodeForToken(String accessToken, String userId) throws FLException;

	public String socialAuthCode(String domain) throws FLException;

	/**
	 * 企微扫码一步免登(2026-12-04): SSO 验 socialCode 取手机号→匹配员工→在职校验→服务端签发 T1-(CLIENT_H5)+WECOM 审计
	 * 取代老格式 AES 自包含串(buildAuthentication), 令牌可吊销/改密即踢
	 */
	public String stateAuthCode(String socialCode, String socialState, String loginIp, String userAgent) throws FLException;

	public int logoutAuthCode(String userId, String osstoken, String domain) throws FLException;

}

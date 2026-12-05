/**
 * @File Name		: LoginInfoService.java
 * @Package   	: com.fanglin.common.service
 * @Version		: 1.0
 * @Date			: 2016-5-21
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.factory.service;

import com.fanglin.common.vo.LoginInfoVO;
import com.fanglin.core.interceptor.FLException;

public interface LoginInfoService {
	
	/**
	 * PC 轮询扫码结果: 成功结果只读一次(读后作废), 超时未确认按失效返回
	 */
	public LoginInfoVO queryLoginInfoByLoginFlag(LoginInfoVO loginInfoVO);
	
	public LoginInfoVO addLoginInfo() throws FLException;
	
	/**
	 * 移动端扫码确认: loginInfo.authentication 须为该 userId 本人的有效凭证(只作身份证明, 不再原样落库),
	 * 服务端为 PC 新签发 T1- 令牌写入; 只能确认待扫码且未过期的 loginFlag
	 */
	public int updateLoginInfoForAuthentication(LoginInfoVO loginInfoVO, String ip, String userAgent) throws FLException;
	
	public int login(LoginInfoVO loginInfoVO);
	
	public int deleteLoginInfoByOptime(LoginInfoVO loginInfoVO);
	
}

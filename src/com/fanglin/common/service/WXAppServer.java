/**
 * @File Name		: WXAppServer.java
 * @Package   	: com.fanglin.common.service
 * @Version		: 1.0
 * @Date			: 2017-5-14
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.service;

import com.fanglin.common.vo.WXGroupInfoVO;
import com.fanglin.common.vo.WXPhoneInfoVO;
import com.fanglin.common.vo.WXUserInfoVO;
import com.fanglin.core.interceptor.FLException;

public interface WXAppServer {

	public WXUserInfoVO makeSession(String code, String company) throws FLException;

	public WXUserInfoVO queryUserInfo(String code, String encryptedData, String iv, String company) throws FLException;

	public WXUserInfoVO queryUserInfo(String code, String encryptedData, String iv) throws FLException;

	public WXGroupInfoVO queryGroupInfo(String code, String encryptedData, String iv) throws FLException;

	public WXPhoneInfoVO queryPhoneInfo(String code, String encryptedData, String iv, String company) throws FLException;

	public int deleteSession();

}

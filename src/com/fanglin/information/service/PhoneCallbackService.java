/**
 * @File Name		: PhoneCallbackService.java
 * @Package   	: com.fanglin.information.service
 * @Version		: 1.0
 * @Date			: 2017-8-27
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.information.service;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.information.vo.PhoneCallback;

public interface PhoneCallbackService {
	
	public int callback(PhoneCallback phoneCallback) throws FLException;
	
	public int callhangup(PhoneCallback phoneCallback) throws FLException;
	
	public int recordend(PhoneCallback phoneCallback) throws FLException;

}

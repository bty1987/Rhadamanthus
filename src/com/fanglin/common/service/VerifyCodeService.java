/**
 * @File Name		: VerifyCodeService.java
 * @Package   	: com.fanglin.common.service
 * @Version		: 1.0
 * @Date			: 2016-7-27
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.service;

import com.fanglin.core.interceptor.FLException;

public interface VerifyCodeService {

	public String queryVode(String phone, String platform, String company) throws FLException;

}

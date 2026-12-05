/**
 * @File Name		: PaymentGovernService.java
 * @Package   	: com.fanglin.payment.service
 * @Version		: 1.0
 * @Date			: 2016-7-8
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.payment.service;

import com.fanglin.core.interceptor.FLException;

public interface PaymentGovernService {
	
	public int updatePaymentGovernForHandle(String nonce, String tradeno) throws FLException ;

}

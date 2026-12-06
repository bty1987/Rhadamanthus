/**
 * @File Name		: OPaymentService.java
 * @Package   	: com.fanglin.payment.service
 * @Version		: 1.0
 * @Date			: 2017-8-18
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.payment.service;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.common.bean.OPayment;
import com.fanglin.common.bean.OPaymentResult;

public interface OPaymentService {
	
	public OPaymentResult makeOPayment(OPayment oPayment) throws FLException;
	
}

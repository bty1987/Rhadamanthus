/**
 * @File Name		: WPaymentService.java
 * @Package   	: com.fanglin.payment.service
 * @Version		: 1.0
 * @Date			: 2016-6-7
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.payment.service;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.common.bean.WPayment;

public interface WPaymentService {
	
	public WPayment makeWPayment(WPayment wPayment, String ip) throws FLException;
	
	public WPayment payWPayment(WPayment wPayment, String ip) throws FLException;
	
	public int finishWPayment(WPayment wPayment) throws FLException;

}

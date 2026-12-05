/**
 * @File Name		: PaymentGovernServiceImpl.java
 * @Package   	: com.fanglin.payment.service.impl
 * @Version		: 1.0
 * @Date			: 2016-7-8
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.payment.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.payment.dao.PaymentGovernDao;
import com.fanglin.payment.po.PaymentGovernPO;
import com.fanglin.payment.service.PaymentGovernService;

@Service("paymentGovernService")
@Transactional(readOnly=true)
public class PaymentGovernServiceImpl implements PaymentGovernService {
	
	@Autowired
	private PaymentGovernDao paymentGovernDao;

	@Override
	@Transactional(rollbackFor=Exception.class)
	public int updatePaymentGovernForHandle(String openid, String tradeno) throws FLException {
		
		PaymentGovernPO paymentGovernPO = paymentGovernDao.queryPaymentGovernByOpenidATradeno(openid, tradeno);
		
		if(paymentGovernPO == null){
			throw new FLException(910110, "款项信息不存在");
		}
		
		if(paymentGovernPO.getStatus() != PaymentGovernPO.STATUS_INIT_INT){
			throw new FLException(910112, "款项当前状态不能处理");
		}
		
		paymentGovernPO.setStatus(PaymentGovernPO.STATUS_HANDLE_INT);
		
		paymentGovernDao.update(paymentGovernPO);
		
		return 0;
	}

}

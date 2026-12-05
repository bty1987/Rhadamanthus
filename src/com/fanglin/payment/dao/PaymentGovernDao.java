/**
 * @File Name		: PaymentGovernDao.java
 * @Package   	: com.fanglin.payment.dao
 * @Version		: 1.0
 * @Date			: 2016-7-6
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.payment.dao;

import com.fanglin.core.dao.Dao;
import com.fanglin.payment.po.PaymentGovernPO;

public interface PaymentGovernDao extends Dao<PaymentGovernPO> {
	
	public PaymentGovernPO queryPaymentGovernByOpenidATradeno(String openid, String tradeno);
	
}

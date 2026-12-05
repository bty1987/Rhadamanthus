/**
 * @File Name		: PaymentGovernDaoImpl.java
 * @Package   	: com.fanglin.payment.dao.impl
 * @Version		: 1.0
 * @Date			: 2016-7-6
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.payment.dao.impl;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.payment.dao.PaymentGovernDao;
import com.fanglin.payment.po.PaymentGovernPO;

@Repository("paymentGovernDao")
public class PaymentGovernDaoImpl extends DaoImpl<PaymentGovernPO> implements PaymentGovernDao {
	
	public PaymentGovernDaoImpl(){
		super(PaymentGovernPO.class);
	}

	@Override
	public PaymentGovernPO queryPaymentGovernByOpenidATradeno(String openid, String tradeno) {
		return (PaymentGovernPO) session().createCriteria(PaymentGovernPO.class).add(Restrictions.eq("openid", openid)).add(Restrictions.eq("tradeno", tradeno)).uniqueResult();
	}

}

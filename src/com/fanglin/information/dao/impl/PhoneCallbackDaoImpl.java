/**
 * @File Name		: PhoneCallbackDaoImpl.java
 * @Package   	: com.fanglin.information.dao.impl
 * @Version		: 1.0
 * @Date			: 2017-8-27
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.information.dao.impl;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.information.dao.PhoneCallbackDao;
import com.fanglin.information.po.PhoneCallbackPO;

@Repository("phoneCallbackDao")
public class PhoneCallbackDaoImpl extends DaoImpl<PhoneCallbackPO> implements PhoneCallbackDao {
	
	public PhoneCallbackDaoImpl(){
		super(PhoneCallbackPO.class);
	}

	@Override
	public PhoneCallbackPO queryPhoneCallbackByCallbackId(String callbackId) {
		return (PhoneCallbackPO) session().createCriteria(PhoneCallbackPO.class).add(Restrictions.eq("callbackId", callbackId)).uniqueResult();
	}

}

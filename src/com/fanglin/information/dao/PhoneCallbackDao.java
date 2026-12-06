/**
 * @File Name		: PhoneCallbackDao.java
 * @Package   	: com.fanglin.information.dao
 * @Version		: 1.0
 * @Date			: 2017-8-27
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.information.dao;

import com.fanglin.core.dao.Dao;
import com.fanglin.information.po.PhoneCallbackPO;

public interface PhoneCallbackDao extends Dao<PhoneCallbackPO> {
	
	public PhoneCallbackPO queryPhoneCallbackByCallbackId(String callbackId);

}

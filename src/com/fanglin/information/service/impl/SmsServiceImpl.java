/**
 * @File Name		: SmsServiceImpl.java
 * @Package   	: com.fanglin.information.service.impl
 * @Version		: 1.0
 * @Date			: 2018-5-22
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.information.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.information.service.SmsService;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.utils.SmsUtils;

@Service("smsService")
@Transactional(readOnly=true)
public class SmsServiceImpl implements SmsService {
	
	@Autowired
	private IsvConfigDao isvConfigDao;

	@Override
	public int sendSms(String aode, String phone, String args) {
		
		SmsUtils.sendAode(isvConfigDao, aode, phone, args);
		
		return 0;
	}

}

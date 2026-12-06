/**
 * @File Name		: SmsService.java
 * @Package   	: com.fanglin.information.service
 * @Version		: 1.0
 * @Date			: 2018-5-22
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.information.service;

public interface SmsService {
	
	public int sendSms(String aode, String phone, String args);

}

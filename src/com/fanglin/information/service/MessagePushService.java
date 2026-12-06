/**
 * @File Name		: MessageService.java
 * @Package   	: com.fanglin.information.service
 * @Version		: 1.0
 * @Date			: 2017-7-3
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.information.service;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.information.vo.Notice;
import com.fanglin.information.vo.Payment;
import com.fanglin.information.vo.ServiceSchedule;

public interface MessagePushService {
	
	public int sendServiceSchedule(ServiceSchedule serviceSchedule) throws FLException;
	
	public int sendPayment(Payment payment) throws FLException;
	
	public int sendNotice(Notice notice) throws FLException;

}

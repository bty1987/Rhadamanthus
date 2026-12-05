/**
 * @File Name		: DJsapiTicketService.java
 * @Package   	: com.fanglin.common.service
 * @Version		: 1.0
 * @Date			: 2016-5-2
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.service;

import com.fanglin.common.vo.DJsapiTicketVO;

public interface DJsapiTicketService {
	
	public DJsapiTicketVO queryDJsapiTicketForNew(String company);
	
}

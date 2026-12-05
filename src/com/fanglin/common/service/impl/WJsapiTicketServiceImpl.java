/**
 * @File Name		: WJsapiTicketServiceImpl.java
 * @Package   	: com.fanglin.common.service.impl
 * @Version		: 1.0
 * @Date			: 2016-5-2
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.common.dao.WJsapiTicketDao;
import com.fanglin.common.po.WJsapiTicketPO;
import com.fanglin.common.service.WJsapiTicketService;
import com.fanglin.common.vo.WJsapiTicketVO;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.FormatUtil;

@Service("wJsapiTicketService")
@Transactional(readOnly=true)
public class WJsapiTicketServiceImpl implements WJsapiTicketService {
	
	@Autowired
	private WJsapiTicketDao wJsapiTicketDao;
	
	@Override
	public WJsapiTicketVO queryWJsapiTicketForNew(String company) {
		
		WJsapiTicketPO wJsapiTicketPO = wJsapiTicketDao.queryWJsapiTicketForNew(FormatUtil.decodeCompany(company));
		WJsapiTicketVO wJsapiTicketVO = new WJsapiTicketVO();
		
		BeanUtil.copyProperties(wJsapiTicketPO, wJsapiTicketVO);
		
		return wJsapiTicketVO;
	}

}

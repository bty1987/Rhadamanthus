/**
 * @File Name		: DJsapiTicketServiceImpl.java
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

import com.fanglin.common.dao.DJsapiTicketDao;
import com.fanglin.common.po.DJsapiTicketPO;
import com.fanglin.common.service.DJsapiTicketService;
import com.fanglin.common.vo.DJsapiTicketVO;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.FormatUtil;

@Service("dJsapiTicketService")
@Transactional(readOnly = true)
public class DJsapiTicketServiceImpl implements DJsapiTicketService {

	@Autowired
	private DJsapiTicketDao dJsapiTicketDao;

	@Override
	public DJsapiTicketVO queryDJsapiTicketForNew(String company) {

		DJsapiTicketPO dJsapiTicketPO = dJsapiTicketDao.queryDJsapiTicketForNew(FormatUtil.decodeCompany(company));
		DJsapiTicketVO dJsapiTicketVO = new DJsapiTicketVO();

		BeanUtil.copyProperties(dJsapiTicketPO, dJsapiTicketVO);

		return dJsapiTicketVO;
	}

}

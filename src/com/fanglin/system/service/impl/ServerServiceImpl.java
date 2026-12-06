/**
 * @File Name		: PuserServiceImpl.java
 * @Package   	: com.fanglin.system.service.impl
 * @Version		: 1.0
 * @Date			: 2018-5-1
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.system.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.system.po.IsvConfigPO;
import com.fanglin.system.service.ServerService;

@Service("platformServerService")
@Transactional(readOnly = true)
public class ServerServiceImpl implements ServerService {

	@Autowired
	private IsvConfigDao isvConfigDao;

	@Override
	public String communion(String communion) {

		if ("test".equals(communion)) {
			communion = "http://192.168.5.21/";
		} else {

			IsvConfigPO isv = isvConfigDao.queryIsvConfig("communion");

			communion = (isv != null && isv.getValue() != null) ? isv.getValue() : "http://121.36.27.123/";
		}

		return communion;
	}

}

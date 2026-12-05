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

import com.fanglin.system.dao.PuserDao;
import com.fanglin.system.po.PuserPO;
import com.fanglin.system.service.PuserService;
import com.fanglin.system.vo.PuserVO;

@Service("puserService")
@Transactional(readOnly = true)
public class PuserServiceImpl implements PuserService {

	@Autowired
	private PuserDao puserDao;

	@Override
	public PuserVO queryPuser(PuserVO puserVO) {

		PuserPO puserPO = puserDao.queryPuser(puserVO.getUnionId());

		if (puserPO != null) {
			puserVO.setUserId(puserPO.getUserId());
		}

		return puserVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addPuser(PuserVO puserVO) {

		puserDao.deletePuser(puserVO.getUserId());

		puserDao.save(new PuserPO(puserVO.getUnionId(), puserVO.getUserId()));

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deletePuser(PuserVO puserVO) {

		if (puserVO.getUnionId() == null) return 0;

		PuserPO puserPO = puserDao.queryPuser(puserVO.getUnionId());

		if (puserPO == null) return 0;

		puserDao.delete(puserPO);

		return 0;
	}

}

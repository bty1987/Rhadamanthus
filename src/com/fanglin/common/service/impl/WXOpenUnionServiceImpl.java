/**
 * @File Name		: WXOpenUnionServiceImpl.java
 * @Package   	: com.fanglin.common.service.impl
 * @Version		: 1.0
 * @Date			: 2017-6-1
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.service.impl;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.common.dao.WXOpenUnionDao;
import com.fanglin.common.po.WXOpenUnionPO;
import com.fanglin.common.service.WXOpenUnionService;
import com.fanglin.common.vo.WXOpenUnionVO;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.FormatUtil;

@Service("wxOpenUnionService")
@Transactional(readOnly=true)
public class WXOpenUnionServiceImpl implements WXOpenUnionService {
	
	@Autowired
	private WXOpenUnionDao wxOpenUnionDao;

	@Override
	public WXOpenUnionVO queryWxOpenUnionByOpenId(WXOpenUnionVO wxOpenUnionVO) {
		
		WXOpenUnionPO wxOpenUnionPO = wxOpenUnionDao.queryWxOpenUnion(wxOpenUnionVO.getOpenId());
		
		if(wxOpenUnionPO != null){
			BeanUtil.copyProperties(wxOpenUnionPO, wxOpenUnionVO, Arrays.asList("company"));
		}
		
		return wxOpenUnionVO;
	}

	@Override
	public WXOpenUnionVO queryWxOpenUnionByUnionIdAType(WXOpenUnionVO wxOpenUnionVO) {
		
		WXOpenUnionPO wxOpenUnionPO = wxOpenUnionDao.queryWxOpenUnion(wxOpenUnionVO.getUnionId(), wxOpenUnionVO.getType());
		
		if(wxOpenUnionPO != null){
			BeanUtil.copyProperties(wxOpenUnionPO, wxOpenUnionVO, Arrays.asList("company"));
		}
		
		return wxOpenUnionVO;
	}

	@Override
	@Transactional(rollbackFor=Exception.class)
	public int saveWxOpenUnion(WXOpenUnionVO wxOpenUnionVO) {
		
		WXOpenUnionPO wxOpenUnionPO = null;
		
		wxOpenUnionPO = wxOpenUnionDao.queryWxOpenUnion(wxOpenUnionVO.getOpenId());
		
		if(wxOpenUnionPO == null || wxOpenUnionPO.getCompany() != FormatUtil.decodeCompany(wxOpenUnionVO.getCompany())){
		
			wxOpenUnionPO = new WXOpenUnionPO();
			
			BeanUtil.copyProperties(wxOpenUnionVO, wxOpenUnionPO, Arrays.asList("company"));
			
			wxOpenUnionPO.setCompany(FormatUtil.decodeCompany(wxOpenUnionVO.getCompany()));
			
			wxOpenUnionDao.save(wxOpenUnionPO);
		}
		
		return 0;
	}

}

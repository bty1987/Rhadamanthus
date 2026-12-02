package com.fanglin.communion.dao.impl;

import org.springframework.stereotype.Repository;

import com.fanglin.communion.dao.HouseNumberRecordDao;
import com.fanglin.communion.po.HouseNumberRecordPO;
import com.fanglin.core.dao.impl.DaoImpl;

@Repository("houseNumberRecordDao")
public class HouseNumberRecordDaoImpl extends DaoImpl<HouseNumberRecordPO> implements HouseNumberRecordDao {

	public HouseNumberRecordDaoImpl() {
		super(HouseNumberRecordPO.class);
	}

}

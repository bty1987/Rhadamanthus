/**
 * @File Name		: DAccessTokenDao.java
 * @Package   	: com.fanglin.common.dao.impl
 * @Version		: 1.0
 * @Date			: 2016-5-2
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.dao.impl;

import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.common.po.DAccessTokenPO;
import com.fanglin.core.dao.impl.DaoImpl;

@Repository("dAccessTokenDao")
public class DAccessTokenDaoImpl extends DaoImpl<DAccessTokenPO> implements com.fanglin.common.dao.DAccessTokenDao {

	public DAccessTokenDaoImpl(){
		super(DAccessTokenPO.class);
	}

	@Override
	public DAccessTokenPO queryDAccessTokenForNew(int company) {
		return (DAccessTokenPO) session().createCriteria(DAccessTokenPO.class).add(Restrictions.eq(DAccessTokenPO.COLUMN_COMPANY_STR, company)).addOrder(Order.desc(DAccessTokenPO.COLUMN_OPERATETIME_STR)).setMaxResults(1).uniqueResult();
	}

	@Override
	public int deleteDAccessTokenByOperateTime(long operateTime) {
		
		String sql = "delete from hades.daccesstoken where operateTime < :operateTime";
		session().createSQLQuery(sql).setLong("operateTime", operateTime).executeUpdate();
		
		return 0;
	}
	
}

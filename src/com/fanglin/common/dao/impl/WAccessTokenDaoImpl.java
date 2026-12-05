/**
 * @File Name		: WAccessTokenDaoImpl.java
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

import com.fanglin.common.dao.WAccessTokenDao;
import com.fanglin.common.po.WAccessTokenPO;
import com.fanglin.core.dao.impl.DaoImpl;

@Repository("wAccessTokenDao")
public class WAccessTokenDaoImpl extends DaoImpl<WAccessTokenPO> implements WAccessTokenDao {

	public WAccessTokenDaoImpl(){
		super(WAccessTokenPO.class);
	}

	@Override
	public WAccessTokenPO queryWAccessTokenForNew(int company) {
		return (WAccessTokenPO) session().createCriteria(WAccessTokenPO.class).add(Restrictions.eq(WAccessTokenPO.COLUMN_COMPANY_STR, company)).addOrder(Order.desc(WAccessTokenPO.COLUMN_OPERATETIME_STR)).setMaxResults(1).uniqueResult();
	}

	@Override
	public int deleteWAccessTokenByOperateTime(long operateTime) {
		
		String sql = "delete from hades.waccesstoken where operateTime < :operateTime";
		session().createSQLQuery(sql).setLong("operateTime", operateTime).executeUpdate();
		
		return 0;
	}
	
}

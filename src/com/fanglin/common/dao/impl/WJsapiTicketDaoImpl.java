/**
 * @File Name		: WJsapiTicketDaoImpl.java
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

import com.fanglin.common.dao.WJsapiTicketDao;
import com.fanglin.common.po.WJsapiTicketPO;
import com.fanglin.core.dao.impl.DaoImpl;

@Repository("wJsapiTicketDao")
public class WJsapiTicketDaoImpl extends DaoImpl<WJsapiTicketPO> implements WJsapiTicketDao {
	
	public WJsapiTicketDaoImpl(){
		super(WJsapiTicketPO.class);
	}

	@Override
	public WJsapiTicketPO queryWJsapiTicketForNew(int company) {
		return (WJsapiTicketPO) session().createCriteria(WJsapiTicketPO.class).add(Restrictions.eq(WJsapiTicketPO.COLUMN_COMPANY_STR, company)).addOrder(Order.desc(WJsapiTicketPO.COLUMN_OPERATETIME_STR)).setMaxResults(1).uniqueResult();
	}

	@Override
	public int deleteWJsapiTicketByOperateTime(long operateTime) {
		
		String sql = "delete from hades.wjsapiticket where operateTime < :operateTime";
		session().createSQLQuery(sql).setLong("operateTime", operateTime).executeUpdate();
		
		return 0;
	}

}

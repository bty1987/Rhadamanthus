package com.fanglin.sales.dao.impl;

import java.math.BigInteger;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.sales.dao.SalesDeliveryDao;
import com.fanglin.sales.po.SalesDeliveryPO;

@Repository("SalesDeliveryDao")
public class SalesDeliveryDaoImpl extends DaoImpl<SalesDeliveryPO> implements SalesDeliveryDao {

	public SalesDeliveryDaoImpl() {
		super(SalesDeliveryPO.class);
	}

	@Override
	public SalesDeliveryPO querySalesDelivery(long sid) {
		return (SalesDeliveryPO) session().createCriteria(SalesDeliveryPO.class).createAlias("sales", "sales").add(Restrictions.eq("sales.sid", sid)).setMaxResults(1).uniqueResult();
	}

	@Override
	public int countSalesDelivery(long sid) {

		String sql = "SELECT count(*) FROM sales.salesdelivery where sid = :sid";

		BigInteger count = (BigInteger) session().createSQLQuery(sql).setLong("sid", sid).uniqueResult();

		return count.intValue();
	}
}

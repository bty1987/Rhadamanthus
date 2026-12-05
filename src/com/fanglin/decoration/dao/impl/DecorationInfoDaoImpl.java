package com.fanglin.decoration.dao.impl;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.SQLQuery;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.decoration.dao.DecorationInfoDao;
import com.fanglin.decoration.po.DecorationInfoPO;
import com.fanglin.decoration.po.DecorationPO;

@Repository("decorationInfoDao")
public class DecorationInfoDaoImpl extends DaoImpl<DecorationInfoPO> implements DecorationInfoDao {

	public DecorationInfoDaoImpl() {
		super(DecorationInfoPO.class);
	}

	@Override
	public DecorationInfoPO queryDecorationInfoByOrderId(String orderId) {

		return (DecorationInfoPO) session().createCriteria(DecorationInfoPO.class).add(Restrictions.eq("orderId", orderId)).setMaxResults(1).uniqueResult();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<DecorationPO> queryDecorationForChanceRefer(String orderId) {

		String sql = "select d.* from decoration.decoration d, customer.customersource cs, customer.customerchance cc where cs.referOrderId = :orderId and cs.csid = cc.csid and cc.orderId = d.orderId";

		SQLQuery query = session().createSQLQuery(sql).addEntity(DecorationPO.class);

		return query.setString("orderId", orderId).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<DecorationPO> queryDecorationForOriginRefer(String orderId) {

		String sql = "select d.* from decoration.decoration d, customer.customerorigin co where co.referOrderId = :orderId and co.orderId = d.orderId";

		SQLQuery query = session().createSQLQuery(sql).addEntity(DecorationPO.class);

		return query.setString("orderId", orderId).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<DecorationPO> queryDecorationForOrderRefer(String orderId) {

		String sql = "select d.* from decoration.decoration d, decoration.decorationInfo di where di.referOrderId = :orderId and di.orderId = d.orderId";

		SQLQuery query = session().createSQLQuery(sql).addEntity(DecorationPO.class);

		return query.setString("orderId", orderId).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<DecorationPO> queryDecorationForChanceReferd(String orderId) {

		String sql = "select d.* from decoration.decoration d, customer.customersource cs, customer.customerchance cc where cs.referOrderId = d.orderId and cs.csid = cc.csid and cc.orderId = :orderId";

		SQLQuery query = session().createSQLQuery(sql).addEntity(DecorationPO.class);

		return query.setString("orderId", orderId).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<DecorationPO> queryDecorationForOriginReferd(String orderId) {

		String sql = "select d.* from decoration.decoration d, customer.customerorigin co where co.referOrderId = d.orderId and co.orderId = :orderId";

		SQLQuery query = session().createSQLQuery(sql).addEntity(DecorationPO.class);

		return query.setString("orderId", orderId).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<DecorationPO> queryDecorationForOrderReferd(String orderId) {

		String sql = "select d.* from decoration.decoration d, decoration.decorationInfo di where di.referOrderId = d.orderId and di.orderId = :orderId";

		SQLQuery query = session().createSQLQuery(sql).addEntity(DecorationPO.class);

		return query.setString("orderId", orderId).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public Map<String, Timestamp> queryReferTime(String source, String referOrderId) {

		Map<String, Timestamp> timeMap = new HashMap<String, Timestamp>();

		String sql;

		if ("customerchance".equals(source)) {
			sql = "select cc.orderId, min(cs.createTime) from customer.customersource cs, customer.customerchance cc where cs.referOrderId = :orderId and cs.csid = cc.csid group by cc.orderId";
		} else if ("customerorigin".equals(source)) {
			sql = "select co.orderId, min(co.createTime) from customer.customerorigin co where co.referOrderId = :orderId group by co.orderId";
		} else {
			return timeMap;
		}

		List<Object[]> rows = session().createSQLQuery(sql).setString("orderId", referOrderId).list();

		for (Object[] row : rows) {
			if (row[0] != null && row[1] instanceof Timestamp) {
				timeMap.put(String.valueOf(row[0]), (Timestamp) row[1]);
			}
		}

		return timeMap;
	}

}

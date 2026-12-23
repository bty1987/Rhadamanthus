package com.fanglin.sales.dao.impl;

import java.math.BigDecimal;
import java.util.List;

import org.hibernate.Query;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.decoration.dao.impl.DecorationDaoImpl;
import com.fanglin.sales.dao.OalesDao;
import com.fanglin.sales.po.OalesBO;
import com.fanglin.sales.po.OalesPO;
import com.fanglin.utils.Paging;

@Repository("oalesDao")
public class OalesDaoImpl extends DaoImpl<OalesPO> implements OalesDao {

	public OalesDaoImpl() {
		super(OalesPO.class);
	}

	@Override
	public List<OalesPO> pageOales(Paging paging, List<Filter> filters, List<Short> statuses, int company) throws FLException {

		PagingQuery<OalesPO> query = pagingQuery(paging, OalesPO.class);

		query.add(query.getCriterion(OalesPO.COLUMN_COMPANY_STR, company, "eq"));

		if (statuses != null) {
			query.add(Restrictions.in("status", statuses));
		}

		queryFilterExecute(query, filters);

		query.desc("oid");

		return query.list();
	}

	@Override
	public List<OalesPO> pageOalesForAccount(Paging paging, List<Filter> filters, int company) throws FLException {

		PagingQuery<OalesPO> query = pagingQuery(paging, OalesPO.class);

		query.add(query.getCriterion(OalesPO.COLUMN_COMPANY_STR, company, "eq"));
		query.add(query.getCriterion("status", OalesPO.STATUS_CHECK_INT, "eq"));
		query.add(query.getCriterion("accountStatus", OalesPO.ACCOUNT_STATUS_INIT_INT, "eq"));

		queryFilterExecute(query, filters);

		return query.list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<OalesBO> queryOalesByOrderId(String orderId) {
		return session().createCriteria(OalesBO.class).createAlias("decoration", "decoration").add(Restrictions.eq("decoration.orderId", orderId)).list();
	}

	private void queryFilterExecute(PagingQuery<OalesPO> query, List<Filter> filters) throws FLException {
		queryFilterExecute(query, filters, "");
	}

	@Override
	public Long amountOales(String orderId, Short isScale) {

		// 废单(status=6)不计入外销总额(2026-12-23: 2604190019实证, 废单外销单37000元被计入致总额74000元)
		StringBuffer sql = new StringBuffer("SELECT SUM(o.total) FROM sales.oales o where o.orderId = :orderId and o.status != :invalid");

		if (isScale != null) {
			sql.append(" and o.isScale = :isScale");
		}

		Query query = session().createSQLQuery(sql.toString()).setString("orderId", orderId).setShort("invalid", OalesPO.STATUS_INVALID_INI);

		if (isScale != null) {
			query.setShort("isScale", isScale);
		}

		BigDecimal sum = (BigDecimal) query.uniqueResult();

		if (sum == null) {
			sum = BigDecimal.ZERO;
		}

		return sum.longValue();
	}

	public static void queryFilterExecute(PagingQuery<?> query, List<Filter> filters, String prefix) throws FLException {

		if (filters == null) return;

		if (prefix == null) {
			prefix = "";
		}

		if (!"".equals(prefix)) {

			query.alias(prefix, prefix);
			prefix = String.format("%s.", prefix);
		}

		DecorationDaoImpl.queryFilterExcute(query, filters, String.format("%sdecoration", prefix));

		for (Filter filter : filters) {

			String field = filter.getField();
			String data = filter.getData();
			String op = filter.getOp();

			if (field.contains("dept")) {
				query.alias(String.format("%sdept", prefix), "dept");
			} else if (field.contains("region")) {
				query.alias(String.format("%sregion", prefix), "region");
			}

			if ("oales.no".equals(field)) {
				query.add(query.getCriterion(String.format("%sno", prefix), data, op));
			} else if ("oales.status".equals(field)) {
				query.add(query.getCriterion(String.format("%sstatus", prefix), Short.valueOf(data), op));
			} else if ("oales.type".equals(field)) {
				query.add(query.getCriterion(String.format("%stype", prefix), Short.valueOf(data), op));
			} else if ("oales.brand.bid".equals(field)) {
				query.add(query.getCriterion(String.format("%sbid", prefix), Long.valueOf(data), op));
			} else if ("oales.category".equals(field)) {
				query.add(query.getCriterion(String.format("%scategory", prefix), data, op));
			} else if ("oales.createTime".equals(field)) {
				query.timeranges(String.format("%screateTime", prefix), String.format("%screateTime", prefix), data);
			} else if ("oales.confirmTime".equals(field)) {
				query.timeranges(String.format("%sconfirmTime", prefix), String.format("%sconfirmTime", prefix), data);
			} else if ("oales.checkTime".equals(field)) {
				query.timeranges(String.format("%scheckTime", prefix), String.format("%scheckTime", prefix), data);
			} else if ("oales.region.no".equals(field)) {
				query.add(query.getCriterion("region.no", data, op));
			} else if ("oales.dept.no".equals(field)) {
				query.add(query.getCriterion("dept.no", data, op));
			}
		}
	}

}

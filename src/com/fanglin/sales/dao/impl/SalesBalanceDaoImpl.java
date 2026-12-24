package com.fanglin.sales.dao.impl;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.sales.dao.SalesBalanceDao;
import com.fanglin.sales.po.SalesBalanceDO;
import com.fanglin.sales.po.SalesBalancePO;
import com.fanglin.utils.Paging;

@Repository("salesBalanceDao")
public class SalesBalanceDaoImpl extends DaoImpl<SalesBalancePO> implements SalesBalanceDao {

	public SalesBalanceDaoImpl() {
		super(SalesBalancePO.class);
	}

	@Override
	public List<SalesBalanceDO> pageSalesBalance(Paging paging, List<Filter> filters, Short type, int company) throws FLException {

		PagingQuery<SalesBalanceDO> query = pagingQuery(paging, SalesBalanceDO.class);

		query.alias("sales", "sales").add(query.getCriterion(SalesBalancePO.COLUMN_SALESCOMPANY_STR, company, "eq"));

		if (type != null) {
			query.add(query.getCriterion("sales.type", type, "eq"));
		}

		queryFilterExcute(query, filters);

		query.desc("sbid");

		query.setFetchMode("sales");
		query.setFetchMode("sales.decoration");
		query.setFetchMode("sales.decoration.designDept");
		query.setFetchMode("sales.house");
		query.setFetchMode("sales.house.village");
		query.setFetchMode("sales.customer");
		query.setFetchMode("sales.salesman");
		query.setFetchMode("sales.salesman.dept");
		query.setFetchMode("sales.dept");
		query.setFetchMode("sales.instorer");
		query.setFetchMode("sales.creater");
		query.setFetchMode("sales.supplier");
		query.setFetchMode("creater");
		query.setFetchMode("poster");
		query.setFetchMode("salesman");
		query.setFetchMode("dept");
		query.setFetchMode("region");
		query.setFetchMode("brand");
		query.setFetchMode("voster");
		query.setFetchMode("checker");

		return query.list();
	}

	@Override
	public List<SalesBalanceDO> pageSalesBalanceForDompany(Paging paging, List<Filter> filters, Short type, int dompany) throws FLException {

		PagingQuery<SalesBalanceDO> query = pagingQuery(paging, SalesBalanceDO.class);

		query.alias("sales", "sales").add(query.getCriterion(SalesBalancePO.COLUMN_SALESDOMPANY_STR, dompany, "eq"));

		if (type != null) {
			query.add(query.getCriterion("sales.type", type, "eq"));
		}

		queryFilterExcute(query, filters);

		query.desc("sbid");

		query.setFetchMode("sales");
		query.setFetchMode("sales.decoration");
		query.setFetchMode("sales.decoration.designDept");
		query.setFetchMode("sales.house");
		query.setFetchMode("sales.house.village");
		query.setFetchMode("sales.customer");
		query.setFetchMode("sales.salesman");
		query.setFetchMode("sales.salesman.dept");
		query.setFetchMode("sales.dept");
		query.setFetchMode("sales.instorer");
		query.setFetchMode("sales.creater");
		query.setFetchMode("sales.supplier");
		query.setFetchMode("creater");
		query.setFetchMode("poster");
		query.setFetchMode("salesman");
		query.setFetchMode("dept");
		query.setFetchMode("region");
		query.setFetchMode("brand");
		query.setFetchMode("voster");
		query.setFetchMode("checker");

		return query.list();
	}

	@Override
	public List<SalesBalanceDO> pageSalesBalanceForPompany(Paging paging, List<Filter> filters, Short type, int pompany) throws FLException {

		PagingQuery<SalesBalanceDO> query = pagingQuery(paging, SalesBalanceDO.class);

		query.alias("sales", "sales").add(query.getCriterion(SalesBalancePO.COLUMN_SALESPOMPANY_STR, pompany, "eq"));

		if (type != null) {
			query.add(query.getCriterion("sales.type", type, "eq"));
		}

		queryFilterExcute(query, filters);

		query.desc("sbid");

		query.setFetchMode("sales");
		query.setFetchMode("sales.decoration");
		query.setFetchMode("sales.decoration.designDept");
		query.setFetchMode("sales.house");
		query.setFetchMode("sales.house.village");
		query.setFetchMode("sales.customer");
		query.setFetchMode("sales.salesman");
		query.setFetchMode("sales.salesman.dept");
		query.setFetchMode("sales.dept");
		query.setFetchMode("sales.instorer");
		query.setFetchMode("sales.creater");
		query.setFetchMode("sales.supplier");
		query.setFetchMode("creater");
		query.setFetchMode("poster");
		query.setFetchMode("salesman");
		query.setFetchMode("dept");
		query.setFetchMode("region");
		query.setFetchMode("brand");
		query.setFetchMode("voster");
		query.setFetchMode("checker");

		return query.list();
	}

	@Override
	public List<SalesBalanceDO> pageSalesBalanceForSupplier(Paging paging, List<Filter> filters, int pompany, int uid) throws FLException {

		// 同 pageSalesDeliveryItemForSupplier 慢因(跨表 OR 三路 JOIN 全表扫, 慢日志实锤 5~8秒/次):
		// 改三腿 sid 闭包 + 主查询单腿 sid IN(闭包 SQL 详注见 SalesDeliveryItemDaoImpl 同名改造)
		// 闭包结果统一归一 Long(避雷详注见 SalesDeliveryItemDaoImpl 同款改造): sid 列 JDBC 返回类型随真实列型
		// 漂移, in 目标属性 sales.sid 是 long(LongType), 3.6 绑定硬转 ((Long) value), 传 Integer 直接 CCE
		@SuppressWarnings("unchecked")
		List<Number> sidNums = session().createSQLQuery(
				"SELECT sdi.sid FROM sales.salesdeliveryitem sdi INNER JOIN communion.brand b ON sdi.bid = b.bid WHERE b.ocuid = :uid" +
				" UNION SELECT s.sid FROM sales.sales s INNER JOIN communion.brand b2 ON s.bid = b2.bid WHERE b2.ocuid = :uid" +
				" UNION SELECT s2.sid FROM sales.sales s2 WHERE s2.ocuid = :uid")
				.setParameter("uid", uid).list();

		if (sidNums == null || sidNums.isEmpty()) {
			paging.setTotalRecords(0);
			return new ArrayList<SalesBalanceDO>();
		}

		List<Long> sids = new ArrayList<Long>(sidNums.size());
		for (Number sidNum : sidNums) {
			sids.add(sidNum.longValue());
		}

		PagingQuery<SalesBalanceDO> query = pagingQuery(paging, SalesBalanceDO.class);

		query.alias("sales", "sales").add(query.getCriterion("sales.sid", sids, "in"));

		queryFilterExcute(query, filters);

		query.desc("sbid");

		query.setFetchMode("sales");
		query.setFetchMode("sales.decoration");
		query.setFetchMode("sales.decoration.designDept");
		query.setFetchMode("sales.house");
		query.setFetchMode("sales.house.village");
		query.setFetchMode("sales.customer");
		query.setFetchMode("sales.salesman");
		query.setFetchMode("sales.salesman.dept");
		query.setFetchMode("sales.dept");
		query.setFetchMode("sales.instorer");
		query.setFetchMode("sales.creater");
		query.setFetchMode("sales.supplier");
		query.setFetchMode("creater");
		query.setFetchMode("poster");
		query.setFetchMode("salesman");
		query.setFetchMode("dept");
		query.setFetchMode("region");
		query.setFetchMode("brand");
		query.setFetchMode("voster");
		query.setFetchMode("checker");

		return query.list();
	}

	@Override
	public List<SalesBalanceDO> pageSalesBalanceForCheck(Paging paging, List<Filter> filters, Short type, int pompany) throws FLException {

		PagingQuery<SalesBalanceDO> query = pagingQuery(paging, SalesBalanceDO.class);

		query.alias("sales", "sales").add(query.getCriterion(SalesBalancePO.COLUMN_SALESPOMPANY_STR, pompany, "eq"));

		if (type != null) {
			query.add(query.getCriterion("sales.type", type, "eq"));
		}

		query.add(query.getCriterion("status", SalesBalancePO.STATUS_BALANCE_INT, "eq"));
		query.add(query.getCriterion("checkStatus", SalesBalancePO.CHECKSTATUS_INIT_INT, "eq"));

		queryFilterExcute(query, filters);

		query.desc("sbid");

		query.setFetchMode("sales");
		query.setFetchMode("sales.decoration");
		query.setFetchMode("sales.decoration.designDept");
		query.setFetchMode("sales.house");
		query.setFetchMode("sales.house.village");
		query.setFetchMode("sales.customer");
		query.setFetchMode("sales.salesman");
		query.setFetchMode("sales.salesman.dept");
		query.setFetchMode("sales.dept");
		query.setFetchMode("sales.instorer");
		query.setFetchMode("sales.creater");
		query.setFetchMode("sales.supplier");
		query.setFetchMode("creater");
		query.setFetchMode("poster");
		query.setFetchMode("salesman");
		query.setFetchMode("dept");
		query.setFetchMode("region");
		query.setFetchMode("brand");
		query.setFetchMode("voster");
		query.setFetchMode("checker");

		return query.list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<SalesBalancePO> querySalesBalance(long sid, short checkStatus) {
		return session().createCriteria(SalesBalancePO.class).createAlias("sales", "sales").add(Restrictions.eq("sales.sid", sid)).add(Restrictions.eq("checkStatus", checkStatus)).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<SalesBalancePO> querySalesBalanceBySid(long sid) {
		return session().createCriteria(SalesBalancePO.class).createAlias("sales", "sales").add(Restrictions.eq("sales.sid", sid)).addOrder(Order.desc("sbid")).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<SalesBalancePO> querySalesBalanceByOrderId(String orderId, List<Long> sids, short type, short onetype) {

		Criteria query = session().createCriteria(SalesBalancePO.class).createAlias("sales", "sales").add(Restrictions.eq("sales.orderId", orderId)).add(Restrictions.eq("type", type)).add(Restrictions.eq("onetype", onetype));

		if (sids != null && sids.size() > 0) query.add(Restrictions.in("sales.sid", sids));

		return query.list();
	}

	@Override
	public SalesBalancePO querySalesBalance(long sid, short type, short onetype) {
		return (SalesBalancePO) session().createCriteria(SalesBalancePO.class).createAlias("sales", "sales").add(Restrictions.eq("type", type)).add(Restrictions.eq("onetype", onetype)).add(Restrictions.eq("sales.sid", sid)).setMaxResults(1).uniqueResult();
	}

	@Override
	public SalesBalancePO querySalesBalance(long sid, long bid, short type, short onetype) {
		return (SalesBalancePO) session().createCriteria(SalesBalancePO.class).createAlias("sales", "sales").createAlias("brand", "brand").add(Restrictions.eq("type", type)).add(Restrictions.eq("onetype", onetype)).add(Restrictions.eq("sales.sid", sid)).add(Restrictions.eq("brand.bid", bid)).setMaxResults(1).uniqueResult();
	}

	@Override
	public SalesBalancePO querySalesBalance(long sid, long bid, short type, short onetype, short deliverSchedule) {
		return (SalesBalancePO) session().createCriteria(SalesBalancePO.class).createAlias("sales", "sales").createAlias("brand", "brand").add(Restrictions.eq("type", type)).add(Restrictions.eq("onetype", onetype)).add(Restrictions.eq("deliverSchedule", deliverSchedule)).add(Restrictions.eq("sales.sid", sid)).add(Restrictions.eq("brand.bid", bid)).setMaxResults(1).uniqueResult();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<SalesBalancePO> querySalesBalanceByRid(long rid) {
		return session().createCriteria(SalesBalancePO.class).add(Restrictions.eq("refunds.rid", rid)).list();
	}

	@Override
	public int countSalesBalance(long sid, short type, short onetype, short checkStatus) throws FLException {

		String sql = "SELECT count(*) FROM sales.salesbalance where sid = :sid AND type = :type AND onetype = :onetype AND checkstatus = :checkStatus";

		BigInteger count = (BigInteger) session().createSQLQuery(sql).setLong("sid", sid).setShort("type", type).setShort("onetype", onetype).setShort("checkStatus", checkStatus).uniqueResult();

		return count.intValue();
	}

	@Override
	public int updateSalesBalance(long sid, short onetype, String field, short status) {

		String sql = "UPDATE sales.salesbalance SET %s = :status WHERE sid = :sid AND onetype = :onetype";

		session().createSQLQuery(String.format(sql, field)).setLong("sid", sid).setLong("sid", sid).setShort("onetype", onetype).setShort("status", status).executeUpdate();

		return 0;
	}

	private void queryFilterExcute(PagingQuery<SalesBalanceDO> query, List<Filter> filters) throws FLException {

		if (filters == null) return;

		// sales.orderId旁路: DO宿主的sales为SalesDO(无平铺orderId, 路径=decoration.orderId), 共享静态该分支必炸
		// (queryDecorationPayment同族前车), 拦截后自消费, 其余过滤器照旧委托共享静态
		List<Filter> rest = new ArrayList<Filter>();

		for (Filter filter : filters) {

			if ("sales.orderId".equals(filter.getField())) {
				query.alias("sales.decoration", "salesDecoration");
				query.add(query.getCriterion("salesDecoration.orderId", filter.getData(), filter.getOp()));
			} else {
				rest.add(filter);
			}
		}

		SalesDaoImpl.queryFilterExcute(query, rest, "sales");

		for (Filter filter : rest) {

			String field = filter.getField();
			String data = filter.getData();
			String op = filter.getOp();

			if (SalesBalancePO.COLUMN_STATUS_STR.equals(field)) {
				query.add(query.getCriterion(SalesBalancePO.COLUMN_STATUS_STR, Short.valueOf(data), op));
			} else if (SalesBalancePO.COLUMN_TYPE_STR.equals(field)) {
				query.add(query.getCriterion(SalesBalancePO.COLUMN_TYPE_STR, Short.valueOf(data), op));
			} else if (SalesBalancePO.COLUMN_DELIVERSTATUS_STR.equals(field)) {
				query.add(query.getCriterion(SalesBalancePO.COLUMN_DELIVERSTATUS_STR, Short.valueOf(data), op));
			} else if (SalesBalancePO.COLUMN_VERIFYSTATUS_STR.equals(field)) {
				query.add(query.getCriterion(SalesBalancePO.COLUMN_VERIFYSTATUS_STR, Short.valueOf(data), op));
			} else if (SalesBalancePO.COLUMN_CONFIRMSTATUS_STR.equals(field)) {
				query.add(query.getCriterion(SalesBalancePO.COLUMN_CONFIRMSTATUS_STR, Short.valueOf(data), op));
			} else if (SalesBalancePO.COLUMN_CREATETIME_STR.equals(field)) {
				query.timeranges(SalesBalancePO.COLUMN_CREATETIME_STR, filter.getData());
			} else if (SalesBalancePO.COLUMN_VENDERTIME_STR.equals(field)) {
				query.timeranges(SalesBalancePO.COLUMN_VENDERTIME_STR, filter.getData());
			} else if (SalesBalancePO.COLUMN_POSTTIME_STR.equals(field)) {
				query.timeranges(SalesBalancePO.COLUMN_POSTTIME_STR, filter.getData());
			}
		}
	}

	private static void queryFilterExcute(PagingQuery<?> query, List<Filter> filters, String prefix) throws FLException {

		if (filters == null) return;

		SalesDaoImpl.queryFilterExcute(query, filters, "sales");

		for (Filter filter : filters) {

			String field = filter.getField();
			String data = filter.getData();
			String op = filter.getOp();

			if (SalesBalancePO.COLUMN_STATUS_STR.equals(field)) {
				query.add(query.getCriterion(SalesBalancePO.COLUMN_STATUS_STR, Short.valueOf(data), op));
			} else if (SalesBalancePO.COLUMN_TYPE_STR.equals(field)) {
				query.add(query.getCriterion(SalesBalancePO.COLUMN_TYPE_STR, Short.valueOf(data), op));
			} else if (SalesBalancePO.COLUMN_DELIVERSTATUS_STR.equals(field)) {
				query.add(query.getCriterion(SalesBalancePO.COLUMN_DELIVERSTATUS_STR, Short.valueOf(data), op));
			} else if (SalesBalancePO.COLUMN_VERIFYSTATUS_STR.equals(field)) {
				query.add(query.getCriterion(SalesBalancePO.COLUMN_VERIFYSTATUS_STR, Short.valueOf(data), op));
			} else if (SalesBalancePO.COLUMN_CONFIRMSTATUS_STR.equals(field)) {
				query.add(query.getCriterion(SalesBalancePO.COLUMN_CONFIRMSTATUS_STR, Short.valueOf(data), op));
			} else if (SalesBalancePO.COLUMN_CREATETIME_STR.equals(field)) {
				query.timeranges(SalesBalancePO.COLUMN_CREATETIME_STR, filter.getData());
			} else if (SalesBalancePO.COLUMN_VENDERTIME_STR.equals(field)) {
				query.timeranges(SalesBalancePO.COLUMN_VENDERTIME_STR, filter.getData());
			} else if (SalesBalancePO.COLUMN_POSTTIME_STR.equals(field)) {
				query.timeranges(SalesBalancePO.COLUMN_POSTTIME_STR, filter.getData());
			}
		}
	}
}

package com.fanglin.sales.dao.impl;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.sales.dao.SalesDeliveryItemDao;
import com.fanglin.sales.po.SalesDeliveryItemPO;
import com.fanglin.sales.po.SalesDeliveryItemSO;
import com.fanglin.sales.po.SalesPO;
import com.fanglin.utils.Paging;

@Repository("salesDeliveryItemDao")
public class SalesDeliveryItemDaoImpl extends DaoImpl<SalesDeliveryItemPO> implements SalesDeliveryItemDao {

	public SalesDeliveryItemDaoImpl() {
		super(SalesDeliveryItemPO.class);
	}

	@Override
	public List<SalesDeliveryItemSO> pageSalesDeliveryItem(Paging paging, List<Filter> filters, int company) throws FLException {

		PagingQuery<SalesDeliveryItemSO> query = pagingQuery(paging, SalesDeliveryItemSO.class);

		queryFilterExcute(query, filters);

		query.desc("sdiid");

		return query.list();
	}

	@Override
	public List<SalesDeliveryItemSO> pageSalesDeliveryItem(Paging paging, List<Filter> filters, int company, int uid) throws FLException {

		@SuppressWarnings("unchecked")
		List<Number> sidNums = session().createSQLQuery("SELECT sdi.sid FROM sales.salesdeliveryitem sdi INNER JOIN communion.brand b ON sdi.bid = b.bid WHERE b.ocuid = :uid" + " UNION SELECT s.sid FROM sales.sales s INNER JOIN communion.brand b2 ON s.bid = b2.bid WHERE b2.ocuid = :uid" + " UNION SELECT s2.sid FROM sales.sales s2 WHERE s2.ocuid = :uid").setParameter("uid", uid).list();

		if (sidNums == null || sidNums.isEmpty()) {
			paging.setTotalRecords(0);
			return new ArrayList<SalesDeliveryItemSO>();
		}

		List<Long> sids = new ArrayList<Long>(sidNums.size());
		for (Number sidNum : sidNums) {
			sids.add(sidNum.longValue());
		}

		PagingQuery<SalesDeliveryItemSO> query = pagingQuery(paging, SalesDeliveryItemSO.class);

		// 闭包求并后主查询单腿: sales.sid(ManyToOne主键路径, Hibernate用FK列不额外JOIN)走 idx_sdi_sid; filters 的 sales.* 字段翻译仍依赖 sales alias
		query.alias("sales", "sales").add(query.getCriterion("sales.sid", sids, "in"));

		queryFilterExcute(query, filters);

		query.desc("sdiid");

		return query.list();
	}

	@Override
	public List<SalesDeliveryItemSO> pageSalesDeliveryItemForInstorer(Paging paging, List<Filter> filters, int company, int uid) throws FLException {

		PagingQuery<SalesDeliveryItemSO> query = pagingQuery(paging, SalesDeliveryItemSO.class);

		// 驻店/导购双身份: 单据的驻店人或导购人是登录人即命中(sales.instorer/guider生产零null, inner join安全)
		query.alias("sales", "sales").alias("sales.instorer", "instorer").alias("sales.guider", "guider").add(Restrictions.or(query.getCriterion(SalesPO.COLUMN_IUID_STR, uid, "eq"), query.getCriterion(SalesPO.COLUMN_GUID_STR, uid, "eq")));

		queryFilterExcute(query, filters);

		query.desc("sdiid");

		return query.list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<SalesDeliveryItemPO> querySalesDeliveryItem(long sid) {
		return session().createCriteria(SalesDeliveryItemPO.class).createAlias("sales", "sales").add(Restrictions.eq("sales.sid", sid)).list();
	}

	@Override
	public SalesDeliveryItemPO querySalesDeliveryItemBySiid(Long siid) {
		return (SalesDeliveryItemPO) session().createCriteria(SalesDeliveryItemPO.class).add(Restrictions.eq(SalesDeliveryItemPO.COLUMN_SIID_LONG, siid)).setMaxResults(1).uniqueResult();
	}

	@Override
	public int countSalesDeliveryItem(long sid, short status) {

		String sql = "SELECT count(*) FROM sales.salesdeliveryitem where sid = :sid and status < :status";

		BigInteger count = (BigInteger) session().createSQLQuery(sql).setLong("sid", sid).setShort("status", status).uniqueResult();

		return count.intValue();
	}

	private void queryFilterExcute(PagingQuery<SalesDeliveryItemSO> query, List<Filter> filters) throws FLException {

		if (filters == null) return;

		// 装修单号条件(field=sales.orderId)在本实体精确解析: SalesDeliveryItemSO→sales(SalesDO)→decoration→orderId;
		// 先摘除再委托, 共享白名单的sales.orderId分支按SalesPO独立列翻译, 在SalesDO上无orderId属性即QueryException(2026-12-18 pageSalesDeliveryItemForInstorer实证)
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

			if ("status".equals(field)) {
				query.add(query.getCriterion("status", Short.valueOf(data), op));
			} else if ("company".equals(field)) {
				query.add(query.getCriterion("company", Integer.valueOf(data), op));
			} else if ("statuses".equals(field)) {
				query.add(query.getCriterion("status", filter.getShorts(), "in"));
			} else if (SalesDeliveryItemPO.COLUMN_CREATETIME_STR.equals(field)) {
				query.timeranges(SalesDeliveryItemPO.COLUMN_CREATETIME_STR, filter.getData());
			} else if (SalesDeliveryItemPO.COLUMN_TRANTIME_STR.equals(field)) {
				query.timeranges(SalesDeliveryItemPO.COLUMN_TRANTIME_STR, filter.getData());
			} else if (SalesDeliveryItemPO.COLUMN_CHECKTIME_STR.equals(field)) {
				query.timeranges(SalesDeliveryItemPO.COLUMN_CHECKTIME_STR, filter.getData());
			} else if (SalesDeliveryItemPO.COLUMN_CONFIRMTIME_STR.equals(field)) {
				query.timeranges(SalesDeliveryItemPO.COLUMN_CONFIRMTIME_STR, filter.getData());
			} else if (SalesDeliveryItemPO.COLUMN_FINISHTIME_STR.equals(field)) {
				query.timeranges(SalesDeliveryItemPO.COLUMN_FINISHTIME_STR, filter.getData());
			} else if (SalesDeliveryItemPO.COLUMN_GOODSNAME_STR.equals(field)) {
				query.alias("salesItem", "salesItem");
				query.alias("salesItem.goods", "goods");
				query.add(query.getCriterion(SalesDeliveryItemPO.COLUMN_GOODSNAME_STR, data, op));
			} else if ("traner".equals(field)) {
				query.alias("traner", "traner");
				query.add(query.getCriterion(SalesDeliveryItemPO.COLUMN_TRANERID_STR, data, op));
			} else if (SalesDeliveryItemPO.COLUMN_STATUS_STR.equals(field)) {
				query.timeranges(SalesDeliveryItemPO.COLUMN_STATUS_STR, filter.getData());
			} else if ("creater".equals(field)) {
				query.alias("creater", "creater");
				query.add(query.getCriterion(SalesDeliveryItemPO.COLUMN_CREATEID_STR, data, op));
			} else if ("checker".equals(field)) {
				query.alias("checker", "checker");
				query.add(query.getCriterion(SalesDeliveryItemPO.COLUMN_CHECKER_STR, data, op));
			} else if ("confirmer".equals(field)) {
				query.alias("confirmer", "confirmer");
				query.add(query.getCriterion(SalesDeliveryItemPO.COLUMN_CONFIRMER_STR, data, op));
			} else if ("finisher".equals(field)) {
				query.alias("finisher", "finisher");
				query.add(query.getCriterion(SalesDeliveryItemPO.COLUMN_FINISHER_STR, data, op));
			}
		}
	}
}

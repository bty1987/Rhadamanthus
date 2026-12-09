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
import com.fanglin.sales.po.SalesPO;
import com.fanglin.utils.Paging;

@Repository("salesDeliveryItemDao")
public class SalesDeliveryItemDaoImpl extends DaoImpl<SalesDeliveryItemPO> implements SalesDeliveryItemDao {

	public SalesDeliveryItemDaoImpl() {
		super(SalesDeliveryItemPO.class);
	}

	@Override
	public List<SalesDeliveryItemPO> pageSalesDeliveryItem(Paging paging, List<Filter> filters, int company) throws FLException {

		PagingQuery<SalesDeliveryItemPO> query = pagingQuery(paging, SalesDeliveryItemPO.class);

		queryFilterExcute(query, filters);

		query.desc("sdiid");

		return query.list();
	}

	@Override
	public List<SalesDeliveryItemPO> pageSalesDeliveryItem(Paging paging, List<Filter> filters, int company, int uid) throws FLException {

		// 供应商可见 sid 闭包(2026-12-09 慢日志实锤: 原跨表 OR 三路 JOIN 使 count/取数每次全表扫
		// salesdeliveryitem ≈690万行, 5~8秒/次, 单日 2600+ 次进慢日志; MySQL 对跨表 OR 无法逐路走索引,
		// 改为三段索引轻查询求并后主查询单腿 sid IN):
		//   腿1 配送项品牌归属: salesdeliveryitem.bid -> brand.ocuid = uid
		//   腿2 销售单品牌归属: sales.bid -> brand.ocuid = uid
		//   腿3 销售单直挂厂商: sales.ocuid = uid(supplier 关联列, SalesPO:271, 非 iuid)
		// 各腿走 114号DDL 索引(idx_sdi_bid/idx_sales_bid/idx_brand_ocuid/idx_sales_ocuid), 毫秒级
		// 闭包结果统一归一 Long: sid 列 JDBC 返回类型随真实列型漂移(INT→Integer/BIGINT→Long), 而 in 目标属性
		// sales.sid 是 long(Hibernate LongType), 3.6 in 绑定元素按属性类型硬转 ((Long) value), 传 Integer 直接
		// CCE(12-09 15:59 生产实锤 pageSalesDeliveryItemForSupplier); 声明成 List<Integer> 泛型只是擦除谎言
		@SuppressWarnings("unchecked")
		List<Number> sidNums = session().createSQLQuery(
				"SELECT sdi.sid FROM sales.salesdeliveryitem sdi INNER JOIN communion.brand b ON sdi.bid = b.bid WHERE b.ocuid = :uid" +
				" UNION SELECT s.sid FROM sales.sales s INNER JOIN communion.brand b2 ON s.bid = b2.bid WHERE b2.ocuid = :uid" +
				" UNION SELECT s2.sid FROM sales.sales s2 WHERE s2.ocuid = :uid")
				.setParameter("uid", uid).list();

		if (sidNums == null || sidNums.isEmpty()) {
			paging.setTotalRecords(0);
			return new ArrayList<SalesDeliveryItemPO>();
		}

		List<Long> sids = new ArrayList<Long>(sidNums.size());
		for (Number sidNum : sidNums) {
			sids.add(sidNum.longValue());
		}

		PagingQuery<SalesDeliveryItemPO> query = pagingQuery(paging, SalesDeliveryItemPO.class);

		// 闭包求并后主查询单腿: sales.sid(ManyToOne主键路径, Hibernate用FK列不额外JOIN)走 idx_sdi_sid; filters 的 sales.* 字段翻译仍依赖 sales alias
		query.alias("sales", "sales").add(query.getCriterion("sales.sid", sids, "in"));

		queryFilterExcute(query, filters);

		query.desc("sdiid");

		return query.list();
	}

	@Override
	public List<SalesDeliveryItemPO> pageSalesDeliveryItemForInstorer(Paging paging, List<Filter> filters, int company, int uid) throws FLException {

		PagingQuery<SalesDeliveryItemPO> query = pagingQuery(paging, SalesDeliveryItemPO.class);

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

	private void queryFilterExcute(PagingQuery<SalesDeliveryItemPO> query, List<Filter> filters) throws FLException {

		if (filters == null) return;

		SalesDaoImpl.queryFilterExcute(query, filters, "sales");

		for (Filter filter : filters) {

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

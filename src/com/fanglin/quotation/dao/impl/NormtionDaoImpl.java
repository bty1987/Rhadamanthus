package com.fanglin.quotation.dao.impl;

import java.util.List;

import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.core.vo.Filter;
import com.fanglin.quotation.dao.NormtionDao;
import com.fanglin.quotation.po.NormoodItemPO;
import com.fanglin.quotation.po.NormriceItemPO;
import com.fanglin.quotation.po.NormtionDO;
import com.fanglin.quotation.po.NormtionPO;
import com.fanglin.utils.Paging;

@Repository("normtionDao")
public class NormtionDaoImpl extends DaoImpl<NormtionPO> implements NormtionDao {

	public NormtionDaoImpl() {
		super(NormtionPO.class);
	}

	@Override
	public List<NormtionDO> pageNormtion(Paging paging, List<Filter> filters, Integer company) {

		PagingQuery<NormtionDO> query = pagingQuery(paging, NormtionDO.class);

		query.alias("decoration", "decoration");

		query.add(query.getCriterion("decoration.company", company, "eq"));

		queryFilterExcute(query, filters);

		query.desc("createTime");

		return query.list();
	}

	@Override
	public NormtionPO queryNormtion(String orderId, long qid) {

		NormtionPO normtionPO = (NormtionPO) createCriteria(NormtionPO.class).add(Restrictions.eq("orderId", orderId)).add(Restrictions.eq("qid", qid)).setMaxResults(1).uniqueResult();

		if (normtionPO != null) return normtionPO;

		return (NormtionPO) createCriteria(NormtionPO.class).add(Restrictions.eq("orderId", orderId)).addOrder(Order.asc("nid")).setMaxResults(1).uniqueResult();
	}

	@Override
	public NormtionPO queryNormtionByQid(long qid) {
		return (NormtionPO) createCriteria(NormtionPO.class).add(Restrictions.eq("qid", qid)).setMaxResults(1).uniqueResult();
	}

	@Override
	public boolean isNormtionLocked(long qid) {

		NormtionPO normtionPO = queryNormtionByQid(qid);

		return normtionPO != null && normtionPO.getLockStatus() == NormtionPO.LOCK_STATUS_LOCKED_INT;
	}

	@Override
	public int countNormItemBySource(int index, long qid, long sid, short type) {

		String where = " where qid = :qid and sid = :sid and type = :type";

		String sql = "select (select count(*) from quotation." + NormriceItemPO.tableName(index) + where + ")"
				+ " + (select count(*) from quotation." + NormoodItemPO.tableName(index) + where + ")"
				+ " + (select count(*) from quotation.normtimeitem" + where + ")";

		Number num = (Number) session().createSQLQuery(sql).setLong("qid", qid).setLong("sid", sid).setShort("type", type).uniqueResult();

		return num == null ? 0 : num.intValue();
	}

	private void queryFilterExcute(PagingQuery<?> query, List<Filter> filters) {

		if (filters == null) return;

		for (Filter filter : filters) {

			String field = filter.getField();
			String data = filter.getData();
			String op = filter.getOp();

			if ("orderId".equals(field)) {
				query.alias("decoration", "decoration");
				query.add(query.getCriterion("decoration.orderId", data, op));
			} else if ("issplite".equals(field)) {
				// 默认参数(2026-12-22): 只查需要拆单的定额单(split=1拆单锁定, 版本拆单口径同步落锁), 客户端传 normtion.issplite=1
				query.add(query.getCriterion("split", Short.valueOf(data), "eq"));
			} else if ("villageId".equals(field)) {
				query.alias("decoration.house", "house");
				query.alias("house.village", "village");
				query.add(query.getCriterion("village.no", data, op));
			} else if ("designerId".equals(field)) {
				query.alias("decoration.designer", "designer");
				query.add(query.getCriterion("designer.userId", data, op));
			} else if ("salesmanId".equals(field)) {
				query.alias("decoration.salesman", "salesman");
				query.add(query.getCriterion("salesman.userId", data, op));
			} else if ("customerName".equals(field)) {
				query.alias("decoration.customer", "customer");
				query.add(query.getCriterion("customer.name", data, op));
			} else if ("decorationOrderStatus".equals(field)) {
				query.alias("decoration", "decoration");
				query.add(query.getCriterion("decoration.status", Short.valueOf(data), op));
			} else if ("createTime".equals(field)) {
				query.timeranges("createTime", "createTime", data);
			} else if ("status".equals(field)) {
				query.add(query.getCriterion("status", Short.valueOf(data), op));
			} else if ("split".equals(field)) {
				query.add(query.getCriterion("split", Short.valueOf(data), op));
			}
		}
	}

}

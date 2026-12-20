/**
 * @File Name     : QuotationAssignRequestDaoImpl.java
 * @Package      : com.fanglin.quotation.dao.impl
 * @Version       : 1.0
 * @Date          : 2026-03-20
 * @Copyright     : Copyright Creators 2026
 * @Author        : Claude AI
 * @Describing    : 装修单预算分配请求表 DAO 实现类
 */

package com.fanglin.quotation.dao.impl;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.ProjectionList;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.core.vo.Filter;
import com.fanglin.quotation.dao.QuotationAssignRequestDao;
import com.fanglin.quotation.po.QuotationAssignRequestPO;
import com.fanglin.utils.Paging;

/**
 * 装修单预算分配请求表 DAO 实现类
 * 
 * @author Claude AI
 * @date 2026-03-20
 */
@Repository("quotationAssignRequestDao")
public class QuotationAssignRequestDaoImpl extends DaoImpl<QuotationAssignRequestPO> implements QuotationAssignRequestDao {

	private static final int QUEUE_MAX_RESULTS_INT = 500;

	/**
	 * 构造函数
	 */
	public QuotationAssignRequestDaoImpl() {
		super(QuotationAssignRequestPO.class);
	}

	@Override
	public List<QuotationAssignRequestPO> pageQuotationAssignRequest(Paging paging, List<Filter> filters, Integer company) {

		PagingQuery<QuotationAssignRequestPO> query = pagingQuery(paging, QuotationAssignRequestPO.class);

		// 嵌套属性路径必须先建 alias(Hibernate 3.6 Criteria 无 alias 嵌套路径即 could not resolve property, 12-10 实锤)
		query.alias("company", "company").alias("user", "user");

		// 按公司筛选（company=0或null表示不过滤）
		if (company != null && company > 0) {
			query.add(query.getCriterion("company.cid", company, "eq"));
		}

		// 处理动态过滤条件
		queryFilterExcute(query, filters);

		// 按主键倒序
		query.desc("qarid");

		return query.list();
	}

	@Override
	public List<QuotationAssignRequestPO> pageQuotationAssignRequestByUserId(Paging paging, List<Filter> filters, String userId) {

		PagingQuery<QuotationAssignRequestPO> query = pagingQuery(paging, QuotationAssignRequestPO.class);

		// 嵌套属性路径必须先建 alias(同上); queryFilterExcute 动态过滤(user.uid/user.currentName/company.cid)同依赖
		query.alias("user", "user").alias("company", "company");

		// 直接按userId过滤（user关联对象的userId字段）; 不再排除已分配, 否则预算员看不到手上在做的单
		query.add(query.getCriterion("user.userId", userId, "eq"));

		// 处理动态过滤条件
		queryFilterExcute(query, filters);

		// 按主键倒序
		query.desc("qarid");

		return query.list();
	}

	@Override
	public QuotationAssignRequestPO queryQuotationAssignRequestForActive(String orderId) {
		return (QuotationAssignRequestPO) createCriteria(QuotationAssignRequestPO.class).add(Restrictions.eq("orderId", orderId)).add(Restrictions.lt("status", QuotationAssignRequestPO.STATUS_COMPLETED_INT)).setMaxResults(1).uniqueResult();
	}

	@Override
	public QuotationAssignRequestPO queryQuotationAssignRequestForPending(String orderId) {
		return (QuotationAssignRequestPO) createCriteria(QuotationAssignRequestPO.class).add(Restrictions.eq("orderId", orderId)).add(Restrictions.eq("status", QuotationAssignRequestPO.STATUS_PENDING_INT)).setMaxResults(1).uniqueResult();
	}

	@Override
	public QuotationAssignRequestPO queryQuotationAssignRequestForAssigned(String orderId) {
		return (QuotationAssignRequestPO) createCriteria(QuotationAssignRequestPO.class).add(Restrictions.eq("orderId", orderId)).add(Restrictions.eq("status", QuotationAssignRequestPO.STATUS_ASSIGNED_INT)).setMaxResults(1).uniqueResult();
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<QuotationAssignRequestPO> queryQuotationAssignRequestForQueue() {

		Criteria criteria = createCriteria(QuotationAssignRequestPO.class).add(Restrictions.eq("status", QuotationAssignRequestPO.STATUS_PENDING_INT));

		// 队列顺序: 优先级(1最高) → 请求时间 → 主键, 先到先得(原按主键倒序为后进先出, 早入队的单反而饿死)
		criteria.addOrder(Order.asc("priority")).addOrder(Order.asc("requestTime")).addOrder(Order.asc("qarid")).setMaxResults(QUEUE_MAX_RESULTS_INT);

		return criteria.list();
	}

	@Override
	public int countQuotationAssignRequestByUid(int uid) {
		// 统计该预算员已分配且未完成的任务数量
		Criteria criteria = createCriteria(QuotationAssignRequestPO.class).add(Restrictions.eq("status", QuotationAssignRequestPO.STATUS_ASSIGNED_INT)).createAlias("user", "u").add(Restrictions.eq("u.uid", uid));

		Number count = (Number) criteria.setProjection(Projections.rowCount()).uniqueResult();
		return count != null ? count.intValue() : 0;
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<Object[]> countQuotationAssignRequestForUser() {

		// 批量统计所有预算员已分配且未完成的任务数（status = 2），按 uid 分组
		// 一次查询替代循环内逐个 count，消除 N+1
		Criteria criteria = createCriteria(QuotationAssignRequestPO.class).add(Restrictions.eq("status", QuotationAssignRequestPO.STATUS_ASSIGNED_INT)).createAlias("user", "u");

		// 投影：分组键 uid + 计数，结果每行 [uid, count]
		ProjectionList projectionList = Projections.projectionList();

		projectionList.add(Projections.groupProperty("u.uid"));
		projectionList.add(Projections.rowCount());

		criteria.setProjection(projectionList);

		return criteria.list();
	}

	/**
	 * 执行过滤条件
	 * 
	 * @param query 分页查询对象
	 * @param filters 过滤条件列表
	 */
	private void queryFilterExcute(PagingQuery<?> query, List<Filter> filters) {

		if (filters == null) return;

		for (Filter filter : filters) {

			String field = filter.getField();
			String data = filter.getData();
			String op = filter.getOp();

			if ("status".equals(field)) {
				// 状态：精确匹配
				query.add(query.getCriterion("status", Short.valueOf(data), op));
			} else if ("orderId".equals(field)) {
				// 装修单号：模糊匹配
				query.add(query.getCriterion("orderId", data, op));
			} else if ("uid".equals(field)) {
				// 预算员UID：精确匹配（user关联对象的uid字段）
				query.add(query.getCriterion("user.uid", Integer.valueOf(data), op));
			} else if ("userName".equals(field)) {
				// 预算员姓名：模糊匹配（user关联对象的currentName字段）
				query.alias("user", "user");
				query.add(query.getCriterion("user.currentName", data, op));
			} else if ("requestUserName".equals(field)) {
				// 请求人姓名：模糊匹配（requestUser关联对象的currentName字段）
				query.alias("requestUser", "requestUser");
				query.add(query.getCriterion("requestUser.currentName", data, op));
			} else if ("assignTime".equals(field)) {
				// 分配时间：范围查询
				query.timeranges("assignTime", data);
			} else if ("requestTime".equals(field)) {
				// 请求时间：范围查询
				query.timeranges("requestTime", data);
			} else if ("finishTime".equals(field)) {
				// 完成时间：范围查询
				query.timeranges("finishTime", data);
			} else if ("company".equals(field)) {
				// 公司：通过filter动态筛选（支持跨公司查询）
				query.add(query.getCriterion("company.cid", Integer.valueOf(data), op));
			}
		}
	}

}

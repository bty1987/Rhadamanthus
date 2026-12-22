package com.fanglin.core.dao.impl;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.hibernate.Criteria;
import org.hibernate.FetchMode;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Criterion;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.hibernate.type.StringType;

import com.fanglin.core.dao.GenericDao;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.Paging;
import com.fanglin.utils.SystemConfig;

public abstract class GenericDaoImpl implements GenericDao {

	protected SessionFactory sessionFactory;

	protected SessionFactory communionSessionFactory;

	protected SessionFactory financeSessionFactory;

	public SessionFactory getSessionFactory() {
		return sessionFactory;
	}

	public void setSessionFactory(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}

	protected Session session() {
		return this.sessionFactory.getCurrentSession();
	}

	public SessionFactory getCommunionSessionFactory() {
		return communionSessionFactory;
	}

	public void setCommunionSessionFactory(SessionFactory communionSessionFactory) {
		this.communionSessionFactory = communionSessionFactory;
	}

	protected Session communionSession() {
		return this.communionSessionFactory.getCurrentSession();
	}

	public SessionFactory getFinanceSessionFactory() {
		return financeSessionFactory;
	}

	public void setFinanceSessionFactory(SessionFactory financeSessionFactory) {
		this.financeSessionFactory = financeSessionFactory;
	}

	protected Session financeSession() {
		return this.financeSessionFactory.getCurrentSession();
	}

	@Override
	public void delete(Object obj) {
		session().delete(obj);
	}

	@Override
	public void save(Object obj) {
		session().save(obj);
	}

	@Override
	public void merge(Object obj) {
		session().merge(obj);
	}

	@Override
	public void update(Object obj) {
		session().update(obj);
	}

	@Override
	public void refresh(Object obj) {
		session().refresh(obj);
	}

	protected Query createQuery(String hql) {
		Query query = session().createQuery(hql);
		return query;
	}

	protected SQLQuery createSQLQuery(String sql) {
		return session().createSQLQuery(sql);
	}

	@SuppressWarnings("unchecked")
	protected <E> E get(Class<E> clazz, Serializable id) {
		return (E) session().get(clazz, id);
	}

	protected void delete(Class<?> clazz, Serializable id) {
		Session session = session();
		Object obj = session().get(clazz, id);
		if (obj != null) {
			session.delete(obj);
		}
	}

	protected Criteria createCriteria(Class<?> clazz) {
		return session().createCriteria(clazz);
	}

	/**
	 * 多值IN条件统一构建(searcher selectMultiple提交 data=逗号串): DAO按字段类型四选一调用; 空串/全空元素=条件不生效返恒真1=1, 取反(not in)由调用方包 Restrictions.not; 元素按指定类型解析(Hibernate in按属性类型绑定, 元素类型须与列匹配), 解析失败上抛由拦截器统一转JSON
	 */
	public static Criterion inShortValues(String propertyName, String data) {

		return inValues(propertyName, data, new ValueParser<Short>() {
			public Short parse(String item) {
				return Short.valueOf(item);
			}
		});
	}

	public static Criterion inIntValues(String propertyName, String data) {

		return inValues(propertyName, data, new ValueParser<Integer>() {
			public Integer parse(String item) {
				return Integer.valueOf(item);
			}
		});
	}

	public static Criterion inLongValues(String propertyName, String data) {

		return inValues(propertyName, data, new ValueParser<Long>() {
			public Long parse(String item) {
				return Long.valueOf(item);
			}
		});
	}

	public static Criterion inStringValues(String propertyName, String data) {

		return inValues(propertyName, data, new ValueParser<String>() {
			public String parse(String item) {
				return item;
			}
		});
	}

	private static Criterion inValues(String propertyName, String data, ValueParser<?> parser) {

		List<Object> values = new ArrayList<Object>();

		if (data != null && data.trim().length() > 0) {

			for (String part : data.split(",")) {

				String item = part.trim();

				if (item.length() > 0) values.add(parser.parse(item));
			}
		}

		if (values.isEmpty()) {
			return Restrictions.sqlRestriction("1=1");
		}

		return Restrictions.in(propertyName, values);
	}

	public interface ValueParser<T> {
		T parse(String item);
	}

	@Override
	public void saveOrUpdate(Object obj) {
		session().saveOrUpdate(obj);
	}

	@Override
	public void flush() {
		session().flush();
	}

	@Override
	public void clear() {
		session().clear();
	}

	protected <E> TopQuery<E> topQuery(int maxResults, Class<E> clazz) {
		return new TopQuery<E>(maxResults, clazz, null);
	}

	protected <E> TopQuery<E> topQuery(int maxResults, Class<E> clazz, String cacheRegion) {
		return new TopQuery<E>(maxResults, clazz, cacheRegion);
	}

	protected <E> PagingQuery<E> pagingQuery(Paging paging, Class<E> clazz) {
		return new PagingQuery<E>(paging, clazz, null);
	}

	protected <E> PagingQuery<E> pagingQuery(Paging paging, Class<E> clazz, String cacheRegion) {
		return new PagingQuery<E>(paging, clazz, cacheRegion);
	}

	protected class TopQuery<T> implements Serializable {
		private static final long serialVersionUID = 8331182441328915375L;

		String cacheRegion;

		Class<T> clazz;

		List<Criterion> criterions = null;

		List<String> fetchPaths = null;

		List<Order> orders = null;

		Map<String, Alias> aliases = null;

		int maxResults;

		public TopQuery(int maxResults, Class<T> clazz, String cacheRegion) {
			this.maxResults = maxResults;
			this.clazz = clazz;
			this.cacheRegion = cacheRegion;
		}

		public TopQuery<T> add(Criterion c) {
			if (criterions == null) {
				criterions = new LinkedList<Criterion>();
			}
			criterions.add(c);
			return this;
		}

		/**
		 * 关联 JOIN 预取(N+1 治理): 对 LAZY 多对一关联单 SQL LEFT JOIN 带出, 配合 PO 只读关联(insertable/updatable=false)使用
		 */
		public TopQuery<T> setFetchMode(String associationPath) {
			if (fetchPaths == null) {
				fetchPaths = new LinkedList<String>();
			}
			fetchPaths.add(associationPath);
			return this;
		}

		@SuppressWarnings("unchecked")
		public Criterion getCriterion(String propertyName, Object value, String op) {

			if ("eq".equals(op)) {
				return Restrictions.eq(propertyName, value);
			} else if ("cn".equals(op)) {
				return Restrictions.ilike(propertyName, (String) value, MatchMode.ANYWHERE);
			} else if ("nc".equals(op)) {
				return Restrictions.not(Restrictions.ilike(propertyName, (String) value, MatchMode.ANYWHERE));
			} else if ("lt".equals(op)) {
				return Restrictions.lt(propertyName, value);
			} else if ("le".equals(op)) {
				return Restrictions.le(propertyName, value);
			} else if ("gt".equals(op)) {
				return Restrictions.gt(propertyName, value);
			} else if ("ge".equals(op)) {
				return Restrictions.ge(propertyName, value);
			} else if ("bw".equals(op)) {
				return Restrictions.ilike(propertyName, (String) value, MatchMode.START);
			} else if ("ew".equals(op)) {
				return Restrictions.ilike(propertyName, (String) value, MatchMode.END);
			} else if ("bn".equals(op)) {
				return Restrictions.not(Restrictions.ilike(propertyName, (String) value, MatchMode.START));
			} else if ("en".equals(op)) {
				return Restrictions.not(Restrictions.ilike(propertyName, (String) value, MatchMode.END));
			} else if ("ne".equals(op)) {
				return Restrictions.ne(propertyName, value);
			} else if ("in".equals(op)) {
				return Restrictions.in(propertyName, (List<T>) value);
			} else if ("ni".equals(op)) {
				return Restrictions.not(Restrictions.in(propertyName, (List<T>) value));
			} else if ("likecn".equals(op)) {
				return Restrictions.like(propertyName, value);
			} else if ("and".equals(op)) {
				return Restrictions.sqlRestriction(propertyName + " & ?", (String) value, StringType.INSTANCE);
			} else {
				return Restrictions.eq(propertyName, value);
			}
		}

		public TopQuery<T> asc(String field) {
			return add(Order.asc(field));
		}

		public TopQuery<T> desc(String field) {
			return add(Order.desc(field));
		}

		public TopQuery<T> alias(String field, String alias) {
			if (aliases == null) {
				aliases = new HashMap<String, Alias>();
			}

			if (aliases.get(field) == null) {
				aliases.put(field, new Alias(field, alias));
			}

			return this;
		}

		@SuppressWarnings("unchecked")
		public List<T> list() {

			Criteria criteria = criteria(true);

			if (maxResults > 0) {
				criteria.setMaxResults(maxResults);
			}

			return criteria.list();
		}

		protected Criteria criteria(boolean sortable) {

			Criteria criteria = createCriteria(clazz);

			if (criterions != null) {
				if (aliases != null) {
					Set<String> aliasKeys = aliases.keySet();

					for (String key : aliasKeys) {
						Alias alias = aliases.get(key);
						criteria.createAlias(alias.field, alias.alias);
					}
				}

				for (Criterion criterion : criterions) {
					criteria.add(criterion);
				}
			}

			if (fetchPaths != null) {
				for (String fetchPath : fetchPaths) {
					criteria.setFetchMode(fetchPath, FetchMode.JOIN);
				}
			}

			if (cacheRegion != null) {
				criteria.setCacheRegion(cacheRegion);
			}

			if (sortable && orders != null) {
				for (Order order : orders) {
					criteria.addOrder(order);
				}
			}

			return criteria;
		}

		private TopQuery<T> add(Order order) {
			if (orders == null) {
				orders = new LinkedList<Order>();
			}
			orders.add(order);
			return this;
		}
	}

	protected class PagingQuery<T> extends TopQuery<T> implements Serializable {

		private static final long serialVersionUID = 397003060855915658L;

		boolean pagingFlag = true;
		Paging paging;

		public PagingQuery(Paging paging, Class<T> clazz, String cacheRegion) {
			super(paging.getRows(), clazz, cacheRegion);
			this.paging = paging;
		}

		@Override
		public Criterion getCriterion(String propertyName, Object data, String op) {
			return super.getCriterion(propertyName, data, op);
		}

		public Criterion getCriterion(String propertyName, Filter filter) {
			return getCriterion(propertyName, filter.getData(), filter.getOp());
		}

		public Criterion getCriterion(Filter filter) {
			return getCriterion(filter.getField(), filter.getData(), filter.getOp());
		}

		public void timeranges(String profield, String postfield, String datetime) {

			String sTime = datetime.split("-")[0].replaceAll("/", "-") + " 00:00:00";
			String eTime = datetime.split("-")[1].replaceAll("/", "-") + " 23:59:59";

			Date sDate = DateUtil.parseDate(sTime, "yyyy-MM-dd HH:mm:ss");
			Date eDate = DateUtil.parseDate(eTime, "yyyy-MM-dd HH:mm:ss");

			Timestamp sTimestamp = DateUtil.getDateToTimestamp(sDate);
			Timestamp eTimestamp = DateUtil.getDateToTimestamp(eDate);

			add(getCriterion(profield, sTimestamp, "ge"));
			add(getCriterion(postfield, eTimestamp, "le"));
		}

		public void timeranges(String profield, String postfield, String start, String end) {

			String sTime = start.replaceAll("/", "-") + " 00:00:00";
			String eTime = end.replaceAll("/", "-") + " 23:59:59";

			Date sDate = DateUtil.parseDate(sTime, "yyyy-MM-dd HH:mm:ss");
			Date eDate = DateUtil.parseDate(eTime, "yyyy-MM-dd HH:mm:ss");

			Timestamp sTimestamp = DateUtil.getDateToTimestamp(sDate);
			Timestamp eTimestamp = DateUtil.getDateToTimestamp(eDate);

			add(getCriterion(profield, sTimestamp, "ge"));
			add(getCriterion(postfield, eTimestamp, "le"));
		}

		public void timeranges(String field, String datetime) {
			timeranges(field, field, datetime);
		}

		@Override
		@SuppressWarnings("unchecked")
		public List<T> list() {

			List<T> results = Collections.EMPTY_LIST;

			if (pagingFlag && paging.getNoPage() == 0) {

				// 降级处理
				if (paging.getRows() > 10 && paging.getPage() >= 30) return results;
				if (paging.getPage() >= 60) return results;

				boolean query = true;

				// 统计数据总数
				int totalCount = ((Number) criteria(false).setProjection(Projections.rowCount()).uniqueResult()).intValue();
				paging.setTotalRecords(totalCount);

				if (totalCount <= (paging.getPage() - 1) * paging.getRows()) {
					query = false;
				}

				if (!query) {
					paging.setPage(1);
				}

				results = criteria(true).setFirstResult((paging.getPage() - 1) * paging.getRows()).setMaxResults(paging.getRows()).list();

				int offset = totalCount % (paging.getRows()) == 0 ? 0 : 1;
				paging.setTotalPage(totalCount / (paging.getRows()) + offset);
			} else {

				// noPage 客户端导出(2026-12-22): 空条件放行全量, 由 checkNoPageTotal 上限(noPageMax 缺省5000)兜底;
				// 原判空返回空误伤"未筛选直接导出"(全站 $.exceler 导出均受影响); 仅非分页(notPaging)保持防裸全表语义
				if (!pagingFlag && (criterions == null || criterions.size() == 0)) return results;

				// 客户端 noPage=1 不分页: 先计数, 超总量上限拒绝(不截断, 防导出/打印静默少数)
				if (pagingFlag) {
					checkNoPageTotal(((Number) criteria(false).setProjection(Projections.rowCount()).uniqueResult()).intValue());
				}

				Criteria c = criteria(true);
				results = c.list();
			}

			paging.setData(results);

			return results;
		}

		@SuppressWarnings("unchecked")
		public List<T> list(String id, String select, String from, String where) {

			boolean query = true;

			String hql = String.format("%s %s %s", select, from, where);

			int totalCount = ((Number) createSQLQuery(String.format("SELECT count(%s) FROM (%s %s %s) _", id, select, from, where)).uniqueResult()).intValue();
			paging.setTotalRecords(totalCount);

			if (totalCount <= (paging.getPage() - 1) * paging.getRows()) {
				query = false;
			}

			List<T> results = Collections.EMPTY_LIST;

			if (pagingFlag && paging.getNoPage() == 0) {
				if (!query) {
					paging.setPage(1);
				}

				results = createSQLQuery(hql).addEntity(clazz).setFirstResult((paging.getPage() - 1) * paging.getRows()).setMaxResults(paging.getRows()).list();

				int offset = totalCount % (paging.getRows()) == 0 ? 0 : 1;
				paging.setTotalPage(totalCount / (paging.getRows()) + offset);
			} else {

				if (where == null || "".equals(where)) return results;

				if (pagingFlag) {
					checkNoPageTotal(totalCount);
				}

				results = createQuery(hql).list();
			}

			paging.setData(results);

			return results;
		}

		@SuppressWarnings("unchecked")
		public List<T> allList() {
			int totalCount = ((Number) criteria(false).setProjection(Projections.rowCount()).uniqueResult()).intValue();
			return criteria(true).setFirstResult(0).setMaxResults(totalCount).list();
		}

		private void checkNoPageTotal(int totalCount) {
			int max = SystemConfig.getInt("paging.noPageMax", Paging.DEFAULT_NO_PAGE_MAX);
			if (totalCount > max) {
				throw new FLException(110047, "数据量过大(" + totalCount + "条, 上限" + max + "条), 请缩小查询范围后再试");
			}
		}

		public void notPaging() {
			this.pagingFlag = false;
		}

		public double sumForField(String field) {
			double sum = (Double) criteria(false).setProjection(Projections.sum(field)).uniqueResult();
			return sum;
		}
	}

	private class Alias implements Serializable {

		private static final long serialVersionUID = 5152383719243132307L;

		private String field;

		private String alias;

		public Alias(String field, String alias) {
			this.field = field;
			this.alias = alias;
		}
	}
}

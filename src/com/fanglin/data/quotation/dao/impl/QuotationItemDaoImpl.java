/**
 * @File Name		: QuotationItemDaoImpl.java
 * @Package   	: com.fanglin.dao.impl
 * @Version		: 1.0
 * @Date			: 2014-7-24
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.data.quotation.dao.impl;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.core.vo.Filter;
import com.fanglin.data.po.QuotationItemPO;
import com.fanglin.data.quotation.dao.QuotationItemDao;
import com.fanglin.utils.Paging;

@Repository("quotationItemDao")
public class QuotationItemDaoImpl extends DaoImpl<QuotationItemPO> implements QuotationItemDao {

	public QuotationItemDaoImpl() {
		super(QuotationItemPO.class);
	}

	@Override
	public List<QuotationItemPO> pageQuotationItem(Paging paging, List<Filter> filters) {

		PagingQuery<QuotationItemPO> query = pagingQuery(paging, QuotationItemPO.class);

		queryFilterExcute(query, filters);

		// 关联JOIN预取(N+1治理): ptv转换访问9个LAZY多对一关联, 一次JOIN带出(消每行每关联的逐次查询)
		query.setFetchMode("quotationType");
		query.setFetchMode("quotationClassification");
		query.setFetchMode("quotationBigCategory");
		query.setFetchMode("quotationSmallCategory");
		query.setFetchMode("measurementUnit");
		query.setFetchMode("workType");
		query.setFetchMode("quotationVersion");
		query.setFetchMode("quotationCtem");
		query.setFetchMode("quotationFormat"); // qfid关联规格(上级), Service拼formatName直接取, 免二次批量查询

		query.asc("no");

		return query.list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<QuotationItemPO> queryQuotationItemByIds(List<Long> ids) {
		return session().createCriteria(QuotationItemPO.class).add(Restrictions.in("qiid", ids)).list();
	}

	@Override
	public QuotationItemPO queryQuotationItemByIdAVersionId(String itemId, String versionId) {
		return (QuotationItemPO) session().createCriteria(QuotationItemPO.class).add(Restrictions.eq("no", itemId)).add(Restrictions.eq("quotationVersion.no", versionId)).add(Restrictions.eq("status", QuotationItemPO.STATUS_ENABLE_INT)).uniqueResult();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<QuotationItemPO> queryQuotationItemForFormatByQiid(long qiid) {

		QuotationItemPO quotationItemPO = get(qiid);

		if (quotationItemPO == null || quotationItemPO.getQuotationCtem() == null || quotationItemPO.getQuotationCtem().getQcid() <= 0 || quotationItemPO.getQuotationVersion() == null) {
			// qcid=0/未挂=无关联数据(拍板口径): 忽略, 返回空候选
			return new ArrayList<QuotationItemPO>();
		}

		// 同版本+同项目(quotationCtem关联)的兄弟报价项(不同qfid规格), 版本过滤口径与queryQuotationItemByIdAVersionId同款
		// 🔴 数据前置: 生产78%报价项quotationCtemId未挂/qcid=1(地砖铺设,已禁用)误挂1.5万条——挂接数据治理完成前, 误挂桶的候选列表无意义
		return session().createCriteria(QuotationItemPO.class).add(Restrictions.eq("quotationVersion.no", quotationItemPO.getQuotationVersion().getNo())).add(Restrictions.eq("quotationCtem.qcid", quotationItemPO.getQuotationCtem().getQcid())).add(Restrictions.eq("status", QuotationItemPO.STATUS_ENABLE_INT)).addOrder(Order.asc("qfid")).list();
	}

	@Override
	public void copyQuotaitonItem(String sourceVersionId, String newVersionId) {

		StringBuffer sql = new StringBuffer();
		sql.append("insert into quotation.quotationItem (no,versionId,quotationTypeId,quotationClassificationId,quotationBigCategoryId,quotationSmallCategoryId,itemName,measurementUnitId,itemWorkTypeId,comment,unitPrice) ");
		sql.append("select no,'");
		sql.append(newVersionId);
		sql.append("',quotationTypeId,quotationClassificationId,quotationBigCategoryId,quotationSmallCategoryId,itemName,measurementUnitId,itemWorkTypeId,comment,unitPrice from quotation.quotationItem where versionId='");
		sql.append(sourceVersionId);
		sql.append("'");

		session().createSQLQuery(sql.toString()).executeUpdate();
	}

	private void queryFilterExcute(PagingQuery<?> query, List<Filter> filters) {

		if (filters == null)
			return;

		for (Filter filter : filters) {

			String field = filter.getField();
			String data = filter.getData();
			String op = filter.getOp();

			if ("name".equals(field)) {
				query.add(query.getCriterion("name", data, op));
			} else if ("status".equals(field)) {
				query.add(query.getCriterion("status", Short.parseShort(data), op));
			} else if ("quotationTypeId".equals(field)) {
				query.add(query.getCriterion("quotationType.id", Integer.parseInt(data), op));
			} else if ("quotationClassificationId".equals(field)) {
				query.add(query.getCriterion("quotationClassification.id", Integer.parseInt(data), op));
			} else if ("quotationBigCategoryId".equals(field)) {
				query.add(query.getCriterion("quotationBigCategory.id", Integer.parseInt(data), op));
			} else if ("quotationSmallCategoryId".equals(field)) {
				query.add(query.getCriterion("quotationSmallCategory.id", Integer.parseInt(data), op));
			} else if ("versionId".equals(field)) {
				query.add(query.getCriterion("quotationVersion.no", (data), op));
			} else if ("quotationWorkTypeId".equals(field)) {
				query.add(query.getCriterion("workType.id", Integer.parseInt(data), op));
			} else if ("quotationCtemId".equals(field)) {
				query.add(query.getCriterion("quotationCtem.qcid", Long.valueOf(data), op));
			} else if ("company".equals(field)) {
				query.alias("quotationVersion", "quotationVersion");
				// in=多公司范围("N,0"=本司+集团), 其余op走通用eq等
				if ("in".equals(op)) {
					List<Integer> companys = new ArrayList<Integer>();
					for (String part : data.split(",")) {
						companys.add(Integer.parseInt(part.trim()));
					}
					query.add(Restrictions.in("quotationVersion.company", companys));
				} else {
					query.add(query.getCriterion("quotationVersion.company", Integer.parseInt(data), op));
				}
			} else if ("type".equals(field)) {
				query.add(query.getCriterion("type", Short.parseShort(data), op));
			}
		}
	}

}

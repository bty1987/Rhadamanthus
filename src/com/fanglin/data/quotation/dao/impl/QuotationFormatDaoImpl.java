package com.fanglin.data.quotation.dao.impl;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.core.vo.Filter;
import com.fanglin.data.po.QuotationCtemPO;
import com.fanglin.data.po.QuotationFormatPO;
import com.fanglin.data.quotation.dao.QuotationFormatDao;
import com.fanglin.utils.Paging;

@Repository("quotationFormatDao")
public class QuotationFormatDaoImpl extends DaoImpl<QuotationFormatPO> implements QuotationFormatDao {

	public QuotationFormatDaoImpl() {
		super(QuotationFormatPO.class);
	}

	@Override
	public List<QuotationFormatPO> pageQuotationFormat(Paging paging, List<Filter> filters) {

		PagingQuery<QuotationFormatPO> query = pagingQuery(paging, QuotationFormatPO.class);

		queryFilterExcute(query, filters);

		// 关联JOIN预取(N+1治理): 列表展示所属项目及其分类/大类/小类
		query.setFetchMode("quotationCtem");
		query.setFetchMode("quotationCtem.quotationClassification");
		query.setFetchMode("quotationCtem.quotationBigCategory");
		query.setFetchMode("quotationCtem.quotationSmallCategory");

		query.desc("qfid");

		return query.list();
	}

	@Override
	public List<QuotationFormatPO> queryQuotationFormat(Paging paging, String pinyin) {
		PagingQuery<QuotationFormatPO> query = pagingQuery(paging, QuotationFormatPO.class);

		// 双列检索对齐queryQuotationCtem家法: 中文输入中name(ctem名), 拼音首字母输入中pinyin; 新建的规格排前(qfid倒序)
		query.add(Restrictions.eq(QuotationCtemPO.COLUMN_STATUS_STR, QuotationFormatPO.STATUS_ENABLE_STR)).add(Restrictions.or(Restrictions.ilike(QuotationFormatPO.COLUMN_PINYIN_STR, pinyin, MatchMode.ANYWHERE), Restrictions.ilike("name", pinyin, MatchMode.ANYWHERE)));

		query.desc("qfid");

		return query.list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<QuotationFormatPO> queryQuotationFormatByQcid(Long qcid, List<Filter> filters) {

		Criteria criteria = createCriteria(QuotationFormatPO.class).createAlias("quotationCtem", "quotationCtem").add(Restrictions.eq(QuotationFormatPO.COLUMN_QCID_STR, qcid));

		if (filters != null) {

			for (Filter filter : filters) {

				String field = filter.getField();
				String data = filter.getData();
				String op = filter.getOp();

				if ("name".equals(field)) {
					criteria.add(getCriterion("name", data, op));
				} else if ("format".equals(field)) {
					criteria.add(getCriterion("format", data, op));
				} else if ("alias".equals(field)) {
					criteria.add(getCriterion("alias", data, op));
				} else if ("workType.id".equals(field)) {
					criteria.add(getCriterion("workType.id", Integer.valueOf(data), op));
				} else if ("type".equals(field)) {
					criteria.add(getCriterion("type", Short.valueOf(data), op));
				} else if ("status".equals(field)) {
					criteria.add(getCriterion("status", Short.valueOf(data), op));
				} else if ("quotationClassificationId".equals(field)) {
					criteria.createAlias("quotationCtem.quotationClassification", "qc_cls");
					criteria.add(Restrictions.eq("qc_cls.id", Integer.valueOf(data)));
				} else if ("quotationBigCategoryId".equals(field)) {
					criteria.createAlias("quotationCtem.quotationBigCategory", "qc_big");
					criteria.add(Restrictions.eq("qc_big.id", Integer.valueOf(data)));
				} else if ("quotationSmallCategoryId".equals(field)) {
					criteria.createAlias("quotationCtem.quotationSmallCategory", "qc_small");
					criteria.add(Restrictions.eq("qc_small.id", Integer.valueOf(data)));
				}
			}
		}

		return criteria.list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<QuotationFormatPO> queryQuotationFormatByQcidAndFormat(Long qcid, String format) {
		return createCriteria(QuotationFormatPO.class).createAlias("quotationCtem", "quotationCtem").add(Restrictions.eq(QuotationFormatPO.COLUMN_QCID_STR, qcid)).add(Restrictions.eq("format", format)).list();
	}

	private void queryFilterExcute(PagingQuery<?> query, List<Filter> filters) {

		if (filters == null) return;

		for (Filter filter : filters) {

			String field = filter.getField();
			String data = filter.getData();
			String op = filter.getOp();

			if ("qcid".equals(field)) {
				query.alias("quotationCtem", "quotationCtem");
				query.add(query.getCriterion(QuotationFormatPO.COLUMN_QCID_STR, Long.valueOf(data), op));
			} else if ("name".equals(field)) {
				query.add(query.getCriterion("name", data, op));
			} else if ("format".equals(field)) {
				query.add(query.getCriterion("format", data, op));
			} else if ("alias".equals(field)) {
				query.add(query.getCriterion("alias", data, op));
			} else if ("workType.id".equals(field)) {
				query.alias("workType", "workType");
				query.add(query.getCriterion("workType.id", Integer.parseInt(data), op));
			} else if ("type".equals(field)) {
				query.add(query.getCriterion("type", Short.parseShort(data), op));
			} else if ("status".equals(field)) {
				query.add(query.getCriterion(QuotationFormatPO.COLUMN_STATUS_STR, Short.parseShort(data), op));
			} else if ("quotationClassificationId".equals(field)) {
				query.alias("quotationCtem", "quotationCtem");
				query.alias("quotationCtem.quotationClassification", "qc_cls");
				query.add(query.getCriterion("qc_cls.id", Integer.valueOf(data), op));
			} else if ("quotationBigCategoryId".equals(field)) {
				query.alias("quotationCtem", "quotationCtem");
				query.alias("quotationCtem.quotationBigCategory", "qc_big");
				query.add(query.getCriterion("qc_big.id", Integer.valueOf(data), op));
			} else if ("quotationSmallCategoryId".equals(field)) {
				query.alias("quotationCtem", "quotationCtem");
				query.alias("quotationCtem.quotationSmallCategory", "qc_small");
				query.add(query.getCriterion("qc_small.id", Integer.valueOf(data), op));
			}
		}
	}

}

package com.fanglin.information.dao.impl;

import java.util.List;

import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.core.vo.Filter;
import com.fanglin.information.dao.AwardStockDao;
import com.fanglin.information.po.AwardStockPO;
import com.fanglin.utils.Paging;

@Repository("awardStockDao")
public class AwardStockDaoImpl extends DaoImpl<AwardStockPO> implements AwardStockDao {

	public AwardStockDaoImpl() {
		super(AwardStockPO.class);
	}

	@Override
	public List<AwardStockPO> pageAwardStock(Paging paging, List<Filter> filters, int company) {

		PagingQuery<AwardStockPO> query = pagingQuery(paging, AwardStockPO.class);

		query.add(Restrictions.eq("company", company));

		queryFilterExecute(query, filters);

		return query.list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<AwardStockPO> queryAwardStock(short type, short storeroom, int company) {
		return session().createCriteria(AwardStockPO.class).add(Restrictions.eq("company", company)).add(Restrictions.eq("storeroom", storeroom)).add(Restrictions.eq(AwardStockPO.COLUMN_STATUS_STR, AwardStockPO.STATUS_ABLE_SHORT)).add(Restrictions.eq(AwardStockPO.STATUS_TYPE_STR, type)).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<AwardStockPO> queryAwardStockByName(String name, int limit, int company) {

		return session().createCriteria(AwardStockPO.class).add(Restrictions.eq("company", company)).add(Restrictions.eq(AwardStockPO.COLUMN_STATUS_STR, AwardStockPO.STATUS_ABLE_SHORT)).add(Restrictions.ilike(AwardStockPO.COLUMN_NAME_STR, name, MatchMode.ANYWHERE)).setMaxResults(limit).list();

	}

	@Override
	public AwardStockPO queryAwardStockByNo(String no, int company) {
		return (AwardStockPO) session().createCriteria(AwardStockPO.class).add(Restrictions.eq("company", company)).add(Restrictions.eq(AwardStockPO.COLUMN_STATUS_STR, AwardStockPO.STATUS_ABLE_SHORT)).add(Restrictions.eq("no", no)).setMaxResults(1).uniqueResult();
	}

	private void queryFilterExecute(PagingQuery<?> query, List<Filter> filters) {

		if (filters == null) return;

		for (Filter filter : filters) {
			if (AwardStockPO.COLUMN_NO_STR.equals(filter.getField())) {
				query.add(query.getCriterion(filter.getField(), filter.getData(), filter.getOp()));
			} else if (AwardStockPO.COLUMN_NAME_STR.equals(filter.getField())) {
				query.add(query.getCriterion(filter.getField(), filter.getData(), filter.getOp()));
			} else if (AwardStockPO.STATUS_TYPE_STR.equals(filter.getField())) {
				query.add(query.getCriterion(filter.getField(), Short.valueOf(filter.getData()), filter.getOp()));
			} else if (AwardStockPO.STATUS_STOREROOM_STR.equals(filter.getField())) {
				query.add(query.getCriterion(filter.getField(), Short.valueOf(filter.getData()), filter.getOp()));
			} else if (AwardStockPO.COLUMN_SUBTYPE_STR.equals(filter.getField())) {
				query.add(query.getCriterion(filter.getField(), Short.valueOf(filter.getData()), filter.getOp()));
			} else if (AwardStockPO.COLUMN_STATUS_STR.equals(filter.getField())) {
				query.add(query.getCriterion(filter.getField(), Short.valueOf(filter.getData()), filter.getOp()));
			}
		}
	}


	@Override
	public int deductAwardStockNum(long asid) {
		// 券类奖品num按毫存储(1张=1000毫, 对齐额度券既有口径): 每张扣1000毫, 余量不足1000毫(不足1张)即不可发
		return session().createSQLQuery("UPDATE information.awardstock SET num = num - 1000 WHERE asId = :asid AND num >= 1000").setLong("asid", asid).executeUpdate();
	}

	@Override
	public int deductAwardStockNum(long asid, long milli) {
		// 毫口径(1件=1000毫): 余量不足本次件数即整体不发(原子守卫, 不部分扣减)
		return session().createSQLQuery("UPDATE information.awardstock SET num = num - :milli WHERE asId = :asid AND num >= :milli").setLong("milli", milli).setLong("asid", asid).executeUpdate();
	}

}

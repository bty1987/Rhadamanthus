package com.fanglin.quotation.dao.impl;

import java.util.List;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.quotation.dao.RuotationItemDao;
import com.fanglin.quotation.po.RuotationItemPO;

@Repository("ruotationItemDao")
public class RuotationItemDaoImpl extends DaoImpl<RuotationItemPO> implements RuotationItemDao{

	public RuotationItemDaoImpl() {
		super(RuotationItemPO.class);
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<RuotationItemPO> queryRuotationItem(long qrid, long qfaId) {

		return session().createCriteria(RuotationItemPO.class).createAlias("ruotation", "ruotation").createAlias("quotationFunctionArea", "quotationFunctionArea").add(Restrictions.eq("ruotation.qrid", qrid)).add(Restrictions.eq("quotationFunctionArea.qfaId", qfaId)).list();
	}

	@Override
	public long updateRuotationItemForIndex(long qriid, int index) {

		String sql = "update RuotationItemPO set index = :index where qriid = :qriid";
		session().createQuery(sql).setInteger("index", index).setLong("qriid", qriid).executeUpdate();

		return 0;
	}

	@Override
	public RuotationItemPO queryRuotationItemBySource(long qrid, short source, long sourceItemId) {

		return (RuotationItemPO) session().createCriteria(RuotationItemPO.class).createAlias("ruotation", "ruotation").add(Restrictions.eq("ruotation.qrid", qrid)).add(Restrictions.eq("source", source)).add(Restrictions.eq("sourceItemId", sourceItemId)).setMaxResults(1).uniqueResult();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<RuotationItemPO> queryRuotationItemByQrid(long qrid) {

		return session().createCriteria(RuotationItemPO.class).createAlias("ruotation", "ruotation").add(Restrictions.eq("ruotation.qrid", qrid)).list();
	}

	@Override
	public int deleteRuotationItemByQrid(long qrid) {

		String sql = "delete from quotation.ruotationitem where qrid = :qrid";

		return session().createSQLQuery(sql).setLong("qrid", qrid).executeUpdate();
	}

}

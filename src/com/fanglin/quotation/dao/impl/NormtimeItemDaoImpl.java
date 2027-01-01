package com.fanglin.quotation.dao.impl;

import java.math.BigDecimal;
import java.util.List;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.quotation.dao.NormtimeItemDao;
import com.fanglin.quotation.po.NormtimeItemPO;

@Repository("quotationNormtimeItemDao")
public class NormtimeItemDaoImpl extends DaoImpl<NormtimeItemPO> implements NormtimeItemDao {

	public NormtimeItemDaoImpl() {
		super(NormtimeItemPO.class);
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<NormtimeItemPO> queryNormtimeItem(long qid) {
		// 含 CONFIRMED: 拆单行确认后仍须可见可调整
		return createCriteria(NormtimeItemPO.class).add(Restrictions.eq("qid", qid)).add(Restrictions.in("status", new Short[] { NormtimeItemPO.STATUS_INIT_INT, NormtimeItemPO.STATUS_CONFIRMED_INT })).list();
	}

	@Override
	public NormtimeItemPO queryNormtimeItem(long sid, long quoteId, long ntid, short type) {
		return (NormtimeItemPO) session().createCriteria(NormtimeItemPO.class).add(Restrictions.eq("sid", sid)).add(Restrictions.eq("quoteld", quoteId)).add(Restrictions.eq("ntid", ntid)).add(Restrictions.eq("type", type)).setMaxResults(1).uniqueResult();
	}

	@Override
	public int confirmNormtimeItem(long qid, long ntiid, String confirmer) {

		// 行级确认: 单条工时明细置 CONFIRMED(对齐项目组确认口径, 确认后才计入工时/工费)
		String sql = "update quotation.normtimeitem set status = :status, confirmer = :confirmer, confirmTime = now() where qid = :qid and ntiid = :ntiid";
		return session().createSQLQuery(sql).setLong("qid", qid).setLong("ntiid", ntiid).setShort("status", NormtimeItemPO.STATUS_CONFIRMED_INT).setString("confirmer", confirmer).executeUpdate();
	}

	@Override
	public int amountNormtimeItem(long qid, long cnid) {

		String sql = "select sum(if(atttype = 0, workdays, -workdays)*if(trannum = 0, 1, num/1000*trannum/1000)) from quotation.normtimeitem where qid =:qid and cnid = :cnid and status = :status";
		BigDecimal count = (BigDecimal) session().createSQLQuery(sql).setLong("qid", qid).setLong("cnid", cnid).setShort("status", NormtimeItemPO.STATUS_INIT_INT).uniqueResult();

		return count == null ? 0 : count.intValue();
	}

	@Override
	public int disabledNormtimeItem(long qid) {

		String sql = "update quotation.normtimeitem set status = :status where qid = :qid and type != :type";
		session().createSQLQuery(sql).setLong("qid", qid).setShort("status", NormtimeItemPO.STATUS_DISABLED_INT).setShort("type", NormtimeItemPO.TYPE_QUOTA_INT).executeUpdate();

		return 0;
	}

	@Override
	public int disabledNormtimeItem(long qid, short type) {

		String sql = "update quotation.normtimeitem set status = :status where qid = :qid and type = :type";
		session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).setShort("status", NormtimeItemPO.STATUS_DISABLED_INT).executeUpdate();

		return 0;
	}

	@Override
	public int disabledNormtimeItem(long qid, long sid, short type) {

		String sql = "update quotation.normtimeitem set status = :status where qid = :qid and type = :type and sid = :sid";
		session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).setLong("sid", sid).setLong("sid", sid).setShort("status", NormtimeItemPO.STATUS_DISABLED_INT).executeUpdate();

		return 0;
	}

	@Override
	public int disabledNormtimeItem(long qid, long sid, long quoteId, short type) {

		String sql = "update quotation.normtimeitem set status = :status where qid = :qid and type = :type and sid = :sid and quoteId = :quoteId";
		session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).setLong("sid", sid).setLong("quoteId", quoteId).setShort("status", NormtimeItemPO.STATUS_DISABLED_INT).executeUpdate();

		return 0;
	}

	@Override
	public int deleteNormtimeItem(long qid, short type) {

		String sql = "delete from quotation.normtimeitem where qid = :qid and type = :type";
		session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).executeUpdate();

		return 0;
	}

	@Override
	public int deleteNormtimeItemBySource(long qid, long sid, short type, short status) {

		String sql = "delete from quotation.normtimeitem where qid = :qid and sid = :sid and type = :type and status = :status";
		session().createSQLQuery(sql).setLong("qid", qid).setLong("sid", sid).setShort("type", type).setShort("status", status).executeUpdate();

		return 0;
	}

	@Override
	public int deleteNormtimeItem(long qid, short type, short status) {

		String sql = "delete from quotation.normtimeitem where qid = :qid and type = :type and status = :status";
		session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).setShort("status", status).executeUpdate();

		return 0;
	}

	@Override
	public int deleteNormtimeItem(long qid, long sid, short type) {

		String sql = "delete from quotation.normtimeitem where qid = :qid and type = :type and sid = :sid";
		session().createSQLQuery(sql).setLong("qid", qid).setLong("sid", sid).setShort("type", type).executeUpdate();

		return 0;
	}

	@Override
	public int confirmNormtionItemBySource(long qid, short type, long quoteld, String confirmer) {

		// 项目确认: 来源项目全组工时明细 INIT->CONFIRMED(与工费/辅料确认口径一致)
		String sql = "update quotation.normtimeitem set status = :status, confirmer = :confirmer, confirmTime = now() where qid = :qid and type = :type and quoteld = :quoteld and status = :init";
		return session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).setLong("quoteld", quoteld).setShort("status", NormtimeItemPO.STATUS_CONFIRMED_INT).setShort("init", NormtimeItemPO.STATUS_INIT_INT).setString("confirmer", confirmer).executeUpdate();
	}


	@Override
	public int confirmNormtionItemByArea(long qid, long areaId, String confirmer) {

		// 功能区确认: 区内全部来源项目工时明细 INIT->CONFIRMED(areald 定位, type=3 附加项不经项目/功能区确认)
		String sql = "update quotation.normtimeitem set status = :status, confirmer = :confirmer, confirmTime = now() where qid = :qid and areald = :areaId and type != :typeQuota and status = :init";
		return session().createSQLQuery(sql).setLong("qid", qid).setLong("areaId", areaId).setShort("typeQuota", NormtimeItemPO.TYPE_QUOTA_INT).setShort("status", NormtimeItemPO.STATUS_CONFIRMED_INT).setShort("init", NormtimeItemPO.STATUS_INIT_INT).setString("confirmer", confirmer).executeUpdate();
	}

	@Override
	public int disableNormtimeItemForInit(long qid, long sid, short type) {

		String sql = "update quotation.normtimeitem set status = :status where qid = :qid and sid = :sid and type = :type and status = :init";
		session().createSQLQuery(sql).setShort("status", NormtimeItemPO.STATUS_DISABLED_INT).setLong("qid", qid).setLong("sid", sid).setShort("type", type).setShort("init", NormtimeItemPO.STATUS_INIT_INT).executeUpdate();

		return 0;
	}

}
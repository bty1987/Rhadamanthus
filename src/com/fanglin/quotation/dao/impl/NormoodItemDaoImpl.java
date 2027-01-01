package com.fanglin.quotation.dao.impl;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.quotation.dao.NormoodItemDao;
import com.fanglin.quotation.po.NormoodItemPO;

@Repository("quotationNormoodItemDao")
public class NormoodItemDaoImpl extends DaoImpl<NormoodItemPO> implements NormoodItemDao {

	public NormoodItemDaoImpl() {
		super(NormoodItemPO.class);
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<NormoodItemPO> queryNormoodItem(int index, long qid) {
		// 含 CONFIRMED: 拆单行确认后仍须可见可调整(已驳回行不计入, 仅 queryNormoodItemByType 返回)
		return session().createCriteria(NormoodItemPO.factoryToClazz(index)).add(Restrictions.eq("qid", qid)).add(Restrictions.in("status", new Short[] { NormoodItemPO.STATUS_INIT_INT, NormoodItemPO.STATUS_CONFIRMED_INT })).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<NormoodItemPO> queryNormoodItemByType(int index, long qid, short type) {
		// 含 REJECTED: 拆单页附加材料显示驳回状态并支持重新确认/删除(同 queryNormriceItemByType)
		return session().createCriteria(NormoodItemPO.factoryToClazz(index)).add(Restrictions.eq("qid", qid)).add(Restrictions.eq("type", type)).add(Restrictions.in("status", new Short[] { NormoodItemPO.STATUS_INIT_INT, NormoodItemPO.STATUS_CONFIRMED_INT, NormoodItemPO.STATUS_REJECTED_INT })).list();
	}

	@Override
	public NormoodItemPO queryNormoodItem(int index, long sid, long quoteId, long ngid, short type) {
		return (NormoodItemPO) session().createCriteria(NormoodItemPO.factoryToClazz(index)).add(Restrictions.eq("sid", sid)).add(Restrictions.eq("quoteld", quoteId)).add(Restrictions.eq("ngid", ngid)).add(Restrictions.eq("type", type)).setMaxResults(1).uniqueResult();
	}

	@Override
	public NormoodItemPO getNormoodItem(int index, long ngiid) {
		return (NormoodItemPO) session().createCriteria(NormoodItemPO.factoryToClazz(index)).add(Restrictions.eq("ngiid", ngiid)).setMaxResults(1).uniqueResult();
	}

	@Override
	public long amountNormoodItem(int index, long qid, long nid, short splitLocked) {

		// 同族归一:铺法(normood)全局共享,明细可能挂其他公司同族实例,按pnid族合并统计;pnid=0自建行仅统计自身
		// 计入口径按单据拆单状态分支(用户拍板 2026-12-15): 非拆单=原逻辑(INIT 计入); 拆单=确认逻辑(CONFIRMED 才计入)
		String sql = "select sum(if(ni.atttype = 0, ni.storenum, -ni.storenum)) from quotation.%s ni where ni.qid = :qid and ((:splitLocked = 0 and ni.status = :statusInit) or (:splitLocked = 1 and ni.status = :statusConfirmed)) and (ni.nid = :nid or ni.nid in (select x.nid from data.noods x where x.pnid != 0 and x.pnid = (select t.pnid from data.noods t where t.nid = :nid)))";
		sql = String.format(sql, NormoodItemPO.tableName(index));
		BigDecimal count = (BigDecimal) session().createSQLQuery(sql).setLong("qid", qid).setLong("nid", nid).setShort("splitLocked", splitLocked).setShort("statusInit", NormoodItemPO.STATUS_INIT_INT).setShort("statusConfirmed", NormoodItemPO.STATUS_CONFIRMED_INT).uniqueResult();

		return count == null ? 0 : count.longValue();
	}

	@Override
	public int countNormoodItem(int index, long qid, long sid, short type) {

		String sql = "select count(*) from quotation." + NormoodItemPO.tableName(index) + " where qid = :qid and sid = :sid and type = :type";
		BigInteger count = (BigInteger) session().createSQLQuery(sql).setLong("qid", qid).setLong("sid", sid).setShort("type", type).uniqueResult();

		return count == null ? 0 : count.intValue();
	}

	@Override
	public int countNormoodItem(int index, long qid, long sid, long quoteld, short type) {

		String sql = "select count(*) from quotation." + NormoodItemPO.tableName(index) + " where qid = :qid and sid = :sid and quoteld = :quoteId and type = :type";
		BigInteger count = (BigInteger) session().createSQLQuery(sql).setLong("qid", qid).setLong("sid", sid).setLong("quoteId", quoteld).setShort("type", type).uniqueResult();

		return count == null ? 0 : count.intValue();
	}

	@Override
	public int disableNormoodItem(int index, long qid) {

		String sql = "update quotation." + NormoodItemPO.tableName(index) + " set status = :status where qid = :qid and type != :type";
		session().createSQLQuery(sql).setShort("status", NormoodItemPO.STATUS_DISABLED_INT).setLong("qid", qid).setShort("type", NormoodItemPO.TYPE_QUOTA_INT).executeUpdate();

		return 0;
	}

	@Override
	public int disableNormoodItem(int index, long qid, short type) {

		String sql = "update quotation." + NormoodItemPO.tableName(index) + " set status = :status where qid = :qid and type = :type";
		session().createSQLQuery(sql).setShort("status", NormoodItemPO.STATUS_DISABLED_INT).setLong("qid", qid).setShort("type", type).executeUpdate();

		return 0;
	}

	@Override
	public int disableNormoodItem(int index, long qid, long sid, short type) {

		String sql = "update quotation." + NormoodItemPO.tableName(index) + " set status = :status where qid = :qid and type = :type and sid = :sid";
		session().createSQLQuery(sql).setShort("status", NormoodItemPO.STATUS_DISABLED_INT).setLong("qid", qid).setLong("sid", sid).setShort("type", type).executeUpdate();

		return 0;
	}

	@Override
	public int disableNormoodItem(int index, long qid, long sid, long quoteId, short type) {

		String sql = "update quotation." + NormoodItemPO.tableName(index) + " set status = :status where qid = :qid and type = :type and sid = :sid and quoteld = :quoteId";
		session().createSQLQuery(sql).setShort("status", NormoodItemPO.STATUS_DISABLED_INT).setLong("qid", qid).setLong("sid", sid).setLong("quoteId", quoteId).setShort("type", type).executeUpdate();

		return 0;
	}

	@Override
	public int deleteNormoodItem(int index, long qid, short type) {

		String sql = "delete from quotation." + NormoodItemPO.tableName(index) + " where qid = :qid and type = :type";
		session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).executeUpdate();

		return 0;
	}

	@Override
	public int deleteNormoodItemByNgiid(int index, long qid, long ngiid) {

		String sql = "delete from quotation." + NormoodItemPO.tableName(index) + " where qid = :qid and ngiid = :ngiid";
		return session().createSQLQuery(sql).setLong("qid", qid).setLong("ngiid", ngiid).executeUpdate();
	}

	@Override
	public int deleteNormoodItemBySource(int index, long qid, long sid, short type, short status) {

		String sql = "delete from quotation." + NormoodItemPO.tableName(index) + " where qid = :qid and sid = :sid and type = :type and status = :status";
		session().createSQLQuery(sql).setLong("qid", qid).setLong("sid", sid).setShort("type", type).setShort("status", status).executeUpdate();

		return 0;
	}

	@Override
	public int deleteNormoodItem(int index, long qid, short type, short status) {

		String sql = "delete from quotation." + NormoodItemPO.tableName(index) + " where qid = :qid and type = :type and status = :status";
		session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).setShort("status", status).executeUpdate();

		return 0;
	}

	@Override
	public int deleteNormoodItem(int index, long qid, long sid, short type) {

		String sql = "delete from quotation." + NormoodItemPO.tableName(index) + " where qid = :qid and type = :type and sid = :sid";
		session().createSQLQuery(sql).setLong("qid", qid).setLong("sid", sid).setShort("type", type).executeUpdate();

		return 0;
	}

	@Override
	public int deleteNormoodItem(int index, long qid, long sid, long quoteId, short type) {

		String sql = "delete from quotation." + NormoodItemPO.tableName(index) + " where sid = :sid and quoteld = :quoteId and type = :type and qid = :qid";
		session().createSQLQuery(sql).setLong("qid", qid).setLong("sid", sid).setLong("quoteId", quoteId).setShort("type", type).executeUpdate();

		return 0;
	}


	@Override
	public int confirmNormtionItemBySource(int index, long qid, short type, long quoteld, String confirmer) {

		// 项目确认: 来源项目全组材料明细 INIT->CONFIRMED(确认后才计入辅料量, 辅料汇总已翻转为按CONFIRMED)
		String sql = "update quotation." + NormoodItemPO.tableName(index) + " set status = :status, confirmer = :confirmer, confirmTime = now() where qid = :qid and type = :type and quoteld = :quoteld and status = :init";
		return session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).setLong("quoteld", quoteld).setShort("status", NormoodItemPO.STATUS_CONFIRMED_INT).setShort("init", NormoodItemPO.STATUS_INIT_INT).setString("confirmer", confirmer).executeUpdate();
	}


	@Override
	public int confirmNormtionItemByArea(int index, long qid, long areaId, String confirmer) {

		// 功能区确认: 区内全部来源项目材料明细 INIT->CONFIRMED(areald 定位, type=3 附加项不经项目/功能区确认)
		String sql = "update quotation." + NormoodItemPO.tableName(index) + " set status = :status, confirmer = :confirmer, confirmTime = now() where qid = :qid and areald = :areaId and type != :typeQuota and status = :init";
		return session().createSQLQuery(sql).setLong("qid", qid).setLong("areaId", areaId).setShort("typeQuota", NormoodItemPO.TYPE_QUOTA_INT).setShort("status", NormoodItemPO.STATUS_CONFIRMED_INT).setShort("init", NormoodItemPO.STATUS_INIT_INT).setString("confirmer", confirmer).executeUpdate();
	}

	@Override
	public int confirmNormoodItem(int index, long qid, long ngiid, String confirmer) {

		// 附加材料确认: INIT/REJECTED -> CONFIRMED(确认后计入辅料量)
		String sql = "update quotation." + NormoodItemPO.tableName(index) + " set status = :status, confirmer = :confirmer, confirmTime = now() where qid = :qid and ngiid = :ngiid";
		return session().createSQLQuery(sql).setLong("qid", qid).setLong("ngiid", ngiid).setShort("status", NormoodItemPO.STATUS_CONFIRMED_INT).setString("confirmer", confirmer).executeUpdate();
	}

	@Override
	public int rejectNormoodItem(int index, long qid, long ngiid) {

		// 附加材料驳回: -> REJECTED(不计入辅料量)
		String sql = "update quotation." + NormoodItemPO.tableName(index) + " set status = :status where qid = :qid and ngiid = :ngiid";
		return session().createSQLQuery(sql).setLong("qid", qid).setLong("ngiid", ngiid).setShort("status", NormoodItemPO.STATUS_REJECTED_INT).executeUpdate();
	}

	@Override
	public int disableNormoodItemForInit(int index, long qid, long sid, short type) {

		String sql = "update quotation." + NormoodItemPO.tableName(index) + " set status = :status where qid = :qid and sid = :sid and type = :type and status = :init";
		session().createSQLQuery(sql).setShort("status", NormoodItemPO.STATUS_DISABLED_INT).setLong("qid", qid).setLong("sid", sid).setShort("type", type).setShort("init", NormoodItemPO.STATUS_INIT_INT).executeUpdate();

		return 0;
	}

}
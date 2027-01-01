package com.fanglin.quotation.dao.impl;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.quotation.dao.NormriceItemDao;
import com.fanglin.quotation.po.NormriceItemPO;

@Repository("quotationNormriceItemDao")
public class NormriceItemDaoImpl extends DaoImpl<NormriceItemPO> implements NormriceItemDao {

	public NormriceItemDaoImpl() {
		super(NormriceItemPO.class);
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<NormriceItemPO> queryNormriceItem(int index, long qid) {
		// INIT 全类型 + 来源项(type!=3)已确认行: 拆单行确认后仍须可见可调整; type=3 已确认/已驳回行走 queryNormriceItemByType
		return session().createCriteria(NormriceItemPO.factoryToClazz(index)).add(Restrictions.eq("qid", qid)).add(Restrictions.or(Restrictions.eq("status", NormriceItemPO.STATUS_INIT_INT), Restrictions.and(Restrictions.eq("status", NormriceItemPO.STATUS_CONFIRMED_INT), Restrictions.ne("type", NormriceItemPO.TYPE_QUOTA_INT)))).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<NormriceItemPO> queryNormriceItemByType(int index, long qid, short type) {
		// 含 REJECTED: 拆单页附加项显示驳回状态并支持重新确认(normlabor/normriceOutput 消费方自带 CONFIRMED 过滤不受影响)
		return session().createCriteria(NormriceItemPO.factoryToClazz(index)).add(Restrictions.eq("qid", qid)).add(Restrictions.eq("type", type)).add(Restrictions.in("status", new Short[] { NormriceItemPO.STATUS_INIT_INT, NormriceItemPO.STATUS_CONFIRMED_INT, NormriceItemPO.STATUS_REJECTED_INT })).list();
	}

	@Override
	public NormriceItemPO queryNormriceItem(int index, long sid, long quoteId, long npid, short type) {
		return (NormriceItemPO) session().createCriteria(NormriceItemPO.factoryToClazz(index)).add(Restrictions.eq("sid", sid)).add(Restrictions.eq("quoteld", quoteId)).add(Restrictions.eq("npid", npid)).add(Restrictions.eq("type", type)).setMaxResults(1).uniqueResult();
	}

	@Override
	public NormriceItemPO getNormriceItem(int index, long npiid) {
		return (NormriceItemPO) session().createCriteria(NormriceItemPO.factoryToClazz(index)).add(Restrictions.eq("npiid", npiid)).setMaxResults(1).uniqueResult();
	}

	@Override
	public int amountNormriceItem(int index, long qid, long cnid) {

		String sql = "select sum(if(atttype = 0, salary, -salary)*if(trannum = 0, 1, num/1000*trannum/1000)) from quotation.%s where qid =:qid and cnid = :cnid and status = :status";
		sql = String.format(sql, NormriceItemPO.tableName(index));
		BigDecimal amount = (BigDecimal) session().createSQLQuery(sql).setLong("qid", qid).setLong("cnid", cnid).setShort("status", NormriceItemPO.STATUS_INIT_INT).uniqueResult();

		return amount == null ? 0 : amount.intValue();
	}

	@Override
	public int amountNormriceItemForSalary(int index, long qid, long cnid, short splitLocked) {

		// 计入口径按单据拆单状态分支(用户拍板 2026-12-15): 非拆单=原逻辑(type!=3 INIT 计入 + type=3 附加 CONFIRMED 计入); 拆单=确认逻辑(全类型 CONFIRMED 才计入)
		String sql = "select sum(if(atttype = 0, salary, -salary)*if(trannum = 0, 1, num/1000*trannum/1000)) from quotation.%s where qid = :qid and cnid = :cnid and ((:splitLocked = 0 and ((status = :statusInit and type != :typeQuota) or (status = :statusConfirmed and type = :typeQuota and normtype = :normtypeAdd))) or (:splitLocked = 1 and status = :statusConfirmed))";
		sql = String.format(sql, NormriceItemPO.tableName(index));
		BigDecimal amount = (BigDecimal) session().createSQLQuery(sql).setLong("qid", qid).setLong("cnid", cnid).setShort("splitLocked", splitLocked).setShort("statusInit", NormriceItemPO.STATUS_INIT_INT).setShort("statusConfirmed", NormriceItemPO.STATUS_CONFIRMED_INT).setShort("typeQuota", NormriceItemPO.TYPE_QUOTA_INT).setShort("normtypeAdd", NormriceItemPO.NORMTYPE_ADD_INT).uniqueResult();

		return amount == null ? 0 : amount.intValue();
	}

	@Override
	public int countNormoodItem(int index, long qid, long cnid) {

		// 仅统计 type=QUOTA(附加项) 且 status=INIT(待确认) 的记录
		// 普通报价项(type=OFFER/EXPAND/ADDCUT) 天然 status=0, 不得计入附加项待审判定, 否则会导致
		// constructionschedule.additemStatus 确认/驳回后无法重置回 0
		String sql = "select count(*) from quotation.%s where qid = :qid and cnid = :cnid and type = :type and status = :status";
		sql = String.format(sql, NormriceItemPO.tableName(index));
		BigInteger count = (BigInteger) session().createSQLQuery(sql).setLong("qid", qid).setLong("cnid", cnid).setShort("type", NormriceItemPO.TYPE_QUOTA_INT).setShort("status", NormriceItemPO.STATUS_INIT_INT).uniqueResult();

		return count == null ? 0 : count.intValue();
	}

	@Override
	public int disabledNormriceItem(int index, long qid) {

		String sql = "update quotation." + NormriceItemPO.tableName(index) + " set status = :status where qid = :qid and type != :type";
		session().createSQLQuery(sql).setLong("qid", qid).setShort("status", NormriceItemPO.STATUS_DISABLED_INT).setShort("type", NormriceItemPO.TYPE_QUOTA_INT).executeUpdate();

		return 0;
	}

	@Override
	public int disabledNormriceItem(int index, long qid, short type) {

		String sql = "update quotation." + NormriceItemPO.tableName(index) + " set status = :status where qid = :qid and type = :type";
		session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).setShort("status", NormriceItemPO.STATUS_DISABLED_INT).executeUpdate();

		return 0;
	}

	@Override
	public int disabledNormriceItem(int index, long qid, long sid, short type) {

		String sql = "update quotation." + NormriceItemPO.tableName(index) + " set status = :status where qid = :qid and type = :type and sid = :sid";
		session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).setLong("sid", sid).setShort("status", NormriceItemPO.STATUS_DISABLED_INT).executeUpdate();

		return 0;
	}

	@Override
	public int disabledNormriceItem(int index, long qid, long sid, long quoteId, short type) {

		String sql = "update quotation." + NormriceItemPO.tableName(index) + " set status = :status where qid = :qid and type = :type and sid = :sid and quoteId = :quoteId";
		session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).setLong("sid", sid).setLong("quoteId", quoteId).setShort("status", NormriceItemPO.STATUS_DISABLED_INT).executeUpdate();

		return 0;
	}

	@Override
	public int deleteNormriceItem(int index, long qid, short type) {

		String sql = "delete from quotation." + NormriceItemPO.tableName(index) + " where qid = :qid and type = :type";
		session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).executeUpdate();

		return 0;
	}

	@Override
	public int deleteNormriceItemByNpiid(int index, long qid, long npiid) {

		String sql = "delete from quotation." + NormriceItemPO.tableName(index) + " where qid = :qid and npiid = :npiid";
		return session().createSQLQuery(sql).setLong("qid", qid).setLong("npiid", npiid).executeUpdate();
	}

	@Override
	public int deleteNormriceItemBySource(int index, long qid, long sid, short type, short status) {

		String sql = "delete from quotation." + NormriceItemPO.tableName(index) + " where qid = :qid and sid = :sid and type = :type and status = :status";
		session().createSQLQuery(sql).setLong("qid", qid).setLong("sid", sid).setShort("type", type).setShort("status", status).executeUpdate();

		return 0;
	}

	@Override
	public int deleteNormriceItem(int index, long qid, short type, short status) {

		String sql = "delete from quotation." + NormriceItemPO.tableName(index) + " where qid = :qid and type = :type and status = :status";
		session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).setShort("status", status).executeUpdate();

		return 0;
	}

	@Override
	public int deleteNormriceItem(int index, long qid, long sid, short type) {

		String sql = "delete from quotation." + NormriceItemPO.tableName(index) + " where qid = :qid and type = :type and sid = :sid";
		session().createSQLQuery(sql).setLong("qid", qid).setLong("sid", sid).setShort("type", type).executeUpdate();

		return 0;
	}

	@Override
	public int confirmNormriceItem(int index, long qid, long npiid, String confirmer) {

		// qid+主键双键: 路由后表内主键定位
		String sql = "update quotation." + NormriceItemPO.tableName(index) + " set status = :status, confirmer = :confirmer, confirmTime = now() where qid = :qid and npiid = :npiid";
		return session().createSQLQuery(sql).setLong("qid", qid).setLong("npiid", npiid).setShort("status", NormriceItemPO.STATUS_CONFIRMED_INT).setString("confirmer", confirmer).executeUpdate();
	}

	@Override
	public int rejectNormriceItem(int index, long qid, long npiid) {

		String sql = "update quotation." + NormriceItemPO.tableName(index) + " set status = :status where qid = :qid and npiid = :npiid";
		session().createSQLQuery(sql).setLong("qid", qid).setLong("npiid", npiid).setShort("status", NormriceItemPO.STATUS_REJECTED_INT).executeUpdate();

		return 0;
	}

	@Override
	public int countNormriceItemBySource(int index, long qid, long sid, short type) {

		String where = " where qid = :qid and sid = :sid and type = :type and status != :status";

		String sql = "select count(*) from quotation." + NormriceItemPO.tableName(index) + where;

		Number num = (Number) session().createSQLQuery(sql).setLong("qid", qid).setLong("sid", sid).setShort("type", type).setShort("status", NormriceItemPO.STATUS_DISABLED_INT).uniqueResult();

		return num == null ? 0 : num.intValue();
	}


	@Override
	public int confirmNormtionItemBySource(int index, long qid, short type, long quoteld, String confirmer) {

		// 项目确认: 来源项目全组明细 INIT->CONFIRMED(qid+type+quoteld 定位, 只升待确认行)
		String sql = "update quotation." + NormriceItemPO.tableName(index) + " set status = :status, confirmer = :confirmer, confirmTime = now() where qid = :qid and type = :type and quoteld = :quoteld and status = :init";
		return session().createSQLQuery(sql).setLong("qid", qid).setShort("type", type).setLong("quoteld", quoteld).setShort("status", NormriceItemPO.STATUS_CONFIRMED_INT).setShort("init", NormriceItemPO.STATUS_INIT_INT).setString("confirmer", confirmer).executeUpdate();
	}


	@Override
	public int confirmNormtionItemByArea(int index, long qid, long areaId, String confirmer) {

		// 功能区确认: 区内全部来源项目明细 INIT->CONFIRMED(areald 定位, type=3 附加项不经项目/功能区确认)
		String sql = "update quotation." + NormriceItemPO.tableName(index) + " set status = :status, confirmer = :confirmer, confirmTime = now() where qid = :qid and areald = :areaId and type != :typeQuota and status = :init";
		return session().createSQLQuery(sql).setLong("qid", qid).setLong("areaId", areaId).setShort("typeQuota", NormriceItemPO.TYPE_QUOTA_INT).setShort("status", NormriceItemPO.STATUS_CONFIRMED_INT).setShort("init", NormriceItemPO.STATUS_INIT_INT).setString("confirmer", confirmer).executeUpdate();
	}

	@Override
	public int disableNormriceItemForInit(int index, long qid, long sid, short type) {

		String sql = "update quotation." + NormriceItemPO.tableName(index) + " set status = :status where qid = :qid and sid = :sid and type = :type and status = :init";
		session().createSQLQuery(sql).setShort("status", NormriceItemPO.STATUS_DISABLED_INT).setLong("qid", qid).setLong("sid", sid).setShort("type", type).setShort("init", NormriceItemPO.STATUS_INIT_INT).executeUpdate();

		return 0;
	}

}
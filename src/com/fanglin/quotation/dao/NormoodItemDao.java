package com.fanglin.quotation.dao;

import java.util.List;

import com.fanglin.core.dao.Dao;
import com.fanglin.quotation.po.NormoodItemPO;

/**
 * 定额材料明细 DAO。
 * 🔴 分表路由: normtion.index 决定物理表(normooditem / normooditem{index}), 全方法首参 index
 *   由 Service 层按 qid 解析, 传 0 即原表。漏传 index = 查错表。
 */
public interface NormoodItemDao extends Dao<NormoodItemPO> {

	public List<NormoodItemPO> queryNormoodItem(int index, long qid);

	public List<NormoodItemPO> queryNormoodItemByType(int index, long qid, short type);

	public NormoodItemPO queryNormoodItem(int index, long sid, long quoteId, long ngid, short type);

	public NormoodItemPO getNormoodItem(int index, long ngiid);

	public long amountNormoodItem(int index, long qid, long nid, short splitLocked);

	public int countNormoodItem(int index, long qid, long sid, short type);

	public int countNormoodItem(int index, long qid, long sid, long quoteld, short type);

	public int disableNormoodItem(int index, long qid);

	public int disableNormoodItem(int index, long qid, short type);

	public int disableNormoodItem(int index, long qid, long sid, short type);

	public int disableNormoodItem(int index, long qid, long sid, long quoteId, short type);

	public int deleteNormoodItem(int index, long qid, short type);

	public int deleteNormoodItem(int index, long qid, short type, short status);

	// 按来源清理(sid=拓展eid/增减arId): 重算收尾只回收本来源的指定状态明细, 不波及同报价下其他来源
	public int deleteNormoodItemBySource(int index, long qid, long sid, short type, short status);

	public int deleteNormoodItem(int index, long qid, long sid, short type);

	public int deleteNormoodItem(int index, long qid, long sid, long quoteId, short type);

	// 按明细主键删除单行(其余 deleteNormoodItem 重载均按来源 sid/quoteld 批量删除, 勿传 ngiid)
	public int deleteNormoodItemByNgiid(int index, long qid, long ngiid);

	// 项目确认: 来源项目全组材料明细 INIT->CONFIRMED(确认后才计入辅料量)
	public int confirmNormtionItemBySource(int index, long qid, short type, long quoteld, String confirmer);

	// 功能区确认: 功能区内全部来源项目(type!=3)材料明细 INIT->CONFIRMED(批量)
	public int confirmNormtionItemByArea(int index, long qid, long areaId, String confirmer);

	// 附加材料(type=3)单条确认/驳回(对齐 confirmNormriceItem 模式)
	public int confirmNormoodItem(int index, long qid, long ngiid, String confirmer);

	public int rejectNormoodItem(int index, long qid, long ngiid);

	// 只禁用某来源的待确认行(已拆单时用, 已确认行保留)
	public int disableNormoodItemForInit(int index, long qid, long sid, short type);

}

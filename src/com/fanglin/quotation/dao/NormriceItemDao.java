package com.fanglin.quotation.dao;

import java.util.List;

import com.fanglin.core.dao.Dao;
import com.fanglin.quotation.po.NormriceItemPO;

/**
 * 定额工费明细 DAO。
 * 🔴 分表路由: normtion.index 决定物理表(normriceitem / normriceitem{index}), 全方法首参 index
 *   由 Service 层按 qid 解析(normtion 存在则取其 index, 否则 0), 传 0 即原表。漏传 index = 查错表。
 */
public interface NormriceItemDao extends Dao<NormriceItemPO> {

	public List<NormriceItemPO> queryNormriceItem(int index, long qid);

	public List<NormriceItemPO> queryNormriceItemByType(int index, long qid, short type);

	public NormriceItemPO queryNormriceItem(int index, long sid, long quoteId, long npid, short type);

	public NormriceItemPO getNormriceItem(int index, long npiid);

	public int countNormoodItem(int index, long qid, long cnid);

	/** 工费补生成判别: 本增减单(sid, type=ADDcut)在指定报价下的未停用(status!=DISABLED, 含拆单已确认)工费明细行数 */
	public int countNormriceItemBySource(int index, long qid, long sid, short type);

	public int amountNormriceItem(int index, long qid, long cnid);

	public int amountNormriceItemForSalary(int index, long qid, long cnid, short splitLocked);

	public int disabledNormriceItem(int index, long qid);

	public int disabledNormriceItem(int index, long qid, short type);

	public int disabledNormriceItem(int index, long qid, long sid, short type);

	public int disabledNormriceItem(int index, long qid, long sid, long quoteId, short type);

	public int deleteNormriceItem(int index, long qid, short type);

	public int deleteNormriceItem(int index, long qid, short type, short status);

	// 按来源清理(sid=拓展eid/增减arId): 重算收尾只回收本来源的指定状态明细, 不波及同报价下其他来源
	public int deleteNormriceItemBySource(int index, long qid, long sid, short type, short status);

	public int deleteNormriceItem(int index, long qid, long sid, short type);

	// qid+主键双键: 路由后表内主键定位
	// 按明细主键删除单行(其余 deleteNormriceItem 重载均为按类型/来源批量删除)
	public int deleteNormriceItemByNpiid(int index, long qid, long npiid);

	public int confirmNormriceItem(int index, long qid, long npiid, String confirmer);

	public int rejectNormriceItem(int index, long qid, long npiid);

	// 项目确认: 来源项目(type=0报价/1拓展/2增减)+quoteld 全组明细 INIT->CONFIRMED(normtionSplit 页面项目确认)
	public int confirmNormtionItemBySource(int index, long qid, short type, long quoteld, String confirmer);

	// 功能区确认: 功能区内全部来源项目(type!=3)明细 INIT->CONFIRMED(批量)
	public int confirmNormtionItemByArea(int index, long qid, long areaId, String confirmer);

	// 只禁用某来源的待确认行(已拆单时用, 已确认行保留)
	public int disableNormriceItemForInit(int index, long qid, long sid, short type);

}

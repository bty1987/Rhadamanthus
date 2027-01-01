package com.fanglin.quotation.dao;

import java.util.List;

import com.fanglin.core.dao.Dao;
import com.fanglin.quotation.po.NormtimeItemPO;

public interface NormtimeItemDao extends Dao<NormtimeItemPO> {

	public List<NormtimeItemPO> queryNormtimeItem(long qid);

	public NormtimeItemPO queryNormtimeItem(long sid, long quoteId, long ntid, short type);

	public int amountNormtimeItem(long qid, long cnid);

	/**
	 * 行级确认: 单条工时明细置 CONFIRMED(定额行确认, 与项目组确认口径一致)
	 */
	public int confirmNormtimeItem(long qid, long ntiid, String confirmer);

	public int disabledNormtimeItem(long qid);

	public int disabledNormtimeItem(long qid, short type);

	public int disabledNormtimeItem(long qid, long sid, short type);

	public int disabledNormtimeItem(long qid, long sid, long quoteId, short type);

	public int deleteNormtimeItem(long qid, short type);

	public int deleteNormtimeItem(long qid, short type, short status);

	// 按来源清理(sid=拓展eid/增减arId): 重算收尾只回收本来源的指定状态明细, 不波及同报价下其他来源
	public int deleteNormtimeItemBySource(long qid, long sid, short type, short status);

	public int deleteNormtimeItem(long qid, long sid, short type);

	// 项目确认: 来源项目全组工时明细 INIT->CONFIRMED(与工费/辅料确认口径一致)
	public int confirmNormtionItemBySource(long qid, short type, long quoteld, String confirmer);

	// 功能区确认: 功能区内全部来源项目(type!=3)工时明细 INIT->CONFIRMED(批量)
	public int confirmNormtionItemByArea(long qid, long areaId, String confirmer);

	// 只禁用某来源的待确认行(已拆单时用, 已确认行保留)
	public int disableNormtimeItemForInit(long qid, long sid, short type);

}

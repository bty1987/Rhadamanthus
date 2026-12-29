package com.fanglin.quotation.dao;

import java.util.List;

import com.fanglin.core.dao.Dao;
import com.fanglin.core.vo.Filter;
import com.fanglin.quotation.po.NormtionDO;
import com.fanglin.quotation.po.NormtionPO;
import com.fanglin.utils.Paging;

public interface NormtionDao extends Dao<NormtionPO> {

	public List<NormtionDO> pageNormtion(Paging paging, List<Filter> filters, Integer company);

	// 定额单按装修单关联(一个装修单一张); 历史一单多张时优先取 qid 对应的那张, 保证明细分表路由正确
	public NormtionPO queryNormtion(String orderId, long qid);
	public NormtionPO queryNormtionByQid(long qid);

	public boolean isNormtionLocked(long qid);

	// 某来源(sid=拓展eid/增减arId, type=1拓展/2增减)在本报价下已有的定额明细行数(工费+材料+工时, 含禁用行)
	public int countNormItemBySource(int index, long qid, long sid, short type);

}

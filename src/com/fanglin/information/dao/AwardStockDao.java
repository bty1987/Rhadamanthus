package com.fanglin.information.dao;

import java.util.List;

import com.fanglin.core.dao.Dao;
import com.fanglin.core.vo.Filter;
import com.fanglin.information.po.AwardStockPO;
import com.fanglin.utils.Paging;

public interface AwardStockDao extends Dao<AwardStockPO> {

	public List<AwardStockPO> pageAwardStock(Paging paging, List<Filter> filters, int company);

	public List<AwardStockPO> queryAwardStock(short type, short storeroom, int company);

	public List<AwardStockPO> queryAwardStockByName(String name, int limit, int company);

	public AwardStockPO queryAwardStockByNo(String no, int company);

	/**
	 * 原子扣减库存(阶梯券发放): num=num-1 WHERE num>0, 返回受影响行数(0=已无货)
	 */
	public int deductAwardStockNum(long asid);

	/**
	 * 原子按量扣减库存(限量物品type=31按件数发放): num=num-milli WHERE num>=milli, 返回受影响行数(0=数量不足)
	 */
	public int deductAwardStockNum(long asid, long milli);

}

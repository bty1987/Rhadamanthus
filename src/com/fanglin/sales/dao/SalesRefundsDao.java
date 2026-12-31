package com.fanglin.sales.dao;

import java.util.List;

import com.fanglin.core.dao.Dao;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.sales.po.SalesRefundsPO;
import com.fanglin.utils.Paging;

public interface SalesRefundsDao extends Dao<SalesRefundsPO> {

	public List<SalesRefundsPO> pageSalesRefunds(Paging paging, List<Filter> filters, int company) throws FLException;

	public List<SalesRefundsPO> querySalesRefundsBySid(Long sid);

	public void updateSalesRefundsForStatusBySpid(Long spid, short status);

	/** 确认退货单(未确认才更新), 返回影响行数: 1=本次确认成功, 0=已被确认 */
	public int updateSalesRefundsForAffirm(long rid);

}

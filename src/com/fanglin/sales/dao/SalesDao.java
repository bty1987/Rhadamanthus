package com.fanglin.sales.dao;

import java.util.List;

import com.fanglin.core.dao.Dao;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.sales.po.SalesDO;
import com.fanglin.sales.po.SalesPO;
import com.fanglin.utils.Paging;

public interface SalesDao extends Dao<SalesPO> {

	public List<SalesDO> pageSales(Paging paging, List<Filter> filter, int company, int uid) throws FLException;

	public List<SalesPO> pageSalesForAdvance(Paging paging, List<Filter> filter, int company) throws FLException;

	public List<SalesPO> pageSalesForBalance(Paging paging, List<Filter> filter, int company) throws FLException;

	public List<SalesPO> pageSalesForDompany(Paging paging, List<Filter> filter, int dompany) throws FLException;

	public List<SalesPO> pageSalesForBalanceByDompany(Paging paging, List<Filter> filter, int dompany) throws FLException;

	public List<SalesPO> pageSalesForPompany(Paging paging, List<Filter> filter, int pompany) throws FLException;

	public List<SalesPO> pageSalesForBalanceByPompany(Paging paging, List<Filter> filter, int pompany) throws FLException;

	public List<SalesPO> pageSalesForSupplier(Paging paging, List<Filter> filter, int company, int uid) throws FLException;

	public List<SalesPO> pageSalesByOrderId(Paging paging, List<Filter> filter, int company, String orderId);

	public SalesPO querySalesByNo(String no);

	public List<SalesPO> querySalesByOrderId(String orderId);

	public int countSalesByOrderId(String orderId, short status);

	public int countSalesForUnfinishByOrderId(String orderId);

	public long amountSales(String orderId, short type);

	public int updateSalesForHouse(String orderId, com.fanglin.communion.po.HousePO house);

	public int updateSalesForCustomer(String orderId, com.fanglin.communion.po.CustomerPO customer);

}


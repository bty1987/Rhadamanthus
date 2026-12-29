package com.fanglin.sales.dao;

import com.fanglin.core.dao.Dao;
import com.fanglin.sales.po.SalesDeliveryPO;

public interface SalesDeliveryDao extends Dao<SalesDeliveryPO> {

	public SalesDeliveryPO querySalesDelivery(long sid);

	public int countSalesDelivery(long sid);

}

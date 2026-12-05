package com.fanglin.decoration.dao;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

import com.fanglin.core.dao.Dao;
import com.fanglin.decoration.po.DecorationInfoPO;
import com.fanglin.decoration.po.DecorationPO;

public interface DecorationInfoDao extends Dao<DecorationInfoPO> {

	public DecorationInfoPO queryDecorationInfoByOrderId(String orderId);

	public List<DecorationPO> queryDecorationForChanceRefer(String orderId);

	public List<DecorationPO> queryDecorationForOriginRefer(String orderId);

	public List<DecorationPO> queryDecorationForOrderRefer(String orderId);

	public List<DecorationPO> queryDecorationForChanceReferd(String orderId);

	public List<DecorationPO> queryDecorationForOriginReferd(String orderId);

	public List<DecorationPO> queryDecorationForOrderReferd(String orderId);

	/**
	 * 推荐关系登记时间: 推荐人装修单号 → {被推荐人装修单号 → 最早登记时间}
	 * 
	 * @param source customerchance(customersource.createTime) / customerorigin(customerorigin.createTime); 其他来源返回空 Map
	 */
	public Map<String, Timestamp> queryReferTime(String source, String referOrderId);

}

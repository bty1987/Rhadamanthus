package com.fanglin.decoration.dao;

import java.util.List;

import com.fanglin.core.dao.Dao;
import com.fanglin.decoration.po.DecorationScaleDetailPO;

public interface DecorationScaleDetailDao extends Dao<DecorationScaleDetailPO> {

	/**
	 * 券是否已被有效收款占用(一券一用并发兜底)
	 */
	public int countDecorationScaleDetail(long daiId);

	/**
	 * 该装修单的配比净额调整额(厘, 有符号): 计入券净额0(已随referMoney视同已收), 不计入券净额-money(从基数剔除)
	 */
	public long amountDecorationScaleDetailForScale(String orderId);

	/**
	 * 该装修单是否已有有效配比明细(每单一张守卫)
	 */
	public int countDecorationScaleDetail(String orderId);

	/**
	 * 该收款行是否含有效配比明细(删除链守卫); 与 daiId 重载同签名(long), 无法多态合并故保留 By 后缀
	 */
	public int countDecorationScaleDetailBySpid(long spid);

	/**
	 * 该装修单的有效配比明细列表(销售单全退/倒单退款回退用)
	 */
	public List<DecorationScaleDetailPO> queryDecorationScaleDetailValidByOrderId(String orderId);

}

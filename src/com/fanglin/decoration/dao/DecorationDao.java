/**
 * @File Name		: DecorationDao
 * @Package   	: com.fanglin.dao
 * @Version		: 1.0
 * @Date			: 2014-9-21
 * @Copyright	: Copyright Creators 2014
 * @Author		:  bty1987
 * @Email			: 
 * @Describing	: 
 */

package com.fanglin.decoration.dao;

import java.sql.Timestamp;
import java.util.List;

import com.fanglin.core.dao.Dao;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.utils.Paging;

public interface DecorationDao extends Dao<DecorationPO> {

	public List<DecorationPO> pageDecoration(Paging paging, List<Filter> filters, Integer company) throws FLException;

	public List<DecorationPO> pageDecoration(Paging paging, List<Filter> filters, List<Integer> designDepartmentIds, List<Short> statuses, Integer company) throws FLException;

	public List<DecorationPO> pageDecorationForCompany(Paging paging, List<Filter> filters, Integer company) throws FLException;

	public List<DecorationPO> pageDecorationForGeneral(Paging paging, List<Filter> filters, int company) throws FLException;

	public List<DecorationPO> pageDecorationForGrade(Paging paging, List<Filter> filters, int company) throws FLException;

	public List<DecorationPO> pageDecorationForDesign(Paging paging, List<Filter> filters, int company) throws FLException;

	public List<DecorationPO> pageDecorationForDesignDept(Paging paging, List<Filter> filters, List<Integer> dids, int company) throws FLException;

	public List<DecorationPO> pageDecorationForDesignerManager(Paging paging, List<Filter> filters, List<Integer> dids, List<Short> statuses, int company) throws FLException;

	public List<DecorationPO> pageDecorationForSalesman(Paging paging, List<Filter> filters, int company) throws FLException;

	public List<DecorationPO> pageDecorationForSalesDept(Paging paging, List<Filter> filters, List<Integer> dids) throws FLException;

	public List<DecorationPO> pageDecorationForSalesmanManager(Paging paging, List<Filter> filters, List<Integer> dids, List<Short> statuses) throws FLException;

	public List<DecorationPO> queryDecoration(List<Filter> filters) throws FLException;

	public List<DecorationPO> queryDecorationByCustomerId(Long customerId);

	public List<DecorationPO> queryDecorationByCustomerIds(List<Long> customerIds);

	public List<DecorationPO> queryDecorationByCustomer(Long cid, String customerId, List<Integer> companys);

	public List<DecorationPO> queryDecorationByHid(long hid);

	public DecorationPO queryDecorationByHid(long hid, List<Integer> companys);

	/**
	 * 撞单查询(楼盘楼号独立判断): 同 hid 装修单, 不限公司(existHouse 已按 楼盘编号+楼号全加密形态 去重)
	 *
	 * @param valid true: 只取有效单(排除废单/终止/决算/完工, 结算状态初始), 口径同 queryDecorationByHid(hid, companys)
	 *              false: 不过滤状态, 由调用方自行过滤
	 */
	public List<DecorationPO> queryDecorationByHid(long hid, boolean valid);

	/**
	 * 撞单查询(电话前三后四×公司): 库中电话脱敏存储, 同一电话前三后四可能对应多个 cid, cid 集合由调用方经 getAllPhoneForms 解析
	 *
	 * @param customerIds 客户 cid 集合, 非空
	 * @param companys    公司范围, 必填(本公司+量房规则关联公司)
	 * @param valid       true: 只取有效单(排除废单/终止/决算/完工, 结算状态初始), 口径同 queryDecorationByHid(hid, companys)
	 *                    false: 不过滤状态, 由调用方自行过滤
	 */
	public List<DecorationPO> queryDecorationByCustomerIds(List<Long> customerIds, List<Integer> companys, boolean valid);

	public DecorationPO queryDecorationByOrderId(String orderId);

	public DecorationPO queryDecorationByDoid(Long doid);

	public DecorationPO queryDecoration(String orderId, String phone);

	public DecorationPO queryDecoration(String orderId, List<String> phones);

	public void changeDecorationForOrderId(String nrderId, String orderId);

	/**
	 * 更新订单设计状态
	 * @param orderId 订单编号
	 * @param designStatus 设计状态
	 */
	public void updateDesignStatus(String orderId, short designStatus);

	/**
	 * 扫描补发入口单集合(老客户预存赠也参与, 用户拍板2026-11-01): company + contractTime≤end(全量历史签约单) + 排除废单/终止
	 * 签约赠只给窗口内新签约(signed 判定在引擎), 老单按净额参与预存赠
	 */
	public List<DecorationPO> queryDecorationForLottery(int company, Timestamp start, Timestamp end);

}

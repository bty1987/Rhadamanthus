/**
 * @File Name		: decorationActivityItemService.java
 * @Package   	: com.fanglin.decoration.service
 * @Version		: 1.0
 * @Date			: 2015-11-4
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.decoration.service;

import java.util.List;

import com.fanglin.utils.Paging;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.decoration.vo.DecorationActivityItemVO;
import com.fanglin.decoration.vo.DecorationVO;
import com.fanglin.information.po.ActivityItemPO;

public interface DecorationActivityItemService {

	public List<DecorationActivityItemVO> queryDecorationActivityItemByOrderId(DecorationVO decorationVO);

	public int addDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException;

	public int receiveDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException;

	public int abateDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException;

	public int deliveDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException;

	public int unrefundDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException;

	public int refundDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException;

	public int expendDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException;

	public int discountDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException;

	public int consumeDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException;

	public int amountDecorationActivityItem(DecorationVO decorationVO, String userId) throws FLException;

	/** 按 isPayment 全量重算装修单 couponCut/thingCut(已签约同时重算 factPrice), 活动物品增减或状态变化后调用 */
	public void updateDecorationForCut(String orderId) throws FLException;

	public long pointDecorationActivityItem(DecorationVO decorationVO, String userId) throws FLException;

	public void sendDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException;

	public int affirmDecorationActivityItem(DecorationVO decorationVO, List<DecorationActivityItemVO> decorationActivityItems, String securityCode, String verifyCode, String phoneCode, String company) throws FLException;


	/**
	 * 抽奖券发放(收款/提现链插桩调用): 定位活动+Σ规则行算应得, 与已发有效券 diff 补发/回收
	 *
	 * @param orderId 订单号
	 * @param userId 操作人(收款/提现操作员)
	 * @return 本次补发张数(回收为负)
	 */
	public int issueDecorationActivityItemByOrderId(String orderId, String userId) throws FLException;

	/**
	 * 手动添加抽奖券(额外赠送): 不计入应得张数, 引擎重算时不回收; 仅本公司抽奖活动有效期内可添加
	 *
	 * @param decorationActivityItemVO orderId=装修单号 / num=张数(1-10) / content=添加原因(必填)
	 * @return 添加张数
	 */
	public int addDecorationActivityItemForLottery(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException;

	/**
	 * 分页查询活动物品(覆盖全部活动类型/全部type, 白名单条件: 订单号/券编码/活动名/奖励名/类型/状态/线上线下)
	 */
	public void pageDecorationActivityItem(Paging paging, List<Filter> filters) throws FLException;
	/**
	 * 阶梯抽奖活动: 添加 type=30 活动物品触发参与预占(每单一张, 窗口/清零守卫在 settle 内; 真实档位由结算按库存定)
	 *
	 * @return 1=预占成功/0=幂等跳过(已预占)
	 */

	/**
	 * 阶梯抽奖活动: 签约结算(以预占行aid锚定活动, 原子扣减降级循环——按剩余量沿面值降级, 数量不够保持初始等领取)
	 *
	 * @return 1=发放已领/0=全清零保持初始
	 */

	/**
	 * 限量券选券数据源: 本装修单 type=30/state=2 已领的限量券行(销售收款选券抵扣用)
	 */
	public List<DecorationActivityItemVO> queryDecorationActivityItemForScale(DecorationVO decorationVO);

	/** 装修活动物品关联的活动物品配置ID: aiid 有效(同活动同奖品)直接采用, 否则按活动+奖品匹配, 匹配不到返回 null */
	public Long queryAiidForDecorationActivityItem(Long aiid, long aid, long asid, short type, String name);

	/**
	 * 限量奖品(type=30限量券/31限量物品)配置识别: aiid 指向限量配置优先; 否则按 asid 反查全部配置, 同活动的限量配置优先, 任一配置为限量即视为限量奖品
	 *
	 * @return 限量配置; 非限量奖品返回 null
	 */
	public ActivityItemPO queryLimitActivityItem(Long aiid, long asid, Long activityId);

	/**
	 * 限量奖品(30/31)每单数量管控 — 所有写入 decorationactivityitem 限量行的链路共用(申领审批提交/通过、积分商城同步):
	 * ① 活动/物品有效期(140116/140121); ② 件数须为正整数(140126);
	 * ③ 同单同奖品(asid)已持有 + 本次 ≤ orderLimit(配置 <1 按 1; 30 按行计张, 31 按 num 毫口径折件; 失效行不计, 退货行计)(140127);
	 * ④ 奖品库存够本次件数(140123, 扣减由调用方原子执行)
	 * 不加行锁: 同单并发写入(审批通过与积分商城同步同时到达)存在超上限窗口, 库存由原子扣减兜底不会超发
	 *
	 * @param requestQty 本次件数(张/件)
	 */
	public void ensureLimitQuota(String orderId, ActivityItemPO limitItem, long asid, long requestQty) throws FLException;
}

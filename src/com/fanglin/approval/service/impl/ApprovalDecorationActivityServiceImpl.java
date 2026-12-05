/**
 * @File Name		: ApprovalDecorationActivityServiceImpl.java
 * @Package   	: com.fanglin.approval.service.impl
 * @Version		: 1.0
 * @Date			: 2015-11-13
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.approval.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.approval.dao.ApprovalDao;
import com.fanglin.approval.dao.ApprovalDecorationActivityDao;
import com.fanglin.approval.dao.ApprovalDecorationActivityItemDao;
import com.fanglin.approval.po.ApprovalDecorationActivityItemPO;
import com.fanglin.approval.po.ApprovalDecorationActivityPO;
import com.fanglin.approval.po.ApprovalPO;
import com.fanglin.approval.service.ApprovalDecorationActivityService;
import com.fanglin.approval.vo.ApprovalDecorationActivityItemVO;
import com.fanglin.approval.vo.ApprovalDecorationActivityVO;
import com.fanglin.approval.vo.ApprovalVO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.decoration.dao.DecorationActivityDao;
import com.fanglin.decoration.dao.DecorationActivityItemDao;
import com.fanglin.decoration.dao.DecorationActivityRecordDao;
import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.po.DecorationActivityItemPO;
import com.fanglin.decoration.po.DecorationActivityPO;
import com.fanglin.decoration.po.DecorationActivityRecordPO;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.decoration.service.DecorationActivityCostService;
import com.fanglin.decoration.vo.ActivityCostVO;
import com.fanglin.information.dao.ActivityDao;
import com.fanglin.information.dao.ActivityItemDao;
import com.fanglin.information.dao.AwardStockDao;
import com.fanglin.information.dao.MessageQueuingDao;
import com.fanglin.information.po.ActivityItemPO;
import com.fanglin.information.po.ActivityPO;
import com.fanglin.information.po.AwardStockPO;
import com.fanglin.information.po.MessageCueuingPO;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.utils.Arith;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.DateUtil;

@Service("approvalDecorationActivityService")
@Transactional(readOnly = true)
public class ApprovalDecorationActivityServiceImpl implements ApprovalDecorationActivityService {

	@Autowired
	private ApprovalDao approvalDao;

	@Autowired
	private ApprovalDecorationActivityDao approvalDecorationActivityDao;

	@Autowired
	private ApprovalDecorationActivityItemDao approvalDecorationActivityItemDao;

	@Autowired
	private DecorationActivityItemDao decorationActivityItemDao;

	@Autowired
	private DecorationActivityRecordDao decorationActivityRecordDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private DecorationDao decorationDao;

	@Autowired
	private ActivityDao activityDao;

	@Autowired
	private AwardStockDao awardStockDao;

	@Autowired
	private DecorationActivityDao decorationActivityDao;

	@Autowired
	private ActivityItemDao activityItemDao;

	@Autowired
	private DecorationActivityCostService decorationActivityCostService;

	@Autowired
	private MessageQueuingDao messageQueuingDao;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int submitApprovalForDecorationActivity(ApprovalVO approvalVO, ApprovalDecorationActivityVO approvalDecorationActivityVO, List<ApprovalDecorationActivityItemVO> approvalDecorationActivityItemVOs, String userId, int company) throws FLException {

		String orderId = approvalDecorationActivityVO.getOrderId();

		List<Short> status = Arrays.asList(ApprovalPO.APPROVAL_STATUS_INIT_INT, ApprovalPO.APPROVAL_STATUS_APPROVE_INT, ApprovalPO.APPROVAL_STATUS_CONFIRM_INT, ApprovalPO.APPROVAL_STATUS_CONFIRMED_INT, ApprovalPO.APPROVAL_STATUS_REJECT_INT);

		ApprovalPO approvalPO = approvalDao.queryApprovalByChange(status, ApprovalPO.APPROVAL_TYPE_DECORATION_ACTIVITY_INT, orderId);

		if (approvalPO != null) {
			throw new FLException(240004, "正在审批中,不能提交新审批");
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(orderId);

		List<Short> statuses = Arrays.asList(DecorationPO.STATUS_INIT_INT, DecorationPO.STATUS_DEPOSIT_INT, DecorationPO.STATUS_PROSIGN_INT, DecorationPO.STATUS_RESIGNED_INT);

		if (!statuses.contains(decorationPO.getStatus())) {
			throw new FLException(140003, "装修单已签约");
		}

		if (decorationActivityDao.countDecorationActivity(orderId, DecorationActivityPO.STATUS_LOCK_INT) > 0) {
			throw new FLException(140061, "已参加活动");
		}

		// 额度类明细识别与合并校验: 提交即校验(通过时 approve 再实时校验一次, 校验永远现算), usable=false → 140108 拦截提交
		long costAmountSum = 0;

		int costItemCount = 0;

		// 限量奖品提交校验(2026-12-01 双时点之一, 审批通过再复查+扣减): 物品有效期 + 30限量券每单一张 + 31限量物品每单上限/库存(按奖品聚合件数)
		List<DecorationActivityItemPO> existedItems = decorationActivityItemDao.queryDecorationActivityItemByOrderId(orderId);

		Map<Long, Long> limitThingMilli = new HashMap<Long, Long>();

		Map<Long, ActivityItemPO> limitThingItem = new HashMap<Long, ActivityItemPO>();

		for (ApprovalDecorationActivityItemVO approvalDecorationActivityItemVO : approvalDecorationActivityItemVOs) {

			ActivityItemPO activityItemPO = resolveActivityItem(approvalDecorationActivityItemVO.getAsid(), approvalDecorationActivityVO.getActivityId());

			if (activityItemPO != null && (activityItemPO.getType() == ActivityItemPO.TYPE_LADDER_LOTTERY_INT || activityItemPO.getType() == ActivityItemPO.TYPE_LIMIT_THING_INT)) {

				// 限量明细 type 服务端按配置覆盖(不信前端): 通过链按明细 type 判限量分支, 前端漏传(如31被归1)会绕过扣数/每单一张
				approvalDecorationActivityItemVO.setType(activityItemPO.getType());

				ensureLimitItemInWindow(activityDao.get(approvalDecorationActivityVO.getActivityId()), activityItemPO);

				if (activityItemPO.getType() == ActivityItemPO.TYPE_LADDER_LOTTERY_INT) {

					// 30限量券: 每单一张, 库存够一张
					ensureLimitCouponNotHeld(existedItems);

					AwardStockPO limitStockPO = awardStockDao.get(approvalDecorationActivityItemVO.getAsid());

					if (limitStockPO == null || limitStockPO.getNum() < 1000) {
						throw new FLException(140123, "奖品数量不足");
					}
				} else {

					// 31限量物品: 明细 num 已经前端 tranargs ×1000 为毫口径, 按奖品聚合后统一校验上限与库存
					long milli = approvalDecorationActivityItemVO.getNum() == null ? 0 : approvalDecorationActivityItemVO.getNum();

					Long sum = limitThingMilli.get(approvalDecorationActivityItemVO.getAsid());

					limitThingMilli.put(approvalDecorationActivityItemVO.getAsid(), milli + (sum == null ? 0 : sum));
					limitThingItem.put(approvalDecorationActivityItemVO.getAsid(), activityItemPO);
				}
			}

			if (decorationActivityCostService.isCostItem(activityItemPO)) {
				costItemCount++;
				costAmountSum = Arith.add(costAmountSum, Arith.mul((long) (approvalDecorationActivityItemVO.getMoney() == null ? 0 : approvalDecorationActivityItemVO.getMoney()), approvalDecorationActivityItemVO.getNum() == null ? 0 : approvalDecorationActivityItemVO.getNum()));
			}
		}

		for (Map.Entry<Long, Long> entry : limitThingMilli.entrySet()) {
			ensureLimitThingQuota(existedItems, limitThingItem.get(entry.getKey()), entry.getKey(), entry.getValue());
		}

		if (costItemCount > 0) {
			decorationActivityCostService.queryActivityCost(orderId, Arith.div(costAmountSum, 1000000L));
		}

		UserPO receiver = userDao.queryUserByUserId(approvalVO.getReceiver().getUserId());
		UserPO sender = userDao.queryUserByUserId(userId);

		String content = String.format("装修单号:%s,参与活动:%s", approvalDecorationActivityVO.getOrderId(), approvalDecorationActivityVO.getActivityName());

		approvalPO = new ApprovalPO().init(sender, receiver, orderId, orderId, ApprovalPO.APPROVAL_TYPE_DECORATION_ACTIVITY_INT, content, approvalVO.getComment(), company);

		approvalDao.save(approvalPO);

		ApprovalDecorationActivityPO approvalDecorationActivityPO = new ApprovalDecorationActivityPO();
		BeanUtil.copyProperties(approvalDecorationActivityVO, approvalDecorationActivityPO);

		approvalDecorationActivityPO.setAid(approvalPO.getAid());

		approvalDecorationActivityDao.save(approvalDecorationActivityPO);

		for (ApprovalDecorationActivityItemVO approvalDecorationActivityItemVO : approvalDecorationActivityItemVOs) {

			ApprovalDecorationActivityItemPO approvalDecorationActivityItemPO = new ApprovalDecorationActivityItemPO();

			BeanUtil.copyProperties(approvalDecorationActivityItemVO, approvalDecorationActivityItemPO);

			// orderId/content 列 NOT NULL: VO 无此二属性( orderId 在主VO/ content 由额度校验摘要生成), 缺省兜底否则插行 ConstraintViolation 110000
			approvalDecorationActivityItemPO.setOrderId(approvalDecorationActivityVO.getOrderId());

			if (approvalDecorationActivityItemPO.getContent() == null) {
				approvalDecorationActivityItemPO.setContent("");
			}

			approvalDecorationActivityItemPO.setAdaId(approvalDecorationActivityPO.getAdaId());

			approvalDecorationActivityItemDao.save(approvalDecorationActivityItemPO);
		}

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int approveForDecorationActivity(ApprovalPO approvalPO) throws FLException {

		ApprovalDecorationActivityPO approvalDecorationActivityPO = approvalDecorationActivityDao.queryApprovalDecorationActivityByAId(approvalPO.getAid());

		if (approvalDecorationActivityPO == null) {
			throw new FLException(240003, "审批信息不完整");
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(approvalDecorationActivityPO.getOrderId());

		List<ApprovalDecorationActivityItemPO> approvalDecorationActivityItemPOs = approvalDecorationActivityItemDao.queryApprovalDecorationActivityItemByAaId(approvalDecorationActivityPO.getAdaId());

		// 额度类明细识别与合并校验: 同单同员工多明细合并金额一次校验(N 次现算 → 1 次)
		Map<Long, ActivityItemPO> costItemMap = new HashMap<Long, ActivityItemPO>();

		long costAmountSum = 0;

		for (ApprovalDecorationActivityItemPO approvalDecorationActivityItemPO : approvalDecorationActivityItemPOs) {

			List<ActivityItemPO> activityItemPOs = activityItemDao.queryActivityItemByAsid(approvalDecorationActivityItemPO.getAsid());

			ActivityItemPO activityItemPO = activityItemPOs != null && activityItemPOs.size() > 0 ? activityItemPOs.get(0) : null;

			if (decorationActivityCostService.isCostItem(activityItemPO)) {
				costItemMap.put(approvalDecorationActivityItemPO.getAsid(), activityItemPO);
				costAmountSum = Arith.add(costAmountSum, Arith.mul((long) approvalDecorationActivityItemPO.getMoney(), approvalDecorationActivityItemPO.getNum()));
			}
		}

		// 签约/决算装修单额度类奖品锁死(140111): 提交链已有白名单守卫, 通过时复查拦截提交~通过间隙转签约的额度类审批
		if (costItemMap.size() > 0) {

			List<Short> statuses = Arrays.asList(DecorationPO.STATUS_SIGNED_INT, DecorationPO.STATUS_FINAL_INT, DecorationPO.STATUS_SIGNEDTERMINABLE_INT);

			if (statuses.contains(decorationPO.getStatus())) {
				throw new FLException(140111, "装修单已签约或决算,活动奖品不可操作");
			}
		}

		ActivityCostVO costSnapshot = costItemMap.size() > 0 ? decorationActivityCostService.queryActivityCost(decorationPO.getOrderId(), Arith.div(costAmountSum, 1000000L)) : null;

		// 限量奖品(type=30限量券/31限量物品)公共校验(2026-12-01 申领审批直接生效制): 活动窗+每单一张, 提交链已校验过一次, 通过时复查拦截提交~通过间隙变化
		boolean hasLimitItem = false;

		for (ApprovalDecorationActivityItemPO approvalDecorationActivityItemPO : approvalDecorationActivityItemPOs) {
			if (approvalDecorationActivityItemPO.getType() == DecorationActivityItemPO.TYPE_LIMIT_COUPON_ACTIVITY_ITEM || approvalDecorationActivityItemPO.getType() == DecorationActivityItemPO.TYPE_LIMIT_THING_ACTIVITY_ITEM) {
				hasLimitItem = true;
				break;
			}
		}

		if (hasLimitItem) {

			// 窗口校验: 逐限量明细按物品有效期(空则逐边界回退活动窗)复查, 拦截提交~通过间隙出窗的审批
			ActivityPO limitActivityPO = activityDao.get(approvalDecorationActivityPO.getActivityId());

			List<DecorationActivityItemPO> existedItems = decorationActivityItemDao.queryDecorationActivityItemByOrderId(decorationPO.getOrderId());

			Map<Long, Long> limitThingMilli = new HashMap<Long, Long>();

			Map<Long, ActivityItemPO> limitThingItem = new HashMap<Long, ActivityItemPO>();

			for (ApprovalDecorationActivityItemPO approvalDecorationActivityItemPO : approvalDecorationActivityItemPOs) {

				if (approvalDecorationActivityItemPO.getType() != DecorationActivityItemPO.TYPE_LIMIT_COUPON_ACTIVITY_ITEM && approvalDecorationActivityItemPO.getType() != DecorationActivityItemPO.TYPE_LIMIT_THING_ACTIVITY_ITEM) {
					continue;
				}

				ActivityItemPO limitActivityItemPO = resolveActivityItem(approvalDecorationActivityItemPO.getAsid(), approvalDecorationActivityPO.getActivityId());

				ensureLimitItemInWindow(limitActivityPO, limitActivityItemPO);

				if (approvalDecorationActivityItemPO.getType() == DecorationActivityItemPO.TYPE_LIMIT_COUPON_ACTIVITY_ITEM) {
					// 30限量券: 每单一张(仅看30, 不受31持有影响)
					ensureLimitCouponNotHeld(existedItems);
				} else {
					Long sum = limitThingMilli.get(approvalDecorationActivityItemPO.getAsid());

					limitThingMilli.put(approvalDecorationActivityItemPO.getAsid(), approvalDecorationActivityItemPO.getNum() + (sum == null ? 0 : sum));
					limitThingItem.put(approvalDecorationActivityItemPO.getAsid(), limitActivityItemPO);
				}
			}

			// 31限量物品: 每单上限复查(拦截提交~通过间隙同单另行获得), 库存由下方原子扣减兜底
			for (Map.Entry<Long, Long> entry : limitThingMilli.entrySet()) {
				ensureLimitThingQuota(existedItems, limitThingItem.get(entry.getKey()), entry.getKey(), entry.getValue());
			}
		}

		for (ApprovalDecorationActivityItemPO approvalDecorationActivityItemPO : approvalDecorationActivityItemPOs) {

			// 限量奖品(type=30限量券/31限量物品): 审批通过即生效扣减数量(无预占, 2026-12-01 拍板)——
			// 30=扣awardstock数量(每份1000毫, deductAwardStockNum原子守卫num>=1000)+插行state=2已领(后续收款抵扣/核销链)+no=LD+daiId+轨迹;
			// 31=同款扣数+插行state=0初始(后续走type=1物品同款领取/配送/退货操作链); 数量不足=审批通过失败(可重试/人工处理)
			if (approvalDecorationActivityItemPO.getType() == DecorationActivityItemPO.TYPE_LIMIT_COUPON_ACTIVITY_ITEM || approvalDecorationActivityItemPO.getType() == DecorationActivityItemPO.TYPE_LIMIT_THING_ACTIVITY_ITEM) {

				boolean isLadderCoupon = approvalDecorationActivityItemPO.getType() == DecorationActivityItemPO.TYPE_LIMIT_COUPON_ACTIVITY_ITEM;

				// 30=扣一张(1000毫); 31=按申领件数扣(明细 num 毫口径), 原子守卫不足即整体失败
				int deducted = isLadderCoupon ? awardStockDao.deductAwardStockNum(approvalDecorationActivityItemPO.getAsid()) : awardStockDao.deductAwardStockNum(approvalDecorationActivityItemPO.getAsid(), approvalDecorationActivityItemPO.getNum());

				if (deducted <= 0) {
					throw new FLException(140123, "奖品数量不足");
				}

				AwardStockPO limitStockPO = awardStockDao.get(approvalDecorationActivityItemPO.getAsid());

				UserPO limitReceiver = approvalPO.getSender();

				DecorationActivityItemPO limitItemPO = new DecorationActivityItemPO();

				limitItemPO.setAid(approvalDecorationActivityPO.getActivityId());
				limitItemPO.setOrderId(approvalDecorationActivityPO.getOrderId());
				limitItemPO.setAsid(approvalDecorationActivityItemPO.getAsid());
				limitItemPO.setActivityName(approvalDecorationActivityPO.getActivityName());
				limitItemPO.setActivityItemName(limitStockPO.getName());
				limitItemPO.setType(approvalDecorationActivityItemPO.getType());
				limitItemPO.setAtttype(DecorationActivityItemPO.ATTTYPE_OFFLINE_INT);
				// 30限量券沿用券行惯例 num=1(同引擎 LT/LD 券行); 31限量物品走 type=1 物品链, 数量=申领件数(毫口径)
				limitItemPO.setNum(isLadderCoupon ? 1 : approvalDecorationActivityItemPO.getNum());
				limitItemPO.setMoney(isLadderCoupon ? approvalDecorationActivityItemPO.getMoney() : 0);
				limitItemPO.setExpendPrice(0);
				limitItemPO.setDiscountPrice(0);
				limitItemPO.setIsPrefor(DecorationActivityItemPO.ISPREFOR_UNCAL_INT);
				limitItemPO.setIsStock(DecorationActivityItemPO.ISSTOCK_UNCAL_INT);
				limitItemPO.setIsPayment(DecorationActivityItemPO.ISPAYMENT_UNCAL_INT);
				limitItemPO.setIsAffirm(DecorationActivityItemPO.ISAFFIRM_INIT_INT);
				limitItemPO.setCreater(limitReceiver);
				limitItemPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));

				if (isLadderCoupon) {
					// 30限量券: 直接已领(可收款抵扣), 领取人=申请人; 31限量物品: 初始态走物品链
					limitItemPO.setState(DecorationActivityItemPO.STATUS_RECEIVE_INT);
					limitItemPO.setReceiver(limitReceiver);
					limitItemPO.setReceiveTime(DateUtil.getDateToTimestamp(new Date()));
					limitItemPO.setContent(String.format("%s：限量奖品审批发放（审批通过即生效, 2026-12-01）", approvalDecorationActivityPO.getActivityName()));
				} else {
					limitItemPO.setState(DecorationActivityItemPO.STATUS_INIT_INT);
					limitItemPO.setContent(String.format("%s：限量物品审批发放（审批通过即生效, 2026-12-01）", approvalDecorationActivityPO.getActivityName()));
				}

				decorationActivityItemDao.save(limitItemPO);

				if (isLadderCoupon) {
					// no=LD+daiId(阶梯券编号惯例, 引擎settleLadder同款)
					limitItemPO.setNo(String.format("LD%08d", limitItemPO.getDaiId()));
					decorationActivityItemDao.update(limitItemPO);
				}

				decorationActivityRecordDao.save(new DecorationActivityRecordPO().init(limitItemPO.getAid(), limitItemPO, limitItemPO.getState(), limitReceiver, limitItemPO.getContent()));

				continue;
			}

			AwardStockPO awardStockPO = awardStockDao.get(approvalDecorationActivityItemPO.getAsid());

			if (awardStockPO == null) {
				throw new FLException(240075, "奖品不存在");
			}

			DecorationActivityItemPO decorationActivityItemPO = new DecorationActivityItemPO();
			BeanUtil.copyProperties(approvalDecorationActivityItemPO, decorationActivityItemPO, "receiver");

			decorationActivityItemPO.setAid(approvalDecorationActivityPO.getActivityId());
			decorationActivityItemPO.setState(DecorationActivityItemPO.STATUS_INIT_INT);
			decorationActivityItemPO.setAsid(awardStockPO.getAsId());
			decorationActivityItemPO.setIsPrefor(awardStockPO.getIsPrefor());
			decorationActivityItemPO.setIsStock(awardStockPO.getIsStock());
			decorationActivityItemPO.setIsPayment(awardStockPO.getIsPayment());
			decorationActivityItemPO.setReceiveTime(approvalPO.getApprovalTime());

			// 额度类 type 服务端按配置覆盖(不信前端); 金额口径统一由 DAO 全量重算判定(见方法尾部 flush+amountDecorationActivityItem): 券族(0/10/20)计入 couponCut, 11/12(额度-物品/红包)不进 couponCut/thingCut
			ActivityItemPO activityItemPO = costItemMap.get(approvalDecorationActivityItemPO.getAsid());

			if (activityItemPO != null) {
				decorationActivityItemPO.setType(activityItemPO.getType());
			}

			if (costSnapshot != null && activityItemPO != null) {
				decorationActivityItemPO.setContent(costSnapshot.getSummary());
			} else {
				// content 列 NOT NULL: 校验跳过/非额度类时置空串兜底(否则插行 ConstraintViolation 110000)
				decorationActivityItemPO.setContent("");
			}

			decorationActivityItemPO.setCreater(approvalPO.getSender());
			decorationActivityItemPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));

			decorationActivityItemDao.save(decorationActivityItemPO);

			DecorationActivityRecordPO decorationActivityRecordPO = new DecorationActivityRecordPO().init(decorationActivityItemPO.getAid(), decorationActivityItemPO, DecorationActivityItemPO.STATUS_INIT_INT, approvalPO.getSender(), "");

			decorationActivityRecordDao.save(decorationActivityRecordPO);

			// 校验结果缓存档(只写档: 不展示/不参与校验/系统逻辑不读; 仅实际校验通过时落行)
			if (costSnapshot != null && activityItemPO != null) {
				decorationActivityCostService.addActivityCost(decorationPO.getOrderId(), decorationActivityItemPO.getDaiId(), decorationActivityItemPO.getMoney(), decorationActivityItemPO.getNum(), costSnapshot, Integer.valueOf(decorationPO.getCompany()));
			}

			// 添加类操作同步 messagecueuing: args=orderId/daiId/designerId(装修单设计师, 空则缺省)
			messageQueuingDao.save(new MessageCueuingPO().init(decorationPO.getOrderId(), "approveDecorationActivityItem", "{\"orderId\":\"" + decorationPO.getOrderId() + "\",\"daiId\":\"" + decorationActivityItemPO.getDaiId() + "\"" + (decorationPO.getDesigner() != null ? ",\"designerId\":\"" + decorationPO.getDesigner().getUserId() + "\"" : "") + "}"));
		}

		List<DecorationActivityPO> decorationActivityPOs = decorationActivityDao.queryDecorationActivityByOrderId(decorationPO.getOrderId());

		for (DecorationActivityPO decorationActivityPO : decorationActivityPOs) {

			decorationActivityPO.setStatus(DecorationActivityPO.STATUS_LOCK_INT);

			decorationActivityDao.update(decorationActivityPO);
		}

		// 优惠金额统一由 DAO 全量重算(单一计算源, 禁止内联累加造成口径漂移): couponCut=券族(0/10/20), thingCut=物品(1);
		// 新插行先 flush 推库, 原生 SQL 统计才可见
		decorationActivityItemDao.flush();

		long couponCut = decorationActivityItemDao.amountDecorationActivityItem(decorationPO.getOrderId(), DecorationActivityItemPO.TYPE_COUPON_INT, null, DecorationActivityItemPO.ISPAYMENT_CAL_INT);
		long thingCut = decorationActivityItemDao.amountDecorationActivityItem(decorationPO.getOrderId(), DecorationActivityItemPO.TYPE_THING_INT, null, DecorationActivityItemPO.ISPAYMENT_CAL_INT);

		decorationPO.setCouponCut(couponCut);
		decorationPO.setThingCut(thingCut);

		decorationDao.update(decorationPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public List<ApprovalDecorationActivityItemVO> queryApprovalDecorationActivity(ApprovalVO approvalVO) throws FLException {

		ApprovalPO approvalPO = approvalDao.get(approvalVO.getAid());

		if (approvalPO == null) {
			throw new FLException(240009, "审批信息不存在");
		}

		ApprovalDecorationActivityPO approvalDecorationActivityPO = approvalDecorationActivityDao.queryApprovalDecorationActivityByAId(approvalPO.getAid());

		if (approvalDecorationActivityPO == null) {
			throw new FLException(240003, "审批信息不完整");
		}

		List<ApprovalDecorationActivityItemPO> approvalDecorationActivityItemPOs = approvalDecorationActivityItemDao.queryApprovalDecorationActivityItemByAaId(approvalDecorationActivityPO.getAdaId());
		List<ApprovalDecorationActivityItemVO> approvalDecorationActivityItemVOs = new ArrayList<ApprovalDecorationActivityItemVO>();

		ApprovalDecorationActivityItemVO approvalDecorationActivityItemVO;

		for (ApprovalDecorationActivityItemPO approvalDecorationActivityItemPO : approvalDecorationActivityItemPOs) {

			approvalDecorationActivityItemVO = new ApprovalDecorationActivityItemVO();

			BeanUtil.copyProperties(approvalDecorationActivityItemPO, approvalDecorationActivityItemVO);

			approvalDecorationActivityItemVOs.add(approvalDecorationActivityItemVO);
		}
		return approvalDecorationActivityItemVOs;
	}

	// 按 asid 定位活动奖品配置: 同一奖品可能挂多个活动, 优先取本活动(aid)行, 无则回退首行(兼容存量)
	private ActivityItemPO resolveActivityItem(long asid, Long activityId) {

		List<ActivityItemPO> activityItemPOs = activityItemDao.queryActivityItemByAsid(asid);

		if (activityItemPOs == null || activityItemPOs.size() == 0) {
			return null;
		}

		if (activityId != null) {
			for (ActivityItemPO activityItemPO : activityItemPOs) {
				if (activityItemPO.getAid() == activityId.longValue()) {
					return activityItemPO;
				}
			}
		}

		return activityItemPOs.get(0);
	}

	// 30限量券每单一张: 该单已存在非失效30行(已领2/已抵扣7等)即拦
	private void ensureLimitCouponNotHeld(List<DecorationActivityItemPO> existedItems) throws FLException {

		for (DecorationActivityItemPO existed : existedItems) {
			if (existed.getType() == DecorationActivityItemPO.TYPE_LIMIT_COUPON_ACTIVITY_ITEM && existed.getState() != DecorationActivityItemPO.STATUS_UNVALID_INT) {
				throw new FLException(140124, "该单已持有限量奖品");
			}
		}
	}

	// 31限量物品每单上限(毫口径, 1件=1000): 件数须为正整数; 同单同奖品非失效31行 num 合计 + 本次申领 ≤ orderLimit件(<1按1); 库存须够本次件数
	// 失效/退货不回退名额(2026-12-05 拍板): 失效行(state=1)不计入已持有, 退货行仍计入
	private void ensureLimitThingQuota(List<DecorationActivityItemPO> existedItems, ActivityItemPO activityItemPO, long asid, long requestMilli) throws FLException {

		if (requestMilli <= 0 || requestMilli % 1000 != 0) {
			throw new FLException(140126, "限量物品申领件数须为正整数");
		}

		long heldMilli = 0;

		for (DecorationActivityItemPO existed : existedItems) {
			if (existed.getType() == DecorationActivityItemPO.TYPE_LIMIT_THING_ACTIVITY_ITEM && existed.getAsid() == asid && existed.getState() != DecorationActivityItemPO.STATUS_UNVALID_INT) {
				heldMilli += existed.getNum();
			}
		}

		int orderLimit = activityItemPO == null || activityItemPO.getOrderLimit() < 1 ? 1 : activityItemPO.getOrderLimit();

		if (heldMilli + requestMilli > orderLimit * 1000L) {
			throw new FLException(140127, String.format("超出每单领取上限(上限%d件,已领%d件)", orderLimit, heldMilli / 1000));
		}

		AwardStockPO limitStockPO = awardStockDao.get(asid);

		if (limitStockPO == null || limitStockPO.getNum() < requestMilli) {
			throw new FLException(140123, "奖品数量不足");
		}
	}

	// 限量奖品(30/31)有效期守卫: 活动须存在(140116); 物品有效期优先, 逐边界空则回退活动窗, 均空=不设限, 窗外拒绝(140121)
	private void ensureLimitItemInWindow(ActivityPO activityPO, ActivityItemPO activityItemPO) throws FLException {

		if (activityPO == null) {
			throw new FLException(140116, "阶梯活动不在参与有效期");
		}

		Date now = DateUtil.getDateToTimestamp(new Date());

		Date start = activityItemPO != null && activityItemPO.getStartTime() != null ? activityItemPO.getStartTime() : activityPO.getStartTime();
		Date end = activityItemPO != null && activityItemPO.getEndTime() != null ? activityItemPO.getEndTime() : activityPO.getEndTime();

		if ((start != null && now.before(start)) || (end != null && now.after(end))) {
			throw new FLException(140121, "活动奖品不在有效期内,不可发放");
		}
	}

}

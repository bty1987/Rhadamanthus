/**
 * @File Name		: DecorationActivityItemServiceImpl.java
 * @Package   	: com.fanglin.decoration.service.impl
 * @Version		: 1.0
 * @Date			: 2015-11-4
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.decoration.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.common.dao.ServiceRecordDao;
import com.fanglin.common.po.ServiceRecordPO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.SensitiveDataHelper;
import com.fanglin.core.vo.Filter;
import com.fanglin.customer.dao.CustomerChanceDao;
import com.fanglin.customer.po.CustomerChancePO;
import com.fanglin.customer.service.DecorationService;
import com.fanglin.decoration.dao.DecorationActivityItemDao;
import com.fanglin.decoration.dao.DecorationActivityRecordDao;
import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.po.DecorationActivityItemPO;
import com.fanglin.decoration.po.DecorationActivityRecordPO;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.decoration.service.DecorationActivityCostService;
import com.fanglin.decoration.service.DecorationActivityItemService;
import com.fanglin.decoration.vo.ActivityCostVO;
import com.fanglin.decoration.vo.DecorationActivityItemVO;
import com.fanglin.decoration.vo.DecorationVO;
import com.fanglin.information.dao.ActivityDao;
import com.fanglin.information.dao.ActivityItemDao;
import com.fanglin.information.dao.ActivityRuleDao;
import com.fanglin.information.dao.AwardRecordDao;
import com.fanglin.information.dao.AwardStockDao;
import com.fanglin.information.po.ActivityItemPO;
import com.fanglin.information.po.ActivityPO;
import com.fanglin.information.po.ActivityRulePO;
import com.fanglin.information.po.AwardRecordPO;
import com.fanglin.information.po.AwardStockPO;
import com.fanglin.information.po.MessageCueuingPO;
import com.fanglin.payment.dao.OalesPaymentDao;
import com.fanglin.payment.dao.PaymentDao;
import com.fanglin.payment.po.PaymentPO;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.personel.vo.UserBaseVO;
import com.fanglin.utils.Arith;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.Paging;
import com.fanglin.wechat.service.WeChatAppService;
import com.fanglin.wechat.vo.WeChatPhoneInfoVO;

@Service("decorationActivityItemService")
@Transactional(readOnly = true)
public class DecorationActivityItemServiceImpl implements DecorationActivityItemService {

	private static final Logger log = LoggerFactory.getLogger(DecorationActivityItemServiceImpl.class);

	@Autowired
	private CustomerChanceDao customerChanceDao;

	@Autowired
	private DecorationActivityItemDao decorationActivityItemDao;

	@Autowired
	private DecorationActivityRecordDao decorationActivityRecordDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private DecorationDao decorationDao;

	@Autowired
	private AwardRecordDao awardRecordDao;

	@Autowired
	private AwardStockDao awardStockDao;

	@Autowired
	private ServiceRecordDao serviceRecordDao;

	@Autowired
	private DecorationService decorationService;

	@Autowired
	private WeChatAppService weChatAppService;

	@Autowired
	private com.fanglin.information.dao.MessageQueuingDao messageQueuingDao;

	@Autowired
	private ActivityItemDao activityItemDao;

	@Autowired
	private DecorationActivityCostService decorationActivityCostService;

	@Autowired
	private ActivityDao activityDao;

	@Autowired
	private ActivityRuleDao activityRuleDao;

	@Autowired
	private PaymentDao paymentDao;

	@Autowired
	private OalesPaymentDao oalesPaymentDao;

	@Override
	public List<DecorationActivityItemVO> queryDecorationActivityItemByOrderId(DecorationVO decorationVO) {

		List<DecorationActivityItemPO> decorationActivityItemPOs = decorationActivityItemDao.queryDecorationActivityItemByOrderId(decorationVO.getOrderId());
		List<DecorationActivityItemVO> decorationActivityItemVOs = new ArrayList<DecorationActivityItemVO>();

		for (DecorationActivityItemPO decorationActivityItemPO : decorationActivityItemPOs) {

			DecorationActivityItemVO decorationActivityItemVO = new DecorationActivityItemVO();

			BeanUtil.copyProperties(decorationActivityItemPO, decorationActivityItemVO, Arrays.asList("creater", "receiver", "refunder"));

			decorationActivityItemVO.setReceiver(new UserBaseVO());
			BeanUtil.copyProperties(decorationActivityItemPO.getReceiver(), decorationActivityItemVO.getReceiver(), Arrays.asList("dept", "duty"));

			// 创建信息(创建人名): 前端展示用, 不透传UserPO代理
			decorationActivityItemVO.setCreaterName(decorationActivityItemPO.getCreater() == null ? "" : decorationActivityItemPO.getCreater().getUserName());

			decorationActivityItemVOs.add(decorationActivityItemVO);
		}

		return decorationActivityItemVOs;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException {

		// 额度类物品识别: aiid 优先(新前端必传), 兼容存量前端按 asid 反查; 反查不到配置视为非额度类走原逻辑
		ActivityItemPO activityItemPO = null;

		if (decorationActivityItemVO.getAiid() != null) {
			activityItemPO = activityItemDao.get(decorationActivityItemVO.getAiid());
		} else {
			List<ActivityItemPO> activityItemPOs = activityItemDao.queryActivityItemByAsid(decorationActivityItemVO.getAsid());
			activityItemPO = activityItemPOs != null && activityItemPOs.size() > 0 ? activityItemPOs.get(0) : null;
		}

		// 启用守卫: 禁用物品使用侧不可见不可用(选品已过滤, 此为直加/绕过调用兜底), 已发放记录不受影响
		if (activityItemPO != null && activityItemPO.getStatus() == ActivityItemPO.STATUS_DISABLE_INT) {
			throw new FLException(160066, "活动物品已禁用, 无法使用");
		}

		// 限量奖品(type=30限量券/31限量物品, 2026-12-01 拍板): 不允许直接添加(无预占/无直插生效), 统一走申领审批流程——
		// 提交审批(submitApprovalForDecorationActivity)校验活动窗+库存数量, 审批通过即扣减数量生效(30=已领可抵扣/31=初始走物品链)
		// 识别不只看 aiid/asid 首条配置: 前端传 type=30/31, 或该奖品(asid)任一配置为限量, 均拒(防 aiid 指向普通配置/asid 多配置取首条绕过 orderLimit)
		Short requestType = decorationActivityItemVO.getType();

		// 抽奖券不走通用添加: 缺券号与手动标记, 会被引擎当作超发回收
		if (requestType != null && requestType == DecorationActivityItemPO.TYPE_LOTTERY_ACTIVITY_ITEM) {
			throw new FLException(140130, "抽奖券请使用添加抽奖券功能");
		}

		if (isLimitItem(activityItemPO) || requestType != null && (requestType == DecorationActivityItemPO.TYPE_LIMIT_COUPON_ACTIVITY_ITEM || requestType == DecorationActivityItemPO.TYPE_LIMIT_THING_ACTIVITY_ITEM) || decorationActivityItemVO.getAsid() != null && queryLimitActivityItem(null, decorationActivityItemVO.getAsid(), decorationActivityItemVO.getAid()) != null) {
			throw new FLException(140125, "限量奖品请通过申领审批流程添加");
		}

		// 签约/决算装修单额度类奖品锁死(140111): 按配置 type 判定, 配置查不到视为非额度放行
		ensureDecorationActivityItemOperable(decorationActivityItemVO.getOrderId(), activityItemPO == null ? (short) 0 : activityItemPO.getType());

		int money = decorationActivityItemVO.getMoney() == null ? 0 : decorationActivityItemVO.getMoney();
		int num = decorationActivityItemVO.getNum() == null ? 0 : decorationActivityItemVO.getNum();

		// 额度类物品(type>=10)创建前调 fl-yy validate 校验资格(现算, 身份=装修单设计师), 非额度类返回 null 走原逻辑
		ActivityCostVO costSnapshot = decorationActivityCostService.queryActivityCost(decorationActivityItemVO.getOrderId(), activityItemPO, money, num);

		AwardStockPO awardStockPO = awardStockDao.get(decorationActivityItemVO.getAsid());

		if (awardStockPO == null) {
			throw new FLException(240075, "奖品不存在");
		}

		UserPO creater = userDao.queryUserByUserId(userId);

		DecorationActivityItemPO decorationActivityItemPO = new DecorationActivityItemPO();

		BeanUtil.copyProperties(decorationActivityItemVO, decorationActivityItemPO, Arrays.asList("creater", "receiver", "refunder"));

		decorationActivityItemPO.setAid(decorationActivityItemVO.getAid());
		decorationActivityItemPO.setState(DecorationActivityItemPO.STATUS_INIT_INT);
		decorationActivityItemPO.setAsid(awardStockPO.getAsId());
		decorationActivityItemPO.setIsPrefor(DecorationActivityItemPO.ISPREFOR_UNCAL_INT);
		decorationActivityItemPO.setIsStock(awardStockPO.getIsStock());
		decorationActivityItemPO.setIsPayment(DecorationActivityItemPO.ISPAYMENT_UNCAL_INT);

		// 额度类 type 服务端按配置覆盖(不信前端); 券族口径: 10额度券随券族计入 couponCut 金额, 11/12(额度-物品/红包)不进 couponCut/thingCut 金额口径
		if (decorationActivityCostService.isCostItem(activityItemPO)) {
			decorationActivityItemPO.setType(activityItemPO.getType());
		}

		// 关联活动物品配置: 前端传的 aiid 须与本活动/本奖品一致, 不一致或未传则服务端匹配
		decorationActivityItemPO.setAiid(queryAiidForDecorationActivityItem(decorationActivityItemVO.getAiid(), decorationActivityItemPO.getAid(), decorationActivityItemPO.getAsid(), decorationActivityItemPO.getType(), decorationActivityItemPO.getActivityItemName()));

		if (costSnapshot != null) {
			decorationActivityItemPO.setContent(costSnapshot.getSummary());
		}

		decorationActivityItemPO.setCreater(creater);
		decorationActivityItemPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));

		decorationActivityItemDao.save(decorationActivityItemPO);

		BeanUtil.copyProperties(decorationActivityItemPO, decorationActivityItemVO, Arrays.asList("creater", "receiver", "refunder"));

		DecorationActivityRecordPO decorationActivityRecordPO = new DecorationActivityRecordPO().init(decorationActivityItemPO.getAid(), decorationActivityItemPO, DecorationActivityItemPO.STATUS_INIT_INT, creater, "");

		decorationActivityRecordDao.save(decorationActivityRecordPO);

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(decorationActivityItemVO.getOrderId());

		// 校验结果缓存档(只写档: 不展示/不参与校验/系统逻辑不读)
		if (costSnapshot != null) {
			decorationActivityCostService.addActivityCost(decorationActivityItemVO.getOrderId(), decorationActivityItemPO.getDaiId(), money, num, costSnapshot, decorationPO == null ? null : Integer.valueOf(decorationPO.getCompany()));
		}

		// 添加类操作同步 messagecueuing: args=orderId/daiId/designerId(装修单设计师, 空则缺省)
		messageQueuingDao.save(new MessageCueuingPO().init(decorationActivityItemVO.getOrderId(), "addDecorationActivityItem", "{\"orderId\":\"" + decorationActivityItemVO.getOrderId() + "\",\"daiId\":\"" + decorationActivityItemPO.getDaiId() + "\"" + (decorationPO != null && decorationPO.getDesigner() != null ? ",\"designerId\":\"" + decorationPO.getDesigner().getUserId() + "\"" : "") + "}"));

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int receiveDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException {

		DecorationActivityItemPO decorationActivityItemPO = decorationActivityItemDao.get(decorationActivityItemVO.getDaiId());

		if (decorationActivityItemPO == null) {
			throw new FLException(140101, "装修活动物品不存在");
		}

		// 签约/决算装修单额度类奖品锁死(140111)
		ensureDecorationActivityItemOperable(decorationActivityItemPO.getOrderId(), decorationActivityItemPO.getType());

		if (decorationActivityItemPO.getState() != DecorationActivityItemPO.STATUS_INIT_INT) {
			throw new FLException(140102, "装修活动奖品不可操作");
		}

		UserPO operater = userDao.queryUserByUserId(userId);

		decorationActivityItemPO.setState(DecorationActivityItemPO.STATUS_RECEIVE_INT);

		decorationActivityItemPO.setReceiver(operater);
		decorationActivityItemPO.setReceiveTime(DateUtil.getDateToTimestamp(new Date()));

		decorationActivityItemPO.setContent(decorationActivityItemVO.getContent());

		decorationActivityItemDao.update(decorationActivityItemPO);

		AwardStockPO awardStockPO = awardStockDao.get(decorationActivityItemPO.getAsid());

		if (decorationActivityItemPO.getIsStock() == DecorationActivityItemPO.ISSTOCK_CAL_INT) {

			int num = Arith.sub(awardStockPO.getNum(), decorationActivityItemPO.getNum());

			if (num < 0) {
				throw new FLException(160038, "库存不足");
			}

			awardStockPO.setNum(num);

			awardStockDao.update(awardStockPO);
		}

		AwardRecordPO awardRecordPO = new AwardRecordPO().init(awardStockPO, operater, decorationActivityItemPO.getOrderId(), AwardRecordPO.TYPE_XG_INT, AwardRecordPO.SUBTYPE_RECEIVE_INT, AwardRecordPO.ONETYPE_DECORATION_INT, decorationActivityItemPO.getIsStock(), decorationActivityItemPO.getMoney(), decorationActivityItemPO.getNum(), decorationActivityItemVO.getContent());

		awardRecordDao.save(awardRecordPO);

		DecorationActivityRecordPO decorationActivityRecordPO = new DecorationActivityRecordPO().init(decorationActivityItemPO.getAid(), decorationActivityItemPO, DecorationActivityItemPO.STATUS_RECEIVE_INT, operater, decorationActivityItemVO.getContent());

		decorationActivityRecordDao.save(decorationActivityRecordPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int abateDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException {

		DecorationActivityItemPO decorationActivityItemPO = decorationActivityItemDao.get(decorationActivityItemVO.getDaiId());

		if (decorationActivityItemPO == null) {
			throw new FLException(140101, "装修活动物品不存在");
		}

		if (decorationActivityItemPO.getState() != DecorationActivityItemPO.STATUS_INIT_INT) {
			throw new FLException(140102, "装修活动奖品不可操作");
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(decorationActivityItemPO.getOrderId());

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		List<Short> statuses = Arrays.asList(DecorationPO.STATUS_INIT_INT, DecorationPO.STATUS_DEPOSIT_INT, DecorationPO.STATUS_PROSIGN_INT, DecorationPO.STATUS_RESIGNED_INT);

		// 手动添加的抽奖券不涉及金额, 签约后也可失效(引擎不回收, 加错只能人工撤)
		boolean manualLottery = decorationActivityItemPO.getType() == DecorationActivityItemPO.TYPE_LOTTERY_ACTIVITY_ITEM && DecorationActivityItemPO.UNIQUEID_LOTTERY_MANUAL_STR.equals(decorationActivityItemPO.getUniqueId());

		if (!manualLottery && !statuses.contains(decorationPO.getStatus())) {
			throw new FLException(140096, "装修单已签约");
		}

		UserPO operater = userDao.queryUserByUserId(userId);

		decorationActivityItemPO.setReceiver(operater);
		decorationActivityItemPO.setReceiveTime(DateUtil.getDateToTimestamp(new Date()));
		decorationActivityItemPO.setContent(decorationActivityItemVO.getContent());
		decorationActivityItemPO.setState(DecorationActivityItemPO.STATUS_UNVALID_INT);

		decorationActivityItemDao.update(decorationActivityItemPO);
		decorationActivityItemDao.flush();

		if (!manualLottery) {
			subDecorationForCut(decorationPO, decorationActivityItemPO);
		}

		DecorationActivityRecordPO decorationActivityRecordPO = new DecorationActivityRecordPO().init(decorationActivityItemPO.getAid(), decorationActivityItemPO, DecorationActivityItemPO.STATUS_UNVALID_INT, operater, decorationActivityItemVO.getContent());

		decorationActivityRecordDao.save(decorationActivityRecordPO);

		// 删除类(作废)操作同步 messagecueuing: args=orderId/daiId/designerId
		messageQueuingDao.save(new MessageCueuingPO().init(decorationActivityItemPO.getOrderId(), "abateDecorationActivityItem", "{\"orderId\":\"" + decorationActivityItemPO.getOrderId() + "\",\"daiId\":\"" + decorationActivityItemPO.getDaiId() + "\"" + (decorationPO.getDesigner() != null ? ",\"designerId\":\"" + decorationPO.getDesigner().getUserId() + "\"" : "") + "}"));

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deliveDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException {

		DecorationActivityItemPO decorationActivityItemPO = decorationActivityItemDao.get(decorationActivityItemVO.getDaiId());

		if (decorationActivityItemPO == null) {
			throw new FLException(140101, "装修活动物品不存在");
		}

		// 签约/决算装修单额度类奖品锁死(140111)
		ensureDecorationActivityItemOperable(decorationActivityItemPO.getOrderId(), decorationActivityItemPO.getType());

		if (decorationActivityItemPO.getState() != DecorationActivityItemPO.STATUS_INIT_INT) {
			throw new FLException(140102, "装修活动奖品不可操作");
		}

		UserPO operater = userDao.queryUserByUserId(userId);

		decorationActivityItemPO.setState(DecorationActivityItemPO.STATUS_DELIVERY_INT);

		decorationActivityItemPO.setReceiver(operater);
		decorationActivityItemPO.setReceiveTime(DateUtil.getDateToTimestamp(new Date()));

		decorationActivityItemPO.setContent(decorationActivityItemVO.getContent());

		decorationActivityItemDao.update(decorationActivityItemPO);

		AwardStockPO awardStockPO = awardStockDao.get(decorationActivityItemPO.getAsid());

		if (decorationActivityItemPO.getIsStock() == DecorationActivityItemPO.ISSTOCK_CAL_INT) {

			int num = Arith.sub(awardStockPO.getNum(), decorationActivityItemPO.getNum());

			if (num < 0) {
				throw new FLException(160038, "库存不足");
			}

			awardStockPO.setNum(num);

			awardStockDao.update(awardStockPO);
		}

		DecorationActivityRecordPO decorationActivityRecordPO = new DecorationActivityRecordPO().init(decorationActivityItemPO.getAid(), decorationActivityItemPO, DecorationActivityItemPO.STATUS_DELIVERY_INT, operater, decorationActivityItemVO.getContent());

		decorationActivityRecordDao.save(decorationActivityRecordPO);

		AwardRecordPO awardRecordPO = new AwardRecordPO().init(awardStockPO, operater, decorationActivityItemPO.getOrderId(), AwardRecordPO.TYPE_XG_INT, AwardRecordPO.SUBTYPE_DELIVERY_INT, AwardRecordPO.ONETYPE_DECORATION_INT, decorationActivityItemPO.getIsStock(), decorationActivityItemPO.getMoney(), decorationActivityItemPO.getNum(), decorationActivityItemVO.getContent());

		awardRecordDao.save(awardRecordPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int unrefundDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException {

		DecorationActivityItemPO decorationActivityItemPO = decorationActivityItemDao.get(decorationActivityItemVO.getDaiId());

		if (decorationActivityItemPO == null) {
			throw new FLException(140101, "装修活动物品不存在");
		}

		// 签约/决算装修单额度类奖品锁死(140111)
		ensureDecorationActivityItemOperable(decorationActivityItemPO.getOrderId(), decorationActivityItemPO.getType());

		if (decorationActivityItemPO.getState() != DecorationActivityItemPO.STATUS_RECEIVE_INT) {
			throw new FLException(140102, "装修活动奖品不可操作");
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(decorationActivityItemPO.getOrderId());

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		UserPO operater = userDao.queryUserByUserId(userId);

		decorationActivityItemPO.setState(DecorationActivityItemPO.STATUS_WAIT_INT);

		decorationActivityItemPO.setRefunder(operater);
		decorationActivityItemPO.setRefundTime(DateUtil.getDateToTimestamp(new Date()));

		decorationActivityItemDao.update(decorationActivityItemPO);
		decorationActivityItemDao.flush();

		DecorationActivityRecordPO decorationActivityRecordPO = new DecorationActivityRecordPO().init(decorationActivityItemPO.getAid(), decorationActivityItemPO, DecorationActivityItemPO.STATUS_WAIT_INT, operater, decorationActivityItemVO.getComment());

		decorationActivityRecordDao.save(decorationActivityRecordPO);

		subDecorationForCut(decorationPO, decorationActivityItemPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int refundDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException {

		DecorationActivityItemPO decorationActivityItemPO = decorationActivityItemDao.get(decorationActivityItemVO.getDaiId());

		if (decorationActivityItemPO == null) {
			throw new FLException(140101, "装修活动物品不存在");
		}

		// 签约/决算装修单额度类奖品锁死(140111)
		ensureDecorationActivityItemOperable(decorationActivityItemPO.getOrderId(), decorationActivityItemPO.getType());

		List<Short> status = Arrays.asList(new Short[] { DecorationActivityItemPO.STATUS_RECEIVE_INT, DecorationActivityItemPO.STATUS_DELIVERY_INT, DecorationActivityItemPO.STATUS_WAIT_INT });

		if (!status.contains(decorationActivityItemPO.getState())) {
			throw new FLException(140102, "装修活动奖品不可操作");
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(decorationActivityItemPO.getOrderId());

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		UserPO operater = userDao.queryUserByUserId(userId);

		decorationActivityItemPO.setState(DecorationActivityItemPO.STATUS_RETREAT_INT);

		decorationActivityItemPO.setRefunder(operater);
		decorationActivityItemPO.setRefundTime(DateUtil.getDateToTimestamp(new Date()));

		decorationActivityItemPO.setComment(decorationActivityItemVO.getComment());

		decorationActivityItemDao.update(decorationActivityItemPO);
		decorationActivityItemDao.flush();

		AwardStockPO awardStockPO = awardStockDao.get(decorationActivityItemPO.getAsid());

		if (decorationActivityItemPO.getIsStock() == DecorationActivityItemPO.ISSTOCK_CAL_INT) {

			int num = Arith.add(awardStockPO.getNum(), decorationActivityItemPO.getNum());

			awardStockPO.setNum(num);

			awardStockDao.update(awardStockPO);
		}

		DecorationActivityRecordPO decorationActivityRecordPO = new DecorationActivityRecordPO().init(decorationActivityItemPO.getAid(), decorationActivityItemPO, DecorationActivityItemPO.STATUS_RETREAT_INT, operater, decorationActivityItemVO.getComment());

		decorationActivityRecordDao.save(decorationActivityRecordPO);

		AwardRecordPO awardRecordPO = new AwardRecordPO().init(awardStockPO, operater, decorationActivityItemPO.getOrderId(), AwardRecordPO.TYPE_CG_INT, AwardRecordPO.SUBTYPE_REFUND_INT, AwardRecordPO.ONETYPE_DECORATION_INT, decorationActivityItemPO.getIsStock(), decorationActivityItemPO.getMoney(), decorationActivityItemPO.getNum(), decorationActivityItemVO.getComment());

		awardRecordDao.save(awardRecordPO);

		subDecorationForCut(decorationPO, decorationActivityItemPO);

		// 删除类(退款)操作同步 messagecueuing: args=orderId/daiId/designerId
		messageQueuingDao.save(new MessageCueuingPO().init(decorationActivityItemPO.getOrderId(), "refundDecorationActivityItem", "{\"orderId\":\"" + decorationActivityItemPO.getOrderId() + "\",\"daiId\":\"" + decorationActivityItemPO.getDaiId() + "\"" + (decorationPO.getDesigner() != null ? ",\"designerId\":\"" + decorationPO.getDesigner().getUserId() + "\"" : "") + "}"));

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int expendDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException {

		DecorationActivityItemPO decorationActivityItemPO = decorationActivityItemDao.get(decorationActivityItemVO.getDaiId());

		if (decorationActivityItemPO == null) {
			throw new FLException(140101, "装修活动物品不存在");
		}

		// 签约/决算装修单额度类奖品锁死(140111)
		ensureDecorationActivityItemOperable(decorationActivityItemPO.getOrderId(), decorationActivityItemPO.getType());

		List<Short> status = Arrays.asList(new Short[] { DecorationActivityItemPO.STATUS_RECEIVE_INT, DecorationActivityItemPO.STATUS_DELIVERY_INT, DecorationActivityItemPO.STATUS_DISCOUNT_INT });

		if (!status.contains(decorationActivityItemPO.getState())) {
			throw new FLException(140102, "装修活动奖品不可操作");
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(decorationActivityItemPO.getOrderId());

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		UserPO operater = userDao.queryUserByUserId(userId);

		decorationActivityItemPO.setState(DecorationActivityItemPO.STATUS_CONSUME_INT);

		decorationActivityItemPO.setRefunder(operater);
		decorationActivityItemPO.setRefundTime(DateUtil.getDateToTimestamp(new Date()));

		decorationActivityItemPO.setComment(decorationActivityItemVO.getComment());

		decorationActivityItemDao.update(decorationActivityItemPO);
		decorationActivityItemDao.flush();

		DecorationActivityRecordPO decorationActivityRecordPO = new DecorationActivityRecordPO().init(decorationActivityItemPO.getAid(), decorationActivityItemPO, DecorationActivityItemPO.STATUS_CONSUME_INT, operater, decorationActivityItemVO.getComment());

		decorationActivityRecordDao.save(decorationActivityRecordPO);

		subDecorationForCut(decorationPO, decorationActivityItemPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int discountDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException {

		DecorationActivityItemPO decorationActivityItemPO = decorationActivityItemDao.get(decorationActivityItemVO.getDaiId());

		if (decorationActivityItemPO == null) {
			throw new FLException(140101, "装修活动物品不存在");
		}

		// 签约/决算装修单额度类奖品锁死(140111)
		ensureDecorationActivityItemOperable(decorationActivityItemPO.getOrderId(), decorationActivityItemPO.getType());

		if (decorationActivityItemPO.getState() != DecorationActivityItemPO.STATUS_INIT_INT) {
			throw new FLException(140102, "装修活动奖品不可操作");
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(decorationActivityItemPO.getOrderId());

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		UserPO operater = userDao.queryUserByUserId(userId);

		decorationActivityItemPO.setState(DecorationActivityItemPO.STATUS_DISCOUNT_INT);

		decorationActivityItemPO.setReceiver(operater);
		decorationActivityItemPO.setReceiveTime(DateUtil.getDateToTimestamp(new Date()));

		decorationActivityItemPO.setContent(decorationActivityItemVO.getContent());

		decorationActivityItemDao.update(decorationActivityItemPO);
		decorationActivityItemDao.flush();

		DecorationActivityRecordPO decorationActivityRecordPO = new DecorationActivityRecordPO().init(decorationActivityItemPO.getAid(), decorationActivityItemPO, DecorationActivityItemPO.STATUS_DISCOUNT_INT, operater, decorationActivityItemVO.getContent());

		decorationActivityRecordDao.save(decorationActivityRecordPO);

		subDecorationForCut(decorationPO, decorationActivityItemPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int consumeDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException {

		DecorationActivityItemPO decorationActivityItemPO = decorationActivityItemDao.get(decorationActivityItemVO.getDaiId());

		if (decorationActivityItemPO == null) {
			throw new FLException(140101, "装修活动物品不存在");
		}

		// 签约/决算装修单额度类奖品锁死(140111)
		ensureDecorationActivityItemOperable(decorationActivityItemPO.getOrderId(), decorationActivityItemPO.getType());

		// 会员/线上物品(atttype=1)由积分商城同步产生, 初始即已领(STATUS_RECEIVE_INT); 装修/线下物品仅初始可核销
		if (decorationActivityItemPO.getAtttype() == DecorationActivityItemPO.ATTTYPE_ONLINE_INT) {
			if (decorationActivityItemPO.getState() != DecorationActivityItemPO.STATUS_INIT_INT && decorationActivityItemPO.getState() != DecorationActivityItemPO.STATUS_RECEIVE_INT) {
				throw new FLException(140102, "装修活动奖品不可操作");
			}
		} else if (decorationActivityItemPO.getState() != DecorationActivityItemPO.STATUS_INIT_INT) {
			throw new FLException(140102, "装修活动奖品不可操作");
		}

		// 校验有效期：如果已过有效期则不允许核销
		if (decorationActivityItemPO.getExpireTime() != null && decorationActivityItemPO.getExpireTime().before(new Date())) {
			throw new FLException(140058, "活动奖品已过期, 无法核销");
		}

		// 校验是否重复核销：同一装修单orderId下不允许重复核销
		if (decorationActivityItemDao.countDecorationActivityItem(decorationActivityItemPO.getOrderId(), null, Arrays.asList(DecorationActivityItemPO.STATUS_VERIFY_INT), null, null) > 0) {
			throw new FLException(140094, "当前装修单已核销过活动奖品, 不可重复核销");
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(decorationActivityItemPO.getOrderId());

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		UserPO operater = userDao.queryUserByUserId(userId);

		decorationActivityItemPO.setState(DecorationActivityItemPO.STATUS_VERIFY_INT);

		decorationActivityItemPO.setReceiver(operater);
		decorationActivityItemPO.setReceiveTime(DateUtil.getDateToTimestamp(new Date()));

		decorationActivityItemPO.setContent(decorationActivityItemVO.getContent());

		decorationActivityItemDao.update(decorationActivityItemPO);
		decorationActivityItemDao.flush();

		DecorationActivityRecordPO decorationActivityRecordPO = new DecorationActivityRecordPO().init(decorationActivityItemPO.getAid(), decorationActivityItemPO, DecorationActivityItemPO.STATUS_VERIFY_INT, operater, decorationActivityItemVO.getContent());

		decorationActivityRecordDao.save(decorationActivityRecordPO);

		subDecorationForCut(decorationPO, decorationActivityItemPO);

		// 生成消息队列数据
		messageQueuingDao.save(new MessageCueuingPO().init(decorationActivityItemPO.getOrderId(), "consumeDecorationActivityItem", "{\"orderId\":\"" + decorationActivityItemPO.getOrderId() + "\",\"daiId\":\"" + decorationActivityItemPO.getDaiId() + "\",\"status\":\"" + DecorationActivityItemPO.STATUS_VERIFY_INT + "\",\"userId\":\"" + userId + "\",\"event\":\"ACTIVITY_ITEM_VERIFIED\"" + (decorationPO.getBusitype() != null ? ",\"busiTypeName\":\"" + decorationPO.getBusitype().getName() + "\"" : "") + buildCcidArgs(decorationActivityItemPO.getOrderId()) + "}"));

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int amountDecorationActivityItem(DecorationVO decorationVO, String userId) throws FLException {

		String orderId = decorationVO.getOrderId();

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(orderId);

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		if (!Arrays.asList(DecorationPO.STATUS_SIGNED_INT, DecorationPO.STATUS_FINAL_INT).contains(decorationPO.getStatus())) {
			throw new FLException(140004, "装修单状态不可操作");
		}

		long couponCut = decorationActivityItemDao.amountDecorationActivityItem(orderId, DecorationActivityItemPO.TYPE_COUPON_INT, null, DecorationActivityItemPO.ISPAYMENT_CAL_INT);
		long thingCut = decorationActivityItemDao.amountDecorationActivityItem(orderId, DecorationActivityItemPO.TYPE_THING_INT, null, DecorationActivityItemPO.ISPAYMENT_CAL_INT);

		decorationPO.setCouponCut(couponCut);
		decorationPO.setThingCut(thingCut);
		decorationPO.setFactPrice(Arith.sub(decorationPO.getOrderTotalPrice(), couponCut));

		decorationDao.update(decorationPO);

		serviceRecordDao.save(new ServiceRecordPO().init(ServiceRecordPO.TYPE_CHANGE_DECORATION_INT, userId, orderId, String.format("统计装修活动项,装修单:%s", orderId)));

		return 0;
	}

	@Override
	public long pointDecorationActivityItem(DecorationVO decorationVO, String userId) throws FLException {

		String orderId = decorationVO.getOrderId();

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(orderId);

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		return decorationActivityItemDao.pointDecorationActivityItem(orderId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void sendDecorationActivityItem(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException {

		String orderId = decorationActivityItemVO.getOrderId();

		UserPO creater = userDao.queryUserByUserId(userId);

		log.info(String.format("pages/decoration/activityItem/activityItem?orderId=%s&daiIds=%s", orderId, decorationActivityItemVO.getContent()));

		decorationService.sendMessage(orderId, "装修单", "请您及时查收点确认礼品领取信息.", String.format("pages/decoration/activityItem/activityItem?orderId=%s&daiIds=%s", orderId, decorationActivityItemVO.getContent()), creater);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int affirmDecorationActivityItem(DecorationVO decorationVO, List<DecorationActivityItemVO> decorationActivityItems, String securityCode, String verifyCode, String phoneCode, String company) throws FLException {

		if (securityCode != null && verifyCode != null && !FormatUtil.checkVode(verifyCode, securityCode)) {
			throw new FLException(330012, "验证失败,请重新验证");
		}

		String orderId = decorationVO.getOrderId();

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(orderId);

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		if (decorationVO.getCustomer() == null) {
			throw new FLException(130002, "客户不存在");
		}

		WeChatPhoneInfoVO weChatPhoneInfoVO = null;

		if (phoneCode != null) {
			weChatPhoneInfoVO = weChatAppService.queryPhoneInfo(phoneCode, company);
		}

		if (weChatPhoneInfoVO != null && weChatPhoneInfoVO.getPhoneNumber() != null) {
			decorationVO.getCustomer().setPhone(weChatPhoneInfoVO.getPhoneNumber());
		}

		if (decorationVO.getCustomer().getPhone() != null && !SensitiveDataHelper.phoneEquals(decorationVO.getCustomer().getPhone(), decorationPO.getCustomer().getPhone())) {
			throw new FLException(130115, "客户电话不匹配");
		}

		com.fanglin.customer.vo.DecorationVO cusDecorationVO = new com.fanglin.customer.vo.DecorationVO();

		cusDecorationVO.setOrderId(orderId);
		cusDecorationVO.setUnionId(decorationVO.getCustomer().getNo());

		if (decorationVO.getCustomer().getNo() != null && decorationService.queryDecoration(cusDecorationVO).getOrderId() == null) {
			throw new FLException(330017, "装修单未绑定");
		}

		for (DecorationActivityItemVO decorationActivityItem : decorationActivityItems) {

			DecorationActivityItemPO decorationActivityItemPO = decorationActivityItemDao.get(decorationActivityItem.getDaiId());

			if (decorationActivityItemPO == null) continue;

			if (decorationActivityItemPO.getIsAffirm() == DecorationActivityItemPO.ISAFFIRM_INIT_INT && decorationActivityItemPO.getState() == DecorationActivityItemPO.STATUS_INIT_INT) {

				decorationActivityItemPO.setIsAffirm(DecorationActivityItemPO.ISAFFIRM_CONFIRMED_INT);
				decorationActivityItemPO.setAffirmTime(DateUtil.getDateToTimestamp(new Date()));
			}

			if (decorationActivityItemPO.getIsAffirm() == DecorationActivityItemPO.ISAFFIRM_CONFIRMED_INT && !Arrays.asList(DecorationActivityItemPO.STATUS_INIT_INT, DecorationActivityItemPO.STATUS_RETREAT_INT, DecorationActivityItemPO.STATUS_CONSUME_INT).contains(decorationActivityItemPO.getState())) {

				decorationActivityItemPO.setIsAffirm(DecorationActivityItemPO.ISAFFIRM_CHECKED_INT);
				decorationActivityItemPO.setCheckTime(DateUtil.getDateToTimestamp(new Date()));
			}

			decorationActivityItemDao.update(decorationActivityItemPO);
		}

		return 0;
	}

	// 签约/决算装修单额度类奖品锁死守卫(140111): 额度类 type∈{10,11,12} 且装修单状态∈{签约3, 决算7, 签约可终止33} 时拒绝操作
	private void ensureDecorationActivityItemOperable(String orderId, short type) throws FLException {

		if (type < DecorationActivityItemPO.TYPE_COST_COUPON_INT || type > DecorationActivityItemPO.TYPE_COST_REDPACKAGE_INT) {
			return;
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(orderId);

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		List<Short> statuses = Arrays.asList(DecorationPO.STATUS_SIGNED_INT, DecorationPO.STATUS_FINAL_INT, DecorationPO.STATUS_SIGNEDTERMINABLE_INT);

		if (statuses.contains(decorationPO.getStatus())) {
			throw new FLException(140111, "装修单已签约或决算,活动奖品不可操作");
		}
	}

	private void subDecorationForCut(DecorationPO decorationPO, DecorationActivityItemPO decorationActivityItemPO) {

		long couponCut = decorationActivityItemDao.amountDecorationActivityItem(decorationPO.getOrderId(), DecorationActivityItemPO.TYPE_COUPON_INT, null, DecorationActivityItemPO.ISPAYMENT_CAL_INT);
		long thingCut = decorationActivityItemDao.amountDecorationActivityItem(decorationPO.getOrderId(), DecorationActivityItemPO.TYPE_THING_INT, null, DecorationActivityItemPO.ISPAYMENT_CAL_INT);

		decorationPO.setCouponCut(couponCut);
		decorationPO.setThingCut(thingCut);
		decorationPO.setFactPrice(Arith.sub(decorationPO.getOrderTotalPrice(), couponCut));

		decorationDao.update(decorationPO);
	}

	private String buildCcidArgs(String orderId) {

		if (orderId == null) return "";

		CustomerChancePO customerChancePO = customerChanceDao.queryCustomerChance(orderId);

		return customerChancePO != null ? ",\"ccid\":" + customerChancePO.getCcid() : "";
	}

	// ==================== 抽奖券发放(收款/提现链插桩驱动 + 补发入口) ====================

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int issueDecorationActivityItemByOrderId(String orderId, String userId) throws FLException {

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(orderId);

		if (decorationPO == null) return 0;

		// 定位公司当前有效窗口内的抽奖活动(type=抽奖券, 窗口条件在DAO)
		ActivityPO activityPO = activityDao.queryActivityForLottery(decorationPO.getCompany(), DateUtil.getDateToTimestamp(new Date()));

		if (activityPO == null) return 0;

		List<ActivityRulePO> rules = activityRuleDao.queryActivityRuleForEnabled(activityPO.getAid());

		if (rules.isEmpty()) return 0;

		// 签单类型分档(atttype): 规则行 atttype=NULL 通用 / =值 仅该decoration.type的单适用;
		// 专用行命中则同 ruleType 的通用行让位(类型精确优先+通用兜底家法); 未命中专用且无通用行 → 该档该单不计
		short decorationType = decorationPO.getType();

		Set<Short> specialRuleTypes = new HashSet<Short>();

		for (ActivityRulePO rule : rules) {
			if (rule.getAtttype() != null && rule.getAtttype().shortValue() == decorationType) {
				specialRuleTypes.add(rule.getRuleType());
			}
		}

		List<ActivityRulePO> appliedRules = new ArrayList<ActivityRulePO>();

		for (ActivityRulePO rule : rules) {
			if (rule.getAtttype() == null) {
				if (!specialRuleTypes.contains(rule.getRuleType())) appliedRules.add(rule);
			} else if (rule.getAtttype().shortValue() == decorationType) {
				appliedRules.add(rule);
			}
		}

		// 该单无适用规则行: 不发券也不回收, 已发券保留(避免误停规则收回客户的券); 同时防空奖品集合拼出 asid in () 致收款/签约链回滚
		if (appliedRules.isEmpty()) return 0;

		// 场外款并入闸门: 仅活动配置了场外规则行(ruleType=4 纯标记行, 有此行的公司才计算场外, 门槛/基数与主材预存共用, 43号SQL)才并入场外款
		boolean oalesEnabled = false;

		for (ActivityRulePO gateRule : appliedRules) {
			if (gateRule.getRuleType() == ActivityRulePO.RULETYPE_OALES_MERGE_INT) {
				oalesEnabled = true;
				break;
			}
		}

		// 预存主材净额 = 活动窗口内收款(type=1) − 提现(type=0), 仅有效流水(DAO sum);
		// 外销款(2026-12-23 口径二改: 主材与外销分开计算, 外销独立参与每满/阶梯, 不与主材净额合并——
		// 原合并净额口径在"窗口内提现转外销"场景被提现扣减精确抵消致漏发, 2607100263实证: 提现-58500元与外销+58500元合并归零致0张;
		// 有窗口内收款记录的外销单, 按sales.oales.total应收总额计入, 非实收referMoney, 仅有效流水(DAO sum);
		// 无场外标记行(ruleType=4)的公司 oalesNet 恒 0, 连外销款查询都不发生)
		long oalesNet = oalesEnabled ? oalesPaymentDao.amountOalesPaymentForLottery(orderId, activityPO.getStartTime(), activityPO.getEndTime()) : 0;

		long net = paymentDao.amountPayment(orderId, PaymentPO.PAYMENT_PAYMENTTYPE_MATERIAL_INT, activityPO.getStartTime(), activityPO.getEndTime());

		// 签约判定: 合同签约时间落在活动窗口内(重签单 contractTime 为原签约时间, 同样命中);
		// 预签适配(2026-12-01): 预签时间(precontractTime, presignDecorationContract 写入)落窗同样视同签约触发——
		// 预签即发签约赠, 后续正式签约再触发时 entitlement 不变, 差额机制(应得−已发)天然不重复发;
		// 退单排除: 合同终止(6)/废单(5)/重签(4, 合同作废待重签)视同未签约 → 已发签约赠随应得数下降被自动回收;
		// 重签完成后重新签约回到状态3且contractTime刷新在窗口内 → 再次触发时签约赠重新补发
		boolean retired = Arrays.asList(DecorationPO.STATUS_TERMINATION_INT, DecorationPO.STATUS_WASTE_INT, DecorationPO.STATUS_RESIGNED_INT).contains(decorationPO.getStatus());

		boolean contractInWindow = decorationPO.getContractTime() != null && (activityPO.getStartTime() == null || !decorationPO.getContractTime().before(activityPO.getStartTime())) && (activityPO.getEndTime() == null || !decorationPO.getContractTime().after(activityPO.getEndTime()));

		boolean precontractInWindow = decorationPO.getPrecontractTime() != null && (activityPO.getStartTime() == null || !decorationPO.getPrecontractTime().before(activityPO.getStartTime())) && (activityPO.getEndTime() == null || !decorationPO.getPrecontractTime().after(activityPO.getEndTime()));

		boolean signed = !retired && (contractInWindow || precontractInWindow);

		// 应得券数 = Σ规则行: 1=签约赠 2=预存每满(可封顶) 3=预存阶梯; 顺手收集发放说明段
		Set<Long> asids = new HashSet<Long>();

		List<String> ruleSegments = new ArrayList<String>();

		int entitlement = 0;

		// 现存有效的规则段(回收时反向匹配: 券行content不含任何现存段=该券的发放依据已消失, 优先回收)
		Set<String> activeSegments = new HashSet<String>();

		for (ActivityRulePO rule : appliedRules) {
			asids.add(rule.getAsid());
			if (rule.getRuleType() == ActivityRulePO.RULETYPE_SIGN_INT) {
				if (signed) {
					entitlement += rule.getTickets();
					ruleSegments.add("签约赠" + rule.getTickets() + "张");
					activeSegments.add("签约赠" + rule.getTickets() + "张");
				}
			} else if (rule.getRuleType() == ActivityRulePO.RULETYPE_EVERY_INT) {
				if (rule.getPerAmount() != null && rule.getPerAmount() > 0 && net >= rule.getPerAmount()) {
					long count = (net / rule.getPerAmount()) * rule.getTickets();
					if (rule.getMaxTickets() > 0 && count > rule.getMaxTickets()) count = rule.getMaxTickets();
					entitlement += (int) count;
					String segment = "预存主材款每满" + (rule.getPerAmount() / 1000) + "元赠" + rule.getTickets() + "张";
					ruleSegments.add(segment);
					activeSegments.add(segment.replace("(封顶" + rule.getMaxTickets() + "张)", ""));
				}

				// 外销款独立计奖(2026-12-23 拍板: 主材与外销分开计算, 不合并净额——提现转外销场景不再互相抵消);
				// 门槛/张数/封顶沿用同一条每满规则行, 基数只取外销净额
				if (oalesEnabled && rule.getPerAmount() != null && rule.getPerAmount() > 0 && oalesNet >= rule.getPerAmount()) {
					long count = (oalesNet / rule.getPerAmount()) * rule.getTickets();
					if (rule.getMaxTickets() > 0 && count > rule.getMaxTickets()) count = rule.getMaxTickets();
					entitlement += (int) count;
					String segment = "活动外销款每满" + (rule.getPerAmount() / 1000) + "元赠" + rule.getTickets() + "张";
					ruleSegments.add(segment);
					activeSegments.add(segment.replace("(封顶" + rule.getMaxTickets() + "张)", ""));
				}
			} else if (rule.getRuleType() == ActivityRulePO.RULETYPE_LADDER_INT) {
				if (net >= rule.getThreshold()) {
					entitlement += rule.getTickets();
					String segment = "预存主材款满" + (rule.getThreshold() / 1000) + "元赠" + rule.getTickets() + "张";
					ruleSegments.add(segment);
					activeSegments.add(segment);
				}

				// 外销款独立计奖(同每满): 门槛取同规则行, 基数只取外销净额
				if (oalesEnabled && oalesNet >= rule.getThreshold()) {
					entitlement += rule.getTickets();
					String segment = "活动外销款满" + (rule.getThreshold() / 1000) + "元赠" + rule.getTickets() + "张";
					ruleSegments.add(segment);
					activeSegments.add(segment);
				}
			}
		}

		// 已发有效券数(count): 排除失效/退货; 抽奖(11)/已领(10)等非初始态天然不在补发对齐范围
		int diff = entitlement - decorationActivityItemDao.countDecorationActivityItemForLottery(orderId, new ArrayList<Long>(asids));

		if (diff == 0) return 0;

		UserPO creater = userDao.queryUserByUserId(userId);

		if (diff > 0) {
			// 补发: 券行 state=初始, no=LT+8位流水, 记轨迹; 优先每满/阶梯行奖品
			// 🔴String.join 系 Java 8 API(1.7 JVM 报 NoSuchMethodError, 同EsignClient签名串先例), 改 StringBuilder 逐段拼接(拼接结果一致)
			StringBuilder issueContentBuilder = new StringBuilder(activityPO.getName()).append("：");

			for (int i = 0; i < ruleSegments.size(); i++) {
				if (i > 0) issueContentBuilder.append("；");
				issueContentBuilder.append(ruleSegments.get(i));
			}

			// 尾部摘要(非回收锚, 规则段措辞才是): 主材与外销分开读数, 便于事后对账
			issueContentBuilder.append("；活动期内主材预存净额").append(net / 1000).append("元");

			if (oalesEnabled && oalesNet != 0) {
				issueContentBuilder.append("；活动外销款").append(oalesNet / 1000).append("元");
			}

			String issueContent = issueContentBuilder.toString();

			AwardStockPO awardStockPO = queryAwardStockForLottery(appliedRules);

			Long aiid = queryAiidForDecorationActivityItem(null, activityPO.getAid(), awardStockPO.getAsId(), DecorationActivityItemPO.TYPE_LOTTERY_ACTIVITY_ITEM, awardStockPO.getName());

			for (int i = 0; i < diff; i++) {
				saveDecorationActivityItemForLottery(activityPO, awardStockPO, aiid, orderId, issueContent, null, creater, "抽奖券自动发放");
			}
		} else {
			// 回收: 退"发放依据已消失"的券——券行content与现存规则段比对, 不含任何现存段(如签约赠因退单消失/某档每满因提现跌破)的优先收;
			// 同组内 daiId 逆序(后发的先收); 候选=state初始(0), 抽奖(11)/已领(10)等非初始态天然不在候选, 已参与抽奖的券绝不回收
			List<DecorationActivityItemPO> candidates = decorationActivityItemDao.queryDecorationActivityItemForLottery(orderId, new ArrayList<Long>(asids));

			List<DecorationActivityItemPO> candidatesPool = new ArrayList<DecorationActivityItemPO>();

			List<DecorationActivityItemPO> orphanFirst = new ArrayList<DecorationActivityItemPO>();

			for (DecorationActivityItemPO decorationActivityItemPO : candidates) {
				String couponContent = decorationActivityItemPO.getContent() == null ? "" : decorationActivityItemPO.getContent();

				boolean active = false;

				for (String segment : activeSegments) {
					if (couponContent.contains(segment)) {
						active = true;
						break;
					}
				}

				if (!active) orphanFirst.add(decorationActivityItemPO);
				else candidatesPool.add(decorationActivityItemPO);
			}

			orphanFirst.addAll(candidatesPool); // 孤儿券(依据消失)在前, 仍有效依据的在后兜底

			int abated = 0;

			for (DecorationActivityItemPO decorationActivityItemPO : orphanFirst) {
				if (abated >= -diff) break;

				decorationActivityItemPO.setState(DecorationActivityItemPO.STATUS_UNVALID_INT);

				decorationActivityItemDao.update(decorationActivityItemPO);

				decorationActivityRecordDao.save(new DecorationActivityRecordPO().init(decorationActivityItemPO.getAid(), decorationActivityItemPO, DecorationActivityItemPO.STATUS_UNVALID_INT, creater, "抽奖券自动回收(应得数下降)"));

				abated++;
			}
		}

		return diff;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addDecorationActivityItemForLottery(DecorationActivityItemVO decorationActivityItemVO, String userId) throws FLException {

		Integer num = decorationActivityItemVO.getNum();
		String content = decorationActivityItemVO.getContent() == null ? "" : decorationActivityItemVO.getContent().trim();

		if (num == null || num < 1 || num > 10 || content.isEmpty()) {
			throw new FLException(140132, "抽奖券张数须为1-10的整数, 且须填写添加原因");
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(decorationActivityItemVO.getOrderId());

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		// 重签/废单/终止的装修单不可参与抽奖(与引擎退单口径一致)
		if (Arrays.asList(DecorationPO.STATUS_TERMINATION_INT, DecorationPO.STATUS_WASTE_INT, DecorationPO.STATUS_RESIGNED_INT).contains(decorationPO.getStatus())) {
			throw new FLException(140097, "装修单状态不可操作");
		}

		ActivityPO activityPO = activityDao.queryActivityForLottery(decorationPO.getCompany(), DateUtil.getDateToTimestamp(new Date()));

		List<ActivityRulePO> rules = activityPO == null ? null : activityRuleDao.queryActivityRuleForEnabled(activityPO.getAid());

		if (rules == null || rules.isEmpty()) {
			throw new FLException(140131, "当前没有有效期内的抽奖活动, 不可添加抽奖券");
		}

		AwardStockPO awardStockPO = queryAwardStockForLottery(rules);

		Long aiid = queryAiidForDecorationActivityItem(null, activityPO.getAid(), awardStockPO.getAsId(), DecorationActivityItemPO.TYPE_LOTTERY_ACTIVITY_ITEM, awardStockPO.getName());

		UserPO creater = userDao.queryUserByUserId(userId);

		for (int i = 0; i < num; i++) {
			saveDecorationActivityItemForLottery(activityPO, awardStockPO, aiid, decorationPO.getOrderId(), "手动添加：" + content, DecorationActivityItemPO.UNIQUEID_LOTTERY_MANUAL_STR, creater, "抽奖券手动添加：" + content);
		}

		return num;
	}

	// 抽奖券奖品: 优先每满/阶梯规则行指向的奖品, 没有则取首行
	private AwardStockPO queryAwardStockForLottery(List<ActivityRulePO> rules) throws FLException {

		ActivityRulePO rule = rules.get(0);

		for (ActivityRulePO r : rules) {
			if (r.getRuleType() != ActivityRulePO.RULETYPE_SIGN_INT) {
				rule = r;
				break;
			}
		}

		AwardStockPO awardStockPO = awardStockDao.get(rule.getAsid());

		if (awardStockPO == null) {
			throw new FLException(240075, "奖品不存在");
		}

		return awardStockPO;
	}

	// 生成一张抽奖券(初始态, no=LT+8位流水)并记轨迹, 自动发放与手动添加共用
	private void saveDecorationActivityItemForLottery(ActivityPO activityPO, AwardStockPO awardStockPO, Long aiid, String orderId, String content, String uniqueId, UserPO creater, String comment) {

		DecorationActivityItemPO decorationActivityItemPO = new DecorationActivityItemPO();

		decorationActivityItemPO.setAid(activityPO.getAid());
		decorationActivityItemPO.setAsid(awardStockPO.getAsId());
		decorationActivityItemPO.setAiid(aiid);
		decorationActivityItemPO.setOrderId(orderId);
		decorationActivityItemPO.setActivityName(activityPO.getName());
		decorationActivityItemPO.setActivityItemName(awardStockPO.getName());
		// 类型: 20=抽奖券(区别于0=活动券, 抽奖券不参与券/物品优惠合计; 引擎发放口径与count/recycle的type过滤三处一致)
		decorationActivityItemPO.setType(DecorationActivityItemPO.TYPE_LOTTERY_ACTIVITY_ITEM);
		decorationActivityItemPO.setState(DecorationActivityItemPO.STATUS_INIT_INT);
		// atttype=0(线下): 券行不参与线上物品签约自动核销链(banch 仅按 atttype=1 圈行), 避免签约时被误核销
		decorationActivityItemPO.setAtttype(DecorationActivityItemPO.ATTTYPE_OFFLINE_INT);
		decorationActivityItemPO.setNum(1);
		decorationActivityItemPO.setMoney(0);
		decorationActivityItemPO.setExpendPrice(0);
		decorationActivityItemPO.setDiscountPrice(0);
		decorationActivityItemPO.setIsPrefor(DecorationActivityItemPO.ISPREFOR_UNCAL_INT);
		decorationActivityItemPO.setIsStock(awardStockPO.getIsStock());
		decorationActivityItemPO.setIsPayment(DecorationActivityItemPO.ISPAYMENT_UNCAL_INT);
		decorationActivityItemPO.setCreater(creater);
		decorationActivityItemPO.setContent(content);
		decorationActivityItemPO.setUniqueId(uniqueId);
		decorationActivityItemPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));

		decorationActivityItemDao.save(decorationActivityItemPO);

		decorationActivityItemPO.setNo(String.format("LT%08d", decorationActivityItemPO.getDaiId()));

		decorationActivityItemDao.update(decorationActivityItemPO);

		decorationActivityRecordDao.save(new DecorationActivityRecordPO().init(activityPO.getAid(), decorationActivityItemPO, DecorationActivityItemPO.STATUS_INIT_INT, creater, comment));
	}

	@Override
	@Transactional(readOnly = true)
	public void pageDecorationActivityItem(Paging paging, List<Filter> filters) throws FLException {

		List<DecorationActivityItemPO> decorationActivityItemPOs = decorationActivityItemDao.pageDecorationActivityItem(paging, filters);

		List<DecorationActivityItemVO> decorationActivityItemVOs = new ArrayList<DecorationActivityItemVO>();

		for (DecorationActivityItemPO decorationActivityItemPO : decorationActivityItemPOs) {

			DecorationActivityItemVO decorationActivityItemVO = new DecorationActivityItemVO();

			BeanUtil.copyProperties(decorationActivityItemPO, decorationActivityItemVO, Arrays.asList("creater", "receiver", "refunder"));

			decorationActivityItemVOs.add(decorationActivityItemVO);
		}

		paging.setData(decorationActivityItemVOs);
	}

	@Override
	public List<DecorationActivityItemVO> queryDecorationActivityItemForScale(DecorationVO decorationVO) {

		List<DecorationActivityItemVO> decorationActivityItemVOs = new ArrayList<DecorationActivityItemVO>();

			// 限量券选券数据源: 本装修单 type=30/state=2 已领(收款抵扣用)
			for (DecorationActivityItemPO decorationActivityItemPO : decorationActivityItemDao.queryDecorationActivityItemByOrderId(decorationVO.getOrderId())) {

				if (decorationActivityItemPO.getType() != DecorationActivityItemPO.TYPE_LIMIT_COUPON_ACTIVITY_ITEM || decorationActivityItemPO.getState() != DecorationActivityItemPO.STATUS_RECEIVE_INT) {
				continue;
			}

			// 已过期券不进选券数据源(收款侧140122 fail-closed兜底)
			if (decorationActivityItemPO.getExpireTime() != null && decorationActivityItemPO.getExpireTime().before(DateUtil.getDateToTimestamp(new Date()))) {
				continue;
			}

			DecorationActivityItemVO decorationActivityItemVO = new DecorationActivityItemVO();

			BeanUtil.copyProperties(decorationActivityItemPO, decorationActivityItemVO, Arrays.asList("creater", "receiver", "refunder"));

			decorationActivityItemVOs.add(decorationActivityItemVO);
		}

		return decorationActivityItemVOs;
	}

	@Override
	public Long queryAiidForDecorationActivityItem(Long aiid, long aid, long asid, short type, String name) {

		// 无奖品(asid=0)不匹配, 防误关联到同样未挂奖品的配置
		if (asid <= 0) {
			return null;
		}

		List<ActivityItemPO> activityItemPOs = activityItemDao.queryActivityItemByAsid(asid);

		if (activityItemPOs == null) {
			return null;
		}

		Long matched = null;

		int best = -1;

		for (ActivityItemPO activityItemPO : activityItemPOs) {

			// 只关联本活动的配置, 不跨活动取
			if (activityItemPO.getAid() != aid) {
				continue;
			}

			if (aiid != null && aiid.longValue() == activityItemPO.getAiid()) {
				return aiid;
			}

			// 同活动同奖品存在多条配置时: 启用 > 类型一致 > 名称一致
			int score = (activityItemPO.getStatus() == ActivityItemPO.STATUS_ENABLE_INT ? 4 : 0) + (activityItemPO.getType() == type ? 2 : 0) + (activityItemPO.getName() != null && activityItemPO.getName().equals(name) ? 1 : 0);

			if (score > best) {
				best = score;
				matched = activityItemPO.getAiid();
			}
		}

		return matched;
	}

	@Override
	public ActivityItemPO queryLimitActivityItem(Long aiid, long asid, Long activityId) {

		if (aiid != null) {

			ActivityItemPO activityItemPO = activityItemDao.get(aiid);

			if (isLimitItem(activityItemPO)) {
				return activityItemPO;
			}
		}

		List<ActivityItemPO> activityItemPOs = activityItemDao.queryActivityItemByAsid(asid);

		if (activityItemPOs == null) {
			return null;
		}

		// 同范围内启用行优先, 仅有禁用行时才返回禁用行(由 ensureLimitQuota 拒绝), 防止其他活动的禁用配置误伤
		ActivityItemPO activityLimit = null;
		ActivityItemPO anyLimit = null;

		for (ActivityItemPO activityItemPO : activityItemPOs) {

			if (!isLimitItem(activityItemPO)) {
				continue;
			}

			if (activityId != null && activityItemPO.getAid() == activityId.longValue() && (activityLimit == null || activityLimit.getStatus() == ActivityItemPO.STATUS_DISABLE_INT)) {
				activityLimit = activityItemPO;
			}

			if (anyLimit == null || anyLimit.getStatus() == ActivityItemPO.STATUS_DISABLE_INT) {
				anyLimit = activityItemPO;
			}
		}

		return activityLimit != null ? activityLimit : anyLimit;
	}

	@Override
	public void ensureLimitQuota(String orderId, ActivityItemPO limitItem, long asid, long requestQty) throws FLException {

		if (!isLimitItem(limitItem)) {
			return;
		}

		// 禁用物品不可申领/发放(提交、审批通过、积分商城同步共用本守卫)
		if (limitItem.getStatus() == ActivityItemPO.STATUS_DISABLE_INT) {
			throw new FLException(160066, "活动物品已禁用, 无法使用");
		}

		// ① 有效期: 物品有效期优先, 逐边界空则回退活动窗, 均空=不设限
		ActivityPO activityPO = activityDao.get(limitItem.getAid());

		if (activityPO == null) {
			throw new FLException(140116, "阶梯活动不在参与有效期");
		}

		Date now = DateUtil.getDateToTimestamp(new Date());

		Date start = limitItem.getStartTime() != null ? limitItem.getStartTime() : activityPO.getStartTime();
		Date end = limitItem.getEndTime() != null ? limitItem.getEndTime() : activityPO.getEndTime();

		if ((start != null && now.before(start)) || (end != null && now.after(end))) {
			throw new FLException(140121, "活动奖品不在有效期内,不可发放");
		}

		// ② 件数
		if (requestQty <= 0) {
			throw new FLException(140126, "限量物品申领件数须为正整数");
		}

		// ③ 每单上限: 同单同奖品同类型非失效行
		boolean coupon = limitItem.getType() == ActivityItemPO.TYPE_LADDER_LOTTERY_INT;

		// 并发防超发(2026-12-11): 原按 Hibernate 普通查询统计, 可重复读下并发的审批通过/积分商城同步都读到已领 0 各自插行,
		// 致同单 type=31 多行超 orderLimit; 改为先锁装修单行把同单限量发放串行化, 再用加锁读统计最新已提交持有量
		// (锁持有至调用方事务结束, 覆盖其后的扣库存+插行)
		decorationActivityItemDao.lockDecorationForLimit(orderId);

		// 30 一行一张(行 num 沿券行惯例=1); 31 num 毫口径(1件=1000)
		long held = decorationActivityItemDao.countLimitHeld(orderId, limitItem.getType(), asid, coupon);

		int orderLimit = limitItem.getOrderLimit() < 1 ? 1 : limitItem.getOrderLimit();

		if (held + requestQty > orderLimit) {
			throw new FLException(140127, String.format("超出每单领取上限(上限%d%s,已领%d%s)", orderLimit, coupon ? "张" : "件", held, coupon ? "张" : "件"));
		}

		// ④ 库存(毫口径)
		AwardStockPO awardStockPO = awardStockDao.get(asid);

		if (awardStockPO == null || awardStockPO.getNum() < requestQty * 1000L) {
			throw new FLException(140123, "奖品数量不足");
		}
	}

	private static boolean isLimitItem(ActivityItemPO activityItemPO) {
		return activityItemPO != null && (activityItemPO.getType() == ActivityItemPO.TYPE_LADDER_LOTTERY_INT || activityItemPO.getType() == ActivityItemPO.TYPE_LIMIT_THING_INT);
	}

}

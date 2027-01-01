/**
 * @File Name		: ActivityRuleServiceImpl.java
 * @Package   	: com.fanglin.information.service.impl
 * @Version		: 1.0
 * @Date			: 2027-01-01
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 活动奖励规则 Service (一行一档位)
 */

package com.fanglin.information.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.information.dao.ActivityDao;
import com.fanglin.information.dao.ActivityRuleDao;
import com.fanglin.information.dao.AwardStockDao;
import com.fanglin.information.po.ActivityPO;
import com.fanglin.information.po.ActivityRulePO;
import com.fanglin.information.po.AwardStockPO;
import com.fanglin.information.service.ActivityRuleService;
import com.fanglin.information.vo.ActivityRuleVO;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.DateUtil;

@Service("activityRuleService")
@Transactional(readOnly = true)
public class ActivityRuleServiceImpl implements ActivityRuleService {

	@Autowired
	private ActivityRuleDao activityRuleDao;

	@Autowired
	private ActivityDao activityDao;

	@Autowired
	private AwardStockDao awardStockDao;

	@Override
	public List<ActivityRuleVO> queryActivityRuleByAid(ActivityRuleVO activityRuleVO) {

		List<ActivityRulePO> activityRulePOs = activityRuleDao.queryActivityRuleByAid(activityRuleVO.getAid());
		List<ActivityRuleVO> activityRuleVOs = new ArrayList<ActivityRuleVO>();

		for (ActivityRulePO activityRulePO : activityRulePOs) {

			ActivityRuleVO ruleVO = new ActivityRuleVO();

			BeanUtil.copyProperties(activityRulePO, ruleVO);

			// 奖品名称(展示用非映射字段)
			AwardStockPO awardStockPO = awardStockDao.get(activityRulePO.getAsid());

			if (awardStockPO != null) {
				ruleVO.setAwardStockName(awardStockPO.getName());
			}

			activityRuleVOs.add(ruleVO);
		}

		return activityRuleVOs;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void addActivityRule(ActivityRuleVO activityRuleVO) throws FLException {

		checkActivity(activityRuleVO.getAid());
		checkAsid(activityRuleVO.getAsid());
		checkRuleContent(activityRuleVO);

		ActivityRulePO activityRulePO = new ActivityRulePO();

		copyProperties(activityRuleVO, activityRulePO);

		activityRulePO.setAid(activityRuleVO.getAid());
		activityRulePO.setStatus(activityRuleVO.getStatus() == null ? ActivityRulePO.STATUS_ENABLED_INT : activityRuleVO.getStatus());
		activityRulePO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));

		activityRuleDao.save(activityRulePO);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateActivityRule(ActivityRuleVO activityRuleVO) throws FLException {

		ActivityRulePO activityRulePO = checkRule(activityRuleVO.getArId());

		checkAsid(activityRuleVO.getAsid());
		checkRuleContent(activityRuleVO);

		copyProperties(activityRuleVO, activityRulePO);

		activityRuleDao.update(activityRulePO);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteActivityRule(ActivityRuleVO activityRuleVO) throws FLException {

		activityRuleDao.deleteById(activityRuleVO.getArId());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void enableActivityRule(ActivityRuleVO activityRuleVO) throws FLException {

		ActivityRulePO activityRulePO = checkRule(activityRuleVO.getArId());

		activityRulePO.setStatus(ActivityRulePO.STATUS_ENABLED_INT);

		activityRuleDao.update(activityRulePO);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void disableActivityRule(ActivityRuleVO activityRuleVO) throws FLException {

		ActivityRulePO activityRulePO = checkRule(activityRuleVO.getArId());

		activityRulePO.setStatus(ActivityRulePO.STATUS_DISABLED_INT);

		activityRuleDao.update(activityRulePO);
	}

	// 活动存在性校验
	private void checkActivity(Long aid) throws FLException {

		if (aid == null || activityDao.get(aid) == null) {
			throw new FLException(160011, "活动信息不存在");
		}
	}

	// 奖品存在性校验(规则行 asid 指向 awardstock.asId, 引擎按此行发券)
	private void checkAsid(Long asid) throws FLException {

		if (asid == null || awardStockDao.get(asid) == null) {
			throw new FLException(240075, "奖品不存在");
		}
	}

	// 规则内容校验: 类型/状态取值, 计张规则须有张数, 每满/阶梯行须有大于0的金额(阶梯门槛为0会使净额0的单也发券)
	private void checkRuleContent(ActivityRuleVO activityRuleVO) throws FLException {

		Short ruleType = activityRuleVO.getRuleType();

		if (ruleType == null || ruleType < ActivityRulePO.RULETYPE_SIGN_INT || ruleType > ActivityRulePO.RULETYPE_OALES_MERGE_INT) {
			throw new FLException(160069, "活动规则内容错误: 规则类型不正确");
		}

		Short status = activityRuleVO.getStatus();

		if (status != null && status != ActivityRulePO.STATUS_ENABLED_INT && status != ActivityRulePO.STATUS_DISABLED_INT) {
			throw new FLException(160069, "活动规则内容错误: 启用状态不正确");
		}

		if (ruleType == ActivityRulePO.RULETYPE_EVERY_INT && (activityRuleVO.getPerAmount() == null || activityRuleVO.getPerAmount() <= 0)) {
			throw new FLException(160069, "活动规则内容错误: 每满金额须大于0");
		}

		if (ruleType == ActivityRulePO.RULETYPE_LADDER_INT && (activityRuleVO.getThreshold() == null || activityRuleVO.getThreshold() <= 0)) {
			throw new FLException(160069, "活动规则内容错误: 阶梯门槛须大于0");
		}

		// 场外款并入为纯标记行, 不计张
		if (ruleType != ActivityRulePO.RULETYPE_OALES_MERGE_INT && (activityRuleVO.getTickets() == null || activityRuleVO.getTickets() <= 0)) {
			throw new FLException(160069, "活动规则内容错误: 赠券张数须大于0");
		}

		if (activityRuleVO.getMaxTickets() != null && activityRuleVO.getMaxTickets() < 0) {
			throw new FLException(160069, "活动规则内容错误: 封顶张数不能小于0");
		}
	}

	// 规则行存在性校验
	private ActivityRulePO checkRule(Long arId) throws FLException {

		if (arId == null) {
			throw new FLException(160068, "活动规则不存在");
		}

		ActivityRulePO activityRulePO = activityRuleDao.get(arId);

		if (activityRulePO == null) {
			throw new FLException(160068, "活动规则不存在");
		}

		return activityRulePO;
	}

	// VO→PO 映射: 包装字段逐一判空回退, 防 null 拆箱(BeanUtil 对 null→primitive 不可靠)
	private void copyProperties(ActivityRuleVO activityRuleVO, ActivityRulePO activityRulePO) {

		BeanUtil.copyProperties(activityRuleVO, activityRulePO, Arrays.asList("arId", "aid", "createTime", "status", "ruleType", "threshold", "tickets", "maxTickets", "sort", "perAmount", "atttype"));

		// BeanUtil 跳过 null, 可空列须直接赋值: atttype=null 即通用, perAmount=null 即清空
		activityRulePO.setPerAmount(activityRuleVO.getPerAmount());
		activityRulePO.setAtttype(activityRuleVO.getAtttype());

		activityRulePO.setRuleType(activityRuleVO.getRuleType() == null ? 0 : activityRuleVO.getRuleType());
		activityRulePO.setThreshold(activityRuleVO.getThreshold() == null ? 0L : activityRuleVO.getThreshold());
		activityRulePO.setTickets(activityRuleVO.getTickets() == null ? 0 : activityRuleVO.getTickets());
		activityRulePO.setMaxTickets(activityRuleVO.getMaxTickets() == null ? 0 : activityRuleVO.getMaxTickets());
		activityRulePO.setSort(activityRuleVO.getSort() == null ? 0 : activityRuleVO.getSort());
	}

}

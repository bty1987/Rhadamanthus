/**
 * @File Name     : QuotationAssignUserRuleServiceImpl.java
 * @Package      : com.fanglin.quotation.service.impl
 * @Version       : 2.0
 * @Date          : 2026-04-21
 * @Copyright     : Copyright Creators 2026
 * @Author        : Claude AI
 * @Describing    : 预算员规则表 Service 实现类（人员维度）
 */

package com.fanglin.quotation.service.impl;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.personel.vo.UserBaseVO;
import com.fanglin.quotation.dao.QuotationAssignUserRuleDao;
import com.fanglin.quotation.dao.QuotationAssignUserRuleItemDao;
import com.fanglin.quotation.po.QuotationAssignUserRuleItemPO;
import com.fanglin.quotation.po.QuotationAssignUserRulePO;
import com.fanglin.quotation.service.QuotationAssignService;
import com.fanglin.quotation.service.QuotationAssignUserRuleItemService;
import com.fanglin.quotation.service.QuotationAssignUserRuleService;
import com.fanglin.quotation.vo.QuotationAssignRequestVO;
import com.fanglin.quotation.vo.QuotationAssignUserRuleItemVO;
import com.fanglin.quotation.vo.QuotationAssignUserRuleVO;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.Paging;

/**
 * 预算员规则表 Service 实现类
 * 
 * <p>
 * 核心变更：UserRule 按人员维度（每人一条），公司/部门/类型通过 UserRuleItem 管理 Item 相关操作委托给 QuotationAssignUserRuleItemService
 * </p>
 * 
 * @author Claude AI
 * @version 2.0
 */
@Service("quotationAssignUserRuleService")
@Transactional(readOnly = true)
public class QuotationAssignUserRuleServiceImpl implements QuotationAssignUserRuleService {

	@Autowired
	private QuotationAssignUserRuleDao quotationAssignUserRuleDao;

	@Autowired
	private QuotationAssignUserRuleItemDao quotationAssignUserRuleItemDao;

	@Autowired
	private QuotationAssignUserRuleItemService quotationAssignUserRuleItemService;

	@Autowired
	private com.fanglin.quotation.dao.QuotationAssignRequestDao quotationAssignRequestDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private QuotationAssignService quotationAssignService;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void pageQuotationAssignUserRule(Paging paging, List<Filter> filters, Integer company) throws FLException {

		updateQuotationAssignUserRuleForTask();

		List<QuotationAssignUserRulePO> rulePOs = quotationAssignUserRuleDao.pageQuotationAssignUserRule(paging, filters, company);
		List<QuotationAssignUserRuleVO> ruleVOs = new ArrayList<QuotationAssignUserRuleVO>();

		for (QuotationAssignUserRulePO po : rulePOs) {
			ruleVOs.add(po.ptv(new QuotationAssignUserRuleVO(new UserBaseVO())));
		}

		paging.setData(ruleVOs);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public QuotationAssignUserRuleVO queryQuotationAssignUserRuleById(QuotationAssignUserRuleVO quotationAssignUserRule) throws FLException {

		QuotationAssignUserRulePO rulePO = quotationAssignUserRuleDao.get(quotationAssignUserRule.getQaurid());

		if (rulePO == null) return null;

		QuotationAssignUserRuleVO vo = rulePO.ptv(new QuotationAssignUserRuleVO(new UserBaseVO()));
		QuotationAssignUserRuleItemVO quotationAssignUserRuleItemVO = new QuotationAssignUserRuleItemVO();
		quotationAssignUserRuleItemVO.setQaurid(rulePO.getQaurid());
		vo.setItems(quotationAssignUserRuleItemService.queryQuotationAssignUserRuleItem(quotationAssignUserRuleItemVO));

		return vo;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public List<QuotationAssignUserRuleVO> queryQuotationAssignUserRuleForAvailable(QuotationAssignRequestVO quotationAssignRequestVO, int company) throws FLException {

		Integer department = quotationAssignRequestVO != null && quotationAssignRequestVO.getDepartment() != null ? quotationAssignRequestVO.getDepartment().getDid() : null;
		Short decorationType = quotationAssignRequestVO != null ? quotationAssignRequestVO.getDecorationType() : null;

		List<QuotationAssignUserRuleItemPO> itemPOs = quotationAssignUserRuleItemDao.queryQuotationAssignUserRuleItemForAssign(company, department, decorationType);
		List<QuotationAssignUserRuleVO> ruleVOs = new ArrayList<QuotationAssignUserRuleVO>();

		for (QuotationAssignUserRuleItemPO itemPO : itemPOs) {
			ruleVOs.add(itemPO.getUserRule().ptv(new QuotationAssignUserRuleVO(new UserBaseVO())));
		}

		return ruleVOs;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addQuotationAssignUserRule(QuotationAssignUserRuleVO quotationAssignUserRuleVO) throws FLException {

		// 空值检查
		if (quotationAssignUserRuleVO.getUser() == null) {
			throw new FLException(200176, "请选择预算员");
		}

		String userId = quotationAssignUserRuleVO.getUser().getUserId();

		// 校验：用户唯一性（新模型下每人只有一条 UserRule）
		QuotationAssignUserRulePO existRule = quotationAssignUserRuleDao.queryQuotationAssignUserRuleByUserId(userId);
		if (existRule != null) {
			throw new FLException(200172, "该用户的规则已存在，请使用编辑功能");
		}

		UserPO userPO = userDao.queryUserByUserId(userId);
		if (userPO == null) {
			throw new FLException(340009, "用户不存在");
		}

		// 创建 UserRule PO 对象
		QuotationAssignUserRulePO rulePO = new QuotationAssignUserRulePO();
		BeanUtil.copyProperties(quotationAssignUserRuleVO, rulePO, "user", "qaurid", "createTime", "updateTime", "currentTaskCount"); // 任务数只由已分配请求统计得出

		rulePO.setUser(userPO);

		// 设置默认值
		if (rulePO.getStatus() == QuotationAssignUserRulePO.STATUS_UNSET_INT) {
			rulePO.setStatus(QuotationAssignUserRulePO.STATUS_AVAILABLE_INT);
		}

		resolveQuotationAssignUserRuleStatus(rulePO);

		Timestamp currentTime = DateUtil.getDateToTimestamp(new Date());
		rulePO.setCreateTime(currentTime);
		rulePO.setUpdateTime(currentTime);

		// 保存 UserRule
		quotationAssignUserRuleDao.save(rulePO);

		// 创建 Items（委托给 ItemService）
		quotationAssignUserRuleVO.setQaurid(rulePO.getQaurid());
		quotationAssignUserRuleItemService.addQuotationAssignUserRuleItem(quotationAssignUserRuleVO);

		// 设置返回的ID
		quotationAssignUserRuleVO.setQaurid(rulePO.getQaurid());

		// 可接单的预算员/匹配条件可能增加, 队列派单
		quotationAssignService.dispatchQuotationAssignQueue();

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateQuotationAssignUserRule(QuotationAssignUserRuleVO quotationAssignUserRuleVO) throws FLException {

		if (quotationAssignUserRuleVO.getQaurid() == null) {
			throw new FLException(200171, "规则ID不能为空");
		}

		// 查询现有记录
		QuotationAssignUserRulePO rulePO = quotationAssignUserRuleDao.get(quotationAssignUserRuleVO.getQaurid());
		if (rulePO == null) {
			throw new FLException(200111, "预算员规则不存在");
		}

		// 复制基本属性
		BeanUtil.copyProperties(quotationAssignUserRuleVO, rulePO, "user", "qaurid", "createTime", "updateTime", "currentTaskCount"); // 任务数只由已分配请求统计得出

		resolveQuotationAssignUserRuleStatus(rulePO);

		Timestamp currentTime = DateUtil.getDateToTimestamp(new Date());
		rulePO.setUpdateTime(currentTime);

		// 更新 UserRule
		quotationAssignUserRuleDao.update(rulePO);

		// 带了 items 才整体替换(先删后增); 不带 items 视为只改规则本身, 明细由明细页维护
		// (原无条件先删后增: 规则编辑页不传 items, 每次改状态都清空该预算员全部明细)
		if (quotationAssignUserRuleVO.getItems() != null) {
			quotationAssignUserRuleItemService.deleteQuotationAssignUserRuleItem(quotationAssignUserRuleVO);
			quotationAssignUserRuleItemService.addQuotationAssignUserRuleItem(quotationAssignUserRuleVO);
		}

		// 可接单的预算员/匹配条件可能增加, 队列派单
		quotationAssignService.dispatchQuotationAssignQueue();

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateQuotationAssignUserRuleForStatus(QuotationAssignUserRuleVO quotationAssignUserRuleVO) throws FLException {

		if (quotationAssignUserRuleVO.getQaurid() == null || quotationAssignUserRuleVO.getQaurid() <= 0) {
			throw new FLException(200171, "规则ID不能为空");
		}

		QuotationAssignUserRulePO rulePO = quotationAssignUserRuleDao.get(quotationAssignUserRuleVO.getQaurid());
		if (rulePO == null) {
			throw new FLException(200111, "预算员规则不存在");
		}

		rulePO.setStatus(quotationAssignUserRuleVO.getStatus());
		resolveQuotationAssignUserRuleStatus(rulePO);
		rulePO.setUpdateTime(DateUtil.getDateToTimestamp(new Date()));

		quotationAssignUserRuleDao.update(rulePO);

		// 可接单的预算员/匹配条件可能增加, 队列派单
		quotationAssignService.dispatchQuotationAssignQueue();

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteQuotationAssignUserRule(QuotationAssignUserRuleVO quotationAssignUserRule) throws FLException {

		if (quotationAssignUserRule.getQaurid() == null || quotationAssignUserRule.getQaurid() <= 0) {
			throw new FLException(200171, "规则ID不能为空");
		}

		QuotationAssignUserRulePO rulePO = quotationAssignUserRuleDao.get(quotationAssignUserRule.getQaurid());

		// 手上仍有已分配的单不能删, 否则交付时找不到规则、预算员状态无从回收
		if (rulePO != null && rulePO.getUser() != null && quotationAssignRequestDao.countQuotationAssignRequestByUid(rulePO.getUser().getUid()) > QuotationAssignUserRulePO.TASK_COUNT_NONE_INT) {
			throw new FLException(200160, "预算员仍有未完成任务,不能删除规则,请先转交或取消");
		}

		// 先删除 Items（委托给 ItemService）
		quotationAssignUserRuleItemService.deleteQuotationAssignUserRuleItem(quotationAssignUserRule);

		// 再删除 UserRule
		quotationAssignUserRuleDao.deleteById(quotationAssignUserRule.getQaurid());

		return 0;
	}

	// ==================== 全集团汇总 ====================

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void pageQuotationAssignUserRuleForSummary(Paging paging, List<Filter> filters) throws FLException {

		// 1. 先同步一次所有预算员的状态
		updateQuotationAssignUserRuleForTask();

		// 2. 查询所有预算员规则（已按状态升序、任务数降序排列）
		List<QuotationAssignUserRulePO> allRules = quotationAssignUserRuleDao.queryQuotationAssignUserRule();

		// 3. 内存过滤（支持 status 和 userName）
		List<QuotationAssignUserRulePO> filtered = new ArrayList<QuotationAssignUserRulePO>();
		Short filterStatus = null;
		String filterUserName = null;

		if (filters != null) {
			for (Filter filter : filters) {
				if ("status".equals(filter.getField())) {
					filterStatus = Short.valueOf(filter.getData());
				} else if ("userName".equals(filter.getField())) {
					filterUserName = filter.getData();
				}
			}
		}

		for (QuotationAssignUserRulePO po : allRules) {
			// 状态过滤
			if (filterStatus != null && po.getStatus() != filterStatus) {
				continue;
			}
			// 姓名过滤（模糊匹配）
			if (filterUserName != null && !filterUserName.isEmpty()) {
				if (po.getUser() == null || po.getUser().getCurrentName() == null || !po.getUser().getCurrentName().contains(filterUserName)) {
					continue;
				}
			}
			filtered.add(po);
		}

		// 4. 内存分页
		int totalCount = filtered.size();
		int page = paging.getPage() != null ? paging.getPage() : 1;
		int pageSize = paging.getRows() != null ? paging.getRows() : 20;
		int fromIndex = Math.min((page - 1) * pageSize, totalCount);
		int toIndex = Math.min(fromIndex + pageSize, totalCount);

		List<QuotationAssignUserRulePO> pageData = filtered.subList(fromIndex, toIndex);

		// 5. 转换为 VO
		// 注意：列表页不返回 items 明细（前端仅展示状态/任务数等汇总列），
		// items 详情由"项目"按钮打开子页面单独查询，避免在分页循环内逐条查询造成 N+1
		List<QuotationAssignUserRuleVO> ruleVOs = new ArrayList<QuotationAssignUserRuleVO>();
		for (QuotationAssignUserRulePO po : pageData) {
			ruleVOs.add(po.ptv(new QuotationAssignUserRuleVO(new UserBaseVO())));
		}

		paging.setData(ruleVOs);
		paging.setTotalRecords(totalCount);
	}

	/**
	 * 非"停止"状态由实际任务数决定(有任务=制作中, 无任务=空闲), 防止手工改成空闲而手上仍有单
	 */
	private void resolveQuotationAssignUserRuleStatus(QuotationAssignUserRulePO rulePO) {

		if (rulePO.getUser() == null) return;

		int taskCount = quotationAssignRequestDao.countQuotationAssignRequestByUid(rulePO.getUser().getUid());

		rulePO.setCurrentTaskCount(taskCount);

		if (rulePO.getStatus() != QuotationAssignUserRulePO.STATUS_STOPPED_INT) {
			rulePO.setStatus(taskCount > QuotationAssignUserRulePO.TASK_COUNT_NONE_INT ? QuotationAssignUserRulePO.STATUS_BUSY_INT : QuotationAssignUserRulePO.STATUS_AVAILABLE_INT);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int syncQuotationAssignUserRuleStatus() throws FLException {

		int updateCount = updateQuotationAssignUserRuleForTask();

		// 手动同步入口: 修正后可能有预算员空出, 队列派单(分页查询内的自动同步不派单, 避免读页面产生派单副作用)
		quotationAssignService.dispatchQuotationAssignQueue();

		return updateCount;
	}

	private int updateQuotationAssignUserRuleForTask() throws FLException {

		List<QuotationAssignUserRulePO> allRules = quotationAssignUserRuleDao.queryQuotationAssignUserRule();
		int updateCount = QuotationAssignUserRulePO.TASK_COUNT_NONE_INT;

		// 一次性查出所有预算员的活跃任务数（按 uid 分组），避免循环内逐个 count 造成 N+1
		java.util.Map<Integer, Integer> taskCountMap = new java.util.HashMap<Integer, Integer>();
		List<Object[]> groupResult = quotationAssignRequestDao.countQuotationAssignRequestForUser();
		if (groupResult != null) {
			for (Object[] row : groupResult) {
				Integer uid = (Integer) row[0];
				Integer cnt = ((Number) row[1]).intValue();
				taskCountMap.put(uid, cnt);
			}
		}

		for (QuotationAssignUserRulePO rule : allRules) {

			if (rule.getUser() == null) continue;

			// 从预算结果 Map 取已分配且未完成任务数（status = 2），未命中视为 0
			int actualTaskCount = taskCountMap.containsKey(rule.getUser().getUid()) ? taskCountMap.get(rule.getUser().getUid()) : QuotationAssignUserRulePO.TASK_COUNT_NONE_INT;
			int storedTaskCount = rule.getCurrentTaskCount();

			boolean needUpdate = false;

			// 更新任务数（如果不一致）
			if (actualTaskCount != storedTaskCount) {
				rule.setCurrentTaskCount(actualTaskCount);
				needUpdate = true;
			}

			// 根据任务数更新状态（不覆盖"停止"状态）
			if (rule.getStatus() != QuotationAssignUserRulePO.STATUS_STOPPED_INT) {
				short expectedStatus = actualTaskCount > QuotationAssignUserRulePO.TASK_COUNT_NONE_INT ? QuotationAssignUserRulePO.STATUS_BUSY_INT : QuotationAssignUserRulePO.STATUS_AVAILABLE_INT;
				if (rule.getStatus() != expectedStatus) {
					rule.setStatus(expectedStatus);
					needUpdate = true;
				}
			}

			if (needUpdate) {
				rule.setUpdateTime(DateUtil.getDateToTimestamp(new Date()));
				quotationAssignUserRuleDao.update(rule);
				updateCount++;
			}
		}

		return updateCount;
	}
}

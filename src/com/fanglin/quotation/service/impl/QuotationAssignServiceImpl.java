/**
 * @File Name     : QuotationAssignServiceImpl.java
 * @Package      : com.fanglin.quotation.service.impl
 * @Version       : 2.0
 * @Date          : 2026-04-21
 * @Copyright     : Copyright Creators 2026
 * @Author        : Claude AI
 * @Describing    : 核心分配逻辑 Service 实现类（适配 UserRule + UserRuleItem 新模型）
 */

package com.fanglin.quotation.service.impl;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.communion.po.DepartmentPO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.dao.DecorationPictureDao;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.decoration.po.DecorationPicturePO;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.quotation.dao.QuotationAssignConfigDao;
import com.fanglin.quotation.dao.QuotationAssignRecordDao;
import com.fanglin.quotation.dao.QuotationAssignRequestDao;
import com.fanglin.quotation.dao.QuotationAssignUserRuleDao;
import com.fanglin.quotation.dao.QuotationAssignUserRuleItemDao;
import com.fanglin.quotation.dao.QuotationDao;
import com.fanglin.quotation.po.QuotationAssignConfigPO;
import com.fanglin.quotation.po.QuotationAssignRecordPO;
import com.fanglin.quotation.po.QuotationAssignRequestPO;
import com.fanglin.quotation.po.QuotationAssignUserRuleItemPO;
import com.fanglin.quotation.po.QuotationAssignUserRulePO;
import com.fanglin.quotation.po.QuotationPO;
import com.fanglin.quotation.service.QuotationAssignService;
import com.fanglin.quotation.service.QuotationService;
import com.fanglin.quotation.vo.QuotationAssignVO;
import com.fanglin.quotation.vo.QuotationVO;

/**
 * 核心分配逻辑 Service 实现类
 * 
 * <p>
 * 适配 UserRule + UserRuleItem 新模型：
 * </p>
 * <ul>
 * <li>UserRule 按人员维度（每人一条），status 为全局状态</li>
 * <li>UserRuleItem 按公司/部门/类型维度，用于匹配分配条件</li>
 * <li>跨公司验证简化：单一 UserRule 的 status 即代表该人全局状态</li>
 * </ul>
 * 
 * @author Claude AI
 * @version 2.0
 */
@Service("quotationAssignService")
@Transactional(readOnly = true)
public class QuotationAssignServiceImpl implements QuotationAssignService {

	private static final String DEFAULT_QUOTATION_NAME_STR = "Auto Assign";

	@Autowired
	private DecorationDao decorationDao;

	@Autowired
	private DecorationPictureDao decorationPictureDao;

	@Autowired
	private QuotationAssignConfigDao quotationAssignConfigDao;

	@Autowired
	private QuotationAssignUserRuleDao quotationAssignUserRuleDao;

	@Autowired
	private QuotationAssignUserRuleItemDao quotationAssignUserRuleItemDao;

	@Autowired
	private QuotationAssignRequestDao quotationAssignRequestDao;

	@Autowired
	private QuotationAssignRecordDao quotationAssignRecordDao;

	@Autowired
	private QuotationDao quotationDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private QuotationService quotationService;

	/**
	 * 检查预算员在指定公司下是否有匹配的规则明细
	 * 
	 * @param userRule 预算员规则
	 * @param company 公司ID
	 * @return true=有匹配
	 */
	private boolean isQuotationAssignUserRuleForCompany(QuotationAssignUserRulePO userRule, int company) throws FLException {
		List<QuotationAssignUserRuleItemPO> items = quotationAssignUserRuleItemDao.queryQuotationAssignUserRuleItemByQaurid(userRule.getQaurid());
		for (QuotationAssignUserRuleItemPO item : items) {
			if (item.getCompany() != null && item.getCompany().getCid() == company) {
				return true;
			}
		}
		return false;
	}

	// ==================== 正向自动分配 ====================

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int autoQuotationAssign(QuotationAssignVO quotationAssignVO) throws FLException {

		// ========== 参数校验 ==========
		String orderId = quotationAssignVO.getOrderId();
		if (orderId == null || orderId.trim().isEmpty()) {
			throw new FLException(140093, "装修单号不能为空");
		}

		// ========== 业务逻辑开始 ==========

		// 1. 查询装修单
		DecorationPO decoration = decorationDao.queryDecorationByOrderId(orderId);
		if (decoration == null) {
			throw new FLException(140013, "装修单不存在");
		}

		verifyDecorationOpen(decoration);

		// 2. 消费前置校验：必须先入待分配队列（由 addQuotationAssignRequestForAuto 写入 PENDING 记录）
		QuotationAssignRequestPO activeRequest = quotationAssignRequestDao.queryQuotationAssignRequestForActive(orderId);
		if (activeRequest == null) {
			throw new FLException(200115, "分配请求不存在,请先加入待分配队列");
		}

		// 3. 检查是否已分配报价员
		if (getQuoterUserId(decoration) != null) {
			throw new FLException(200097, "该装修单已分配报价员，无需重复分配");
		}

		// 4. 获取装修单类型和公司部门信息
		Integer company = decoration.getCompany();
		Integer department = getDesignDeptId(decoration);

		Short decorationType = decoration.getType();

		if (decorationType == null) {
			throw new FLException(200092, "装修单类型不能为空");
		}

		if (company == null) {
			throw new FLException(200093, "装修单公司信息不能为空");
		}

		// 5. 检查预算配置是否启用
		QuotationAssignConfigPO config = quotationAssignConfigDao.queryQuotationAssignConfig(company, department);
		if (config == null || config.getEnabled() != QuotationAssignConfigPO.ENABLED_ENABLED_INT) {
			throw new FLException(200101, "该公司/部门未启用预算员自动分配功能");
		}

		// 6. 手动模式不属于自动分配范畴
		if (config.getAutoAssign() != QuotationAssignConfigPO.AUTO_ASSIGN_AUTO_INT) {
			throw new FLException(200113, "该部门为手动分配模式,请通知预算经理手动派单");
		}

		// 7. 不插队: 统一走队列派单(优先级 → 请求时间, 先到先得), 本单排在前面的单之后则继续排队
		dispatchQuotationAssignQueue(orderId);

		QuotationAssignRequestPO request = quotationAssignRequestDao.queryQuotationAssignRequestForActive(orderId);

		quotationAssignVO.setAssigned(request != null && request.getStatus() == QuotationAssignRequestPO.STATUS_ASSIGNED_INT);

		return 1;
	}

	// ==================== 入待分配队列(独立事务,与 autoQuotationAssign 解耦) ====================

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addQuotationAssignRequestForAuto(QuotationAssignVO quotationAssignVO) throws FLException {

		String orderId = quotationAssignVO.getOrderId();

		// ========== 参数校验 ==========
		if (orderId == null || orderId.trim().isEmpty()) {
			throw new FLException(140093, "装修单号不能为空");
		}

		// 1. 查询装修单
		DecorationPO decoration = decorationDao.queryDecorationByOrderId(orderId);
		if (decoration == null) {
			throw new FLException(140013, "装修单不存在");
		}

		verifyDecorationOpen(decoration);

		if (decorationPictureDao.countDecorationPictureForValid(orderId, DecorationPicturePO.TYPE_CAD_INT) == 0) {
			throw new FLException(110038, "工程文件CAD不能为空");
		}

		// 2. 幂等校验：同 orderId 已存在活跃请求（PENDING/ASSIGNED）则不重复入队
		QuotationAssignRequestPO existRequest = quotationAssignRequestDao.queryQuotationAssignRequestForActive(orderId);
		if (existRequest != null) {
			return 1;
		}

		// 3. 获取装修单维度（与 autoQuotationAssign 取数口径一致）
		Integer company = decoration.getCompany();
		Integer department = getDesignDeptId(decoration);

		if (company == null) {
			throw new FLException(200093, "装修单公司信息不能为空");
		}

		// 4. 检查预算配置：仅自动模式允许入队，手动模式抛 200113（保持现状语义）
		QuotationAssignConfigPO config = quotationAssignConfigDao.queryQuotationAssignConfig(company, department);
		if (config == null || config.getEnabled() != QuotationAssignConfigPO.ENABLED_ENABLED_INT) {
			throw new FLException(200101, "该公司/部门未启用预算员自动分配功能");
		}
		if (config.getAutoAssign() != QuotationAssignConfigPO.AUTO_ASSIGN_AUTO_INT) {
			throw new FLException(200113, "该部门为手动分配模式,请通知预算经理手动派单");
		}

		// 5. 从装修单补全维度，创建 PENDING 记录
		QuotationAssignRequestPO request = new QuotationAssignRequestPO();
		request.setOrderId(orderId);
		request.setCompany(new com.fanglin.system.po.CompanyPO(company));
		request.setDepartment(department != null ? new DepartmentPO(department) : null);
		request.setDecorationType(decoration.getType());
		request.setRequestUser(getRequestUser(decoration));
		request.setPriority(QuotationAssignRequestPO.PRIORITY_NORMAL_INT);

		Timestamp currentTime = new Timestamp(System.currentTimeMillis());
		request.setRequestTime(currentTime);
		request.setCreateTime(currentTime);
		request.setStatus(QuotationAssignRequestPO.STATUS_PENDING_INT);

		quotationAssignRequestDao.save(request);

		return 1;
	}

	// ==================== 手动分配 ====================

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int manualQuotationAssign(QuotationAssignVO quotationAssignVO, String userId) throws FLException {

		// ========== 参数校验 ==========
		String orderId = quotationAssignVO.getOrderId();
		if (orderId == null || orderId.trim().isEmpty()) {
			throw new FLException(140093, "装修单号不能为空");
		}

		if (quotationAssignVO.getQuoter() == null || quotationAssignVO.getQuoter().getUserId() == null) {
			throw new FLException(200091, "预算员ID不能为空");
		}

		UserPO assigner = userDao.queryUserByUserId(userId);
		if (assigner == null) {
			throw new FLException(200095, "分配人不存在");
		}

		// ========== 业务逻辑开始 ==========

		// 1. 查询装修单
		DecorationPO decoration = decorationDao.queryDecorationByOrderId(orderId);
		if (decoration == null) {
			throw new FLException(140013, "装修单不存在");
		}

		verifyDecorationOpen(decoration);

		// 已有报价员: 转重新分配(释放原预算员), 避免直接覆盖导致原预算员任务数/状态残留
		if (getQuoterUserId(decoration) != null) {
			return reassignQuotationAssign(quotationAssignVO, userId);
		}

		if (decorationPictureDao.countDecorationPictureForValid(orderId, DecorationPicturePO.TYPE_CAD_INT) == 0) {
			throw new FLException(110038, "工程文件CAD不能为空");
		}

		// 2. 查询预算员规则（新模型：按 userId 查询唯一规则）
		QuotationAssignUserRulePO userRule = quotationAssignUserRuleDao.queryQuotationAssignUserRuleByUserId(quotationAssignVO.getQuoter().getUserId());
		if (userRule == null) {
			throw new FLException(200111, "预算员规则不存在");
		}

		// 3. 验证公司是否匹配（通过 items 检查该预算员是否覆盖此公司）
		if (!isQuotationAssignUserRuleForCompany(userRule, decoration.getCompany())) {
			throw new FLException(200100, "预算员不支持该公司");
		}

		// 4. 执行分配
		return assignQuotationAssignRequest(orderId, decoration, userRule, QuotationAssignRecordPO.ASSIGN_TYPE_MANUAL_INT, assigner.getUid());
	}

	// ==================== 重新分配 ====================

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int reassignQuotationAssign(QuotationAssignVO quotationAssignVO, String userId) throws FLException {

		// ========== 参数校验 ==========
		String orderId = quotationAssignVO.getOrderId();
		if (orderId == null || orderId.trim().isEmpty()) {
			throw new FLException(140093, "装修单号不能为空");
		}

		if (quotationAssignVO.getQuoter() == null || quotationAssignVO.getQuoter().getUserId() == null) {
			throw new FLException(200091, "预算员ID不能为空");
		}

		UserPO assigner = userDao.queryUserByUserId(userId);
		if (assigner == null) {
			throw new FLException(200095, "分配人不存在");
		}

		// ========== 业务逻辑开始 ==========

		// 1. 查询装修单
		DecorationPO decoration = decorationDao.queryDecorationByOrderId(orderId);
		if (decoration == null) {
			throw new FLException(140013, "装修单不存在");
		}

		verifyDecorationOpen(decoration);

		// 2. 检查是否已分配报价员
		String oldBudgetUid = getQuoterUserId(decoration);
		if (oldBudgetUid == null) {
			throw new FLException(200102, "该装修单尚未分配报价员，请使用手动分配功能");
		}

		// 3. 如果新旧预算员相同，无需重新分配
		if (oldBudgetUid.equals(quotationAssignVO.getQuoter().getUserId())) {
			throw new FLException(200103, "新旧预算员相同，无需重新分配");
		}

		// 4. 查询新预算员规则（新模型：按 userId 查询唯一规则）
		QuotationAssignUserRulePO userRule = quotationAssignUserRuleDao.queryQuotationAssignUserRuleByUserId(quotationAssignVO.getQuoter().getUserId());
		if (userRule == null) {
			throw new FLException(200104, "新预算员规则不存在");
		}

		// 5. 验证公司是否匹配（通过 items 检查）
		if (!isQuotationAssignUserRuleForCompany(userRule, decoration.getCompany())) {
			throw new FLException(200105, "新预算员不支持该公司");
		}

		QuotationAssignUserRulePO oldUserRule = quotationAssignUserRuleDao.queryQuotationAssignUserRuleByUserId(oldBudgetUid);

		// 6. 执行重新分配(request 归属已改为新预算员并 flush)
		assignQuotationAssignRequest(orderId, decoration, userRule, QuotationAssignRecordPO.ASSIGN_TYPE_MANUAL_INT, assigner.getUid());

		// 7. 释放旧预算员: 归属已转出, count 天然不含本单
		if (oldUserRule != null) updateQuotationAssignUserRuleForTask(oldUserRule);

		// 8. 旧预算员可能空出, 队列派单
		dispatchQuotationAssignQueue();

		return 1;
	}

	// ==================== 交付(完成报价 + 释放预算员 + 队列派单) ====================

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int finishQuotationAssign(QuotationAssignVO quotationAssignVO, String userId) throws FLException {

		String orderId = quotationAssignVO.getOrderId();

		if (quotationAssignVO.getQid() != null) {

			// 报价页"完成报价"入口: 完成指定报价
			QuotationVO quotationVO = new QuotationVO();
			quotationVO.setQid(quotationAssignVO.getQid());

			quotationService.finishQuotation(quotationVO, userId);

			orderId = quotationVO.getOrderId();

		} else {

			// 分配页"交付"入口: 完成订单默认报价(未完成时)
			if (orderId == null || orderId.trim().isEmpty()) {
				throw new FLException(140093, "装修单号不能为空");
			}

			if (decorationDao.queryDecorationByOrderId(orderId) == null) {
				throw new FLException(140013, "装修单不存在");
			}

			QuotationPO quotationPO = quotationDao.queryQuotationForDefaultByOrderId(orderId);

			if (quotationPO != null && quotationPO.getAttstatus() != QuotationPO.ATTSTATUS_FINISH_INT) {

				QuotationVO quotationVO = new QuotationVO();
				quotationVO.setQid(quotationPO.getQid());

				quotationService.finishQuotation(quotationVO, userId);
			}
		}

		// 未走分配流程的订单: 仅完成报价
		QuotationAssignRequestPO currentRequest = quotationAssignRequestDao.queryQuotationAssignRequestForAssigned(orderId);

		if (currentRequest == null) return 1;

		UserPO budgeter = currentRequest.getUser();

		// 先落库已完成, count 才不会多算这一条(规则缺失也必须关闭请求, 否则永远停在已分配)
		currentRequest.setStatus(QuotationAssignRequestPO.STATUS_COMPLETED_INT);
		currentRequest.setFinishTime(new Timestamp(System.currentTimeMillis()));
		quotationAssignRequestDao.update(currentRequest);
		quotationAssignRequestDao.flush();

		if (budgeter != null) {

			QuotationAssignUserRulePO userRule = quotationAssignUserRuleDao.queryQuotationAssignUserRuleByUserId(budgeter.getUserId());

			if (userRule != null) {
				userRule.setLastFinishTime(new Timestamp(System.currentTimeMillis()));
				updateQuotationAssignUserRuleForTask(userRule);
			}
		}

		dispatchQuotationAssignQueue();

		return 1;
	}

	// ==================== 取消 ====================

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int cancelQuotationAssign(QuotationAssignVO quotationAssignVO, String userId) throws FLException {

		String orderId = quotationAssignVO.getOrderId();
		if (orderId == null || orderId.trim().isEmpty()) {
			throw new FLException(140093, "装修单号不能为空");
		}

		UserPO operator = userDao.queryUserByUserId(userId);
		if (operator == null) {
			throw new FLException(200096, "操作人不存在");
		}

		QuotationAssignRequestPO request = quotationAssignRequestDao.queryQuotationAssignRequestForActive(orderId);
		if (request == null) {
			throw new FLException(200157, "无进行中的分配请求,不能取消");
		}

		cancelQuotationAssignRequest(request, operator.getUid());

		dispatchQuotationAssignQueue();

		return 1;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int cancelQuotationAssignForDecoration(QuotationAssignVO quotationAssignVO, String userId) throws FLException {

		String orderId = quotationAssignVO.getOrderId();

		QuotationAssignRequestPO request = quotationAssignRequestDao.queryQuotationAssignRequestForActive(orderId);

		if (request == null) return 0;

		UserPO operator = userId != null ? userDao.queryUserByUserId(userId) : null;

		// 不在此派单: 废单/终止事务不与其他订单的派单(含自动建报价)耦合; 空出的预算员由下一次入队/交付/规则变更派单接走
		cancelQuotationAssignRequest(request, operator != null ? operator.getUid() : null);

		return 1;
	}

	// ==================== 队列派单 ====================

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int dispatchQuotationAssignQueue() throws FLException {
		return dispatchQuotationAssignQueue((String) null);
	}

	/**
	 * 队列派单: 按 优先级 → 请求时间 先到先得遍历待分配请求, 能派则派, 一次派完
	 *
	 * <ul>
	 * <li>装修单不存在/废单/终止: 自动取消该请求</li>
	 * <li>装修单已有报价员(数据不一致): 跳过, 留待人工处理</li>
	 * <li>仅消费配置启用且为自动模式的公司/部门请求(手动模式部门由预算经理派单)</li>
	 * </ul>
	 *
	 * @param forwardOrderId 触发本次派单的正向自动分配订单号(该单派出时记为正向自动), 其余记为反向自动
	 * @return 本次派出单数
	 */
	private int dispatchQuotationAssignQueue(String forwardOrderId) throws FLException {

		List<QuotationAssignRequestPO> pendingQueue = quotationAssignRequestDao.queryQuotationAssignRequestForQueue();

		if (pendingQueue == null || pendingQueue.isEmpty()) return 0;

		Map<String, Boolean> autoConfigs = new HashMap<String, Boolean>();

		int dispatched = 0;

		for (QuotationAssignRequestPO request : pendingQueue) {

			if (request.getStatus() != QuotationAssignRequestPO.STATUS_PENDING_INT) continue;

			DecorationPO decoration = decorationDao.queryDecorationByOrderId(request.getOrderId());

			if (decoration == null || isDecorationClosed(decoration)) {
				cancelQuotationAssignRequest(request, null);
				continue;
			}

			if (decoration.getQuoter() != null) continue;

			if (request.getCompany() == null) continue;

			int company = request.getCompany().getCid();
			Integer department = request.getDepartment() != null ? request.getDepartment().getDid() : null;

			String configKey = company + "-" + department;

			Boolean auto = autoConfigs.get(configKey);

			if (auto == null) {

				QuotationAssignConfigPO config = quotationAssignConfigDao.queryQuotationAssignConfig(company, department);

				auto = config != null && config.getEnabled() == QuotationAssignConfigPO.ENABLED_ENABLED_INT && config.getAutoAssign() == QuotationAssignConfigPO.AUTO_ASSIGN_AUTO_INT;

				autoConfigs.put(configKey, auto);
			}

			if (!auto) continue;

			// 已内置: 预算员空闲且无任务、公司/部门/类型匹配、跨公司排除; 按 lastFinishTime 升序(空闲最久优先)
			List<QuotationAssignUserRuleItemPO> availableItems = quotationAssignUserRuleItemDao.queryQuotationAssignUserRuleItemForCross(company, department, request.getDecorationType());

			if (availableItems == null || availableItems.isEmpty()) continue;

			short assignType = request.getOrderId().equals(forwardOrderId) ? QuotationAssignRecordPO.ASSIGN_TYPE_FORWARD_AUTO_INT : QuotationAssignRecordPO.ASSIGN_TYPE_REVERSE_AUTO_INT;

			assignQuotationAssignRequest(request.getOrderId(), decoration, availableItems.get(0).getUserRule(), assignType, null);

			dispatched++;
		}

		return dispatched;
	}

	// ==================== 私有辅助方法 ====================

	/**
	 * 分配给指定预算员
	 */
	private int assignQuotationAssignRequest(String orderId, DecorationPO decoration, QuotationAssignUserRulePO userRule, short assignType, Integer assignUid) throws FLException {

		// 1. 更新装修单报价员
		decoration.setQuoter(userRule.getUser());
		decorationDao.update(decoration);

		// 2. 更新或创建分配请求（status=2 已分配，绑定预算员 uid）
		QuotationAssignRequestPO request = quotationAssignRequestDao.queryQuotationAssignRequestForActive(orderId);
		if (request != null) {
			request.setStatus(QuotationAssignRequestPO.STATUS_ASSIGNED_INT);
			request.setUser(userRule.getUser());
			if (request.getRequestUser() == null) request.setRequestUser(getRequestUser(decoration));
			request.setAssignTime(new Timestamp(System.currentTimeMillis()));
			quotationAssignRequestDao.update(request);
		} else {
			request = new QuotationAssignRequestPO();
			request.setOrderId(orderId);
			request.setCompany(new com.fanglin.system.po.CompanyPO(decoration.getCompany()));
			request.setDepartment(getDesignDeptId(decoration) != null ? new DepartmentPO(getDesignDeptId(decoration)) : null);
			request.setDecorationType(decoration.getType());
			request.setPriority(QuotationAssignRequestPO.PRIORITY_NORMAL_INT);
			request.setCreateTime(new Timestamp(System.currentTimeMillis()));
			request.setRequestTime(new Timestamp(System.currentTimeMillis()));
			request.setStatus(QuotationAssignRequestPO.STATUS_ASSIGNED_INT);
			request.setUser(userRule.getUser());
			request.setRequestUser(getRequestUser(decoration));
			request.setAssignTime(new Timestamp(System.currentTimeMillis()));
			quotationAssignRequestDao.save(request);
		}
		// flush 保证后续 count 查询能命中刚写入的归属关系（避免新预算员 count 漏算、状态误判为 AVAILABLE）
		quotationAssignRequestDao.flush();

		// 3. 更新预算员任务数与状态（保留"停止"）
		updateQuotationAssignUserRuleForTask(userRule);

		// 4. 创建分配记录（成功）
		addQuotationAssignRecord(orderId, userRule.getUser().getUid(), assignType, assignUid, decoration.getType());

		QuotationPO quotationPO = quotationDao.queryQuotationForDefaultByOrderId(orderId);

		if (quotationPO != null) return 1;

		QuotationVO quotationVO = new QuotationVO();
		quotationVO.setName(DEFAULT_QUOTATION_NAME_STR);
		quotationVO.setOrderId(orderId);
		quotationVO.setStyle(null);
		quotationVO.setContent(null);

		quotationService.addQuotation(quotationVO, userRule.getUser().getUserId(), decoration.getCompany());

		return 1;
	}

	/**
	 * 取消请求: 置已取消; 已分配时清空装修单报价员(仍为该预算员时)并释放预算员; 写取消记录
	 */
	private void cancelQuotationAssignRequest(QuotationAssignRequestPO request, Integer assignUid) throws FLException {

		UserPO budgeter = request.getStatus() == QuotationAssignRequestPO.STATUS_ASSIGNED_INT ? request.getUser() : null;

		request.setStatus(QuotationAssignRequestPO.STATUS_CANCELED_INT);
		request.setFinishTime(new Timestamp(System.currentTimeMillis()));
		quotationAssignRequestDao.update(request);
		quotationAssignRequestDao.flush();

		if (budgeter != null) {

			DecorationPO decoration = decorationDao.queryDecorationByOrderId(request.getOrderId());

			if (decoration != null && decoration.getQuoter() != null && decoration.getQuoter().getUid() == budgeter.getUid()) {
				decoration.setQuoter(null);
				decorationDao.update(decoration);
			}

			QuotationAssignUserRulePO userRule = quotationAssignUserRuleDao.queryQuotationAssignUserRuleByUserId(budgeter.getUserId());

			if (userRule != null) updateQuotationAssignUserRuleForTask(userRule);
		}

		addQuotationAssignRecord(request.getOrderId(), budgeter != null ? budgeter.getUid() : null, QuotationAssignRecordPO.ASSIGN_TYPE_CANCEL_INT, assignUid, request.getDecorationType());
	}

	/**
	 * 按已分配请求重算预算员任务数; 状态随任务数(制作中/空闲), "停止"保留不覆盖
	 * <p>
	 * 调用前须已 flush 请求归属变更
	 * </p>
	 */
	private void updateQuotationAssignUserRuleForTask(QuotationAssignUserRulePO userRule) {

		int currentTaskCount = quotationAssignRequestDao.countQuotationAssignRequestByUid(userRule.getUser().getUid());

		userRule.setCurrentTaskCount(currentTaskCount);

		if (userRule.getStatus() != QuotationAssignUserRulePO.STATUS_STOPPED_INT) {
			userRule.setStatus(currentTaskCount > QuotationAssignUserRulePO.TASK_COUNT_NONE_INT ? QuotationAssignUserRulePO.STATUS_BUSY_INT : QuotationAssignUserRulePO.STATUS_AVAILABLE_INT);
		}

		quotationAssignUserRuleDao.update(userRule);

		// 派单循环内下一次空闲预算员查询须看到本次状态
		quotationAssignUserRuleDao.flush();
	}

	private void addQuotationAssignRecord(String orderId, Integer uid, short assignType, Integer assignUid, Short decorationType) {

		QuotationAssignRecordPO record = new QuotationAssignRecordPO();
		record.setOrderId(orderId);
		record.setUid(uid);
		record.setAssignType(assignType);
		record.setAssignResult(QuotationAssignRecordPO.ASSIGN_RESULT_SUCCESS_INT);
		record.setAssignUid(assignUid);
		record.setAssignTime(new Timestamp(System.currentTimeMillis()));
		record.setDecorationType(decorationType);
		quotationAssignRecordDao.save(record);
	}

	private boolean isDecorationClosed(DecorationPO decoration) {
		Short status = decoration.getStatus();

		return status != null && (status == DecorationPO.STATUS_WASTE_INT || status == DecorationPO.STATUS_TERMINATION_INT);
	}

	private void verifyDecorationOpen(DecorationPO decoration) throws FLException {
		if (isDecorationClosed(decoration)) {
			throw new FLException(200161, "装修单已废单或终止,不能分配预算员");
		}
	}

	// ==================== 转交 ====================

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int transferQuotationAssign(QuotationAssignVO quotationAssignVO, String userId) throws FLException {

		// ========== 参数校验 ==========
		String orderId = quotationAssignVO.getOrderId();
		if (orderId == null || orderId.trim().isEmpty()) {
			throw new FLException(140093, "装修单号不能为空");
		}

		if (quotationAssignVO.getQuoter() == null || quotationAssignVO.getQuoter().getUserId() == null) {
			throw new FLException(200094, "目标预算员不能为空");
		}

		// ========== 业务逻辑开始 ==========

		// 1. 查询装修单
		DecorationPO decoration = decorationDao.queryDecorationByOrderId(orderId);
		if (decoration == null) {
			throw new FLException(140013, "装修单不存在");
		}

		// 2. 查询分配队列中已分配的请求（status=2）
		QuotationAssignRequestPO request = quotationAssignRequestDao.queryQuotationAssignRequestForAssigned(orderId);
		if (request == null) {
			throw new FLException(200107, "该装修单未分配报价员，无法转交");
		}

		UserPO transferUser = userDao.queryUserByUserId(userId);
		if (transferUser == null) {
			throw new FLException(200096, "操作人不存在");
		}

		// 3. 查询目标预算员规则
		QuotationAssignUserRulePO targetUserRule = quotationAssignUserRuleDao.queryQuotationAssignUserRuleByUserId(quotationAssignVO.getQuoter().getUserId());
		if (targetUserRule == null) {
			throw new FLException(200109, "目标预算员规则不存在");
		}

		// 4. 目标不能是当前预算员(原实现比较的是操作人, 导致当前预算员无法转交自己的单)
		UserPO oldUser = request.getUser();
		if (oldUser != null && oldUser.getUid() == targetUserRule.getUser().getUid()) {
			throw new FLException(200108, "不能转交给自己");
		}

		// 5. 验证目标预算员是否支持该公司（通过 items 检查）
		if (!isQuotationAssignUserRuleForCompany(targetUserRule, decoration.getCompany())) {
			throw new FLException(200110, "目标预算员不支持该公司");
		}

		QuotationAssignUserRulePO oldUserRule = oldUser != null ? quotationAssignUserRuleDao.queryQuotationAssignUserRuleByUserId(oldUser.getUserId()) : null;

		// 6. 更新分配队列中的预算员, flush 保证新旧预算员的 count 都基于已落库的归属
		request.setUser(targetUserRule.getUser());
		quotationAssignRequestDao.update(request);
		quotationAssignRequestDao.flush();

		// 7. 更新装修单中的预算员
		decoration.setQuoter(targetUserRule.getUser());
		decorationDao.update(decoration);

		// 8. 重算新旧预算员(保留"停止")
		if (oldUserRule != null) updateQuotationAssignUserRuleForTask(oldUserRule);
		updateQuotationAssignUserRuleForTask(targetUserRule);

		// 9. 记录转交操作日志
		addQuotationAssignRecord(orderId, targetUserRule.getUser().getUid(), QuotationAssignRecordPO.ASSIGN_TYPE_TRANSFER_INT, transferUser.getUid(), decoration.getType());

		// 10. 旧预算员可能空出, 队列派单
		dispatchQuotationAssignQueue();

		return 1;
	}

	/**
	 * 安全获取报价员ID
	 */
	private String getQuoterUserId(DecorationPO decoration) {
		return decoration.getQuoter() != null ? decoration.getQuoter().getUserId() : null;
	}

	/**
	 * 安全获取设计部门ID
	 */
	private Integer getDesignDeptId(DecorationPO decoration) {
		return decoration.getDesignDept() != null ? decoration.getDesignDept().getDid() : null;
	}

	/**
	 * 获取分配请求人，默认使用装修单设计师。
	 */
	private UserPO getRequestUser(DecorationPO decoration) {
		return decoration.getDesigner();
	}
}

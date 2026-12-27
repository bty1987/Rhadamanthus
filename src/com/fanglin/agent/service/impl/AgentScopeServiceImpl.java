/**
 * @File Name		: AgentScopeServiceImpl.java
 * @Package   	: com.fanglin.agent.service.impl
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具单据归属判断
 */

package com.fanglin.agent.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.agent.dao.AgentScopeDao;
import com.fanglin.agent.po.AgentScopePO;
import com.fanglin.agent.service.AgentScopeService;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Authentication;
import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.dao.UserRoleDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.personel.po.UserRolePO;
import com.fanglin.right.dao.DecorationDesignDepartmentRightDao;
import com.fanglin.right.dao.DecorationSalesmanDepartmentRightDao;
import com.fanglin.right.dao.DecorationStatusRightDao;
import com.fanglin.right.po.DecorationDesignDepartmentRightPO;
import com.fanglin.right.po.DecorationSalesmanDepartmentRightPO;
import com.fanglin.right.po.DecorationStatusRightPO;
import com.fanglin.system.dao.OperationDao;
import com.fanglin.system.po.OperationPO;

@Service("agentScopeService")
@Transactional(readOnly = true)
public class AgentScopeServiceImpl implements AgentScopeService {

	private static final Logger logger = LoggerFactory.getLogger(AgentScopeServiceImpl.class);

	@Autowired
	private DecorationDao decorationDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private UserRoleDao userRoleDao;

	@Autowired
	private OperationDao operationDao;

	@Autowired
	private AgentScopeDao agentScopeDao;

	@Autowired
	private DecorationDesignDepartmentRightDao decorationDesignDepartmentRightDao;

	@Autowired
	private DecorationSalesmanDepartmentRightDao decorationSalesmanDepartmentRightDao;

	@Autowired
	private DecorationStatusRightDao decorationStatusRightDao;

	@Override
	public DecorationPO queryDecorationForScope(String orderId, String operation, Authentication authentication) {

		if (orderId == null || orderId.trim().isEmpty()) {
			throw new FLException(140013, "装修单不存在");
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(orderId.trim());
		UserPO userPO = userDao.queryUserByUserId(authentication.getUserId());
		OperationPO operationPO = operationDao.queryOperationByOperation(operation);

		if (decorationPO == null || userPO == null || operationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		if (!isVisible(decorationPO, userPO, operationPO.getOid(), authentication.getCompany())) {
			logger.warn("agent scope denied userId={} company={} operation={} orderId={}", userPO.getUserId(), authentication.getCompany(), operation, orderId);
			throw new FLException(140013, "装修单不存在");
		}

		return decorationPO;
	}

	/**
	 * 可见 = 单据任一公司(签单/工程/归属)命中当前公司, 且 本人参与/部门授权/公司级授权 之一; 跨公司只认按人员授权
	 */
	private boolean isVisible(DecorationPO decorationPO, UserPO userPO, int oid, int company) {

		List<Integer> companys = queryCompanys(decorationPO);

		if (companys.contains(company)) {

			if (isMember(decorationPO, userPO)) return true;

			if (isDepartment(decorationPO, userPO, company)) return true;

			if (agentScopeDao.countAgentScope(AgentScopePO.TARGETTYPE_ROLE_INT, queryRids(userPO), Arrays.asList(company), oid) > 0) return true;
		}

		return agentScopeDao.countAgentScope(AgentScopePO.TARGETTYPE_USER_INT, Arrays.asList(userPO.getUid()), companys, oid) > 0;
	}

	/** 单据关联公司: 0 表示未设置, 不参与匹配 */
	private List<Integer> queryCompanys(DecorationPO decorationPO) {

		Set<Integer> companys = new LinkedHashSet<Integer>(Arrays.asList(decorationPO.getCompany(), decorationPO.getConpany(), decorationPO.getBompany()));

		companys.remove(Integer.valueOf(0));

		return new ArrayList<Integer>(companys);
	}

	/** 本人参与: 录单人不算 */
	private boolean isMember(DecorationPO decorationPO, UserPO userPO) {

		List<UserPO> members = Arrays.asList(decorationPO.getSalesman(), decorationPO.getDesigner(), decorationPO.getSupervisor(), decorationPO.getQuoter(), decorationPO.getEscorter(), decorationPO.getMaterialer(), decorationPO.getContracter());

		for (UserPO member : members) {
			if (member != null && member.getUid() == userPO.getUid()) return true;
		}

		return false;
	}

	/**
	 * 部门授权: 复用设计/业务部门权限与状态权限(-1=全部), 与 pageDecorationForDesignerManager/pageDecorationForSalesmanManager 同口径;
	 * 隐藏单(otherStatus)页面不可见, 此处同样不可见
	 */
	private boolean isDepartment(DecorationPO decorationPO, UserPO userPO, int company) {

		if (decorationPO.getOtherStatus() != DecorationPO.OTHERSTATUS_SHOW_INT) return false;

		List<Integer> statuses = new ArrayList<Integer>();

		for (DecorationStatusRightPO decorationStatusRightPO : decorationStatusRightDao.queryDecorationStatusRight(userPO.getUid(), company)) {
			statuses.add(Integer.valueOf(decorationStatusRightPO.getStatus()));
		}

		if (!isMatch(statuses, Integer.valueOf(decorationPO.getStatus()))) return false;

		List<Integer> designDids = new ArrayList<Integer>();

		for (DecorationDesignDepartmentRightPO decorationDesignDepartmentRightPO : decorationDesignDepartmentRightDao.queryDecorationDesignDepartmentRight(userPO.getUid(), company)) {
			designDids.add(decorationDesignDepartmentRightPO.getDid());
		}

		if (isMatch(designDids, queryDid(decorationPO.getDesigner()))) return true;

		List<Integer> salesmanDids = new ArrayList<Integer>();

		for (DecorationSalesmanDepartmentRightPO decorationSalesmanDepartmentRightPO : decorationSalesmanDepartmentRightDao.queryDecorationSalesmanDepartmentRight(userPO.getUid(), company)) {
			salesmanDids.add(decorationSalesmanDepartmentRightPO.getDid());
		}

		return isMatch(salesmanDids, queryDid(decorationPO.getSalesman()));
	}

	/** 权限列表命中: 仅一条且为 -1 时表示全部 */
	private static boolean isMatch(List<Integer> rights, Integer value) {
		return rights.size() == 1 && rights.get(0).intValue() == DecorationDesignDepartmentRightPO.DEPARTMENT_ALL_ENABLE_INT || value != null && rights.contains(value);
	}

	private static Integer queryDid(UserPO userPO) {
		return userPO == null || userPO.getDept() == null ? null : Integer.valueOf(userPO.getDept().getDid());
	}

	private List<Integer> queryRids(UserPO userPO) {

		List<Integer> rids = new ArrayList<Integer>(Arrays.asList(userPO.getRole().getRid()));

		for (UserRolePO userRolePO : userRoleDao.queryUserRole(userPO.getUid())) {
			rids.add(userRolePO.getRole().getRid());
		}

		return rids;
	}

}

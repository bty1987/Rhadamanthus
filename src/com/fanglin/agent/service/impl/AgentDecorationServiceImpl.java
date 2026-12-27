/**
 * @File Name		: AgentDecorationServiceImpl.java
 * @Package   	: com.fanglin.agent.service.impl
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具装修单查询(只读) — 逐字段白名单组装, 不直接输出业务 VO
 */

package com.fanglin.agent.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.agent.service.AgentDecorationService;
import com.fanglin.agent.service.AgentScopeService;
import com.fanglin.agent.utils.AgentTextUtil;
import com.fanglin.agent.vo.AgentDecorationVO;
import com.fanglin.agent.vo.AgentMemberVO;
import com.fanglin.agent.vo.AgentScheduleNodeVO;
import com.fanglin.agent.vo.AgentScheduleVO;
import com.fanglin.communion.vo.HouseVO;
import com.fanglin.construction.dao.ConstructionDao;
import com.fanglin.construction.dao.ConstructionScheduleDao;
import com.fanglin.construction.po.ConstructionPO;
import com.fanglin.construction.po.ConstructionSchedulePO;
import com.fanglin.core.vo.Authentication;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.personel.po.UserPO;
import com.fanglin.system.dao.CompanyDao;
import com.fanglin.system.po.CompanyPO;
import com.fanglin.utils.DateUtil;

@Service("agentDecorationService")
@Transactional(readOnly = true)
public class AgentDecorationServiceImpl implements AgentDecorationService {

	@Autowired
	private AgentScopeService agentScopeService;

	@Autowired
	private ConstructionDao constructionDao;

	@Autowired
	private ConstructionScheduleDao constructionScheduleDao;

	@Autowired
	private CompanyDao companyDao;

	@Override
	public AgentDecorationVO queryDecorationForAgent(String orderId, Authentication authentication) {

		DecorationPO decorationPO = agentScopeService.queryDecorationForScope(orderId, "queryDecorationForAgent", authentication);

		AgentDecorationVO agentDecorationVO = new AgentDecorationVO();

		agentDecorationVO.setOrderId(decorationPO.getOrderId());
		agentDecorationVO.setStatus(decorationPO.getStatus());
		agentDecorationVO.setStatusText(formatStatus(decorationPO.getStatus()));
		agentDecorationVO.setCompanyName(queryCompanyName(decorationPO.getCompany()));
		agentDecorationVO.setConpanyName(queryCompanyName(decorationPO.getConpany()));

		if (decorationPO.getCustomer() != null) {
			agentDecorationVO.setCustomerName(AgentTextUtil.clean(decorationPO.getCustomer().getName()));
		}

		if (decorationPO.getHouse() != null) {

			// 房号沿用全系统统一的脱敏档展示(X栋XXX号), 不高于页面可见程度
			agentDecorationVO.setHouseNumber(decorationPO.getHouse().ptv(new HouseVO()).getHouseNumber());

			if (decorationPO.getHouse().getVillage() != null) {
				agentDecorationVO.setVillageName(AgentTextUtil.clean(decorationPO.getHouse().getVillage().getName()));
			}
		}

		if (decorationPO.getDesignDept() != null) {
			agentDecorationVO.setDesignDeptName(decorationPO.getDesignDept().getName());
		}

		agentDecorationVO.setCreateTime(formatTime(decorationPO.getCreateTime()));
		agentDecorationVO.setContractTime(formatTime(decorationPO.getContractTime()));
		agentDecorationVO.setTerminalTime(formatTime(decorationPO.getTerminalTime()));

		List<AgentMemberVO> members = new ArrayList<AgentMemberVO>();

		addMember(members, "业务员", decorationPO.getSalesman());
		addMember(members, "设计师", decorationPO.getDesigner());
		addMember(members, "报价员", decorationPO.getQuoter());
		addMember(members, "签单人", decorationPO.getContracter());
		addMember(members, "跟单员", decorationPO.getEscorter());
		addMember(members, "监理", decorationPO.getSupervisor());
		addMember(members, "材料员", decorationPO.getMaterialer());

		agentDecorationVO.setMembers(members);

		return agentDecorationVO;
	}

	@Override
	public AgentScheduleVO queryConstructionScheduleForAgent(String orderId, Authentication authentication) {

		DecorationPO decorationPO = agentScopeService.queryDecorationForScope(orderId, "queryConstructionScheduleForAgent", authentication);

		ConstructionPO constructionPO = constructionDao.queryConstructionByOrderId(decorationPO.getOrderId());
		List<ConstructionSchedulePO> constructionSchedulePOs = new ArrayList<ConstructionSchedulePO>(constructionScheduleDao.queryConstructionScheduleByOrderId(decorationPO.getOrderId()));

		Collections.sort(constructionSchedulePOs, new Comparator<ConstructionSchedulePO>() {

			@Override
			public int compare(ConstructionSchedulePO a, ConstructionSchedulePO b) {

				int asort = a.getNode() == null ? Integer.MAX_VALUE : a.getNode().getSort();
				int bsort = b.getNode() == null ? Integer.MAX_VALUE : b.getNode().getSort();

				return asort != bsort ? Integer.compare(asort, bsort) : Long.compare(a.getCsid(), b.getCsid());
			}
		});

		AgentScheduleVO agentScheduleVO = new AgentScheduleVO();

		agentScheduleVO.setOrderId(decorationPO.getOrderId());
		agentScheduleVO.setState(constructionSchedulePOs.isEmpty() ? AgentScheduleVO.STATE_EMPTY_STR : AgentScheduleVO.STATE_OK_STR);

		if (constructionPO != null) {
			agentScheduleVO.setPreStartTime(formatTime(constructionPO.getPreStartTime()));
			agentScheduleVO.setPreEndTime(formatTime(constructionPO.getPreEndTime()));
			agentScheduleVO.setStartTime(formatTime(constructionPO.getStartTime()));
			agentScheduleVO.setFinishTime(formatTime(constructionPO.getFinishTime()));
		}

		// 计划完成日当天不算超期, 次日 0 点起才算
		String today = DateUtil.getDateToDateString(new Date(), "yyyy-MM-dd");

		List<AgentScheduleNodeVO> nodes = new ArrayList<AgentScheduleNodeVO>();
		int finished = 0;
		int overdue = 0;

		for (ConstructionSchedulePO constructionSchedulePO : constructionSchedulePOs) {

			AgentScheduleNodeVO agentScheduleNodeVO = new AgentScheduleNodeVO();

			boolean isFinish = constructionSchedulePO.getStatus() == ConstructionSchedulePO.STATUS_FINISH_INT;
			boolean isOverdue = !isFinish && constructionSchedulePO.getPreEndTime() != null && DateUtil.getDateToDateString(constructionSchedulePO.getPreEndTime(), "yyyy-MM-dd").compareTo(today) < 0;

			agentScheduleNodeVO.setName(AgentTextUtil.clean(constructionSchedulePO.getNode() != null ? constructionSchedulePO.getNode().getName() : constructionSchedulePO.getName()));
			agentScheduleNodeVO.setStatus(constructionSchedulePO.getStatus());
			agentScheduleNodeVO.setStatusText(formatScheduleStatus(constructionSchedulePO.getStatus()));
			agentScheduleNodeVO.setPreStartTime(formatTime(constructionSchedulePO.getPreStartTime()));
			agentScheduleNodeVO.setPreEndTime(formatTime(constructionSchedulePO.getPreEndTime()));
			agentScheduleNodeVO.setStartTime(formatTime(constructionSchedulePO.getStartTime()));
			agentScheduleNodeVO.setEndTime(formatTime(constructionSchedulePO.getEndTime()));
			agentScheduleNodeVO.setOverdue(isOverdue);

			if (isFinish) finished++;
			if (isOverdue) overdue++;

			nodes.add(agentScheduleNodeVO);
		}

		agentScheduleVO.setTotal(nodes.size());
		agentScheduleVO.setFinished(finished);
		agentScheduleVO.setOverdue(overdue);
		agentScheduleVO.setNodes(nodes);

		return agentScheduleVO;
	}

	private String queryCompanyName(int company) {

		CompanyPO companyPO = company == 0 ? null : companyDao.get(company);

		return companyPO == null ? null : companyPO.getName();
	}

	private static void addMember(List<AgentMemberVO> members, String duty, UserPO userPO) {

		if (userPO == null) return;

		AgentMemberVO agentMemberVO = new AgentMemberVO();

		agentMemberVO.setDuty(duty);
		agentMemberVO.setName(AgentTextUtil.clean(userPO.getCurrentName()));

		members.add(agentMemberVO);
	}

	private static String formatTime(Date time) {
		return time == null ? null : DateUtil.getDateToDateString(time, "yyyy-MM-dd HH:mm:ss");
	}

	private static String formatStatus(short status) {

		switch (status) {
			case DecorationPO.STATUS_INIT_INT: return "初始";
			case DecorationPO.STATUS_DEPOSIT_INT: return "定金";
			case DecorationPO.STATUS_PROSIGN_INT: return "预签";
			case DecorationPO.STATUS_SIGNED_INT: return "签约";
			case DecorationPO.STATUS_RESIGNED_INT: return "重签";
			case DecorationPO.STATUS_WASTE_INT: return "废单";
			case DecorationPO.STATUS_TERMINATION_INT: return "终止";
			case DecorationPO.STATUS_FINAL_INT: return "决算";
			case DecorationPO.STATUS_COMPLETED_INT: return "完工";
			case DecorationPO.STATUS_APPROVAL_INT: return "待审中";
			case DecorationPO.STATUS_TERMINABLE_INT: return "可终止";
			case DecorationPO.STATUS_PROSIGNTERMINABLE_INT: return "预签可终止";
			case DecorationPO.STATUS_SIGNEDTERMINABLE_INT: return "签约可终止";
			default: return "未知(" + status + ")";
		}
	}

	private static String formatScheduleStatus(short status) {

		switch (status) {
			case ConstructionSchedulePO.STATUS_INIT_INT: return "未开工";
			case ConstructionSchedulePO.STATUS_BEGIN_INT: return "已开工";
			case ConstructionSchedulePO.STATUS_FINISH_INT: return "已完工";
			case ConstructionSchedulePO.STATUS_SALARY_INT: return "已开工"; // 已开放工费但未完工
			default: return "未知(" + status + ")";
		}
	}

}

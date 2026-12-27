/**
 * @File Name		: AgentDecorationAction.java
 * @Package   	: com.fanglin.agent.action
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具装修单查询(只读)
 */

package com.fanglin.agent.action;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.agent.service.AgentDecorationService;
import com.fanglin.agent.vo.AgentDecorationVO;
import com.fanglin.agent.vo.AgentScheduleVO;
import com.fanglin.core.action.BaseAction;
import com.fanglin.log.context.ActionLogContext;

@ParentPackage("base")
@Namespace("/")
@Controller
public class AgentDecorationAction extends BaseAction {

	private static final long serialVersionUID = 20261227L;

	@Autowired
	private AgentDecorationService agentDecorationService;

	private String orderId;

	private AgentDecorationVO decoration;

	private AgentScheduleVO schedule;

	@Action(value = "queryDecorationForAgent", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false", "includeProperties", "errorCode,errorMsg,decoration.*" }) }, params = { "contentType", "text/html" })
	public String queryDecorationForAgent() throws Exception {

		ActionLogContext.bind("agent", orderId, "QUERY");

		decoration = agentDecorationService.queryDecorationForAgent(orderId, authentication());

		return SUCCESS;
	}

	@Action(value = "queryConstructionScheduleForAgent", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false", "includeProperties", "errorCode,errorMsg,schedule.*" }) }, params = { "contentType", "text/html" })
	public String queryConstructionScheduleForAgent() throws Exception {

		ActionLogContext.bind("agent", orderId, "QUERY");

		schedule = agentDecorationService.queryConstructionScheduleForAgent(orderId, authentication());

		return SUCCESS;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public AgentDecorationVO getDecoration() {
		return decoration;
	}

	public AgentScheduleVO getSchedule() {
		return schedule;
	}

}

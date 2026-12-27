/**
 * @File Name		: AgentLoginAction.java
 * @Package   	: com.fanglin.agent.action
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具登录授权: CLI 申请 → 员工在已登录的 ERP 页面输入授权码确认 → CLI 领取令牌
 */

package com.fanglin.agent.action;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.agent.service.AgentAuthService;
import com.fanglin.agent.vo.AgentLoginVO;
import com.fanglin.agent.vo.AgentSessionVO;
import com.fanglin.core.action.BaseAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.utils.IPUtil;

@ParentPackage("base")
@Namespace("/")
@Controller
public class AgentLoginAction extends BaseAction {

	private static final long serialVersionUID = 20261227L;

	private static final String HEADER_TOKEN_STR = "X-Auth-Token";

	@Autowired
	private AgentAuthService agentAuthService;

	private AgentLoginVO agentLogin;

	private AgentSessionVO agentSession;

	@Action(value = "queryAgentSession", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false", "includeProperties", "errorCode,errorMsg,agentSession.*" }) }, params = { "contentType", "text/html" })
	public String queryAgentSession() throws Exception {

		agentSession = agentAuthService.queryAgentSession(authentication());

		return SUCCESS;
	}

	@Action(value = "queryAgentLogin", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false", "includeProperties", "errorCode,errorMsg,agentLogin.*" }) }, params = { "contentType", "text/html" })
	public String queryAgentLogin() throws Exception {

		checkPost();

		agentLogin = agentAuthService.queryAgentLogin(agentLogin, IPUtil.getIpAddr(request));

		return SUCCESS;
	}

	@Action(value = "queryAgentLoginForConfirm", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false", "includeProperties", "errorCode,errorMsg,agentLogin.*" }) }, params = { "contentType", "text/html" })
	public String queryAgentLoginForConfirm() throws Exception {

		checkPost();

		agentLogin = agentAuthService.queryAgentLoginForConfirm(agentLogin);

		return SUCCESS;
	}

	@Action(value = "addAgentLogin", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false", "includeProperties", "errorCode,errorMsg,agentLogin.*" }) }, params = { "contentType", "text/html" })
	public String addAgentLogin() throws Exception {

		checkPost();

		agentLogin = agentAuthService.addAgentLogin(agentLogin, IPUtil.getIpAddr(request));

		return SUCCESS;
	}

	@Action(value = "confirmAgentLogin", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false", "includeProperties", "errorCode,errorMsg" }) }, params = { "contentType", "text/html" })
	public String confirmAgentLogin() throws Exception {

		checkPost();

		// 凭证只认请求头: Cookie 会被跨站请求自动携带, 不能作为授权依据
		agentAuthService.confirmAgentLogin(agentLogin, queryUserId(), request.getHeader(HEADER_TOKEN_STR));

		return SUCCESS;
	}

	@Action(value = "rejectAgentLogin", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false", "includeProperties", "errorCode,errorMsg" }) }, params = { "contentType", "text/html" })
	public String rejectAgentLogin() throws Exception {

		checkPost();

		agentAuthService.rejectAgentLogin(agentLogin, queryUserId());

		return SUCCESS;
	}

	@Action(value = "deleteAgentSession", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false", "includeProperties", "errorCode,errorMsg" }) }, params = { "contentType", "text/html" })
	public String deleteAgentSession() throws Exception {

		agentAuthService.deleteAgentSession(request.getHeader(HEADER_TOKEN_STR));

		return SUCCESS;
	}

	/** 只接受 POST 表单体, 防止 deviceSecret 进入 URL 与访问日志 */
	private void checkPost() {

		if (!"POST".equalsIgnoreCase(request.getMethod()) || request.getQueryString() != null && request.getQueryString().contains("agentLogin")) {
			throw new FLException(110053, "授权码无效或已过期");
		}
	}

	public AgentLoginVO getAgentLogin() {
		return agentLogin;
	}

	public void setAgentLogin(AgentLoginVO agentLogin) {
		this.agentLogin = agentLogin;
	}

	public AgentSessionVO getAgentSession() {
		return agentSession;
	}

}

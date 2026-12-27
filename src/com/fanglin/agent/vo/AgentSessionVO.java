/**
 * @File Name		: AgentSessionVO.java
 * @Package   	: com.fanglin.agent.vo
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具当前会话
 */

package com.fanglin.agent.vo;

import java.io.Serializable;
import java.util.List;

public class AgentSessionVO implements Serializable {

	private static final long serialVersionUID = 1L;

	private String userId;

	private String userName;

	private String companyName;

	private List<AgentCommandVO> commands;

	public AgentSessionVO() {
		super();
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public List<AgentCommandVO> getCommands() {
		return commands;
	}

	public void setCommands(List<AgentCommandVO> commands) {
		this.commands = commands;
	}

}

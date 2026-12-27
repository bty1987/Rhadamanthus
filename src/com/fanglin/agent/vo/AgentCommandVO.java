/**
 * @File Name		: AgentCommandVO.java
 * @Package   	: com.fanglin.agent.vo
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具命令
 */

package com.fanglin.agent.vo;

import java.io.Serializable;

public class AgentCommandVO implements Serializable {

	private static final long serialVersionUID = 1L;

	private String command;

	private String operation;

	private String description;

	private boolean allowed;

	public AgentCommandVO() {
		super();
	}

	public String getCommand() {
		return command;
	}

	public void setCommand(String command) {
		this.command = command;
	}

	public String getOperation() {
		return operation;
	}

	public void setOperation(String operation) {
		this.operation = operation;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean getAllowed() {
		return allowed;
	}

	public void setAllowed(boolean allowed) {
		this.allowed = allowed;
	}

}

/**
 * @File Name		: AgentMemberVO.java
 * @Package   	: com.fanglin.agent.vo
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: 装修单负责人
 */

package com.fanglin.agent.vo;

import java.io.Serializable;

public class AgentMemberVO implements Serializable {

	private static final long serialVersionUID = 1L;

	private String duty;

	private String name;

	public AgentMemberVO() {
		super();
	}

	public String getDuty() {
		return duty;
	}

	public void setDuty(String duty) {
		this.duty = duty;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

}

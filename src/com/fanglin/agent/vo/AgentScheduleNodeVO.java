/**
 * @File Name		: AgentScheduleNodeVO.java
 * @Package   	: com.fanglin.agent.vo
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: 施工节点进度
 */

package com.fanglin.agent.vo;

import java.io.Serializable;

public class AgentScheduleNodeVO implements Serializable {

	private static final long serialVersionUID = 1L;

	private String name;

	private short status;

	private String statusText;

	private String preStartTime;

	private String preEndTime;

	private String startTime;

	private String endTime;

	private boolean overdue;

	public AgentScheduleNodeVO() {
		super();
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public short getStatus() {
		return status;
	}

	public void setStatus(short status) {
		this.status = status;
	}

	public String getStatusText() {
		return statusText;
	}

	public void setStatusText(String statusText) {
		this.statusText = statusText;
	}

	public String getPreStartTime() {
		return preStartTime;
	}

	public void setPreStartTime(String preStartTime) {
		this.preStartTime = preStartTime;
	}

	public String getPreEndTime() {
		return preEndTime;
	}

	public void setPreEndTime(String preEndTime) {
		this.preEndTime = preEndTime;
	}

	public String getStartTime() {
		return startTime;
	}

	public void setStartTime(String startTime) {
		this.startTime = startTime;
	}

	public String getEndTime() {
		return endTime;
	}

	public void setEndTime(String endTime) {
		this.endTime = endTime;
	}

	public boolean getOverdue() {
		return overdue;
	}

	public void setOverdue(boolean overdue) {
		this.overdue = overdue;
	}

}

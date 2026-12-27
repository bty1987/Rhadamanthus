/**
 * @File Name		: AgentScheduleVO.java
 * @Package   	: com.fanglin.agent.vo
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: 装修单施工进度(不含工费/辅料额度)
 */

package com.fanglin.agent.vo;

import java.io.Serializable;
import java.util.List;

public class AgentScheduleVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 有进度数据 */
	public static final String STATE_OK_STR = "ok";

	/** 未生成施工节点(确实没有数据) */
	public static final String STATE_EMPTY_STR = "empty";

	private String orderId;

	private String state;

	private String preStartTime;

	private String preEndTime;

	private String startTime;

	private String finishTime;

	private int total;

	private int finished;

	private int overdue;

	private List<AgentScheduleNodeVO> nodes;

	public AgentScheduleVO() {
		super();
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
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

	public String getFinishTime() {
		return finishTime;
	}

	public void setFinishTime(String finishTime) {
		this.finishTime = finishTime;
	}

	public int getTotal() {
		return total;
	}

	public void setTotal(int total) {
		this.total = total;
	}

	public int getFinished() {
		return finished;
	}

	public void setFinished(int finished) {
		this.finished = finished;
	}

	public int getOverdue() {
		return overdue;
	}

	public void setOverdue(int overdue) {
		this.overdue = overdue;
	}

	public List<AgentScheduleNodeVO> getNodes() {
		return nodes;
	}

	public void setNodes(List<AgentScheduleNodeVO> nodes) {
		this.nodes = nodes;
	}

}

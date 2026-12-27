/**
 * @File Name		: AgentDecorationVO.java
 * @Package   	: com.fanglin.agent.vo
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: 装修单基本信息(字段白名单, 不含电话/证件/收款)
 */

package com.fanglin.agent.vo;

import java.io.Serializable;
import java.util.List;

public class AgentDecorationVO implements Serializable {

	private static final long serialVersionUID = 1L;

	private String orderId;

	private short status;

	private String statusText;

	private String companyName;

	private String conpanyName;

	private String customerName;

	private String villageName;

	private String houseNumber;

	private String designDeptName;

	private String createTime;

	private String contractTime;

	private String terminalTime;

	private List<AgentMemberVO> members;

	public AgentDecorationVO() {
		super();
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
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

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getConpanyName() {
		return conpanyName;
	}

	public void setConpanyName(String conpanyName) {
		this.conpanyName = conpanyName;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getVillageName() {
		return villageName;
	}

	public void setVillageName(String villageName) {
		this.villageName = villageName;
	}

	public String getHouseNumber() {
		return houseNumber;
	}

	public void setHouseNumber(String houseNumber) {
		this.houseNumber = houseNumber;
	}

	public String getDesignDeptName() {
		return designDeptName;
	}

	public void setDesignDeptName(String designDeptName) {
		this.designDeptName = designDeptName;
	}

	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public String getContractTime() {
		return contractTime;
	}

	public void setContractTime(String contractTime) {
		this.contractTime = contractTime;
	}

	public String getTerminalTime() {
		return terminalTime;
	}

	public void setTerminalTime(String terminalTime) {
		this.terminalTime = terminalTime;
	}

	public List<AgentMemberVO> getMembers() {
		return members;
	}

	public void setMembers(List<AgentMemberVO> members) {
		this.members = members;
	}

}

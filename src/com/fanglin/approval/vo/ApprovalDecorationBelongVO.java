package com.fanglin.approval.vo;

import java.util.List;

public class ApprovalDecorationBelongVO implements java.io.Serializable {
	
	private static final long serialVersionUID = 1563024899730580677L;

	private Integer adbId;
	
	private Long aid;
	
	private String orderId;
	
	private Short belongType;

	private Short mergeFlag;

	private Long ccid;

	private List<ApprovalDecorationBelongItemVO> originals; // 变更前归属, 仅查询展示用

	private List<ApprovalDecorationBelongItemVO> items; // 变更后归属, 仅查询展示用

	public Integer getAdbId() {
		return adbId;
	}

	public void setAdbId(Integer adbId) {
		this.adbId = adbId;
	}

	public Long getAid() {
		return this.aid;
	}

	public void setAid(Long aid) {
		this.aid = aid;
	}

	public String getOrderId() {
		return this.orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public Short getBelongType() {
		return this.belongType;
	}

	public void setBelongType(Short belongType) {
		this.belongType = belongType;
	}

	public Short getMergeFlag() {
		return this.mergeFlag;
	}

	public void setMergeFlag(Short mergeFlag) {
		this.mergeFlag = mergeFlag;
	}

	public Long getCcid() {
		return ccid;
	}

	public void setCcid(Long ccid) {
		this.ccid = ccid;
	}

	public List<ApprovalDecorationBelongItemVO> getOriginals() {
		return originals;
	}

	public void setOriginals(List<ApprovalDecorationBelongItemVO> originals) {
		this.originals = originals;
	}

	public List<ApprovalDecorationBelongItemVO> getItems() {
		return items;
	}

	public void setItems(List<ApprovalDecorationBelongItemVO> items) {
		this.items = items;
	}

}

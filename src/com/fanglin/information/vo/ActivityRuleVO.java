package com.fanglin.information.vo;

import java.sql.Timestamp;

public class ActivityRuleVO implements java.io.Serializable {

	private static final long serialVersionUID = 7183649205317746258L;

	private Long arId;

	private Long aid;

	private Short ruleType; // 规则类型 1:签约赠 2:预存每满 3:预存阶梯 4:场外款并入

	private Long asid; // 奖品(awardstock.asId)

	private Long threshold; // 阶梯门槛(厘, 预存阶梯行生效)

	private Long perAmount; // 每满金额(厘, 预存每满行生效)

	private Integer tickets; // 赠券张数

	private Integer maxTickets; // 封顶张数(0=不封顶)

	private Integer sort; // 排序

	private Short status; // 启用状态 0:启用 1:停用

	private Short atttype; // 签单类型分档: 空=通用不限(专用优先,通用兜底), 值=仅该decoration.type的单适用

	private Timestamp createTime;

	private String awardStockName; // 奖品名称(awardstock.name, 展示用非映射字段)

	public ActivityRuleVO() {
		super();
	}

	public Long getArId() {
		return arId;
	}

	public void setArId(Long arId) {
		this.arId = arId;
	}

	public Long getAid() {
		return aid;
	}

	public void setAid(Long aid) {
		this.aid = aid;
	}

	public Short getRuleType() {
		return ruleType;
	}

	public void setRuleType(Short ruleType) {
		this.ruleType = ruleType;
	}

	public Long getAsid() {
		return asid;
	}

	public void setAsid(Long asid) {
		this.asid = asid;
	}

	public Long getThreshold() {
		return threshold;
	}

	public void setThreshold(Long threshold) {
		this.threshold = threshold;
	}

	public Long getPerAmount() {
		return perAmount;
	}

	public void setPerAmount(Long perAmount) {
		this.perAmount = perAmount;
	}

	public Integer getTickets() {
		return tickets;
	}

	public void setTickets(Integer tickets) {
		this.tickets = tickets;
	}

	public Integer getMaxTickets() {
		return maxTickets;
	}

	public void setMaxTickets(Integer maxTickets) {
		this.maxTickets = maxTickets;
	}

	public Integer getSort() {
		return sort;
	}

	public void setSort(Integer sort) {
		this.sort = sort;
	}

	public Short getStatus() {
		return status;
	}

	public void setStatus(Short status) {
		this.status = status;
	}

	public Short getAtttype() {
		return atttype;
	}

	public void setAtttype(Short atttype) {
		this.atttype = atttype;
	}

	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public String getAwardStockName() {
		return awardStockName;
	}

	public void setAwardStockName(String awardStockName) {
		this.awardStockName = awardStockName;
	}
}

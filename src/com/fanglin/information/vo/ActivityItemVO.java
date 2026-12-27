package com.fanglin.information.vo;

import java.sql.Timestamp;

public class ActivityItemVO implements java.io.Serializable {

	private static final long serialVersionUID = 2606014203338812720L;

	private Long aiid;

	private Long aid;

	private Long asid;

	private String activity;

	private String name;

	private Short type;

	private Integer money;

	private Integer integral;

	private Integer stockNum; // 奖品剩余库存(毫→tranargs转张, 展示用非映射字段)
	private Short level; // 资格层级 0:普通(申领可见) 1:管理专用(仅添加活动物品功能可见)
	private Timestamp startTime; // 物品有效期起(阶梯奖品type=30, 优先级高于活动窗口)
	private Timestamp endTime; // 物品有效期止(同上)
	private Integer orderLimit; // 每单上限(件, 限量物品type=31用)

	private Integer price; // 价格(厘, 维护展示用)

	private Integer freight; // 运费(厘, 维护展示用)

	private Short status; // 启用状态 0:启用 1:禁用

	private Integer unitPrice; // 奖品库单价(awardstock.unitPrice, 厘, 展示用非映射字段; 31限量物品申领金额取该值)

	private Long bid; // 关联品牌(限量券type=30用, 空=不限品牌)

	private String brandName; // 关联品牌名称(展示用非映射字段)

	public ActivityItemVO() {
		super();
	}

	public Long getAiid() {
		return aiid;
	}

	public void setAiid(Long aiid) {
		this.aiid = aiid;
	}

	public Long getAid() {
		return aid;
	}

	public void setAid(Long aid) {
		this.aid = aid;
	}

	public Long getAsid() {
		return asid;
	}

	public void setAsid(Long asid) {
		this.asid = asid;
	}

	public String getActivity() {
		return activity;
	}

	public void setActivity(String activity) {
		this.activity = activity;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Short getType() {
		return type;
	}

	public void setType(Short type) {
		this.type = type;
	}

	public Integer getMoney() {
		return money;
	}

	public void setMoney(Integer money) {
		this.money = money;
	}

	public Integer getIntegral() {
		return integral;
	}

	public void setIntegral(Integer integral) {
		this.integral = integral;
	}

	public Integer getStockNum() {
		return stockNum;
	}

	public void setStockNum(Integer stockNum) {
		this.stockNum = stockNum;
	}

	public Short getLevel() {
		return level;
	}

	public void setLevel(Short level) {
		this.level = level;
	}

	public Timestamp getStartTime() {
		return startTime;
	}

	public void setStartTime(Timestamp startTime) {
		this.startTime = startTime;
	}

	public Timestamp getEndTime() {
		return endTime;
	}

	public void setEndTime(Timestamp endTime) {
		this.endTime = endTime;
	}

	public Integer getOrderLimit() {
		return orderLimit;
	}

	public void setOrderLimit(Integer orderLimit) {
		this.orderLimit = orderLimit;
	}

	public Integer getPrice() {
		return price;
	}

	public void setPrice(Integer price) {
		this.price = price;
	}

	public Integer getFreight() {
		return freight;
	}

	public void setFreight(Integer freight) {
		this.freight = freight;
	}

	public Integer getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(Integer unitPrice) {
		this.unitPrice = unitPrice;
	}

	public Short getStatus() {
		return status;
	}

	public void setStatus(Short status) {
		this.status = status;
	}

	public Long getBid() {
		return bid;
	}

	public void setBid(Long bid) {
		this.bid = bid;
	}

	public String getBrandName() {
		return brandName;
	}

	public void setBrandName(String brandName) {
		this.brandName = brandName;
	}

}

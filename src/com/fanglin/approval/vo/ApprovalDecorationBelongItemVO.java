package com.fanglin.approval.vo;

public class ApprovalDecorationBelongItemVO implements java.io.Serializable {

	private static final long serialVersionUID = 1942560918558612661L;

	private Integer adbiId;

	private Integer adbId;

	private String orderId;

	private String userId;

	private String userName; // 以下三项仅查询展示用, 非映射字段

	private String deptName;

	private String regionName;

	private Integer bdid;

	private Integer brid;

	private Integer rate;

	private Short defaultFlag;

	public Integer getAdbiId() {
		return adbiId;
	}

	public void setAdbiId(Integer adbiId) {
		this.adbiId = adbiId;
	}

	public Integer getAdbId() {
		return adbId;
	}

	public void setAdbId(Integer adbId) {
		this.adbId = adbId;
	}

	public String getOrderId() {
		return this.orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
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

	public String getDeptName() {
		return deptName;
	}

	public void setDeptName(String deptName) {
		this.deptName = deptName;
	}

	public String getRegionName() {
		return regionName;
	}

	public void setRegionName(String regionName) {
		this.regionName = regionName;
	}

	public Integer getBdid() {
		return bdid;
	}

	public void setBdid(Integer bdid) {
		this.bdid = bdid;
	}

	public Integer getBrid() {
		return brid;
	}

	public void setBrid(Integer brid) {
		this.brid = brid;
	}

	public Integer getRate() {
		return rate;
	}

	public void setRate(Integer rate) {
		this.rate = rate;
	}

	public Short getDefaultFlag() {
		return this.defaultFlag;
	}

	public void setDefaultFlag(Short defaultFlag) {
		this.defaultFlag = defaultFlag;
	}

}
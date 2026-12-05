package com.fanglin.common.vo;

public class DAccessTokenVO implements java.io.Serializable {

	private static final long serialVersionUID = -859413617235576784L;

	private Long datId;
	
	private String accesstoken;
	
	private Long operateTime;

	public Long getDatId() {
		return this.datId;
	}

	public void setDatId(Long datId) {
		this.datId = datId;
	}

	public String getAccesstoken() {
		return this.accesstoken;
	}

	public void setAccesstoken(String accesstoken) {
		this.accesstoken = accesstoken;
	}

	public Long getOperateTime() {
		return this.operateTime;
	}

	public void setOperateTime(Long operateTime) {
		this.operateTime = operateTime;
	}

}
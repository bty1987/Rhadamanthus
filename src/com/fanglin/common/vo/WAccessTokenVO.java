package com.fanglin.common.vo;

public class WAccessTokenVO implements java.io.Serializable {

	private static final long serialVersionUID = -4165744541109754699L;

	private Long watId;
	
	private String accesstoken;
	
	private Long operateTime;

	public Long getWatId() {
		return this.watId;
	}

	public void setWatId(Long watId) {
		this.watId = watId;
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
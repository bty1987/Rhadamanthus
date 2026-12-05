package com.fanglin.common.vo;

public class DJsapiTicketVO implements java.io.Serializable {

	private static final long serialVersionUID = -8780310391096195927L;

	private Long djtId;
	
	private String jsapi;
	
	private Long operateTime;

	public Long getDjtId() {
		return this.djtId;
	}

	public void setDjtId(Long djtId) {
		this.djtId = djtId;
	}

	public String getJsapi() {
		return this.jsapi;
	}

	public void setJsapi(String jsapi) {
		this.jsapi = jsapi;
	}

	public Long getOperateTime() {
		return this.operateTime;
	}

	public void setOperateTime(Long operateTime) {
		this.operateTime = operateTime;
	}

}
package com.fanglin.common.vo;

public class WJsapiTicketVO implements java.io.Serializable {

	private static final long serialVersionUID = -6868938302843369321L;

	private Long wjtId;
	
	private String jsapiticket;
	
	private Long operateTime;

	public Long getWjtId() {
		return this.wjtId;
	}

	public void setWjtId(Long wjtId) {
		this.wjtId = wjtId;
	}

	public String getJsapiticket() {
		return this.jsapiticket;
	}

	public void setJsapiticket(String jsapiticket) {
		this.jsapiticket = jsapiticket;
	}

	public Long getOperateTime() {
		return this.operateTime;
	}

	public void setOperateTime(Long operateTime) {
		this.operateTime = operateTime;
	}

}
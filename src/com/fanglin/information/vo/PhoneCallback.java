/**
 * @File Name		: PhoneCallback.java
 * @Package   	: com.fanglin.information.vo
 * @Version		: 1.0
 * @Date			: 2017-8-27
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.information.vo;

import java.io.Serializable;

public class PhoneCallback implements Serializable{
	
	private static final long serialVersionUID = -8087293550007679438L;
	
	private Long pcid;

	private String orderId;
	
	private String caller;
	
	private String callee;
	
	private String callbackId;
	
	private String key;
	
	private String code;
	
	private Long startTime;
	
	private Long endTime;
	
	private Short stopReason;
	
	private Long ti;
	
	private String au;
	
	private String createrId;

	public Long getPcid() {
		return pcid;
	}

	public void setPcid(Long pcid) {
		this.pcid = pcid;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public String getCaller() {
		return caller;
	}

	public void setCaller(String caller) {
		this.caller = caller;
	}

	public String getCallee() {
		return callee;
	}

	public void setCallee(String callee) {
		this.callee = callee;
	}

	public String getCallbackId() {
		return callbackId;
	}

	public void setCallbackId(String callbackId) {
		this.callbackId = callbackId;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public Long getStartTime() {
		return startTime;
	}

	public void setStartTime(Long startTime) {
		this.startTime = startTime;
	}

	public Long getEndTime() {
		return endTime;
	}

	public void setEndTime(Long endTime) {
		this.endTime = endTime;
	}

	public Short getStopReason() {
		return stopReason;
	}

	public void setStopReason(Short stopReason) {
		this.stopReason = stopReason;
	}

	public Long getTi() {
		return ti;
	}

	public void setTi(Long ti) {
		this.ti = ti;
	}

	public String getAu() {
		return au;
	}

	public void setAu(String au) {
		this.au = au;
	}

	public String getCreaterId() {
		return createrId;
	}

	public void setCreaterId(String createrId) {
		this.createrId = createrId;
	}
	
}

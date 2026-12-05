/**
 * @File Name		: DDConfigVO.java
 * @Package   	: com.fanglin.common.vo
 * @Version		: 1.0
 * @Date			: 2016-5-2
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.vo;

import java.io.Serializable;

public class DDConfigVO implements Serializable{

	private static final long serialVersionUID = -7520787674537967303L;
	
	private String signature;
	
	private String nonceStr;
	
	private long timeStamp;
	
	private String corpId;
	
	private String url;
	
	private String query;
	
	private String company;

	public DDConfigVO() {
		super();
	}

	public DDConfigVO(String signature, String nonceStr, long timeStamp, String corpId) {
		super();
		this.signature = signature;
		this.nonceStr = nonceStr;
		this.timeStamp = timeStamp;
		this.corpId = corpId;
	}

	public String getSignature() {
		return signature;
	}

	public void setSignature(String signature) {
		this.signature = signature;
	}

	public String getNonceStr() {
		return nonceStr;
	}

	public void setNonceStr(String nonceStr) {
		this.nonceStr = nonceStr;
	}

	public long getTimeStamp() {
		return timeStamp;
	}

	public void setTimeStamp(long timeStamp) {
		this.timeStamp = timeStamp;
	}

	public String getCorpId() {
		return corpId;
	}

	public void setCorpId(String corpId) {
		this.corpId = corpId;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getQuery() {
		return query;
	}

	public void setQuery(String query) {
		this.query = query;
	}
	
	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

	public void setConfig(String signature, String nonceStr, long timeStamp, String corpId){
		this.signature = signature;
		this.nonceStr = nonceStr;
		this.timeStamp = timeStamp;
		this.corpId = corpId;
	}
	
}

/**
 * @File Name		: OPaymentResult.java
 * @Package   	: com.fanglin.common.bean
 * @Version		: 1.0
 * @Date			: 2017-8-18
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.bean;

import java.io.Serializable;

public class OPaymentResult implements Serializable {

	private static final long serialVersionUID = -2309049502471570431L;
	
	private String payinfo;
	
	private String tokenId;

	public String getPayinfo() {
		return payinfo;
	}

	public void setPayinfo(String payinfo) {
		this.payinfo = payinfo;
	}

	public String getTokenId() {
		return tokenId;
	}

	public void setTokenId(String tokenId) {
		this.tokenId = tokenId;
	}

}

/**
 * @File Name		: WPaymentResult.java
 * @Package   	: com.fanglin.common.bean
 * @Version		: 1.0
 * @Date			: 2016-6-12
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.bean;

public class WPaymentResult {
	
	private String returnCode;
	
	private String returnMsg;

	public WPaymentResult() {
		super();
	}

	public WPaymentResult(String returnCode, String returnMsg) {
		super();
		this.returnCode = returnCode;
		this.returnMsg = returnMsg;
	}

	public String getReturnCode() {
		return returnCode;
	}

	public void setReturnCode(String returnCode) {
		this.returnCode = returnCode;
	}

	public String getReturnMsg() {
		return returnMsg;
	}

	public void setReturnMsg(String returnMsg) {
		this.returnMsg = returnMsg;
	}
	
}

/**
 * Title: PaymentVO
 * Description:
 * Copyright: Copyright (c) 2013 All rights reserved.
 * Company: BTY
 * @author bty1987
 *
 */

package com.fanglin.common.bean;

import java.io.Serializable;

public class Payment implements Serializable {

	private static final long serialVersionUID = -4900471974953513592L;
	
	private String orderId;

	private Float balance;
	
	private Float recharge;
	
	private String type;
	
	private String paymentType;
	
	private String collectTime;
	
	public Payment(){
		super();
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public Float getBalance(){
		return balance;
	}

	public void setBalance(Float balance){
		this.balance = balance;
	}

	public Float getRecharge(){
		return recharge;
	}

	public void setRecharge(Float recharge){
		this.recharge = recharge;
	}

	public String getType(){
		return type;
	}

	public void setType(String type){
		this.type = type;
	}

	public String getPaymentType(){
		return paymentType;
	}

	public void setPaymentType(String paymentType){
		this.paymentType = paymentType;
	}

	public String getCollectTime(){
		return collectTime;
	}

	public void setCollectTime(String collectTime){
		this.collectTime = collectTime;
	}

}

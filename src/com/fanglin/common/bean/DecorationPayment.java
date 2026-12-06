/**
 * @File Name		: QuotationVO
 * @Package   	: com.fanglin.vo
 * @Version		: 1.0
 * @Date			: 2014-9-27
 * @Copyright	: Copyright Creators 2014
 * @Author		: mzy
 * @Email			: 
 * @Describing	: 
 */

package com.fanglin.common.bean;

import java.io.Serializable;

public class DecorationPayment implements Serializable {

	private static final long serialVersionUID = -7115796614926071930L;

	private Long dpid;
	
	private String orderId;
	
	private String paymentType;
	
	private String paymentStatus;
	
	private String collectTime;
	
	private Float referMoney;
	
	private Float coupon;
	
	private String couponInfo;
	
	private String xml;
	
	public Long getDpid() {
		return dpid;
	}

	public void setDpid(Long dpid) {
		this.dpid = dpid;
	}

	public String getOrderId(){
		return orderId;
	}

	public void setOrderId(String orderId){
		this.orderId = orderId;
	}

	public String getPaymentType(){
		return paymentType;
	}

	public void setPaymentType(String paymentType){
		this.paymentType = paymentType;
	}

	public String getPaymentStatus(){
		return paymentStatus;
	}

	public void setPaymentStatus(String paymentStatus){
		this.paymentStatus = paymentStatus;
	}

	public String getCollectTime(){
		return collectTime;
	}

	public void setCollectTime(String collectTime){
		this.collectTime = collectTime;
	}

	public Float getReferMoney(){
		return referMoney;
	}

	public void setReferMoney(Float referMoney){
		this.referMoney = referMoney;
	}

	public Float getCoupon(){
		return coupon;
	}

	public void setCoupon(Float coupon){
		this.coupon = coupon;
	}

	public String getCouponInfo(){
		return couponInfo;
	}

	public void setCouponInfo(String couponInfo){
		this.couponInfo = couponInfo;
	}

	public String getXml() {
		return xml;
	}

	public void setXml(String xml) {
		this.xml = xml;
	}

}

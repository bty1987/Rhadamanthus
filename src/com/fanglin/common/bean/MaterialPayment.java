/**
 * @File Name		: MaterialPaymentVO.java
 * @Package   	: com.fanglin.vo.materialOrder
 * @Version		: 1.0
 * @Date			: 2014-10-7
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.bean;

import java.io.Serializable;

public class MaterialPayment implements Serializable{
	
	private static final long serialVersionUID = 1620751041803482289L;

	private Long mpId;
	
	private String no;
	
	private String orderId;
	
	private Integer paymentType;
	
	private Integer paymentStatus;
	
	private String category;
	
	private String brand;
	
	private String collectTime;
	
	private Float referMoney;
	
	private Float coupon;
	
	private String couponInfo;
	
	private String xml;
	
	public Long getMpId(){
		return mpId;
	}

	public void setMpId(Long mpId){
		this.mpId = mpId;
	}

	public String getNo() {
		return no;
	}

	public void setNo(String no) {
		this.no = no;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public Integer getPaymentType(){
		return paymentType;
	}

	public void setPaymentType(Integer paymentType){
		this.paymentType = paymentType;
	}

	public Integer getPaymentStatus(){
		return paymentStatus;
	}

	public void setPaymentStatus(Integer paymentStatus){
		this.paymentStatus = paymentStatus;
	}

	public String getCollectTime(){
		return collectTime;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getBrand() {
		return brand;
	}

	public void setBrand(String brand) {
		this.brand = brand;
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

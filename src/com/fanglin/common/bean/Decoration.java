/**
 * @File Name		: QuotationTemplatePO.java
 * @Package 	: com.fanglin.entity
 * @Version		: 1.0
 * @Date			: 2014-7-26
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.bean;

import java.io.Serializable;

public class Decoration implements Serializable {

	private static final long serialVersionUID = 6937414388292009910L;

	private Long did;
	
	private String orderId;
	
	private String houseNumber;
	
	private String houseType;
	
	private String houseClass;
	
	private String apartmentType;
	
	private Float houseArea;
	
	private Float freeArea;
	
	private String notSalesmanName;
	
	private String notSalesmanPhone;
	
	private String notSalesmanContent;
	
	private String backOrderName;
	
	private String backOrderPhone;
	
	private String backOrderContent;
	
	private String contractCode;
	
	private String contractTime;
	
	private String contractUserId;
	
	private String measureTime;
	
	private String depositTime;
	
	private String createTime;
	
	private String status;
	
	private String projectStatus;
	
	private String paymentStatus;
	
	private Integer otherStatus;
	
	private Integer orderType = 1;
	
	private Float orderTotalPrice;

	private Integer calQuotationsFlag;
	
	private String orderActivityGifts;
	
	private Integer approveStatus;
	
	private Float notSalesmanRate = 0f;
	
	private String salesmanType = "守园";
	
	private Customer customer;
	
	private Village village;
	
	private User designer;
	
	private Short defaultFlag;
	
	private Short memberFlag;
	
	public Long getDid() {
		return did;
	}

	public void setDid(Long did) {
		this.did = did;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId){
		this.orderId = orderId;
	}

	public String getHouseNumber(){
		return houseNumber;
	}

	public void setHouseNumber(String houseNumber){
		this.houseNumber = houseNumber;
	}

	public String getHouseType(){
		return houseType;
	}

	public void setHouseType(String houseType){
		this.houseType = houseType;
	}

	public String getHouseClass(){
		return houseClass;
	}

	public void setHouseClass(String houseClass){
		this.houseClass = houseClass;
	}

	public String getApartmentType(){
		return apartmentType;
	}

	public void setApartmentType(String apartmentType){
		this.apartmentType = apartmentType;
	}

	public Float getHouseArea(){
		return houseArea;
	}

	public void setHouseArea(Float houseArea){
		this.houseArea = houseArea;
	}

	public String getNotSalesmanPhone(){
		return notSalesmanPhone;
	}

	public void setNotSalesmanPhone(String notSalesmanPhone){
		this.notSalesmanPhone = notSalesmanPhone;
	}

	public String getNotSalesmanContent(){
		return notSalesmanContent;
	}

	public void setNotSalesmanContent(String notSalesmanContent){
		this.notSalesmanContent = notSalesmanContent;
	}

	public String getBackOrderPhone(){
		return backOrderPhone;
	}

	public void setBackOrderPhone(String backOrderPhone){
		this.backOrderPhone = backOrderPhone;
	}

	public String getBackOrderContent(){
		return backOrderContent;
	}

	public void setBackOrderContent(String backOrderContent){
		this.backOrderContent = backOrderContent;
	}

	public String getContractCode(){
		return contractCode;
	}

	public void setContractCode(String contractCode){
		this.contractCode = contractCode;
	}
	
	public String getContractUserId() {
		return contractUserId;
	}

	public void setContractUserId(String contractUserId) {
		this.contractUserId = contractUserId;
	}

	public String getMeasureTime(){
		return measureTime;
	}

	public void setMeasureTime(String measureTime){
		this.measureTime = measureTime;
	}

	public String getDepositTime() {
		return depositTime;
	}

	public void setDepositTime(String depositTime) {
		this.depositTime = depositTime;
	}

	public String getCreateTime(){
		return createTime;
	}

	public void setCreateTime(String createTime){
		this.createTime = createTime;
	}

	public String getStatus(){
		return status;
	}

	public void setStatus(String status){
		this.status = status;
	}

	public String getProjectStatus(){
		return projectStatus;
	}

	public void setProjectStatus(String projectStatus){
		this.projectStatus = projectStatus;
	}

	public String getPaymentStatus(){
		return paymentStatus;
	}

	public void setPaymentStatus(String paymentStatus){
		this.paymentStatus = paymentStatus;
	}

	public void setNotSalesmanName(String notSalesmanName){
		this.notSalesmanName = notSalesmanName;
	}

	public String getNotSalesmanName(){
		return notSalesmanName;
	}

	public void setBackOrderName(String backOrderName){
		this.backOrderName = backOrderName;
	}

	public String getBackOrderName(){
		return backOrderName;
	}

	public void setOrderType(Integer orderType){
		this.orderType = orderType;
	}

	public Integer getOrderType(){
		return orderType;
	}

	public void setContractTime(String contractTime){
		this.contractTime = contractTime;
	}

	public String getContractTime(){
		return contractTime;
	}

	public void setOrderTotalPrice(Float orderTotalPrice){
		this.orderTotalPrice = orderTotalPrice;
	}

	public Float getOrderTotalPrice(){
		return orderTotalPrice;
	}

	public void setCalQuotationsFlag(Integer calQuotationsFlag){
		this.calQuotationsFlag = calQuotationsFlag;
	}

	public Integer getCalQuotationsFlag(){
		return calQuotationsFlag;
	}
	
	public void setOrderActivityGifts(String orderActivityGifts){
		this.orderActivityGifts = orderActivityGifts;
	}
	
	public String getOrderActivityGifts(){
		return orderActivityGifts;
	}
	
	public void setFreeArea(Float freeArea){
		this.freeArea = freeArea;
	}
	
	public Float getFreeArea(){
		return freeArea;
	}
	
    public Integer getApproveStatus(){
        return approveStatus;
    }
    
    public void setApproveStatus(Integer approveStatus){
        this.approveStatus = approveStatus;
    }
    
	public void setNotSalesmanRate(Float notSalesmanRate){
		this.notSalesmanRate = notSalesmanRate;
	}
	
	public Float getNotSalesmanRate(){
		return notSalesmanRate;
	}
	
	public void setSalesmanType(String salesmanType){
		this.salesmanType = salesmanType;
	}
	
	public String getSalesmanType(){
		return salesmanType;
	}
	
	public Integer getOtherStatus(){
		return otherStatus;
	}

	public void setOtherStatus(Integer otherStatus){
		this.otherStatus = otherStatus;
	}

	public Customer getCustomer() {
		return customer;
	}

	public void setCustomer(Customer customer) {
		this.customer = customer;
	}

	public Village getVillage() {
		return village;
	}

	public void setVillage(Village village) {
		this.village = village;
	}

	public User getDesigner() {
		return designer;
	}

	public void setDesigner(User designer) {
		this.designer = designer;
	}

	public Short getDefaultFlag() {
		return defaultFlag;
	}

	public void setDefaultFlag(Short defaultFlag) {
		this.defaultFlag = defaultFlag;
	}

	public Short getMemberFlag() {
		return memberFlag;
	}

	public void setMemberFlag(Short memberFlag) {
		this.memberFlag = memberFlag;
	}

}

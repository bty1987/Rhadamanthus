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

public class ServicePayment implements Serializable{
	
	private static final long serialVersionUID = -551673492748934965L;

	private Long spid;
	
	private String orderId;
	
	private Integer type;
	
	private Integer status;
	
	private String collectTime;
	
	private Float serviceMoney;
	
	private Float advanceMoney;
	
	private String xml;

	public Long getSpid() {
		return spid;
	}

	public void setSpid(Long spid) {
		this.spid = spid;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getCollectTime() {
		return collectTime;
	}

	public void setCollectTime(String collectTime) {
		this.collectTime = collectTime;
	}

	public Float getServiceMoney() {
		return serviceMoney;
	}

	public void setServiceMoney(Float serviceMoney) {
		this.serviceMoney = serviceMoney;
	}

	public Float getAdvanceMoney() {
		return advanceMoney;
	}

	public void setAdvanceMoney(Float advanceMoney) {
		this.advanceMoney = advanceMoney;
	}

	public String getXml() {
		return xml;
	}

	public void setXml(String xml) {
		this.xml = xml;
	}

}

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

public class Payment implements Serializable{
	
	private static final long serialVersionUID = -918576081163375507L;
	
	private String no;
	
	private String orderId;
	
	private String unionId;

	private String name;
	
	private String money;
	
	private String comment;
	
	private Short type; // 0: information.vpayment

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

	public String getUnionId() {
		return unionId;
	}

	public void setUnionId(String unionId) {
		this.unionId = unionId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getMoney() {
		return money;
	}

	public void setMoney(String money) {
		this.money = money;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public Short getType() {
		return type;
	}

	public void setType(Short type) {
		this.type = type;
	}
	
}

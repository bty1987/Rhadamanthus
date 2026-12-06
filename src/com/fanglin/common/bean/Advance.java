/**
 * @File Name		: Advance.java
 * @Package   	: com.fanglin.common.bean
 * @Version		: 1.0
 * @Date			: 2016-7-4
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.bean;

import java.io.Serializable;

public class Advance implements Serializable{
	
	private static final long serialVersionUID = -3682374445726548428L;
	
	private String no;
	
	private String name;

	private Float balance;
	
	private Float materialBalance;
	
	private Float zhenglinBalance;
	
	private Float projectBalance;

	public String getNo() {
		return no;
	}

	public void setNo(String no) {
		this.no = no;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Float getBalance() {
		return balance;
	}

	public void setBalance(Float balance) {
		this.balance = balance;
	}

	public Float getMaterialBalance() {
		return materialBalance;
	}

	public void setMaterialBalance(Float materialBalance) {
		this.materialBalance = materialBalance;
	}

	public Float getZhenglinBalance() {
		return zhenglinBalance;
	}

	public void setZhenglinBalance(Float zhenglinBalance) {
		this.zhenglinBalance = zhenglinBalance;
	}

	public Float getProjectBalance() {
		return projectBalance;
	}

	public void setProjectBalance(Float projectBalance) {
		this.projectBalance = projectBalance;
	}

}

/**
 * @File Name		: WXOpenUnionPO.java
 * @Package   	: com.fanglin.common.po
 * @Version		: 1.0
 * @Date			: 2017-6-1
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.vo;

public class WXOpenUnionVO implements java.io.Serializable {

	private static final long serialVersionUID = 7950036780869541998L;

	private Long wouId;
	
	private String unionId;
	
	private String openId;
	
	private Short type;
	
	private String company;

	public Long getWouId() {
		return wouId;
	}

	public void setWouId(Long wouId) {
		this.wouId = wouId;
	}

	public String getUnionId() {
		return unionId;
	}

	public void setUnionId(String unionId) {
		this.unionId = unionId;
	}

	public String getOpenId() {
		return openId;
	}

	public void setOpenId(String openId) {
		this.openId = openId;
	}

	public Short getType() {
		return type;
	}

	public void setType(Short type) {
		this.type = type;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

}

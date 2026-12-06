/**
 * @File Name		: Notice.java
 * @Package   	: com.fanglin.information.vo
 * @Version		: 1.0
 * @Date			: 2018-11-16
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.information.vo;

import java.io.Serializable;

public class ServiceSchedule implements Serializable {

	private static final long serialVersionUID = -8989133175555093642L;

	private String unionId;

	private String name;

	private String orderId;

	private String content;

	private String time;

	private Short type;

	private String url;

	private String miniprogram;

	private String company;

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

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getTime() {
		return time;
	}

	public void setTime(String time) {
		this.time = time;
	}

	public Short getType() {
		return type;
	}

	public void setType(Short type) {
		this.type = type;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getMiniprogram() {
		return miniprogram;
	}

	public void setMiniprogram(String miniprogram) {
		this.miniprogram = miniprogram;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

}

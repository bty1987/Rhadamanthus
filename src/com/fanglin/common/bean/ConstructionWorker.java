/**
 * @File Name		: ConstructionWorker.java
 * @Package   	: com.fanglin.construction.vo
 * @Version		: 1.0
 * @Date			: 2016-7-8
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.bean;

public class ConstructionWorker {
	
	private Long wId;
	
	private String name;
	
	private String phone;
	
	private String duty;
	
	private Integer schedule;

	public ConstructionWorker() {
		super();
	}

	public ConstructionWorker(String name, String phone) {
		this.name = name;
		this.phone = phone;
	}

	public ConstructionWorker(String name, String phone, String duty, Integer schedule) {
		this.name = name;
		this.phone = phone;
		this.duty = duty;
		this.schedule = schedule;
	}

	public ConstructionWorker(Long wId, String name, String phone) {
		this.wId = wId;
		this.name = name;
		this.phone = phone;
	}

	public Long getwId() {
		return wId;
	}

	public void setwId(Long wId) {
		this.wId = wId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getDuty() {
		return duty;
	}

	public void setDuty(String duty) {
		this.duty = duty;
	}

	public Integer getSchedule() {
		return schedule;
	}

	public void setSchedule(Integer schedule) {
		this.schedule = schedule;
	}
	
}

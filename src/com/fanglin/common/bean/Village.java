package com.fanglin.common.bean;

import java.io.Serializable;

public class Village implements Serializable {

	private static final long serialVersionUID = -9201973787666596407L;

	private Integer vId;

	private String villageId;

	private String villageName;

	private String developer;

	private String salesPhone;

	private String deliveryTime;

	public Integer getvId() {
		return vId;
	}

	public void setvId(Integer vId) {
		this.vId = vId;
	}

	public String getVillageId(){
		return villageId;
	}

	public void setVillageId(String villageId){
		this.villageId = villageId;
	}

	public String getVillageName(){
		return villageName;
	}

	public void setVillageName(String villageName){
		this.villageName = villageName;
	}

	public String getDeveloper(){
		return developer;
	}

	public void setDeveloper(String developer){
		this.developer = developer;
	}

	public String getSalesPhone(){
		return salesPhone;
	}

	public void setSalesPhone(String salesPhone){
		this.salesPhone = salesPhone;
	}

	public String getDeliveryTime(){
		return deliveryTime;
	}

	public void setDeliveryTime(String deliveryTime){
		this.deliveryTime = deliveryTime;
	}

}

/**
 * @File Name		: PuserPO.java
 * @Package   	: com.fanglin.system.po
 * @Version		: 1.0
 * @Date			: 2018-5-1
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.system.vo;

public class GroupVO implements java.io.Serializable {

	private static final long serialVersionUID = -5024173859440215527L;

	private long gid;
	
	private String openGid;
	
	private String orderId;

	public long getGid() {
		return gid;
	}

	public void setGid(long gid) {
		this.gid = gid;
	}

	public String getOpenGid() {
		return openGid;
	}

	public void setOpenGid(String openGid) {
		this.openGid = openGid;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}
	
}

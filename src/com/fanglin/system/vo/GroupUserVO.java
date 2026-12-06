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

import com.fanglin.common.bean.User;

public class GroupUserVO implements java.io.Serializable {

	private static final long serialVersionUID = 3612317938414665815L;

	private long guid;
	
	private String openGid;
	
	private User user;
	
	private String flag;

	public long getGuid() {
		return guid;
	}

	public void setGuid(long guid) {
		this.guid = guid;
	}

	public String getOpenGid() {
		return openGid;
	}

	public void setOpenGid(String openGid) {
		this.openGid = openGid;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public String getFlag() {
		return flag;
	}

	public void setFlag(String flag) {
		this.flag = flag;
	}

}

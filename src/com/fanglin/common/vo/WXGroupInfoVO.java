/**
 * @File Name		: WUser.java
 * @Package   	: com.fanglin.json.bean
 * @Version		: 1.0
 * @Date			: 2017-5-31
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.vo;

import java.io.Serializable;

public class WXGroupInfoVO implements Serializable {
	
	private static final long serialVersionUID = -1006233162029635731L;
	
	private String openGId;
	
	public String getOpenGId() {
		return openGId;
	}

	public void setOpenGId(String openGId) {
		this.openGId = openGId;
	}

}

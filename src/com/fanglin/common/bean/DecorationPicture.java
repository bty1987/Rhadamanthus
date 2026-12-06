/**
 * @File Name		: OrderDesignPictureVO
 * @Package   	: com.fanglin.vo
 * @Version		: 1.0
 * @Date			: 2014-9-27
 * @Copyright	: Copyright Creators 2014
 * @Author		: bty1987
 * @Email			: 
 * @Describing	: 
 */

package com.fanglin.common.bean;

import java.io.Serializable;

public class DecorationPicture implements Serializable {

	private static final long serialVersionUID = 8552727503707783015L;

	private String name;
	
	private String path;
	
	private Integer type;

	public DecorationPicture() {
		super();
	}

	public DecorationPicture(String name, String path, Integer type) {
		super();
		this.name = name;
		this.path = path;
		this.type = type;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public Integer getType() {
		return type;
	}

	public void setType(Integer type) {
		this.type = type;
	}

}

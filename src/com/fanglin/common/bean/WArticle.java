/**
 * @File Name		: WArticle.java
 * @Package   	: com.fanglin.common.bean
 * @Version		: 1.0
 * @Date			: 2017-7-12
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.bean;

import java.io.Serializable;

public class WArticle implements Serializable{

	private static final long serialVersionUID = -3494480051982432668L;
	
	private String Title;
	
	private String Description;
	
	private String PicUrl;
	
	private String Url;

	public WArticle() {
		super();
	}

	public WArticle(String title, String description, String picUrl, String url) {
		super();
		Title = title;
		Description = description;
		PicUrl = picUrl;
		Url = url;
	}

	public String getTitle() {
		return Title;
	}

	public void setTitle(String title) {
		Title = title;
	}

	public String getDescription() {
		return Description;
	}

	public void setDescription(String description) {
		Description = description;
	}

	public String getPicUrl() {
		return PicUrl;
	}

	public void setPicUrl(String picUrl) {
		PicUrl = picUrl;
	}

	public String getUrl() {
		return Url;
	}

	public void setUrl(String url) {
		Url = url;
	}
	
}

/**
 * @File Name		: WMessage.java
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

public class WCustomerService implements Serializable{
	
	private static final long serialVersionUID = 3617800321243191082L;

	private String ToUserName;
	
	private String FromUserName;
	
	private Long CreateTime;
	
	private String MsgType;
	
	public WCustomerService() {
		super();
		this.MsgType = "transfer_customer_service";
	}

	public String getToUserName() {
		return ToUserName;
	}

	public void setToUserName(String toUserName) {
		ToUserName = toUserName;
	}

	public String getFromUserName() {
		return FromUserName;
	}

	public void setFromUserName(String fromUserName) {
		FromUserName = fromUserName;
	}

	public Long getCreateTime() {
		return CreateTime;
	}

	public void setCreateTime(Long createTime) {
		CreateTime = createTime;
	}

	public String getMsgType() {
		return MsgType;
	}

	public void setMsgType() {
		this.MsgType = "transfer_customer_service";
	}

	public String toXML() {
        StringBuilder sb = new StringBuilder();
        sb.append("<xml>");
        sb.append(String.format("<ToUserName><![CDATA[%s]]></ToUserName>", ToUserName));
        sb.append(String.format("<FromUserName><![CDATA[%s]]></FromUserName>", FromUserName));
        sb.append("<CreateTime>").append(this.getCreateTime()).append("</CreateTime>");
        sb.append(String.format("<MsgType><![CDATA[%s]]></MsgType>", MsgType));
        sb.append("</xml>");
        
        return sb.toString();
    }
	
}

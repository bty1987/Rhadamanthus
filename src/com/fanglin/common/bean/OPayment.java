/**
 * @File Name		: OPayment.java
 * @Package   	: com.fanglin.common.bean
 * @Version		: 1.0
 * @Date			: 2017-8-18
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.bean;

import java.io.Serializable;

public class OPayment implements Serializable{
	
	private static final long serialVersionUID = 514066134890181137L;
	
	private String openid; // 前台提供参数 , 公众号openid
	
	private long paymentId; // 前台提供参数 , 款项主键 , 可利用type区分不同款项类型
	
	private String body; // 前台提供参数 , 商品描述
	
	private String attach; // 前台提供参数 , 附加说明
	
	private int totalFee; // 前台提供参数 , 交款金额
	
	private int isRaw; // 前台提供参数 , 交款方式 , 0: 封装处理 , 1: web处理
	
	private short type; // 款项类型 , 0: 装修 , 1: 主材 , 2: 服务款

	public String getOpenid() {
		return openid;
	}

	public void setOpenid(String openid) {
		this.openid = openid;
	}

	public long getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(long paymentId) {
		this.paymentId = paymentId;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public String getAttach() {
		return attach;
	}

	public void setAttach(String attach) {
		this.attach = attach;
	}

	public int getTotalFee() {
		return totalFee;
	}

	public void setTotalFee(int totalFee) {
		this.totalFee = totalFee;
	}

	public int getIsRaw() {
		return isRaw;
	}

	public void setIsRaw(int isRaw) {
		this.isRaw = isRaw;
	}

	public short getType() {
		return type;
	}

	public void setType(short type) {
		this.type = type;
	}
	
}

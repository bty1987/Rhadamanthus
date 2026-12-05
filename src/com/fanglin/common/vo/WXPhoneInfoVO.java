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

public class WXPhoneInfoVO implements Serializable {

	private static final long serialVersionUID = -6436431033994339629L;

	private String phoneNumber;

	private String purePhoneNumber;

	private String countryCode;

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getPurePhoneNumber() {
		return purePhoneNumber;
	}

	public void setPurePhoneNumber(String purePhoneNumber) {
		this.purePhoneNumber = purePhoneNumber;
	}

	public String getCountryCode() {
		return countryCode;
	}

	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}

}

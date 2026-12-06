/**
 * @File Name		: QRCodeService.java
 * @Package   	: com.fanglin.common.service
 * @Version		: 1.0
 * @Date			: 2018-7-4
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.wechat.service;

public interface QRCodeService {
	
	public String qrcode(int type, String unionId);

}

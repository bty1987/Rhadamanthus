/**
 * @File Name		: DingCallbackServiceImpl.java
 * @Package   	: com.fanglin.information.service.impl
 * @Version		: 1.0
 * @Date			: 2017-11-3
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.information.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.information.service.DingCallbackService;

@Service("dingCallbackService")
@Transactional(readOnly=true)
public class DingCallbackServiceImpl implements DingCallbackService {

	@Override
	public int callback() {
		
//		String phoneurl = isvConfigDao.queryIsvConfig("phoneurl").getValue();
		
//		DingTalkEncryptor dingTalkEncryptor = null;
//		String plainText = null;
		
		
//		try {
//		    dingTalkEncryptor = new DingTalkEncryptor(Env.TOKEN, Env.ENCODING_AES_KEY, Env.CORP_ID);
//		    plainText = dingTalkEncryptor.getDecryptMsg(msgSignature, timeStamp, nonce, encrypt);
//		} catch (DingTalkEncryptException e) {
//		    e.printStackTrace();
//		}
		
		
		return 0;
	}
	
	public static void main(String[] args) {
		
//		byte[] test = Base64.decodeFast("1a3NBxmCFwkCJvfoQ7WhJHB+iX3qHPsc9JbaDznE1i03peOk1LaOQoRz3+nlyGNhwmwJ3vDMG+OzrHMeiZI7gTRWVdUBmfxjZ8Ej23JVYa9VrYeJ5as7XM/ZpulX8NEQis44w53h1qAgnC3PRzM7Zc/D6Ibr0rgUathB6zRHP8PYrfgnNOS9PhSBdHlegK+AGGanfwjXuQ9+0pZcy0w9lQ==");
//		System.out.println(Arrays.toString(test));
	}

}

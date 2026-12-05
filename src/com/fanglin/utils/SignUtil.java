/**
 * @File Name		: SignUtil.java
 * @Package   	: com.fanglin.utils
 * @Version		: 1.0
 * @Date			: 2016-4-26
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

public class SignUtil {
	
	public static boolean checkSignature(String signature, String timestamp, String nonce) {
		
        String[] arr = new String[] { SystemConfig.getString("token"), timestamp, nonce };  
        StringBuilder content = new StringBuilder();
        
        Arrays.sort(arr); // 将token、timestamp、nonce三个参数进行字典序排序  
        
        for (int i = 0; i < arr.length; i++) {
            content.append(arr[i]);
        }
        MessageDigest md = null;  
        String tmpStr = null;  
  
        try {  
            md = MessageDigest.getInstance("SHA-1");  
            
            byte[] digest = md.digest(content.toString().getBytes()); // 将三个参数字符串拼接成一个字符串进行sha1加密  
            tmpStr = byteToStr(digest);  
        } catch (NoSuchAlgorithmException e) {  
            e.printStackTrace();  
        }  
  
        content = null;  
        
        return tmpStr != null ? tmpStr.equals(signature.toUpperCase()) : false; // 将sha1加密后的字符串可与signature对比，标识该请求来源于微信  
    }
	
	private static String byteToStr(byte[] byteArray) {
		
        String strDigest = "";
        
        for (int i=0;i<byteArray.length;i++) {
            strDigest += byteToHexStr(byteArray[i]);
        }
        
        return strDigest;
    }
	
	private static String byteToHexStr(byte mByte) {
        char[] Digit = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };
        char[] tempArr = new char[2];
        tempArr[0] = Digit[(mByte >>> 4) & 0X0F];
        tempArr[1] = Digit[mByte & 0X0F];

        String s = new String(tempArr);
        return s;
    }

}

/**
 * @File Name	: Sha256Helper.java
 * @Package   	: com.fanglin.core.security
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: SHA-256 摘要工具 — 令牌哈希落库/验证码密文消费指纹共用
 *                  JDK1.7 兼容(MessageDigest, 不用 java.util.Base64)
 */

package com.fanglin.core.security;

import java.security.MessageDigest;

public class Sha256Helper {

	private Sha256Helper() {
	}

	/**
	 * SHA-256 十六进制摘要(64字符小写)
	 */
	public static String sha256Hex(String content) throws Exception {

		MessageDigest digest = MessageDigest.getInstance("SHA-256");

		byte[] bytes = digest.digest(content.getBytes("UTF-8"));

		StringBuffer hex = new StringBuffer(bytes.length * 2);

		for (int i = 0; i < bytes.length; i++) {

			String part = Integer.toHexString((bytes[i] & 0xFF) | 0x100);

			hex.append(part.substring(1));
		}

		return hex.toString();
	}

}

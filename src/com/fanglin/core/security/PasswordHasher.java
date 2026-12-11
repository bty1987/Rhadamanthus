/*
 * @File Name	: PasswordHasher.java
 * @Package   	: com.fanglin.core.security
 * @Version		: 1.0
 * @Date			: 2026-12-05
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 密码存储加固(PASSWORD_LOGIN_HARDENING_PLAN §3.1/3.2/3.6)
 *                  存储格式: PBKDF2WithHmacSHA1(MD5(密码)大写hex, 每用户16字节随机盐, 100000轮, 32字节) hex大写64字符;
 *                  "MD5外包一层"使库中存量MD5可离线批量迁移, 不需要明文;
 *                  迁移期双格式: pwdalgo 0=旧MD5(登录即升级), 1=PBKDF2(唯一校验分支, 库值不可当密码登录);
 *                  新密码强度(§3.6, 2026-12-11 收紧): ≥8位且大写/小写/数字/特殊字符(!@#$%^&*)四类齐全, 与前端五项一致;
 *                  弱密码清单 conf/weakpasswords.txt(一行一个明文), 首次使用加载并预计算MD5集合;
 *                  密码比较一律常量时间(MessageDigest.isEqual);
 *                  JDK1.7 兼容(无 lambda/java.util.Base64/java.time; PBKDF2WithHmacSHA1 为 JDK7 SunJCE 内置)。
 */

package com.fanglin.core.security;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PasswordHasher {

	/** 算法版本: 0=旧MD5(迁移期), 1=PBKDF2(MD5); 调整轮次/算法新增版本号, 不改旧版本含义 */
	public static final int ALGO_MD5_INT = 0;

	public static final int ALGO_PBKDF2_INT = 1;

	/** 版本1固定迭代轮数 */
	private static final int ITERATIONS = 100000;

	/** 输出32字节(256位) → hex 64字符 */
	private static final int KEY_BITS = 256;

	/** 每用户盐16字节 → hex 32字符 */
	private static final int SALT_BYTES = 16;

	/** MD5形态长度 */
	private static final int MD5_LENGTH = 32;

	private static final char[] HEX_DIGITS = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };

	private static final SecureRandom RANDOM = new SecureRandom();

	private static final Logger logger = LoggerFactory.getLogger(PasswordHasher.class);

	/** 弱密码清单(conf/weakpasswords.txt)的MD5大写集合, 懒加载一次 */
	private static volatile Set<String> weakMd5Set;

	private PasswordHasher() {
	}

	/**
	 * 提交值归一到"MD5形态": 32位hex视为MD5转大写(现网前端提交方), 其余视为明文算MD5大写(内部明文调用方)
	 */
	public static String normalize(String submitted) {

		if (submitted == null) {
			return null;
		}

		if (submitted.length() == MD5_LENGTH && isHex(submitted)) {
			return submitted.toUpperCase(Locale.ROOT);
		}

		return MD5Helper.MD5(submitted);
	}

	/**
	 * 每用户随机盐: 16字节 → hex大写32字符
	 */
	public static String newSalt() {

		byte[] salt = new byte[SALT_BYTES];
		RANDOM.nextBytes(salt);

		return bytesToHex(salt);
	}

	/**
	 * PBKDF2(MD5形态, 盐hex) → hex大写64字符
	 */
	public static String hash(String md5Upper, String saltHex) {

		try {
			PBEKeySpec spec = new PBEKeySpec(md5Upper.toCharArray(), hexToBytes(saltHex), ITERATIONS, KEY_BITS);

			return bytesToHex(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded());

		} catch (Exception e) {
			// core.security 工具类: 加密基础设施异常转运行时上抛(豁免于业务try-catch禁令)
			throw new IllegalStateException("pbkdf2 hash failed", e);
		}
	}

	/**
	 * 密码校验: pwdalgo=1 只走 PBKDF2 比对(库值==提交值直接通过分支已废除);
	 * pwdalgo=0 存量行走旧MD5比对(命中即由调用方当场升级); 其他算法版本一律失败
	 */
	public static boolean verify(int pwdalgo, String saltHex, String stored, String submitted) {

		if (stored == null || submitted == null) {
			return false;
		}

		String md5 = normalize(submitted);

		if (md5 == null) {
			return false;
		}

		if (pwdalgo == ALGO_PBKDF2_INT) {

			if (saltHex == null) {
				return false;
			}

			return isEqual(stored.toUpperCase(Locale.ROOT), hash(md5, saltHex));
		}

		if (pwdalgo == ALGO_MD5_INT) {
			return isEqual(stored.toUpperCase(Locale.ROOT), md5);
		}

		return false;
	}

	/**
	 * 弱密码判定: MD5形态命中 conf/weakpasswords.txt 清单
	 */
	public static boolean isWeak(String md5Upper) {

		if (md5Upper == null) {
			return false;
		}

		return weakMd5s().contains(md5Upper.toUpperCase(Locale.ROOT));
	}

	/** 新密码必含的特殊字符集合(与前端 password-change.html / password2change 规则一致) */
	private static final String SPECIAL_CHARS = "!@#$%^&*";

	/**
	 * 新密码强度(服务端, 不可绕过), 与前端五项同口径:
	 * 长度≥8; 至少1个小写字母、1个大写字母、1个数字、1个特殊字符(!@#$%^&*); 不等于登录名/工号/手机号; 不在弱密码清单
	 */
	public static boolean checkStrength(String rawPassword, String loginId, String userId, String phone) {

		if (rawPassword == null || rawPassword.length() < 8) {
			return false;
		}

		boolean lower = false;
		boolean upper = false;
		boolean digit = false;
		boolean special = false;

		for (int i = 0; i < rawPassword.length(); i++) {

			char c = rawPassword.charAt(i);

			// 只认 ASCII, 与前端正则 [a-z]/[A-Z]/\d/[!@#$%^&*] 一致(Character.isLetter 会把汉字等也算作字母)
			if (c >= 'a' && c <= 'z') {
				lower = true;
			} else if (c >= 'A' && c <= 'Z') {
				upper = true;
			} else if (c >= '0' && c <= '9') {
				digit = true;
			} else if (SPECIAL_CHARS.indexOf(c) >= 0) {
				special = true;
			}
		}

		if (!(lower && upper && digit && special)) {
			return false;
		}

		if (rawPassword.equalsIgnoreCase(loginId) || rawPassword.equalsIgnoreCase(userId)) {
			return false;
		}

		// 手机号仅明文形态可比对(库中密文/脱敏值不参与)
		if (phone != null && phone.matches("^1[3-9]\\d{9}$") && phone.equals(rawPassword)) {
			return false;
		}

		return !isWeak(normalize(rawPassword));
	}

	/** 临时密码字符池: 去掉易混淆的 0/O/o、1/l/I */
	private static final String TEMP_LOWER = "abcdefghijkmnpqrstuvwxyz";
	private static final String TEMP_UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ";
	private static final String TEMP_DIGIT = "23456789";

	/**
	 * 管理员重置用的随机临时密码(方案§3.7): 12位, SecureRandom, 必含大写/小写/数字/特殊字符各至少1个,
	 * 保证临时密码本身满足 checkStrength 的字符要求
	 */
	public static String newTempPassword() {

		final int length = 12;
		String all = TEMP_LOWER + TEMP_UPPER + TEMP_DIGIT + SPECIAL_CHARS;
		char[] chars = new char[length];

		chars[0] = TEMP_LOWER.charAt(RANDOM.nextInt(TEMP_LOWER.length()));
		chars[1] = TEMP_UPPER.charAt(RANDOM.nextInt(TEMP_UPPER.length()));
		chars[2] = TEMP_DIGIT.charAt(RANDOM.nextInt(TEMP_DIGIT.length()));
		chars[3] = SPECIAL_CHARS.charAt(RANDOM.nextInt(SPECIAL_CHARS.length()));

		for (int i = 4; i < length; i++) {
			chars[i] = all.charAt(RANDOM.nextInt(all.length()));
		}

		// Fisher-Yates 打乱, 避免前4位类别固定
		for (int i = length - 1; i > 0; i--) {
			int j = RANDOM.nextInt(i + 1);
			char t = chars[i];
			chars[i] = chars[j];
			chars[j] = t;
		}

		return new String(chars);
	}

	/**
	 * 弱密码清单懒加载: /weakpasswords.txt(与 sysconfig.properties 同一 classpath 根, 部署时在 WEB-INF/classes)
	 */
	private static Set<String> weakMd5s() {

		Set<String> set = weakMd5Set;

		if (set != null) {
			return set;
		}

		synchronized (PasswordHasher.class) {

			if (weakMd5Set == null) {

				set = new HashSet<String>();

				InputStream is = null;

				try {

					is = PasswordHasher.class.getResourceAsStream("/weakpasswords.txt");

					if (is == null) {
						logger.warn("weakpasswords.txt not found on classpath, weak password list is empty");
					} else {

						BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));

						String line = null;

						while ((line = reader.readLine()) != null) {

							line = line.trim();

							if (line.length() > 0 && !line.startsWith("#")) {
								set.add(MD5Helper.MD5(line));
							}
						}
					}

				} catch (Exception e) {
					// utils/core 豁免: 清单解析防护属工具类本职; 加载失败不阻断校验链路, 记日志便于发现清单失效
					logger.error("weakpasswords.txt load failed, weak password list is empty", e);
				} finally {

					if (is != null) {
						try {
							is.close();
						} catch (Exception e) {
						}
					}
				}

				weakMd5Set = set;
			}

			return weakMd5Set;
		}
	}

	/** 常量时间比较(防时序侧信道) */
	private static boolean isEqual(String a, String b) {
		return MessageDigest.isEqual(a.getBytes(), b.getBytes());
	}

	private static boolean isHex(String value) {

		for (int i = 0; i < value.length(); i++) {

			char c = value.charAt(i);

			if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F'))) {
				return false;
			}
		}

		return true;
	}

	private static byte[] hexToBytes(String hex) {

		char[] chars = hex.toCharArray();

		byte[] bytes = new byte[chars.length / 2];

		for (int i = 0; i < bytes.length; i++) {
			bytes[i] = (byte) ((Character.digit(chars[i * 2], 16) << 4) | Character.digit(chars[i * 2 + 1], 16));
		}

		return bytes;
	}

	private static String bytesToHex(byte[] bytes) {

		char[] chars = new char[bytes.length * 2];

		for (int i = 0; i < bytes.length; i++) {

			chars[i * 2] = HEX_DIGITS[(bytes[i] & 0xF0) >> 4];
			chars[i * 2 + 1] = HEX_DIGITS[bytes[i] & 0x0F];
		}

		return new String(chars);
	}

}

package com.fanglin.core.security;

import java.util.List;

import com.fanglin.core.interceptor.FLException;

/**
 * 敏感数据加解密统一入口
 * 
 * 功能: - 加密: 明文 → ENC(V1:base64密文) - 解密: 三层回退 — 新格式 → 旧格式(纯Base64) → 当作明文 - 防重复加密: 已加密值直接返回 - 空值安全: null/空字符串直接返回
 */
public class SensitiveDataHelper {

	private static final String ENCRYPT_PREFIX = "ENC(";
	private static final String ENCRYPT_SUFFIX = ")";
	private static final String ENCRYPT_VERSION = "V1";

	// ========== 加密 ==========

	/**
	 * 加密敏感数据
	 * 
	 * @param plaintext 明文
	 * @return ENC(V1:base64密文) 格式，空值直接返回
	 * @throws FLException 加密失败时抛出（不静默返回明文）
	 */
	public static String encrypt(String plaintext) {
		// 空值安全
		if (plaintext == null || plaintext.trim().isEmpty()) {
			return plaintext;
		}

		plaintext = plaintext.trim();

		// 防重复加密
		if (isEncrypted(plaintext)) {
			return plaintext;
		}

		try {
			String encrypted = AESHelper.encrypt(plaintext, KeyManager.getCurrentKey(), KeyManager.getCurrentIv());
			return ENCRYPT_PREFIX + ENCRYPT_VERSION + ":" + encrypted + ENCRYPT_SUFFIX;
		} catch (Exception e) {
			throw new FLException(110026, "加密失败: " + e.getMessage());
		}
	}

	// ========== 解密 ==========

	/**
	 * 解密敏感数据（三层回退）
	 * 
	 * 1. 新格式 ENC(V1:xxx) → 用 V1 密钥解密 2. 旧格式（纯 Base64）→ 用旧密钥解密 3. 兜底 → 当作明文直接返回
	 * 
	 * @param ciphertext 密文或明文
	 * @return 明文，空值直接返回
	 */
	public static String decrypt(String ciphertext) {
		// 空值安全
		if (ciphertext == null || ciphertext.trim().isEmpty()) {
			return ciphertext;
		}

		ciphertext = ciphertext.trim();

		// 第一层: 新格式 ENC(V1:xxx)
		if (isEncrypted(ciphertext)) {
			return decryptNewFormat(ciphertext);
		}

		// 第二层: 旧格式（纯 Base64，尝试旧密钥解密）
		String legacyResult = tryLegacyDecrypt(ciphertext);
		if (legacyResult != null) {
			return legacyResult;
		}

		// 第三层: 当作明文直接返回
		return ciphertext;
	}

	// ========== 判断 ==========

	/**
	 * 判断值是否已加密（新格式）
	 */
	public static boolean isEncrypted(String value) {
		if (value == null) return false;
		value = value.trim();
		return value.startsWith(ENCRYPT_PREFIX) && value.endsWith(ENCRYPT_SUFFIX);
	}

	// ========== 脱敏展示 ==========

	/**
	 * 手机号脱敏：中间4位用****代替
	 * 
	 * 例如: 13812345678 → 138****5678
	 * 
	 * @param phone 明文手机号（已解密）
	 * @return 脱敏后的手机号，空值或长度不足直接返回
	 */
	public static String maskPhone(String phone) {
		if (phone == null || phone.trim().isEmpty()) {
			return phone;
		}

		phone = phone.trim();

		if (phone.length() < 7) {
			return phone;
		}

		return phone.substring(0, 3) + "****" + phone.substring(7);
	}

	/**
	 * 身份证号脱敏：保留前6位与后4位(末位字母原样保留), 中间用*填充
	 *
	 * 例如: 110101199001011234 → 110101********1234
	 *
	 * @param identity 明文身份证号
	 * @return 脱敏后的身份证号, 空值或长度不足10位直接返回
	 */
	public static String maskIdentity(String identity) {
		return maskIdentity(identity, 6, 4);
	}

	/**
	 * 身份证号脱敏(可自定义保留位数): 保留前 head 位与后 tail 位, 中间用*填充
	 *
	 * 例如: maskIdentity(identity, 4, 4) → 1101********2345(18位)
	 *
	 * @param identity 明文身份证号
	 * @param head 保留前几位
	 * @param tail 保留后几位
	 * @return 脱敏后的身份证号, 空值或长度不足(head+tail)直接返回
	 */
	public static String maskIdentity(String identity, int head, int tail) {
		if (identity == null || identity.trim().isEmpty()) {
			return identity;
		}

		identity = identity.trim();

		if (head < 0 || tail < 0 || identity.length() <= head + tail) {
			return identity;
		}

		StringBuilder mask = new StringBuilder();
		for (int i = 0; i < identity.length() - head - tail; i++) {
			mask.append('*');
		}

		return identity.substring(0, head) + mask.toString() + identity.substring(identity.length() - tail);
	}

	/**
	 * 全遮蔽：每个字符替换为* (等长, 保留长度特征, 完全不可逆)
	 *
	 * 适用门牌号等无通用脱敏格式的字段, 导出/打印场景按库值decrypt后调用;
	 * 空值原样返回
	 *
	 * 例如: 3-2-101 → *******
	 *
	 * @param value 明文值
	 * @return 等长全*字符串, 空值直接返回
	 */
	public static String maskFully(String value) {
		if (value == null || value.trim().isEmpty()) {
			return value;
		}

		value = value.trim();

		StringBuilder mask = new StringBuilder();
		for (int i = 0; i < value.length(); i++) {
			mask.append('*');
		}

		return mask.toString();
	}

	// ========== 手机号脱敏入库(7客户表专用: customer/customerphone/customersource/customerchance/customerorigin/customer.companyPhone/customeraccount) ==========

	/**
	 * 手机号脱敏加密入库: 先脱敏(中间4位打码)再加密, 库中永不落全号密文
	 *
	 * 例: 13812345678 → encrypt(138****5678)
	 * 已加密值直接返回(防二次处理), 空值直接返回
	 *
	 * @param phone 明文手机号
	 * @return ENC(V1:encrypt(脱敏值)), 空值直接返回
	 * @throws FLException 加密失败时抛出
	 */
	public static String encryptPhone(String phone) {
		if (phone == null || phone.trim().isEmpty()) {
			return phone;
		}

		// 已加密值(库值回写场景)不再脱敏处理
		if (isEncrypted(phone)) {
			return phone;
		}

		return encrypt(maskPhone(phone));
	}

	/**
	 * 手机号等值查询形态全集(脱敏存储切换期兼容):
	 * 全号三形态(明文/旧Base64/新ENC, 命中存量全号密文行) + 脱敏三形态(命中脱敏后密文行)
	 *
	 * 密文列只支持等值匹配, DAO 层按此列表 IN 查询
	 *
	 * @param phone 明文手机号
	 * @return 所有可能出现在数据库中的形态列表
	 */
	public static List<String> getAllPhoneForms(String phone) {
		List<String> forms = new java.util.ArrayList<String>();

		if (phone == null || phone.trim().isEmpty()) {
			forms.add(phone);
			return forms;
		}

		for (String form : getAllEncryptedForms(phone)) {
			if (!forms.contains(form)) {
				forms.add(form);
			}
		}

		for (String form : getAllEncryptedForms(maskPhone(phone))) {
			if (!forms.contains(form)) {
				forms.add(form);
			}
		}

		return forms;
	}

	/**
	 * 手机号比对(前三后四脱敏口径): 输入号与库值是否同一手机号
	 *
	 * 库值三层回退解密后, 两侧统一按前三后四脱敏形态比对(幂等):
	 * 全号/脱敏号 × 存量全号库值/新脱敏库值 四种组合均成立
	 *
	 * @param inputPlain 输入手机号(全号或脱敏号, 如微信phoneCode/表单回传)
	 * @param storedValue 库值(密文)
	 * @return 是否同一手机号
	 */
	public static boolean phoneEquals(String inputPlain, String storedValue) {
		if (inputPlain == null || storedValue == null) {
			return false;
		}

		String plain = decrypt(storedValue);

		return plain != null && maskPhone(plain).equals(maskPhone(inputPlain));
	}

	// ========== 查询辅助 ==========

	/**
	 * 获取一个明文手机号所有可能的加密形式，用于数据库 IN 查询
	 * 
	 * 返回: [明文, 旧Base64密文(如存在), 新ENC(V1:xxx)密文] 去重：如果新旧密钥相同则不会重复
	 * 
	 * @param plaintext 明文手机号
	 * @return 所有可能出现在数据库中的加密形式列表
	 */
	public static List<String> getAllEncryptedForms(String plaintext) {
		List<String> forms = new java.util.ArrayList<String>();

		if (plaintext == null || plaintext.trim().isEmpty()) {
			forms.add(plaintext);
			return forms;
		}

		plaintext = plaintext.trim();

		// 1. 明文形式
		forms.add(plaintext);

		// 2. 旧格式 Base64 密文（用旧密钥加密，不加 ENC() 前缀）
		try {
			String legacyEncrypted = AESHelper.encrypt(plaintext, KeyManager.getLegacyKey(), KeyManager.getLegacyIv());
			if (!forms.contains(legacyEncrypted)) {
				forms.add(legacyEncrypted);
			}
		} catch (Exception e) {
			// 旧密钥不可用则跳过
		}

		// 3. 新格式 ENC(V1:xxx) 密文
		try {
			String newEncrypted = encrypt(plaintext);
			if (!forms.contains(newEncrypted)) {
				forms.add(newEncrypted);
			}
		} catch (Exception e) {
			// 新加密不可用则跳过
		}

		return forms;
	}

	public static void main(String[] args) {

		System.out.println(SensitiveDataHelper.getAllEncryptedForms("15500081631"));
	}

	// ========== 内部方法 ==========

	/**
	 * 解密新格式 ENC(V1:base64密文)
	 *
	 * 双密钥回退: 先按版本密钥(V1)解, 失败再用旧密钥(encryptKey)重试一次——
	 * 兼容"ENC(V1:)外壳+历史密钥内容"的存量密文(V1键位显式化/轮换后历史行仍可解);
	 * 两把密钥都失败才是真坏数据, 抛110028。
	 * 代价: 存量行每次读取多一次失败解密(AES单块微秒级, 可接受)。
	 */
	private static String decryptNewFormat(String value) {
		// 去掉 ENC( 和 )
		String inner = value.substring(ENCRYPT_PREFIX.length(), value.length() - ENCRYPT_SUFFIX.length());

		// 分离版本号和密文: "V1:base64data"
		int colonIndex = inner.indexOf(':');
		if (colonIndex < 0) {
			throw new FLException(110027, "加密格式错误，缺少版本号分隔符");
		}

		String version = inner.substring(0, colonIndex);
		String encryptedData = inner.substring(colonIndex + 1);

		try {
			return AESHelper.decrypt(encryptedData, KeyManager.getKey(version), KeyManager.getIv(version));
		} catch (Exception primary) {
			try {
				return AESHelper.decrypt(encryptedData, KeyManager.getLegacyKey(), KeyManager.getLegacyIv());
			} catch (Exception secondary) {
				throw new FLException(110028, "解密失败: " + secondary.getMessage());
			}
		}
	}

	/**
	 * 尝试用旧密钥解密（兼容存量数据）
	 * 
	 * @return 解密成功返回明文，失败返回 null
	 */
	private static String tryLegacyDecrypt(String value) {
		// 快速排除：手机号是11位纯数字，不可能也是合法的 Base64 密文
		if (value.length() < 10) {
			return null;
		}

		// 快速排除：纯数字/常见明文格式直接跳过
		if (value.matches("^\\d{11}$")) {
			return null; // 11位手机号，是明文
		}

		try {
			return AESHelper.decrypt(value, KeyManager.getLegacyKey(), KeyManager.getLegacyIv());
		} catch (Exception e) {
			// 解密失败说明不是旧格式密文，返回 null 让调用方当明文处理
			return null;
		}
	}
}

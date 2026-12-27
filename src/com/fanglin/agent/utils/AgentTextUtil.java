/**
 * @File Name		: AgentTextUtil.java
 * @Package   	: com.fanglin.agent.utils
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具输出文本清洗 — 文本里夹带的电话/证件号一律隐藏
 */

package com.fanglin.agent.utils;

import java.util.regex.Pattern;

public class AgentTextUtil {

	private static final String HIDDEN_STR = "[已隐藏]";

	/** 身份证号 */
	private static final Pattern IDENTITY = Pattern.compile("(?<![0-9])[0-9]{17}[0-9Xx](?![0-9])");

	/** 手机号: 含 138-0000-0000 / 138 0000 0000 / +86 / 脱敏形态 138****0000 */
	private static final Pattern MOBILE = Pattern.compile("(?<![0-9])(?:\\+?86[- ]?)?1[3-9][0-9][- ]?[0-9*]{4}[- ]?[0-9]{4}(?![0-9])");

	/** 固话: 024-12345678 */
	private static final Pattern TELEPHONE = Pattern.compile("(?<![0-9])0[0-9]{2,3}[- ][0-9]{7,8}(?![0-9])");

	private AgentTextUtil() {
	}

	public static String clean(String text) {

		if (text == null) {
			return null;
		}

		String result = IDENTITY.matcher(text.trim()).replaceAll(HIDDEN_STR);
		result = MOBILE.matcher(result).replaceAll(HIDDEN_STR);

		return TELEPHONE.matcher(result).replaceAll(HIDDEN_STR);
	}

}

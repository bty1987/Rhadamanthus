/**
 * @File Name	: IPUtil.java
 * @Package		: com.fanglin.utils 
 * @Version		: 1.0
 * @Date		: 2014-8-19
 * @Copyright	: Copyright Creators 2014
 * @Author		: bty1987
 * @Email		: 
 * Describing	: Ip相关工具类
 */

package com.fanglin.utils;

import javax.servlet.http.HttpServletRequest;

public class IPUtil {

	public static boolean ipMatches(String sourceIP, String rexIP) {
		if (rexIP == null) {
			return false;
		}

		if (sourceIP == null) {
			return false;
		}

		String[] sourceArray = sourceIP.split("\\.");
		String[] rexArray = rexIP.split("\\.");

		for (int i = 0; i < rexArray.length; i++) {

			if (!"*".equals(rexArray[i]) && !rexArray[i].equals(sourceArray[i])) {
				return false;
			}
		}

		return true;
	}

	/*
	 * 获得远程的Ip
	 *
	 * P-XFF(2026-12-10): 链尾锚点取值, 修复首跳伪造——攻击者自带 XFF 头, WAF/ALB 只在其后追加,
	 * 原取首跳会把伪造段当真实来源(12-06 loginlog.sourceIp 污染实锤, 兼令 doLogin IP 限速形同虚设)。
	 * 生产链=client → WAF → ALB → tomcat: WAF 追加它看到的真实来源, ALB 再追加 WAF 出口,
	 * 故多段 XFF 的倒数第二段=WAF 所见真实客户端(不可伪造); 单段=直连场景(内网服务/健康检查)
	 * 维持原取值, 无 XFF 仍按 Proxy-Client-IP → WL → remote_addr 兜底。
	 */
	public static String getIpAddr(HttpServletRequest request) {

		String ip = request.getHeader("x-forwarded-for");

		if (ip != null && ip.length() > 0 && !"unknown".equalsIgnoreCase(ip) && ip.contains(",")) {

			String[] parts = ip.split(",");

			String anchor = parts[parts.length - 2].trim();

			if (anchor.length() > 0 && !"unknown".equalsIgnoreCase(anchor)) {
				return anchor;
			}

			ip = parts[0].trim(); // 锚点异常防御性回退首跳
		}

		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getHeader("Proxy-Client-IP");
		}

		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getHeader("WL-Proxy-Client-IP");
		}

		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getRemoteAddr();
		}

		if (ip.contains(",")) {
			ip = ip.split(",")[0].trim();
		}

		return ip;
	}

}

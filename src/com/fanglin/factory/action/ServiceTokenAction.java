/**
 * @File Name		: ServiceTokenAction.java
 * @Package   	: com.fanglin.factory.action
 * @Version		: 1.0
 * @Date			: 2026-12-05
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 集成方服务令牌签发 — appId + appSecret 换短时 T1- 令牌(替代集成方长期持有的固定 authentication)
 *                  调用方拿到令牌后照旧放 authentication 参数(或 X-Auth-Token 头)调业务接口, 过期前重新换取;
 *                  令牌只能调 serviceapp.operations 白名单内的接口, 来源 IP 受 serviceapp.ipWhitelist 约束
 */

package com.fanglin.factory.action;

import java.util.Deque;
import java.util.LinkedList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseListAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.factory.service.AuthTokenService;
import com.fanglin.utils.IPUtil;

@ParentPackage("base")
@Namespace("/")
@Controller
public class ServiceTokenAction extends BaseListAction {

	private static final long serialVersionUID = -2871346590218734651L;

	protected Logger logger = LoggerFactory.getLogger(getClass());

	/** 同 IP 10 分钟内失败 ≥10 次拒绝(内存版, 防 secret 爆破) */
	private static final Map<String, Deque<Long>> FAIL_LOG = new ConcurrentHashMap<String, Deque<Long>>();

	private static final int FAIL_LIMIT = 10;

	private static final long FAIL_WINDOW = 10 * 60 * 1000L;

	@Autowired
	private AuthTokenService authTokenService;

	private String appId;

	private String appSecret;

	/** issueUserToken: 出票目标用户(免登语义, 换出该用户本人身份的短时 T1- 令牌) */
	private String userId;

	/** 签发的 T1- 令牌, 调用方放 authentication 参数使用 */
	private String token;

	/** 令牌有效期(秒) */
	private Integer expiresIn;

	@Action(value = "issueServiceToken", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false", "excludeProperties", "appSecret" }) }, params = { "contentType", "text/html" })
	public String issueServiceToken() throws FLException {

		String ip = IPUtil.getIpAddr(request);

		// secret 只允许走 POST 表单体, 防止进 URL/访问日志
		if (!"POST".equalsIgnoreCase(request.getMethod()) || request.getQueryString() != null && request.getQueryString().contains("appSecret")) {
			throw new FLException(110041, "集成方凭证无效");
		}

		if (isRateLimited(ip)) {
			throw new FLException(110003, "错误次数过多,请稍后重试");
		}

		try {
			String[] issued = authTokenService.issueService(appId, appSecret, ip);

			token = issued[0];
			expiresIn = Integer.valueOf(issued[1]);

			FAIL_LOG.remove(ip);
		} catch (FLException e) {

			recordFail(ip);

			throw e;
		} catch (Exception e) {

			logger.error("issueServiceToken failed appId={} ip={}", appId, ip, e);

			throw new FLException(110000, "系统繁忙,请稍后重试");
		} finally {
			appSecret = null;
		}

		return SUCCESS;
	}

	/**
	 * 集成方代用户出票(免登语义): appId + appSecret + userId → 该用户本人身份的短时 T1- 令牌;
	 * 范围/特权闸在 AuthTokenService.issueUser, 调用面仍受 serviceapp.operations 白名单约束。
	 * secret 只允许 POST 表单体; 失败限速与 issueServiceToken 共用同 IP 计数器。
	 */
	@Action(value = "issueUserToken", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false", "excludeProperties", "appSecret" }) }, params = { "contentType", "text/html" })
	public String issueUserToken() throws FLException {

		String ip = IPUtil.getIpAddr(request);

		// secret 只允许走 POST 表单体, 防止进 URL/访问日志
		if (!"POST".equalsIgnoreCase(request.getMethod()) || request.getQueryString() != null && request.getQueryString().contains("appSecret")) {
			throw new FLException(110041, "集成方凭证无效");
		}

		if (isRateLimited(ip)) {
			throw new FLException(110003, "错误次数过多,请稍后重试");
		}

		try {
			String[] issued = authTokenService.issueUser(appId, appSecret, userId, ip);

			token = issued[0];
			expiresIn = Integer.valueOf(issued[1]);

			FAIL_LOG.remove(ip);
		} catch (FLException e) {

			recordFail(ip);

			throw e;
		} catch (Exception e) {

			logger.error("issueUserToken failed appId={} userId={} ip={}", appId, userId, ip, e);

			throw new FLException(110000, "系统繁忙,请稍后重试");
		} finally {
			appSecret = null;
		}

		return SUCCESS;
	}

	private static boolean isRateLimited(String ip) {

		Deque<Long> fails = FAIL_LOG.get(ip);

		if (fails == null) {
			return false;
		}

		long now = System.currentTimeMillis();

		synchronized (fails) {

			while (!fails.isEmpty() && now - fails.peekFirst() > FAIL_WINDOW) {
				fails.pollFirst();
			}

			return fails.size() >= FAIL_LIMIT;
		}
	}

	private static void recordFail(String ip) {

		if (FAIL_LOG.size() > 10000) {
			FAIL_LOG.clear();
		}

		Deque<Long> fails = FAIL_LOG.get(ip);

		if (fails == null) {

			fails = new LinkedList<Long>();

			Deque<Long> old = ((ConcurrentHashMap<String, Deque<Long>>) FAIL_LOG).putIfAbsent(ip, fails);

			if (old != null) {
				fails = old;
			}
		}

		synchronized (fails) {
			fails.addLast(System.currentTimeMillis());
		}
	}

	public String getToken() {
		return token;
	}

	public Integer getExpiresIn() {
		return expiresIn;
	}

	public void setAppId(String appId) {
		this.appId = appId;
	}

	public void setAppSecret(String appSecret) {
		this.appSecret = appSecret;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

}

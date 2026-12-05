/**
 * @File Name		: SmsCodeAction.java
 * @Package   	: com.fanglin.common.action
 * @Version		: 1.0
 * @Date			: 2026-12-05
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 登录短信二验接口 — 密码登录(T1-)后向绑定手机发码/验码(operation 2318/2319, through=2 仅验登录);
 *                  Office 办公小程序 phone 页消费; 令牌全程保持登录签发的 T1-, 二验只做"持有人校验"
 */

package com.fanglin.common.action;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.common.service.SmsCodeService;
import com.fanglin.core.action.BaseListAction;
import com.fanglin.core.interceptor.AuthResolver;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.IpRateLimiter;
import com.fanglin.utils.IPUtil;

@ParentPackage("base")
@Namespace("/")
@Controller
public class SmsCodeAction extends BaseListAction {

	private static final long serialVersionUID = 1L;

	@Autowired
	private SmsCodeService smsCodeService;

	private String phone;

	private String code;

	/** verifySmsCode 响应: 换发后的正常令牌, 客户端须替换原令牌(原令牌已吊销) */
	private String authentication;

	/** 验码失败限速: 同 IP / 同用户 10 分钟内失败 ≥10 次拒绝(叠加单码 5 次作废) */
	private static final IpRateLimiter VERIFY_FAIL_LIMITER = new IpRateLimiter(10, 10 * 60 * 1000L);

	@Action(value = "sendSmsCode", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String sendSmsCode() throws FLException {

		smsCodeService.sendSmsCode(queryUserId(), phone);

		return SUCCESS;
	}

	@Action(value = "verifySmsCode", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String verifySmsCode() throws FLException {

		String userId = queryUserId();
		String ipKey = "ip:" + IPUtil.getIpAddr(request);
		String userKey = "u:" + userId;

		if (VERIFY_FAIL_LIMITER.isLimited(ipKey) || VERIFY_FAIL_LIMITER.isLimited(userKey)) {
			throw new FLException(110003, "错误次数过多,请稍后重试");
		}

		try {
			authentication = smsCodeService.verifySmsCode(userId, phone, code, AuthResolver.resolveRaw(request));
		} catch (FLException e) {

			if (e.getCode() == 330010) {
				VERIFY_FAIL_LIMITER.record(ipKey);
				VERIFY_FAIL_LIMITER.record(userKey);
			}

			throw e;
		}

		VERIFY_FAIL_LIMITER.clear(userKey);

		return SUCCESS;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getAuthentication() {
		return authentication;
	}

	public void setCode(String code) {
		this.code = code;
	}

}

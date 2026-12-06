/**
 * @File Name		: SmsCodeAction.java
 * @Package   	: com.fanglin.information.action
 * @Version		: 1.0
 * @Date			: 2026-12-05
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 登录短信二验接口 — 密码登录(T1-)后向绑定手机发码/验码(operation 2318/2319, through=2 仅验登录);
 *                  Office 办公小程序 phone 页消费; 令牌全程保持登录签发的 T1-, 二验只做"持有人校验"
 */

package com.fanglin.information.action;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.information.service.SmsCodeService;
import com.fanglin.core.action.BaseListAction;
import com.fanglin.core.interceptor.AuthResolver;
import com.fanglin.core.interceptor.FLException;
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

	@Action(value = "sendSmsCode", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String sendSmsCode() throws FLException {

		smsCodeService.sendSmsCode(queryUserId(), phone);

		return SUCCESS;
	}

	@Action(value = "verifySmsCode", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String verifySmsCode() throws Exception {

		authentication = smsCodeService.verifySmsCode(queryUserId(), phone, code, AuthResolver.resolveRaw(request), IPUtil.getIpAddr(request));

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

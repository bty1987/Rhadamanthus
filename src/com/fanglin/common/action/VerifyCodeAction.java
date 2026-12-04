/**
 * @File Name	: VerifyCodeAction.java
 * @Package		：com.fanglin.action 
 * @Version		: 1.0
 * @Date		: 2014-7-7
 * @Copyright	: Copyright Creators 2014
 * @Author		: bty1987
 * @Email		: 
 * Describing	: 验证码相关action
 */

package com.fanglin.common.action;

import java.io.ByteArrayInputStream;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.AESHelper;
import com.fanglin.core.security.AuthKeyManager;
import com.fanglin.core.security.SecurityCodeHelper;
import com.fanglin.core.security.SecurityImageHelper;
import com.fanglin.utils.LogUtils;

@ParentPackage("base")
@Namespace("/")
@Controller
public class VerifyCodeAction extends BaseAction {

	private static final long serialVersionUID = 6903462944786262299L;

	protected Logger logger = LoggerFactory.getLogger(getClass());

	private ByteArrayInputStream imageStream; // 图片流

	private String securityCode;

	@Action(value = "queryVode", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryVode() throws Exception {

		try {
			String tmp = SecurityCodeHelper.getSecurityCode();

			// P1b(2026-12-03): 验证码密文改用独立 verifyKey 域 — 与会话密钥(authKey)/数据密钥(encryptKey)分离,
			// 单一密钥泄露不再横向打通; 配合 doLogin 侧一次性消费表防同密文重放
			securityCode = AESHelper.encrypt(tmp, AuthKeyManager.getVerifyKey(), AuthKeyManager.getVerifyIv());
		} catch (Exception e) {
			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");

			LogUtils.logging(logger, e, "queryVode", "common");
		}

		return SUCCESS;
	}

	@Action(value = "verifyCode", results = { @Result(name = "success", type = "stream", params = { "ignoreHierarchy", "false", "contentType", "image/jpeg", "inputName", "imageStream", "bufferSize", "2048" }) })
	public String verifyCode() throws FLException {

		try {
			String plain;

			try {
				// 首选 verifyKey 域(P1b)
				plain = AESHelper.decrypt(securityCode, AuthKeyManager.getVerifyKey(), AuthKeyManager.getVerifyIv());
			} catch (Exception e) {
				// 兜底 encryptKey 域(2026-12-04 生产回归修复): 多节点/多 war 混布与 sysconfig 未配 verifyKey 期间,
				// 密文可能由 encryptKey 签发 — 双 key 顺序解, 消除跨节点密钥不一致导致的 500 空流
				plain = AESHelper.decrypt(securityCode, AuthKeyManager.getAuthKey(), AuthKeyManager.getAuthIv());
			}

			imageStream = SecurityImageHelper.getImageAsInputStream(plain);
		} catch (Exception e) {
			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");

			LogUtils.logging(logger, e, "verifyCode", "common");
		}

		return SUCCESS;
	}

	public ByteArrayInputStream getImageStream() {
		return imageStream;
	}

	public void setImageStream(ByteArrayInputStream imageStream) {
		this.imageStream = imageStream;
	}

	public String getSecurityCode() {
		return securityCode;
	}

	public void setSecurityCode(String securityCode) {
		this.securityCode = securityCode;
	}

}

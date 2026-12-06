/*
 * @File Name	: ZhixunSmsHelper.java
 * @Package   	: com.fanglin.information.utils
 * @Version		: 1.0
 * @Date			: 2026-12-06
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 智讯云短信(V2.5)发送 Helper — HTTP JSON 直调(复用 HttpHelper, 零 SDK 依赖);
 *                  MD5 密文鉴权(SecretKey=MD5(SecretName+SecretKey明文+TimeStamp毫秒)小写, 防明文传输);
 *                  凭据/签名/模板走 sysconfig(sms.apiUrl / sms.secretName / sms.secretKey / sms.signName / sms.templateId / sms.content, company=0);
 *                  双模式: sms.templateId 非空走 TemplateId+TemplateVars([code]), 否则 sms.content 按 {code} 占位渲染 Content;
 *                  SignName 空则平台自动绑定首个签名; 响应 code=0 视为提交成功(到达报告异步, 验证码场景不接推送)
 *                  文档: https://wodoc.lk2005.com/web/#/15/72 (Send) / #/15/219 (附录-鉴权规则)
 */

package com.fanglin.information.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSONObject;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.MD5Helper;
import com.fanglin.utils.HttpHelper;

public class ZhixunSmsHelper {

	private static final Logger logger = LoggerFactory.getLogger(ZhixunSmsHelper.class);

	private ZhixunSmsHelper() {
	}

	/**
	 * 发送验证码短信
	 *
	 * 智讯云 code=0 提交成功; 非 0 或调用异常统一抛 FLException(110046), 由拦截器接管
	 *
	 * @param apiUrl           智讯云接口地址(sysconfig sms.apiUrl, 如 https://xx.xx/Sms/Api/Send)
	 * @param secretName       API密钥账号(sysconfig sms.secretName)
	 * @param secretKey        API密钥明文(sysconfig sms.secretKey, 本方法内做 MD5 密文鉴权)
	 * @param signName         短信签名(sysconfig sms.signName, 含【】如【方林家居】, 空=自动绑定首签名)
	 * @param templateId       模板ID(sysconfig sms.templateId, 非空走模板模式)
	 * @param contentTemplate  内容模板(sysconfig sms.content, 含 {code} 占位, 模板模式为空时必填)
	 * @param phone            手机号
	 * @param code             验证码
	 */
	public static void sendSms(String apiUrl, String secretName, String secretKey, String signName, String templateId, String contentTemplate, String phone, String code) throws FLException {

		if (templateId == null || templateId.trim().isEmpty()) {
			if (contentTemplate == null || !contentTemplate.contains("{code}")) {
				logger.error("zhixun sms sysconfig invalid: sms.templateId/sms.content 二选一必填(content 须含 {code})");
				throw new FLException(110010, "请求处理失败");
			}
		}

		String timestamp = String.valueOf(System.currentTimeMillis());

		JSONObject params = new JSONObject();

		params.put("SecretName", secretName);
		params.put("SecretKey", MD5Helper.MD5(secretName + secretKey + timestamp).toLowerCase());
		params.put("TimeStamp", Long.valueOf(timestamp));
		params.put("Mobile", phone);

		if (templateId != null && !templateId.trim().isEmpty()) {
			params.put("TemplateId", templateId.trim());
			params.put("TemplateVars", java.util.Collections.singletonList(code));
		} else {
			params.put("Content", contentTemplate.replace("{code}", code));
		}

		if (signName != null && !signName.trim().isEmpty()) {
			params.put("SignName", signName.trim());
		}

		JSONObject response = HttpHelper.httpPost(apiUrl, params);

		if (response == null) {
			throw new FLException(110046, "短信发送失败, 请稍后重试");
		}

		// 无 code 字段(网关错误页/格式变更)按失败处理: getIntValue 缺键返回 0 会被误判成功
		Integer resultCode = response.getInteger("code");

		if (resultCode == null || resultCode != 0) {
			// 供应商原始信息(余额/账号状态等)只进日志, 不透传客户端
			logger.error("zhixun sms send failed: phone=***{}, response={}", phone.length() > 4 ? phone.substring(phone.length() - 4) : "", response.toJSONString());
			throw new FLException(110046, "短信发送失败, 请稍后重试");
		}
	}

}

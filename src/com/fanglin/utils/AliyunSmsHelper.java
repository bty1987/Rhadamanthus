/*
 * @File Name	: AliyunSmsHelper.java
 * @Package   	: com.fanglin.utils
 * @Version		: 1.0
 * @Date			: 2026-12-05
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 阿里云短信(Dysmsapi 2017-05-25)发送 Helper — CommonRequest 直调, 零产品 SDK 依赖(仅 aliyun-java-sdk-core);
 *                  凭据/签名/模板走 sysconfig(sms.accessKeyId / sms.accessKeySecret / sms.signName / sms.templateCode, company=0);
 *                  仅支持 POST(Dysmsapi 不支持 GET); 返回 Code=OK 视为提交成功(到达回执异步, 由运营商侧决定)
 */

package com.fanglin.utils;

import com.aliyuncs.CommonRequest;
import com.aliyuncs.CommonResponse;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import com.alibaba.fastjson.JSONObject;
import com.fanglin.core.interceptor.FLException;

public class AliyunSmsHelper {

	private static final String DOMAIN = "dysmsapi.aliyuncs.com";

	private static final String VERSION = "2017-05-25";

	private static final String REGION = "cn-hangzhou";

	private AliyunSmsHelper() {
	}

	/**
	 * 发送验证码短信(模板须含 ${code} 变量)
	 *
	 * Code=OK 提交成功; 通道返回非 OK 或调用异常统一抛 FLException(110046), 由拦截器接管
	 */
	public static void sendSms(String accessKeyId, String accessKeySecret, String signName, String templateCode, String phone, String code) throws FLException {

		DefaultProfile profile = DefaultProfile.getProfile(REGION, accessKeyId, accessKeySecret);
		IAcsClient client = new DefaultAcsClient(profile);

		CommonRequest request = new CommonRequest();
		request.setSysMethod(MethodType.POST);
		request.setSysDomain(DOMAIN);
		request.setSysVersion(VERSION);
		request.setSysAction("SendSms");
		request.setSysRegionId(REGION);
		request.putQueryParameter("RegionId", REGION);
		request.putQueryParameter("PhoneNumbers", phone);
		request.putQueryParameter("SignName", signName);
		request.putQueryParameter("TemplateCode", templateCode);
		request.putQueryParameter("TemplateParam", JSONObject.toJSONString(java.util.Collections.singletonMap("code", code)));

		try {

			CommonResponse response = client.getCommonResponse(request);
			JSONObject result = JSONObject.parseObject(response.getData());

			if (!"OK".equals(result.getString("Code"))) {
				throw new FLException(110046, "短信发送失败, 请稍后重试(" + result.getString("Code") + ")");
			}

		} catch (ClientException e) {
			throw new FLException(110046, "短信发送失败, 请稍后重试");
		}
	}

}

/**
 * @File Name		: SmsUtils.java
 * @Package   	: com.fanglin.utils
 * @Version		: 1.0
 * @Date			: 2016-8-3
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsRequest;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import com.cloopen.rest.sdk.CCPRestSmsSDK;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.MD5Helper;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.system.po.IsvConfigPO;

public class SmsUtils {

	private static final String product = "Dysmsapi";
	private static final String domain = "dysmsapi.aliyuncs.com";

	private static final String RESPONSE_CODE_OK_STR = "OK";

	public static int sendSms(IsvConfigDao isvConfigDao, String smstemp, String phone, String[] args) {

		IsvConfigPO smsapi = isvConfigDao.queryIsvConfig("smsapi");
		IsvConfigPO smsport = isvConfigDao.queryIsvConfig("smsport");
		IsvConfigPO smssid = isvConfigDao.queryIsvConfig("smssid");
		IsvConfigPO smstoken = isvConfigDao.queryIsvConfig("smstoken");
		IsvConfigPO smsappid = isvConfigDao.queryIsvConfig("smsappid");
		IsvConfigPO smstemp1 = isvConfigDao.queryIsvConfig(smstemp);

		CCPRestSmsSDK rest = new CCPRestSmsSDK();
		rest.init(smsapi.getValue(), smsport.getValue());
		rest.setAccount(smssid.getValue(), smstoken.getValue());
		rest.setAppId(smsappid.getValue());

		HashMap<String, Object> result = rest.sendTemplateSMS(phone, smstemp1.getValue(), args);

		System.out.println(result);

		return "000000".equals(result.get("statusCode")) ? 0 : 1;
	}

	@SuppressWarnings("deprecation")
	public static int sendAode(IsvConfigDao isvConfigDao, String temp, String phone, String args) {

		int result = 0;

		// 可自助调整超时时间
		System.setProperty("sun.net.client.defaultConnectTimeout", "10000");
		System.setProperty("sun.net.client.defaultReadTimeout", "10000");

		IsvConfigPO alikey = isvConfigDao.queryIsvConfig("alikey");
		IsvConfigPO alisecret = isvConfigDao.queryIsvConfig("alisecret");
		IsvConfigPO alisign = isvConfigDao.queryIsvConfig("alisign");
		IsvConfigPO aliaode = isvConfigDao.queryIsvConfig(temp);

		try {
			// 初始化acsClient,暂不支持region化
			IClientProfile profile = DefaultProfile.getProfile("cn-hangzhou", alikey.getValue(), alisecret.getValue());
			DefaultProfile.addEndpoint("cn-hangzhou", "cn-hangzhou", product, domain);
			IAcsClient acsClient = new DefaultAcsClient(profile);

			SendSmsRequest request = new SendSmsRequest(); // 组装请求对象-具体描述见控制台-文档部分内容

			request.setPhoneNumbers(phone); // 必填:待发送手机号
			request.setSignName(alisign.getValue()); // 必填:短信签名-可在短信控制台中找到
			request.setTemplateCode(aliaode.getValue()); // 必填:短信模板-可在短信控制台中找到
			request.setTemplateParam(String.format("{\"code\":\"%s\"}", args)); // 可选:模板中的变量替换JSON串,如模板内容为"亲爱的${name},您的验证码为${code}"时,此处的值为
			// request.setTemplateParam(String.format("{\"code\":\"%s\"}", vode)); //可选:模板中的变量替换JSON串,如模板内容为"亲爱的${name},您的验证码为${code}"时,此处的值为

			SendSmsResponse response = acsClient.getAcsResponse(request);

			if (response == null) {
				throw new FLException(110001, "验证码错误");
			}

			if (!RESPONSE_CODE_OK_STR.equals(response.getCode())) {

				System.out.println("短信接口返回的数据----------------Aode");
				System.out.println("Phone=" + phone);
				System.out.println("Code=" + response.getCode());
				System.out.println("Message=" + response.getMessage());
				System.out.println("RequestId=" + response.getRequestId());
				System.out.println("BizId=" + response.getBizId());

				result = 1;
			}
		} catch (Exception e) {
			result = 1;
			System.out.println(e.getMessage());
		}

		return result;
	}

	public static int sendBode(IsvConfigDao isvConfigDao, String temp, String phone, String args) throws FLException {

		IsvConfigPO appkey = isvConfigDao.queryIsvConfig("appkey", IsvConfigPO.TYPE_SMS_INT, 2);
		IsvConfigPO appcode = isvConfigDao.queryIsvConfig("appcode", IsvConfigPO.TYPE_SMS_INT, 2);
		IsvConfigPO appsecret = isvConfigDao.queryIsvConfig("appsecret", IsvConfigPO.TYPE_SMS_INT, 2);
		IsvConfigPO url = isvConfigDao.queryIsvConfig("url", IsvConfigPO.TYPE_SMS_INT, 2);

		JSONObject params = new JSONObject();

		params.put("appkey", appkey.getValue());
		params.put("appcode", appcode.getValue());
		params.put("phone", phone);
		params.put("msg", String.format("【方林家居装饰】您好, 您的验证码是%s. 请注意查收. ", args));

		String timestamp = String.valueOf(System.currentTimeMillis());

		params.put("timestamp", timestamp);

		String sign = MD5Helper.MD5(appkey.getValue() + appsecret.getValue() + timestamp).toLowerCase();

		params.put("sign", sign);

		JSONObject response = HttpHelper.httpPost(url.getValue(), params);

		if (response == null) {
			throw new FLException(110001, "验证码错误");
		}

		String code = response.getString("code");
		String desc = response.getString("desc");
		String uid = response.getString("uid");
		String results = response.getString("result");

		if (!"00000".equals(code)) {

			System.out.println("短信接口返回的数据----------------Bode");
			System.out.println("Phone=" + phone);
			System.out.println("Code=" + code);
			System.out.println("Message=" + desc);
			System.out.println("RequestId=" + uid);
			System.out.println("Results=" + results);

			return 1;
		}

		return 0;
	}

	public static int sendDode(IsvConfigDao isvConfigDao, String temp, String phone, String args) throws FLException {

		IsvConfigPO spId = isvConfigDao.queryIsvConfig("spid", IsvConfigPO.TYPE_SMS_INT, 3);
		IsvConfigPO pwd = isvConfigDao.queryIsvConfig("password", IsvConfigPO.TYPE_SMS_INT, 3);
		IsvConfigPO url = isvConfigDao.queryIsvConfig("url", IsvConfigPO.TYPE_SMS_INT, 3);

		List<NameValuePair> params = new ArrayList<NameValuePair>();

		params.add(new BasicNameValuePair("sp_id", spId.getValue()));
		params.add(new BasicNameValuePair("password", MD5Helper.MD5(pwd.getValue()).toLowerCase()));
		params.add(new BasicNameValuePair("mobile", phone));
		params.add(new BasicNameValuePair("content", String.format("【数林科技】您好, 您的验证码是%s. 请注意查收. ", args)));

		JSONObject response = HttpHelper.httpPost(url.getValue(), params);

		if (response == null) {
			throw new FLException(110001, "验证码错误");
		}

		String code = response.getString("code");
		String msg = response.getString("msg");
		String data = response.getString("data");
		String msgId = response.getString("msg_id");

		if (!"success".equals(msg)) {

			System.out.println("短信接口返回的数据----------------Dode");
			System.out.println("Phone=" + phone);
			System.out.println("Code=" + code);
			System.out.println("Message=" + msg);
			System.out.println("RequestId=" + msgId);
			System.out.println("Data=" + data);

			return 1;
		}

		return 0;
	}

	public static void main(String[] args) throws ClientException {
		// SmsUtils.sendAode(null, "17640241918", "白添宇");

		// String spId = "138404";
		// String pwd = "fdefaadd";
		// String url = "http://www.msgsms.cn:9511/api/send-sms-single";
		//
		// List<NameValuePair> params = new ArrayList<NameValuePair>();
		//
		// params.add(new BasicNameValuePair("sp_id", spId));
		// params.add(new BasicNameValuePair("password", MD5Helper.MD5(pwd).toLowerCase()));
		// params.add(new BasicNameValuePair("mobile", "13840085846"));
		// params.add(new BasicNameValuePair("content", String.format("【方林家居装饰】您好, 您的验证码是%s. 请注意查收", "1235")));
		//
		// JSONObject response = HttpHelper.httpPost(url, params);
		// System.out.println(response);

		// String appkey = "nDZ76t";
		// String appcode = "1000";
		// String appsecret = "hBXWE8";
		// String url = "http://8.130.73.63:9090/sms/batch/v1";
		//
		// JSONObject params = new JSONObject();
		//
		// params.put("appkey", appkey);
		// params.put("appcode", appcode);
		// params.put("phone", "13840085846");
		// params.put("msg", String.format("【方林家居装饰】您好, 您的验证码是%s. 请注意查收", "1234"));
		//
		// String timestamp = String.valueOf(System.currentTimeMillis());
		//
		// params.put("timestamp", timestamp);
		//
		// String sign = MD5Helper.MD5(appkey + appsecret + timestamp).toLowerCase();
		//
		// params.put("sign", sign);
		//
		// JSONObject response = HttpHelper.httpPost(url, params);
		// System.out.println(response);
	}

}

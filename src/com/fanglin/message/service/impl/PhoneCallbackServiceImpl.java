package com.fanglin.message.service.impl;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.NameValuePair;
import org.apache.commons.httpclient.methods.PostMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSONObject;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.MD5Helper;
import com.fanglin.message.service.PhoneCallbackService;
import com.fanglin.message.vo.PhoneCallback;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.system.po.IsvConfigPO;
import com.fanglin.utils.Api;
import com.fanglin.utils.HttpHelper;

@Service("phoneCallbackService")
@Transactional(readOnly=true)
public class PhoneCallbackServiceImpl implements PhoneCallbackService {
	
	@Autowired
	private IsvConfigDao isvConfigDao;
	
	@Override
	@Transactional(rollbackFor=Exception.class)
	public int callback(PhoneCallback phoneCallback) throws FLException {
		
		String phoneurl = isvConfigDao.queryIsvConfig("phoneurl").getValue();
		String phonekey = isvConfigDao.queryIsvConfig("phonekey").getValue();
		String phonetoken = isvConfigDao.queryIsvConfig("phonetoken").getValue();
		
		String ti = String.valueOf(System.currentTimeMillis());
		String au = MD5Helper.MD5(String.format("%s%s%s", phonekey, phonetoken, ti));
		
		List<NameValuePair> params = new ArrayList<NameValuePair>();
		
		params.add(new NameValuePair("caller", phoneCallback.getCaller()));
		params.add(new NameValuePair("callee", phoneCallback.getCallee()));
		params.add(new NameValuePair("maxCallMinute", "30"));
		params.add(new NameValuePair("showNumberType", "1"));
		params.add(new NameValuePair("ifRecord", "1"));
		params.add(new NameValuePair("calleeDistrictCode", "86"));
		params.add(new NameValuePair("appServerExtraData", String.valueOf(phoneCallback.getPcid())));
		params.add(new NameValuePair("ti", ti));
		params.add(new NameValuePair("au", au));
		params.add(new NameValuePair("appId", phonekey));
		
		String result = post(String.format("%s/api/callback", phoneurl), params);
		
		JSONObject response = JSONObject.parseObject(result);
		
		if(response != null && response.getInteger("resultCode") == 0){
			
			String callbackId = response.getJSONObject("result").getString("fyCallId");
			
			phoneCallback.setCallbackId(callbackId);
			
		}else if(response != null && response.getInteger("resultCode") != 0){
			System.out.println(result);
			throw new FLException(910125, response.getString("resultMsg"));
		}else{
			throw new FLException(910125, "呼叫失败");
		}
		
		return 0;
	}
	
	@Override
	@Transactional(rollbackFor=Exception.class)
	public int callhangup(PhoneCallback phoneCallback) throws FLException {
		
		System.out.println("phone callback service callhangup");
		
		String phonekey = isvConfigDao.queryIsvConfig("phonekey").getValue();
		String phonetoken = isvConfigDao.queryIsvConfig("phonetoken").getValue();
		
		System.out.println(MD5Helper.MD5(String.format("%s%s%s", phonekey, phonetoken, phoneCallback.getTi())));
		System.out.println(phoneCallback.getAu());
		
		if(!MD5Helper.MD5(String.format("%s%s%s", phonekey, phonetoken, phoneCallback.getTi())).equals(phoneCallback.getAu())){
			throw new FLException(910129, "呼叫验证失败");
		}
		
		IsvConfigPO platform = isvConfigDao.queryIsvConfig("platform");
		
		if(phoneCallback.getEndTime() == 0){
			phoneCallback.setEndTime(phoneCallback.getStartTime());
		}
		
		long duration = phoneCallback.getEndTime() - phoneCallback.getStartTime();
		
		System.out.println(phoneCallback.getCallbackId());
		System.out.println(phoneCallback.getStartTime());
		System.out.println(phoneCallback.getEndTime());
		System.out.println(phoneCallback.getStopReason());
		System.out.println(duration);
		System.out.println(phoneCallback.getPcid());
		
		String url = String.format(Api.API_UPDATE_PHONECALL_INFO_STR, platform.getValue(), phoneCallback.getCallbackId(), phoneCallback.getStartTime(), phoneCallback.getEndTime(), phoneCallback.getStopReason(), duration);
		
		System.out.println(url);
		
		JSONObject response = HttpHelper.httpGet(url);
		
		if(!response.containsKey("errorCode") || response.getInteger("errorCode") != 0){
			throw new FLException(910127, "呼叫信息更新失败");
		}
		
		return 0;
	}

	@Override
	public int recordend(PhoneCallback phoneCallback) throws FLException {
		
		System.out.println("phone callback service recordend");
		
		String phoneurl = isvConfigDao.queryIsvConfig("phoneurl").getValue();
		String phonekey = isvConfigDao.queryIsvConfig("phonekey").getValue();
		String phonetoken = isvConfigDao.queryIsvConfig("phonetoken").getValue();
		
		System.out.println(MD5Helper.MD5(String.format("%s%s%s", phonekey, phonetoken, phoneCallback.getTi())));
		System.out.println(phoneCallback.getAu());
		
		if(!MD5Helper.MD5(String.format("%s%s%s", phonekey, phonetoken, phoneCallback.getTi())).equals(phoneCallback.getAu())){
			throw new FLException(910129, "呼叫验证失败");
		}
		
		IsvConfigPO platform = isvConfigDao.queryIsvConfig("platform");
		
		List<NameValuePair> params = new ArrayList<NameValuePair>();
		
		params.add(new NameValuePair("appId", phonekey));
		params.add(new NameValuePair("fyCallId", phoneCallback.getCallbackId()));
		params.add(new NameValuePair("ti", String.valueOf(phoneCallback.getTi())));
		params.add(new NameValuePair("ver", "2.1.0"));
		params.add(new NameValuePair("au", phoneCallback.getAu()));
		
		System.out.println(phoneurl);
		System.out.println(phonekey);
		System.out.println(phonetoken);
		System.out.println(phoneCallback.getCallbackId());
		System.out.println(String.valueOf(phoneCallback.getTi()));
		System.out.println("2.1.0");
		System.out.println(phoneCallback.getAu());
		
		String result = post(String.format("%s/api/getRecordDownUrl", phoneurl), params);
		
		System.out.println(result);

		JSONObject response = JSONObject.parseObject(result);
		
		if(response != null && response.getInteger("resultCode") == 0){
			
			String downurl = response.getString("result");
			
			System.out.println(downurl);
			
			String url = String.format(Api.API_UPDATE_PHONECALL_RECORD_STR, platform.getValue(), phoneCallback.getCallbackId(), "2", downurl);
			
			response = HttpHelper.httpGet(url);
			
			System.out.println(response);
			
			if(!response.containsKey("errorCode") || response.getInteger("errorCode") != 0){
				throw new FLException(910128, "呼叫记录更新失败");
			}
		}
		
		return 0;
	}

	public static String post(String url, List<NameValuePair> pairs) throws FLException {

		HttpClient client = new HttpClient();

		PostMethod method = new PostMethod(url);
		NameValuePair[] array = new NameValuePair[pairs.size()];
		method.setRequestBody(pairs.toArray(array));
		
		method.setRequestHeader("Connection", "close");
		method.addRequestHeader("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");

		try {
			client.executeMethod(method);

			return method.getResponseBodyAsString();
		} catch (Exception e) {
			e.printStackTrace();
			throw new FLException(910000, "系统处理问题");
		} finally {
			method.releaseConnection();
			client.getHttpConnectionManager().closeIdleConnections(0);
		}
	}
	
	public static void main(String[] args) throws FLException, UnsupportedEncodingException {
		
//		String phoneurl = "http://api.feiyucloud.com/api/callback";
//		String phonekey = "9696109CBF6C13C120EC1221921FB86A";
//		String phonetoken = "599DCFC6CE4079C13D48FCFB5ECA2F71";
//		
//		String ti = String.valueOf(System.currentTimeMillis());
//		String au = MD5Helper.MD5(String.format("%s%s%s", phonekey, phonetoken, ti));
//		
//		List<NameValuePair> params = new ArrayList<NameValuePair>();
//		
//		params.add(new NameValuePair("caller", "13840085846"));
//		params.add(new NameValuePair("callee", "17640241918"));
//		params.add(new NameValuePair("maxCallMinute", "30"));
//		params.add(new NameValuePair("showNumberType", "1"));
//		params.add(new NameValuePair("ifRecord", "1"));
//		params.add(new NameValuePair("calleeDistrictCode", "86"));
//		params.add(new NameValuePair("appServerExtraData", "1601010001"));
//		params.add(new NameValuePair("ti", ti));
//		params.add(new NameValuePair("au", au));
//		params.add(new NameValuePair("appId", phonekey));
//
//		JSONObject response = JSONObject.parseObject(post(phoneurl, params));
//		
//		System.out.println(response.toString());
//		System.out.println(response.getInteger("resultCode"));
//		System.out.println(response.getString("resultMsg"));
		
//		String url = "http://192.168.5.21/ping.do?startTime=2016-01-01 00:00:00";
//		String url = "http://www.baidu.com";
		
//		HttpHelper.httpGet(URLEncoder.encode(url));
//		
		String url = "http://61.161.185.22:30002//updatePhoneCallForRecord.do?phoneCall.callbackId=08b3eea97a7549959e10307f59ac0331&phoneCall.recordType=2&phoneCall.recordUrl=http://cdnrecord.feiyucloud.com/08b3eea97a7549959e10307f59ac0331.mp3?e=1510977702&token=V4Irfp-wiMxCnDoqbckh0BdWkatgW59X2jAFTxSr:LhFfJONXHf1Nr7oSEbNNmbezYFA=";

		HttpHelper.httpGet(url);
//		
//		System.out.println(String.format(Api.API_UPDATE_PHONECALL_INFO_STR, "http://61.161.185.22:30002/", "ffe8628ca5904a59a570d7154048fa62", "2017-10-25%2014:17:34", "2017-10-25 14:17:56", 2, 21900));
		
	}

}

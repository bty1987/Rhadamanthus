/**
 * @File Name		: QRCodeServiceImpl.java
 * @Package   	: com.fanglin.common.service.impl
 * @Version		: 1.0
 * @Date			: 2018-7-4
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.wechat.service.impl;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSONObject;
import com.fanglin.wechat.dao.WeChatAccessTokenDao;
import com.fanglin.wechat.po.WeChatAccessTokenPO;
import com.fanglin.wechat.service.QRCodeService;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.system.po.IsvConfigPO;
import com.fanglin.utils.HttpHelper;
import com.fanglin.wechat.utils.WXApi;

@Service("qrcodeService")
@Transactional(readOnly=true)
public class QRCodeServiceImpl implements QRCodeService {
	
	@Autowired
	private IsvConfigDao isvConfigDao;
	
	@Autowired
	private WeChatAccessTokenDao wAccessTokenDao;

	@Override
	public String qrcode(int type, String unionId) {
		
		IsvConfigPO wapi = isvConfigDao.queryIsvConfig("wapi");
		IsvConfigPO openapi = isvConfigDao.queryIsvConfig("openapi");
		IsvConfigPO appid = isvConfigDao.queryIsvConfig("appid", IsvConfigPO.TYPE_WEIXIN_PUBLIC_INT, 1);
		IsvConfigPO fanglinserver = isvConfigDao.queryIsvConfig("fanglinserver");
		
		String state = String.format("type:%s,unionId:%s", type, unionId);
		
		String content = String.format("%sconnect/oauth2/authorize?appid=%s&redirect_uri=%swechat/index.html&response_type=code&state=%s&scope=snsapi_base#wechat_redirect", openapi.getValue(), appid.getValue(), fanglinserver.getValue(), state);
		
		WeChatAccessTokenPO wAccessTokenPO = wAccessTokenDao.queryAccessToken(0);
		
		String url = String.format(WXApi.WXAPI_SHORT_URL_STR, wapi.getValue(), wAccessTokenPO.getAccesstoken());
		
		System.out.println(content);
		
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("action", "long2short");
		params.put("long_url", content);
		
		JSONObject response = HttpHelper.httpPost(url, params);
		
		if (response != null && response.containsKey("errcode") && response.getInteger("errcode") == 0){
			System.out.println(response.getString("short_url"));
			return response.getString("short_url");
		}else{
			System.out.println(response);
			return "";
		}
	}
	
	public static void main(String[] args) {
		
		String url = String.format(WXApi.WXAPI_SHORT_URL_STR, "https://api.weixin.qq.com", "16_4cEO7U4N0YXSLXpg1Jtf9pwM2MQgo3y6LQlEDOpuZywlyaPcGuhxU2ZxOdRj4hT3R2j3ipY5T6uqLkkDxet-jdXSYOwmCIeyjF6fckU6Y1tlYItM4Bvbcm17lQyhIInAa8W96bTcVjQImifMAZDeAEAPOS");
		
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("action", "long2short");
		params.put("long_url", "http://fanglin.vip/activity/1201m.html");
		
		JSONObject response = HttpHelper.httpPost(url, params);
		
		System.out.println(response);
		
	}

}

/**
 * @File Name		: WAccessTokenServiceImpl.java
 * @Package   	: com.fanglin.common.service.impl
 * @Version		: 1.0
 * @Date			: 2016-5-2
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.service.impl;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSONObject;
import com.fanglin.common.dao.WAccessTokenDao;
import com.fanglin.common.dao.WJsapiTicketDao;
import com.fanglin.common.po.WAccessTokenPO;
import com.fanglin.common.po.WJsapiTicketPO;
import com.fanglin.common.service.WAccessTokenService;
import com.fanglin.common.vo.WAccessTokenVO;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.system.po.IsvConfigPO;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.HttpHelper;
import com.fanglin.utils.WXApi;

@Service("wAccessTokenService")
@Transactional(readOnly=true)
public class WAccessTokenServiceImpl implements WAccessTokenService {
	
	@Autowired
	private IsvConfigDao isvConfigDao;
	
	@Autowired
	private WAccessTokenDao wAccessTokenDao;
	
	@Autowired
	private WJsapiTicketDao wJsapiTicketDao;
	
	@Override
	public WAccessTokenVO queryWAccessTokenForNew(String company) {
		
		WAccessTokenPO wAccessTokenPO = wAccessTokenDao.queryWAccessTokenForNew(FormatUtil.decodeCompany(company));
		WAccessTokenVO wAccessTokenVO = new WAccessTokenVO();
		
		BeanUtil.copyProperties(wAccessTokenPO, wAccessTokenVO);
		
		return wAccessTokenVO;
	}

	@Override
	@Transactional(rollbackFor=Exception.class)
	public int makeWAccessToken(short type, String company) {
		
		int $company = FormatUtil.decodeCompany(company);
		
		IsvConfigPO wapi = isvConfigDao.queryIsvConfig("wapi");
		IsvConfigPO appid = isvConfigDao.queryIsvConfig("appid", type, $company);
		IsvConfigPO appsecret = isvConfigDao.queryIsvConfig("appsecret", type, $company);
		
		String url = String.format(WXApi.WXAPI_GET_TOKEN_STR, wapi.getValue(), appid.getValue(), appsecret.getValue());
		
		JSONObject response = HttpHelper.httpGet(url);
		
		if(response != null && response.containsKey("access_token")){
			WAccessTokenPO wAccessTokenPO = new WAccessTokenPO(response.getString("access_token"), new Date().getTime(), FormatUtil.decodeCompany(company));
			
			wAccessTokenDao.save(wAccessTokenPO);
			
			url = String.format(WXApi.WXAPI_GET_JSAPI_TICKET_STR, wapi.getValue(), wAccessTokenPO.getAccesstoken());
			
			response = HttpHelper.httpGet(url);
			
			if(response != null && response.containsKey("ticket")){
				
				WJsapiTicketPO wJsapiTicketPO = new WJsapiTicketPO(response.getString("ticket"), new Date().getTime(), FormatUtil.decodeCompany(company));
				
				wJsapiTicketDao.save(wJsapiTicketPO);
			}
		}
		
		return 0;
	}

	@Override
	@Transactional(rollbackFor=Exception.class)
	public int deleteWAccessTokenByOperateTime() {
		
		long currentTime = new Date().getTime();
		
		wAccessTokenDao.deleteWAccessTokenByOperateTime(currentTime);
		wJsapiTicketDao.deleteWJsapiTicketByOperateTime(currentTime);
		
		return 0;
	}

}

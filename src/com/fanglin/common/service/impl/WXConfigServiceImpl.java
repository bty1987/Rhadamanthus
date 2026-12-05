/**
 * @File Name		: WXConfigServiceImpl.java
 * @Package   	: com.fanglin.common.service.impl
 * @Version		: 1.0
 * @Date			: 2016-5-2
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.service.impl;

import java.net.URLDecoder;
import java.security.MessageDigest;
import java.util.Formatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.common.service.WJsapiTicketService;
import com.fanglin.common.service.WXConfigService;
import com.fanglin.common.vo.WXConfigVO;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.system.po.IsvConfigPO;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.WXApi;

@Service("wxConfigService")
@Transactional(readOnly=true)
public class WXConfigServiceImpl implements WXConfigService {
	
	public static Logger logger = LoggerFactory.getLogger(WXConfigService.class);
	
	@Autowired
	private WJsapiTicketService wJsapiTicketService;
	
	@Autowired
	private IsvConfigDao isvConfigDao;
	
	@Override
	@SuppressWarnings("deprecation")
	public WXConfigVO queryWXConfig(WXConfigVO wxConfigVO) {
		
		String url = wxConfigVO.getUrl();
		String query = wxConfigVO.getQuery();
		
		if(query != null){
			url = url + "?" + URLDecoder.decode(query);
		}
		
		IsvConfigPO noncestr = isvConfigDao.queryIsvConfig("noncestr");
		IsvConfigPO corpid = isvConfigDao.queryIsvConfig("corpid", IsvConfigPO.TYPE_WEIXIN_PUBLIC_INT, FormatUtil.decodeCompany(wxConfigVO.getCompany()));
		
		long timeStamp = System.currentTimeMillis() / 1000;
		
		String signedUrl = url;
		String ticket = null;
		String signature = null;
		
		try {
			ticket = wJsapiTicketService.queryWJsapiTicketForNew(wxConfigVO.getCompany()).getJsapiticket();
			signature = sign(ticket, noncestr.getValue(), timeStamp, signedUrl);
			
			wxConfigVO.setConfig(signature, noncestr.getValue(), timeStamp, corpid.getValue());
			
		} catch (Exception e) {
			logger.error(e.getMessage());
		}
		
		
		return wxConfigVO;
	}
	
	@Override
	@SuppressWarnings("deprecation")
	public String getConfig(String urlString, String queryString, String company){
		
		String url;
		String queryStringEncode = null;
		
		if(queryString != null){
			queryStringEncode = URLDecoder.decode(queryString);
			url = urlString + "?" + queryStringEncode;
		}else{
			url = urlString;
		}
		
		IsvConfigPO noncestr = isvConfigDao.queryIsvConfig("noncestr");
		long timeStamp = System.currentTimeMillis() / 1000;
		String signedUrl = url;
		String ticket = null;
		String signature = null;
		
		try {
			ticket = wJsapiTicketService.queryWJsapiTicketForNew(company).getJsapiticket();
			signature = sign(ticket, noncestr.getValue(), timeStamp, signedUrl);
		} catch (Exception e) {
			logger.error(e.getMessage());
		}
		
		IsvConfigPO appid = isvConfigDao.queryIsvConfig("appid", IsvConfigPO.TYPE_WEIXIN_PUBLIC_INT, FormatUtil.decodeCompany(company));
		
		return "({signature:'" + signature + "',nonceStr:'" + noncestr.getValue() + "',timeStamp:'" + timeStamp + "',appId:'" + appid.getValue() + "'})";
	}

	public static String sign(String ticket, String nonceStr, long timeStamp, String url) {
		
		String signInfo = "";
		String plain = String.format(WXApi.WXAPI_SIGN_STR, ticket, nonceStr, String.valueOf(timeStamp), url);
		
		try {
			MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
			
			sha1.reset();
			sha1.update(plain.getBytes("UTF-8"));
			
			signInfo = bytesToHex(sha1.digest());
		} catch (Exception e) {
			logger.error(e.getMessage());
		} 
		
		return signInfo;
	}
	
	private static String bytesToHex(byte[] hash) {
		Formatter formatter = new Formatter();
        for (byte b : hash){
            formatter.format("%02x", b);
        }
        String result = formatter.toString();
        formatter.close();
        return result;
	}

}

/**
 * @File Name		: DDConfigServiceImpl.java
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

import com.fanglin.common.service.DDConfigService;
import com.fanglin.common.service.DJsapiTicketService;
import com.fanglin.common.vo.DDConfigVO;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.system.po.IsvConfigPO;
import com.fanglin.utils.DDApi;
import com.fanglin.utils.FormatUtil;

@Service("ddConfigService")
public class DDConfigServiceImpl implements DDConfigService {

	public static Logger logger = LoggerFactory.getLogger(DDConfigService.class);

	@Autowired
	private DJsapiTicketService dJsapiTicketService;

	@Autowired
	private IsvConfigDao isvConfigDao;

	@Override
	@SuppressWarnings("deprecation")
	public DDConfigVO queryDDConfig(DDConfigVO ddConfigVO) {

		String url = ddConfigVO.getUrl();
		String query = ddConfigVO.getQuery();

		if (query != null) {
			url = url + "?" + URLDecoder.decode(query);
		}

		IsvConfigPO noncestr = isvConfigDao.queryIsvConfig("noncestr");
		IsvConfigPO corpid = isvConfigDao.queryIsvConfig("corpid", IsvConfigPO.TYPE_DINGTALK_INT, FormatUtil.decodeCompany(ddConfigVO.getCompany()));

		long timeStamp = System.currentTimeMillis() / 1000;

		String signedUrl = url;
		String ticket = null;
		String signature = null;

		try {
			ticket = dJsapiTicketService.queryDJsapiTicketForNew(ddConfigVO.getCompany()).getJsapi();

			signature = sign(ticket, noncestr.getValue(), timeStamp, signedUrl);

			ddConfigVO.setConfig(signature, noncestr.getValue(), timeStamp, corpid.getValue());

		} catch (Exception e) {
			logger.error(e.getMessage());
		}

		return ddConfigVO;
	}

	public static String sign(String ticket, String nonceStr, long timeStamp, String url) {

		String signInfo = "";
		String plain = String.format(DDApi.DDAPI_SIGN_STR, ticket, nonceStr, String.valueOf(timeStamp), url);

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
		for (byte b : hash) {
			formatter.format("%02x", b);
		}
		String result = formatter.toString();
		formatter.close();
		return result;
	}

}

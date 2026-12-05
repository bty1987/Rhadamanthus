/**
 * @File Name		: WXAppServerImpl.java
 * @Package   	: com.fanglin.common.service.impl
 * @Version		: 1.0
 * @Date			: 2017-5-14
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.service.impl;

import java.io.UnsupportedEncodingException;
import java.security.InvalidAlgorithmParameterException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSONObject;
import com.fanglin.common.dao.WAccessTokenDao;
import com.fanglin.common.dao.WXAppSessionDao;
import com.fanglin.common.dao.WXOpenUnionDao;
import com.fanglin.common.po.WAccessTokenPO;
import com.fanglin.common.po.WXAppSessionPO;
import com.fanglin.common.po.WXOpenUnionPO;
import com.fanglin.common.service.WXAppServer;
import com.fanglin.common.vo.WXGroupInfoVO;
import com.fanglin.common.vo.WXPhoneInfoVO;
import com.fanglin.common.vo.WXUserInfoVO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.AES;
import com.fanglin.core.security.WxPKCS7Encoder;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.system.po.IsvConfigPO;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.HttpHelper;
import com.fanglin.utils.WXApi;

@Service("wxAppServer")
@Transactional(readOnly = true)
public class WXAppServerImpl implements WXAppServer {

	@Autowired
	private WAccessTokenDao wAccessTokenDao;

	@Autowired
	private WXAppSessionDao wxAppSessionDao;

	@Autowired
	private WXOpenUnionDao wxOpenUnionDao;

	@Autowired
	private IsvConfigDao isvConfigDao;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public WXUserInfoVO makeSession(String code, String company) throws FLException {

		int $company = FormatUtil.decodeCompany(company);

		WXUserInfoVO wxUserInfoVO = null;
		WXAppSessionPO wxAppSessionPO = wxAppSessionDao.queryWxAppSessionByCode(code);

		if (wxAppSessionPO != null) {
			throw new FLException(910116, "Session信息已存在");
		}

		IsvConfigPO wapi = isvConfigDao.queryIsvConfig("wapi");
		IsvConfigPO appid = isvConfigDao.queryIsvConfig("appid", IsvConfigPO.TYPE_WEIXIN_APPLET_INT, $company);
		IsvConfigPO appsecret = isvConfigDao.queryIsvConfig("appsecret", IsvConfigPO.TYPE_WEIXIN_APPLET_INT, $company);

		String url = String.format(WXApi.WAAPI_GET_SESSION_STR, wapi.getValue(), appid.getValue(), appsecret.getValue(), code);

		JSONObject response = HttpHelper.httpGet(url);

		if (response != null && response.containsKey("session_key")) {

			String sessionKey = response.getString("session_key");
			String openId = response.getString("openid");
			String unionId = response.getString("unionid");

			if (openId == null || unionId == null) return wxUserInfoVO;

			wxAppSessionPO = new WXAppSessionPO(code, sessionKey, openId, new Date().getTime());

			wxAppSessionDao.save(wxAppSessionPO);

			wxUserInfoVO = new WXUserInfoVO(openId, unionId);

			WXOpenUnionPO wxOpenUnionPO = wxOpenUnionDao.queryWxOpenUnion(openId);

			if (wxOpenUnionPO == null || wxOpenUnionPO.getCompany() != $company) {
				wxOpenUnionPO = new WXOpenUnionPO(unionId, openId, WXOpenUnionPO.TYPE_APPLET_INT, $company);

				wxOpenUnionDao.save(wxOpenUnionPO);
			}
		} else {
			System.out.println(url);
			System.out.println(response.toJSONString());
		}

		return wxUserInfoVO;
	}

	@Override
	public WXUserInfoVO queryUserInfo(String code, String encryptedData, String iv, String company) throws FLException {

		int $company = FormatUtil.decodeCompany(company);

		IsvConfigPO wapi = isvConfigDao.queryIsvConfig("wapi");
		IsvConfigPO appid = isvConfigDao.queryIsvConfig("appid", IsvConfigPO.TYPE_WEIXIN_APPLET_INT, $company);
		IsvConfigPO appsecret = isvConfigDao.queryIsvConfig("appsecret", IsvConfigPO.TYPE_WEIXIN_APPLET_INT, $company);

		String url = String.format(WXApi.WAAPI_GET_SESSION_STR, wapi.getValue(), appid.getValue(), appsecret.getValue(), code);

		JSONObject response = HttpHelper.httpGet(url);

		if (response == null || !response.containsKey("session_key")) {
			throw new FLException(910117, "获取用户信息失败");
		}

		String sessionKey = response.getString("session_key");

		AES aes = new AES();

		try {
			byte[] resultByte = aes.decrypt(Base64.decodeBase64(encryptedData), Base64.decodeBase64(sessionKey), Base64.decodeBase64(iv));

			if (null != resultByte && resultByte.length > 0) {
				String userInfo = new String(WxPKCS7Encoder.decode(resultByte));

				return JSONObject.parseObject(userInfo, WXUserInfoVO.class);
			}
		} catch (Exception e) {
			throw new FLException(910117, "获取用户信息失败");
		}

		return null;
	}

	@Override
	public WXUserInfoVO queryUserInfo(String code, String encryptedData, String iv) throws FLException {

		WXUserInfoVO wUserInfoVO = null;

		WXAppSessionPO wxAppSessionPO = wxAppSessionDao.queryWxAppSessionByCode(code);

		if (wxAppSessionPO == null) {
			throw new FLException(910118, "Session信息不存在");
		}

		AES aes = new AES();

		try {
			byte[] resultByte = aes.decrypt(Base64.decodeBase64(encryptedData), Base64.decodeBase64(wxAppSessionPO.getSessionKey()), Base64.decodeBase64(iv));

			if (null != resultByte && resultByte.length > 0) {
				String userInfo = new String(WxPKCS7Encoder.decode(resultByte));

				wUserInfoVO = JSONObject.parseObject(userInfo, WXUserInfoVO.class);
			}
		} catch (Exception e) {
			throw new FLException(910117, "获取用户信息失败");
		}

		return wUserInfoVO;
	}

	@Override
	public WXGroupInfoVO queryGroupInfo(String code, String encryptedData, String iv) throws FLException {

		WXGroupInfoVO wxGroupInfoVO = null;

		WXAppSessionPO wxAppSessionPO = wxAppSessionDao.queryWxAppSessionByCode(code);

		if (wxAppSessionPO == null) {
			throw new FLException(910118, "Session信息不存在");
		}

		AES aes = new AES();

		try {
			byte[] resultByte = aes.decrypt(Base64.decodeBase64(encryptedData), Base64.decodeBase64(wxAppSessionPO.getSessionKey()), Base64.decodeBase64(iv));

			if (null != resultByte && resultByte.length > 0) {
				String userInfo = new String(WxPKCS7Encoder.decode(resultByte));

				System.out.println(userInfo);

				wxGroupInfoVO = JSONObject.parseObject(userInfo, WXGroupInfoVO.class);
			}
		} catch (Exception e) {
			throw new FLException(910131, "获取群信息失败");
		}

		return wxGroupInfoVO;
	}

	@Override
	public WXPhoneInfoVO queryPhoneInfo(String code, String encryptedData, String iv, String company) throws FLException {

		int $company = FormatUtil.decodeCompany(company);

		WAccessTokenPO wAccessTokenPO = wAccessTokenDao.queryWAccessTokenForNew($company);

		IsvConfigPO wapi = isvConfigDao.queryIsvConfig("wapi");

		String url = String.format(WXApi.WXAPI_GET_PHONE_INFO_STR, wapi.getValue(), wAccessTokenPO.getAccesstoken());

		Map<String, String> params = new HashMap<String, String>();

		params.put("code", code);

		JSONObject response = HttpHelper.httpPost(url, params);

		WXPhoneInfoVO wxPhoneInfoVO = null;

		if (response == null) {
			throw new FLException(910117, "获取用户信息失败");
		}

		if (response.containsKey("errcode") && response.getInteger("errcode") != 0) {
			System.out.println(response.toJSONString());
			throw new FLException(910117, "获取用户信息失败");
		}

		wxPhoneInfoVO = JSONObject.parseObject(JSONObject.toJSONString(response.get("phone_info")), WXPhoneInfoVO.class);

		return wxPhoneInfoVO;
	}

	@Override
	public int deleteSession() {

		wxAppSessionDao.deleteWxAppSession(new Date().getTime());

		return 0;
	}

	public static void main(String[] args) throws InvalidAlgorithmParameterException, UnsupportedEncodingException {

		String encryptedData = "72K90xnFsFo/GrykmsQmCqqN8G9hZvF6YfNU9sLu4roLSWGnHhXy+AibcOtJzCISCrpzPwI6NJroHIkbna7ou6kuf9L9swF/xVF2AR7EZ1vrJutNUcGh1+GZnKCwtGzJ1IFF6Giq4HEO9v8SetDZdg==";

		String sessionKey = "GQ829V784Xx9wEchlrvJCw==";

		String iv = "EoXELliqD11yJe7tULRfKQ==";

		AES aes = new AES();

		byte[] resultByte = aes.decrypt(Base64.decodeBase64(encryptedData), Base64.decodeBase64(sessionKey), Base64.decodeBase64(iv));

		System.out.println(resultByte);
		System.out.println(new String(Base64.decodeBase64(encryptedData), "UTF-8"));
		System.out.println(new String(Base64.decodeBase64(sessionKey)));
		System.out.println(Base64.decodeBase64(iv));

		String userInfo = new String(WxPKCS7Encoder.decode(resultByte));

		System.out.println(userInfo);

	}

}

/**
 * @File Name		: WOpenAccessTokenServiceImpl.java
 * @Package   	: com.fanglin.common.service.impl
 * @Version		: 1.0
 * @Date			: 2016-6-4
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
import com.fanglin.common.dao.WOpenAccessTokenDao;
import com.fanglin.common.po.WOpenAccessTokenPO;
import com.fanglin.common.service.WOpenAccessTokenService;
import com.fanglin.common.vo.WXConfigVO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.system.po.IsvConfigPO;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.HttpHelper;
import com.fanglin.utils.WXApi;

@Service("wOpenAccessTokenService")
@Transactional(readOnly = true)
public class WOpenAccessTokenServiceImpl implements WOpenAccessTokenService {

	@Autowired
	private WOpenAccessTokenDao wOpenAccessTokenDao;

	@Autowired
	private IsvConfigDao isvConfigDao;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int queryAccessTokenByCode(WXConfigVO wxConfigVO, String company) throws FLException {

		String code = wxConfigVO.getCode();
		int $company = FormatUtil.decodeCompany(company);

		WOpenAccessTokenPO wOpenAccessTokenPO = wOpenAccessTokenDao.queryWOpenAccessTokenByCode(code);

		IsvConfigPO wapi = isvConfigDao.queryIsvConfig("wapi");
		IsvConfigPO appid = isvConfigDao.queryIsvConfig("appid", IsvConfigPO.TYPE_WEIXIN_PUBLIC_INT, $company);
		IsvConfigPO appsecret = isvConfigDao.queryIsvConfig("appsecret", IsvConfigPO.TYPE_WEIXIN_PUBLIC_INT, $company);

		if (wOpenAccessTokenPO == null) {
			String url = String.format(WXApi.WXAPI_GET_ACCESS_TOKEN_STR, wapi.getValue(), appid.getValue(), appsecret.getValue(), code);

			JSONObject response = HttpHelper.httpGet(url);

			if (response != null && response.containsKey("access_token")) {

				String accessToken = response.getString("access_token");
				String openId = response.getString("openid");

				wxConfigVO.setAccessToken(accessToken);
				wxConfigVO.setOpenId(openId);

				wOpenAccessTokenPO = new WOpenAccessTokenPO(code, accessToken, openId, new Date().getTime());

				wOpenAccessTokenDao.save(wOpenAccessTokenPO);
			} else {
				throw new FLException(910105, "获取信息失败,请重新打开页面");
			}
		} else {
			wxConfigVO.setAccessToken(wOpenAccessTokenPO.getAccesstoken());
			wxConfigVO.setOpenId(wOpenAccessTokenPO.getOpenId());
		}

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteWOpenAccessTokenByOperateTime() {

		wOpenAccessTokenDao.deleteWOpenAccessTokenByOperateTime(new Date().getTime());

		return 0;
	}

}

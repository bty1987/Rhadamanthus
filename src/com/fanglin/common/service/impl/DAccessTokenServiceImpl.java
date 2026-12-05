/**
 * @File Name		: DAccessTokenServiceImpl.java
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
import com.fanglin.common.dao.DAccessTokenDao;
import com.fanglin.common.dao.DJsapiTicketDao;
import com.fanglin.common.po.DAccessTokenPO;
import com.fanglin.common.po.DJsapiTicketPO;
import com.fanglin.common.service.DAccessTokenService;
import com.fanglin.common.vo.DAccessTokenVO;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.system.po.IsvConfigPO;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.DDApi;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.HttpHelper;

@Service("dAccessTokenService")
@Transactional(readOnly = true)
public class DAccessTokenServiceImpl implements DAccessTokenService {

	@Autowired
	private IsvConfigDao isvConfigDao;

	@Autowired
	private DAccessTokenDao dAccessTokenDao;

	@Autowired
	private DJsapiTicketDao dJsapiTicketDao;

	@Override
	public DAccessTokenVO queryDAccessTokenForNew(String company) {

		DAccessTokenPO dAccessTokenPO = dAccessTokenDao.queryDAccessTokenForNew(FormatUtil.decodeCompany(company));
		DAccessTokenVO dAccessTokenVO = new DAccessTokenVO();

		BeanUtil.copyProperties(dAccessTokenPO, dAccessTokenVO);

		return dAccessTokenVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int makeDAccessToken(String company) {

		int $company = FormatUtil.decodeCompany(company);

		IsvConfigPO oapi = isvConfigDao.queryIsvConfig("oapi");
		IsvConfigPO corpid = isvConfigDao.queryIsvConfig("corpid", IsvConfigPO.TYPE_DINGTALK_INT, $company);
		IsvConfigPO secret = isvConfigDao.queryIsvConfig("secret", IsvConfigPO.TYPE_DINGTALK_INT, $company);

		if (corpid == null) {
			return 1;
		}

		String url = String.format(DDApi.DDAPI_GET_TOKEN_STR, oapi.getValue(), corpid.getValue(), secret.getValue());

		JSONObject response = HttpHelper.httpGet(url);

		if (response != null && response.containsKey("access_token")) {

			DAccessTokenPO dAccessTokenPO = new DAccessTokenPO(response.getString("access_token"), new Date().getTime(), FormatUtil.decodeCompany(company));

			dAccessTokenDao.save(dAccessTokenPO);

			url = String.format(DDApi.DDAPI_GET_JSAPI_TICKET_STR, oapi.getValue(), dAccessTokenPO.getAccesstoken());

			response = HttpHelper.httpGet(url);

			if (response != null && response.containsKey("ticket")) {

				DJsapiTicketPO dJsapiTicketPO = new DJsapiTicketPO(response.getString("ticket"), new Date().getTime(), FormatUtil.decodeCompany(company));

				dJsapiTicketDao.save(dJsapiTicketPO);
			}
		} else {
			System.out.println(url);
			System.out.println(response.toJSONString());
		}

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int batchmakeDAccessToken(String company) {

		int $company = FormatUtil.decodeCompany(company);

		for (int i = 0; i <= $company; i++) {
			makeDAccessToken(String.valueOf(FormatUtil.encodeCompany(i)));
		}

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteDAccessTokenByOperateTime() {

		long currentTime = new Date().getTime();

		dAccessTokenDao.deleteDAccessTokenByOperateTime(currentTime);
		dJsapiTicketDao.deleteDJsapiTicketByOperateTime(currentTime);

		return 0;
	}

	public static void main(String[] args) {
		System.out.println(FormatUtil.decodeCompany("4981001233"));
		System.out.println(FormatUtil.encodeCompany(99));
		System.out.println(FormatUtil.encodeCompany(100));
	}

}

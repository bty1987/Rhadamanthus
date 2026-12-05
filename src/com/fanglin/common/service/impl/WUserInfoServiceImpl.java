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
import com.fanglin.common.dao.WXOpenUnionDao;
import com.fanglin.common.dao.WXUserInfoDao;
import com.fanglin.common.po.WAccessTokenPO;
import com.fanglin.common.po.WXOpenUnionPO;
import com.fanglin.common.po.WXUserInfoPO;
import com.fanglin.common.service.WUserInfoService;
import com.fanglin.common.vo.WXUserInfoVO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.system.po.IsvConfigPO;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.HttpHelper;
import com.fanglin.utils.WXApi;

@Service("wUserInfoService")
@Transactional(readOnly = true)
public class WUserInfoServiceImpl implements WUserInfoService {

	@Autowired
	private WAccessTokenDao wAccessTokenDao;

	@Autowired
	private WXUserInfoDao wxUserInfoDao;

	@Autowired
	private WXOpenUnionDao wxOpenUnionDao;

	@Autowired
	private IsvConfigDao isvConfigDao;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public WXUserInfoVO queryWuserInfo(String openId, String company) throws FLException {

		int $company = FormatUtil.decodeCompany(company);

		WXUserInfoVO wUserInfoVO = new WXUserInfoVO();

		WAccessTokenPO wAccessTokenPO = wAccessTokenDao.queryWAccessTokenForNew($company);

		IsvConfigPO wapi = isvConfigDao.queryIsvConfig("wapi");

		String url = String.format(WXApi.WXAPI_GET_USER_INFO_STR, wapi.getValue(), wAccessTokenPO.getAccesstoken(), openId);

		JSONObject response = HttpHelper.httpGet(url);

		if (response != null && response.containsKey("openid")) {

			if (response.getInteger("subscribe") != 1) {
				throw new FLException(910136, "用户未关注公众号");
			}

			wUserInfoVO = JSONObject.parseObject(response.toJSONString(), WXUserInfoVO.class);

			WXUserInfoPO wxUserInfoPO = wxUserInfoDao.queryWxUserInfoByUnionId(wUserInfoVO.getUnionid());

			if (wxUserInfoPO == null) {
				wxUserInfoPO = new WXUserInfoPO();

				BeanUtil.copyProperties(wUserInfoVO, wxUserInfoPO);

				wxUserInfoPO.setCreateTime(new Date().getTime());

				wxUserInfoDao.save(wxUserInfoPO);
			}

			WXOpenUnionPO wxOpenUnionPO = wxOpenUnionDao.queryWxOpenUnion(openId);

			if (wxOpenUnionPO == null) {
				wxOpenUnionPO = new WXOpenUnionPO(wUserInfoVO.getUnionid(), openId, WXOpenUnionPO.TYPE_PUBLIC_INT, 1);

				wxOpenUnionDao.save(wxOpenUnionPO);
			}
		} else {
			throw new FLException(910119, "获取用户信息失败");
		}

		return wUserInfoVO;
	}

}

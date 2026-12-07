package com.fanglin.information.service.impl;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSONObject;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.factory.service.AuthTokenService;
import com.fanglin.information.dao.AssassinDao;
import com.fanglin.information.po.AssassinPO;
import com.fanglin.information.service.AssassinService;
import com.fanglin.personel.po.UserPO;
import com.fanglin.system.dao.SystemConfigDao;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.HttpUtil;
import com.fanglin.utils.LogUtils;
import com.fanglin.utils.SystemConfig;


@Service("assassinService")
@Transactional(readOnly=true)
public class AssassinServiceImpl implements AssassinService {
	
	protected Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private AssassinDao assassinDao;

	@Autowired
	private SystemConfigDao systemConfigDao;

	@Autowired
	private AuthTokenService authTokenService;

	// 类级 readOnly=true 的方法级覆盖: 代理转发落 assassinDao.save 审计行(99), 只读事务下被静默吞;
	// issueProxy/revoke 本身 REQUIRES_NEW 不受外层影响, 此注解只为审计写生效
	@Transactional(rollbackFor = Exception.class)
	public int proxy(String server, String api, String params, String content, UserPO userPO) throws FLException {

		server = systemConfigDao.querySystemConfig(server).getValue();

		String authentication;

		// E2(2026-12-04): 开关 authProxyLocalToken(缺省关)开启后改本地签发 5min 代理令牌, 不再经 requestAuthCode+静态 secret;
		// 所有被代理的目标 war 须已部署认证 jar 方可开启; 令牌用后 finally 吊销
		String proxyToken = null;

		if (SystemConfig.getBoolean("authProxyLocalToken", false)) {

			try {
				proxyToken = authTokenService.issueProxy(userPO.getUserId(), "server-proxy");
			} catch (Exception e) {
				LogUtils.logging(logger, e, "issueProxy", "information");
			}

			if (proxyToken == null) {
				throw new FLException(110010, "请求处理失败");
			}

			authentication = proxyToken;
		} else {

			String communion = systemConfigDao.querySystemConfig("communion").getValue();
			String code = systemConfigDao.querySystemConfig("tokenkey").getValue();
			String secret = systemConfigDao.querySystemConfig("tokensecret").getValue();

			String str = String.format("%s/requestAuthCode.do?userId=%s&code=%s&secret=%s", communion, userPO.getUserId(), code, secret);
			JSONObject result  = HttpUtil.httpGet(str);

			if(result != null && result.containsKey("authentication")){
				authentication = result.get("authentication").toString();
			}else{
				throw new FLException(110010, "请求处理失败");
			}
		}

		try {

			String url = String.format("%s/%s?authentication=%s&%s",server, api, authentication, params);
		
			JSONObject results  = HttpUtil.httpGet(url);

			int errorCode = results.getInteger("errorCode");
			String errorMsg = results.getString("errorMsg");

			AssassinPO assassinPO = new AssassinPO();
		
			if(errorCode == 0){
				assassinPO.setApi(api);
				assassinPO.setContent(content);
				assassinPO.setServer(server);
				assassinPO.setErrorcode(errorCode);
				assassinPO.setErrormes("");
				assassinPO.setOperater(userPO);
				assassinPO.setOperateTime(DateUtil.getDateToTimestamp(new Date()));
			
				assassinDao.save(assassinPO);
			}else{
				LogUtils.logging(logger, server, results.getString("errorMsg"), api);
				throw new FLException(errorCode, errorMsg);
			}

		} finally {

			if (proxyToken != null) {
				try {
					authTokenService.revoke(proxyToken, "proxy-done");
				} catch (Exception e) {
					LogUtils.logging(logger, e, "revokeProxy", "information");
				}
			}
		}

		return 0;
	}
	
}

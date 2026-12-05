/**
 * @File Name		: VerifyCodeServiceImpl.java
 * @Package   	: com.fanglin.common.service.impl
 * @Version		: 1.0
 * @Date			: 2016-7-27
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.service.impl;

import java.lang.reflect.Method;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.common.service.VerifyCodeService;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.AESHelper;
import com.fanglin.core.security.SecurityCodeHelper;
import com.fanglin.core.security.SecurityCodeHelper.SecurityCodeLevel;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.system.po.IsvConfigPO;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.SmsUtils;
import com.fanglin.utils.SystemConfig;

@Service("verifyCodeService")
@Transactional(readOnly = true)
public class VerifyCodeServiceImpl implements VerifyCodeService {

	protected Logger log = LoggerFactory.getLogger(getClass());

	@Autowired
	private IsvConfigDao isvConfigDao;

	@Override
	public String queryVode(String phone, String platform, String company) throws FLException {

		String vode = SecurityCodeHelper.getSecurityCode(4, SecurityCodeLevel.Simple, false);

		// SmsUtils.sendSms(isvConfigDao, "smstemp1", phone, new String[]{vode})
		// SmsUtils.sendAode(isvConfigDao, "aliaode", phone, String.format("{\"code\":\"%s\"}", vode))
		// SmsUtils.sendBode(isvConfigDao, "4001", phone, vode);
		// SmsUtils.sendDode(isvConfigDao, "4001", phone, vode);

		if (phone == null) {
			throw new FLException(110001, "电话号错误");
		}

		if (phone.length() == 24 && phone.endsWith("=")) {
			phone = FormatUtil.decodePhone(phone.replace(" ", "+"));
		}

		if (phone != null && !phone.matches("1[3-9]\\d{9}")) {
			throw new FLException(110001, "电话号错误");
		}

		try {

			Method sendMethod = Class.forName("com.fanglin.utils.SmsUtils").getMethod("sendDode", IsvConfigDao.class, String.class, String.class, String.class);

			if (platform != null) {

				sendMethod = Class.forName("com.fanglin.utils.SmsUtils").getMethod(String.format("send%sode", platform), IsvConfigDao.class, String.class, String.class, String.class);
			}

			if (company != null) {

				IsvConfigPO rule = isvConfigDao.queryIsvConfig("SMS_RULE_STR", IsvConfigPO.TYPE_SMS_INT, FormatUtil.decodeCompany(company));

				if (rule != null) sendMethod = Class.forName("com.fanglin.utils.SmsUtils").getMethod(String.format("send%sode", rule.getValue()), Integer.class);
			}

			if (sendMethod != null && (Integer) sendMethod.invoke(null, isvConfigDao, "aliaode", phone, vode) == 0) {
				return AESHelper.encrypt(vode, SystemConfig.getString("encryptKey"), SystemConfig.getString("encryptIv"));
			}

		} catch (Exception e) {
			System.out.println(e.getMessage());
			// throw new FLException(110001, "验证码错误");
		}

		if (SmsUtils.sendDode(isvConfigDao, "aliaode", phone, vode) == 0) {
			return AESHelper.encrypt(vode, SystemConfig.getString("encryptKey"), SystemConfig.getString("encryptIv"));
		}

		if (SmsUtils.sendBode(isvConfigDao, "aliaode", phone, vode) == 0) {
			return AESHelper.encrypt(vode, SystemConfig.getString("encryptKey"), SystemConfig.getString("encryptIv"));
		}

		if (SmsUtils.sendAode(isvConfigDao, "aliaode", phone, vode) == 0) {
			return AESHelper.encrypt(vode, SystemConfig.getString("encryptKey"), SystemConfig.getString("encryptIv"));
		}

		throw new FLException(110001, "验证码错误");
	}

	public static void main(String[] args) throws Exception {

		// System.out.println(SecurityCodeHelper.getSecurityCode(4, SecurityCodeLevel.Simple, false));

		// new VerifyCodeServiceImpl().queryVode("13840085846", null, null);

		// System.out.println(Class.forName("com.fanglin.utils.SmsUtils").getMethod(String.format("send%sode", "D"), IsvConfigDao.class, String.class, String.class, String.class));

		System.out.println("15142501968".matches("1[3-9]\\d{9}"));

		System.out.println("bJSrl9 7LiLHPjsvweqxQA==".replace(" ", "+"));
	}
}

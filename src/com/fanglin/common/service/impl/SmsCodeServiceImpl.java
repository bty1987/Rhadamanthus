/**
 * @File Name		: SmsCodeServiceImpl.java
 * @Package   	: com.fanglin.common.service.impl
 * @Version		: 1.0
 * @Date			: 2026-12-05
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 登录短信二验服务 — 密码登录签发 T1- 后验证绑定手机; 码只在服务端(SHA-256 存储),
 *                  客户端不持任何密文(替代平台 queryVode 密文回执的旧链路); 归属校验沿 phoneAuthCode 家法(110021)
 */

package com.fanglin.common.service.impl;

import java.sql.Timestamp;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.common.dao.SmsCodeDao;
import com.fanglin.common.po.SmsCodePO;
import com.fanglin.common.service.SmsCodeService;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.SensitiveDataHelper;
import com.fanglin.core.security.SecurityCodeHelper;
import com.fanglin.core.security.SecurityCodeHelper.SecurityCodeLevel;
import com.fanglin.core.security.Sha256Helper;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.system.dao.SystemConfigDao;
import com.fanglin.system.po.SystemConfigPO;
import com.fanglin.utils.AliyunSmsHelper;

@Service("smsCodeService")
public class SmsCodeServiceImpl implements SmsCodeService {

	private static final Logger logger = LoggerFactory.getLogger(SmsCodeServiceImpl.class);

	/** 验证码有效期 5min */
	private static final long TTL_MILLIS = 5 * 60 * 1000L;

	/** 同手机号发送频控 60s */
	private static final long SEND_INTERVAL_MILLIS = 60 * 1000L;

	@Autowired
	private SmsCodeDao smsCodeDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private SystemConfigDao systemConfigDao;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void sendSmsCode(String userId, String phone) throws FLException {

		UserPO userPO = checkUserAndPhone(userId, phone);

		// 60s 频控: 同手机号两次发送间隔不足即拒
		Timestamp lastTime = smsCodeDao.querySmsCodeLastTime(SensitiveDataHelper.getAllEncryptedForms(phone));

		if (lastTime != null && System.currentTimeMillis() - lastTime.getTime() < SEND_INTERVAL_MILLIS) {
			throw new FLException(110023, "验证码发送过于频繁, 请稍后再试");
		}

		String code = SecurityCodeHelper.getSecurityCode(6, SecurityCodeLevel.Simple, true);

		smsCodeDao.insertSmsCode(new SmsCodePO(SensitiveDataHelper.encrypt(phone), sha256Hex(code), new Timestamp(System.currentTimeMillis() + TTL_MILLIS)));

		AliyunSmsHelper.sendSms(smsConfig("sms.accessKeyId"), smsConfig("sms.accessKeySecret"), smsConfig("sms.signName"), smsConfig("sms.templateCode"), phone, code);

		logger.info("smscode sent: userId={}, phone=***{}", userId, phone.substring(phone.length() - 4));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void verifySmsCode(String userId, String phone, String code) throws FLException {

		checkUserAndPhone(userId, phone);

		SmsCodePO smsCodePO = smsCodeDao.querySmsCodeForVerify(SensitiveDataHelper.getAllEncryptedForms(phone), new Timestamp(System.currentTimeMillis()));

		if (smsCodePO == null || !smsCodePO.getCodeHash().equals(sha256Hex(code))) {
			throw new FLException(330010, "验证码错误");
		}

		smsCodePO.setUsedFlag(SmsCodePO.USEDFLAG_USED_INT);

		smsCodeDao.update(smsCodePO);
	}

	/**
	 * 归属校验沿 phoneAuthCode 家法: 用户须在职且 phone==绑定手机解密值(110021 电话不匹配)
	 */
	private UserPO checkUserAndPhone(String userId, String phone) throws FLException {

		UserPO userPO = userDao.queryUserByUserId(userId);

		if (userPO == null || userPO.getStatus() != UserPO.STATUS_ONJOB_INT) {
			throw new FLException(110004, "该用户不能登陆系统");
		}

		if (phone == null || userPO.getPhone() == null || !phone.equals(SensitiveDataHelper.decrypt(userPO.getPhone()))) {
			throw new FLException(110021, "电话不匹配");
		}

		return userPO;
	}

	// Sha256Helper.sha256Hex 声明受检异常, 统一包装为 FLException
	private String sha256Hex(String value) throws FLException {

		try {
			return Sha256Helper.sha256Hex(value);
		} catch (Exception e) {
			throw new FLException(110010, "请求处理失败");
		}
	}

	private String smsConfig(String key) throws FLException {

		SystemConfigPO config = systemConfigDao.querySystemConfig(key);

		if (config == null || config.getValue() == null || config.getValue().trim().isEmpty()) {
			logger.error("sms sysconfig missing: {}", key);
			throw new FLException(110010, "请求处理失败");
		}

		return config.getValue().trim();
	}

}

/**
 * @File Name		: SmsCodeServiceImpl.java
 * @Package   	: com.fanglin.common.service.impl
 * @Version		: 1.0
 * @Date			: 2026-12-05
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 登录短信二验服务 — 密码登录签发 T1- 后验证绑定手机; 码只在服务端(SHA-256 存储),
 *                  客户端不持任何密文(替代平台 queryVode 密文回执的旧链路, phoneAuthCode 已停用);
 *                  须验登录签发短信待验令牌, 验过换发正常令牌; 单码错 5 次作废, 同号 60s 频控 + 24h 上限
 */

package com.fanglin.common.service.impl;

import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.security.SecureRandom;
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
import com.fanglin.core.security.Sha256Helper;
import com.fanglin.factory.service.AuthTokenService;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.system.dao.SystemConfigDao;
import com.fanglin.system.po.SystemConfigPO;
import com.fanglin.utils.AliyunSmsHelper;
import com.fanglin.utils.SystemConfig;

@Service("smsCodeService")
public class SmsCodeServiceImpl implements SmsCodeService {

	private static final Logger logger = LoggerFactory.getLogger(SmsCodeServiceImpl.class);

	/** 验证码有效期 5min */
	private static final long TTL_MILLIS = 5 * 60 * 1000L;

	/** 同手机号发送频控 60s */
	private static final long SEND_INTERVAL_MILLIS = 60 * 1000L;

	/** 单码最多错误次数, 达到即作废须重发 */
	private static final int MAX_VERIFY_FAIL = 5;

	/** 同手机号近 24h 发送上限缺省值(sysconfig sms.dailyLimit 可调) */
	private static final int DEFAULT_DAILY_LIMIT = 10;

	private static final long DAY_MILLIS = 24 * 60 * 60 * 1000L;

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	private static final Charset UTF8 = Charset.forName("UTF-8");

	@Autowired
	private SmsCodeDao smsCodeDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private SystemConfigDao systemConfigDao;

	@Autowired
	private AuthTokenService authTokenService;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void sendSmsCode(String userId, String phone) throws FLException {

		checkUserAndPhone(userId, phone);

		List<String> phoneForms = SensitiveDataHelper.getAllEncryptedForms(phone);

		long now = System.currentTimeMillis();

		// 60s 频控: 同手机号两次发送间隔不足即拒
		Timestamp lastTime = smsCodeDao.querySmsCodeLastTime(phoneForms);

		if (lastTime != null && now - lastTime.getTime() < SEND_INTERVAL_MILLIS) {
			throw new FLException(110044, "验证码发送过于频繁, 请稍后再试");
		}

		// 日上限: 封顶短信费用与骚扰
		if (smsCodeDao.countSmsCodeSince(phoneForms, new Timestamp(now - DAY_MILLIS)) >= SystemConfig.getInt("sms.dailyLimit", DEFAULT_DAILY_LIMIT)) {
			throw new FLException(110044, "今日验证码发送次数已达上限, 请明天再试");
		}

		// SecureRandom 6 位(含前导 0), 不用 Math.random
		String code = String.format("%06d", SECURE_RANDOM.nextInt(1000000));

		smsCodeDao.insertSmsCode(new SmsCodePO(SensitiveDataHelper.encrypt(phone), sha256Hex(code), new Timestamp(now + TTL_MILLIS)));

		try {
			AliyunSmsHelper.sendSms(smsConfig("sms.accessKeyId"), smsConfig("sms.accessKeySecret"), smsConfig("sms.signName"), smsConfig("sms.templateCode"), phone, code);
		} catch (RuntimeException e) {
			// 通道失败: 整体回滚(不留无效码占频控), 错误码化返回
			logger.error("smscode send failed: userId={}, phone=***{}", userId, phone.substring(phone.length() - 4), e);
			throw new FLException(110046, "短信发送失败, 请稍后重试");
		}

		logger.info("smscode sent: userId={}, phone=***{}", userId, phone.substring(phone.length() - 4));
	}

	// 校验失败须保留 failCount 自增: FLException 不回滚(noRollbackFor 比 rollbackFor 更具体, 优先生效)
	@Override
	@Transactional(rollbackFor = Exception.class, noRollbackFor = FLException.class)
	public String verifySmsCode(String userId, String phone, String code, String token) throws FLException {

		checkUserAndPhone(userId, phone);

		SmsCodePO smsCodePO = smsCodeDao.querySmsCodeForVerify(SensitiveDataHelper.getAllEncryptedForms(phone), new Timestamp(System.currentTimeMillis()));

		if (smsCodePO == null) {
			throw new FLException(330010, "验证码错误");
		}

		if (code == null || !MessageDigest.isEqual(smsCodePO.getCodeHash().getBytes(UTF8), sha256Hex(code).getBytes(UTF8))) {
			smsCodeDao.failSmsCode(smsCodePO.getScid(), MAX_VERIFY_FAIL);
			throw new FLException(330010, "验证码错误");
		}

		// 条件更新消费: 并发同码只有一个成功
		if (smsCodeDao.consumeSmsCode(smsCodePO.getScid()) != 1) {
			throw new FLException(330010, "验证码错误");
		}

		String newToken;

		try {
			newToken = authTokenService.exchangeSmsVerified(token, userId);
		} catch (Exception e) {
			logger.error("smscode exchange token failed: userId={}", userId, e);
			throw new FLException(110000, "系统繁忙,请稍后重试");
		}

		if (newToken == null) {
			throw new FLException(110005, "登录超时,请重新登录");
		}

		return newToken;
	}

	/**
	 * 归属校验: 用户须在职且 phone==绑定手机解密值(110021 电话不匹配)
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

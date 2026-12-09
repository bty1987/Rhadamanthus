/**
 * @File Name		: SmsCodeServiceImpl.java
 * @Package   	: com.fanglin.information.service.impl
 * @Version		: 1.0
 * @Date			: 2026-12-05
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 登录短信二验服务 — 密码登录签发 T1- 后验证绑定手机; 码只在服务端(SHA-256 存储),
 *                  客户端不持任何密文(替代平台 queryVode 密文回执的旧链路, phoneAuthCode 已停用);
 *                  须验登录签发短信待验令牌, 验过换发正常令牌; 单码错 5 次作废, 同号 60s 频控 + 24h 上限
 */

package com.fanglin.information.service.impl;

import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.information.dao.SmsCodeDao;
import com.fanglin.information.po.SmsCodePO;
import com.fanglin.information.service.SmsCodeService;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.IpRateLimiter;
import com.fanglin.core.security.PasswordHasher;
import com.fanglin.core.security.SensitiveDataHelper;
import com.fanglin.core.security.Sha256Helper;
import com.fanglin.core.vo.Authentication;
import com.fanglin.factory.po.AuthTokenPO;
import com.fanglin.factory.service.AuthTokenService;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.system.dao.SystemConfigDao;
import com.fanglin.system.po.SystemConfigPO;
import com.fanglin.system.service.CompanyService;
import com.fanglin.system.service.impl.CompanyServiceImpl;
import com.fanglin.system.vo.CompanyVO;
import com.fanglin.utils.SystemConfig;
import com.fanglin.information.utils.ZhixunSmsHelper;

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

	/** 验码失败限速: 同 IP / 同用户 10 分钟内失败 ≥10 次拒绝(叠加单码 5 次作废) */
	private static final IpRateLimiter VERIFY_FAIL_LIMITER = new IpRateLimiter(10, 10 * 60 * 1000L);

	/** 免密登录发码限速: 同 IP 10 分钟内发码 ≥5 次拒绝(单号 60s 频控/日限拦不住换号轰炸, IP 维度兜底) */
	private static final IpRateLimiter LOGIN_SEND_LIMITER = new IpRateLimiter(5, 10 * 60 * 1000L);

	@Autowired
	private SmsCodeDao smsCodeDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private SystemConfigDao systemConfigDao;

	@Autowired
	private CompanyService companyService;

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

		// 通道失败抛 FLException(110046): 事务回滚, 不留无效码占频控
		ZhixunSmsHelper.sendSms(smsConfig("sms.apiUrl"), smsConfig("sms.secretName"), smsConfig("sms.secretKey"), smsConfigOptional("sms.signName"), smsConfigOptional("sms.templateId"), smsConfigOptional("sms.content"), phone, code);

		logger.info("smscode sent: userId={}, phone=***{}", userId, phone.substring(phone.length() - 4));
	}

	// 校验失败须保留 failCount 自增: FLException 不回滚(noRollbackFor 比 rollbackFor 更具体, 优先生效)
	@Override
	@Transactional(rollbackFor = Exception.class, noRollbackFor = FLException.class)
	public String verifySmsCode(String userId, String phone, String code, String token, String ip) throws Exception {

		String ipKey = "ip:" + ip;
		String userKey = "u:" + userId;

		if (VERIFY_FAIL_LIMITER.isLimited(ipKey) || VERIFY_FAIL_LIMITER.isLimited(userKey)) {
			throw new FLException(110003, "错误次数过多,请稍后重试");
		}

		checkUserAndPhone(userId, phone);

		SmsCodePO smsCodePO = smsCodeDao.querySmsCodeForVerify(SensitiveDataHelper.getAllEncryptedForms(phone), new Timestamp(System.currentTimeMillis()));

		if (smsCodePO == null) {
			recordVerifyFail(ipKey, userKey);
			throw new FLException(330010, "验证码错误");
		}

		if (code == null || !MessageDigest.isEqual(smsCodePO.getCodeHash().getBytes(UTF8), sha256Hex(code).getBytes(UTF8))) {
			smsCodeDao.failSmsCode(smsCodePO.getScid(), MAX_VERIFY_FAIL);
			recordVerifyFail(ipKey, userKey);
			throw new FLException(330010, "验证码错误");
		}

		// 条件更新消费: 并发同码只有一个成功
		if (smsCodeDao.consumeSmsCode(smsCodePO.getScid()) != 1) {
			throw new FLException(330010, "验证码错误");
		}

		VERIFY_FAIL_LIMITER.clear(userKey);

		String newToken = authTokenService.exchangeSmsVerified(token, userId);

		if (newToken == null) {
			throw new FLException(110005, "登录超时,请重新登录");
		}

		return newToken;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void sendSmsCodeForLogin(String phone, String ip) throws FLException {

		// 同 IP 发码限速: 无论成败每次请求都计数, 超限直接拒(先于查库, 不给探测耗时)
		if (LOGIN_SEND_LIMITER.isLimited("ip:" + ip)) {
			throw new FLException(110044, "验证码发送过于频繁, 请稍后再试");
		}
		LOGIN_SEND_LIMITER.record("ip:" + ip);

		UserPO userPO = queryLoginUserByPhone(phone);

		List<String> phoneForms = SensitiveDataHelper.getAllEncryptedForms(phone);

		long now = System.currentTimeMillis();

		// 60s 频控 + 日上限(与二验 sendSmsCode 同款, 码表共用)
		Timestamp lastTime = smsCodeDao.querySmsCodeLastTime(phoneForms);

		if (lastTime != null && now - lastTime.getTime() < SEND_INTERVAL_MILLIS) {
			throw new FLException(110044, "验证码发送过于频繁, 请稍后再试");
		}

		if (smsCodeDao.countSmsCodeSince(phoneForms, new Timestamp(now - DAY_MILLIS)) >= SystemConfig.getInt("sms.dailyLimit", DEFAULT_DAILY_LIMIT)) {
			throw new FLException(110044, "今日验证码发送次数已达上限, 请明天再试");
		}

		String code = String.format("%06d", SECURE_RANDOM.nextInt(1000000));

		smsCodeDao.insertSmsCode(new SmsCodePO(SensitiveDataHelper.encrypt(phone), sha256Hex(code), new Timestamp(now + TTL_MILLIS)));

		// 通道失败抛 FLException(110046): 事务回滚, 不留无效码占频控
		ZhixunSmsHelper.sendSms(smsConfig("sms.apiUrl"), smsConfig("sms.secretName"), smsConfig("sms.secretKey"), smsConfigOptional("sms.signName"), smsConfigOptional("sms.templateId"), smsConfigOptional("sms.content"), phone, code);

		logger.info("smscode for login sent: uid={}, phone=***{}", userPO.getUserId(), phone.substring(phone.length() - 4));
	}

	// 校验失败须保留 failCount 自增(照 verifySmsCode: noRollbackFor 比 rollbackFor 更具体, 优先生效)——
	// 否则验码失败抛 FLException 时 failSmsCode 的计数一并回滚, 单码 5 次作废永不触发
	@Override
	@Transactional(rollbackFor = Exception.class, noRollbackFor = FLException.class)
	public String loginBySmsCode(String phone, String code, String ip, String userAgent) throws Exception {

		String ipKey = "ip:" + ip;
		String phoneKey = "p:" + (phone == null ? "" : phone);

		if (VERIFY_FAIL_LIMITER.isLimited(ipKey) || VERIFY_FAIL_LIMITER.isLimited(phoneKey)) {
			throw new FLException(110003, "错误次数过多,请稍后重试");
		}

		UserPO userPO = queryLoginUserByPhone(phone);

		SmsCodePO smsCodePO = smsCodeDao.querySmsCodeForVerify(SensitiveDataHelper.getAllEncryptedForms(phone), new Timestamp(System.currentTimeMillis()));

		if (smsCodePO == null) {
			recordVerifyFail(ipKey, phoneKey);
			throw new FLException(330010, "验证码错误");
		}

		if (code == null || !MessageDigest.isEqual(smsCodePO.getCodeHash().getBytes(UTF8), sha256Hex(code).getBytes(UTF8))) {
			smsCodeDao.failSmsCode(smsCodePO.getScid(), MAX_VERIFY_FAIL);
			recordVerifyFail(ipKey, phoneKey);
			throw new FLException(330010, "验证码错误");
		}

		// 条件更新消费: 并发同码只有一个成功
		if (smsCodeDao.consumeSmsCode(smsCodePO.getScid()) != 1) {
			throw new FLException(330010, "验证码错误");
		}

		VERIFY_FAIL_LIMITER.clear(phoneKey);

		// 默认密码当场标记(照 validateUser 登录链同款): 默认密码账号走免密登录同样强制改密, 不给正常令牌
		SystemConfigPO defaultPassword = systemConfigDao.querySystemConfig("password", userPO.getCompany());

		if (userPO.getPwdreset() != 1 && PasswordHasher.verify(userPO.getPwdalgo(), userPO.getPwdsalt(), userPO.getPassword(), defaultPassword == null ? "helloworld" : defaultPassword.getValue())) {
			userPO.setPwdreset(1);
			userDao.update(userPO);
		}

		// restricted 与密码登录语义一致: pwdreset=1 仅限改密
		boolean restricted = userPO.getPwdreset() == 1;

		companyService.validateCompany(new CompanyVO(CompanyServiceImpl.encode(userPO.getCompany())));

		Authentication authentication = new Authentication(userPO.getUserId(), userPO.getCurrentName(), userPO.getRole().getRid(), System.currentTimeMillis(), false, userPO.getCompany(), userPO.getFreedom());

		int clientType = userAgent != null && userAgent.contains("Mobile") ? AuthTokenPO.CLIENT_H5_INT : AuthTokenPO.CLIENT_PC_INT;

		return authTokenService.issue(authentication, clientType, ip, userAgent, restricted, false);
	}

	/**
	 * 免密登录用户定位: 手机号须唯一命中在职且允许登录的用户(密文三形态 IN);
	 * 无命中/多命中/离职/禁登录统一 110004, 不区分具体原因防手机号枚举
	 */
	private UserPO queryLoginUserByPhone(String phone) throws FLException {

		if (phone == null || phone.length() != 11 || !StringUtils.isNumeric(phone)) {
			throw new FLException(110004, "该用户不能登陆系统");
		}

		List<UserPO> userPOs = userDao.queryUserByPhone(phone);

		if (userPOs == null || userPOs.size() != 1) {
			throw new FLException(110004, "该用户不能登陆系统");
		}

		UserPO userPO = userPOs.get(0);

		if (userPO.getStatus() != UserPO.STATUS_ONJOB_INT || (userPO.getIsLogin() & UserPO.ISLOGIN_FIP_INT) != UserPO.ISLOGIN_FIP_INT) {
			throw new FLException(110004, "该用户不能登陆系统");
		}

		return userPO;
	}

	private static void recordVerifyFail(String ipKey, String userKey) {
		VERIFY_FAIL_LIMITER.record(ipKey);
		VERIFY_FAIL_LIMITER.record(userKey);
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

	// 可选键(签名空=平台绑定首签名; 模板id/内容模板二选一), 空返回null不拦截, 由 ZhixunSmsHelper 校验二选一完整
	private String smsConfigOptional(String key) {

		SystemConfigPO config = systemConfigDao.querySystemConfig(key);

		return (config == null || config.getValue() == null) ? null : config.getValue().trim();
	}

	// 校验失败须保留 failCount 自增(照 verifySmsCode 同款 noRollbackFor 语义)
	@Override
	@Transactional(rollbackFor = Exception.class, noRollbackFor = FLException.class)
	public void verifySmsCodeForAction(String userId, String phone, String code, String ip) throws FLException {

		String ipKey = "ip:" + ip;
		String userKey = "u:" + userId;

		if (VERIFY_FAIL_LIMITER.isLimited(ipKey) || VERIFY_FAIL_LIMITER.isLimited(userKey)) {
			throw new FLException(110003, "错误次数过多,请稍后重试");
		}

		// 归属校验(手机号==当前用户绑定手机, phone 由服务端从会话用户绑定手机解出, 不信任前端传参)
		checkUserAndPhone(userId, phone);

		SmsCodePO smsCodePO = smsCodeDao.querySmsCodeForVerify(SensitiveDataHelper.getAllEncryptedForms(phone), new Timestamp(System.currentTimeMillis()));

		if (smsCodePO == null) {
			recordVerifyFail(ipKey, userKey);
			throw new FLException(330010, "验证码错误");
		}

		if (code == null || !MessageDigest.isEqual(smsCodePO.getCodeHash().getBytes(UTF8), sha256Hex(code).getBytes(UTF8))) {
			smsCodeDao.failSmsCode(smsCodePO.getScid(), MAX_VERIFY_FAIL);
			recordVerifyFail(ipKey, userKey);
			throw new FLException(330010, "验证码错误");
		}

		// 条件更新消费: 并发同码只有一个成功
		if (smsCodeDao.consumeSmsCode(smsCodePO.getScid()) != 1) {
			throw new FLException(330010, "验证码错误");
		}

		VERIFY_FAIL_LIMITER.clear(userKey);
	}

}

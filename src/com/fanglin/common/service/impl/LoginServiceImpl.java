/**
 * @File Name		: LoginServiceImpl.java
 * @Package   	: com.fanglin.common.service.impl
 * @Version		: 1.0
 * @Date			: 2017-8-9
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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fanglin.common.service.LoginService;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.AESHelper;
import com.fanglin.core.security.PasswordHasher;
import com.fanglin.core.vo.Authentication;
import com.fanglin.factory.dao.TokenDao;
import com.fanglin.factory.po.TokenPO;
import com.fanglin.personel.dao.UserCompanyDao;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserCompanyPO;
import com.fanglin.personel.po.UserPO;
import com.fanglin.system.dao.CompanyDao;
import com.fanglin.system.po.CompanyPO;
import com.fanglin.system.po.RolePO;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.SystemConfig;
import com.fanglin.core.security.AuthKeyManager;
import com.fanglin.core.interceptor.AuthResolver;
import com.fanglin.factory.service.AuthTokenService;

@Service("loginService")
@Transactional(readOnly = true)
public class LoginServiceImpl implements LoginService {

	private static final Logger logger = LoggerFactory.getLogger(LoginServiceImpl.class);

	@Autowired
	private CompanyDao companyDao;

	@Autowired
	private UserCompanyDao userCompanyDao;

	@Autowired
	private TokenDao tokenDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private AuthTokenService authTokenService;

	/**
	 * 解析调用方当前凭证(双轨): T1- 走令牌表, 其余按老串 authKey 解密。
	 * T1- 解析结果为 60s 缓存共享对象, 下游会改 company/updateTime, 必须复制一份再用。
	 */
	private Authentication parseAuth(String auth) throws Exception {

		if (auth != null && auth.startsWith(AuthResolver.TOKEN_PREFIX)) {

			Authentication resolved = authTokenService.resolve(auth);

			if (resolved == null) {
				throw new FLException(110005, "登陆超时");
			}

			// 换发链(切公司/锁屏解锁)产出不带受限标记的老加密串: 短信待验/改密受限令牌不得借此脱出限制(不依赖 operation.through 登记)
			if (resolved.isSmsPending()) {
				throw new FLException(110045, "请先完成短信验证");
			}

			if (resolved.isRestricted()) {
				throw new FLException(110022, "请先修改密码");
			}

			return new Authentication(resolved.getAuthenticationStr());
		}

		return new Authentication(AESHelper.decrypt(auth, AuthKeyManager.getAuthKey(), AuthKeyManager.getAuthIv()));
	}

	@Override
	public String requestAuthCode(String userId, String code, String secret) throws FLException {

		try {

			TokenPO tokenPO = tokenDao.queryTokenByKey(code);

			if (tokenPO == null) {
				throw new FLException(110008, "验证信息错误");
			}

			if (code == null || secret == null || !code.equals(AESHelper.decrypt(secret, AuthKeyManager.getAuthKey(), AuthKeyManager.getAuthIv()))) {
				throw new FLException(110008, "验证信息错误");
			}

			Authentication authentication = null;

			int $company = 0;

			UserPO userPO = userDao.queryUserByUserId(userId);

			if (userPO == null) {
				throw new FLException(110004, "该用户不能登陆系统");
			}

			if (userPO.getStatus() != UserPO.STATUS_ONJOB_INT) {
				throw new FLException(110004, "该用户不能登陆系统");
			}

			// D8(2026-12-19): extranet 独立闸, 与 status 的 HR 语义解耦——免登换票归 WEB 外网通道,
			// 无 WEB 位即拒签; 在职账号由人员管理 extranet 位(updateUser 透传)单独管控免登链, 不必动在职状态
			if ((userPO.getExtranet() & UserPO.EXTRANET_WEB_INT) != UserPO.EXTRANET_WEB_INT) {
				throw new FLException(110004, "该用户不能登陆系统");
			}

			// 关联校验: buid>0 时换票 uid 必须与之相等(按110008拒绝,不泄露关联关系)
			if (tokenPO.getBuid() > 0 && tokenPO.getBuid() != userPO.getUid()) {
				throw new FLException(110008, "验证信息错误");
			}

			// D7(2026-12-04): 兼容期特权账号拒签 — 静态 secret 已泄露, 封住"冒充 root/指定账号换票";
			// 名单 authcodeDenyUsers 恒生效(缺省空); root 用户/角色受开关 authcodeDenyPrivileged 控制(缺省关, 自有端切完后开)
			if (isAuthCodeDenied(userPO)) {
				logger.warn("requestAuthCode denied privileged userId={}", userPO.getUserId());
				throw new FLException(110008, "验证信息错误");
			}

			$company = userPO.getCompany();

			authentication = new Authentication(userPO.getUserId(), userPO.getCurrentName(), userPO.getRole().getRid(), (new Date()).getTime(), true, $company, userPO.getFreedom());

			// 加固: 超时档位按码配置(0=正常超时,-1=永久映射TIMEOUT_INT);原 setTimout(1) 一律永久
			// D2①(2026-12-04): 开关 authcodeNoPermanent(缺省关)开启后 -1 也按正常超时, 泄露票闲置 cookieOvertime 即失效;
			// 测试环境确认钉钉/小程序遇 110005 会自动重新免登后再开
			boolean permanent = tokenPO.getTimeout() == -1 && !SystemConfig.getBoolean("authcodeNoPermanent", false);
			authentication.setTimout(permanent ? Authentication.TIMEOUT_INT : (short) 0);

			return AESHelper.encrypt(authentication.getAuthenticationStr(), AuthKeyManager.getAuthKey(), AuthKeyManager.getAuthIv());
		} catch (FLException e) {
			throw e;
		} catch (Exception e) {
			throw new FLException(110000, "系统繁忙,请稍后重试");
		}
	}

	/**
	 * D7: requestAuthCode 特权拒签判定
	 */
	private boolean isAuthCodeDenied(UserPO userPO) {

		String denyUsers = SystemConfig.getString("authcodeDenyUsers", "");

		if (denyUsers != null && denyUsers.trim().length() > 0) {

			for (String denyUser : denyUsers.split(",")) {

				if (denyUser.trim().equals(userPO.getUserId())) {
					return true;
				}
			}
		}

		if (!SystemConfig.getBoolean("authcodeDenyPrivileged", false)) {
			return false;
		}

		if (UserPO.SUPER_USERID_STR.equals(userPO.getUserId())) {
			return true;
		}

		return userPO.getRole() != null && RolePO.SUPER_NO_STR.equals(userPO.getRole().getNo());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String issueTokenForUser(String userId, int clientType, String ip, String userAgent) throws FLException {

		try {

			if (userId == null || userId.trim().length() == 0) {
				throw new FLException(110004, "该用户不能登陆系统");
			}

			UserPO userPO = userDao.queryUserByUserId(userId);

			if (userPO == null || userPO.getStatus() != UserPO.STATUS_ONJOB_INT || userPO.getRole() == null) {
				throw new FLException(110004, "该用户不能登陆系统");
			}

			Authentication authentication = new Authentication(userPO.getUserId(), userPO.getCurrentName(), userPO.getRole().getRid(), (new Date()).getTime(), true, userPO.getCompany(), userPO.getFreedom());

			// 密码加固§3.4(2026-12-11): 钉钉/企微免登同样按 pwdreset 签受限令牌(照 PC 扫码 LoginInfoServiceImpl 同款),
			// 默认/弱/临时密码账号仅限改密白名单, 业务接口 110022, 改密(短信验码通道)后全踢重登解除
			return authTokenService.issue(authentication, clientType, ip, userAgent, userPO.getPwdreset() == 1);

		} catch (FLException e) {
			throw e;
		} catch (Exception e) {
			logger.error("一步签发失败 userId={}", userId, e);
			throw new FLException(110000, "系统繁忙,请稍后重试");
		}
	}

	public static void main(String[] args) {

	}

	@Override
	// 类级 readOnly=true 的方法级覆盖: T1- 分支落库换绑 authtoken.companyId(AuthTokenService.changeCompany REQUIRED
	// 传播会加入本方法事务, 只读事务 FlushMode=MANUAL 下 update 静默不落库=切公司成功却没换公司的根因);
	// 老串分支纯内存重签不受影响, 与 issueTokenForUser 同款惯例
	@Transactional(rollbackFor = Exception.class)
	public String changeAuthCode(String auth, String company) throws FLException {

		// T1- 分支(2026-12-06 双轨补漏): 今晚上线 T1- 后 PC 切公司传的是 T1- 串, 原 AES 解密路径对 T1- 必炸(110008);
		// 校验(在职/公司关联)与老串分支同款, 换绑走 authtoken.companyId(令牌串不变)
		if (auth != null && auth.startsWith("T1-")) {

			try {

				CompanyPO companyT = companyDao.get(FormatUtil.decodeCompany(AESHelper.decrypt(company, AuthKeyManager.getAuthKey(), AuthKeyManager.getAuthIv())));

				if (companyT == null) {
					throw new FLException(110011, "无权限登陆");
				}

				Authentication authenticationT = authTokenService.resolve(auth);

				if (authenticationT == null) {
					throw new FLException(110005, "登陆超时");
				}

				UserPO userT = userDao.queryUserByUserId(authenticationT.getUserId());

				if (userT == null || userT.getStatus() != UserPO.STATUS_ONJOB_INT) {
					throw new FLException(110004, "该用户不能登陆系统");
				}

				if (userCompanyDao.queryUserCompany(userT.getUid(), companyT.getCid()) == null) {
					throw new FLException(110011, "无权限登陆");
				}

				// 换发新串(companyId=目标公司+吊销原令牌): 双实例 60s 本地缓存下改库只对处理请求的实例立即生效,
				// 换发新串对所有实例必然缓存 miss; 前端切公司成功回调本就用返回串替换本地凭证, 令牌串变更无感
				return authTokenService.changeCompany(auth, companyT.getCid());

			} catch (FLException e) {
				throw e;
			} catch (Exception e) {
				// 非业务异常按 Action 层 catch 口径包装(切公司解密/解析失败原样 110008)
				throw new FLException(110008, "验证信息错误");
			}
		}

		try {
			Authentication authentication = parseAuth(auth);

			CompanyPO companyPO = companyDao.get(FormatUtil.decodeCompany(AESHelper.decrypt(company, AuthKeyManager.getAuthKey(), AuthKeyManager.getAuthIv())));

			if (companyPO == null) {
				throw new FLException(110011, "无权限登陆");
			}

			UserPO userPO = userDao.queryUserByUserId(authentication.getUserId());

			if (userPO == null) {
				throw new FLException(110004, "该用户不能登陆系统");
			}

			if (userPO.getStatus() != UserPO.STATUS_ONJOB_INT) {
				throw new FLException(110004, "该用户不能登陆系统");
			}

			UserCompanyPO userCompanyPO = userCompanyDao.queryUserCompany(userPO.getUid(), companyPO.getCid());

			if (userCompanyPO == null) {
				throw new FLException(110011, "无权限登陆");
			}

			authentication.setCompany(companyPO.getCid());

			return AESHelper.encrypt(authentication.getAuthenticationStr(), AuthKeyManager.getAuthKey(), AuthKeyManager.getAuthIv());

		} catch (FLException e) {
			throw e;
		} catch (Exception e) {
			logger.error("切换认证码失败", e);
			throw new FLException(110000, "系统繁忙,请稍后重试");
		}

	}

	@Override
	public String updateAuthCode(String auth, String password) throws FLException {

		try {
			Authentication authentication = parseAuth(auth);

			UserPO userPO = userDao.queryUserByUserId(authentication.getUserId());

			if (userPO == null) {
				throw new FLException(110004, "该用户不能登陆系统");
			}

			// 密码加固: 锁屏解锁走 PasswordHasher.verify(兼容 MD5/PBKDF2 双存储格式, 明文/MD5 双提交形态), 临时密码过期同样拒绝
			if (userPO.getStatus() != UserPO.STATUS_ONJOB_INT || (userPO.getPwdexpire() != null && userPO.getPwdexpire().getTime() < System.currentTimeMillis()) || !PasswordHasher.verify(userPO.getPwdalgo(), userPO.getPwdsalt(), userPO.getPassword(), password)) {
				throw new FLException(110011, "无权限登陆");
			}

			// 🔴 T1- 令牌验密通过原样返回原令牌: 有效性已由 parseAuth→resolve 校验(吊销/硬顶/滑动续期)。
			// 此前一律换发 AES 老串, 而 2026-12-06 起拦截器拒自然人账号老串(110005) → 解锁后首个请求即再次锁屏, 死循环
			if (auth.startsWith(AuthResolver.TOKEN_PREFIX)) {
				return auth;
			}

			// 老串(仅 user.type=2 机器/集成账号可持)沿用原换发逻辑
			authentication.setUpdateTime(new Date().getTime());

			return AESHelper.encrypt(authentication.getAuthenticationStr(), AuthKeyManager.getAuthKey(), AuthKeyManager.getAuthIv());
		} catch (FLException e) {
			throw e;
		} catch (Exception e) {
			throw new FLException(110000, "系统繁忙,请稍后重试");
		}
	}

}

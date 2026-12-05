/**
 * @File Name		: LoginInfoServiceImpl.java
 * @Package   	: com.fanglin.common.service.impl
 * @Version		: 1.0
 * @Date			: 2016-5-21
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.factory.service.impl;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.common.vo.LoginInfoVO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.AESHelper;
import com.fanglin.core.vo.Authentication;
import com.fanglin.factory.dao.LoginInfoDao;
import com.fanglin.factory.po.LoginInfoPO;
import com.fanglin.factory.service.LoginInfoService;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.SystemConfig;
import com.fanglin.utils.UUIDUtil;
import com.fanglin.core.security.AuthKeyManager;
import com.fanglin.core.interceptor.AuthResolver;
import com.fanglin.factory.dao.AuthRevokeDao;
import com.fanglin.factory.po.AuthTokenPO;
import com.fanglin.factory.service.AuthTokenService;

@Service("loginInfoService")
@Transactional(readOnly = true)
public class LoginInfoServiceImpl implements LoginInfoService {

	@Autowired
	private LoginInfoDao loginInfoDao;

	@Autowired
	private UserDao userDao;

	/** 扫码会话有效期: 生成后 5 分钟内须完成扫码确认与 PC 读取(PC 端轮询 30 次×4s≈2min) */
	public static final long QRCODE_TTL_MILLIS = 5 * 60 * 1000L;

	/** 扫码会话状态: 待扫码 */
	private static final int CODE_PENDING_INT = -1;

	/** 扫码会话状态: 已确认, 待 PC 读取 */
	private static final int CODE_CONFIRMED_INT = 0;

	@Autowired
	private AuthTokenService authTokenService;

	@Autowired
	private AuthRevokeDao authRevokeDao;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public LoginInfoVO queryLoginInfoByLoginFlag(LoginInfoVO loginInfoVO) {

		LoginInfoPO loginInfoPO = loginInfoVO.getLoginFlag() == null ? null : loginInfoDao.queryLoginInfoByLoginFlag(loginInfoVO.getLoginFlag());

		if (loginInfoPO == null) {
			return loginInfoVO;
		}

		boolean expired = System.currentTimeMillis() - loginInfoPO.getOptime() > QRCODE_TTL_MILLIS;

		if (loginInfoPO.getCode() == CODE_PENDING_INT && expired) {
			loginInfoPO.setCode(110005);
			loginInfoPO.setMessage("二维码已失效");
			loginInfoDao.update(loginInfoPO);
		}

		BeanUtil.copyProperties(loginInfoPO, loginInfoVO);

		// 成功结果只读一次: 交给本次轮询后立即作废, 防止持有 loginFlag(二维码 URL 可能进日志/被截图)的第三方反复取走会话
		if (loginInfoPO.getCode() == CODE_CONFIRMED_INT) {

			if (expired || loginInfoPO.getAuthentication() == null || loginInfoPO.getAuthentication().isEmpty()) {
				loginInfoVO.setCode(110005);
				loginInfoVO.setMessage("二维码已失效");
				loginInfoVO.setAuthentication(null);
			}

			loginInfoPO.setCode(110005);
			loginInfoPO.setMessage("二维码已使用");
			loginInfoPO.setAuthentication("");
			loginInfoDao.update(loginInfoPO);
		} else {
			loginInfoVO.setAuthentication(null);
		}

		return loginInfoVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public LoginInfoVO addLoginInfo() throws FLException {

		LoginInfoVO loginInfoVO = new LoginInfoVO();
		LoginInfoPO loginInfoPO = new LoginInfoPO(UUIDUtil.getUuid(), -1, "", "", new Date().getTime());

		loginInfoDao.save(loginInfoPO);

		loginInfoVO.setLoginFlag(loginInfoPO.getLoginFlag());

		return loginInfoVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateLoginInfoForAuthentication(LoginInfoVO loginInfoVO, String ip, String userAgent) throws FLException {

		UserPO userPO = loginInfoVO.getUserId() == null ? null : userDao.queryUserByUserId(loginInfoVO.getUserId());

		if (userPO == null || userPO.getStatus() != UserPO.STATUS_ONJOB_INT || userPO.getRole() == null) {
			throw new FLException(110004, "该用户不能登陆系统");
		}

		if ((userPO.getExtranet() & UserPO.EXTRANET_QCODE_INT) != UserPO.EXTRANET_QCODE_INT) {
			throw new FLException(110004, "该用户不能登陆系统");
		}

		// 凭证只作"扫码人就是 userId 本人"的证明: 必须是有效、未吊销且属于该 userId 的会话; 不再把调用方给的串原样交给 PC
		if (!isOwnCredential(loginInfoVO.getAuthentication(), userPO.getUserId())) {
			throw new FLException(110005, "登陆超时");
		}

		LoginInfoPO loginInfoPO = loginInfoVO.getLoginFlag() == null ? null : loginInfoDao.queryLoginInfoByLoginFlag(loginInfoVO.getLoginFlag());

		// 只能确认待扫码且未过期的会话, 已确认/已使用的不可覆盖(防向他人会话注入凭证)
		if (loginInfoPO == null || loginInfoPO.getCode() != CODE_PENDING_INT || System.currentTimeMillis() - loginInfoPO.getOptime() > QRCODE_TTL_MILLIS) {
			throw new FLException(110005, "二维码已失效");
		}

		Authentication pcAuthentication = new Authentication(userPO.getUserId(), userPO.getCurrentName(), userPO.getRole().getRid(), new Date().getTime(), false, userPO.getCompany(), userPO.getFreedom());

		String token;

		try {
			// 为 PC 新签发 T1- 令牌(PC 档硬顶/滑动); 弱/默认/临时密码账号同样受限
			token = authTokenService.issue(pcAuthentication, AuthTokenPO.CLIENT_PC_INT, ip, userAgent, userPO.getPwdreset() == 1);
		} catch (FLException e) {
			throw e;
		} catch (Exception e) {
			throw new FLException(110000, "系统繁忙,请稍后重试");
		}

		loginInfoPO.setAuthentication(token);
		loginInfoPO.setCode(CODE_CONFIRMED_INT);
		loginInfoPO.setX(0);
		loginInfoPO.setY(0);
		loginInfoDao.update(loginInfoPO);

		return 0;
	}

	/**
	 * 凭证归属校验: T1- 走令牌表(含过期/吊销); 老加密串走会话密钥解密 + 改密/禁用吊销时间点比对
	 */
	private boolean isOwnCredential(String credential, String userId) {

		if (credential == null || credential.trim().isEmpty()) {
			return false;
		}

		String raw = credential.replace("\r", "").replace("\n", "").trim();

		try {

			Authentication authentication;

			if (raw.startsWith(AuthResolver.TOKEN_PREFIX)) {
				authentication = authTokenService.resolve(raw);
			} else {
				authentication = AuthResolver.legacyDecrypt(raw);

				if (authentication != null && authentication.getUserId() != null) {

					Long revokeTime = authRevokeDao.queryRevokeTime(authentication.getUserId());

					if (revokeTime != null && authentication.getUpdateTime() < revokeTime.longValue()) {
						return false;
					}
				}
			}

			// 服务令牌(集成方)不得用于扫码登录; 短信待验令牌(二验未完成)不得确认扫码, 否则可借扫码换出不受限的 PC 令牌
			return authentication != null && authentication.getServiceAppId() == null && !authentication.isSmsPending() && userId.equals(authentication.getUserId());
		} catch (Exception e) {
			return false;
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int login(LoginInfoVO loginInfoVO) {

		LoginInfoPO loginInfoPO = loginInfoDao.queryLoginInfoByLoginFlag(loginInfoVO.getLoginFlag());

		if (loginInfoPO != null) {

			String userId = loginInfoVO.getUserId();

			UserPO userPO = userDao.queryUserByUserId(userId);

			if (userPO != null) {
				if (userPO.getIsLogin() != 0) {
					Authentication authenticationUtil = new Authentication(userPO.getUserId(), userPO.getCurrentName(), userPO.getRole().getRid(), (new Date()).getTime(), false, userPO.getCompany(), userPO.getFreedom());

					try {
						String authentication = AESHelper.encrypt(authenticationUtil.getAuthenticationStr(), AuthKeyManager.getAuthKey(), AuthKeyManager.getAuthIv());

						loginInfoPO.setAuthentication(authentication);
						loginInfoPO.setCode(0);
					} catch (Exception e) {
						loginInfoPO.setCode(110007);
						loginInfoPO.setMessage("网络问题");
					}
				} else {
					loginInfoPO.setCode(110004);
					loginInfoPO.setMessage("该用户不能登陆系统");
				}
			} else {
				loginInfoPO.setCode(110006);
				loginInfoPO.setMessage("用户名或者密码错误");
			}

			loginInfoDao.update(loginInfoPO);
		}

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteLoginInfoByOptime(LoginInfoVO loginInfoVO) {

		loginInfoDao.deleteLoginInfoByOptime(new Date().getTime());

		return 0;
	}

}

/**
 * @File Name		: AuthRevokeServiceImpl.java
 * @Package   	: com.fanglin.factory.service.impl
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 会话吊销服务实现 — 老格式(authrevoke 时间点比对)与 T1-(authtoken 全踢)统一收口
 */

package com.fanglin.factory.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.factory.dao.AuthRevokeDao;
import com.fanglin.factory.po.AuthRevokePO;
import com.fanglin.factory.service.AuthRevokeService;
import com.fanglin.factory.service.AuthTokenService;

@Service("authRevokeService")
@Transactional(readOnly = true)
public class AuthRevokeServiceImpl implements AuthRevokeService {

	@Autowired
	private AuthRevokeDao authRevokeDao;

	@Autowired
	private AuthTokenService authTokenService;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void revokeUser(String uid, String reason) throws FLException {

		long now = System.currentTimeMillis();

		// 老格式: 该时间点之后签发的老串才放行(authtoken 建表前的存量会话同样被覆盖)
		authRevokeDao.upsert(new AuthRevokePO(uid, now, reason, now));

		// T1- 新令牌: 全部标记吊销
		try {
			authTokenService.revokeAllByUid(uid, reason);
		} catch (Exception e) {
			throw new FLException(110000, "系统繁忙,请稍后重试");
		}
	}

	@Override
	public Long queryRevokeTime(String uid) throws FLException {
		try {
			return authRevokeDao.queryRevokeTime(uid);
		} catch (Exception e) {
			throw new FLException(110000, "系统繁忙,请稍后重试");
		}
	}

}

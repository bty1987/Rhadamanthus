/**
 * @File Name		: BindTokenServiceImpl.java
 * @Package   	: com.fanglin.factory.service.impl
 * @Version		: 1.0
 * @Date			: 2026-12-04
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 小程序绑定令牌服务实现
 *                  create: SecureRandom 16字节 → base64url(22字符, 恰合微信 scene 32字符限制), 服务端只落 SHA-256
 *                  consume: 校验(存在/未过期/未使用)并标记已用, 返回关联工号
 *                  create 时顺带清理过期行(表按 5 分钟 TTL 自净, 量小)
 */

package com.fanglin.factory.service.impl;

import java.security.SecureRandom;
import java.util.Date;

import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.factory.dao.BindTokenDao;
import com.fanglin.factory.po.BindTokenPO;
import com.fanglin.factory.service.BindTokenService;
import com.fanglin.core.security.Sha256Helper;

@Service("bindTokenService")
@Transactional(readOnly = true)
public class BindTokenServiceImpl implements BindTokenService {

	/** TTL: 5 分钟(码显示在 PC 屏幕上, 窗口越短被旁人扫走/截图转发的机会越小) */
	private static final long TTL_MILLIS = 5 * 60 * 1000L;

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	@Autowired
	private BindTokenDao bindTokenDao;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String create(String userId, String ip) throws Exception {

		byte[] random = new byte[16];
		SECURE_RANDOM.nextBytes(random);

		String token = Base64.encodeBase64URLSafeString(random);

		long now = System.currentTimeMillis();

		bindTokenDao.save(new BindTokenPO(Sha256Helper.sha256Hex(token), userId, ip == null ? "" : ip, now, now + TTL_MILLIS));

		// 顺带清理已过期一个 TTL 以上的行(过期行无消费价值)
		bindTokenDao.deleteExpired(now - TTL_MILLIS);

		return token;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String consume(String token) throws Exception {

		if (token == null || token.isEmpty()) {
			throw new FLException(910150, "绑定码无效或已过期");
		}

		BindTokenPO bindTokenPO = bindTokenDao.queryUsable(Sha256Helper.sha256Hex(token));

		if (bindTokenPO == null) {
			throw new FLException(910150, "绑定码无效或已过期");
		}

		// 条件更新返回 1 才算消费成功: 两个请求同时查到可用时, 只有一方能把 usedFlag 0→1
		if (bindTokenDao.markUsed(bindTokenPO.getToken()) != 1) {
			throw new FLException(910150, "绑定码无效或已过期");
		}

		return bindTokenPO.getUserId();
	}

}

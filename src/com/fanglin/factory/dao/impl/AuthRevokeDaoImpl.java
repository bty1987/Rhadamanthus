/**
 * @File Name		: AuthRevokeDaoImpl.java
 * @Package   	: com.fanglin.factory.dao.impl
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 老格式会话吊销清单 DAO 实现(uid 主键 upsert; 查询带 60s 本地缓存, 吊销写入时刷新本节点缓存)
 */

package com.fanglin.factory.dao.impl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.factory.dao.AuthRevokeDao;
import com.fanglin.factory.po.AuthRevokePO;

@Repository("authRevokeDao")
public class AuthRevokeDaoImpl extends DaoImpl<AuthRevokePO> implements AuthRevokeDao {

	/** 查询缓存: uid -> [revokeTime, 缓存时刻](revokeTime=0 表示未吊销); TTL 60s, 写入侧刷新 */
	private static final Map<String, long[]> CACHE = new ConcurrentHashMap<String, long[]>();

	private static final long CACHE_TTL_MILLIS = 60 * 1000L;

	private static final int CACHE_MAX_ENTRIES = 50000;

	public AuthRevokeDaoImpl() {
		super(AuthRevokePO.class);
	}

	@Override
	public void upsert(AuthRevokePO authRevokePO) {

		AuthRevokePO exists = get(authRevokePO.getUid());

		if (exists == null) {
			save(authRevokePO);
		} else {
			exists.setRevokeTime(authRevokePO.getRevokeTime());
			exists.setReason(authRevokePO.getReason());
			update(exists);
		}

		CACHE.put(authRevokePO.getUid(), new long[] { authRevokePO.getRevokeTime(), System.currentTimeMillis() });
	}

	@Override
	public Long queryRevokeTime(String uid) {

		long now = System.currentTimeMillis();

		long[] cached = CACHE.get(uid);

		if (cached != null && now - cached[1] < CACHE_TTL_MILLIS) {
			return cached[0] > 0 ? Long.valueOf(cached[0]) : null;
		}

		if (CACHE.size() > CACHE_MAX_ENTRIES) {
			CACHE.clear();
		}

		AuthRevokePO authRevokePO = get(uid);

		long revokeTime = authRevokePO == null ? 0L : authRevokePO.getRevokeTime();

		CACHE.put(uid, new long[] { revokeTime, now });

		return revokeTime > 0 ? Long.valueOf(revokeTime) : null;
	}

}

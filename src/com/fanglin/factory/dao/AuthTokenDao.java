/**
 * @File Name		: AuthTokenDao.java
 * @Package   	: com.fanglin.factory.dao
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: T1- 会话令牌 DAO
 */

package com.fanglin.factory.dao;

import com.fanglin.core.dao.Dao;
import com.fanglin.factory.po.AuthTokenPO;

public interface AuthTokenDao extends Dao<AuthTokenPO> {

	AuthTokenPO queryByTokenHash(String tokenHash);

	int revokeAllByUid(String uid, String reason);

	int revokeByTokenHash(String tokenHash, String reason);

	int deleteExpiredBefore(long cutoffMillis);

}

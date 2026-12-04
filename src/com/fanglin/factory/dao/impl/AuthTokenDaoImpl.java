/**
 * @File Name		: AuthTokenDaoImpl.java
 * @Package   	: com.fanglin.factory.dao.impl
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: T1- 会话令牌 DAO 实现(tokenHash 唯一索引点查)
 */

package com.fanglin.factory.dao.impl;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.factory.dao.AuthTokenDao;
import com.fanglin.factory.po.AuthTokenPO;

@Repository("authTokenDao")
public class AuthTokenDaoImpl extends DaoImpl<AuthTokenPO> implements AuthTokenDao {

	public AuthTokenDaoImpl() {
		super(AuthTokenPO.class);
	}

	@Override
	public AuthTokenPO queryByTokenHash(String tokenHash) {
		return (AuthTokenPO) session().createCriteria(AuthTokenPO.class).add(Restrictions.eq(AuthTokenPO.COLUMN_TOKENHASH_STR, tokenHash)).setMaxResults(1).uniqueResult();
	}

	@Override
	public int revokeAllByUid(String uid, String reason) {

		String hql = "update AuthTokenPO set revokeFlag = 1, revokeReason = :reason where uid = :uid and revokeFlag = 0";

		return session().createQuery(hql).setString("reason", reason).setString("uid", uid).executeUpdate();
	}

	@Override
	public int revokeByTokenHash(String tokenHash, String reason) {
		String hql = "update AuthTokenPO set revokeFlag = 1, revokeReason = :reason where tokenHash = :tokenHash and revokeFlag = 0";
		return session().createQuery(hql).setString("reason", reason).setString("tokenHash", tokenHash).executeUpdate();
	}

	@Override
	public int deleteExpiredBefore(long cutoffMillis) {
		String hql = "delete AuthTokenPO where expireTime < :cutoff";
		return session().createQuery(hql).setLong("cutoff", cutoffMillis).executeUpdate();
	}

}

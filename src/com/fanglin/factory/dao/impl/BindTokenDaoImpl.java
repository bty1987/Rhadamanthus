/**
 * @File Name		: BindTokenDaoImpl.java
 * @Package   	: com.fanglin.factory.dao.impl
 * @Version		: 1.0
 * @Date			: 2026-12-04
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 小程序绑定令牌 DAO 实现(token 唯一索引点查)
 */

package com.fanglin.factory.dao.impl;

import java.util.Date;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.factory.dao.BindTokenDao;
import com.fanglin.factory.po.BindTokenPO;

@Repository("bindTokenDao")
public class BindTokenDaoImpl extends DaoImpl<BindTokenPO> implements BindTokenDao {

	public BindTokenDaoImpl() {
		super(BindTokenPO.class);
	}

	@Override
	public BindTokenPO queryUsable(String token) {
		return (BindTokenPO) session().createCriteria(BindTokenPO.class)
				.add(Restrictions.eq(BindTokenPO.COLUMN_TOKEN_STR, token))
				.add(Restrictions.eq("usedFlag", (short) 0))
				.add(Restrictions.gt("expireTime", System.currentTimeMillis()))
				.setMaxResults(1)
				.uniqueResult();
	}

	@Override
	public void markUsed(String token) {

		String hql = "update BindTokenPO set usedFlag = 1, usedTime = :usedTime where token = :token and usedFlag = 0";

		session().createQuery(hql).setLong("usedTime", new Date().getTime()).setString("token", token).executeUpdate();
	}

	@Override
	public void deleteExpired(long expireBefore) {

		String hql = "delete BindTokenPO where expireTime < :expireTime";

		session().createQuery(hql).setLong("expireTime", expireBefore).executeUpdate();
	}

	@Override
	public void deleteByToken(String tokenHash) {

		String hql = "delete BindTokenPO where tokenHash = :tokenHash";

		session().createQuery(hql).setString("tokenHash", tokenHash).executeUpdate();
	}

}

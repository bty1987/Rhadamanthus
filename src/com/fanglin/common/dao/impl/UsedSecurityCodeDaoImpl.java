/**
 * @File Name		: UsedSecurityCodeDaoImpl.java
 * @Package   	: com.fanglin.common.dao.impl
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 验证码一次性消费 DAO 实现 — 插入时按 1/20 概率顺带清理 2 小时前旧记录(验证码 5 分钟有效, 保留窗口富余)
 */

package com.fanglin.common.dao.impl;

import java.util.Random;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.common.dao.UsedSecurityCodeDao;
import com.fanglin.common.po.UsedSecurityCodePO;
import com.fanglin.core.dao.impl.DaoImpl;

@Repository("usedSecurityCodeDao")
public class UsedSecurityCodeDaoImpl extends DaoImpl<UsedSecurityCodePO> implements UsedSecurityCodeDao {

	private static final long KEEP_MILLIS = 2 * 60 * 60 * 1000L;

	private static final Random CLEAN_RANDOM = new Random();

	public UsedSecurityCodeDaoImpl() {
		super(UsedSecurityCodePO.class);
	}

	@Override
	public boolean existsByCodeHash(String codeHash) {
		return session().createCriteria(UsedSecurityCodePO.class).add(Restrictions.eq(UsedSecurityCodePO.COLUMN_CODEHASH_STR, codeHash)).setMaxResults(1).uniqueResult() != null;
	}

	@Override
	public void addWithCleanup(UsedSecurityCodePO usedSecurityCodePO) {

		save(usedSecurityCodePO);

		// 低概率顺带清理, 均摊写放大(表保留 2h 窗口, 远大于验证码 5 分钟有效期)
		if (CLEAN_RANDOM.nextInt(20) == 0) {

			String sql = "delete from communion.usedsecuritycode where createTime < :threshold";

			session().createSQLQuery(sql).setLong("threshold", usedSecurityCodePO.getCreateTime() - KEEP_MILLIS).executeUpdate();
		}
	}

}

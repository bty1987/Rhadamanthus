/**
 * @File Name		: SmsCodeDaoImpl.java
 * @Package   	: com.fanglin.information.dao.impl
 * @Version		: 1.0
 * @Date			: 2026-12-05
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 短信验证码 DAO 实现 — 插入时按 1/20 概率顺带清理过期旧记录(5min TTL, 保留窗口富余);
 *                  手机号 AES 加密存储, 等值查询走 getAllEncryptedForms 三形态 IN(敏感字段家法)
 */

package com.fanglin.information.dao.impl;

import java.sql.Timestamp;
import java.util.List;
import java.util.Random;

import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.information.dao.SmsCodeDao;
import com.fanglin.information.po.SmsCodePO;
import com.fanglin.core.dao.impl.DaoImpl;

@Repository("smsCodeDao")
public class SmsCodeDaoImpl extends DaoImpl<SmsCodePO> implements SmsCodeDao {

	// 保留 25h: 日上限按近 24h 条数统计, 清理窗口须覆盖
	private static final long KEEP_MILLIS = 25 * 60 * 60 * 1000L;

	private static final Random CLEAN_RANDOM = new Random();

	public SmsCodeDaoImpl() {
		super(SmsCodePO.class);
	}

	@Override
	public void insertSmsCode(SmsCodePO smsCodePO) {

		session().save(smsCodePO);

		// 1/20 概率顺带清理 25 小时前旧记录(TTL 5min; 保留近 24h 供日上限统计)
		if (CLEAN_RANDOM.nextInt(20) == 0) {
			session().createQuery("delete SmsCodePO where createTime < :limit").setTimestamp("limit", new Timestamp(System.currentTimeMillis() - KEEP_MILLIS)).executeUpdate();
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public SmsCodePO querySmsCodeForVerify(List<String> phoneForms, Timestamp now) {

		List<SmsCodePO> smsCodePOs = session().createCriteria(SmsCodePO.class).add(Restrictions.in("phone", phoneForms)).add(Restrictions.eq("usedFlag", SmsCodePO.USEDFLAG_UNUSED_INT)).add(Restrictions.gt("expireTime", now)).addOrder(Order.desc("scid")).setMaxResults(1).list();

		return smsCodePOs.isEmpty() ? null : smsCodePOs.get(0);
	}

	@Override
	@SuppressWarnings("unchecked")
	public Timestamp querySmsCodeLastTime(List<String> phoneForms) {

		List<SmsCodePO> smsCodePOs = session().createCriteria(SmsCodePO.class).add(Restrictions.in("phone", phoneForms)).addOrder(Order.desc("scid")).setMaxResults(1).list();

		return smsCodePOs.isEmpty() ? null : smsCodePOs.get(0).getCreateTime();
	}

	@Override
	public long countSmsCodeSince(List<String> phoneForms, Timestamp since) {

		Object count = session().createQuery("select count(*) from SmsCodePO where phone in (:phones) and createTime >= :since").setParameterList("phones", phoneForms).setTimestamp("since", since).uniqueResult();

		return count == null ? 0 : ((Number) count).longValue();
	}

	@Override
	public int consumeSmsCode(long scid) {
		return session().createQuery("update SmsCodePO set usedFlag = :used where scid = :scid and usedFlag = :unused").setShort("used", SmsCodePO.USEDFLAG_USED_INT).setLong("scid", scid).setShort("unused", SmsCodePO.USEDFLAG_UNUSED_INT).executeUpdate();
	}

	@Override
	public int failSmsCode(long scid, int maxFail) {
		// MySQL 单表 UPDATE 按 SET 顺序求值: usedFlag 放前面, 判定基于自增前的 failCount
		return session().createSQLQuery("update communion.smscode set usedFlag = IF(failCount + 1 >= :maxFail, :void, usedFlag), failCount = failCount + 1 where scid = :scid and usedFlag = :unused").setInteger("maxFail", maxFail).setShort("void", SmsCodePO.USEDFLAG_VOID_INT).setLong("scid", scid).setShort("unused", SmsCodePO.USEDFLAG_UNUSED_INT).executeUpdate();
	}

}

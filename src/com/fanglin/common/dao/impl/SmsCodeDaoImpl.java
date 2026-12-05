/**
 * @File Name		: SmsCodeDaoImpl.java
 * @Package   	: com.fanglin.common.dao.impl
 * @Version		: 1.0
 * @Date			: 2026-12-05
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 短信验证码 DAO 实现 — 插入时按 1/20 概率顺带清理过期旧记录(5min TTL, 保留窗口富余);
 *                  手机号 AES 加密存储, 等值查询走 getAllEncryptedForms 三形态 IN(敏感字段家法)
 */

package com.fanglin.common.dao.impl;

import java.sql.Timestamp;
import java.util.List;
import java.util.Random;

import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.common.dao.SmsCodeDao;
import com.fanglin.common.po.SmsCodePO;
import com.fanglin.core.dao.impl.DaoImpl;

@Repository("smsCodeDao")
public class SmsCodeDaoImpl extends DaoImpl<SmsCodePO> implements SmsCodeDao {

	private static final long KEEP_MILLIS = 30 * 60 * 1000L;

	private static final Random CLEAN_RANDOM = new Random();

	public SmsCodeDaoImpl() {
		super(SmsCodePO.class);
	}

	@Override
	public void insertSmsCode(SmsCodePO smsCodePO) {

		session().save(smsCodePO);

		// 1/20 概率顺带清理 30 分钟前旧记录(TTL 5min, 保留窗口富余)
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

}

/**
 * @File Name		: LoginInfoDaoImpl.java
 * @Package   	: com.fanglin.common.dao.impl
 * @Version		: 1.0
 * @Date			: 2016-5-21
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.factory.dao.impl;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.factory.dao.LoginInfoDao;
import com.fanglin.factory.po.LoginInfoPO;

@Repository("loginInfoDao")
public class LoginInfoDaoImpl extends DaoImpl<LoginInfoPO> implements LoginInfoDao {

	public LoginInfoDaoImpl() {
		super(LoginInfoPO.class);
	}

	@Override
	public LoginInfoPO queryLoginInfoByLoginFlag(String loginFlag) {
		return (LoginInfoPO) session().createCriteria(LoginInfoPO.class).add(Restrictions.eq(LoginInfoPO.COLUMN_LOGINFLAG_STR, loginFlag)).setMaxResults(1).uniqueResult();
	}

	/** 清理阈值: 扫码会话有效期(5min)的 2 倍 */
	private static final long EXPIRED_RETAIN_MILLIS = 10 * 60 * 1000L;

	@Override
	public int deleteLoginInfoByOptime(long optime) {

		// 只清理已过期(超过扫码有效期 2 倍)的会话, 含已确认/已使用行: 免检接口被任意调用也无法清掉进行中的扫码;
		// 已确认行同时带走残留凭证(读取时已作废, 此处兜底未被读取的)
		String sql = "delete from factory.logininfo where optime < :optime";
		session().createSQLQuery(sql).setLong("optime", optime - EXPIRED_RETAIN_MILLIS).executeUpdate();

		return 0;
	}

}

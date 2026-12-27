/**
 * @File Name		: AgentLoginDaoImpl.java
 * @Package   	: com.fanglin.agent.dao.impl
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具登录申请
 */

package com.fanglin.agent.dao.impl;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.agent.dao.AgentLoginDao;
import com.fanglin.agent.po.AgentLoginPO;
import com.fanglin.core.dao.impl.DaoImpl;

@Repository("agentLoginDao")
public class AgentLoginDaoImpl extends DaoImpl<AgentLoginPO> implements AgentLoginDao {

	public AgentLoginDaoImpl() {
		super(AgentLoginPO.class);
	}

	@Override
	public AgentLoginPO queryAgentLoginByUserCode(String userCode) {
		return (AgentLoginPO) session().createCriteria(AgentLoginPO.class).add(Restrictions.eq("userCode", userCode)).setMaxResults(1).uniqueResult();
	}

	@Override
	public AgentLoginPO queryAgentLoginBySecretHash(String secretHash) {
		return (AgentLoginPO) session().createCriteria(AgentLoginPO.class).add(Restrictions.eq("secretHash", secretHash)).setMaxResults(1).uniqueResult();
	}

	@Override
	public int updateAgentLogin(long alid, short status, String userId, int company, long now) {

		String hql = "update AgentLoginPO set status = :status, userId = :userId, company = :company where alid = :alid and status = :init and expireTime > :now";

		return session().createQuery(hql).setShort("status", status).setString("userId", userId).setInteger("company", company).setLong("alid", alid).setShort("init", AgentLoginPO.STATUS_INIT_INT).setLong("now", now).executeUpdate();
	}

	@Override
	public int finishAgentLogin(long alid, long now) {

		String hql = "update AgentLoginPO set status = :finish where alid = :alid and status = :confirm and expireTime > :now";

		return session().createQuery(hql).setShort("finish", AgentLoginPO.STATUS_FINISH_INT).setLong("alid", alid).setShort("confirm", AgentLoginPO.STATUS_CONFIRM_INT).setLong("now", now).executeUpdate();
	}

	@Override
	public int deleteAgentLoginByExpireTime(long expireTime) {
		return session().createQuery("delete AgentLoginPO where expireTime < :expireTime").setLong("expireTime", expireTime).executeUpdate();
	}

}

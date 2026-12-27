/**
 * @File Name		: AgentScopeDaoImpl.java
 * @Package   	: com.fanglin.agent.dao.impl
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具公司级数据授权
 */

package com.fanglin.agent.dao.impl;

import java.math.BigInteger;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.fanglin.agent.dao.AgentScopeDao;
import com.fanglin.agent.po.AgentScopePO;
import com.fanglin.core.dao.impl.DaoImpl;

@Repository("agentScopeDao")
public class AgentScopeDaoImpl extends DaoImpl<AgentScopePO> implements AgentScopeDao {

	public AgentScopeDaoImpl() {
		super(AgentScopePO.class);
	}

	@Override
	public int countAgentScope(short targetType, List<Integer> targetIds, List<Integer> companys, int oid) {

		if (targetIds.isEmpty() || companys.isEmpty()) {
			return 0;
		}

		String sql = "select count(*) from communion.agentscope where targetType = :targetType and targetId in (:targetIds) and company in (:companys) and (oid = :all or oid = :oid) and status = :status";

		BigInteger count = (BigInteger) session().createSQLQuery(sql).setShort("targetType", targetType).setParameterList("targetIds", targetIds).setParameterList("companys", companys).setInteger("all", AgentScopePO.OID_ALL_INT).setInteger("oid", oid).setShort("status", AgentScopePO.STATUS_ENABLE_INT).uniqueResult();

		return count.intValue();
	}

}

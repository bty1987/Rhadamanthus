/**
 * @File Name		: AgentScopeDao.java
 * @Package   	: com.fanglin.agent.dao
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具公司级数据授权
 */

package com.fanglin.agent.dao;

import java.util.List;

import com.fanglin.agent.po.AgentScopePO;
import com.fanglin.core.dao.Dao;

public interface AgentScopeDao extends Dao<AgentScopePO> {

	/** 指定对象(人员/角色)在这些公司下对该命令(或全部命令)的有效授权数 */
	public int countAgentScope(short targetType, List<Integer> targetIds, List<Integer> companys, int oid);

}

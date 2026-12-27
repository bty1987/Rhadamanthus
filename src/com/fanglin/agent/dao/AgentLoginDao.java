/**
 * @File Name		: AgentLoginDao.java
 * @Package   	: com.fanglin.agent.dao
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具登录申请
 */

package com.fanglin.agent.dao;

import com.fanglin.agent.po.AgentLoginPO;
import com.fanglin.core.dao.Dao;

public interface AgentLoginDao extends Dao<AgentLoginPO> {

	public AgentLoginPO queryAgentLoginByUserCode(String userCode);

	public AgentLoginPO queryAgentLoginBySecretHash(String secretHash);

	/** 条件更新: 仅待确认且未过期的申请可确认/拒绝, 返回影响行数 */
	public int updateAgentLogin(long alid, short status, String userId, int company, long now);

	/** 条件更新: 仅已确认且未过期的申请可领取一次, 返回影响行数(并发/多节点下只有一个请求得到 1) */
	public int finishAgentLogin(long alid, long now);

	public int deleteAgentLoginByExpireTime(long expireTime);

}

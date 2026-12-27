/**
 * @File Name		: AgentScopeService.java
 * @Package   	: com.fanglin.agent.service
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具单据归属判断 — 所有命令统一经此判断, 不得自行实现
 */

package com.fanglin.agent.service;

import com.fanglin.core.vo.Authentication;
import com.fanglin.decoration.po.DecorationPO;

public interface AgentScopeService {

	/** 查询并校验归属; 不存在与无权查看统一抛 140013, 不暴露单据是否存在 */
	public DecorationPO queryDecorationForScope(String orderId, String operation, Authentication authentication);

}

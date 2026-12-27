/**
 * @File Name		: AgentDecorationService.java
 * @Package   	: com.fanglin.agent.service
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具装修单查询(只读)
 */

package com.fanglin.agent.service;

import com.fanglin.agent.vo.AgentDecorationVO;
import com.fanglin.agent.vo.AgentScheduleVO;
import com.fanglin.core.vo.Authentication;

public interface AgentDecorationService {

	public AgentDecorationVO queryDecorationForAgent(String orderId, Authentication authentication);

	public AgentScheduleVO queryConstructionScheduleForAgent(String orderId, Authentication authentication);

}

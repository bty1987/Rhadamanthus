/**
 * @File Name		: AgentAuthService.java
 * @Package   	: com.fanglin.agent.service
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具登录授权与网关准入
 */

package com.fanglin.agent.service;

import com.fanglin.agent.vo.AgentLoginVO;
import com.fanglin.agent.vo.AgentSessionVO;
import com.fanglin.core.vo.Authentication;
import com.fanglin.system.vo.OperationVO;

public interface AgentAuthService {

	/** 令牌前缀: 与 T1- 区分, 现有认证链路(含共用令牌表的其他系统)只认 T1-, 天然拒绝本类令牌 */
	public static final String TOKEN_PREFIX = "A1-";

	/** 网关准入: 总开关 → 令牌 → 账号 → 公司 → 角色权限 → 限速; 不通过抛 FLException */
	public Authentication checkAgent(String token, OperationVO operationVO) throws Exception;

	public AgentSessionVO queryAgentSession(Authentication authentication);

	public AgentLoginVO queryAgentLoginForConfirm(AgentLoginVO agentLoginVO);

	/** CLI 轮询; 已确认时签发令牌, 且只签发一次 */
	public AgentLoginVO queryAgentLogin(AgentLoginVO agentLoginVO, String ip) throws Exception;

	public AgentLoginVO addAgentLogin(AgentLoginVO agentLoginVO, String ip) throws Exception;

	public int confirmAgentLogin(AgentLoginVO agentLoginVO, String userId, String credential) throws Exception;

	public int rejectAgentLogin(AgentLoginVO agentLoginVO, String userId);

	public int deleteAgentSession(String token) throws Exception;

}

/**
 * @File Name		: AgentOperation.java
 * @Package   	: com.fanglin.agent.utils
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具网关接口清单 — 拦截器据此走独立校验通道, 未列入的接口 AI 工具令牌一律不可用
 */

package com.fanglin.agent.utils;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class AgentOperation {

	/** 当前会话信息 */
	public static final String SESSION_QUERY_STR = "queryAgentSession";

	/** 退出 */
	public static final String SESSION_DELETE_STR = "deleteAgentSession";

	/** 业务命令: action -> { CLI命令, 说明 } */
	private static final Map<String, String[]> COMMANDS;

	static {

		Map<String, String[]> commands = new LinkedHashMap<String, String[]>();

		commands.put("queryDecorationForAgent", new String[] { "order get", "按单号查询装修单状态、公司、客户姓名、房屋和负责人" });
		commands.put("queryConstructionScheduleForAgent", new String[] { "order progress", "按单号查询施工节点进度和超期节点" });

		COMMANDS = Collections.unmodifiableMap(commands);
	}

	private AgentOperation() {
	}

	/** 是否网关接口(会话类 + 业务命令) */
	public static boolean isAgentOperation(String operation) {
		return SESSION_QUERY_STR.equals(operation) || SESSION_DELETE_STR.equals(operation) || isCommand(operation);
	}

	/** 是否业务命令(需要角色权限) */
	public static boolean isCommand(String operation) {
		return COMMANDS.containsKey(operation);
	}

	public static Map<String, String[]> getCommands() {
		return COMMANDS;
	}

}

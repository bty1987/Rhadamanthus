package com.fanglin.esign.service;

/**
 * e签宝回调业务 Service —— ESignAuthCallbackAction 的业务承载层。
 *
 * <p>
 * Action 直调 Dao 无事务上下文, Dao 查询必炸 No Hibernate Session(2026-12-06 排查实锤), 抽本 Service
 * 提供 @Transactional 事务边界; 原回调容错语义保持: 段内 try-catch 不穿透, 已成功部分在方法正常返回时提交, 人工确认兜底。
 */
public interface ESignCallbackService {

	/**
	 * 认证回调: 按 authFlowId 反查印章, 认证通过走 identity-info 推进状态并双写 customer 兜底链。
	 *
	 * @param authAction 回调 action(SIGN_FLOW_PASS 等)
	 * @param flowId     authFlowId(发起认证时存于印章 token)
	 * @param psnId      个人认证 psnId(可空)
	 * @return 应答文本(Action 原样 write 响应)
	 */
	String authCallback(String authAction, String flowId, String psnId);

	/**
	 * 签署流完结回调: 按 signFlowId 反查装修合同, 双方签完推"已签"状态。
	 *
	 * @param signFlowId     签署流号
	 * @param signFlowStatus 完结子状态(2完成/3撤销/5过期/7拒签, 缺失按完成处理)
	 * @return 应答文本
	 */
	String signFlowComplete(String signFlowId, String signFlowStatus);

}

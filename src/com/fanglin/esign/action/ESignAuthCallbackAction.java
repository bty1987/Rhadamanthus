package com.fanglin.esign.action;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseAction;
import com.fanglin.esign.service.ESignCallbackService;

/**
 * e签宝回调入口（认证 + 签署流完结）。
 *
 * <p>
 * org-auth-url 发起认证时 notifyUrl 指向本接口（test-erp/生产同路径： {isv}/esignAuthCallback.do）。e签宝在认证流状态变更时回调， 按 authFlowId（认证发起时存于印章 token）反查印章， 认证通过则走 identity-info 取 orgId 并自动推进状态 2(已认证)→3(确认)， 替代人工"确认认证"步骤（人工确认保留为兜底）。
 *
 * <p>
 * 签署流完结回调（action=SIGN_FLOW_COMPLETE，参数 signFlowId）同样落在本接口： 双方签完推合同"已签"状态（等价人工 affix，人工确认保留为兜底）。 注意：签署流回调以应用控制台配置的回调地址推送为主（建流时 signFlowConfig.notifyUrl 一并下发）， 若回调始终未达，检查 e签宝控制台应用回调地址是否指向本接口。
 *
 * <p>
 * 回调报文（实测结构）：{ action: "SIGN_FLOW_PASS" 等, authFlowId: "RN-xxx", ... }， 本接口响应 200 即应答成功，业务失败不重试（人工确认兜底）。
 *
 * <p>
 * 业务承载在 {@link ESignCallbackService}（@Transactional）——2026-12-06 前 Action 直调 Dao 无事务上下文, Dao 查询必炸 No Hibernate Session, 抽 Service 修复。
 */
@ParentPackage("base")
@Namespace("/")
@Controller
public class ESignAuthCallbackAction extends BaseAction {

	private static final long serialVersionUID = 1L;

	@Autowired
	private ESignCallbackService esignCallbackService;

	@Action(value = "esignAuthCallback", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String esignAuthCallback() throws Exception {

		HttpServletRequest request = ServletActionContext.getRequest();
		HttpServletResponse response = ServletActionContext.getResponse();

		String authAction = request.getParameter("action");

		// 签署流完结回调: 参数是 signFlowId 而非 authFlowId, 先于认证分支分流处理
		if ("SIGN_FLOW_COMPLETE".equals(authAction)) {
			response.getWriter().write(esignCallbackService.signFlowComplete(request.getParameter("signFlowId"), request.getParameter("signFlowStatus")));
			return null;
		}

		response.getWriter().write(esignCallbackService.authCallback(authAction, request.getParameter("authFlowId"), request.getParameter("psnId")));

		return null;
	}

}

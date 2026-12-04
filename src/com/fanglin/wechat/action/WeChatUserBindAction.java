/**
 * @File Name		: WeChatUserBindAction.java
 * @Package   	: com.fanglin.wechat.action
 * @Version		: 1.0
 * @Date			: 2018-5-1
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 微信用户绑定控制器
 */

package com.fanglin.wechat.action;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseListAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.wechat.service.WeChatUserBindService;
import com.fanglin.wechat.vo.WeChatUserBindVO;

/**
 * 微信用户绑定控制器
 * 用于管理微信用户与系统用户的绑定关系
 *
 * 2026-12-04 安全收口: hades.puser 现为 loginByWeChatCode 签发令牌的唯一依据,
 * 三个接口一律要求登录态, 工号只取服务端登录态(忽略客户端传入的 userId), 只能查/绑/解 自己的绑定;
 * 否则任何人可把自己的微信绑到任意工号上, 再用 loginByWeChatCode 免登冒充。
 * 新绑定请走 createBindToken → bindByWeChatCodeToken(unionId 由微信 code 换得, 不信任客户端)。
 */
@ParentPackage("base")
@Namespace("/")
@Controller
public class WeChatUserBindAction extends BaseListAction {

	private static final long serialVersionUID = -387995638369730326L;

	@Autowired
	private WeChatUserBindService weChatUserBindService;

	/**
	 * 微信用户绑定对象
	 */
	private WeChatUserBindVO userBindVO;

	/**
	 * 查询微信用户绑定的系统用户
	 * @return 成功
	 */
	@Action(value = "queryWeChatUserBind", results = {
			@Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) },
			params = { "contentType", "text/html" })
	public String queryUserBind() throws FLException {

		String userId = authentication().getUserId();

		if (userBindVO == null) return SUCCESS;

		userBindVO = weChatUserBindService.queryUserBind(userBindVO);

		// 只回显本人的绑定, 不暴露 unionId → 他人工号 的映射
		if (userBindVO.getUserId() != null && !userBindVO.getUserId().equals(userId)) {
			userBindVO.setUserId(null);
		}

		return SUCCESS;
	}

	/**
	 * 添加或更新微信用户绑定
	 * @return 成功
	 */
	@Action(value = "addWeChatUserBind", results = {
			@Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) },
			params = { "contentType", "text/html" })
	public String addUserBind() throws FLException {

		String userId = authentication().getUserId();

		if (userBindVO == null || userBindVO.getUnionId() == null || userBindVO.getUnionId().isEmpty()) {
			throw new FLException(910155, "缺少微信标识");
		}

		// 工号以登录态为准, 客户端传入的 userId 一律覆盖
		userBindVO.setUserId(userId);

		weChatUserBindService.addUserBind(userBindVO);

		return SUCCESS;
	}

	/**
	 * 删除微信用户绑定
	 * @return 成功
	 */
	@Action(value = "deleteWeChatUserBind", results = {
			@Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) },
			params = { "contentType", "text/html" })
	public String deleteUserBind() throws FLException {

		String userId = authentication().getUserId();

		if (userBindVO == null) return SUCCESS;

		// 只能解除本人的绑定
		userBindVO.setUserId(userId);

		weChatUserBindService.deleteUserBind(userBindVO);

		return SUCCESS;
	}

	// Getters and Setters

	public WeChatUserBindVO getUserBindVO() {
		return userBindVO;
	}

	public void setUserBindVO(WeChatUserBindVO userBindVO) {
		this.userBindVO = userBindVO;
	}

}

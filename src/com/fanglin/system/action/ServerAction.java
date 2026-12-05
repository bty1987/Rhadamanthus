/**
 * @File Name		: ServerAction.java
 * @Package   	: com.fanglin.system.action
 * @Version		: 1.0
 * @Date			: 2018-4-26
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.system.action;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseListAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.system.service.ServerService;

@ParentPackage("base")
@Namespace("/")
@Controller
public class ServerAction extends BaseListAction {

	private static final long serialVersionUID = 3526744447060473439L;

	@Autowired
	private ServerService serverService;

	private String communion;

	@Action(value = "communion", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String communion() throws FLException {

		communion = serverService.communion(communion);

		return SUCCESS;
	}

	public String getCommunion() {
		return communion;
	}

	public void setCommunion(String communion) {
		this.communion = communion;
	}

}

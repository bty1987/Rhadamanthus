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
import com.fanglin.system.service.PuserService;
import com.fanglin.system.vo.PuserVO;

@ParentPackage("base")
@Namespace("/")
@Controller
public class PuserAction extends BaseListAction {
	
	private static final long serialVersionUID = 357273758460260381L;
	
	@Autowired
	private PuserService puserService;
	
	private PuserVO puser;
	
	@Action(value = "queryPuser", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String queryPuser() throws FLException{
		
		puser = puserService.queryPuser(puser);
		
		return SUCCESS;
	}
	
	@Action(value = "addPuser", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String addPuser() throws FLException{
		
		puserService.addPuser(puser);
		
		return SUCCESS;
	}
	
	@Action(value = "deletePuser", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String deletePuser() throws FLException{
		
		puserService.deletePuser(puser);
		
		return SUCCESS;
	}

	public PuserVO getPuser() {
		return puser;
	}

	public void setPuser(PuserVO puser) {
		this.puser = puser;
	}

}

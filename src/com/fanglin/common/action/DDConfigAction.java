/**
 * @File Name		: DDConfigAction.java
 * @Package   	: com.fanglin.common.action
 * @Version		: 1.0
 * @Date			: 2016-5-2
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.action;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.common.service.DDConfigService;
import com.fanglin.common.vo.DDConfigVO;
import com.fanglin.core.action.BaseAction;

@ParentPackage("base")
@Namespace("/")
@Controller
public class DDConfigAction extends BaseAction {

	private static final long serialVersionUID = -4826391202806697102L;
	
	@Autowired
	private DDConfigService ddConfigService;
	
	private DDConfigVO ddConfig;
	
	@Action(value = "queryDDConfig", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String queryDDConfig(){
		
		ddConfig = ddConfigService.queryDDConfig(ddConfig);
		
		return SUCCESS;
	}

	public DDConfigVO getDdConfig() {
		return ddConfig;
	}

	public void setDdConfig(DDConfigVO ddConfig) {
		this.ddConfig = ddConfig;
	}

}

/**
 * @File Name		: DingCallback.java
 * @Package   	: com.fanglin.information.action
 * @Version		: 1.0
 * @Date			: 2017-11-3
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.information.action;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseAction;
import com.fanglin.core.interceptor.FLException;

@ParentPackage("base")
@Namespace("/")
@Controller
public class DingCallbackAction extends BaseAction {

	private static final long serialVersionUID = -3064099108927819984L;
	
//	@Autowired
//	private DingCallbackService dingCallbackService;
	
	@Action(value = "dingcallback", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String dingcallback() throws FLException{
		
		
		return SUCCESS;
	}

}

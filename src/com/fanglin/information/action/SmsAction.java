/**
 * @File Name		: MessageAction.java
 * @Package   	: com.fanglin.information.action
 * @Version		: 1.0
 * @Date			: 2017-7-3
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.information.service.SmsService;

@ParentPackage("base")
@Namespace("/")
@Controller
public class SmsAction extends BaseAction {

	private static final long serialVersionUID = -8223919310305883375L;
	
	@Autowired
	private SmsService smsService;
	
	private String aode;
	
	private String phone;
	
	private String args;
	
	@Action(value = "sendSms", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String sendSms() throws FLException{
		
		smsService.sendSms(aode, phone, args);
		
		return SUCCESS;
	}

	public String getAode() {
		return aode;
	}

	public void setAode(String aode) {
		this.aode = aode;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getArgs() {
		return args;
	}

	public void setArgs(String args) {
		this.args = args;
	}
	
}

/**
 * @File Name		: WXConfigAction.java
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

import com.fanglin.common.service.WOpenAccessTokenService;
import com.fanglin.common.service.WXConfigService;
import com.fanglin.common.vo.WXConfigVO;
import com.fanglin.core.action.BaseAction;
import com.fanglin.core.interceptor.FLException;

@ParentPackage("base")
@Namespace("/")
@Controller
public class WXConfigAction extends BaseAction {

	private static final long serialVersionUID = 8714989628030797909L;
	
	@Autowired
	private WXConfigService wxConfigService;
	
	@Autowired
	private WOpenAccessTokenService wOpenAccessTokenService;
	
	private WXConfigVO wxConfig;
	
	private String configInfo;
	
	private String url;
	
	private String company;
	
	@Action(value = "queryWXConfig", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String queryWXConfig(){
		
		wxConfig = wxConfigService.queryWXConfig(wxConfig);
		
		return SUCCESS;
	}
	
	@Action(value = "requestWXConfig", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String requestWXConfig(){
		
		configInfo = wxConfigService.getConfig(url, null, company);
		
		return SUCCESS;
	}
	
	@Action(value = "queryAccessTokenByCode", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String queryAccessTokenByCode() throws FLException{
		
		wOpenAccessTokenService.queryAccessTokenByCode(wxConfig, company);
		
		return SUCCESS;
	}

	public WXConfigVO getWxConfig() {
		return wxConfig;
	}

	public void setWxConfig(WXConfigVO wxConfig) {
		this.wxConfig = wxConfig;
	}

	public String getConfigInfo() {
		return configInfo;
	}

	public void setConfigInfo(String configInfo) {
		this.configInfo = configInfo;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

}

/**
 * @File Name		: WXAppAction.java
 * @Package   	: com.fanglin.common.action
 * @Version		: 1.0
 * @Date			: 2017-5-14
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

import com.fanglin.common.service.WUserInfoService;
import com.fanglin.common.service.WXOpenUnionService;
import com.fanglin.common.vo.WXUserInfoVO;
import com.fanglin.common.vo.WXOpenUnionVO;
import com.fanglin.core.action.BaseAction;
import com.fanglin.core.interceptor.FLException;

@ParentPackage("base")
@Namespace("/")
@Controller
public class WXAction extends BaseAction {

	private static final long serialVersionUID = 786629971113081196L;
	
	@Autowired
	private WUserInfoService wUserInfoService;
	
	@Autowired
	private WXOpenUnionService wxOpenUnionService;
	
	private WXUserInfoVO wUserInfo;
	
	private WXOpenUnionVO wxOpenUnion;
	
	private String openId;
	
	private String company;
	
	@Action(value = "queryUserInfo", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String queryUserInfo() throws FLException{
		
		wUserInfo = wUserInfoService.queryWuserInfo(openId, company);
		
		return SUCCESS;
	}
	
	@Action(value = "queryWXOpenUnionByOpenId", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String queryWXOpenUnionByOpenId(){
		
		wxOpenUnion = wxOpenUnionService.queryWxOpenUnionByOpenId(wxOpenUnion);
		
		return SUCCESS;
	}
	
	@Action(value = "queryWXOpenUnionByUnionId", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String queryWXOpenUnionByUnionId(){
		
		wxOpenUnion = wxOpenUnionService.queryWxOpenUnionByUnionIdAType(wxOpenUnion);
		
		return SUCCESS;
	}
	
	@Action(value = "saveWXOpenUnion", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String saveWXOpenUnion(){
		
		wxOpenUnionService.saveWxOpenUnion(wxOpenUnion);
		
		return SUCCESS;
	}

	public WXUserInfoVO getwUserInfo() {
		return wUserInfo;
	}

	public void setwUserInfo(WXUserInfoVO wUserInfo) {
		this.wUserInfo = wUserInfo;
	}

	public WXOpenUnionVO getWxOpenUnion() {
		return wxOpenUnion;
	}

	public void setWxOpenUnion(WXOpenUnionVO wxOpenUnion) {
		this.wxOpenUnion = wxOpenUnion;
	}

	public WUserInfoService getwUserInfoService() {
		return wUserInfoService;
	}

	public void setwUserInfoService(WUserInfoService wUserInfoService) {
		this.wUserInfoService = wUserInfoService;
	}

	public String getOpenId() {
		return openId;
	}

	public void setOpenId(String openId) {
		this.openId = openId;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

}

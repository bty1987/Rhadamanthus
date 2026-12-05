/**
 * @File Name		: WAccessTokenAction.java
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

import com.fanglin.common.service.DAccessTokenService;
import com.fanglin.common.service.DJsapiTicketService;
import com.fanglin.common.service.WAccessTokenService;
import com.fanglin.common.service.WJsapiTicketService;
import com.fanglin.common.service.WOpenAccessTokenService;
import com.fanglin.common.vo.DAccessTokenVO;
import com.fanglin.common.vo.DJsapiTicketVO;
import com.fanglin.common.vo.WAccessTokenVO;
import com.fanglin.common.vo.WJsapiTicketVO;
import com.fanglin.core.action.BaseListAction;

@ParentPackage("base")
@Namespace("/")
@Controller
public class AccessTokenAction extends BaseListAction {

	private static final long serialVersionUID = 2500667303080337574L;

	@Autowired
	private DAccessTokenService dAccessTokenService;

	@Autowired
	private DJsapiTicketService dJsapiTicketService;

	@Autowired
	private WAccessTokenService wAccessTokenService;

	@Autowired
	private WJsapiTicketService wJsapiTicketService;

	@Autowired
	private WOpenAccessTokenService wOpenAccessTokenService;

	private DAccessTokenVO dAccessToken;

	private DJsapiTicketVO dJsapiTicket;

	private WAccessTokenVO wAccessToken;

	private WJsapiTicketVO wJsapiTicket;

	private Short type;

	private String company;

	@Action(value = "queryDAccessTokenForNew", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryDAccessTokenForNew() {

		dAccessToken = dAccessTokenService.queryDAccessTokenForNew(company);

		return SUCCESS;
	}

	@Action(value = "queryDJsapiTicketForNew", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryDJsapiTicketForNew() {

		dJsapiTicket = dJsapiTicketService.queryDJsapiTicketForNew(company);

		return SUCCESS;
	}

	@Action(value = "makeDAccessToken", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String makeDAccessToken() {

		dAccessTokenService.makeDAccessToken(company);

		return SUCCESS;
	}

	@Action(value = "batchmakeDAccessToken", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String batchmakeDAccessToken() {

		dAccessTokenService.batchmakeDAccessToken(company);

		return SUCCESS;
	}

	@Action(value = "queryWAccessTokenForNew", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryWAccessTokenForNew() {

		wAccessToken = wAccessTokenService.queryWAccessTokenForNew(company);

		return SUCCESS;
	}

	@Action(value = "queryWJsapiTicketForNew", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryWJsapiTicketForNew() {

		wJsapiTicket = wJsapiTicketService.queryWJsapiTicketForNew(company);

		return SUCCESS;
	}

	@Action(value = "makeWAccessToken", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String makeWAccessToken() {

		wAccessTokenService.makeWAccessToken(type, company);

		return SUCCESS;
	}

	@Action(value = "deleteDAccessToken", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String deleteDAccessToken() {

		dAccessTokenService.deleteDAccessTokenByOperateTime();

		return SUCCESS;
	}

	@Action(value = "deleteWAccessToken", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String deleteWAccessToken() {

		wAccessTokenService.deleteWAccessTokenByOperateTime();

		return SUCCESS;
	}

	@Action(value = "deleteWOpenAccessToken", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String deleteWOpenAccessToken() {

		wOpenAccessTokenService.deleteWOpenAccessTokenByOperateTime();

		return SUCCESS;
	}

	public DAccessTokenVO getdAccessToken() {
		return dAccessToken;
	}

	public void setdAccessToken(DAccessTokenVO dAccessToken) {
		this.dAccessToken = dAccessToken;
	}

	public WAccessTokenVO getwAccessToken() {
		return wAccessToken;
	}

	public void setwAccessToken(WAccessTokenVO wAccessToken) {
		this.wAccessToken = wAccessToken;
	}

	public DJsapiTicketVO getdJsapiTicket() {
		return dJsapiTicket;
	}

	public void setdJsapiTicket(DJsapiTicketVO dJsapiTicket) {
		this.dJsapiTicket = dJsapiTicket;
	}

	public WJsapiTicketVO getwJsapiTicket() {
		return wJsapiTicket;
	}

	public void setwJsapiTicket(WJsapiTicketVO wJsapiTicket) {
		this.wJsapiTicket = wJsapiTicket;
	}

	public Short getType() {
		return type;
	}

	public void setType(Short type) {
		this.type = type;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

}

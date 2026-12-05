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

import com.fanglin.common.service.WXAppServer;
import com.fanglin.common.vo.WXGroupInfoVO;
import com.fanglin.common.vo.WXPhoneInfoVO;
import com.fanglin.common.vo.WXUserInfoVO;
import com.fanglin.core.action.BaseAction;
import com.fanglin.core.interceptor.FLException;

@ParentPackage("base")
@Namespace("/")
@Controller
public class WXAppAction extends BaseAction {

	private static final long serialVersionUID = 786629971113081196L;

	@Autowired
	private WXAppServer wxAppServer;

	private WXUserInfoVO wUserInfo;

	private WXGroupInfoVO wGroupInfo;

	private WXPhoneInfoVO wPhoneInfo;

	private String encryptedData;

	private String iv;

	private String code;

	private String company;

	@Action(value = "makeSession", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String makeSession() throws FLException {

		wUserInfo = wxAppServer.makeSession(code, company);

		return SUCCESS;
	}

	@Action(value = "queryUserInfoByEncrypted", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryUserInfoByEncrypted() throws FLException {

		wUserInfo = wxAppServer.queryUserInfo(code, encryptedData, iv);

		return SUCCESS;
	}

	@Action(value = "queryUserInfoByCode", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryUserInfoByCode() throws FLException {

		wUserInfo = wxAppServer.queryUserInfo(code, encryptedData, iv);

		return SUCCESS;
	}

	@Action(value = "queryGroupInfoByCode", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryGroupInfoByCode() throws FLException {

		wGroupInfo = wxAppServer.queryGroupInfo(code, encryptedData, iv);

		return SUCCESS;
	}

	@Action(value = "queryPhoneInfo", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryPhoneInfo() throws FLException {

		wPhoneInfo = wxAppServer.queryPhoneInfo(code, encryptedData, iv, company);

		return SUCCESS;
	}

	@Action(value = "deleteSession", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String deleteSession() {

		wxAppServer.deleteSession();

		return SUCCESS;
	}

	public WXUserInfoVO getwUserInfo() {
		return wUserInfo;
	}

	public void setwUserInfo(WXUserInfoVO wUserInfo) {
		this.wUserInfo = wUserInfo;
	}

	public WXGroupInfoVO getwGroupInfo() {
		return wGroupInfo;
	}

	public void setwGroupInfo(WXGroupInfoVO wGroupInfo) {
		this.wGroupInfo = wGroupInfo;
	}

	public WXPhoneInfoVO getwPhoneInfo() {
		return wPhoneInfo;
	}

	public void setwPhoneInfo(WXPhoneInfoVO wPhoneInfo) {
		this.wPhoneInfo = wPhoneInfo;
	}

	public String getEncryptedData() {
		return encryptedData;
	}

	public void setEncryptedData(String encryptedData) {
		this.encryptedData = encryptedData;
	}

	public String getIv() {
		return iv;
	}

	public void setIv(String iv) {
		this.iv = iv;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

}

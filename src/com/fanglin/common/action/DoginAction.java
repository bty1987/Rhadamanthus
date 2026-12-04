/**
 * @File Name	: LoginAction.java
 * @Package		：com.fanglin.action 
 * @Version		: 1.0
 * @Date		: 2014-7-7
 * @Copyright	: Copyright Creators 2014
 * @Author		: bty1987
 * @Email		: 
 * Describing	: 登陆相关action
 */

package com.fanglin.common.action;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.Date;

import com.fanglin.common.service.LoginService;
import com.fanglin.core.action.BaseListAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.dingding.bean.User;
import com.fanglin.dingding.service.DingTalkAuthService;
import com.fanglin.dingding.service.DingTalkUserService;
import com.fanglin.factory.po.AuthTokenPO;
import com.fanglin.log.po.LoginLogPO;
import com.fanglin.log.service.LoginLogService;
import com.fanglin.log.vo.LoginLogVO;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.IPUtil;
import com.fanglin.utils.LogUtils;
import com.fanglin.wecom.service.WecomAuthService;

@ParentPackage("base")
@Namespace("/")
@Controller
public class DoginAction extends BaseListAction {

	private static final long serialVersionUID = 6488703220739762932L;

	protected Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private DingTalkAuthService authDDService;

	@Autowired
	private DingTalkUserService userDDService;

	@Autowired
	private WecomAuthService wecomAuthService;

	@Autowired
	private LoginService loginService;

	@Autowired
	private LoginLogService loginLogService;

	/** 一步签发的 T1- 令牌(免登成功才有值; 老客户端忽略此字段) */
	private String authentication;

	private String url;

	private String configInfo;

	private String code;

	private User user;

	private com.fanglin.wecom.bean.User wecomUser;

	private String company;

	@Action(value = "requestDDConfig", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String requestDDConfig() throws FLException {

		try {
			configInfo = authDDService.getConfig(url, null, company);
		} catch (Exception e) {
			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");

			LogUtils.logging(logger, e, "requestDDConfig", "common");
		}

		return SUCCESS;
	}

	@Action(value = "queryDDUserInfo", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryDDUserInfo() throws FLException {

		try {
			user = userDDService.getUserInfo(code, company);

			// 一步签发: userId 取钉钉服务端换得的 userid(与 ERP userId 对齐), 不接受客户端入参
			if (user != null) {
				authentication = issueToken(user.getUserid(), LoginLogPO.OPERATETYPE_DINGTALK);
			}
		} catch (Exception e) {
			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");

			LogUtils.logging(logger, e, "queryDDUserInfo", "common");
		}

		return SUCCESS;
	}

	@Action(value = "queryWecomUserInfo", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryWecomUserInfo() throws FLException {

		try {
			wecomUser = wecomAuthService.getUserInfo(code, company);

			// 一步签发: userId 取企微通讯录工号 work_code(与 ERP userId 对齐), 不接受客户端入参
			if (wecomUser != null) {
				authentication = issueToken(wecomUser.getWorkCode(), LoginLogPO.OPERATETYPE_WECOM);
			}
		} catch (Exception e) {
			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");

			LogUtils.logging(logger, e, "queryWecomUserInfo", "common");
		}

		return SUCCESS;
	}

	/**
	 * 免登一步签发 T1- 并记登录日志; 签发失败只是不返回 authentication(不影响 user 返回, 老客户端照旧走兼容通道)
	 */
	private String issueToken(String userId, String operateType) {

		if (userId == null || userId.trim().length() == 0) {
			return null;
		}

		String ip = IPUtil.getIpAddr(request);

		LoginLogVO loginLogVO = new LoginLogVO(userId, ip, DateUtil.getDateToTimestamp(new Date()));
		loginLogVO.setOperateType(operateType);

		try {
			String token = loginService.issueTokenForUser(userId, AuthTokenPO.CLIENT_H5_INT, ip, request.getHeader("User-Agent"));

			loginLogService.recordLogin(loginLogVO, true, null, null);

			return token;
		} catch (FLException e) {
			try {
				loginLogService.recordLogin(loginLogVO, false, e.getCode(), e.getErrorMessage());
			} catch (Throwable ignore) {
			}
		} catch (Exception e) {
			LogUtils.logging(logger, e, "issueToken", "common");
		}

		return null;
	}

	// 只读输出: 不提供 setter, 防 params 拦截器把客户端传入的 authentication 原样回显
	public String getAuthentication() {
		return authentication;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getConfigInfo() {
		return configInfo;
	}

	public void setConfigInfo(String configInfo) {
		this.configInfo = configInfo;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public com.fanglin.wecom.bean.User getWecomUser() {
		return wecomUser;
	}

	public void setWecomUser(com.fanglin.wecom.bean.User wecomUser) {
		this.wecomUser = wecomUser;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

}

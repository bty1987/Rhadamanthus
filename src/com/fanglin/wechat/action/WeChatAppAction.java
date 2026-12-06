/**
 * @File Name		: WeChatAppAction.java
 * @Package   	: com.fanglin.wechat.action
 * @Version		: 1.0
 * @Date			: 2017-5-14
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 微信小程序控制器
 */

package com.fanglin.wechat.action;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseListAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Authentication;
import com.fanglin.utils.IPUtil;
import com.fanglin.utils.LogUtils;
import com.fanglin.wechat.service.WeChatAppService;
import com.fanglin.wechat.vo.WeChatGroupInfoVO;
import com.fanglin.wechat.vo.WeChatPhoneInfoVO;
import com.fanglin.wechat.vo.WeChatUserInfoVO;

/**
 * 微信小程序控制器 处理微信小程序登录、用户信息获取、手机号获取等功能
 */
@ParentPackage("base")
@Namespace("/")
@Controller
public class WeChatAppAction extends BaseListAction {

	private static final long serialVersionUID = -387995638369730322L;

	@Autowired
	private WeChatAppService weChatAppService;

	/**
	 * 微信登录 code
	 */
	private String code;

	/**
	 * 加密数据
	 */
	private String encryptedData;

	/**
	 * 加密向量
	 */
	private String iv;

	/**
	 * 公司标识
	 */
	private String company;

	/**
	 * 一次性绑定令牌(扫码绑定场景)
	 */
	private String bindToken;

	/**
	 * 生成的小程序绑定码图片(base64)
	 */
	private String imageBase64;

	/**
	 * 微信用户信息
	 */
	private WeChatUserInfoVO userInfo;

	private static final Logger logger = LoggerFactory.getLogger(WeChatAppAction.class);

	/**
	 * 一步免登签发的 T1- 令牌(只读输出: 不提供 setter, 防 params 拦截器把客户端传入的 authentication 原样回显)
	 */
	private String authentication;

	/**
	 * 微信群组信息
	 */
	private WeChatGroupInfoVO groupInfo;

	// 平台war合并别名端点入参: wxOpenUnion.unionId/openId/company/type(struts 自动绑定)
	private com.fanglin.wechat.po.WeChatOpenUnionPO wxOpenUnion;

	/**
	 * 手机号信息
	 */
	private WeChatPhoneInfoVO phoneInfo;

	/**
	 * 创建小程序 Session
	 * 
	 * @return 成功
	 */
	@Action(value = "makeWeChatAppSession", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String makeSession() throws FLException {

		userInfo = weChatAppService.makeSession(code, company);

		return SUCCESS;
	}

	// ===== 平台war合并(2026-12-05): 旧端点URL别名(Office/Applet小程序登录链在用), 实现直调ERP同构方法 =====

	/** 旧端点别名: makeSession.do(响应字段名 wUserInfo 与平台版一致) */
	@Action(value = "makeSession", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String makeSessionAlias() throws FLException {

		userInfo = weChatAppService.makeSession(code, company);

		return SUCCESS;
	}

	/** 旧端点别名: queryGroupInfoByCode.do(响应字段名 wGroupInfo 与平台版一致) */
	@Action(value = "queryGroupInfoByCode", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryGroupInfoByCodeAlias() throws FLException {

		groupInfo = weChatAppService.queryGroupInfo(code, encryptedData, iv);

		return SUCCESS;
	}

	/** 旧端点别名: saveWXOpenUnion.do(struts 参数 wxOpenUnion.* 自动绑定) */
	@Action(value = "saveWXOpenUnion", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String saveWXOpenUnionAlias() throws FLException {

		weChatAppService.saveWxOpenUnion(wxOpenUnion);

		return SUCCESS;
	}


	/**
	 * 生成小程序绑定码(2026-12-04 扫码绑定方案):
	 * 须持有效登录态(authentication), 服务端解析工号并签发一次性 bindToken(5分钟),
	 * 返回以 bindToken 为 scene 的小程序码图片 — 微信扫码直达小程序完成绑定并免登
	 */
	@Action(value = "createBindToken", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String createBindToken() throws FLException {

		try {
			Authentication au = authentication();

			if (au == null || au.getUserId() == null) {
				throw new FLException(110005, "登陆超时");
			}

			imageBase64 = weChatAppService.createBindTokenImage(au.getUserId(), au.getCompany(), IPUtil.getIpAddr(request));
		} catch (FLException e) {
			setErrorCode(e.getCode());
			setErrorMsg(e.getErrorMessage());
		} catch (Exception e) {
			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");

			LogUtils.logging(logger, e, "createBindToken", "wechat");
		}

		return SUCCESS;
	}

	/**
	 * 扫码绑定+一步登录(2026-12-04, 匿名):
	 * wx.login code + bindToken → 服务端校验令牌取出工号 → 在职校验 → 写 puser 绑定 → 签发小程序 T1-
	 */
	@Action(value = "bindByWeChatCodeToken", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String bindByWeChatCodeToken() throws FLException {

		try {
			authentication = weChatAppService.loginByBindToken(code, bindToken, company, IPUtil.getIpAddr(request), request.getHeader("User-Agent"));
		} catch (FLException e) {
			setErrorCode(e.getCode());
			setErrorMsg(e.getErrorMessage());
		} catch (Exception e) {
			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");

			LogUtils.logging(logger, e, "bindByWeChatCodeToken", "wechat");
		}

		return SUCCESS;
	}

	public String getBindToken() {
		return bindToken;
	}

	public void setBindToken(String bindToken) {
		this.bindToken = bindToken;
	}

	public String getImageBase64() {
		return imageBase64;
	}

	public void setImageBase64(String imageBase64) {
		this.imageBase64 = imageBase64;
	}

	/**
	 * 微信小程序一步免登(2026-12-04 requestAuthCode 平替):
	 * 客户端只提交 wx.login 一次性 code, 服务端 unionId→puser 绑定→在职校验→签发 T1- 并记登录审计;
	 * 取代"queryPuser + requestAuthCode(静态secret)"两步链, 客户端不再持有任何换票密钥
	 */
	@Action(value = "loginByWeChatCode", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String loginByWeChatCode() throws FLException {

		try {
			authentication = weChatAppService.loginByCode(code, company, IPUtil.getIpAddr(request), request.getHeader("User-Agent"));
		} catch (FLException e) {
			setErrorCode(e.getCode());
			setErrorMsg(e.getErrorMessage());
		} catch (Exception e) {
			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");

			LogUtils.logging(logger, e, "loginByWeChatCode", "wechat");
		}

		return SUCCESS;
	}

	public String getAuthentication() {
		return authentication;
	}

	/**
	 * 获取用户信息（重新获取 session_key）
	 * 
	 * @return 成功
	 */
	@Action(value = "queryWeChatAppUserInfo", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryUserInfoWithCompany() throws FLException {

		userInfo = weChatAppService.queryUserInfo(code, encryptedData, iv, company);

		return SUCCESS;
	}

	/**
	 * 获取用户信息（使用缓存的 session_key）
	 * 
	 * @return 成功
	 */
	@Action(value = "queryWeChatAppUserInfoByCache", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryUserInfoByCache() throws FLException {

		userInfo = weChatAppService.queryUserInfo(code, encryptedData, iv);

		return SUCCESS;
	}

	/**
	 * 获取群组信息
	 * 
	 * @return 成功
	 */
	@Action(value = "queryWeChatAppGroupInfo", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryGroupInfo() throws FLException {

		groupInfo = weChatAppService.queryGroupInfo(code, encryptedData, iv);

		return SUCCESS;
	}

	/**
	 * 获取手机号信息
	 * 
	 * @return 成功
	 */
	@Action(value = "queryWeChatAppPhoneInfo", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryPhoneInfo() throws FLException {

		phoneInfo = weChatAppService.queryPhoneInfo(code, company);

		return SUCCESS;
	}

	/**
	 * 删除过期的 Session
	 * 
	 * @return 成功
	 */
	@Action(value = "deleteWeChatAppSession", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String deleteSession() {

		weChatAppService.deleteSession();

		return SUCCESS;
	}

	// Getters and Setters

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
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

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

	public WeChatUserInfoVO getUserInfo() {
		return userInfo;
	}

	public void setUserInfo(WeChatUserInfoVO userInfo) {
		this.userInfo = userInfo;
	}

	public com.fanglin.wechat.po.WeChatOpenUnionPO getWxOpenUnion() {
		return wxOpenUnion;
	}

	public void setWxOpenUnion(com.fanglin.wechat.po.WeChatOpenUnionPO wxOpenUnion) {
		this.wxOpenUnion = wxOpenUnion;
	}

	public WeChatGroupInfoVO getGroupInfo() {
		return groupInfo;
	}

	public void setGroupInfo(WeChatGroupInfoVO groupInfo) {
		this.groupInfo = groupInfo;
	}

	public WeChatPhoneInfoVO getPhoneInfo() {
		return phoneInfo;
	}

	public void setPhoneInfo(WeChatPhoneInfoVO phoneInfo) {
		this.phoneInfo = phoneInfo;
	}

}

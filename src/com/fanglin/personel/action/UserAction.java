/**
 * Title: UserAction
 * Description:
 * Copyright: Copyright (c) 2013 All rights reserved.
 * Company: BTY
 * @author bty1987
 *
 */

package com.fanglin.personel.action;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.common.vo.KeyValueVO;
import com.fanglin.communion.vo.DepartmentTypeVO;
import com.fanglin.core.action.BaseListAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Authentication;
import com.fanglin.utils.IPUtil;
import com.fanglin.personel.service.UserService;
import com.fanglin.personel.vo.UserBaseVO;
import com.fanglin.personel.vo.UserContractVO;
import com.fanglin.personel.vo.UserEducationVO;
import com.fanglin.personel.vo.UserInfoVO;
import com.fanglin.personel.vo.UserOperationVO;
import com.fanglin.personel.vo.UserVO;
import com.fanglin.system.vo.ModuleVO;
import com.fanglin.utils.SystemConfig;

@ParentPackage("base")
@Namespace("/")
@Controller
public class UserAction extends BaseListAction {

	private static final long serialVersionUID = -5295311320323779589L;

	@Autowired
	private UserService userService;

	/** 受限会话免旧密改密的短信验码(2026-12-09): verifySmsCodeForAction 验码消费不换发令牌 */
	@Autowired
	private com.fanglin.information.service.SmsCodeService smsCodeService;

	private UserVO user;

	private UserInfoVO userInfo;

	private String userId;

	private String approve;

	private String pinyinName;

	private List<KeyValueVO> autoFillKeyValue;

	private List<String> autoFillList;

	private String password;

	private String rePassword;

	// 密码加固§3.5: 新密码明文(HTTPS 下提交, 服务端强度校验后 PBKDF2 落库)
	private String newPassword;

	// 密码加固§3.7: resetPassword 响应回传随机临时密码(只给操作管理员, 不落库/不写日志)
	private String tempPassword;

	// 密码加固§3.3: updateUserForPasswordAlgo 响应回传迁移统计
	private Integer migratedCount;

	private Integer weakCount;

	private Integer remainCount;

	private DepartmentTypeVO departmentType;

	private List<Integer> uids;

	private List<UserContractVO> userContracts;

	private List<UserEducationVO> userEducations;

	private List<UserOperationVO> userOperations;

	private String redirect;

	private String imgbase;

	private ModuleVO module;

	@Action(value = "pageUser", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String pageUser() throws FLException {

		userService.pageUser(getPaging(), getFilters(), user, queryCompany());

		return SUCCESS;
	}

	@Action(value = "pageUserInfo", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String pageUserInfo() throws FLException {

		userService.pageUserInfo(getPaging(), getFilters(), queryCompany());

		return SUCCESS;
	}

	@Action(value = "pageUserByMid", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String pageUserByMid() throws FLException {

		userService.pageUserByMid(getPaging(), getFilters(), module, queryCompany());

		return SUCCESS;
	}

	@Action(value = "queryUserByLoginId", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryUserByLoginId() throws FLException {

		user = userService.queryUserByLoginId(user);

		return SUCCESS;
	}

	@Action(value = "queryUserByUserId", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryUserByUserId() throws FLException {

		user = userService.queryUserByUserId(user);

		return SUCCESS;
	}

	@Action(value = "queryUserInfoByUserId", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryUserInfoByUserId() throws FLException {

		userInfo = userService.queryUserInfoByUserId(userInfo);

		return SUCCESS;
	}

	@Action(value = "queryUserForSelfByUserId", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryUserForSelfByUserId() throws FLException {

		userInfo = new UserInfoVO(new UserVO(queryUserId()));
		userInfo = userService.queryUserForSelfByUserId(userInfo);

		return SUCCESS;
	}

	@Action(value = "queryUserByOldUserId", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryUserByOldUserId() throws FLException {

		user = userService.queryUserByOldUserId(user);

		return SUCCESS;
	}

	@Action(value = "queryUserByPinyin", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryUserByPinyin() throws FLException {

		packageUserName(userService.queryUserByPinyin(pinyinName, user, departmentType, queryCompany(), true));

		return SUCCESS;
	}

	@Action(value = "queryUserByUids", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryUserByUids() throws FLException {

		packageUserName(userService.queryUserByUids(uids));

		return SUCCESS;
	}

	@Action(value = "resetPassword", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String resetPassword() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		tempPassword = userService.resetPassword(user, queryCompany());

		return SUCCESS;
	}

	@Action(value = "addUser", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String addUser() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		userService.addUser(userInfo, userContracts, userEducations, userOperations, queryCompany(), queryUserId());

		return SUCCESS;
	}

	@Action(value = "updateUser", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String updateUser() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		userService.updateUser(userInfo, queryCompany(), queryUserId());

		return SUCCESS;
	}

	@Action(value = "updateUserForAdvance", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String updateUserForAdvance() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		if (queryUserId().equals(user.getUserId())) {
			throw new FLException(-1, "无操作权限");
		}

		userService.updateUserForAdvance(user, queryRoleId(), queryUserId());

		return SUCCESS;
	}

	@Action(value = "updateUserForPhoto", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String updateUserForPhoto() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		userService.updateUserForPhoto(user);

		return SUCCESS;
	}

	@Action(value = "quitUser", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String quitUser() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		if ("agree".equals(approve)) userService.quitUser(new UserVO(userId), queryUserId());

		return SUCCESS;
	}

	@Action(value = "tranUser", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String tranUser() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		if ("agree".equals(approve)) userService.tranUser(user, queryUserId(), queryRoleId());

		return SUCCESS;
	}

	@Action(value = "defaultPassword", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String defaultPassword() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		userService.defaultPassword(user.getUserId(), queryCompany());

		return SUCCESS;
	}

	@Action(value = "changePassword", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String changePassword() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		// 受限会话免旧密通道(2026-12-09): 免密/扫码登录的默认/弱密码账号无旧密码可输, 验码后免旧密改密。
		// 功能承载在本接口(changePassword)的原因: 它在拦截器受限白名单初版五项内, 生产运行的
		// AccessInterceptor 类必然放行——不依赖 core 白名单新项(sendSmsCode/changePasswordForRestricted)
		// 的部署到位, 与 core 版本彻底解耦。三形态按参数分流:
		//   ①sendCode=1+phone → 发登录验证码(复用 sendSmsCodeForLogin service: IP 限速+唯一绑定防枚举内建)
		//   ②code+phone+newPassword → 短信验码+免旧密改密(身份=当前令牌 resolveAuth, 手机号归属服务端校验)
		//   ③否则 → 原有旧密码改密(queryUserId+旧密 MD5 校验)

		String sendCode = request.getParameter("sendCode");

		if ("1".equals(sendCode)) {

			String sendPhone = request.getParameter("phone");

			if (sendPhone == null || !sendPhone.trim().matches("\\d{11}")) {
				throw new FLException(110021, "电话不匹配");
			}

			smsCodeService.sendSmsCodeForLogin(sendPhone.trim(), IPUtil.getIpAddr(request));

			return SUCCESS;
		}

		String code = request.getParameter("code");

		if (code != null && !code.trim().isEmpty()) {

			String phone = request.getParameter("phone");
			String newPassword = request.getParameter("newPassword");

			if (phone == null || phone.trim().isEmpty() || newPassword == null || newPassword.trim().isEmpty()) {
				throw new FLException(190041, "请提供新密码");
			}

			Authentication auth = authentication();

			if (!auth.isRestricted()) {
				throw new FLException(110050, "请使用修改密码功能或重新登录");
			}

			String userId = auth.getUserId();

			smsCodeService.verifySmsCodeForAction(userId, phone.trim(), code.trim(), IPUtil.getIpAddr(request));

			userService.updateUserForPasswordRestricted(userId, newPassword);

			return SUCCESS;
		}

		userService.checkUserForPassword(queryUserId(), password, newPassword);

		return SUCCESS;
	}

	@Action(value = "updateUserForPasswordAlgo", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String updateUserForPasswordAlgo() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		// 密码加固§3.3: 批量迁移一批(100), 响应回传本批迁移数/弱密码命中数/剩余数; operation 2317 through=0 仅系统管理员
		Map<String, Integer> migrateResult = userService.updateUserForPasswordAlgo();

		migratedCount = migrateResult.get("migrated");
		weakCount = migrateResult.get("weak");
		remainCount = Integer.valueOf(userService.countUserForPasswordAlgo());

		return SUCCESS;
	}

	@Action(value = "registUser", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String registUser() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		userService.registUser(user);

		return SUCCESS;
	}

	@Action(value = "resetUser", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String resetUser() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		userService.resetUser(user);

		return SUCCESS;
	}

	@Action(value = "authUser", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String authUser() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		redirect = userService.authUser(user);

		return SUCCESS;
	}

	@Action(value = "confirmUser", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String confirmUser() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		userService.confirmUser(user);

		return SUCCESS;
	}

	@Action(value = "signateUser", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String signateUser() throws FLException {

		userService.signateUser(user, imgbase);

		return SUCCESS;
	}

	@Action(value = "updateUserForBaseInfo", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String updateUserForBaseInfo() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		userService.updateUserForBaseInfo(userInfo);

		return SUCCESS;
	}

	@Action(value = "updateUserForProfile", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String updateUserForProfile() throws FLException {

		if (SystemConfig.getString("communion") == null) {
			throw new FLException(-1, "无操作权限");
		}

		userService.updateUserForProfile(userInfo);

		return SUCCESS;
	}

	private void packageUserName(List<UserBaseVO> users) {
		for (UserBaseVO userBaseVO : users) {
			KeyValueVO keyValueVO = new KeyValueVO();

			StringBuffer value = new StringBuffer();
			value.append(userBaseVO.getCurrentName());
			value.append("-");
			value.append(userBaseVO.getDept().getName());

			keyValueVO.setKey(userBaseVO.getUserId());
			keyValueVO.setValue(value.toString());

			getAutoFillKeyValue().add(keyValueVO);
			getAutoFillList().add(userBaseVO.getCurrentName());
		}
	}

	public UserVO getUser() {
		return user;
	}

	public void setUser(UserVO user) {
		this.user = user;
	}

	public UserInfoVO getUserInfo() {
		return userInfo;
	}

	public void setUserInfo(UserInfoVO userInfo) {
		this.userInfo = userInfo;
	}

	public List<KeyValueVO> getAutoFillKeyValue() {
		if (autoFillKeyValue == null) {
			autoFillKeyValue = new ArrayList<KeyValueVO>();
		}
		return autoFillKeyValue;
	}

	public void setAutoFillKeyValue(List<KeyValueVO> autoFillKeyValue) {
		this.autoFillKeyValue = autoFillKeyValue;
	}

	public List<String> getAutoFillList() {
		if (autoFillList == null) {
			autoFillList = new ArrayList<String>();
		}
		return autoFillList;
	}

	public void setAutoFillList(List<String> autoFillList) {
		this.autoFillList = autoFillList;
	}

	public String getPinyinName() {
		return pinyinName;
	}

	public void setPinyinName(String pinyinName) {
		this.pinyinName = pinyinName;
	}

	public String getPassword() {
		return password;
	}

	public String getRePassword() {
		return rePassword;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public void setRePassword(String rePassword) {
		this.rePassword = rePassword;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public String getTempPassword() {
		return tempPassword;
	}

	public void setTempPassword(String tempPassword) {
		this.tempPassword = tempPassword;
	}

	public Integer getMigratedCount() {
		return migratedCount;
	}

	public void setMigratedCount(Integer migratedCount) {
		this.migratedCount = migratedCount;
	}

	public Integer getWeakCount() {
		return weakCount;
	}

	public void setWeakCount(Integer weakCount) {
		this.weakCount = weakCount;
	}

	public Integer getRemainCount() {
		return remainCount;
	}

	public void setRemainCount(Integer remainCount) {
		this.remainCount = remainCount;
	}

	public DepartmentTypeVO getDepartmentType() {
		return departmentType;
	}

	public void setDepartmentType(DepartmentTypeVO departmentType) {
		this.departmentType = departmentType;
	}

	public List<Integer> getUids() {
		return uids;
	}

	public void setUids(List<Integer> uids) {
		this.uids = uids;
	}

	public List<UserContractVO> getUserContracts() {
		return userContracts;
	}

	public void setUserContracts(List<UserContractVO> userContracts) {
		this.userContracts = userContracts;
	}

	public List<UserEducationVO> getUserEducations() {
		return userEducations;
	}

	public void setUserEducations(List<UserEducationVO> userEducations) {
		this.userEducations = userEducations;
	}

	public List<UserOperationVO> getUserOperations() {
		return userOperations;
	}

	public void setUserOperations(List<UserOperationVO> userOperations) {
		this.userOperations = userOperations;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getApprove() {
		return approve;
	}

	public void setApprove(String approve) {
		this.approve = approve;
	}

	public String getRedirect() {
		return redirect;
	}

	public void setRedirect(String redirect) {
		this.redirect = redirect;
	}

	public String getImgbase() {
		return imgbase;
	}

	public void setImgbase(String imgbase) {
		this.imgbase = imgbase;
	}

	public ModuleVO getModule() {
		return module;
	}

	public void setModule(ModuleVO module) {
		this.module = module;
	}

}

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
import java.util.HashSet;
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
import com.fanglin.personel.po.UserPO;
import com.fanglin.personel.service.UserService;
import com.fanglin.personel.vo.UserBaseVO;
import com.fanglin.personel.vo.UserContractVO;
import com.fanglin.personel.vo.UserEducationVO;
import com.fanglin.personel.vo.UserInfoVO;
import com.fanglin.personel.vo.UserKeyValueVO;
import com.fanglin.personel.vo.UserOperationVO;
import com.fanglin.personel.vo.UserTypeVO;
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

	private List<Short> types; // 人员类型: 0人员 1厂商 4驻店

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

		// 同时查多种类型时在名称后标注类型
		boolean showType = types != null && new HashSet<Short>(types).size() > 1;

		for (UserTypeVO userTypeVO : userService.queryUserByPinyin(pinyinName, user, departmentType, queryCompany(), true, types)) {

			UserKeyValueVO keyValueVO = new UserKeyValueVO();

			StringBuffer value = new StringBuffer();
			value.append(userTypeVO.getCurrentName());
			value.append("-");
			value.append(userTypeVO.getDept().getName());

			if (showType) {
				value.append(userTypeVO.getType() == UserPO.TYPE_SUPPLIER_INT ? "（厂商）" : userTypeVO.getType() == UserPO.TYPE_INSTORER_INT ? "（驻店）" : "（人员）");
			}

			keyValueVO.setKey(userTypeVO.getUserId());
			keyValueVO.setValue(value.toString());
			keyValueVO.setType(userTypeVO.getType());

			getAutoFillKeyValue().add(keyValueVO);
			getAutoFillList().add(userTypeVO.getCurrentName());
		}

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

	public List<Short> getTypes() {
		return types;
	}

	public void setTypes(List<Short> types) {
		this.types = types;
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

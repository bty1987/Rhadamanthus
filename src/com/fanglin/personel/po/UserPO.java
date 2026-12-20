/**
 * Title: UserPO
 * Description:
 * Copyright: Copyright (c) 2013 All rights reserved.
 * Company: BTY
 * @author bty1987
 *
 */

package com.fanglin.personel.po;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Arrays;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.fanglin.communion.po.DepartmentPO;
import com.fanglin.communion.po.DutyPO;
import com.fanglin.communion.vo.DepartmentTypeVO;
import com.fanglin.communion.vo.DepartmentVO;
import com.fanglin.core.security.SensitiveDataHelper;
import com.fanglin.personel.vo.UserBaseVO;
import com.fanglin.personel.vo.UserVO;
import com.fanglin.system.po.RolePO;
import com.fanglin.utils.BeanUtil;

@Entity
@Table(name = "user", catalog = "communion")
public class UserPO implements Serializable {

	private static final long serialVersionUID = -7041891388073738568L;

	public static final String SUPER_USERID_STR = "root";

	public static final short ISLOGIN_NOT_INT = 0;

	public static final short ISLOGIN_FIP_INT = 1;

	public static final short ISLOGIN_FS_INT = 2;

	public static final short EXTRANET_NONE_INT = 0;

	public static final short EXTRANET_MAC_INT = 1;

	public static final short EXTRANET_IP_INT = 2;

	public static final short EXTRANET_QCODE_INT = 4;

	public static final short EXTRANET_WEB_INT = 8;

	public static final short EXTRANET_PC_INT = 16;

	public static final short FREEDOM_TIMEOUT_INT = 1;

	public static final short FREEDOM_ROLLCALL_INT = 2;

	public static final short FREEDOM_REQUEST_AUTH_INT = 4;

	public static final short STATUS_ONJOB_INT = 0;

	public static final short STATUS_OFFJOB_INT = 1;

	public static final short STATUS_KEEPJOB_INT = 2;

	public static final short ISUPDATE_INIT_INT = 0;

	public static final short ISUPDATE_UPDATE_INT = 1;

	public static final short ISUPDATE_ADD_INT = 2;

	public static final short TYPE_USER_INT = 0;

	public static final short TYPE_SUPPLIER_INT = 1;

	public static final short TYPE_MERCHANT_INT = 2;

	public static final short TYPE_AVENGER_INT = 3;

	public static final short TYPE_INSTORER_INT = 4;

	public static final short TYPE_WORKER_INT = 5;

	public static final short AUTH_STATUS_INIT_INT = 0;

	public static final short AUTH_STATUS_AUTH_INT = 1;

	private int uid;

	private String userId;

	private String oldUserId;

	private short type;

	private RolePO role;

	private DepartmentPO dept;

	private int company;

	private String loginId;

	private String password;

	// 密码加固(PASSWORD_LOGIN_HARDENING_PLAN §3.1): 0=旧MD5, 1=PBKDF2(MD5)
	private int pwdalgo;

	// PBKDF2 盐(hex大写32字符)
	private String pwdsalt;

	// 1=必须先改密(弱密码/默认密码/临时密码)
	private int pwdreset;

	// 临时密码过期时间(空=不过期)
	private Timestamp pwdexpire;

	private String userName;

	private String pinYin;

	private String currentName;

	private short status;

	private DutyPO duty;

	private String gender;

	private String identity;

	private String phone;

	private String userPhoto;

	private short isLogin;

	private short extranet;

	private short freedom;

	private short isUpdate;

	private String identityPathF;

	private String identityPathB;

	private short authStatus;

	private String authUrl;

	private String signNo;

	private Short provider; // 电子签厂商：1=法大大 2=e签宝（见 ElecsignProvider），存量默认1

	private String token;

	public UserPO() {
		super();
	}

	public UserPO(int uid) {
		super();
		this.uid = uid;
	}

	public UserPO(String userId) {
		this.userId = userId;
	}

	public UserPO(DutyPO duty) {
		super();
		this.duty = duty;
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "uId")
	public int getUid() {
		return uid;
	}

	public void setUid(int uid) {
		this.uid = uid;
	}

	@Column(name = "userId")
	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	@Column(name = "oldUserId")
	public String getOldUserId() {
		return oldUserId;
	}

	public void setOldUserId(String oldUserId) {
		this.oldUserId = oldUserId;
	}

	@Column(name = "type")
	public short getType() {
		return type;
	}

	public void setType(short type) {
		this.type = type;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "roleId", referencedColumnName = "rid", nullable = false)
	public RolePO getRole() {
		return role;
	}

	public void setRole(RolePO role) {
		this.role = role;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "deptId", referencedColumnName = "did", nullable = false)
	public DepartmentPO getDept() {
		return dept;
	}

	public void setDept(DepartmentPO dept) {
		this.dept = dept;
	}

	@Column(name = "loginId")
	public String getLoginId() {
		return loginId;
	}

	public void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	@Column(name = "password")
	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	@Column(name = "pwdalgo")
	public int getPwdalgo() {
		return pwdalgo;
	}

	public void setPwdalgo(int pwdalgo) {
		this.pwdalgo = pwdalgo;
	}

	@Column(name = "pwdsalt")
	public String getPwdsalt() {
		return pwdsalt;
	}

	public void setPwdsalt(String pwdsalt) {
		this.pwdsalt = pwdsalt;
	}

	@Column(name = "pwdreset")
	public int getPwdreset() {
		return pwdreset;
	}

	public void setPwdreset(int pwdreset) {
		this.pwdreset = pwdreset;
	}

	@Column(name = "pwdexpire")
	public Timestamp getPwdexpire() {
		return pwdexpire;
	}

	public void setPwdexpire(Timestamp pwdexpire) {
		this.pwdexpire = pwdexpire;
	}

	@Column(name = "userName")
	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	@Column(name = "pinYin")
	public String getPinYin() {
		return pinYin;
	}

	public void setPinYin(String pinYin) {
		this.pinYin = pinYin;
	}

	@Column(name = "currentName")
	public String getCurrentName() {
		return currentName;
	}

	public void setCurrentName(String currentName) {
		this.currentName = currentName;
	}

	@Column(name = "status")
	public short getStatus() {
		return status;
	}

	public void setStatus(short status) {
		this.status = status;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "did", referencedColumnName = "did", nullable = false)
	public DutyPO getDuty() {
		return duty;
	}

	public void setDuty(DutyPO duty) {
		this.duty = duty;
	}

	@Column(name = "gender")
	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	@Column(name = "identity")
	public String getIdentity() {
		return identity;
	}

	public void setIdentity(String identity) {
		this.identity = identity;
	}

	@Column(name = "phone")
	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	@Column(name = "userPhoto")
	public String getUserPhoto() {
		return userPhoto;
	}

	public void setUserPhoto(String userPhoto) {
		this.userPhoto = userPhoto;
	}

	@Column(name = "isLogin")
	public short getIsLogin() {
		return isLogin;
	}

	public void setIsLogin(short isLogin) {
		this.isLogin = isLogin;
	}

	@Column(name = "company")
	public int getCompany() {
		return company;
	}

	public void setCompany(int company) {
		this.company = company;
	}

	@Column(name = "extranet")
	public short getExtranet() {
		return extranet;
	}

	public void setExtranet(short extranet) {
		this.extranet = extranet;
	}

	@Column(name = "freedom")
	public short getFreedom() {
		return freedom;
	}

	public void setFreedom(short freedom) {
		this.freedom = freedom;
	}

	@Column(name = "isUpdate")
	public short getIsUpdate() {
		return isUpdate;
	}

	public void setIsUpdate(short isUpdate) {
		this.isUpdate = isUpdate;
	}

	@Column(name = "identityPathF")
	public String getIdentityPathF() {
		return identityPathF;
	}

	public void setIdentityPathF(String identityPathF) {
		this.identityPathF = identityPathF;
	}

	@Column(name = "identityPathB")
	public String getIdentityPathB() {
		return identityPathB;
	}

	public void setIdentityPathB(String identityPathB) {
		this.identityPathB = identityPathB;
	}

	@Column(name = "authStatus")
	public short getAuthStatus() {
		return authStatus;
	}

	public void setAuthStatus(short authStatus) {
		this.authStatus = authStatus;
	}

	@Column(name = "authUrl")
	public String getAuthUrl() {
		return authUrl;
	}

	public void setAuthUrl(String authUrl) {
		this.authUrl = authUrl;
	}

	@Column(name = "signNo")
	public String getSignNo() {
		return signNo;
	}

	public void setSignNo(String signNo) {
		this.signNo = signNo;
	}

	@Column(name = "provider")
	public Short getProvider() {
		return provider;
	}

	public void setProvider(Short provider) {
		this.provider = provider;
	}

	@Column(name = "token")
	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	/**
	 * 转基础用户 VO: 复用 UserBaseVO.ptv(UserPO)(排除 role/password/identity, 部门岗位级联, 手机号解密)
	 */
	public UserBaseVO ptv(UserBaseVO userBaseVO) {

		return userBaseVO.ptv(this);
	}

	public UserVO ptv(UserVO userVO) {

		BeanUtil.copyProperties(this, userVO, Arrays.asList("role", "dept", "duty", "password", "company", "phone", "identity"));
		if (getPhone() != null) userVO.setPhone(SensitiveDataHelper.decrypt(getPhone()));
		if (getIdentity() != null) userVO.setIdentity(SensitiveDataHelper.decrypt(getIdentity()));

		if (getDuty() != null && userVO.getDuty() != null) {
			if (getDuty().getDepartmentType() != null) userVO.getDuty().setDepartmentType(new DepartmentTypeVO());
			getDuty().ptv(userVO.getDuty());
		}

		if (getRole() != null && userVO.getRole() != null) getRole().ptv(userVO.getRole());

		if (getDept() != null && userVO.getDept() != null) {
			if (getDept().getFatherDept() != null) userVO.getDept().setFatherDept(new DepartmentVO());
			if (getDept().getType() != null) userVO.getDept().setType(new DepartmentTypeVO());
			getDept().ptv(userVO.getDept());
		}

		return userVO;
	}

}

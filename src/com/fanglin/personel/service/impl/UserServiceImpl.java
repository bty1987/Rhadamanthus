/**
 * Title: UserServiceImpl
 * Description:
 * Copyright: Copyright (c) 2013 All rights reserved.
 * Company: BTY
 * @author bty1987
 *
 */

package com.fanglin.personel.service.impl;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSONObject;
import com.fanglin.common.po.CountingPO;
import com.fanglin.common.service.CountingService;
import com.fanglin.communion.dao.DepartmentDao;
import com.fanglin.communion.dao.DepartmentTypeDao;
import com.fanglin.communion.dao.DutyDao;
import com.fanglin.communion.po.DepartmentPO;
import com.fanglin.communion.po.DutyPO;
import com.fanglin.communion.vo.DepartmentTypeVO;
import com.fanglin.communion.vo.DepartmentVO;
import com.fanglin.communion.vo.DutyVO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.AESHelper;
import com.fanglin.core.security.PasswordHasher;
import com.fanglin.core.security.SecurityCodeHelper;
import com.fanglin.core.security.SecurityCodeHelper.SecurityCodeLevel;
import com.fanglin.core.security.SensitiveDataHelper;
import com.fanglin.core.vo.Filter;
import com.fanglin.elecsign.enums.ElecsignProvider;
import com.fanglin.elecsign.enums.ElecsignScene;
import com.fanglin.elecsign.router.ElecsignRouter;
import com.fanglin.elecsign.service.ElecsignService;
import com.fanglin.personel.dao.DutmentDao;
import com.fanglin.personel.dao.UserCompanyDao;
import com.fanglin.personel.dao.UserContractDao;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.dao.UserEducationDao;
import com.fanglin.personel.dao.UserInfoDao;
import com.fanglin.personel.dao.UserOperationDao;
import com.fanglin.personel.dao.UserRoleDao;
import com.fanglin.personel.po.DutmentPO;
import com.fanglin.personel.po.UserContractPO;
import com.fanglin.personel.po.UserEducationPO;
import com.fanglin.personel.po.UserExperiencePO;
import com.fanglin.personel.po.UserInfoPO;
import com.fanglin.personel.po.UserOperationPO;
import com.fanglin.personel.po.UserPO;
import com.fanglin.personel.po.UserRolePO;
import com.fanglin.personel.service.UserService;
import com.fanglin.personel.vo.UserBaseVO;
import com.fanglin.personel.vo.UserContractVO;
import com.fanglin.personel.vo.UserEducationVO;
import com.fanglin.personel.vo.UserInfoVO;
import com.fanglin.personel.vo.UserOperationVO;
import com.fanglin.personel.vo.UserTypeVO;
import com.fanglin.personel.vo.UserVO;
import com.fanglin.system.dao.CompanyDao;
import com.fanglin.system.dao.RoleDao;
import com.fanglin.system.dao.SystemConfigDao;
import com.fanglin.system.po.CompanyPO;
import com.fanglin.system.po.RolePO;
import com.fanglin.system.po.SystemConfigPO;
import com.fanglin.system.service.impl.CompanyServiceImpl;
import com.fanglin.system.vo.ModuleVO;
import com.fanglin.system.vo.RoleVO;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.Paging;
import com.fanglin.utils.PinYin4Util;
import com.fanglin.utils.SystemConfig;

@Service("userService")
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

	/** 密码算法批量迁移每批行数: 每行 PBKDF2 10万轮约 50~100ms, 100 行/批控制单请求在 nginx 60s 超时内 */
	private static final int MIGRATE_BATCH_SIZE = 100;

	protected Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ElecsignRouter elecsignRouter;
	@Autowired
	private CompanyDao companyDao;
	@Autowired
	private com.fanglin.factory.service.AuthRevokeService authRevokeService;

	@Autowired
	private UserDao userDao;

	@Autowired
	private UserInfoDao userInfoDao;

	@Autowired
	private DepartmentDao departmentDao;

	@Autowired
	private DutyDao dutyDao;

	@Autowired
	private RoleDao roleDao;

	@Autowired
	private UserRoleDao userRoleDao;

	@Autowired
	private UserCompanyDao userCompanyDao;

	@Autowired
	private CountingService countingService;

	@Autowired
	private SystemConfigDao systemConfigDao;

	@Autowired
	private DepartmentTypeDao departmentTypeDao;

	@Autowired
	private DutmentDao dutmentDao;

	@Autowired
	private UserInfoDao userExperienceDao;

	@Autowired
	private UserContractDao userContractDao;

	@Autowired
	private UserEducationDao userEducationDao;

	@Autowired
	private UserOperationDao userOperationDao;

	@Override
	public void pageUser(Paging paging, List<Filter> filters, UserVO userVO, Integer company) throws FLException {

		if (userVO != null && userVO.getDuty() != null) {
			filters.add(new Filter("duty.name", userVO.getDuty().getName(), "eq"));
		}

		List<UserPO> userPOs = userDao.pageUser(paging, filters, company);
		List<UserVO> userVOs = new ArrayList<UserVO>();

		for (UserPO userPO : userPOs) {
			userVOs.add(userPO.ptv(new UserVO(new RoleVO(), new DepartmentVO(), new DutyVO())));
		}

		paging.setData(userVOs);
	}

	@Override
	public void pageUserInfo(Paging paging, List<Filter> filters, Integer company) throws FLException {

		if (filters.size() == 0) return;

		List<UserInfoPO> userInfoPOs = userInfoDao.pageUserInfo(paging, filters, company);
		List<UserInfoVO> userInfoVOs = new ArrayList<UserInfoVO>();

		for (UserInfoPO userInfoPO : userInfoPOs) {

			UserInfoVO userInfoVO = new UserInfoVO();

			BeanUtil.copyProperties(userInfoPO, userInfoVO, Arrays.asList("user", "fangliner"));

			UserVO userVO = userInfoPO.getUser().ptv(new UserVO(new RoleVO(), new DepartmentVO(), new DutyVO()));
			userVO.setIdentity(SensitiveDataHelper.decrypt(userInfoPO.getUser().getIdentity()));
			userInfoVO.setUser(userVO);

			if (userInfoPO.getFangliner() != null) {
				userInfoVO.setFangliner(userInfoPO.getFangliner().ptv(new UserVO(new RoleVO(), new DepartmentVO(), new DutyVO())));
			}

			userInfoVOs.add(userInfoVO);
		}

		paging.setData(userInfoVOs);
	}

	@Override
	public void pageUserByMid(Paging paging, List<Filter> filters, ModuleVO moduleVO, Integer company) throws FLException {

		List<UserPO> userPOs = userDao.pageUserByMid(paging, filters, moduleVO.getMid(), company);
		List<UserVO> userVOs = new ArrayList<UserVO>();

		for (UserPO userPO : userPOs) {
			userVOs.add(userPO.ptv(new UserVO(new RoleVO(), new DepartmentVO(), new DutyVO())));
		}

		paging.setData(userVOs);
	}

	@Override
	public UserVO queryUserByLoginId(UserVO userVO) throws FLException {

		UserPO userPO = userDao.queryUserByLoginId(userVO.getLoginId());

		if (userPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		if (userPO != null && !userPO.getRole().getNo().equals(RolePO.SUPER_NO_STR)) {
			userVO = userPO.ptv(new UserVO(new RoleVO(), new DepartmentVO(), new DutyVO()));
		}

		return userVO;
	}

	@Override
	public UserVO queryUserByUserId(UserVO userVO) throws FLException {

		UserPO userPO = userDao.queryUserByUserId(userVO.getUserId());

		if (userPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		CompanyPO companyPO = companyDao.get(userPO.getCompany());

		if (companyPO == null) {
			throw new FLException(230015, "公司不存在");
		}

		userVO = userPO.ptv(new UserVO(new RoleVO(), new DepartmentVO(), new DutyVO()));

		userVO.setCompanys(companyPO.getName());
		userVO.setCompanyNo(CompanyServiceImpl.encode(companyPO.getCid()));

		return userVO;
	}

	@Override
	public UserInfoVO queryUserInfoByUserId(UserInfoVO userInfoVO) throws FLException {

		UserVO userVO = userInfoVO.getUser();

		UserInfoPO userInfoPO = userInfoDao.queryUserInfoByUserId(userVO.getUserId());

		if (userInfoPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		CompanyPO companyPO = companyDao.get(userInfoPO.getUser().getCompany());

		if (companyPO == null) {
			throw new FLException(230015, "公司不存在");
		}
		BeanUtil.copyProperties(userInfoPO, userInfoVO, Arrays.asList("user", "fangliner"));

		if (userInfoPO.getFangliner() != null) {
			userInfoVO.setFangliner(userInfoPO.getFangliner().ptv(new UserVO(new RoleVO(), new DepartmentVO(), new DutyVO())));
		}

		userInfoVO.setUser(userInfoPO.getUser().ptv(new UserVO(new RoleVO(), new DepartmentVO(), new DutyVO())));
		userInfoVO.getUser().setCompanys(companyPO.getName());
		userInfoVO.getUser().setIdentity(SensitiveDataHelper.decrypt(userInfoPO.getUser().getIdentity()));

		return userInfoVO;
	}

	@Override
	public UserInfoVO queryUserForSelfByUserId(UserInfoVO userInfoVO) throws FLException {

		UserVO userVO = userInfoVO.getUser();

		UserInfoPO userInfoPO = userInfoDao.queryUserInfoByUserId(userVO.getUserId());

		if (userInfoPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		BeanUtil.copyProperties(userInfoPO, userInfoVO, Arrays.asList("user", "fangliner"));

		UserPO userPO = userInfoPO.getUser();

		userInfoVO.setUser(userPO.ptv(new UserVO(new RoleVO(), new DepartmentVO(), new DutyVO())));

		if (userInfoPO.getFangliner() != null) {
			userInfoVO.setFangliner(userInfoPO.getFangliner().ptv(new UserVO(new RoleVO(), new DepartmentVO(), new DutyVO())));
		}

		try {
			userInfoVO.getUser().setCompanys(AESHelper.encrypt(FormatUtil.encodeCompany(userPO.getCompany()), SystemConfig.getString("encryptKey"), SystemConfig.getString("encryptIv")));
		} catch (Exception e) {
			throw new FLException(230015, "公司不存在");
		}

		userInfoVO.getUser().setIdentity(SensitiveDataHelper.decrypt(userPO.getIdentity()));

		// 密码加固§3.4: 首页强制改密引导改读 pwdreset(默认/弱/临时密码均由登录链与迁移链置位), 不再每次加载首页算一次 PBKDF2;
		// 覆盖弱密码/临时密码账号(原仅判默认密码, 受限令牌账号首页无引导)
		if (userPO.getPwdreset() == 1 && userPO.getIsLogin() != UserPO.ISLOGIN_NOT_INT) {
			userInfoVO.getUser().setPassword("resetPassword");
		}

		return userInfoVO;
	}

	@Override
	public UserVO queryUserByOldUserId(UserVO userVO) throws FLException {

		UserPO userPO = userDao.queryUserByOldUserId(userVO.getOldUserId());

		if (userPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		userVO = userPO.ptv(new UserVO(new RoleVO(), new DepartmentVO(), new DutyVO()));

		return userVO;
	}

	@Override
	public List<UserBaseVO> queryUserByPinyin(String pinyinName, UserVO userVO, DepartmentTypeVO departmentType, Integer company) throws FLException {
		return queryUserByPinyin(pinyinName, userVO, departmentType, company, false);
	}

	@Override
	public List<UserBaseVO> queryUserByPinyin(String pinyinName, UserVO userVO, DepartmentTypeVO departmentType, Integer company, Boolean all) throws FLException {
		return new ArrayList<UserBaseVO>(queryUserByPinyin(pinyinName, userVO, departmentType, company, all, null));
	}

	@Override
	public List<UserTypeVO> queryUserByPinyin(String pinyinName, UserVO userVO, DepartmentTypeVO departmentType, Integer company, Boolean all, List<Short> types) throws FLException {

		Set<Short> userTypes = new LinkedHashSet<Short>();

		if (types != null) {
			for (Short type : types) {

				if (type == null) continue;

				// 其余类型(如2机器/集成服务账号)不对联想接口开放
				if (type != UserPO.TYPE_USER_INT && type != UserPO.TYPE_SUPPLIER_INT && type != UserPO.TYPE_INSTORER_INT) {
					throw new FLException(190017, "人员类型不支持");
				}

				userTypes.add(type);
			}
		}

		if (userTypes.isEmpty()) {
			userTypes.add(UserPO.TYPE_USER_INT);
		}

		CompanyPO companyPO = null;

		if (company != null) {
			companyPO = companyDao.get(company);
		}

		if (SystemConfig.getInt("multicompany", 0) == 0 && all) {
			company = null;
		}

		List<UserTypeVO> userTypeVOs = new ArrayList<UserTypeVO>();

		if (userVO.getStatus() == null) {
			userVO.setStatus(UserPO.STATUS_ONJOB_INT);
		}

		int dtid = 0;

		if (departmentType != null && departmentType.getName() != null && departmentType.getName().length() != 0) {
			dtid = departmentTypeDao.queryDepartmentTypeByName(departmentType.getName()).getDtid();
		}

		Integer did = null;

		if (userVO.getDept() != null && userVO.getDept().getDid() != null) {
			did = userVO.getDept().getDid();
		}

		Integer rid = null;

		if (userVO.getDept() != null && userVO.getDept().getFatherDept() != null && userVO.getDept().getFatherDept().getDid() != null) {
			rid = userVO.getDept().getFatherDept().getDid();
		}

		// 分类型各查一次, 避免条数上限被某一类型占满
		for (Short type : userTypes) {

			List<UserPO> userPOs = userDao.pageUserByPinyin(new Paging(0, 10), pinyinName, userVO.getStatus(), company, dtid, did, rid, type, userTypes.size() > 1);

			for (UserPO userPO : userPOs) {

				UserTypeVO userTypeVO = new UserTypeVO(new DutyVO(), new DepartmentVO(new DepartmentVO()));

				userTypeVO.ptv(userPO, companyPO.getName());
				userTypeVO.setType(type);

				userTypeVOs.add(userTypeVO);
			}
		}

		return userTypeVOs;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public UserVO validateUser(String loginId, String password) throws FLException {

		UserPO userPO = userDao.queryUserByLoginId(loginId);
		UserVO userVO = null;

		if (userPO == null) return userVO;

		if (userPO.getStatus() != UserPO.STATUS_ONJOB_INT) return userVO;

		// 临时密码过期 → 按密码错误处理(不提示过期细节防探测, doLogin 侧记登录日志)
		if (userPO.getPwdexpire() != null && userPO.getPwdexpire().getTime() < System.currentTimeMillis()) return userVO;

		// 密码加固(PASSWORD_LOGIN_HARDENING_PLAN §3.2): algo=1 只走 PBKDF2 比对(库值==提交值分支已废除, 堵 pass-the-hash);
		// algo=0 存量行走 MD5 比对
		if (!PasswordHasher.verify(userPO.getPwdalgo(), userPO.getPwdsalt(), userPO.getPassword(), password)) return userVO;

		// 弱密码检测(每次登录成功, 仅查内存清单无额外开销): 命中即置 pwdreset=1 强制改密;
		// 必须在登录链做, 否则"先发版观察1天"期间登录即升级的弱密码账号已成 algo=1, 批量迁移再也比对不到
		if (userPO.getPwdreset() != 1 && PasswordHasher.isWeak(PasswordHasher.normalize(password))) {
			userPO.setPwdreset(1);
			userDao.update(userPO);
		}

		// 登录即迁移: algo=0 命中当场升级 algo=1(批量迁移的兜底)
		if (userPO.getPwdalgo() != PasswordHasher.ALGO_PBKDF2_INT) {

			String salt = PasswordHasher.newSalt();

			userPO.setPwdsalt(salt);
			userPO.setPassword(PasswordHasher.hash(PasswordHasher.normalize(password), salt));
			userPO.setPwdalgo(PasswordHasher.ALGO_PBKDF2_INT);

			userDao.update(userPO);
		}

		userVO = new UserVO(new RoleVO(), new DepartmentVO(), new DutyVO());

		BeanUtil.copyProperties(userPO, userVO, Arrays.asList("role", "dept", "duty", "password", "identity", "company"));
		BeanUtil.copyProperties(userPO.getRole(), userVO.getRole(), Arrays.asList("creater"));

		SystemConfigPO defaultPassword = systemConfigDao.querySystemConfig("password", userPO.getCompany());

		// 默认密码判定改走 verify(不再直接比较MD5串); 命中即置 pwdreset=1 服务端强制改密(幂等)
		if (PasswordHasher.verify(userPO.getPwdalgo(), userPO.getPwdsalt(), userPO.getPassword(), defaultPassword == null ? "helloworld" : defaultPassword.getValue()) && userPO.getIsLogin() != UserPO.ISLOGIN_NOT_INT) {

			userVO.setPassword("resetPassword");

			if (userPO.getPwdreset() != 1) {
				userPO.setPwdreset(1);
				userDao.update(userPO);
			}
		}

		// pwdreset=1 由 doLogin 签发受限令牌(仅限改密)
		userVO.setPwdreset(userPO.getPwdreset() == 1 ? Boolean.TRUE : Boolean.FALSE);

		userVO.setCompanys(String.valueOf(userPO.getCompany()));

		return userVO;
	}

	@Override
	public List<UserBaseVO> queryUserByUids(List<Integer> uids) throws FLException {

		List<UserBaseVO> userBaseVOs = new ArrayList<UserBaseVO>();

		List<UserPO> userPOs = userDao.queryUserByUids(uids);

		for (UserPO userPO : userPOs) {
			userBaseVOs.add(new UserBaseVO(new DutyVO(), new DepartmentVO()).ptv(userPO));
		}

		return userBaseVOs;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void addUser(UserInfoVO userInfoVO, List<UserContractVO> userContractVOs, List<UserEducationVO> userEducationVOs, List<UserOperationVO> userOperationVOs, int company, String userId) throws FLException {

		CompanyPO companyPO = companyDao.get(company);

		if (companyPO == null) {
			throw new FLException(230015, "公司不存在");
		}

		SystemConfigPO userlimit = systemConfigDao.querySystemConfig("userlimit", company);

		if (userDao.countUserByCompany(company) >= (userlimit == null ? 100 : Integer.valueOf(userlimit.getValue()))) {
			throw new FLException(190035, "人员数已达上限, 公司上限");
		}

		UserVO userVO = userInfoVO.getUser();
		List<UserPO> userPOs = userDao.queryUserByPhoneAIdent(userVO.getPhone(), userVO.getIdentity());

		if (userPOs.size() > 0) {
			throw new FLException(190006, "人员已存在");
		}

		UserPO userPO = userDao.queryUserByLoginId(userVO.getLoginId());

		if (userPO != null) {
			throw new FLException(190013, "登录名已存在");
		}

		// 邮箱查重(190039): 空值=清空邮箱放行,重复邮箱致企业大学唯一性冲突
		if (userInfoVO.getEmail() != null && !userInfoVO.getEmail().trim().isEmpty() && userInfoDao.countUserInfoByEmail(userInfoVO.getEmail().trim(), null) > 0) {
			throw new FLException(190039, "邮箱已被占用");
		}

		DepartmentPO departmentPO = departmentDao.get(userVO.getDept().getDid());

		if (departmentPO == null) {
			throw new FLException(310002, "部门不可添加人员");
		}

		if (departmentPO.getFatherDept() == null) {
			throw new FLException(310002, "部门不可添加人员");
		}

		if (departmentPO.getIsdet() == DepartmentPO.ISDET_DETMENT_INT && departmentPO.getLimit() < userDao.countUserByDeptId(departmentPO.getDid())) {
			throw new FLException(190037, "人员数量已达上限, 部门上限");
		}

		DutmentPO dutmentPO = dutmentDao.queryDutmentByDids(userInfoVO.getUser().getDept().getDid(), userInfoVO.getUser().getDuty().getDid());

		if (departmentPO.getIsdet() == DepartmentPO.ISDET_DETMENT_INT && dutmentPO != null) {

			if (dutmentPO.getNum() >= dutmentPO.getLimit()) {
				throw new FLException(190038, "人员数量已达上限, 定岗上限");
			}

			dutmentPO.setNum(dutmentPO.getNum() + 1);

			dutmentDao.update(dutmentPO);
		}

		SystemConfigPO visitor = systemConfigDao.querySystemConfig("visitor"); // 游客角色ID

		if (visitor == null) {
			throw new FLException(230010, "角色不存在");
		}

		userPO = new UserPO();

		SystemConfigPO password = systemConfigDao.querySystemConfig("password", company);

		int count = countingService.queryCountingByTypeDate(CountingPO.TYPE_USER_INT, CountingPO.COUNTING_DATE_SILNLE_STR, company);

		StringBuffer _userId = new StringBuffer();
		_userId.append(SystemConfig.getInt("multicompany", 0) != 0 ? String.format("%sU-", companyPO.getShortname()) : "FL-");
		_userId.append(FormatUtil.fillZero(count, "00000"));

		userPO.setUserId(_userId.toString());

		userPO.setGender(String.valueOf(userInfoVO.getGender()).equals("0") ? "女" : "男");

		// 密码加固: 新建账号默认密码 PBKDF2 落库 + 置 pwdreset=1(默认密码账号服务端强制改密)
		String salt = PasswordHasher.newSalt();
		userPO.setPwdsalt(salt);
		userPO.setPassword(PasswordHasher.hash(PasswordHasher.normalize(password == null ? "helloworld" : password.getValue()), salt));
		userPO.setPwdalgo(PasswordHasher.ALGO_PBKDF2_INT);
		userPO.setPwdreset(1);
		userPO.setPwdexpire(null);

		userPO.setLoginId(userVO.getLoginId());

		RolePO rolePO = new RolePO(Integer.valueOf(visitor.getValue()));
		userPO.setRole(rolePO);

		userPO.setIsLogin(UserPO.ISLOGIN_NOT_INT);
		// D9(2026-12-19): 入职默认收窄为仅 QCODE(扫码免登主路径)——WEB 位=免登换票授权(D8 闸)默认不给, PC 位无消费方, 需要时由管理员按需置位
		userPO.setExtranet(UserPO.EXTRANET_QCODE_INT);
		userPO.setType(UserPO.TYPE_USER_INT);
		userPO.setCompany(company);

		BeanUtil.copyProperties(userVO, userPO, Arrays.asList("role", "dept", "duty", "uId", "userId", "loginId", "password", "role", "isLogin", "company", "extranet", "phone", "identity"));
		userPO.setPhone(SensitiveDataHelper.encrypt(userVO.getPhone()));
		userPO.setIdentity(SensitiveDataHelper.encrypt(userVO.getIdentity()));

		userPO.setDept(departmentPO);

		userPO.setDuty(dutyDao.get(userVO.getDuty().getDid()));

		userPO.setPinYin(PinYin4Util.getPinyin(userVO.getCurrentName()).get(0));

		userPO.setIsUpdate(UserPO.ISUPDATE_ADD_INT);

		userDao.save(userPO);

		UserPO operator = userDao.queryUserByUserId(userId);

		userRoleDao.save(new UserRolePO(userPO.getUid(), userPO.getRole(), operator));

		userVO.setUid(userPO.getUid());

		UserInfoPO userInfoPO = new UserInfoPO();

		BeanUtil.copyProperties(userInfoVO, userInfoPO, Arrays.asList("user", "fangliner"));

		if (userInfoVO.getFangliner().getUserId() != null) {
			UserPO fangliner = userDao.queryUserByUserId(userInfoVO.getFangliner().getUserId());
			userInfoPO.setFangliner(fangliner);
		}

		userInfoPO.setUser(userPO);
		userInfoPO.setHireTime(DateUtil.getDateToTimestamp(new Date()));

		userInfoDao.save(userInfoPO);

		UserExperiencePO userExperiencePO = new UserExperiencePO();

		userExperiencePO.setUid(userPO.getUid());
		userExperiencePO.setType("入职");
		userExperiencePO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
		userExperiencePO.setOperateTime(userVO.getOperateTime() != null ? userVO.getOperateTime() : DateUtil.getDateToTimestamp(new Date()));
		userExperiencePO.setComment(String.format("公司:%s, 部门:%s, 职位:%s. ", companyPO.getName(), userPO.getDept().getName(), dutyDao.get(userPO.getDuty().getDid()).getName()));
		userExperiencePO.setOperator(operator);

		userExperiencePO.setTcid(companyPO.getCid());
		userExperiencePO.setTdid(userPO.getDept().getDid());
		userExperiencePO.setTrid(rolePO.getRid());

		userExperienceDao.save(userExperiencePO);

		if (userContractVOs != null && userContractVOs.size() != 0) {

			for (UserContractVO userContractVO : userContractVOs) {
				UserContractPO usercontract = new UserContractPO();

				String currentDate = DateUtil.current("yyMMdd").toString();
				int count1 = countingService.queryCountingByTypeDate(CountingPO.TYPE_CONTRACT_USER_INT, currentDate, company);
				String no = companyPO.getShortname() + "P" + currentDate + FormatUtil.fillZero(FormatUtil.offset(count1), "0000");

				BeanUtil.copyPropertie(userContractVO, usercontract);
				usercontract.setUid(userPO.getUid());
				usercontract.setNo(no);
				usercontract.setCreateTime(DateUtil.getDateToTimestamp(new Date()));

				userContractDao.save(usercontract);
			}
		}

		if (userEducationVOs != null && userEducationVOs.size() != 0) {
			for (UserEducationVO userEducationVO : userEducationVOs) {
				UserEducationPO userEducationPO = new UserEducationPO();

				BeanUtil.copyPropertie(userEducationVO, userEducationPO);
				userEducationPO.setUid(userPO.getUid());
				userEducationPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
				userEducationDao.save(userEducationPO);
			}
		}

		if (userOperationVOs != null && userOperationVOs.size() != 0) {
			for (UserOperationVO userOperationVO : userOperationVOs) {
				UserOperationPO userOperationPO = new UserOperationPO();

				BeanUtil.copyPropertie(userOperationVO, userOperationPO);
				userOperationPO.setUid(userPO.getUid());
				userOperationPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
				userOperationDao.save(userOperationPO);
			}
		}

		userInfoVO.getUser().ptv(userInfoPO.getUser());

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateUser(UserInfoVO userInfoVO, int company, String userId) throws FLException {

		UserVO userVO = userInfoVO.getUser();

		UserInfoPO userInfoPO = userInfoDao.queryUserInfoByUserId(userVO.getUserId());

		if (userInfoPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		// 邮箱查重(190039): 排除本人;空值=清空邮箱放行
		if (userInfoVO.getEmail() != null && !userInfoVO.getEmail().trim().isEmpty() && userInfoDao.countUserInfoByEmail(userInfoVO.getEmail().trim(), userVO.getUserId()) > 0) {
			throw new FLException(190039, "邮箱已被占用");
		}

		UserPO userPO = userInfoPO.getUser();

		DepartmentPO departmentPO = departmentDao.get(userVO.getDept().getDid());

		if (departmentPO.getFatherDept() == null) {
			throw new FLException(310002, "部门不可添加人员");
		}

		CompanyPO companyPO = companyDao.get(userPO.getCompany());
		RolePO rolePO = null;
		if (userPO.getRole() != null) {
			rolePO = roleDao.get(userPO.getRole().getRid());
		}

		short newstatus = userInfoVO.getUser().getStatus();
		short oldstatus = userPO.getStatus();

		DepartmentPO newdept = departmentPO;
		DepartmentPO olddept = userPO.getDept();

		DutyPO newduty = dutyDao.get(userVO.getDuty().getDid());
		DutyPO oldduty = userPO.getDuty();

		userVO.setUid(userPO.getUid());

		BeanUtil.copyProperties(userInfoVO, userInfoPO, Arrays.asList("user", "fangliner"));

		if (userInfoVO.getFangliner().getUserId() != null) {
			UserPO fangliner = userDao.queryUserByUserId(userInfoVO.getFangliner().getUserId());
			userInfoPO.setFangliner(fangliner);
		}

		userInfoDao.update(userInfoPO);

		BeanUtil.copyProperties(userVO, userPO, Arrays.asList("role", "dept", "duty", "uId", "userId", "userName", "loginId", "password", "role", "isLogin", "company", "extranet", "phone", "identity"));

		userPO.setPhone(SensitiveDataHelper.encrypt(userVO.getPhone()));

		userPO.setIdentity(SensitiveDataHelper.encrypt(userVO.getIdentity()));

		userPO.setDept(departmentPO);

		userPO.setDuty(dutyDao.get(userVO.getDuty().getDid()));

		List<String> pinyins = PinYin4Util.getPinyin(userVO.getCurrentName());

		userPO.setPinYin(pinyins.get(0));

		if (userPO.getIsUpdate() == UserPO.ISUPDATE_INIT_INT) {
			userPO.setIsUpdate(UserPO.ISUPDATE_UPDATE_INT);
		}

		userDao.update(userPO);

		userDao.flush();

		if (newstatus != oldstatus || newdept.getDid() != olddept.getDid() || oldduty.getDid() != newduty.getDid()) {

			if (newstatus == UserPO.STATUS_ONJOB_INT) {
				// D9(2026-12-19): 转在职默认同入职收窄, 仅 QCODE
				userPO.setExtranet(UserPO.EXTRANET_QCODE_INT);
			} else {
				userPO.setIsLogin(UserPO.ISLOGIN_NOT_INT);
				userPO.setExtranet(UserPO.EXTRANET_NONE_INT);

				userRoleDao.deleteUserRole(userPO.getUid());
				userCompanyDao.deleteUserCompany(userPO.getUid());
			}

			DutmentPO olddutment = dutmentDao.queryDutmentByDids(olddept.getDid(), oldduty.getDid());
			DutmentPO newdutment = dutmentDao.queryDutmentByDids(newdept.getDid(), newduty.getDid());

			int oldCount = userDao.countUserByDid(olddept.getDid(), oldduty.getDid(), company);
			int newCount = userDao.countUserByDid(newdept.getDid(), newduty.getDid(), company);

			if (olddutment != null) {
				if (newstatus != oldstatus && newstatus == 0) {
					if (olddutment.getNum() >= olddutment.getLimit()) {
						throw new FLException(190011, "人员数量已达上限");
					}
				}

				olddutment.setNum(oldCount);
				dutmentDao.update(olddutment);
			}

			if (newdutment != null && olddutment != newdutment) {
				if (newdutment.getNum() >= newdutment.getLimit()) {
					throw new FLException(190011, "人员数量已达上限");
				}

				newdutment.setNum(newCount);
				dutmentDao.update(newdutment);
			}

			UserExperiencePO userExperiencePO = new UserExperiencePO();

			UserPO operator = userDao.queryUserByUserId(userId);

			userExperiencePO.setUid(userPO.getUid());
			userExperiencePO.setType((newstatus == oldstatus) ? "调职" : newstatus == UserPO.STATUS_ONJOB_INT ? "入职" : "离职");
			userExperiencePO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
			userExperiencePO.setOperateTime(userVO.getOperateTime() != null ? userVO.getOperateTime() : DateUtil.getDateToTimestamp(new Date()));

			userExperiencePO.setComment(String.format("原部:%s,原职:%s,现部:%s,现职:%s", olddept.getName(), oldduty.getName(), newdept.getName(), newduty.getName()));
			userExperiencePO.setOperator(operator);
			if (companyPO != null) {
				userExperiencePO.setOcid(companyPO.getCid());
				userExperiencePO.setTcid(companyPO.getCid());
			}
			userExperiencePO.setOdid(olddept.getDid());
			userExperiencePO.setTdid(newdept.getDid());
			if (rolePO != null) {
				userExperiencePO.setOrid(rolePO.getRid());
				userExperiencePO.setTrid(rolePO.getRid());
			}

			userExperienceDao.save(userExperiencePO);
		}

		userInfoVO.getUser().ptv(userInfoPO.getUser());

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateUserForPhoto(UserVO userVO) throws FLException {

		UserPO userPO = userDao.queryUserByUserId(userVO.getUserId());

		if (userPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		userPO.setUserPhoto(userVO.getUserPhoto());
		userPO.setIdentityPathF(userVO.getIdentityPathF());
		userPO.setIdentityPathB(userVO.getIdentityPathB());

		userDao.update(userPO);

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateUserForBaseInfo(UserInfoVO userInfoVO) throws FLException {

		UserVO userVO = userInfoVO.getUser();

		UserInfoPO userInfoPO = userInfoDao.queryUserInfoByUserId(userInfoVO.getUser().getUserId());

		if (userInfoPO == null) {
			throw new FLException(220005, "员工不存在");
		}

		// 邮箱查重(190039): 排除本人;空值=清空邮箱放行
		if (userInfoVO.getEmail() != null && !userInfoVO.getEmail().trim().isEmpty() && userInfoDao.countUserInfoByEmail(userInfoVO.getEmail().trim(), userVO.getUserId()) > 0) {
			throw new FLException(190039, "邮箱已被占用");
		}

		UserPO userPO = userInfoPO.getUser();

		userInfoPO.setQq(userInfoVO.getQq());
		userInfoPO.setWechat(userInfoVO.getWechat());
		userInfoPO.setEmail(userInfoVO.getEmail());
		userInfoPO.setEmergencyMan(userInfoVO.getEmergencyMan());
		userInfoPO.setEmergencyPhone(userInfoVO.getEmergencyPhone());

		userPO.setPhone(SensitiveDataHelper.encrypt(userVO.getPhone()));
		userPO.setUserPhoto(userVO.getUserPhoto());
		userPO.setIdentityPathF(userVO.getIdentityPathF());

		userDao.update(userPO);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateUserForIsLogin(UserVO userVO) throws FLException {

		UserPO userPO = userDao.queryUserByUserId(userVO.getUserId());

		if (userPO == null) {
			throw new FLException(220005, "员工不存在");
		}

		Short isLogin = userVO.getIsLogin();

		if (isLogin != null) {

			userPO.setIsLogin(userVO.getIsLogin());

			userDao.update(userPO);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateUserForAdvance(UserVO userVO, int rid, String userId) throws FLException {

		UserPO userPO = userDao.queryUserByUserId(userVO.getUserId());

		if (userPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		Short isLogin = userVO.getIsLogin();
		if (isLogin != null) {
			userPO.setIsLogin(userVO.getIsLogin());
		}

		Short extranet = userVO.getExtranet();
		if (extranet != null) {
			userPO.setExtranet(userVO.getExtranet());
		}

		RolePO roleCO = roleDao.get(rid);

		if (roleCO == null) {
			throw new FLException(230010, "角色不存在");
		}

		RolePO oldRolePO = userPO.getRole();
		RolePO newRolePO = null;
		if (userVO.getRole() != null && userVO.getRole().getRid() != null) {

			newRolePO = roleDao.get(userVO.getRole().getRid());

			if (newRolePO == null) {
				throw new FLException(230028, "目标角色不存在");
			}

			if (roleCO.getRid() == newRolePO.getRid()) {
				throw new FLException(-1, "无操作权限");
			}

			if (roleCO.getLevel() <= newRolePO.getLevel()) {
				throw new FLException(-1, "无操作权限");
			}

			userPO.setRole(newRolePO);

			// D9(2026-12-19): 配置为游客角色即收回登录通道(与离职同语义)——重置 isLogin/extranet(免登/密码链全断),
			// 覆盖本请求 VO 透传的置位; 恢复登录由管理员显式重新置位
			SystemConfigPO visitorRole = systemConfigDao.querySystemConfig("visitor");

			if (visitorRole != null && newRolePO.getRid() == Integer.valueOf(visitorRole.getValue())) {
				userPO.setIsLogin(UserPO.ISLOGIN_NOT_INT);
				userPO.setExtranet(UserPO.EXTRANET_NONE_INT);
			}
		}

		CompanyPO newCompanyPO = null;
		CompanyPO oldCompanyPO = companyDao.get(userPO.getCompany());
		if (userVO.getCompanys() != null) {
			oldCompanyPO = companyDao.get(userPO.getCompany());
			Integer newCompany = FormatUtil.decodeCompany(AESHelper.decrypt(userVO.getCompanys(), SystemConfig.getString("encryptKey"), SystemConfig.getString("encryptIv")));
			newCompanyPO = companyDao.get(newCompany);

			userPO.setCompany(newCompany);
		}

		DepartmentPO deptPO = userPO.getDept();

		if (oldRolePO != null && newRolePO != null && oldRolePO.getRid() != newRolePO.getRid()) {

			UserExperiencePO userExperiencePO = new UserExperiencePO();

			UserPO operator = userDao.queryUserByUserId(userId);

			userExperiencePO.setUid(userPO.getUid());
			userExperiencePO.setType("调角色");
			userExperiencePO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
			userExperiencePO.setComment(String.format("原角色:%s,现角色:%s", oldRolePO.getName(), newRolePO.getName()));
			userExperiencePO.setOperator(operator);

			if (oldCompanyPO != null) {
				userExperiencePO.setOcid(oldCompanyPO.getCid());
			}
			if (newCompanyPO != null) {
				userExperiencePO.setTcid(newCompanyPO.getCid());
			}
			if (deptPO != null) {
				userExperiencePO.setOdid(deptPO.getDid());
				userExperiencePO.setTdid(deptPO.getDid());
			}
			userExperiencePO.setOrid(oldRolePO.getRid());
			userExperiencePO.setTrid(newRolePO.getRid());

			userExperienceDao.save(userExperiencePO);
		}

		if (oldCompanyPO != null && newCompanyPO != null && oldCompanyPO.getCid() != newCompanyPO.getCid()) {

			UserExperiencePO userExperiencePO = new UserExperiencePO();
			UserPO operator = userDao.queryUserByUserId(userId);
			userExperiencePO.setUid(userPO.getUid());
			userExperiencePO.setType("调公司");
			userExperiencePO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
			userExperiencePO.setComment(String.format("原公司:%s,现公司:%s", oldCompanyPO.getName(), newCompanyPO.getName()));
			userExperiencePO.setOperator(operator);

			userExperiencePO.setOcid(oldCompanyPO.getCid());
			userExperiencePO.setTcid(newCompanyPO.getCid());
			if (deptPO != null) {
				userExperiencePO.setOdid(deptPO.getDid());
				userExperiencePO.setTdid(deptPO.getDid());
			}
			if (oldRolePO != null) {
				userExperiencePO.setOrid(oldRolePO.getRid());
			}
			if (newRolePO != null) {
				userExperiencePO.setTrid(newRolePO.getRid());
			}

			userExperienceDao.save(userExperiencePO);
		}

		userPO.setIsUpdate(UserPO.ISUPDATE_UPDATE_INT);

		userDao.update(userPO);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void checkUserForPassword(String userId, String password, String newPassword) throws FLException {

		UserPO userPO = userDao.queryUserByUserId(userId);

		if (userPO == null) {
			throw new FLException(220005, "员工不存在");
		}

		// 方案§3.5: 只传旧 rePassword(哈希形态)的老请求一律拒绝 — 新密码必须明文提交, 服务端强度校验不可绕过
		if (newPassword == null || newPassword.trim().isEmpty()) {
			throw new FLException(190041, "请提供新密码");
		}

		if (userPO.getPassword() == null || password == null) {
			throw new FLException(190001, "旧密码输入错误");
		}

		// 旧密码校验: normalize+verify 兼容 MD5/明文提交与双存储格式
		if (!PasswordHasher.verify(userPO.getPwdalgo(), userPO.getPwdsalt(), userPO.getPassword(), password)) {
			throw new FLException(190001, "旧密码输入错误");
		}

		// 方案§3.6: 新密码强度服务端校验
		if (!PasswordHasher.checkStrength(newPassword, userPO.getLoginId(), userId, userPO.getPhone())) {
			throw new FLException(190040, "新密码强度不足");
		}

		String salt = PasswordHasher.newSalt();

		userPO.setPwdsalt(salt);
		userPO.setPassword(PasswordHasher.hash(PasswordHasher.normalize(newPassword), salt));
		userPO.setPwdalgo(PasswordHasher.ALGO_PBKDF2_INT);
		userPO.setPwdreset(0);
		userPO.setPwdexpire(null);

		userDao.update(userPO);

		// P1c(2026-12-03): 改密即全踢 — 老格式吊销时间点 + T1- 令牌全标记, 12-03 事件缺的关键能力
		authRevokeService.revokeUser(userId, "password_change");
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateUserForPasswordRestricted(String userId, String newPassword) throws FLException {

		UserPO userPO = userDao.queryUserByUserId(userId);

		if (userPO == null) {
			throw new FLException(220005, "员工不存在");
		}

		// 受限闸兜底复核(Action 已拦 pwdreset!=1, 双保险): 本方法跳过旧密码校验, 仅限强制改密中的账号
		if (userPO.getPwdreset() != 1) {
			throw new FLException(110022, "请先修改密码");
		}

		// 方案§3.5/3.6 同款: 新密码必须明文提交 + 服务端强度校验不可绕过
		if (newPassword == null || newPassword.trim().isEmpty()) {
			throw new FLException(190041, "请提供新密码");
		}

		if (!PasswordHasher.checkStrength(newPassword, userPO.getLoginId(), userId, userPO.getPhone())) {
			throw new FLException(190040, "新密码强度不足");
		}

		String salt = PasswordHasher.newSalt();

		userPO.setPwdsalt(salt);
		userPO.setPassword(PasswordHasher.hash(PasswordHasher.normalize(newPassword), salt));
		userPO.setPwdalgo(PasswordHasher.ALGO_PBKDF2_INT);
		userPO.setPwdreset(0);
		userPO.setPwdexpire(null);

		userDao.update(userPO);

		// 改密即全踢(照 checkUserForPassword): 受限令牌连同其它端会话全部作废, 重登解除受限
		authRevokeService.revokeUser(userId, "password_change");
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String resetPassword(UserVO userVO, Integer company) throws FLException {

		UserPO userPO = userDao.queryUserByUserId(userVO.getUserId());

		if (userPO == null) {
			throw new FLException(220005, "员工不存在");
		}

		String newPassword = SecurityCodeHelper.getSecurityCode(8, SecurityCodeLevel.Medium, false).toUpperCase();

		// 方案§3.7: 随机临时密码 PBKDF2 落库 + 强制改密 + 24h 过期; 明文只经返回值交操作管理员(不落库/不进消息/不写日志)
		String salt = PasswordHasher.newSalt();

		userPO.setPwdsalt(salt);
		userPO.setPassword(PasswordHasher.hash(PasswordHasher.normalize(newPassword), salt));
		userPO.setPwdalgo(PasswordHasher.ALGO_PBKDF2_INT);
		userPO.setPwdreset(1);
		userPO.setPwdexpire(new Timestamp(System.currentTimeMillis() + 24 * 60 * 60 * 1000L));

		userDao.update(userPO);

		// P1c(2026-12-03): 管理员重置密码即全踢
		authRevokeService.revokeUser(userVO.getUserId(), "password_admin_reset");

		return newPassword;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Map<String, Integer> updateUserForPasswordAlgo() throws FLException {

		// 方案§3.3: 批量迁移 pwdalgo=0 行 → algo=1; 弱密码/默认密码命中同时置 pwdreset=1 并全踢; 幂等可重跑
		List<UserPO> userPOs = userDao.queryUserForPasswordAlgo(MIGRATE_BATCH_SIZE);

		int weak = 0;

		for (UserPO userPO : userPOs) {

			String storedMd5 = userPO.getPassword();

			// password 为空的行无密码可比对, 只翻算法位封死登录(迁移前 NULL 密码本就无法通过校验), 保证迁移可收敛到 0
			if (storedMd5 != null) {

				String salt = PasswordHasher.newSalt();

				userPO.setPwdsalt(salt);
				userPO.setPassword(PasswordHasher.hash(storedMd5.toUpperCase(Locale.ROOT), salt));

				SystemConfigPO defaultPassword = systemConfigDao.querySystemConfig("password", userPO.getCompany());

				if (PasswordHasher.isWeak(storedMd5) || PasswordHasher.verify(PasswordHasher.ALGO_MD5_INT, null, storedMd5, defaultPassword == null ? "helloworld" : defaultPassword.getValue())) {
					userPO.setPwdreset(1);
					weak++;
					authRevokeService.revokeUser(userPO.getUserId(), "password_weak_migrate");
				}
			}

			userPO.setPwdalgo(PasswordHasher.ALGO_PBKDF2_INT);

			userDao.update(userPO);
		}

		Map<String, Integer> result = new HashMap<String, Integer>();

		result.put("migrated", Integer.valueOf(userPOs.size()));
		result.put("weak", Integer.valueOf(weak));

		return result;
	}

	@Override
	@Transactional(readOnly = true)
	public int countUserForPasswordAlgo() throws FLException {
		return userDao.countUserByPasswordAlgo(PasswordHasher.ALGO_MD5_INT);
	}

	@Override
	@Transactional
	public void defaultPassword(String userId, int company) throws FLException {

		UserPO userPO = userDao.queryUserByUserId(userId);

		if (userPO == null) {
			throw new FLException(220005, "员工不存在");
		}

		SystemConfigPO password = systemConfigDao.querySystemConfig("password", company);

		// 方案§3.7: 恢复默认密码同样 PBKDF2 落库 + 置 pwdreset=1 强制改密
		String salt = PasswordHasher.newSalt();

		userPO.setPwdsalt(salt);
		userPO.setPassword(PasswordHasher.hash(PasswordHasher.normalize(password == null ? "helloworld" : password.getValue()), salt));
		userPO.setPwdalgo(PasswordHasher.ALGO_PBKDF2_INT);
		userPO.setPwdreset(1);
		userPO.setPwdexpire(null);

		userDao.update(userPO);

		// P1c(2026-12-03): 重置为默认密码即全踢
		authRevokeService.revokeUser(userId, "password_reset");
	}

	@Override
	@Transactional
	public void updateUserForProfile(UserInfoVO userInfoVO) throws FLException {

		UserVO userVO = userInfoVO.getUser();

		UserInfoPO userInfoPO = userInfoDao.queryUserInfoByUserId(userVO.getUserId());

		if (userInfoPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		userInfoDao.update(userInfoPO);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void quitUser(UserVO userVO, String userId) throws FLException {

		UserPO userPO = userDao.queryUserByUserId(userVO.getUserId());

		if (userPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		if (userPO.getStatus() == UserPO.STATUS_OFFJOB_INT) {
			return;
		}

		SystemConfigPO visitor = systemConfigDao.querySystemConfig("visitor");

		if (visitor == null) {
			throw new FLException(230010, "角色不存在");
		}

		UserExperiencePO userExperiencePO = new UserExperiencePO();
		CompanyPO companyPO = companyDao.get(userPO.getCompany());
		if (companyPO != null) {
			userExperiencePO.setOcid(companyPO.getCid());
			userExperiencePO.setTcid(companyPO.getCid());
		}
		DepartmentPO deptPO = userPO.getDept();
		if (deptPO != null) {
			userExperiencePO.setOdid(deptPO.getDid());
			userExperiencePO.setTdid(deptPO.getDid());
		}
		RolePO rolePO = userPO.getRole();
		if (rolePO != null) {
			userExperiencePO.setOrid(rolePO.getRid());
		}
		RolePO newRolePO = new RolePO(Integer.valueOf(visitor.getValue()));
		userExperiencePO.setTrid(newRolePO.getRid());

		userPO.setStatus(UserPO.STATUS_OFFJOB_INT);
		userPO.setRole(newRolePO);

		userRoleDao.deleteUserRole(userPO.getUid());
		userCompanyDao.deleteUserCompany(userPO.getUid());

		userPO.setIsLogin(UserPO.ISLOGIN_NOT_INT);
		userPO.setExtranet(UserPO.EXTRANET_NONE_INT);

		UserPO operator = userDao.queryUserByUserId(userId);

		userExperiencePO.setUid(userPO.getUid());
		userExperiencePO.setType("离职");
		userExperiencePO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
		userExperiencePO.setOperateTime(userVO.getOperateTime() != null ? userVO.getOperateTime() : DateUtil.getDateToTimestamp(new Date()));
		userExperiencePO.setOperator(operator);
		userExperiencePO.setComment(String.format("原司: %s, 原部: %s, 原职: %s", companyPO.getName(), userPO.getDept().getName(), userPO.getDuty().getName()));

		userExperienceDao.save(userExperiencePO);

		UserInfoPO userInfoPO = userInfoDao.queryUserInfoByUserId(userVO.getUserId());

		if (userInfoPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		userInfoPO.setFireTime(DateUtil.getDateToTimestamp(new Date()));

		userInfoDao.update(userInfoPO);

		userDao.update(userPO);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void tranUser(UserVO userVO, String userId, int roleId) throws FLException {

		UserPO userPO = userDao.queryUserByUserId(userVO.getUserId());

		if (userPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		UserPO operator = userDao.queryUserByUserId(userId);

		StringBuffer comment = new StringBuffer();

		DepartmentPO newdept = null;
		DepartmentPO olddept = userPO.getDept();

		if (userVO.getDept() != null && userVO.getDept().getDid() != null) {

			newdept = departmentDao.get(userVO.getDept().getDid());

			if (newdept == null) {
				throw new FLException(310001, "部门不存在");
			}

			if (newdept.getFatherDept() == null) {
				throw new FLException(310002, "部门不可添加人员");
			}
		}

		if (newdept != null && olddept.getDid() != newdept.getDid()) {

			userPO.setDept(newdept);

			comment.append(String.format("原部: %s, 现部: %s. ", olddept.getName(), newdept.getName()));
		}

		DutyPO newduty = null;
		DutyPO oldduty = userPO.getDuty();

		if (userVO.getDuty() != null && userVO.getDuty().getDid() != null) {

			newduty = dutyDao.get(userVO.getDuty().getDid());

			if (newdept == null) {
				throw new FLException(130015, "职位不存在");
			}
		}

		if (newduty != null && oldduty.getDid() != newduty.getDid()) {

			userPO.setDuty(newduty);

			comment.append(String.format("原职: %s, 现职: %s. ", oldduty.getName(), newduty.getName()));
		}

		RolePO newrole = null;
		RolePO oldrole = userPO.getRole();

		if (userVO.getRole() != null && userVO.getRole().getRid() != null) {

			newrole = roleDao.get(userVO.getRole().getRid());

			if (newrole == null) {
				throw new FLException(230010, "角色不存在");
			}
		}

		if (userVO.getRole() != null && userVO.getRole().getRid() != null) {

			RolePO roleCO = roleDao.get(roleId);

			if (roleCO == null) {
				throw new FLException(230010, "角色不存在");
			}

			if (roleCO.getRid() == newrole.getRid()) {
				throw new FLException(-1, "无操作权限");
			}

			if (roleCO.getLevel() <= newrole.getLevel()) {
				throw new FLException(-1, "无操作权限");
			}
		}

		if (newrole != null && oldrole.getRid() != newrole.getRid()) {

			userPO.setRole(newrole);

			comment.append(String.format("原角色:%s, 现角色:%s. ", oldrole.getName(), newrole.getName()));
		}

		CompanyPO newcompany = null;
		CompanyPO oldcompany = companyDao.get(userPO.getCompany());

		if (userVO.getCompanys() != null && !"".equals(userVO.getCompanys())) {

			newcompany = companyDao.get(CompanyServiceImpl.decode(userVO.getCompanys()));
		}

		if (newcompany != null && oldcompany.getCid() != newcompany.getCid()) {

			userPO.setCompany(newcompany.getCid());

			comment.append(String.format("原司:%s, 现司:%s. ", oldcompany.getName(), newcompany.getName()));
		}

		UserExperiencePO userExperiencePO = new UserExperiencePO();

		userExperiencePO.setUid(userPO.getUid());
		userExperiencePO.setType("调职");
		userExperiencePO.setIsPrefor(userVO.getIsPrefor());
		userExperiencePO.setOperator(operator);
		userExperiencePO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
		userExperiencePO.setOperateTime(userVO.getOperateTime() != null ? userVO.getOperateTime() : DateUtil.getDateToTimestamp(new Date()));

		userExperiencePO.setComment(comment.toString());

		if (oldcompany != null) {
			userExperiencePO.setOcid(oldcompany.getCid());
		}
		if (newcompany != null) {
			userExperiencePO.setTcid(newcompany.getCid());
		}
		if (olddept != null) {
			userExperiencePO.setOdid(olddept.getDid());
		}
		if (newdept != null) {
			userExperiencePO.setTdid(newdept.getDid());
		}
		if (oldrole != null) {
			userExperiencePO.setOrid(oldrole.getRid());
		}
		if (newrole != null) {
			userExperiencePO.setTrid(newrole.getRid());
		}

		userExperienceDao.save(userExperiencePO);

		UserInfoPO userInfoPO = userInfoDao.queryUserInfoByUserId(userVO.getUserId());

		if (userInfoPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		userInfoPO.setTranTime(DateUtil.getDateToTimestamp(new Date()));

		userInfoDao.update(userInfoPO);

		userDao.update(userPO);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int registUser(UserVO userVO) throws FLException {

		UserPO userPO = userDao.get(userVO.getUid());

		if (userPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		if (userPO.getAuthStatus() != UserPO.AUTH_STATUS_INIT_INT) {
			throw new FLException(190014, "人员状态不可操作");
		}

		if (userPO.getSignNo() == null || "".equals(userPO.getSignNo())) {
			userPO.setSignNo(routeForAuth(userPO).register(FormatUtil.fillZero(userPO.getUid(), "00000000")));
		}

		userDao.update(userPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int resetUser(UserVO userVO) throws FLException {

		UserPO userPO = userDao.get(userVO.getUid());

		if (userPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		if (userPO.getAuthStatus() != UserPO.AUTH_STATUS_INIT_INT) {
			throw new FLException(190014, "人员状态不可操作");
		}

		userPO.setToken(null);
		userPO.setSignNo(null);

		userDao.update(userPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String authUser(UserVO userVO) throws FLException {

		UserPO userPO = userDao.get(userVO.getUid());

		if (userPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		if (userPO.getAuthStatus() != UserPO.AUTH_STATUS_INIT_INT) {
			throw new FLException(190014, "人员状态不可操作");
		}

		String redirect = "";

		if (userPO.getAuthUrl() != null && !"".equals(userPO.getAuthUrl())) {
			redirect = userPO.getAuthUrl();
		}

		Short type = 0;

		// 🔴手机/身份证为ENC(V1:)密文存储, 实名认证传参须解密(传密文法大大实核返回"暂时不能加载,请稍后再试")
		JSONObject info = elecsignRouter.route(userPO.getProvider(), userPO.getCompany()).authenticate(userPO.getSignNo(), userPO.getUserName(), SensitiveDataHelper.decrypt(userPO.getPhone()), SensitiveDataHelper.decrypt(userPO.getIdentity()), type);

		redirect = elecsignRouter.route(userPO.getProvider(), userPO.getCompany()).decode(info.getString("url"));

		userPO.setToken(info.getString("transactionNo"));

		userDao.update(userPO);

		return redirect;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int confirmUser(UserVO userVO) throws FLException {

		UserPO userPO = userDao.get(userVO.getUid());

		if (userPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		if (userPO.getAuthStatus() != UserPO.AUTH_STATUS_INIT_INT) {
			throw new FLException(190014, "人员状态不可操作");
		}

		JSONObject info = elecsignRouter.route(userPO.getProvider(), userPO.getCompany()).person(userPO.getToken());

		JSONObject person = info.getJSONObject("person");

		userPO.setUserName(person.getString("personName"));
		userPO.setIdentity(SensitiveDataHelper.encrypt(person.getString("idCard")));
		userPO.setPhone(SensitiveDataHelper.encrypt(person.getString("mobile")));

		userPO.setUserPhoto(person.getString("photoUuid"));
		userPO.setIdentityPathF(person.getString("headPhotoPath"));
		userPO.setIdentityPathB(person.getString("backgroundIdCardPath"));

		userPO.setAuthStatus(UserPO.AUTH_STATUS_AUTH_INT);

		userDao.update(userPO);

		userVO.setUserName(userPO.getUserName());
		userVO.setGender(userPO.getGender());
		userVO.setPhone(SensitiveDataHelper.decrypt(userPO.getPhone()));
		userVO.setIdentity(SensitiveDataHelper.decrypt(userPO.getIdentity()));

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int signateUser(UserVO userVO, String imgbase) throws FLException {

		UserPO userPO = userDao.get(userVO.getUid());

		if (userPO == null) {
			throw new FLException(190005, "人员不存在");
		}

		elecsignRouter.route(userPO.getProvider(), userPO.getCompany()).signature(userPO.getSignNo(), imgbase);

		userDao.update(userPO);

		return 0;
	}

	/** 电子签路由（实名/印章场景：按PO公司×AUTH场景配置路由，并把厂商记录到 PO provider 字段） */
	private ElecsignService routeForAuth(UserPO userPO) throws FLException {

		ElecsignProvider provider = elecsignRouter.resolveProvider(userPO.getCompany(), ElecsignScene.AUTH);

		userPO.setProvider(provider.code());

		return elecsignRouter.route(provider);
	}

}

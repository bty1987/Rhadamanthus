/**
 * Title: UserService
 * Description:
 * Copyright: Copyright (c) 2013 All rights reserved.
 * Company: BTY
 * @author bty1987
 *
 */

package com.fanglin.personel.service;

import java.util.List;

import com.fanglin.communion.vo.DepartmentTypeVO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.personel.vo.UserBaseVO;
import com.fanglin.personel.vo.UserContractVO;
import com.fanglin.personel.vo.UserEducationVO;
import com.fanglin.personel.vo.UserInfoVO;
import com.fanglin.personel.vo.UserOperationVO;
import com.fanglin.personel.vo.UserTypeVO;
import com.fanglin.personel.vo.UserVO;
import com.fanglin.system.vo.ModuleVO;
import com.fanglin.utils.Paging;

public interface UserService {

	public void pageUser(Paging paging, List<Filter> filters, UserVO userVO, Integer company) throws FLException;

	public void pageUserInfo(Paging paging, List<Filter> filters, Integer company) throws FLException;

	public void pageUserByMid(Paging paging, List<Filter> filters, ModuleVO moduleVO, Integer company) throws FLException;

	public List<UserBaseVO> queryUserByPinyin(String pinyinName, UserVO userVO, DepartmentTypeVO departmentType, Integer company) throws FLException;

	List<UserBaseVO> queryUserByPinyin(String pinyinName, UserVO userVO, DepartmentTypeVO departmentType, Integer company, Boolean all) throws FLException;

	/**
	 * 按人员类型联想查询
	 *
	 * @param types 人员类型: 0人员 1厂商 4驻店, 空则只查人员; 多个时每种类型各取前10条, 按传入顺序返回
	 */
	public List<UserTypeVO> queryUserByPinyin(String pinyinName, UserVO userVO, DepartmentTypeVO departmentType, Integer company, Boolean all, List<Short> types) throws FLException;

	public List<UserBaseVO> queryUserByUids(List<Integer> uids) throws FLException;

	public UserVO queryUserByLoginId(UserVO userVO) throws FLException;

	public UserVO queryUserByUserId(UserVO userVO) throws FLException;

	public UserInfoVO queryUserInfoByUserId(UserInfoVO userInfoVO) throws FLException;

	public UserInfoVO queryUserForSelfByUserId(UserInfoVO userInfoVO) throws FLException;

	public UserVO queryUserByOldUserId(UserVO userVO) throws FLException;

	public UserVO validateUser(String loginId, String password) throws FLException;

	/**
	 * 改密: password=旧密码(MD5/明文均可, normalize+verify), newPassword=新密码明文(服务端强度校验后 PBKDF2 落库);
	 * 仅传旧 rePassword(哈希形态)的老请求由 newPassword 判空拒绝
	 */
	public void checkUserForPassword(String userId, String password, String newPassword) throws FLException;

	/**
	 * 受限会话免旧密改密(2026-12-09): 仅供 changePasswordForRestricted 调用——
	 * 受限令牌(默认/弱/临时密码账号)+短信验码通过的会话跳过旧密码校验直接设置新密码;
	 * 强度校验/PBKDF2 落库/pwdreset 解除/改密全踢与 checkUserForPassword 落库段同款
	 */
	public void updateUserForPasswordRestricted(String userId, String newPassword) throws FLException;

	public void addUser(UserInfoVO userInfoVO, List<UserContractVO> userContractVOs, List<UserEducationVO> userEducationVOs, List<UserOperationVO> userOperationVOs, int company, String userId) throws FLException;

	public void updateUser(UserInfoVO userInfoVO, int company, String userId) throws FLException;

	public void updateUserForPhoto(UserVO userVO) throws FLException;

	public void updateUserForBaseInfo(UserInfoVO userInfoVO) throws FLException;

	public void updateUserForIsLogin(UserVO userVO) throws FLException;

	public void updateUserForAdvance(UserVO userVO, int rid, String userId) throws FLException;

	public void updateUserForProfile(UserInfoVO userInfoVO) throws FLException;

	/**
	 * 管理员重置: 生成随机临时密码 PBKDF2 落库 + 置 pwdreset=1/pwdexpire=24h + 全踢;
	 * 临时密码仅经返回值交操作管理员(不落库/不进消息/不写日志)
	 */
	public String resetPassword(UserVO userVO, Integer company) throws FLException;

	/**
	 * 密码算法批量迁移(PASSWORD_LOGIN_HARDENING_PLAN §3.3): 每批100把 pwdalgo=0 行转 algo=1,
	 * 迁移前命中弱密码清单/公司默认密码的行同时置 pwdreset=1 并全踢; 幂等可重跑
	 *
	 * @return migrated=本批迁移数, weak=弱密码/默认密码命中数
	 */
	public java.util.Map<String, Integer> updateUserForPasswordAlgo() throws FLException;

	/**
	 * 迁移进度: pwdalgo=0 剩余行数(方案§3.3 迁移完成验证=0)
	 */
	public int countUserForPasswordAlgo() throws FLException;

	public void defaultPassword(String userId, int company) throws FLException;

	public void quitUser(UserVO userVO, String userId) throws FLException;

	public void tranUser(UserVO userVO, String userId, int roleId) throws FLException;

	public int registUser(UserVO userVO) throws FLException;

	public int resetUser(UserVO userVO) throws FLException;

	public String authUser(UserVO userVO) throws FLException;

	public int confirmUser(UserVO userVO) throws FLException;

	public int signateUser(UserVO userVO, String imgbase) throws FLException;

}

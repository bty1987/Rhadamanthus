/**
 * Title: UserDao
 * Description:
 * Copyright: Copyright (c) 2013 All rights reserved.
 * Company: BTY
 * @author bty1987
 *
 */

package com.fanglin.personel.dao;

import java.util.List;

import com.fanglin.core.dao.Dao;
import com.fanglin.core.vo.Filter;
import com.fanglin.personel.po.UserPO;
import com.fanglin.utils.Paging;

public interface UserDao extends Dao<UserPO> {

	public List<UserPO> pageUser(Paging paging, List<Filter> filters, Integer company);

	public List<UserPO> pageUserByPinyin(Paging paging, String pinyin, Short status, Integer company, Integer dtid);

	public List<UserPO> pageUserByPinyin(Paging paging, String pinyin, Short status, Integer company, Integer dtid, Integer did, Integer rid);

	/**
	 * 按人员类型联想查询
	 *
	 * @param type 人员类型, 见 UserPO.TYPE_*_INT
	 * @param sort 是否按拼音排序
	 */
	public List<UserPO> pageUserByPinyin(Paging paging, String pinyin, Short status, Integer company, Integer dtid, Integer did, Integer rid, short type, boolean sort);

	public List<UserPO> pageUserByMid(Paging paging, List<Filter> filters, Integer mid, Integer company);

	public UserPO queryUserByLoginId(String loginId);

	public UserPO queryUserByUserId(String userId);

	public UserPO queryUserByOldUserId(String oldUserId);

	public List<UserPO> queryUserByPhoneAIdent(String phone, String ident);

	/**
	 * 按手机号查用户(免密短信登录): phone 密文三形态 IN(user.phone 加密存储), 仅自然人账号
	 */
	public List<UserPO> queryUserByPhone(String phone);

	public List<UserPO> queryUserByUserName(String userName);

	public List<UserPO> queryUserByUserIds(List<String> userIds);

	public List<UserPO> queryUserByUids(List<Integer> uids);

	public int countUserByCompany(int company);

	public int countUserByRoleId(Integer rid);

	public int countUserByDid(Integer deptId, Long did, Integer company);

	public int countUserByDeptId(Integer deptId);

	/**
	 * 密码算法迁移取批: pwdalgo=0 的存量行, 按 uid 升序取 limit 行(方案§3.3 分批500)
	 */
	public List<UserPO> queryUserForPasswordAlgo(int limit);

	/**
	 * 迁移进度: 指定算法版本的行数(迁移完成验证 count(pwdalgo=0)=0)
	 */
	public int countUserByPasswordAlgo(int pwdalgo);

}

/**
 * @File Name		: BindTokenDao.java
 * @Package   	: com.fanglin.factory.dao
 * @Version		: 1.0
 * @Date			: 2026-12-04
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 小程序绑定令牌 DAO
 */

package com.fanglin.factory.dao;

import com.fanglin.core.dao.Dao;
import com.fanglin.factory.po.BindTokenPO;

public interface BindTokenDao extends Dao<BindTokenPO> {

	/**
	 * 查可用令牌(未使用且未过期); 无效/过期/已用返回 null
	 */
	BindTokenPO queryUsable(String token);

	/**
	 * 标记已使用
	 */
	void markUsed(String token);

	/**
	 * 清理过期令牌
	 */
	void deleteExpired(long expireBefore);

	/**
	 * 按 token hash 删除
	 */
	void deleteByToken(String tokenHash);

}

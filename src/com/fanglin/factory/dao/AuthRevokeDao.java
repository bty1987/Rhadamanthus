/**
 * @File Name		: AuthRevokeDao.java
 * @Package   	: com.fanglin.factory.dao
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 老格式会话吊销清单 DAO
 */

package com.fanglin.factory.dao;

import com.fanglin.core.dao.Dao;
import com.fanglin.factory.po.AuthRevokePO;

public interface AuthRevokeDao extends Dao<AuthRevokePO> {

	void upsert(AuthRevokePO authRevokePO);

	Long queryRevokeTime(String uid);

}

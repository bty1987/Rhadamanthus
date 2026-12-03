/**
 * @File Name		: UsedSecurityCodeDao.java
 * @Package   	: com.fanglin.common.dao
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 验证码一次性消费 DAO
 */

package com.fanglin.common.dao;

import com.fanglin.core.dao.Dao;
import com.fanglin.common.po.UsedSecurityCodePO;

public interface UsedSecurityCodeDao extends Dao<UsedSecurityCodePO> {

	boolean existsByCodeHash(String codeHash);

	void addWithCleanup(UsedSecurityCodePO usedSecurityCodePO);

}

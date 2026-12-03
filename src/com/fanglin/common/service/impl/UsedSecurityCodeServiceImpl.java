/**
 * @File Name		: UsedSecurityCodeServiceImpl.java
 * @Package   	: com.fanglin.common.service.impl
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 验证码一次性消费服务实现
 */

package com.fanglin.common.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.common.dao.UsedSecurityCodeDao;
import com.fanglin.common.po.UsedSecurityCodePO;
import com.fanglin.common.service.UsedSecurityCodeService;

@Service("usedSecurityCodeService")
@Transactional(readOnly = true)
public class UsedSecurityCodeServiceImpl implements UsedSecurityCodeService {

	@Autowired
	private UsedSecurityCodeDao usedSecurityCodeDao;

	@Override
	public boolean isConsumed(String codeHash) throws Exception {
		return usedSecurityCodeDao.existsByCodeHash(codeHash);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void record(String codeHash) throws Exception {
		usedSecurityCodeDao.addWithCleanup(new UsedSecurityCodePO(codeHash, System.currentTimeMillis()));
	}

}

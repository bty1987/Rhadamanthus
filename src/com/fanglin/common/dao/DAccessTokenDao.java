/**
 * @File Name		: DAccessTokenDao.java
 * @Package   	: com.fanglin.common.dao
 * @Version		: 1.0
 * @Date			: 2016-5-2
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.dao;

import com.fanglin.common.po.DAccessTokenPO;
import com.fanglin.core.dao.Dao;

public interface DAccessTokenDao extends Dao<DAccessTokenPO>{
	
	public DAccessTokenPO queryDAccessTokenForNew(int company);
	
	public int deleteDAccessTokenByOperateTime(long operateTime);

}

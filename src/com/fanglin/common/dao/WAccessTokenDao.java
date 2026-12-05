/**
 * @File Name		: WAccessTokenDao.java
 * @Package   	: com.fanglin.common.dao
 * @Version		: 1.0
 * @Date			: 2016-5-2
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.dao;

import com.fanglin.common.po.WAccessTokenPO;
import com.fanglin.core.dao.Dao;

public interface WAccessTokenDao extends Dao<WAccessTokenPO> {
	
	public WAccessTokenPO queryWAccessTokenForNew(int company);
	
	public int deleteWAccessTokenByOperateTime(long operateTime);

}

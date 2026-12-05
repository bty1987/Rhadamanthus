/**
 * @File Name		: WOpenAccessTokenDao.java
 * @Package   	: com.fanglin.common.dao
 * @Version		: 1.0
 * @Date			: 2016-6-4
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.dao;

import com.fanglin.common.po.WOpenAccessTokenPO;
import com.fanglin.core.dao.Dao;

public interface WOpenAccessTokenDao extends Dao<WOpenAccessTokenPO> {
	
	public WOpenAccessTokenPO queryWOpenAccessTokenByCode(String code);
	
	public int deleteWOpenAccessTokenByOperateTime(long operateTime);

}

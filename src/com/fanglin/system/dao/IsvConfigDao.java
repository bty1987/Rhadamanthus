/**
 * @File Name		: IsvConfigDao.java
 * @Package   	: com.fanglin.system.dao
 * @Version		: 1.0
 * @Date			: 2017-7-4
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.system.dao;

import com.fanglin.core.dao.Dao;
import com.fanglin.system.po.IsvConfigPO;

public interface IsvConfigDao extends Dao<IsvConfigPO> {
	
	public IsvConfigPO queryIsvConfig(String key);
	
	public IsvConfigPO queryIsvConfig(String key, int company);
	
	public IsvConfigPO queryIsvConfig(String key, short type, int company);

}

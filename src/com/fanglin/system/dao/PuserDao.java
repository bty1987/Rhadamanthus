/**
 * @File Name		: PuserDao.java
 * @Package   	: com.fanglin.system.dao
 * @Version		: 1.0
 * @Date			: 2018-5-1
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.system.dao;

import com.fanglin.core.dao.Dao;
import com.fanglin.system.po.PuserPO;

public interface PuserDao extends Dao<PuserPO> {

	public PuserPO queryPuser(String unionId);

	public int deletePuser(String userId);

}

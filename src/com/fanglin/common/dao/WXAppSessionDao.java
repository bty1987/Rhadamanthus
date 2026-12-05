/**
 * @File Name		: WXAppSessionDao.java
 * @Package   	: com.fanglin.common.dao
 * @Version		: 1.0
 * @Date			: 2017-5-14
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.dao;

import com.fanglin.common.po.WXAppSessionPO;
import com.fanglin.core.dao.Dao;

public interface WXAppSessionDao extends Dao<WXAppSessionPO> {
	
	public WXAppSessionPO queryWxAppSessionByCode(String code);
	
	public WXAppSessionPO queryWxAppSessionByOpenid(String openId);
	
	public int deleteWxAppSession(long operateTime);

}

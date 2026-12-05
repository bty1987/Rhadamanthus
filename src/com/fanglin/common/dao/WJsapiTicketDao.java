/**
 * @File Name		: WJsapiTicketDao.java
 * @Package   	: com.fanglin.common.dao
 * @Version		: 1.0
 * @Date			: 2016-5-2
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.dao;

import com.fanglin.common.po.WJsapiTicketPO;
import com.fanglin.core.dao.Dao;

public interface WJsapiTicketDao extends Dao<WJsapiTicketPO> {
	
	public WJsapiTicketPO queryWJsapiTicketForNew(int company);
	
	public int deleteWJsapiTicketByOperateTime(long operateTime);

}

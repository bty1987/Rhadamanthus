/**
 * @File Name		: WXOpenUnionDao.java
 * @Package   	: com.fanglin.common.dao
 * @Version		: 1.0
 * @Date			: 2017-6-1
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.dao;

import com.fanglin.common.po.WXOpenUnionPO;
import com.fanglin.core.dao.Dao;

public interface WXOpenUnionDao extends Dao<WXOpenUnionPO> {
	
	public WXOpenUnionPO queryWxOpenUnion(String openId);
	
	public WXOpenUnionPO queryWxOpenUnion(String unionId, short type);
	
	public WXOpenUnionPO queryWxOpenUnion(String unionId, short type, int company);

}

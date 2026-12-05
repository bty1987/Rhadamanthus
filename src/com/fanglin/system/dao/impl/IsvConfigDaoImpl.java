/**
 * @File Name		: IsvConfigDaoImpl.java
 * @Package   	: com.fanglin.system.dao.impl
 * @Version		: 1.0
 * @Date			: 2017-7-4
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.system.dao.impl;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.system.po.IsvConfigPO;

@Repository("isvConfigDao")
public class IsvConfigDaoImpl extends DaoImpl<IsvConfigPO> implements IsvConfigDao {
	
	public IsvConfigDaoImpl(){
		super(IsvConfigPO.class);
	}

	@Override
	public IsvConfigPO queryIsvConfig(String key) {
		return (IsvConfigPO) session().createCriteria(IsvConfigPO.class).add(Restrictions.eq(IsvConfigPO.COLUMN_KEY_STR, key)).uniqueResult();
	}

	@Override
	public IsvConfigPO queryIsvConfig(String key, int company) {
		return (IsvConfigPO) session().createCriteria(IsvConfigPO.class).add(Restrictions.eq(IsvConfigPO.COLUMN_KEY_STR, key)).add(Restrictions.eq(IsvConfigPO.COLUMN_COMPANY_STR, company)).uniqueResult();
	}

	@Override
	public IsvConfigPO queryIsvConfig(String key, short type, int company) {
		return (IsvConfigPO) session().createCriteria(IsvConfigPO.class).add(Restrictions.eq(IsvConfigPO.COLUMN_KEY_STR, key)).add(Restrictions.eq(IsvConfigPO.COLUMN_COMPANY_STR, company)).add(Restrictions.eq(IsvConfigPO.COLUMN_TYPE_STR, type)).uniqueResult();
	}

}

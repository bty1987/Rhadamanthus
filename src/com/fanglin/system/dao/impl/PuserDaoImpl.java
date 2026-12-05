/**
 * @File Name		: PuserDaoImpl.java
 * @Package   	: com.fanglin.system.dao.impl
 * @Version		: 1.0
 * @Date			: 2018-5-1
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.system.dao.impl;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.system.dao.PuserDao;
import com.fanglin.system.po.PuserPO;

@Repository("puserDao")
public class PuserDaoImpl extends DaoImpl<PuserPO> implements PuserDao {

	public PuserDaoImpl() {
		super(PuserPO.class);
	}

	@Override
	public PuserPO queryPuser(String unionId) {
		return (PuserPO) session().createCriteria(PuserPO.class).add(Restrictions.eq("unionId", unionId)).uniqueResult();
	}

	@Override
	public int deletePuser(String userId) {

		String sql = "delete from hades.puser where userId = :userId";
		session().createSQLQuery(sql).setString("userId", userId).executeUpdate();

		return 0;
	}

}

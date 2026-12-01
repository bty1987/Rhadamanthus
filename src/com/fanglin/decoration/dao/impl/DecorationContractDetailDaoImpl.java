package com.fanglin.decoration.dao.impl;

import java.util.List;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.decoration.dao.DecorationContractDetailDao;
import com.fanglin.decoration.po.DecorationContractDetailPO;

@Repository("decorationContractDetailDao")
public class DecorationContractDetailDaoImpl extends DaoImpl<DecorationContractDetailPO> implements DecorationContractDetailDao {

	public DecorationContractDetailDaoImpl() {
		super(DecorationContractDetailPO.class);
	}

	@Override
	@SuppressWarnings("unchecked")
	public DecorationContractDetailPO queryDecorationContractDetailByDcid(Long dcid) {

		List<DecorationContractDetailPO> list = createCriteria(DecorationContractDetailPO.class).add(Restrictions.eq("dcid", dcid)).list();

		return (list != null && !list.isEmpty()) ? list.get(0) : null;
	}

	@Override
	public int deleteDecorationContractDetailByDcid(Long dcid) {
		return session().createQuery("delete DecorationContractDetailPO where dcid = :dcid").setLong("dcid", dcid).executeUpdate();
	}

}

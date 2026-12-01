package com.fanglin.decoration.dao;

import com.fanglin.core.dao.Dao;
import com.fanglin.decoration.po.DecorationContractDetailPO;

public interface DecorationContractDetailDao extends Dao<DecorationContractDetailPO> {

	public DecorationContractDetailPO queryDecorationContractDetailByDcid(Long dcid);

	public int deleteDecorationContractDetailByDcid(Long dcid);

}

package com.fanglin.factory.dao;

import com.fanglin.core.dao.Dao;
import com.fanglin.factory.po.ServiceAppPO;

public interface ServiceAppDao extends Dao<ServiceAppPO> {

	/**
	 * 按 appId 查集成方配置(60s 本地缓存: 停用/改白名单生效延迟 ≤60s)
	 */
	ServiceAppPO queryServiceApp(String appId);

}

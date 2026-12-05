package com.fanglin.factory.dao.impl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.factory.dao.ServiceAppDao;
import com.fanglin.factory.po.ServiceAppPO;

@Repository("serviceAppDao")
public class ServiceAppDaoImpl extends DaoImpl<ServiceAppPO> implements ServiceAppDao {

	private static final long CACHE_TTL_MILLIS = 60 * 1000L;

	private static final int CACHE_MAX_ENTRIES = 1000;

	private static final class Cached {

		private final ServiceAppPO serviceApp;

		private final long cachedAt;

		private Cached(ServiceAppPO serviceApp, long cachedAt) {
			this.serviceApp = serviceApp;
			this.cachedAt = cachedAt;
		}
	}

	// 未命中也缓存(serviceApp=null), 防伪造 appId 打穿到库
	private static final Map<String, Cached> CACHE = new ConcurrentHashMap<String, Cached>();

	public ServiceAppDaoImpl() {
		super(ServiceAppPO.class);
	}

	@Override
	public ServiceAppPO queryServiceApp(String appId) {

		if (appId == null || appId.isEmpty()) {
			return null;
		}

		long now = System.currentTimeMillis();

		Cached cached = CACHE.get(appId);

		if (cached != null && now - cached.cachedAt < CACHE_TTL_MILLIS) {
			return cached.serviceApp;
		}

		if (CACHE.size() > CACHE_MAX_ENTRIES) {
			CACHE.clear();
		}

		ServiceAppPO serviceAppPO = get(appId);

		if (serviceAppPO != null) {
			// 脱离 session, 缓存对象不受后续 flush 影响
			session().evict(serviceAppPO);
		}

		CACHE.put(appId, new Cached(serviceAppPO, now));

		return serviceAppPO;
	}

}

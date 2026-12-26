package com.fanglin.communion.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.communion.dao.ConstantDao;
import com.fanglin.communion.po.ConstantPO;
import com.fanglin.communion.service.ConstantService;
import com.fanglin.communion.vo.ConstantVO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.Paging;

@Service("constantService")
@Transactional(readOnly = true)
public class ConstantServiceImpl implements ConstantService {

	/**
	 * 常量字典进程内缓存 TTL。常量变更走 addConstant/updateConstant/updateConstantForStatus/deleteConstant
	 * 四个写入口,写后全清本节点缓存;写请求经 server:"communion" 独立部署落库时,本节点(及主站各节点)
	 * 感知不到写事件,靠本 TTL 兜底刷新,最迟 5 分钟一致。
	 */
	private static final long CACHE_TTL = 5 * 60 * 1000L;

	private static final ConcurrentHashMap<String, ConstantCacheEntry> CACHE = new ConcurrentHashMap<String, ConstantCacheEntry>();

	private static volatile long VERSION_VALUE = 0L;

	private static volatile long VERSION_AT = 0L;

	/**
	 * 常量缓存条目:列表 + 装载时间。装载竞争为良性(并发 miss 重复查库后后写覆盖,内容幂等)。
	 */
	private static class ConstantCacheEntry {

		private final long createdAt = System.currentTimeMillis();

		private final List<ConstantVO> constants;

		ConstantCacheEntry(List<ConstantVO> constants) {
			this.constants = constants;
		}

		List<ConstantVO> getConstants() {
			return constants;
		}

		boolean isExpired() {
			return System.currentTimeMillis() - createdAt > CACHE_TTL;
		}
	}

	@Autowired
	private ConstantDao constantDao;

	@Override
	public void pageConstant(Paging paging, List<Filter> filters) {

		List<ConstantPO> constantPOs = constantDao.pageConstant(paging, filters);
		List<ConstantVO> constantVOs = new ArrayList<ConstantVO>();

		for (ConstantPO constantPO : constantPOs) {

			ConstantVO constantVO = new ConstantVO();

			BeanUtil.copyPropertie(constantPO, constantVO);
			BeanUtil.copyProperties(constantPO.getModule(), constantVO.getModule());

			constantVOs.add(constantVO);

		}
		paging.setData(constantVOs);
	}

	@Override
	public List<ConstantVO> queryConstant(ConstantVO constantVO) {

		if (constantVO == null) constantVO = new ConstantVO();

		String key = constantVO.getModule() + "|" + constantVO.getClazz() + "|" + constantVO.getType();

		ConstantCacheEntry entry = CACHE.get(key);

		if (entry == null || entry.isExpired()) {
			entry = new ConstantCacheEntry(queryAndConvert(constantVO));
			CACHE.put(key, entry);
		}

		// 浅拷贝列表壳,防调用方增删污染缓存;VO 元素只读使用(唯一调用方 ConstantAction 为 JSON 序列化)
		return new ArrayList<ConstantVO>(entry.getConstants());
	}

	private List<ConstantVO> queryAndConvert(ConstantVO constantVO) {

		List<ConstantPO> constantPOs = constantDao.queryConstant(constantVO.getModule(), constantVO.getClazz(), constantVO.getType());
		List<ConstantVO> constantVOs = new ArrayList<ConstantVO>();

		for (ConstantPO constantPO : constantPOs) {

			ConstantVO vo = new ConstantVO();

			BeanUtil.copyProperties(constantPO, vo);

			constantVOs.add(vo);
		}

		return constantVOs;
	}

	@Override
	public long queryConstantVersion() {

		if (VERSION_AT == 0L || System.currentTimeMillis() - VERSION_AT > CACHE_TTL) {

			long version = constantDao.sumConstantVersion();

			// 版本变化说明库内常量已变更(可能由其他节点写入),先清字典缓存再发布新版本号,
			// 防止前端拿到"新版本号+旧数据"并长期落盘
			if (version != VERSION_VALUE) {
				CACHE.clear();
			}

			VERSION_VALUE = version;
			VERSION_AT = System.currentTimeMillis();
		}

		return VERSION_VALUE;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addConstant(ConstantVO constantVO) {

		ConstantPO constantPO = new ConstantPO();

		BeanUtil.copyProperties(constantVO, constantPO);

		constantDao.save(constantPO);

		evictCache();

		return 0;

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateConstant(ConstantVO constantVO) throws FLException {

		ConstantPO constantPO = constantDao.get(constantVO.getCid());

		BeanUtil.copyProperties(constantVO, constantPO);

		constantDao.update(constantPO);

		evictCache();

		return 0;

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateConstantForStatus(ConstantVO constantVO) throws FLException {

		ConstantPO constantPO = constantDao.get(constantVO.getCid());

		BeanUtil.copyProperties(constantVO, constantPO);
		constantPO.setStatus(constantVO.getStatus());

		constantDao.update(constantPO);

		evictCache();

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteConstant(ConstantVO constantVO) throws FLException {

		Long cid = constantVO.getCid();

		constantDao.deleteById(cid);

		evictCache();

		return 0;
	}

	private void evictCache() {
		CACHE.clear();
		VERSION_AT = 0L;
	}
}

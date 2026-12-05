/**
 * @File Name		: IpRateLimiter.java
 * @Package   	: com.fanglin.core.security
 * @Version		: 1.0
 * @Date			: 2026-12-05
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 按 key(通常为来源IP) 的滑动窗口计数限速(内存版, 单实例口径; 多实例各自计数, 足以抬高爆破/预言攻击成本)
 */

package com.fanglin.core.security;

import java.util.Deque;
import java.util.LinkedList;
import java.util.concurrent.ConcurrentHashMap;

public class IpRateLimiter {

	private static final int MAX_KEYS = 10000;

	private final ConcurrentHashMap<String, Deque<Long>> log = new ConcurrentHashMap<String, Deque<Long>>();

	private final int limit;

	private final long windowMillis;

	public IpRateLimiter(int limit, long windowMillis) {
		this.limit = limit;
		this.windowMillis = windowMillis;
	}

	/**
	 * 窗口内计数是否已达上限
	 */
	public boolean isLimited(String key) {

		Deque<Long> hits = log.get(key == null ? "" : key);

		if (hits == null) {
			return false;
		}

		long now = System.currentTimeMillis();

		synchronized (hits) {

			while (!hits.isEmpty() && now - hits.peekFirst() > windowMillis) {
				hits.pollFirst();
			}

			return hits.size() >= limit;
		}
	}

	/**
	 * 记一次(失败或调用)
	 */
	public void record(String key) {

		if (log.size() > MAX_KEYS) {
			log.clear(); // 防极端来源数撑爆内存, 清空仅影响计数
		}

		String k = key == null ? "" : key;

		Deque<Long> hits = log.get(k);

		if (hits == null) {

			hits = new LinkedList<Long>();

			Deque<Long> old = log.putIfAbsent(k, hits);

			if (old != null) {
				hits = old;
			}
		}

		synchronized (hits) {
			hits.addLast(System.currentTimeMillis());
		}
	}

	/**
	 * 先判再记: 未超限则计一次并返回 false; 超限返回 true(不再累计)
	 */
	public boolean hit(String key) {

		if (isLimited(key)) {
			return true;
		}

		record(key);

		return false;
	}

	public void clear(String key) {
		log.remove(key == null ? "" : key);
	}

}

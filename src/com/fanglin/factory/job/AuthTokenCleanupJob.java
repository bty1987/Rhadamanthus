/**
 * @File Name		: AuthTokenCleanupJob.java
 * @Package   	: com.fanglin.factory.job
 * @Version		: 1.0
 * @Date			: 2026-12-04
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: E9 — 清理硬顶已过保留期的 T1- 令牌行
 *                  免登一步签发每次进入签一枚令牌, 兼容期老客户端还会多签不用的, authtoken 行持续增长;
 *                  每天 03:30 删除 expireTime 早于 (now - authTokenRetentionDays, 缺省 7 天) 的行(含已吊销行, 保留期内供审计)。
 *                  多节点同时执行为幂等删除, 无副作用。
 */

package com.fanglin.factory.job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.fanglin.factory.service.AuthTokenService;
import com.fanglin.utils.SystemConfig;

@Component
public class AuthTokenCleanupJob {

	private static final Logger logger = LoggerFactory.getLogger(AuthTokenCleanupJob.class);

	@Autowired
	private AuthTokenService authTokenService;

	@Scheduled(cron = "0 30 3 * * ?")
	public void cleanupExpiredToken() {

		try {
			int retentionDays = SystemConfig.getInt("authTokenRetentionDays", 7);

			int count = authTokenService.purgeExpired(retentionDays);

			logger.info("[authtoken-cleanup] deleted {} rows (retentionDays={})", count, retentionDays);
		} catch (Throwable t) {
			// 定时任务不抛异常, 避免调度器停止后续调度
			logger.error("[authtoken-cleanup] job failed", t);
		}
	}

}

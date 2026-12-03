package com.fanglin.core.security;

import com.fanglin.utils.SystemConfig;

/**
 * @File Name	: AuthKeyManager.java
 * @Package   	: com.fanglin.core.security
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 认证域密钥管理器 — 会话密钥与验证码密钥, 与数据密钥(encryptKey/KeyManager)强制分离
 *
 * 背景(2026-12-03 P0 安全事件): encryptKey 一组密钥身兼"会话令牌加解密"与"敏感数据加解密"两职,
 * 会话密钥轮换会连带使存量敏感数据不可解密(数据事故), 且密钥经由验证码密文/静态secret散落客户端。
 *
 * 会话密钥(authKey/authIv)优先级(高→低):
 *   1. JVM启动参数: -Dfanglin.auth.key / -Dfanglin.auth.iv
 *   2. 环境变量:    FANGLIN_AUTH_KEY / FANGLIN_AUTH_IV
 *   3. 配置文件:    sysconfig.properties 中 authKey / authIv
 *   4. 兜底:       encryptKey / encryptIv (初值与现网一致, 部署零感; P4 轮换只动 authKey)
 *
 * 验证码密钥(verifyKey/verifyIv)优先级同上, 配置名 verifyKey / verifyIv, 兜底 encryptKey。
 * 验证码密文(securityCode)经客户端透传(queryVode→verifyCode图片流→doLogin校验),
 * 与会话密钥分离后, 任一密钥泄露不再横向打通另一域; P4 只轮 authKey 不影响存量数据解密。
 *
 * JDK1.7 兼容: 不使用 java.util.Base64/java.time/lambda。
 */
public class AuthKeyManager {

    // ========== 会话域 JVM 参数名 ==========
    private static final String AUTH_KEY_PROP = "fanglin.auth.key";
    private static final String AUTH_IV_PROP  = "fanglin.auth.iv";

    // ========== 验证码域 JVM 参数名 ==========
    private static final String VERIFY_KEY_PROP = "fanglin.verify.key";
    private static final String VERIFY_IV_PROP  = "fanglin.verify.iv";

    // ========== 会话域缓存 ==========
    private static String cachedAuthKey = null;
    private static String cachedAuthIv  = null;

    // ========== 验证码域缓存 ==========
    private static String cachedVerifyKey = null;
    private static String cachedVerifyIv  = null;

    // ========== 会话密钥(authKey) ==========

    public static String getAuthKey() {

        if (cachedAuthKey != null) {
            return cachedAuthKey;
        }

        String key = System.getProperty(AUTH_KEY_PROP);

        if (isEmpty(key)) {
            key = System.getenv("FANGLIN_AUTH_KEY");
        }

        if (isEmpty(key)) {
            key = SystemConfig.getString("authKey", null);
        }

        if (isEmpty(key)) {
            key = SystemConfig.getString("encryptKey"); // 兜底: 初值=现网值, 部署零感
        }

        cachedAuthKey = key.trim();

        return cachedAuthKey;
    }

    public static String getAuthIv() {

        if (cachedAuthIv != null) {
            return cachedAuthIv;
        }

        String iv = System.getProperty(AUTH_IV_PROP);

        if (isEmpty(iv)) {
            iv = System.getenv("FANGLIN_AUTH_IV");
        }

        if (isEmpty(iv)) {
            iv = SystemConfig.getString("authIv", null);
        }

        if (isEmpty(iv)) {
            iv = SystemConfig.getString("encryptIv");
        }

        cachedAuthIv = iv.trim();

        return cachedAuthIv;
    }

    // ========== 验证码密钥(verifyKey) ==========

    public static String getVerifyKey() {

        if (cachedVerifyKey != null) {
            return cachedVerifyKey;
        }

        String key = System.getProperty(VERIFY_KEY_PROP);

        if (isEmpty(key)) {
            key = System.getenv("FANGLIN_VERIFY_KEY");
        }

        if (isEmpty(key)) {
            key = SystemConfig.getString("verifyKey", null);
        }

        if (isEmpty(key)) {
            key = SystemConfig.getString("encryptKey"); // 兜底: 未配置独立验证码密钥时保持现网行为
        }

        cachedVerifyKey = key.trim();

        return cachedVerifyKey;
    }

    public static String getVerifyIv() {

        if (cachedVerifyIv != null) {
            return cachedVerifyIv;
        }

        String iv = System.getProperty(VERIFY_IV_PROP);

        if (isEmpty(iv)) {
            iv = System.getenv("FANGLIN_VERIFY_IV");
        }

        if (isEmpty(iv)) {
            iv = SystemConfig.getString("verifyIv", null);
        }

        if (isEmpty(iv)) {
            iv = SystemConfig.getString("encryptIv");
        }

        cachedVerifyIv = iv.trim();

        return cachedVerifyIv;
    }

    /**
     * 清空缓存(仅测试用; 生产轮换密钥走重启加载新 sysconfig)
     */
    public static void resetCache() {
        cachedAuthKey = null;
        cachedAuthIv = null;
        cachedVerifyKey = null;
        cachedVerifyIv = null;
    }

    private static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
}

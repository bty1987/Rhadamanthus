/**
 * @File Name		: AuthTokenPO.java
 * @Package   	: com.fanglin.factory.po
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: T1- 会话令牌持久化 — 服务端只存 SHA-256(token), 令牌可吊销/滑动续期/硬顶过期
 *                  (authentication 升级方案 §3.1; 老自包含加密串并行保留, P4 下线)
 */

package com.fanglin.factory.po;

import static javax.persistence.GenerationType.IDENTITY;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "authtoken", catalog = "communion")
public class AuthTokenPO implements java.io.Serializable {

	private static final long serialVersionUID = 6231450987341209471L;

	/** 客户端类型: PC(硬顶12h/滑动30min) */
	public static final int CLIENT_PC_INT = 0;

	/** 客户端类型: H5/钉钉H5(硬顶30d/滑动7d) */
	public static final int CLIENT_H5_INT = 1;

	/** 客户端类型: 小程序 */
	public static final int CLIENT_MINI_INT = 2;

	/** 客户端类型: 服务代理(On-Behalf-Of, P3) */
	public static final int CLIENT_PROXY_INT = 4;

	/** 客户端类型: 集成方服务令牌(appId+appSecret 换取, 硬顶=serviceapp.tokenTtl 不续期, 接口/IP白名单) */
	public static final int CLIENT_SERVICE_INT = 5;

	/** 客户端类型: AI 工具(A1- 前缀, 硬顶12h/闲置2h, 只能调网关接口, 见 agent 模块) */
	public static final int CLIENT_AGENT_INT = 6;

	public static final String COLUMN_TOKENHASH_STR = "tokenHash";

	public static final String COLUMN_UID_STR = "uid";

	private long id;

	private String tokenHash;

	private String uid;

	private int companyId;

	private int clientType;

	private String loginIp;

	private String uaFp;

	private long createTime;

	private long lastActive;

	private long expireTime;

	private short revokeFlag;

	private String revokeReason;

	// 密码加固(方案§3.4): 1=仅限改密令牌(弱/默认/临时密码账号), 拦截器按白名单放行
	private short restricted;

	// 集成方服务令牌: 签发方 serviceapp.appId(普通会话为空)
	private String appId;

	public AuthTokenPO() {
		super();
	}

	public AuthTokenPO(String tokenHash, String uid, int companyId, int clientType, String loginIp, String uaFp, long createTime, long lastActive, long expireTime) {
		super();
		this.tokenHash = tokenHash;
		this.uid = uid;
		this.companyId = companyId;
		this.clientType = clientType;
		this.loginIp = loginIp;
		this.uaFp = uaFp;
		this.createTime = createTime;
		this.lastActive = lastActive;
		this.expireTime = expireTime;
		this.revokeFlag = 0;
	}

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "id")
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	@Column(name = "tokenHash", unique = true, length = 64)
	public String getTokenHash() {
		return tokenHash;
	}

	public void setTokenHash(String tokenHash) {
		this.tokenHash = tokenHash;
	}

	@Column(name = "uid", length = 20)
	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	@Column(name = "companyId")
	public int getCompanyId() {
		return companyId;
	}

	public void setCompanyId(int companyId) {
		this.companyId = companyId;
	}

	@Column(name = "clientType")
	public int getClientType() {
		return clientType;
	}

	public void setClientType(int clientType) {
		this.clientType = clientType;
	}

	@Column(name = "loginIp", length = 45)
	public String getLoginIp() {
		return loginIp;
	}

	public void setLoginIp(String loginIp) {
		this.loginIp = loginIp;
	}

	@Column(name = "uaFp", length = 64)
	public String getUaFp() {
		return uaFp;
	}

	public void setUaFp(String uaFp) {
		this.uaFp = uaFp;
	}

	@Column(name = "createTime")
	public long getCreateTime() {
		return createTime;
	}

	public void setCreateTime(long createTime) {
		this.createTime = createTime;
	}

	@Column(name = "lastActive")
	public long getLastActive() {
		return lastActive;
	}

	public void setLastActive(long lastActive) {
		this.lastActive = lastActive;
	}

	@Column(name = "expireTime")
	public long getExpireTime() {
		return expireTime;
	}

	public void setExpireTime(long expireTime) {
		this.expireTime = expireTime;
	}

	@Column(name = "revokeFlag")
	public short getRevokeFlag() {
		return revokeFlag;
	}

	public void setRevokeFlag(short revokeFlag) {
		this.revokeFlag = revokeFlag;
	}

	@Column(name = "revokeReason", length = 64)
	public String getRevokeReason() {
		return revokeReason;
	}

	public void setRevokeReason(String revokeReason) {
		this.revokeReason = revokeReason;
	}

	@Column(name = "restricted")
	public short getRestricted() {
		return restricted;
	}

	public void setRestricted(short restricted) {
		this.restricted = restricted;
	}

	@Column(name = "appId", length = 32)
	public String getAppId() {
		return appId;
	}

	public void setAppId(String appId) {
		this.appId = appId;
	}

}

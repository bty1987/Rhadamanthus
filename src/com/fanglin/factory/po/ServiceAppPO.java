/**
 * @File Name		: ServiceAppPO.java
 * @Package   	: com.fanglin.factory.po
 * @Version		: 1.0
 * @Date			: 2026-12-05
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 集成方(服务)凭证 — appId + appSecret 换短时 T1- 令牌(client credentials),
 *                  替代集成方长期持有的固定 authentication; 令牌绑定专用账号 + 接口白名单 + 来源IP白名单
 */

package com.fanglin.factory.po;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "serviceapp", catalog = "communion")
public class ServiceAppPO implements java.io.Serializable {

	private static final long serialVersionUID = 3918274650129384756L;

	public static final short STATUS_ENABLE_INT = 0;

	public static final short STATUS_DISABLE_INT = 1;

	/** issueUserToken 出票范围: 仅绑定账号同公司的在职用户(缺省) */
	public static final String SCOPE_COMPANY_STR = "COMPANY";

	/** issueUserToken 出票范围: 不限公司(全量在职用户, 需显式配置) */
	public static final String SCOPE_ALL_STR = "ALL";

	private String appId;

	private String name;

	/** SHA-256(appSecret) 十六进制; 服务端不存 secret 原文 */
	private String secretHash;

	/** 绑定的集成方专用账号(user.userId) */
	private String uid;

	/** 允许调用的 action 名, 逗号分隔; 不支持通配 */
	private String operations;

	/** 允许的来源 IP, 逗号分隔; 空=不限(不推荐) */
	private String ipWhitelist;

	/** 令牌有效期(秒), 硬顶不续期 */
	private int tokenTtl;

	/** issueUserToken 出票范围: COMPANY=仅绑定账号同公司(缺省) / ALL=不限 */
	private String userScope;

	private short status;

	private Timestamp createTime;

	private Timestamp updateTime;

	public ServiceAppPO() {
		super();
	}

	@Id
	@Column(name = "appId", length = 32)
	public String getAppId() {
		return appId;
	}

	public void setAppId(String appId) {
		this.appId = appId;
	}

	@Column(name = "name", length = 64)
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Column(name = "secretHash", length = 64)
	public String getSecretHash() {
		return secretHash;
	}

	public void setSecretHash(String secretHash) {
		this.secretHash = secretHash;
	}

	@Column(name = "uid", length = 20)
	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	@Column(name = "operations", length = 2000)
	public String getOperations() {
		return operations;
	}

	public void setOperations(String operations) {
		this.operations = operations;
	}

	@Column(name = "ipWhitelist", length = 500)
	public String getIpWhitelist() {
		return ipWhitelist;
	}

	public void setIpWhitelist(String ipWhitelist) {
		this.ipWhitelist = ipWhitelist;
	}

	@Column(name = "tokenTtl")
	public int getTokenTtl() {
		return tokenTtl;
	}

	public void setTokenTtl(int tokenTtl) {
		this.tokenTtl = tokenTtl;
	}

	@Column(name = "userScope", length = 16)
	public String getUserScope() {
		return userScope;
	}

	public void setUserScope(String userScope) {
		this.userScope = userScope;
	}

	@Column(name = "status")
	public short getStatus() {
		return status;
	}

	public void setStatus(short status) {
		this.status = status;
	}

	@Column(name = "createTime", insertable = false, updatable = false)
	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	@Column(name = "updateTime", insertable = false, updatable = false)
	public Timestamp getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Timestamp updateTime) {
		this.updateTime = updateTime;
	}

}

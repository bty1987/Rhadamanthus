/**
 * @File Name		: AuthRevokePO.java
 * @Package   	: com.fanglin.factory.po
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 老格式会话吊销清单 — 改密/禁用/重置时按 uid 记吊销时间点
 *                  老自包含加密串内含签发时间戳(updateTime), 拦截器比对 签发时间 < 吊销时间 即拒
 *                  (logininfo 是扫码中转表非会话表, 老会话无服务端状态, 此表补足"改密全踢"能力)
 */

package com.fanglin.factory.po;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "authrevoke", catalog = "communion")
public class AuthRevokePO implements java.io.Serializable {

	private static final long serialVersionUID = 5892347102384561209L;

	public static final String COLUMN_UID_STR = "uid";

	private String uid;

	private long revokeTime;

	private String reason;

	private long createTime;

	public AuthRevokePO() {
		super();
	}

	public AuthRevokePO(String uid, long revokeTime, String reason, long createTime) {
		super();
		this.uid = uid;
		this.revokeTime = revokeTime;
		this.reason = reason;
		this.createTime = createTime;
	}

	@Id
	@Column(name = "uid", length = 20)
	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	@Column(name = "revokeTime")
	public long getRevokeTime() {
		return revokeTime;
	}

	public void setRevokeTime(long revokeTime) {
		this.revokeTime = revokeTime;
	}

	@Column(name = "reason", length = 64)
	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	@Column(name = "createTime")
	public long getCreateTime() {
		return createTime;
	}

	public void setCreateTime(long createTime) {
		this.createTime = createTime;
	}

}

/**
 * @File Name		: AgentLoginPO.java
 * @Package   	: com.fanglin.agent.po
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具登录申请 — 只存 deviceSecret 的 SHA-256, 不存令牌
 */

package com.fanglin.agent.po;

import static javax.persistence.GenerationType.IDENTITY;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "agentlogin", catalog = "communion")
public class AgentLoginPO implements Serializable {

	private static final long serialVersionUID = 5120260871234509871L;

	/** 待确认 */
	public static final short STATUS_INIT_INT = 0;

	/** 已确认, 待 CLI 领取 */
	public static final short STATUS_CONFIRM_INT = 1;

	/** 已领取(令牌已签发, 不可再次领取) */
	public static final short STATUS_FINISH_INT = 2;

	/** 已拒绝 */
	public static final short STATUS_REJECT_INT = 3;

	private long alid;

	private String userCode;

	private String secretHash;

	private String deviceName;

	private String ip;

	private String userId;

	private int company;

	private short status;

	private long createTime;

	private long expireTime;

	public AgentLoginPO() {
		super();
	}

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "alid")
	public long getAlid() {
		return alid;
	}

	public void setAlid(long alid) {
		this.alid = alid;
	}

	@Column(name = "userCode")
	public String getUserCode() {
		return userCode;
	}

	public void setUserCode(String userCode) {
		this.userCode = userCode;
	}

	@Column(name = "secretHash")
	public String getSecretHash() {
		return secretHash;
	}

	public void setSecretHash(String secretHash) {
		this.secretHash = secretHash;
	}

	@Column(name = "deviceName")
	public String getDeviceName() {
		return deviceName;
	}

	public void setDeviceName(String deviceName) {
		this.deviceName = deviceName;
	}

	@Column(name = "ip")
	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	@Column(name = "userId")
	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	@Column(name = "company")
	public int getCompany() {
		return company;
	}

	public void setCompany(int company) {
		this.company = company;
	}

	@Column(name = "status")
	public short getStatus() {
		return status;
	}

	public void setStatus(short status) {
		this.status = status;
	}

	@Column(name = "createTime")
	public long getCreateTime() {
		return createTime;
	}

	public void setCreateTime(long createTime) {
		this.createTime = createTime;
	}

	@Column(name = "expireTime")
	public long getExpireTime() {
		return expireTime;
	}

	public void setExpireTime(long expireTime) {
		this.expireTime = expireTime;
	}

}

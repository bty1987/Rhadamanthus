package com.fanglin.information.po;

import static javax.persistence.GenerationType.IDENTITY;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 短信验证码(2026-12-05): 登录后短信二验 — 服务端生成/存码(手机号AES加密+码只存SHA-256), 客户端不持任何密文;
 * 单次有效, 5min TTL; 替代平台 queryVode(已不发短信)链路
 */
@Entity
@Table(name = "smscode", catalog = "communion")
public class SmsCodePO implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final short USEDFLAG_UNUSED_INT = 0;

	public static final short USEDFLAG_USED_INT = 1;

	/** 作废: 连续错误达上限 */
	public static final short USEDFLAG_VOID_INT = 2;

	private long scid;

	// 手机号(AES加密存储, 查询走 getAllEncryptedForms 三形态)
	private String phone;

	// SHA-256(验证码) hex64 — 泄库不可逆推
	private String codeHash;

	private Timestamp expireTime;

	private short usedFlag;

	// 校验失败次数(达上限即作废, 防暴力枚举 6 位码)
	private int failCount;

	private Timestamp createTime;

	public SmsCodePO() {
		super();
	}

	public SmsCodePO(String phone, String codeHash, Timestamp expireTime) {
		super();
		this.phone = phone;
		this.codeHash = codeHash;
		this.expireTime = expireTime;
		this.usedFlag = USEDFLAG_UNUSED_INT;
		this.createTime = new Timestamp(System.currentTimeMillis());
	}

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "scid")
	public long getScid() {
		return scid;
	}

	public void setScid(long scid) {
		this.scid = scid;
	}

	@Column(name = "phone")
	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	@Column(name = "codeHash")
	public String getCodeHash() {
		return codeHash;
	}

	public void setCodeHash(String codeHash) {
		this.codeHash = codeHash;
	}

	@Column(name = "expireTime")
	public Timestamp getExpireTime() {
		return expireTime;
	}

	public void setExpireTime(Timestamp expireTime) {
		this.expireTime = expireTime;
	}

	@Column(name = "usedFlag")
	public short getUsedFlag() {
		return usedFlag;
	}

	public void setUsedFlag(short usedFlag) {
		this.usedFlag = usedFlag;
	}

	@Column(name = "failCount")
	public int getFailCount() {
		return failCount;
	}

	public void setFailCount(int failCount) {
		this.failCount = failCount;
	}

	@Column(name = "createTime")
	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

}

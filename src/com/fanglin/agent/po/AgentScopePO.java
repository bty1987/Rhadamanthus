/**
 * @File Name		: AgentScopePO.java
 * @Package   	: com.fanglin.agent.po
 * @Version		: 1.0
 * @Date			: 2026-12-27
 * @Copyright	: Copyright Creators 2014
 * @Describing	: AI 工具公司级数据授权 — 人/角 × 权 × 司
 */

package com.fanglin.agent.po;

import static javax.persistence.GenerationType.IDENTITY;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "agentscope", catalog = "communion")
public class AgentScopePO implements Serializable {

	private static final long serialVersionUID = 3320260871234509872L;

	/** 按角色授权: targetId=role.rid */
	public static final short TARGETTYPE_ROLE_INT = 0;

	/** 按人员授权: targetId=user.uid */
	public static final short TARGETTYPE_USER_INT = 1;

	/** 对全部命令生效 */
	public static final int OID_ALL_INT = 0;

	public static final short STATUS_ENABLE_INT = 0;

	public static final short STATUS_DISABLE_INT = 1;

	private long asid;

	private short targetType;

	private int targetId;

	private int oid;

	private int company;

	private short status;

	private Integer cuid;

	private Timestamp createTime;

	public AgentScopePO() {
		super();
	}

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "asid")
	public long getAsid() {
		return asid;
	}

	public void setAsid(long asid) {
		this.asid = asid;
	}

	@Column(name = "targetType")
	public short getTargetType() {
		return targetType;
	}

	public void setTargetType(short targetType) {
		this.targetType = targetType;
	}

	@Column(name = "targetId")
	public int getTargetId() {
		return targetId;
	}

	public void setTargetId(int targetId) {
		this.targetId = targetId;
	}

	@Column(name = "oid")
	public int getOid() {
		return oid;
	}

	public void setOid(int oid) {
		this.oid = oid;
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

	@Column(name = "cuid")
	public Integer getCuid() {
		return cuid;
	}

	public void setCuid(Integer cuid) {
		this.cuid = cuid;
	}

	@Column(name = "createTime")
	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

}

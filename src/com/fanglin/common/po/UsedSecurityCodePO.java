/**
 * @File Name		: UsedSecurityCodePO.java
 * @Package   	: com.fanglin.common.po
 * @Version		: 1.0
 * @Date			: 2026-12-03
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 验证码一次性消费表 — securityCode 密文 SHA-256 落库, 同一密文二次提交即拒
 *                  (12-03 攻击者自动化登录修复: 密文经客户端透传, 必须防同密文重放; DB 表跨 6 台应用机共享)
 */

package com.fanglin.common.po;

import static javax.persistence.GenerationType.IDENTITY;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "usedsecuritycode", catalog = "communion")
public class UsedSecurityCodePO implements java.io.Serializable {

	private static final long serialVersionUID = 4982130475623908124L;

	public static final String COLUMN_CODEHASH_STR = "codeHash";

	private int id;

	private String codeHash;

	private long createTime;

	public UsedSecurityCodePO() {
		super();
	}

	public UsedSecurityCodePO(String codeHash, long createTime) {
		super();
		this.codeHash = codeHash;
		this.createTime = createTime;
	}

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "id")
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	@Column(name = "codeHash", length = 64)
	public String getCodeHash() {
		return codeHash;
	}

	public void setCodeHash(String codeHash) {
		this.codeHash = codeHash;
	}

	@Column(name = "createTime")
	public long getCreateTime() {
		return createTime;
	}

	public void setCreateTime(long createTime) {
		this.createTime = createTime;
	}

}

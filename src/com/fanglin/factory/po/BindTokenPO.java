/**
 * @File Name		: BindTokenPO.java
 * @Package   	: com.fanglin.factory.po
 * @Version		: 1.0
 * @Date			: 2026-12-04
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 小程序绑定令牌 — PC 企微扫码登录成功后签发的一次性绑定码
 *                  员工微信扫小程序码(scene=token) → bindByWeChatCodeToken 校验后
 *                  写 hades.puser(unionId↔userId) 并签发小程序 T1-, 完成"扫码=绑定+登录"
 *                  令牌由 PC 登录态(强身份)签发, 客户端不可指定 userId — 绑定不可伪造
 */

package com.fanglin.factory.po;

import static javax.persistence.GenerationType.IDENTITY;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "bindtoken", catalog = "communion")
public class BindTokenPO implements java.io.Serializable {

	private static final long serialVersionUID = 7245901836472910584L;

	public static final String COLUMN_TOKEN_STR = "token";

	private long btId;

	private String token;

	private String userId;

	private String loginIp;

	private long createTime;

	private long expireTime;

	private short usedFlag;

	private Long usedTime;

	public BindTokenPO() {
		super();
	}

	public BindTokenPO(String token, String userId, String loginIp, long createTime, long expireTime) {
		super();
		this.token = token;
		this.userId = userId;
		this.loginIp = loginIp;
		this.createTime = createTime;
		this.expireTime = expireTime;
		this.usedFlag = 0;
	}

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "btId")
	public long getBtId() {
		return btId;
	}

	public void setBtId(long btId) {
		this.btId = btId;
	}

	@Column(name = "token", unique = true, length = 64)
	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	@Column(name = "userId", length = 20)
	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	@Column(name = "loginIp", length = 45)
	public String getLoginIp() {
		return loginIp;
	}

	public void setLoginIp(String loginIp) {
		this.loginIp = loginIp;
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

	@Column(name = "usedFlag")
	public short getUsedFlag() {
		return usedFlag;
	}

	public void setUsedFlag(short usedFlag) {
		this.usedFlag = usedFlag;
	}

	@Column(name = "usedTime")
	public Long getUsedTime() {
		return usedTime;
	}

	public void setUsedTime(Long usedTime) {
		this.usedTime = usedTime;
	}

}

/**
 * @File Name		: PaymentGovernPO.java
 * @Package   	: com.fanglin.payment.service.impl
 * @Version		: 1.0
 * @Date			: 2016-7-6
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.payment.po;

import static javax.persistence.GenerationType.IDENTITY;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "paymentgovern", catalog = "hades")
public class PaymentGovernPO implements java.io.Serializable {

	private static final long serialVersionUID = 1556916176944651207L;
	
	public static final short STATUS_INIT_INT = 0;
	
	public static final short STATUS_HANDLE_INT = 1;
	
	public static final short STATUS_FINISH_INT = 2;
	
	public static final short TYPE_UNIFIEDORDER_INT = 1;
	
	public static final short TYPE_TRANSFERS_INT = 2;
	
	private long pgId;
	
	private String openid;
	
	private String tradeno;
	
	private long pid;
	
	private short type;
	
	private short status;

	public PaymentGovernPO() {
		super();
	}

	public PaymentGovernPO(String openid, String tradeno, short type, short status) {
		this.openid = openid;
		this.tradeno = tradeno;
		this.type = type;
		this.status = status;
	}

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "pgId")
	public long getPgId() {
		return pgId;
	}

	public void setPgId(long pgId) {
		this.pgId = pgId;
	}

	@Column(name = "openid")
	public String getOpenid() {
		return openid;
	}

	public void setOpenid(String openid) {
		this.openid = openid;
	}

	@Column(name = "tradeno")
	public String getTradeno() {
		return tradeno;
	}

	public void setTradeno(String tradeno) {
		this.tradeno = tradeno;
	}

	@Column(name = "pid")
	public long getPid() {
		return pid;
	}

	public void setPid(long pid) {
		this.pid = pid;
	}

	@Column(name = "type")
	public short getType() {
		return type;
	}

	public void setType(short type) {
		this.type = type;
	}

	@Column(name = "status")
	public short getStatus() {
		return status;
	}

	public void setStatus(short status) {
		this.status = status;
	}

}

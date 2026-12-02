package com.fanglin.communion.po;

import static javax.persistence.GenerationType.IDENTITY;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 楼号明文查询记录(照 CustomerRecordPO 模板): queryHouseNumberForPlaintext 每次查询落一行, 可追溯谁查了哪栋楼
 */
@Entity
@Table(name = "housenumberrecord", catalog = "communion")
public class HouseNumberRecordPO implements Serializable {

	private static final long serialVersionUID = 1L;

	public static final short TYPE_QUERY_INT = 0;

	private long hnrid;

	private int hid;

	// 查询上下文(装修单号, 可空)
	private String orderId;

	private short type;

	private int operaterUid;

	private Timestamp operateTime;

	private int company;

	public HouseNumberRecordPO() {
		super();
	}

	public HouseNumberRecordPO(int hid, String orderId, short type, int operaterUid, int company) {
		super();
		this.hid = hid;
		this.orderId = orderId;
		this.type = type;
		this.operaterUid = operaterUid;
		this.company = company;
		this.operateTime = new Timestamp(System.currentTimeMillis());
	}

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "hnrid")
	public long getHnrid() {
		return hnrid;
	}

	public void setHnrid(long hnrid) {
		this.hnrid = hnrid;
	}

	@Column(name = "hid")
	public int getHid() {
		return hid;
	}

	public void setHid(int hid) {
		this.hid = hid;
	}

	@Column(name = "orderId")
	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	@Column(name = "type")
	public short getType() {
		return type;
	}

	public void setType(short type) {
		this.type = type;
	}

	@Column(name = "operaterUid")
	public int getOperaterUid() {
		return operaterUid;
	}

	public void setOperaterUid(int operaterUid) {
		this.operaterUid = operaterUid;
	}

	@Column(name = "operateTime")
	public Timestamp getOperateTime() {
		return operateTime;
	}

	public void setOperateTime(Timestamp operateTime) {
		this.operateTime = operateTime;
	}

	@Column(name = "company")
	public int getCompany() {
		return company;
	}

	public void setCompany(int company) {
		this.company = company;
	}

}

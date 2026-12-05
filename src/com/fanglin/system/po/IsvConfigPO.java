package com.fanglin.system.po;

import static javax.persistence.GenerationType.IDENTITY;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "isvconfig", catalog = "hades")
public class IsvConfigPO implements java.io.Serializable {

	private static final long serialVersionUID = -2942831211522113737L;

	public static final String COLUMN_KEY_STR = "key";

	public static final String COLUMN_TYPE_STR = "type";

	public static final String COLUMN_COMPANY_STR = "company";

	public static final short TYPE_WEIXIN_PUBLIC_INT = 0;

	public static final short TYPE_WEIXIN_APPLET_INT = 1;

	public static final short TYPE_DINGTALK_INT = 2;

	public static final short TYPE_SMS_INT = 3;

	private long icid;

	private String key;

	private String value;

	private short type;

	private int company;

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "icid")
	public long getIcid() {
		return this.icid;
	}

	public void setIcid(long icid) {
		this.icid = icid;
	}

	@Column(name = "key")
	public String getKey() {
		return this.key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	@Column(name = "value")
	public String getValue() {
		return this.value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	@Column(name = "type")
	public short getType() {
		return this.type;
	}

	public void setType(short type) {
		this.type = type;
	}

	@Column(name = "company")
	public int getCompany() {
		return this.company;
	}

	public void setCompany(int company) {
		this.company = company;
	}

}
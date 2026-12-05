package com.fanglin.common.po;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import static javax.persistence.GenerationType.IDENTITY;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "djsapiticket", catalog = "hades")
public class DJsapiTicketPO implements java.io.Serializable {

	private static final long serialVersionUID = 4079720388361902032L;
	
	public static final String COLUMN_OPERATETIME_STR = "operateTime";
	
	public static final String COLUMN_COMPANY_STR = "company";

	private long djtId;
	
	private String jsapi;
	
	private long operateTime;
	
	private int company;

	public DJsapiTicketPO() {
		super();
	}

	public DJsapiTicketPO(String jsapi, long operateTime, int company) {
		super();
		this.jsapi = jsapi;
		this.operateTime = operateTime;
		this.company = company;
	}

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "djtId")
	public long getDjtId() {
		return this.djtId;
	}

	public void setDjtId(long djtId) {
		this.djtId = djtId;
	}

	@Column(name = "jsapi")
	public String getJsapi() {
		return this.jsapi;
	}

	public void setJsapi(String jsapi) {
		this.jsapi = jsapi;
	}

	@Column(name = "operateTime")
	public long getOperateTime() {
		return this.operateTime;
	}

	public void setOperateTime(long operateTime) {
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
package com.fanglin.information.po;

import java.sql.Timestamp;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import static javax.persistence.GenerationType.IDENTITY;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "phonecallback", catalog = "hades")
public class PhoneCallbackPO implements java.io.Serializable {

	private static final long serialVersionUID = -6814692415126432602L;
	
	private long pcbid;

	private long pcid;
	
	private String orderId;
	
	private String callbackId;
	
	private String caller;
	
	private String callee;
	
	private Timestamp startTime;
	
	private Timestamp endTime;
	
	private short stopReason;
	
	private String createrId;

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "pcbid")
	public long getPcbid() {
		return pcbid;
	}

	public void setPcbid(long pcbid) {
		this.pcbid = pcbid;
	}

	@Column(name = "pcid")
	public long getPcid() {
		return this.pcid;
	}

	public void setPcid(long pcid) {
		this.pcid = pcid;
	}

	@Column(name = "orderId")
	public String getOrderId() {
		return this.orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	@Column(name = "callbackId")
	public String getCallbackId() {
		return this.callbackId;
	}

	public void setCallbackId(String callbackId) {
		this.callbackId = callbackId;
	}

	@Column(name = "caller")
	public String getCaller() {
		return this.caller;
	}

	public void setCaller(String caller) {
		this.caller = caller;
	}

	@Column(name = "callee")
	public String getCallee() {
		return this.callee;
	}

	public void setCallee(String callee) {
		this.callee = callee;
	}

	@Column(name = "startTime")
	public Timestamp getStartTime() {
		return this.startTime;
	}

	public void setStartTime(Timestamp startTime) {
		this.startTime = startTime;
	}

	@Column(name = "endTime")
	public Timestamp getEndTime() {
		return this.endTime;
	}

	public void setEndTime(Timestamp endTime) {
		this.endTime = endTime;
	}

	@Column(name = "stopReason")
	public int getStopReason() {
		return this.stopReason;
	}

	public void setStopReason(short stopReason) {
		this.stopReason = stopReason;
	}

	@Column(name = "createrId")
	public String getCreaterId() {
		return createrId;
	}

	public void setCreaterId(String createrId) {
		this.createrId = createrId;
	}

}
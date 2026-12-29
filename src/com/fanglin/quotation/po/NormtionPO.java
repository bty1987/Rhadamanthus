package com.fanglin.quotation.po;

import java.io.Serializable;
import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.fanglin.personel.po.UserPO;

@Entity
@Table(name = "normtion", catalog = "quotation")
public class NormtionPO implements Serializable {

	private static final long serialVersionUID = 6717294534034384261L;

	public static final short STATUS_INIT_INT = 0;

	// 拆单标记: 0=未拆单(可按基础数据重新生成定额), 1=已拆单(进入过拆单页, 不再按基础数据覆盖已有定额行)
	public static final short SPLIT_NONE_INT = 0;

	public static final short SPLIT_LOCKED_INT = 1;

	public static final short LOCK_STATUS_INIT_INT = 0;

	public static final short LOCK_STATUS_LOCKED_INT = 1;

	private long nid;

	private String orderId;

	private long qid;

	private long moodTotal;

	private long mriceTotal;

	private int moodPrintNum;

	private int mricePriceNum;

	private short status;

	private short split;

	private short lockStatus;

	private Timestamp createTime;

	// 定额明细分表路由键: normtionIndex 配置决定当前批次, 0=原表, >0=normxxxitem{index}
	private int index;

	private UserPO creater;

	public NormtionPO() {
		super();
	}

	@Id
	@GeneratedValue
	@Column(name = "nid")
	public long getNid() {
		return nid;
	}

	public void setNid(long nid) {
		this.nid = nid;
	}

	@Column(name = "orderId")
	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	@Column(name = "qid")
	public long getQid() {
		return qid;
	}

	public void setQid(long qid) {
		this.qid = qid;
	}

	@Column(name = "moodTotal")
	public long getMoodTotal() {
		return moodTotal;
	}

	public void setMoodTotal(long moodTotal) {
		this.moodTotal = moodTotal;
	}

	@Column(name = "mriceTotal")
	public long getMriceTotal() {
		return mriceTotal;
	}

	public void setMriceTotal(long mriceTotal) {
		this.mriceTotal = mriceTotal;
	}

	@Column(name = "moodPrintNum")
	public int getMoodPrintNum() {
		return moodPrintNum;
	}

	public void setMoodPrintNum(int moodPrintNum) {
		this.moodPrintNum = moodPrintNum;
	}

	@Column(name = "mricePriceNum")
	public int getMricePriceNum() {
		return mricePriceNum;
	}

	public void setMricePriceNum(int mricePriceNum) {
		this.mricePriceNum = mricePriceNum;
	}

	@Column(name = "status")
	public short getStatus() {
		return status;
	}

	public void setStatus(short status) {
		this.status = status;
	}

	@Column(name = "split")
	public short getSplit() {
		return split;
	}

	public void setSplit(short split) {
		this.split = split;
	}

	@Column(name = "lockStatus")
	public short getLockStatus() {
		return lockStatus;
	}

	public void setLockStatus(short lockStatus) {
		this.lockStatus = lockStatus;
	}

	@Column(name = "[index]")
	public int getIndex() {
		return index;
	}

	public void setIndex(int index) {
		this.index = index;
	}

	@Column(name = "createTime")
	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "cuid", referencedColumnName = "uid")
	public UserPO getCreater() {
		return creater;
	}

	public void setCreater(UserPO creater) {
		this.creater = creater;
	}

}

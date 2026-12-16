package com.fanglin.data.material.vo;

import java.io.Serializable;

public class NoodsVO implements Serializable {

	private static final long serialVersionUID = 6756406849285399408L;

	private Long nid;

	private String no;

	private Long pnid;

	private String name;

	private Integer selling;

	private Integer balance;

	private Integer surplus;

	private Short status;

	private Short calc;

	private Integer company;

	/* 上级定材(集团行)名称, 仅引用行(pnid>0)回填 */
	private String parentName;

	private String parentNo;

	public NoodsVO() {
		super();
	}

	public Long getNid() {
		return nid;
	}

	public String getNo() {
		return no;
	}

	public void setNo(String no) {
		this.no = no;
	}

	public void setNid(Long nid) {
		this.nid = nid;
	}

	public Long getPnid() {
		return pnid;
	}

	public void setPnid(Long pnid) {
		this.pnid = pnid;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getSelling() {
		return selling;
	}

	public void setSelling(Integer selling) {
		this.selling = selling;
	}

	public Integer getBalance() {
		return balance;
	}

	public void setBalance(Integer balance) {
		this.balance = balance;
	}

	public Integer getSurplus() {
		return surplus;
	}

	public void setSurplus(Integer surplus) {
		this.surplus = surplus;
	}

	public Short getStatus() {
		return status;
	}

	public void setStatus(Short status) {
		this.status = status;
	}

	public Short getCalc() {
		return calc;
	}

	public void setCalc(Short calc) {
		this.calc = calc;
	}

	public String getParentNo() {
		return parentNo;
	}

	public void setParentNo(String parentNo) {
		this.parentNo = parentNo;
	}

	public String getParentName() {
		return parentName;
	}

	public void setParentName(String parentName) {
		this.parentName = parentName;
	}

	public Integer getCompany() {
		return company;
	}

	public void setCompany(Integer company) {
		this.company = company;
	}

}

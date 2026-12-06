package com.fanglin.common.bean;

public class MemberDetail implements java.io.Serializable {

	private static final long serialVersionUID = 5143172977784102520L;

	private Long mdId;
	
	private Short type;
	
	private Short subType;
	
	private Integer credit;
	
	public MemberDetail() {
		super();
	}

	public MemberDetail(Short type, Integer credit) {
		super();
		this.type = type;
		this.credit = credit;
	}

	public MemberDetail(Long mdId, Short type, Integer credit) {
		super();
		this.mdId = mdId;
		this.type = type;
		this.credit = credit;
	}

	public Long getMdId() {
		return mdId;
	}

	public void setMdId(Long mdId) {
		this.mdId = mdId;
	}

	public Short getType() {
		return type;
	}

	public void setType(Short type) {
		this.type = type;
	}

	public Short getSubType() {
		return subType;
	}

	public void setSubType(Short subType) {
		this.subType = subType;
	}

	public Integer getCredit() {
		return credit;
	}

	public void setCredit(Integer credit) {
		this.credit = credit;
	}

}

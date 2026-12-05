package com.fanglin.customer.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 手机号前三后四匹配到的一个客户候选及其装修单/推荐关系
 */
public class MemberCustomerMatchVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 客户ID(communion.customer.cid), 全库唯一 */
	private String customerId;

	/** 客户所属公司编码(company.cid) */
	private String companyCode;

	/** 客户所属公司名称 */
	private String company;

	/** 命中号码掩码(前三后四) */
	private String maskedPhone;

	/** 命中号码来源: main=客户主号 / backup=备用号(启用状态) / main,backup */
	private String matchedBy;

	/** 该客户的全部装修单(queryMemberByPhone); 无单为空列表 */
	private List<MemberVO> decorations;

	/** 该客户作为推荐人的全部推荐关系(queryMemberForInfo); 无关系为空列表 */
	private List<MemberVO> relations;

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getCompanyCode() {
		return companyCode;
	}

	public void setCompanyCode(String companyCode) {
		this.companyCode = companyCode;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

	public String getMaskedPhone() {
		return maskedPhone;
	}

	public void setMaskedPhone(String maskedPhone) {
		this.maskedPhone = maskedPhone;
	}

	public String getMatchedBy() {
		return matchedBy;
	}

	public void setMatchedBy(String matchedBy) {
		this.matchedBy = matchedBy;
	}

	public List<MemberVO> getDecorations() {
		return decorations;
	}

	public void setDecorations(List<MemberVO> decorations) {
		this.decorations = decorations;
	}

	public List<MemberVO> getRelations() {
		return relations;
	}

	public void setRelations(List<MemberVO> relations) {
		this.relations = relations;
	}

}

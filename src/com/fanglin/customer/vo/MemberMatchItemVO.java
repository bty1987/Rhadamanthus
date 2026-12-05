package com.fanglin.customer.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 手机号前三后四匹配的逐项结果(queryMemberByPhone / queryMemberForInfo 响应 items[i])
 * 
 * 每个请求项一条, 单条与批量同一结构; 用 itemId(或 index) 对应请求, 不依赖顺序、不以掩码为 key。
 * complete=true 时 customerMatches 为该查询范围内的全部匹配客户, customerCount 为去重客户总数。
 */
public class MemberMatchItemVO implements Serializable {

	private static final long serialVersionUID = 1L;

	/** 请求项标识, 原样回传 members[i].itemId */
	private String itemId;

	/** 请求项下标 i */
	private Integer index;

	/** MATCHED 有候选 / NO_MATCH 完整查询无候选 / INCOMPLETE 候选超上限未取全 / INVALID_PHONE 号码格式不符 / LIMIT_EXCEEDED 超出单次项数上限未查询 / SKIPPED 按单号查询不参与(查询异常整请求失败, 无单项 ERROR) */
	private String itemStatus;

	/** 非成功状态的原因 */
	private String errorMsg;

	/** 是否已返回全部候选; 仅 MATCHED/NO_MATCH 为 true */
	private boolean complete;

	/** 查询范围内去重客户总数(同一客户多号码/多单只计一次); 未查询时为空 */
	private Integer customerCount;

	/** 请求号码掩码(前三后四), 不回传完整号码 */
	private String maskedPhone;

	/** 匹配范围: all=全部公司 / company:<编码>=限定公司 */
	private String queryScope;

	/** 匹配客户候选(无单/无关系客户保留空列表) */
	private List<MemberCustomerMatchVO> customerMatches;

	public String getItemId() {
		return itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public Integer getIndex() {
		return index;
	}

	public void setIndex(Integer index) {
		this.index = index;
	}

	public String getItemStatus() {
		return itemStatus;
	}

	public void setItemStatus(String itemStatus) {
		this.itemStatus = itemStatus;
	}

	public String getErrorMsg() {
		return errorMsg;
	}

	public void setErrorMsg(String errorMsg) {
		this.errorMsg = errorMsg;
	}

	public boolean isComplete() {
		return complete;
	}

	public void setComplete(boolean complete) {
		this.complete = complete;
	}

	public Integer getCustomerCount() {
		return customerCount;
	}

	public void setCustomerCount(Integer customerCount) {
		this.customerCount = customerCount;
	}

	public String getMaskedPhone() {
		return maskedPhone;
	}

	public void setMaskedPhone(String maskedPhone) {
		this.maskedPhone = maskedPhone;
	}

	public String getQueryScope() {
		return queryScope;
	}

	public void setQueryScope(String queryScope) {
		this.queryScope = queryScope;
	}

	public List<MemberCustomerMatchVO> getCustomerMatches() {
		return customerMatches;
	}

	public void setCustomerMatches(List<MemberCustomerMatchVO> customerMatches) {
		this.customerMatches = customerMatches;
	}

}

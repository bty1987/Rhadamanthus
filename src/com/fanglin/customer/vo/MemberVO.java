package com.fanglin.customer.vo;

import java.io.Serializable;
import java.sql.Timestamp;

import org.apache.struts2.json.annotations.JSON;

import com.fanglin.core.security.SensitiveDataHelper;
import com.fanglin.decoration.po.DecorationPO;

public class MemberVO implements Serializable {

	private static final long serialVersionUID = 1543202163841476255L;

	/**
	 * 记录唯一标识（基于 doid） - 主订单：doid（如 "12345"） - 关联订单：parentDoid-doid（如 "12345-67890"）
	 */
	private String uniqueId;

	private String orderId;

	/**
	 * 主订单号（被推荐的单号） - 主订单：此字段为空 - 关联订单：指向主订单的 orderId
	 */
	private String referOrderId;

	private String phone;

	private String designerPhone;

	private String supervisorPhone;

	private String desigerId;

	private String designer;

	private String supervisorId;

	private String supervisor;

	private Timestamp storeTime;// 到店时间

	private Timestamp contractTime;// 签约时间

	private Short paySacle;// 付款比例

	private Short status;

	private String company;

	/**
	 * 公司ID
	 */
	private Integer companyId;

	/**
	 * 活动项目数量
	 */
	private Integer activityItemCount;

	/**
	 * 请求项标识(集成方传入, items 原样回传; 不参与查询)
	 */
	private String itemId;

	/**
	 * 客户ID(communion.customer.cid)
	 */
	private String customerId;

	/**
	 * 装修单稳定ID(decoration.doid), 与业务单号 orderId 区分
	 */
	private String decorationId;

	/**
	 * 装修单所属公司编码(company.cid), 与展示名 company 区分
	 */
	private String companyCode;

	/**
	 * 推荐人装修单号(仅推荐关系)
	 */
	private String recommenderOrderId;

	/**
	 * 推荐人装修单 doid(仅推荐关系)
	 */
	private String recommenderDecorationId;

	/**
	 * 推荐人客户ID(仅推荐关系)
	 */
	private String recommenderCustomerId;

	/**
	 * 推荐人装修单公司编码(仅推荐关系)
	 */
	private String recommenderCompanyCode;

	/**
	 * 被推荐人装修单 doid(仅推荐关系)
	 */
	private String referDecorationId;

	/**
	 * 被推荐人客户ID(仅推荐关系)
	 */
	private String referCustomerId;

	/**
	 * 被推荐人装修单公司编码(仅推荐关系)
	 */
	private String referCompanyCode;

	/**
	 * 被推荐人号码掩码(仅推荐关系, 前三后四)
	 */
	private String referMaskedPhone;

	/**
	 * 推荐关系来源: customerchance / customerorigin / decorationInfo
	 */
	private String relationSource;

	/**
	 * 推荐关系登记时间(customersource/customerorigin.createTime; decorationInfo 无时间列为空)
	 */
	private Timestamp recommendTime;

	/**
	 * 客户身份证号(脱敏: 前4后4, 未登记为空)
	 */
	private String identity;

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getIdentity() {
		return identity;
	}

	public void setIdentity(String identity) {
		this.identity = identity;
	}

	public String getDesignerPhone() {
		return designerPhone;
	}

	public void setDesignerPhone(String designerPhone) {
		this.designerPhone = designerPhone;
	}

	public String getSupervisorPhone() {
		return supervisorPhone;
	}

	public void setSupervisorPhone(String supervisorPhone) {
		this.supervisorPhone = supervisorPhone;
	}

	public String getDesigerId() {
		return desigerId;
	}

	public void setDesigerId(String desigerId) {
		this.desigerId = desigerId;
	}

	public String getDesigner() {
		return designer;
	}

	public void setDesigner(String designer) {
		this.designer = designer;
	}

	public String getSupervisorId() {
		return supervisorId;
	}

	public void setSupervisorId(String supervisorId) {
		this.supervisorId = supervisorId;
	}

	public String getSupervisor() {
		return supervisor;
	}

	public void setSupervisor(String supervisor) {
		this.supervisor = supervisor;
	}

	@JSON(format = "yyyy-MM-dd HH:mm:ss")
	public Timestamp getStoreTime() {
		return storeTime;
	}

	public void setStoreTime(Timestamp storeTime) {
		this.storeTime = storeTime;
	}

	@JSON(format = "yyyy-MM-dd HH:mm:ss")
	public Timestamp getContractTime() {
		return contractTime;
	}

	public void setContractTime(Timestamp contractTime) {
		this.contractTime = contractTime;
	}

	public Short getPaySacle() {
		return paySacle;
	}

	public void setPaySacle(Short paySacle) {
		this.paySacle = paySacle;
	}

	public Short getStatus() {
		return status;
	}

	public void setStatus(Short status) {
		this.status = status;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

	public Integer getCompanyId() {
		return companyId;
	}

	public void setCompanyId(Integer companyId) {
		this.companyId = companyId;
	}

	public String getUniqueId() {
		return uniqueId;
	}

	public void setUniqueId(String uniqueId) {
		this.uniqueId = uniqueId;
	}

	public String getReferOrderId() {
		return referOrderId;
	}

	public void setReferOrderId(String referOrderId) {
		this.referOrderId = referOrderId;
	}

	public Integer getActivityItemCount() {
		return activityItemCount;
	}

	public void setActivityItemCount(Integer activityItemCount) {
		this.activityItemCount = activityItemCount;
	}

	public String getItemId() {
		return itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public String getDecorationId() {
		return decorationId;
	}

	public void setDecorationId(String decorationId) {
		this.decorationId = decorationId;
	}

	public String getCompanyCode() {
		return companyCode;
	}

	public void setCompanyCode(String companyCode) {
		this.companyCode = companyCode;
	}

	public String getRecommenderOrderId() {
		return recommenderOrderId;
	}

	public void setRecommenderOrderId(String recommenderOrderId) {
		this.recommenderOrderId = recommenderOrderId;
	}

	public String getRecommenderDecorationId() {
		return recommenderDecorationId;
	}

	public void setRecommenderDecorationId(String recommenderDecorationId) {
		this.recommenderDecorationId = recommenderDecorationId;
	}

	public String getRecommenderCustomerId() {
		return recommenderCustomerId;
	}

	public void setRecommenderCustomerId(String recommenderCustomerId) {
		this.recommenderCustomerId = recommenderCustomerId;
	}

	public String getRecommenderCompanyCode() {
		return recommenderCompanyCode;
	}

	public void setRecommenderCompanyCode(String recommenderCompanyCode) {
		this.recommenderCompanyCode = recommenderCompanyCode;
	}

	public String getReferDecorationId() {
		return referDecorationId;
	}

	public void setReferDecorationId(String referDecorationId) {
		this.referDecorationId = referDecorationId;
	}

	public String getReferCustomerId() {
		return referCustomerId;
	}

	public void setReferCustomerId(String referCustomerId) {
		this.referCustomerId = referCustomerId;
	}

	public String getReferCompanyCode() {
		return referCompanyCode;
	}

	public void setReferCompanyCode(String referCompanyCode) {
		this.referCompanyCode = referCompanyCode;
	}

	public String getReferMaskedPhone() {
		return referMaskedPhone;
	}

	public void setReferMaskedPhone(String referMaskedPhone) {
		this.referMaskedPhone = referMaskedPhone;
	}

	public String getRelationSource() {
		return relationSource;
	}

	public void setRelationSource(String relationSource) {
		this.relationSource = relationSource;
	}

	@JSON(format = "yyyy-MM-dd HH:mm:ss")
	public Timestamp getRecommendTime() {
		return recommendTime;
	}

	public void setRecommendTime(Timestamp recommendTime) {
		this.recommendTime = recommendTime;
	}

	public MemberVO init(DecorationPO decorationPO, String companyName, Integer companyId) {

		setOrderId(decorationPO.getOrderId());
		setDecorationId(decorationPO.getDoid() > 0 ? String.valueOf(decorationPO.getDoid()) : null);
		setCompanyCode(companyId == null ? null : String.valueOf(companyId));

		if (decorationPO.getCustomer() != null) {
			setCustomerId(String.valueOf(decorationPO.getCustomer().getCid()));
			// 身份证脱敏输出(前4后4): decrypt兼容密文/存量明文, 未登记自然为空
			setIdentity(SensitiveDataHelper.maskIdentity(SensitiveDataHelper.decrypt(decorationPO.getCustomer().getIdentity()), 4, 4));
		}

		setCompany(companyName);
		setCompanyId(companyId);
		setPaySacle(decorationPO.getPaySacle());

		if (decorationPO.getDesigner() != null) {
			setDesigerId(decorationPO.getDesigner().getUserId());
			setDesigner(decorationPO.getDesigner().getCurrentName());
			setDesignerPhone(decorationPO.getDesigner().getPhone());
		}

		if (decorationPO.getSupervisor() != null) {
			setSupervisorId(decorationPO.getSupervisor().getUserId());
			setSupervisor(decorationPO.getSupervisor().getCurrentName());
			setSupervisorPhone(decorationPO.getSupervisor().getPhone());
		}

		return this;
	}

}

package com.fanglin.quotation.po;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Arrays;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.fanglin.data.po.QuotationVersionPO;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.personel.po.UserPO;
import com.fanglin.quotation.vo.RuotationVO;
import com.fanglin.utils.BeanUtil;

@Entity
@Table(name = "ruotation", catalog = "quotation")
public class RuotationPO implements Serializable{

	private static final long serialVersionUID = -3339190398463881091L;

	public static final short STATUS_INIT_INT = 0;// 编辑中
	public static final short STATUS_SUBMIT_INT = 1;// 已提交(终止审批中)
	public static final short STATUS_EFFECT_INT = 2;// 已生效(终止落地)
	public static final short STATUS_OBSOLETE_INT = 3;// 已作废

	private long qrid;

	private DecorationPO decoration;

	private QuotationPO quotation;

	private QuotationVersionPO version;

	private UserPO creater;
	
	private Timestamp createTime;

	private long totalPrice;

	private String content;

	private short status;

	private long computePrice; // 按明细计算的已发生金额(厘)

	private long adjustPrice; // 人工调整额(厘, 可负)

	private String adjustReason; // 人工调整原因

	private long contractPrice; // 快照: 报价折后总额(厘)

	private long listPrice; // 快照: 报价原价计入合计(厘)

	@Id
	@GeneratedValue
	@Column(name = "qrid")
	public long getQrid() {
		return qrid;
	}

	public void setQrid(long qrid) {
		this.qrid = qrid;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "orderId", referencedColumnName = "orderId")
	public DecorationPO getDecoration() {
		return decoration;
	}

	public void setDecoration(DecorationPO decoration) {
		this.decoration = decoration;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "qid", referencedColumnName = "qid")
	public QuotationPO getQuotation() {
		return quotation;
	}

	public void setQuotation(QuotationPO quotation) {
		this.quotation = quotation;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "qvid", referencedColumnName = "qvId")
	public QuotationVersionPO getVersion() {
		return version;
	}

	public void setVersion(QuotationVersionPO version) {
		this.version = version;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "cuid", referencedColumnName = "uid")
	public UserPO getCreater() {
		return creater;
	}

	public void setCreater(UserPO creater) {
		this.creater = creater;
	}

	@Column(name = "createTime")
	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	@Column(name = "totalPrice")
	public long getTotalPrice() {
		return totalPrice;
	}

	public void setTotalPrice(long totalPrice) {
		this.totalPrice = totalPrice;
	}

	@Column(name = "content")
	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	@Column(name = "status")
	public short getStatus() {
		return status;
	}

	public void setStatus(short status) {
		this.status = status;
	}

	@Column(name = "computePrice")
	public long getComputePrice() {
		return computePrice;
	}

	public void setComputePrice(long computePrice) {
		this.computePrice = computePrice;
	}

	@Column(name = "adjustPrice")
	public long getAdjustPrice() {
		return adjustPrice;
	}

	public void setAdjustPrice(long adjustPrice) {
		this.adjustPrice = adjustPrice;
	}

	@Column(name = "adjustReason")
	public String getAdjustReason() {
		return adjustReason;
	}

	public void setAdjustReason(String adjustReason) {
		this.adjustReason = adjustReason;
	}

	@Column(name = "contractPrice")
	public long getContractPrice() {
		return contractPrice;
	}

	public void setContractPrice(long contractPrice) {
		this.contractPrice = contractPrice;
	}

	@Column(name = "listPrice")
	public long getListPrice() {
		return listPrice;
	}

	public void setListPrice(long listPrice) {
		this.listPrice = listPrice;
	}

	public RuotationVO ptv(RuotationVO ruotationVO) {

		BeanUtil.copyProperties(this, ruotationVO, Arrays.asList("decoration", "quotation", "version", "creater"));

		if (ruotationVO.getDecoration() != null && getDecoration() != null) getDecoration().ptvcascade(ruotationVO.getDecoration(), true);
		if (ruotationVO.getQuotation() != null && getQuotation() != null) getQuotation().ptv(ruotationVO.getQuotation());
		if (ruotationVO.getVersion() != null && getVersion() != null) getVersion().ptv(ruotationVO.getVersion());

		if (ruotationVO.getCreater() != null && getCreater() != null) {

			getCreater().ptv(ruotationVO.getCreater());

			// 退报单只展示创建人姓名, 最小暴露: 不下发手机号
			ruotationVO.getCreater().setPhone(null);
		}

		return ruotationVO;
	}
}

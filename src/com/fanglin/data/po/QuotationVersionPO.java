/**
 * @File Name		: QuotationVersionPO.java
 * @Package   	: com.fanglin.entity
 * @Version		: 1.0
 * @Date			: 2014-7-25
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.data.po;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fanglin.data.quotation.vo.QuotationVersionVO;
import com.fanglin.utils.BeanUtil;

@Entity
@Table(name = "quotationVersion", catalog = "quotation")
public class QuotationVersionPO implements Serializable {

	private static final long serialVersionUID = -852822561077114137L;

	public static final short SPLIT_YES_INT = 1;// 拆单标识: 该版本走拆单口径(生成/同步定额单时置定额单拆单锁定)

	public static final short DEFAULTFLAG_DEFAULT_INT = 1;

	public static final short DEFAULTFLAG_INIT_INT = 0;

	public static final short TYPE_COMMON_INT = -1;

	public static final short TAX_NOTTAXDISCOUNT_INT = 0;

	public static final String COLUMN_STATUS_STR = "status";

	// 状态：0=启用 1=禁用
	public static final short STATUS_ENABLE_INT = 0;

	public static final short STATUS_DISABLE_INT = 1;

	private long qvId;

	private String no;

	private String name;

	private int trafficRate;

	private short trafficDiscount;

	private int manageRate;

	private short manageDiscount;

	private int taxRate;

	private short taxDiscount;

	private int offset;

	private short split; // 拆单标识 1:该版本走拆单口径(生成/同步定额单时置定额单拆单锁定)

	private short type;

	private short defaultFlag;

	private int relateFlag;

	private short status;

	private String comment;

	private int company;

	public static final String COLUMN_RELATEFLAG_STR = "relateFlag";

	public static final int RELATEFLAG_REQUIRE_INT = 1;

	public QuotationVersionPO() {
	}

	public QuotationVersionPO(String no) {
		this.no = no;
	}

	public QuotationVersionPO(long qvId) {
		this.qvId = qvId;
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "qvId")
	public long getQvId() {
		return qvId;
	}

	public void setQvId(long qvId) {
		this.qvId = qvId;
	}

	@Column(name = "no")
	public String getNo() {
		return no;
	}

	public void setNo(String no) {
		this.no = no;
	}

	@Column(name = "name")
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Column(name = "trafficRate")
	public int getTrafficRate() {
		return trafficRate;
	}

	public void setTrafficRate(int trafficRate) {
		this.trafficRate = trafficRate;
	}

	@Column(name = "trafficDiscount")
	public short getTrafficDiscount() {
		return trafficDiscount;
	}

	public void setTrafficDiscount(short trafficDiscount) {
		this.trafficDiscount = trafficDiscount;
	}

	@Column(name = "manageRate")
	public int getManageRate() {
		return manageRate;
	}

	public void setManageRate(int manageRate) {
		this.manageRate = manageRate;
	}

	@Column(name = "manageDiscount")
	public short getManageDiscount() {
		return manageDiscount;
	}

	public void setManageDiscount(short manageDiscount) {
		this.manageDiscount = manageDiscount;
	}

	@Column(name = "taxRate")
	public int getTaxRate() {
		return taxRate;
	}

	public void setTaxRate(int taxRate) {
		this.taxRate = taxRate;
	}

	@Column(name = "taxDiscount")
	public short getTaxDiscount() {
		return taxDiscount;
	}

	public void setTaxDiscount(short taxDiscount) {
		this.taxDiscount = taxDiscount;
	}

	@Column(name = "offset")
	public int getOffset() {
		return offset;
	}

	public void setOffset(int offset) {
		this.offset = offset;
	}

	@Column(name = "type")
	public short getType() {
		return type;
	}

	public void setType(short type) {
		this.type = type;
	}

	@Column(name = "defaultFlag")
	public short getDefaultFlag() {
		return defaultFlag;
	}

	public void setDefaultFlag(short defaultFlag) {
		this.defaultFlag = defaultFlag;
	}

	@Column(name = "relateFlag")
	public int getRelateFlag() {
		return relateFlag;
	}

	public void setRelateFlag(int relateFlag) {
		this.relateFlag = relateFlag;
	}

	@Column(name = "status")
	public short getStatus() {
		return status;
	}

	public void setStatus(short status) {
		this.status = status;
	}

	@Column(name = "comment")
	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	@Column(name = "company")
	public int getCompany() {
		return company;
	}

	public void setCompany(int company) {
		this.company = company;
	}


	@Column(name = "split")
	public short getSplit() {
		return split;
	}

	public void setSplit(short split) {
		this.split = split;
	}

	public QuotationVersionVO ptv(QuotationVersionVO quotationVersionVO) {

		BeanUtil.copyProperties(this, quotationVersionVO);

		return quotationVersionVO;
	}
}

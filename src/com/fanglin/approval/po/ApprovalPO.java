package com.fanglin.approval.po;

import static javax.persistence.GenerationType.IDENTITY;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.fanglin.approval.vo.ApprovalVO;
import com.fanglin.personel.po.UserPO;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.DateUtil;

@Entity
@Table(name = "approval", catalog = "approval")
public class ApprovalPO implements java.io.Serializable {

	private static final long serialVersionUID = -4085644657170990542L;

	public static final short APPROVAL_TYPE_CUSTOMER_INT = 1;

	public static final short APPROVAL_TYPE_VILLAGE_INT = 2;

	public static final short APPROVAL_TYPE_DECORATION_BELONG_INT = 3;

	public static final short APPROVAL_TYPE_QUOTATION_DISCOUNT_INT = 4;

	public static final short APPROVAL_TYPE_DECORATION_REFUND_INT = 5;

	public static final short APPROVAL_TYPE_MATERIAL_REFUND_INT = 6;

	public static final short APPROVAL_TYPE_MATERIAL_OUTSIDE_REFUND_INT = 7;

	public static final short APPROVAL_TYPE_DECORATION_ACTIVITY_INT = 8;

	public static final short APPROVAL_TYPE_MATERIAL_FULL_PAYMENT_INT = 9;

	public static final short APPROVAL_TYPE_SALESREFUND_PAYMENT_INT = 10;

	public static final short APPROVAL_TYPE_MANIFESTDB_INT = 11;

	public static final short APPROVAL_TYPE_SALES_DIACOUNT_INT = 12;

	public static final short APPROVAL_TYPE_HR_INT = 13;

	public static final short APPROVAL_TYPE_CUSTOMER_ORIGIN_T_DECORATION_INT = 14;

	public static final short APPROVAL_TYPE_DECORATION_HOLONOMY_INT = 16;

	public static final short APPROVAL_TYPE_CUSTOMER_ORIGIN_INT = 17;

	public static final short APPROVAL_TYPE_SALESDAYMENT_INT = 18;

	public static final short APPROVAL_TYPE_DECORATION_TERMINAL_INT = 19;

	public static final short APPROVAL_TYPE_CUSTOMER_SOURCE_INT = 20;

	public static final short APPROVAL_TYPE_CUSTOMER_CHANCE_INT = 21;

	public static final short APPROVAL_TYPE_QUOTATION_PREFER_INT = 22;

	public static final short APPROVAL_TYPE_PROTATION_PREFER_INT = 23;

	public static final short APPROVAL_TYPE_DECORATION_CONTRACT_INT = 24;

	public static final short APPROVAL_TYPE_CUSTOMER_CHANCE_DISABLED_INT = 25;

	public static final short APPROVAL_TYPE_PAYMENT_WITHDRAW_INT = 26;

	public static final short APPROVAL_TYPE_BELONG_TRAN_INT = 27; // 人员离职归属移交审批

	public static final short APPROVAL_TYPE_GENERAL_INT = 100; // 通用审批(非业务)

	public static final short APPROVAL_STATUS_INIT_INT = 0;

	public static final short APPROVAL_STATUS_APPROVAL_INT = 1;

	public static final short APPROVAL_STATUS_REFUSE_INT = 2;

	public static final short APPROVAL_STATUS_APPROVE_INT = 3;

	public static final short APPROVAL_STATUS_CONFIRM_INT = 5;

	public static final short APPROVAL_STATUS_CONFIRMED_INT = 6;

	public static final short APPROVAL_STATUS_REJECT_INT = 7; // 客户拒绝

	public static final String COLUMN_ORDERID_STR = "orderId";

	public static final String COLUMN_TYPE_STR = "type";

	public static final String COLUMN_IDENT_STR = "ident";

	public static final String COLUMN_STATUS_STR = "status";

	public static final String COLUMN_RECEIVER_STR = "receiver";

	public static final String COLUMN_CREATETIME_STR = "createTime";

	public static final String COLUMN_APPROVALTIME_STR = "approvalTime";

	public static final String COLUMN_PROCESSINSTANCEID_STR = "piid";

	private long aid;

	private String orderId;

	private UserPO receiver;

	private UserPO sender;

	private short type;

	private String ident;

	private short status;

	private Timestamp createTime;

	private Timestamp approvalTime;

	private String contents;

	private String comment;

	private String annotate;

	private int company;

	private String piid;

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "aid")
	public long getAid() {
		return this.aid;
	}

	public void setAid(long aid) {
		this.aid = aid;
	}

	@Column(name = "orderId")
	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "ruid", referencedColumnName = "uid")
	public UserPO getReceiver() {
		return receiver;
	}

	public void setReceiver(UserPO receiver) {
		this.receiver = receiver;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "suid", referencedColumnName = "uid")
	public UserPO getSender() {
		return sender;
	}

	public void setSender(UserPO sender) {
		this.sender = sender;
	}

	@Column(name = "type")
	public short getType() {
		return this.type;
	}

	public void setType(short type) {
		this.type = type;
	}

	@Column(name = "ident")
	public String getIdent() {
		return ident;
	}

	public void setIdent(String ident) {
		this.ident = ident;
	}

	@Column(name = "status")
	public short getStatus() {
		return this.status;
	}

	public void setStatus(short status) {
		this.status = status;
	}

	@Column(name = "createTime")
	public Timestamp getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	@Column(name = "approvalTime")
	public Timestamp getApprovalTime() {
		return this.approvalTime;
	}

	public void setApprovalTime(Timestamp approvalTime) {
		this.approvalTime = approvalTime;
	}

	@Column(name = "contents")
	public String getContents() {
		return this.contents;
	}

	public void setContents(String contents) {
		this.contents = contents;
	}

	@Column(name = "comment")
	public String getComment() {
		return this.comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	@Column(name = "annotate")
	public String getAnnotate() {
		return annotate;
	}

	public void setAnnotate(String annotate) {
		this.annotate = annotate;
	}

	@Column(name = "company")
	public int getCompany() {
		return company;
	}

	public void setCompany(int company) {
		this.company = company;
	}

	@Column(name = "piid")
	public String getPiid() {
		return piid;
	}

	public void setPiid(String piid) {
		this.piid = piid;
	}

	public ApprovalPO init(UserPO sender, UserPO receiver, String orderId, String ident, short type, String content, String comment, int company) {

		setSender(sender);
		setReceiver(receiver);

		setOrderId(orderId);
		setIdent(ident);
		setType(type);

		setApprovalTime(DateUtil.getDateToTimestamp(new Date()));
		setStatus(ApprovalPO.APPROVAL_STATUS_INIT_INT);
		setCreateTime(DateUtil.getDateToTimestamp(new Date()));

		setComment(comment);
		setContents(maskMobile(content));
		setCompany(company);

		return this;
	}

	// 审批内容脱敏: 独立11位手机号(前后非数字, 防销售单号等长数字串误伤)统一打码为前3后4, 防止明文电话随审批内容落库/展示
	private static final Pattern MOBILE_PATTERN = Pattern.compile("(?<!\\d)(1[3-9]\\d{9})(?!\\d)");

	private static String maskMobile(String content) {
		if (content == null || content.isEmpty()) {
			return content;
		}
		Matcher matcher = MOBILE_PATTERN.matcher(content);
		StringBuffer sb = new StringBuffer();
		while (matcher.find()) {
			String mobile = matcher.group();
			matcher.appendReplacement(sb, mobile.substring(0, 3) + "****" + mobile.substring(7));
		}
		matcher.appendTail(sb);
		return sb.toString();
	}

	public ApprovalVO ptv(ApprovalVO approvalVO) {

		BeanUtil.copyProperties(this, approvalVO, Arrays.asList("receiver", "sender"));

		if (approvalVO.getReceiver() != null) BeanUtil.copyProperties(getReceiver(), approvalVO.getReceiver(), Arrays.asList("dept", "duty"));
		if (approvalVO.getSender() != null) BeanUtil.copyProperties(getSender(), approvalVO.getSender(), Arrays.asList("dept", "duty"));

		return approvalVO;
	}

}
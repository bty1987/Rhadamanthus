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

import com.fanglin.data.po.GoodsPO;
import com.fanglin.data.po.SoodsPO;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.personel.po.UserPO;
import com.fanglin.quotation.vo.SelectionItemVO;
import com.fanglin.utils.BeanUtil;

@Entity
@Table(name = "selectionItem", catalog = "quotation")
public class SelectionItemPD implements Serializable {

	private static final long serialVersionUID = -1306832847428925973L;

	public static final String COLUMN_DECORATION_ORDERID_STR = "decoration.orderId";

	public static final String COLUMN_GOODS_CATEGORY_STR = "goods.category";

	public static final String COLUMN_GOODS_NAME_STR = "goods.name";

	public static final String COLUMN_GOODS_BRAND_STR = "goods.brand";

	public static final String COLUMN_SID_STR = "sid";

	public static final String COLUMN_ORDERID_STR = "orderId";

	public static final String COLUMN_STATUS_STR = "status";

	private long siid;// 选材项ID

	private SelectionPO selection;// 选材单ID

	private long quoteId;// 引用项ID

	private short type;// 类型 , 0: 报价项 , 1: 拓展增项 , 2: 拓展减项 , 3: 增项 , 4: 减项

	private GoodsPO goods;// 商品

	private int num;// 数量

	private DecorationPO decoration;// 装修单号

	private long areaId;// 功能区id

	private String areaName;// 功能区名字

	private UserPO supplier;// 厂商id

	private long qiid;

	private SoodsPO soods;

	private short accountStatus;// 对账状态

	private short status;// 状态 , 0: 初始 , 1: 配送 , 2: 审核 , 3: 确认 , 4: 结算

	private int initNum;// 工程量

	private int postprice;// 售价

	private int preprice;// 预算金额

	private Timestamp createTime;// 创建时间

	private Timestamp tranTime;// 配送时间

	private Timestamp checkTime;// 审核时间

	private Timestamp confirmTime;// 确认时间

	private Timestamp finishTime;// 完结时间

	private Timestamp reviewTime; // 核对时间

	private Timestamp balanceTime;// 结算时间

	private Timestamp accountTime;// 对账时间

	private UserPO creater;

	private UserPO traner;// 配送人

	private UserPO checker;// 审核人

	private UserPO confirmer;// 确认人

	private UserPO balancer;// 结算人

	private UserPO reviewer; // 核对人

	private UserPO finish;// 完结人

	private UserPO accounter;// 对账人

	private int refnum;// 退数量

	private String comment;// 注释

	private int company;

	public SelectionItemPD() {
		super();
	}

	public SelectionItemPD(long siid) {
		super();
		this.siid = siid;
	}

	public SelectionItemPD(SelectionPO selection, GoodsPO goods, DecorationPO decoration, UserPO traner, UserPO checker, UserPO confirmer, UserPO balancer, UserPO finish, UserPO supplier, UserPO accounter, SoodsPO soods) {

		super();

		this.selection = selection;
		this.goods = goods;
		this.decoration = decoration;
		this.traner = traner;
		this.checker = checker;
		this.confirmer = confirmer;
		this.balancer = balancer;
		this.finish = finish;
		this.supplier = supplier;
		this.accounter = accounter;
		this.soods = soods;
	}

	@Id
	@GeneratedValue
	@Column(name = "siid")
	public long getSiid() {
		return siid;
	}

	public void setSiid(long siid) {
		this.siid = siid;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "sid", referencedColumnName = "sid")
	public SelectionPO getSelection() {
		return selection;
	}

	public void setSelection(SelectionPO selection) {
		this.selection = selection;
	}

	@Column(name = "quoteId")
	public long getQuoteId() {
		return quoteId;
	}

	public void setQuoteId(long quoteId) {
		this.quoteId = quoteId;
	}

	@Column(name = "type")
	public short getType() {
		return type;
	}

	public void setType(short type) {
		this.type = type;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "gid", referencedColumnName = "gid")
	public GoodsPO getGoods() {
		return goods;
	}

	public void setGoods(GoodsPO goods) {
		this.goods = goods;
	}

	@Column(name = "num")
	public int getNum() {
		return num;
	}

	public void setNum(int num) {
		this.num = num;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "orderId", referencedColumnName = "orderId")
	public DecorationPO getDecoration() {
		return decoration;
	}

	public void setDecoration(DecorationPO decoration) {
		this.decoration = decoration;
	}

	@Column(name = "areaId")
	public long getAreaId() {
		return areaId;
	}

	public void setAreaId(long areaId) {
		this.areaId = areaId;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "suid", referencedColumnName = "uid")
	public UserPO getSupplier() {
		return supplier;
	}

	public void setSupplier(UserPO supplier) {
		this.supplier = supplier;
	}

	@Column(name = "qiid")
	public long getQiid() {
		return qiid;
	}

	public void setQiid(long qiid) {
		this.qiid = qiid;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "sgid", referencedColumnName = "sid")
	public SoodsPO getSoods() {
		return soods;
	}

	public void setSoods(SoodsPO soods) {
		this.soods = soods;
	}

	@Column(name = "accountStatus")
	public short getAccountStatus() {
		return accountStatus;
	}

	public void setAccountStatus(short accountStatus) {
		this.accountStatus = accountStatus;
	}

	@Column(name = "status")
	public short getStatus() {
		return status;
	}

	public void setStatus(short status) {
		this.status = status;
	}

	@Column(name = "initnum")
	public int getInitNum() {
		return initNum;
	}

	public void setInitNum(int initNum) {
		this.initNum = initNum;
	}

	@Column(name = "postprice")
	public int getPostprice() {
		return postprice;
	}

	public void setPostprice(int postprice) {
		this.postprice = postprice;
	}

	@Column(name = "preprice")
	public int getPreprice() {
		return preprice;
	}

	public void setPreprice(int preprice) {
		this.preprice = preprice;
	}

	@Column(name = "createTime")
	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	@Column(name = "tranTime")
	public Timestamp getTranTime() {
		return tranTime;
	}

	public void setTranTime(Timestamp tranTime) {
		this.tranTime = tranTime;
	}

	@Column(name = "checkTime")
	public Timestamp getCheckTime() {
		return checkTime;
	}

	public void setCheckTime(Timestamp checkTime) {
		this.checkTime = checkTime;
	}

	@Column(name = "confirmTime")
	public Timestamp getConfirmTime() {
		return confirmTime;
	}

	public void setConfirmTime(Timestamp confirmTime) {
		this.confirmTime = confirmTime;
	}

	@Column(name = "finishTime")
	public Timestamp getFinishTime() {
		return finishTime;
	}

	public void setFinishTime(Timestamp finishTime) {
		this.finishTime = finishTime;
	}

	@Column(name = "reviewTime")
	public Timestamp getReviewTime() {
		return reviewTime;
	}

	public void setReviewTime(Timestamp reviewTime) {
		this.reviewTime = reviewTime;
	}

	@Column(name = "balanceTime")
	public Timestamp getBalanceTime() {
		return balanceTime;
	}

	public void setBalanceTime(Timestamp balanceTime) {
		this.balanceTime = balanceTime;
	}

	@Column(name = "accountTime")
	public Timestamp getAccountTime() {
		return accountTime;
	}

	public void setAccountTime(Timestamp accountTime) {
		this.accountTime = accountTime;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "cuid", referencedColumnName = "uid")
	public UserPO getCreater() {
		return creater;
	}

	public void setCreater(UserPO creater) {
		this.creater = creater;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "tuid", referencedColumnName = "uid")
	public UserPO getTraner() {
		return traner;
	}

	public void setTraner(UserPO traner) {
		this.traner = traner;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "chuid", referencedColumnName = "uid")
	public UserPO getChecker() {
		return checker;
	}

	public void setChecker(UserPO checker) {
		this.checker = checker;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "couid", referencedColumnName = "uid")
	public UserPO getConfirmer() {
		return confirmer;
	}

	public void setConfirmer(UserPO confirmer) {
		this.confirmer = confirmer;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "fuid", referencedColumnName = "uid")
	public UserPO getFinish() {
		return finish;
	}

	public void setFinish(UserPO finish) {
		this.finish = finish;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "ruid", referencedColumnName = "uid")
	public UserPO getReviewer() {
		return reviewer;
	}

	public void setReviewer(UserPO reviewer) {
		this.reviewer = reviewer;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "buid", referencedColumnName = "uid")
	public UserPO getBalancer() {
		return balancer;
	}

	public void setBalancer(UserPO balancer) {
		this.balancer = balancer;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(nullable = true, name = "auid", referencedColumnName = "uid")
	public UserPO getAccounter() {
		return accounter;
	}

	public void setAccounter(UserPO accounter) {
		this.accounter = accounter;
	}

	@Column(name = "refnum")
	public int getRefnum() {
		return refnum;
	}

	public void setRefnum(int refnum) {
		this.refnum = refnum;
	}

	@Column(name = "comment")
	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	@Column(name = "areaName")
	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	@Column(name = "company")
	public int getCompany() {
		return company;
	}

	public void setCompany(int company) {
		this.company = company;
	}

	public SelectionItemVO ptv(SelectionItemVO selectionItemVO) {

		BeanUtil.copyProperties(this, selectionItemVO, Arrays.asList("selection", "goods", "decoration", "creater", "traner", "checker", "confirmer", "finish", "reviewer", "balancer", "supplier", "accounter", "soods"));

		if (selectionItemVO.getGoods() != null) BeanUtil.copyProperties(getGoods(), selectionItemVO.getGoods(), Arrays.asList("accessoriesType"));

		if (selectionItemVO.getCreater() != null) BeanUtil.copyProperties(getCreater(), selectionItemVO.getCreater(), Arrays.asList("dept", "duty"));
		if (selectionItemVO.getTraner() != null) BeanUtil.copyProperties(getTraner(), selectionItemVO.getTraner(), Arrays.asList("dept", "duty"));
		if (selectionItemVO.getChecker() != null) BeanUtil.copyProperties(getChecker(), selectionItemVO.getChecker(), Arrays.asList("dept", "duty"));
		if (selectionItemVO.getConfirmer() != null) BeanUtil.copyProperties(getConfirmer(), selectionItemVO.getConfirmer(), Arrays.asList("dept", "duty"));
		if (selectionItemVO.getFinish() != null) BeanUtil.copyProperties(getFinish(), selectionItemVO.getFinish(), Arrays.asList("dept", "duty"));
		if (selectionItemVO.getReviewer() != null) BeanUtil.copyProperties(getReviewer(), selectionItemVO.getReviewer(), Arrays.asList("dept", "duty"));
		if (selectionItemVO.getBalancer() != null) BeanUtil.copyProperties(getBalancer(), selectionItemVO.getBalancer(), Arrays.asList("dept", "duty"));
		if (selectionItemVO.getSupplier() != null) BeanUtil.copyProperties(getSupplier(), selectionItemVO.getSupplier(), Arrays.asList("dept", "duty"));
		if (selectionItemVO.getAccounter() != null) BeanUtil.copyProperties(getAccounter(), selectionItemVO.getAccounter(), Arrays.asList("dept", "duty"));

		if (selectionItemVO.getSoods() != null) BeanUtil.copyProperties(getSoods(), selectionItemVO.getSoods(), Arrays.asList("goods", "quotationItem"));

		if (selectionItemVO.getDecoration() != null) getDecoration().ptvcascade(selectionItemVO.getDecoration(), true);
		if (selectionItemVO.getSelection() != null) getSelection().ptvcascade(selectionItemVO.getSelection());

		return selectionItemVO;
	}

}

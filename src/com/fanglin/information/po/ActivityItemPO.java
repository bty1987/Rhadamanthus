package com.fanglin.information.po;

import static javax.persistence.GenerationType.IDENTITY;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.fanglin.communion.po.BrandPO;

@Entity
@Table(name = "activityitem", catalog = "information")
public class ActivityItemPO implements java.io.Serializable {

	private static final long serialVersionUID = -7540185816527717351L;

	public static final String COLUMN_LEVEL_STR = "level";

	public static final String COLUMN_STATUS_STR = "status";

	public static final short STATUS_ENABLE_INT = 0;// 启用

	public static final short STATUS_DISABLE_INT = 1;// 禁用
	public static final short LEVEL_COMMON_INT = 0; // 普通(申领可见)
	public static final short LEVEL_MANAGE_INT = 1; // 管理专用(仅"添加活动物品"高级功能可见), 后续层级递增

	public static final short TYPE_COUPON_INT = 0;// 券

	public static final short TYPE_THING_INT = 1;// 物品

	public static final short TYPE_REDPACKAGE_INT = 2;// 红包

	public static final short TYPE_COST_COUPON_INT = 10;// 优惠额度-券

	public static final short TYPE_COST_THING_INT = 11;// 优惠额度-物品

	public static final short TYPE_COST_REDPACKAGE_INT = 12;// 优惠额度-红包

	public static final short TYPE_LADDER_LOTTERY_INT = 30;// 阶梯奖品(挂awardstock, money=面值, 同活动多行按面值降序降级发放, 收款抵扣走salespayment)

	public static final short TYPE_LIMIT_THING_INT = 31;// 限量物品(挂awardstock, 限量逻辑同30=活动窗+awardstock数量, 发放/操作链与type=1物品相同)

	public static final Short[] TYPE_COST_FAMILY = {TYPE_COST_COUPON_INT, TYPE_COST_THING_INT, TYPE_COST_REDPACKAGE_INT};// 优惠额度族(精确枚举,勿用>=范围判定——type=30阶梯券会被误圈)

	public static final String COLUMN_AID_STR = "aid";

	public static final String COLUMN_STARTTIME_STR = "startTime";
	public static final String COLUMN_ENDTIME_STR = "endTime";

	private long aiid;

	private long aid;

	private long asid;

	private AwardStockPO awardStock; // 奖品库关联(asid只读外联取库存/名称; 增改仍走asid标量, 不参与持久化)

	private String activity;

	private String name;

	private short type;

	private int money;

	private int integral;

	private short level; // 资格层级 0:普通(申领可见) 1:管理专用(仅"添加活动物品"高级功能可见), 后续可扩展更高层级

	private Timestamp startTime; // 物品有效期起(阶梯奖品type=30判窗用, 优先级高于活动窗口, 空=逐边界回退活动)
	private Timestamp endTime; // 物品有效期止(同上)

	private int orderLimit; // 每单上限(件, 限量物品type=31: 同单同奖品累计持有件数上限, <1按1)

	private int price; // 价格(厘, 维护展示用, 不参与申领计算)

	private int freight; // 运费(厘, 维护展示用, 不参与申领计算)

	private short status; // 启用状态 0:启用 1:禁用(禁用=使用侧选品不可见/申领发放拒绝/抽奖不参与, 管理侧可见可恢复; 只挡新增不影响已发放记录)

	private Long bid; // 关联品牌(communion.brand.bid, 限量券type=30用): 空=不限品牌, 有值=销售收款用券时销售单品牌必须一致

	private BrandPO brand; // 品牌关联(bid只读外联取名称; 增改仍走bid标量, 不参与持久化)

	public ActivityItemPO() {
		super();
	}

	@Id
	@GeneratedValue(strategy = IDENTITY)
	@Column(name = "aiid")
	public long getAiid() {
		return aiid;
	}

	public void setAiid(long aiid) {
		this.aiid = aiid;
	}

	@Column(name = "aId")
	public long getAid() {
		return this.aid;
	}

	public void setAid(long aid) {
		this.aid = aid;
	}

	@Column(name = "activity")
	public String getActivity() {
		return activity;
	}

	public void setActivity(String activity) {
		this.activity = activity;
	}

	@Column(name = "name")
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Column(name = "type")
	public short getType() {
		return this.type;
	}

	public void setType(short type) {
		this.type = type;
	}

	@Column(name = "asid")
	public long getAsid() {
		return asid;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "asid", referencedColumnName = "asId", insertable = false, updatable = false)
	public AwardStockPO getAwardStock() {
		return awardStock;
	}

	public void setAwardStock(AwardStockPO awardStock) {
		this.awardStock = awardStock;
	}

	public void setAsid(long asid) {
		this.asid = asid;
	}

	@Column(name = "money")
	public int getMoney() {
		return money;
	}

	public void setMoney(int money) {
		this.money = money;
	}

	@Column(name = "integral")
	public int getIntegral() {
		return integral;
	}

	public void setIntegral(int integral) {
		this.integral = integral;
	}

	@Column(name = "level")
	public short getLevel() {
		return level;
	}

	public void setLevel(short level) {
		this.level = level;
	}

	@Column(name = "startTime")
	public Timestamp getStartTime() {
		return startTime;
	}

	public void setStartTime(Timestamp startTime) {
		this.startTime = startTime;
	}

	@Column(name = "endTime")
	public Timestamp getEndTime() {
		return endTime;
	}

	public void setEndTime(Timestamp endTime) {
		this.endTime = endTime;
	}

	@Column(name = "orderLimit")
	public int getOrderLimit() {
		return orderLimit;
	}

	public void setOrderLimit(int orderLimit) {
		this.orderLimit = orderLimit;
	}

	@Column(name = "price")
	public int getPrice() {
		return price;
	}

	public void setPrice(int price) {
		this.price = price;
	}

	@Column(name = "status")
	public short getStatus() {
		return status;
	}

	public void setStatus(short status) {
		this.status = status;
	}

	@Column(name = "freight")
	public int getFreight() {
		return freight;
	}

	public void setFreight(int freight) {
		this.freight = freight;
	}

	@Column(name = "bid")
	public Long getBid() {
		return bid;
	}

	public void setBid(Long bid) {
		this.bid = bid;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "bid", referencedColumnName = "bid", insertable = false, updatable = false)
	public BrandPO getBrand() {
		return brand;
	}

	public void setBrand(BrandPO brand) {
		this.brand = brand;
	}

}
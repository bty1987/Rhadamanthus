package com.fanglin.payment.service.impl;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.communion.vo.BrandVO;
import com.fanglin.communion.vo.CustomerVO;
import com.fanglin.communion.vo.DepartmentVO;
import com.fanglin.communion.vo.HouseVO;
import com.fanglin.communion.vo.VillageVO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.SensitiveDataHelper;
import com.fanglin.core.vo.Filter;
import com.fanglin.customer.service.DecorationService;
import com.fanglin.decoration.dao.DecorationActivityItemDao;
import com.fanglin.decoration.dao.DecorationActivityRecordDao;
import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.dao.DecorationScaleDetailDao;
import com.fanglin.decoration.po.DecorationAccountStatusPO;
import com.fanglin.decoration.po.DecorationActivityItemPO;
import com.fanglin.decoration.po.DecorationActivityRecordPO;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.decoration.po.DecorationScaleDetailPO;
import com.fanglin.decoration.service.DecorationAccountStatusService;
import com.fanglin.decoration.service.DecorationAdditionService;
import com.fanglin.decoration.vo.DecorationVO;
import com.alibaba.fastjson.JSON;
import com.fanglin.information.dao.ActivityItemDao;
import com.fanglin.information.dao.MessageQueuingDao;
import com.fanglin.information.po.MessageCueuingPO;
import com.fanglin.information.po.MessageQueuingPO;
import com.fanglin.payment.dao.AdvancePaymentDao;
import com.fanglin.payment.dao.PaytranDao;
import com.fanglin.payment.dao.SalesPaymentDao;
import com.fanglin.payment.dao.SalesReceiptDao;
import com.fanglin.payment.po.AdvancePaymentPO;
import com.fanglin.payment.po.PaymentPO;
import com.fanglin.payment.po.PaytranPO;
import com.fanglin.payment.po.SalesPaymentDO;
import com.fanglin.payment.po.SalesPaymentPO;
import com.fanglin.payment.po.SalesReceiptPO;
import com.fanglin.payment.service.PaymentService;
import com.fanglin.payment.service.SalesPaymentService;
import com.fanglin.payment.vo.PaymentVO;
import com.fanglin.payment.vo.SalesPaymentVO;
import com.fanglin.payment.vo.SalesReceiptVO;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.personel.vo.UserBaseVO;
import com.fanglin.sales.dao.SalesDao;
import com.fanglin.sales.dao.SalesItemDao;
import com.fanglin.sales.dao.SalesRefundsDao;
import com.fanglin.sales.po.SalesPO;
import com.fanglin.sales.po.SalesRefundsPO;
import com.fanglin.sales.service.SalesActivityService;
import com.fanglin.sales.service.SalesBalanceService;
import com.fanglin.sales.vo.SalesVO;
import com.fanglin.system.po.CompanyPO;
import com.fanglin.system.vo.CityProperVO;
import com.fanglin.system.vo.CityVO;
import com.fanglin.utils.Arith;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.Paging;
import com.fanglin.wechat.service.WeChatAppService;
import com.fanglin.wechat.vo.WeChatPhoneInfoVO;

@Service("salesPaymentService")
@Transactional(readOnly = true)
public class SalesPaymentServiceImpl implements SalesPaymentService {

	@Autowired
	private PaymentService paymentService;

	@Autowired
	private SalesPaymentDao salesPaymentDao;

	@Autowired
	private SalesReceiptDao salesReceiptDao;

	@Autowired
	private SalesDao salesDao;

	@Autowired
	private DecorationDao decorationDao;

	@Autowired
	private MessageQueuingDao messageQueuingDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private DecorationService decorationService;

	@Autowired
	private AdvancePaymentDao advancePaymentDao;

	@Autowired
	private SalesRefundsDao salesRefundsDao;

	@Autowired
	private SalesItemDao salesItemDao;

	@Autowired
	private SalesBalanceService salesBalanceService;

	@Autowired
	private PaytranDao paytranDao;

	@Autowired
	private DecorationAdditionService decorationAdditionService;

	@Autowired
	private DecorationActivityItemDao decorationActivityItemDao;

	@Autowired
	private ActivityItemDao activityItemDao;

	@Autowired
	private DecorationActivityRecordDao decorationActivityRecordDao;

	@Autowired
	private DecorationScaleDetailDao decorationScaleDetailDao;

	@Autowired
	private DecorationAccountStatusService decorationAccountStatusService;

	@Autowired
	private SalesActivityService salesActivityService;

	@Autowired
	private WeChatAppService weChatAppService;

	@Override
	public void pageSalesPayment(Paging paging, List<Filter> filters, SalesPaymentVO salesPayment, int company, String companyType) throws FLException {

		if (filters.size() == 0) return;

		if (companyType != null) filters.add(new Filter(companyType, String.valueOf(company), "eq"));

		if (salesPayment != null) salesPayment.filter(filters);

		filters.add(new Filter(SalesPaymentPO.COLUMN_SALES_TYPE_STR, String.valueOf(SalesPO.TYPE_INIT_INT), "eq"));

		List<SalesPaymentDO> salesPaymentDOs = salesPaymentDao.pageSalesPayment(paging, filters);
		List<SalesPaymentVO> salesPaymentVOs = new ArrayList<SalesPaymentVO>();

		for (SalesPaymentDO salesPaymentDO : salesPaymentDOs) {

			SalesPaymentVO salesPaymentVO = new SalesPaymentVO(new UserBaseVO(), new SalesVO(new HouseVO(new VillageVO(new CityProperVO(new CityVO()))), new CustomerVO(), new UserBaseVO(new DepartmentVO(new DepartmentVO())), new DepartmentVO(), new DepartmentVO(), new UserBaseVO(), new DepartmentVO(), new UserBaseVO(), new BrandVO()), new SalesReceiptVO(new UserBaseVO(), new UserBaseVO()));
			// 装修等级载体: SalesVO构造不初始化decoration, DO.dtv按VO端decoration非null经ptvcascade填充grade; designDept预置=装修单归属经ptvcascade填充
			salesPaymentVO.getSales().setDecoration(new DecorationVO());
			salesPaymentVO.getSales().getDecoration().setDesignDept(new DepartmentVO());

			salesPaymentVOs.add(salesPaymentDO.dtv(salesPaymentVO));
		}

		paging.setData(salesPaymentVOs);
	}

	@Override
	public List<SalesPaymentVO> querySalesPaymentBySid(SalesPaymentVO salesPaymentVO) {

		List<SalesPaymentPO> salesPaymentPOs = salesPaymentDao.querySalesPaymentsBySid(salesPaymentVO.getSales().getSid());
		List<SalesPaymentVO> salesPaymentVOs = new ArrayList<SalesPaymentVO>();

		for (SalesPaymentPO salesPaymentPO : salesPaymentPOs) {
			salesPaymentVOs.add(salesPaymentPO.ptv(new SalesPaymentVO(new UserBaseVO(), new SalesVO(new HouseVO(new VillageVO(new CityProperVO(new CityVO()))), new CustomerVO(), new UserBaseVO(new DepartmentVO(new DepartmentVO())), new DepartmentVO(), new DepartmentVO(), new UserBaseVO(), new DepartmentVO(), new UserBaseVO(), new BrandVO()), new SalesReceiptVO(new UserBaseVO(), new UserBaseVO()))));
		}

		return salesPaymentVOs;
	}

	@Override
	public List<SalesPaymentVO> querySalesPaymentByOrderId(SalesPaymentVO salesPayment, List<Filter> filters, int company, String companyType) throws FLException {

		String orderId = salesPayment.getSales().getOrderId();
		String no = salesPayment.getSales().getNo();
		Short status = salesPayment.getStatus();

		if (orderId == "" && no == "") return null;

		if (no != null && no != "") {
			filters.add(new Filter("no", no, "eq"));
		}

		if (status != null) {
			filters.add(new Filter(SalesPaymentPO.COLUMN_STATUS_STR, String.valueOf(status), "eq"));
		}

		if (companyType != null && companyType != "") {
			filters.add(new Filter(String.format("sales.%s", companyType), String.valueOf(company), "eq"));
		}

		List<SalesPaymentPO> salesPaymentPOs = salesPaymentDao.querySalesPaymentByOrderId(orderId, filters);
		List<SalesPaymentVO> salesPaymentVOs = new ArrayList<SalesPaymentVO>();

		for (SalesPaymentPO salesPaymentPO : salesPaymentPOs) {
			salesPaymentVOs.add(salesPaymentPO.ptv(new SalesPaymentVO(new UserBaseVO(), new SalesVO(new HouseVO(new VillageVO(new CityProperVO(new CityVO()))), new CustomerVO(), new UserBaseVO(), new DepartmentVO(), new DepartmentVO(), new UserBaseVO(), new DepartmentVO(), new UserBaseVO(), new BrandVO()), new SalesReceiptVO(new UserBaseVO(), new UserBaseVO()))));
		}

		return salesPaymentVOs;
	}

	@Override
	public List<SalesPaymentVO> querySalesPaymentForNotInitBySrid(SalesReceiptVO salesReceipt) {

		List<SalesPaymentPO> salesPaymentPOs = salesPaymentDao.querySalesPaymentBySrid(salesReceipt.getSrId());

		List<SalesPaymentVO> salesPaymentVOs = new ArrayList<SalesPaymentVO>();

		for (SalesPaymentPO salesPaymentPO : salesPaymentPOs) {
			salesPaymentVOs.add(salesPaymentPO.ptv(new SalesPaymentVO(new UserBaseVO(), new SalesVO(new HouseVO(new VillageVO(new CityProperVO(new CityVO()))), new CustomerVO(), new UserBaseVO(), new DepartmentVO(), new DepartmentVO(), new UserBaseVO(), new DepartmentVO(), new UserBaseVO(), new BrandVO()), new SalesReceiptVO(new UserBaseVO(), new UserBaseVO()))));
		}

		return salesPaymentVOs;
	}

	@Override
	public SalesPaymentVO querySalesPaymentBySpid(SalesPaymentVO salesPaymentVO) {

		SalesPaymentPO salesPaymentPO = salesPaymentDao.get(salesPaymentVO.getSpid());

		return salesPaymentPO.ptv(new SalesPaymentVO(new UserBaseVO(), new SalesVO(new HouseVO(new VillageVO(new CityProperVO(new CityVO()))), new CustomerVO(), new UserBaseVO(), new DepartmentVO(), new DepartmentVO(), new UserBaseVO(), new DepartmentVO(), new UserBaseVO(), new BrandVO()), new SalesReceiptVO(new UserBaseVO(), new UserBaseVO())));
	}

	@Override
	public long amountSalesPayment(SalesPaymentVO salesPayment) {

		String orderId = null;

		if (salesPayment.getSales().getSid() != null) {
			SalesPO salesPO = salesDao.get(salesPayment.getSales().getSid());

			if (salesPO != null) {
				orderId = salesPO.getOrderId();
			}
		} else if (salesPayment.getSales().getOrderId() != null) {
			orderId = salesPayment.getSales().getOrderId();
		}

		long amount = salesPaymentDao.amountSalesPayment(orderId);

		return amount;

	}

	// 添加定金销售款
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addSalesPaymentForDeposit(SalesPaymentVO salesPaymentVO, String cuid, int company) throws FLException {

		long sid = salesPaymentVO.getSales().getSid();

		SalesPO sales = salesDao.get(sid);

		if (sales == null) {
			throw new FLException(260021, "销售单不存在");
		}

		// 补贴单(type=1)免收款: 款项只能由结算(unpaySales)以确认态生成, 登记待收款行会因无人收款永久悬挂status=0(实证1097笔), 且配比聚合漏算
		if (sales.getType() == SalesPO.TYPE_PROFIT_INT) {
			throw new FLException(260097, "补贴单免收款,不可登记款项(请使用结算)");
		}

		if (salesPaymentVO.getReferMoney() < 0) {
			throw new FLException(150025, "款项金额不正确");
		}

		List<SalesPaymentPO> salesPaymentPOs = salesPaymentDao.querySalesPaymentsBySid(sid);

		if (salesPaymentPOs.size() > 0) {
			throw new FLException(150029, "款项不可提交");
		}

		if (sales.getStatus() != SalesPO.STATUS_INIT_SHORT) {
			throw new FLException(260022, "销售单状态不可操作");
		}

		List<Short> types = Arrays.asList(salesPaymentVO.getType());

		if (salesPaymentDao.countSalesPayment(salesPaymentVO.getSales().getSid(), types) > 0) {
			throw new FLException(150033, "款项类型已存在");
		}

		SalesPaymentPO salesPaymentPO = new SalesPaymentPO(new UserPO(), new SalesPO());

		BeanUtil.copyProperties(salesPaymentVO, salesPaymentPO, Arrays.asList("sales", "collecter", "confirmer"));
		salesPaymentPO.setSales(sales);
		salesPaymentPO.setOrderId(sales.getOrderId());
		salesPaymentPO.setType(salesPaymentVO.getType());
		salesPaymentPO.setStatus(SalesPaymentPO.STATUS_INITIAL_INT);
		salesPaymentPO.setCategory(sales.getCategory());
		salesPaymentPO.setBrand(sales.getBrand().getName());

		UserPO userPO = userDao.queryUserByUserId(cuid);

		salesPaymentPO.setCreater(userPO);
		salesPaymentPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
		salesPaymentPO.setCompany(company);

		salesPaymentDao.save(salesPaymentPO);

		salesPaymentVO.setSpid(salesPaymentPO.getSpid());

		sales.setDepositpay(salesPaymentVO.getReferMoney());
		sales.setDepositpayStatus(SalesPO.DESPOSITPAYSTATUS_UNPAY_SHORT);
		sales.setCtype(salesPaymentVO.getSales().getCtype());
		sales.setCvalue(salesPaymentVO.getSales().getCvalue());

		salesDao.update(sales);

		return 0;
	}

	// 添加补款销售款
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addSalesPaymentForFullpay(SalesPaymentVO salesPaymentVO, String cuid, int company) throws FLException {

		long sid = salesPaymentVO.getSales().getSid();

		SalesPO sales = salesDao.get(sid);

		List<Short> types = Arrays.asList(SalesPaymentPO.TYPE_REPLENISHMENT_INT, SalesPaymentPO.TYPE_MAKEAREFUND_INT);

		int fullCounts = salesPaymentDao.countSalesPayment(sid, types);

		if (fullCounts > 0) {
			throw new FLException(150040, "补款已存在");
		}

		List<Short> deposiTtypes = Arrays.asList(SalesPaymentPO.TYPE_DEPOSIT_INT, SalesPaymentPO.TYPE_NOTDEPOSITREFUND_INT);

		SalesPaymentPO depositSalesPaymentPO = salesPaymentDao.querySalesPayment(sid, deposiTtypes);

		if (depositSalesPaymentPO != null && depositSalesPaymentPO.getStatus() == SalesPaymentPO.STATUS_INITIAL_INT) {
			throw new FLException(150041, "定金状态不可操作");
		}

		long couponValue = sales.getCoupon();
		long venderMalingValue = sales.getVenderMaling();
		long subSalesMoney = Arith.add(couponValue, venderMalingValue);
		long sumSalesMoney = Arith.add(depositSalesPaymentPO == null ? 0 : depositSalesPaymentPO.getReferMoney(), salesPaymentVO.getReferMoney());

		if (sales.getTotal() != Arith.add(subSalesMoney, sumSalesMoney)) {
			throw new FLException(150017, "项目总额与款项额不符");
		}

		if (sales.getTotal() != salesItemDao.amountSalesItem(sid)) {
			throw new FLException(150017, "项目总额与款项额不符");
		}

		if (sales.getStatus() != SalesPO.STATUS_INIT_SHORT) {
			throw new FLException(260022, "销售单状态不可操作");
		}

		if (salesItemDao.countSalesItem(sid) == 0) {
			throw new FLException(260060, "销售项数量不足");
		}

		if (salesPaymentVO.getReferMoney() < 0) {
			// 验证销售活动积分
			salesActivityService.checkSalesActivity(sid, Math.abs(salesPaymentVO.getReferMoney()));
		}

		SalesPaymentPO salesPaymentPO = new SalesPaymentPO(new UserPO(), new SalesPO());

		BeanUtil.copyProperties(salesPaymentVO, salesPaymentPO, Arrays.asList("sales", "collecter", "confirmer"));
		salesPaymentPO.setSales(sales);
		salesPaymentPO.setOrderId(sales.getOrderId());

		if (salesPaymentVO.getReferMoney() >= 0) {
			salesPaymentPO.setType(SalesPaymentPO.TYPE_REPLENISHMENT_INT);
		} else if (salesPaymentVO.getReferMoney() < 0) {
			salesPaymentPO.setType(SalesPaymentPO.TYPE_MAKEAREFUND_INT);
		}

		salesPaymentPO.setStatus(SalesPaymentPO.STATUS_INITIAL_INT);
		salesPaymentPO.setCategory(sales.getCategory());
		salesPaymentPO.setBrand(sales.getBrand().getName());

		UserPO userPO = userDao.queryUserByUserId(cuid);

		salesPaymentPO.setCreater(userPO);
		salesPaymentPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
		salesPaymentPO.setReferMoney(Math.abs(salesPaymentVO.getReferMoney()));
		salesPaymentPO.setCompany(company);

		salesPaymentDao.save(salesPaymentPO);

		salesPaymentVO.setSpid(salesPaymentPO.getSpid());

		sales.setFullpay(salesPaymentVO.getReferMoney());
		sales.setFullpayStatus(SalesPO.FULLPAYSTATUS_UNPAY_SHORT);

		salesDao.update(sales);

		return 0;
	}

	@Override
	public int addSalesPaymentForRefunds(SalesPaymentVO salesPaymentVO, String userId) throws FLException {

		SalesPO salesPO = salesDao.get(salesPaymentVO.getSales().getSid());

		if (salesPO == null) {
			throw new FLException(370001, "销售单不存在");
		}

		UserPO operater = userDao.queryUserByUserId(userId);

		SalesPaymentPO salesPaymentPO = new SalesPaymentPO();

		salesPaymentPO.setSales(salesPO);
		salesPaymentPO.setOrderId(salesPO.getOrderId());
		salesPaymentPO.setCreater(operater);
		salesPaymentPO.setCategory(salesPO.getCategory());
		salesPaymentPO.setReferMoney(salesPaymentVO.getReferMoney());// 退款金额
		salesPaymentPO.setBrand(salesPO.getBrand().getName());// 品牌
		salesPaymentPO.setStatus(SalesPO.STATUS_INIT_SHORT);
		salesPaymentPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
		salesPaymentPO.setType(SalesPaymentPO.TYPE_REFUNDS_INT);

		if (salesPaymentVO.getSalesRefunds() != null && salesPaymentVO.getSalesRefunds().getRid() != null) {
			salesPaymentPO.setSalesRefunds(new SalesRefundsPO(salesPaymentVO.getSalesRefunds().getRid()));
		}

		salesPaymentDao.save(salesPaymentPO);
		salesPaymentDao.flush();

		salesPaymentVO.setSpid(salesPaymentPO.getSpid());

		if (salesPO.getType() == SalesPO.TYPE_PROFIT_INT) {

			Timestamp current = DateUtil.getDateToTimestamp(new Date());

			SalesReceiptPO salesReceiptPO = new SalesReceiptPO();

			salesReceiptPO.setCollecter(operater);
			salesReceiptPO.setCollecterName(operater.getUserName());
			salesReceiptPO.setCollectTime(current);
			salesReceiptPO.setConfirmer(operater);
			salesReceiptPO.setConfirmerName(operater.getUserName());
			salesReceiptPO.setConfirmTime(current);
			salesReceiptPO.setBankInfo("");
			salesReceiptPO.setCheckvBank("");
			salesReceiptPO.setCouponInfo("");
			salesReceiptPO.setComment("");
			salesReceiptPO.setRealMoney(salesPO.getTotal());

			salesReceiptDao.save(salesReceiptPO);

			salesPaymentPO.setOrderId(salesPO.getOrderId());
			salesPaymentPO.setSalesReceipt(salesReceiptPO);

			salesPaymentPO.setStatus(SalesPaymentPO.STATUS_CONFIRMED_INT);
			salesPaymentPO.setCategory(salesPO.getCategory());
			salesPaymentPO.setBrand(salesPO.getBrand().getName());
			salesPaymentPO.setCreater(operater);
			salesPaymentPO.setCreateTime(current);
			salesPaymentPO.setReferMoney(Math.abs(salesPO.getTotal()));
			salesPaymentPO.setCompany(salesPO.getCompany());

			salesPaymentDao.update(salesPaymentPO);
		}

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int collectSalesPayment(SalesPaymentVO salesPaymentVO, SalesReceiptVO salesReceiptVO, List<Long> ptids, List<Long> daiIds, List<Integer> scaleFlags, String userId, Integer company) throws FLException {

		SalesPaymentPO salesPayment = salesPaymentDao.get(salesPaymentVO.getSpid());

		if (salesPayment == null) {
			throw new FLException(150003, "款项不存在");
		}

		if (salesPayment.getStatus() != SalesPaymentPO.STATUS_INITIAL_INT) {
			throw new FLException(150036, "款项状态不可操作");
		}

		SalesPO sales = salesPayment.getSales();

		if (sales == null) {
			throw new FLException(260021, "销售单不存在");
		}

		// 补贴单(type=1)免收款: 款项只能由结算(unpaySales)以确认态生成, 登记待收款行会因无人收款永久悬挂status=0(实证1097笔), 且配比聚合漏算
		if (sales.getType() == SalesPO.TYPE_PROFIT_INT) {
			throw new FLException(260097, "补贴单免收款,不可登记款项(请使用结算)");
		}

		UserPO collecter = userDao.queryUserByUserId(userId);

		if (collecter == null) {
			throw new FLException(190005, "人员不存在");
		}

		SalesReceiptPO salesReceiptPO = new SalesReceiptPO();

		salesReceiptPO.setCollecter(collecter);
		salesReceiptPO.setCollecterName(collecter.getUserName());
		salesReceiptPO.setCollectTime(new Timestamp(System.currentTimeMillis()));

		if (salesReceiptVO.getCash() != null && salesReceiptVO.getCash() != 0) {
			salesReceiptPO.setCash(salesReceiptVO.getCash());
			salesReceiptPO.setCashInfo(salesReceiptVO.getCashInfo());
		} else {
			salesReceiptPO.setCash(SalesReceiptPO.COLUMN_MONEY_INT);
			salesReceiptPO.setCashInfo("");
		}

		if (salesReceiptVO.getBank() != null && salesReceiptVO.getBank() != 0) {
			salesReceiptPO.setBank(salesReceiptVO.getBank());
			salesReceiptPO.setBankInfo(salesReceiptVO.getBankInfo());
		} else {
			salesReceiptPO.setBank(SalesReceiptPO.COLUMN_MONEY_INT);
			salesReceiptPO.setBankInfo("");
		}

		if (salesReceiptVO.getCheckv() != null && salesReceiptVO.getCheckv() != 0) {
			salesReceiptPO.setCheckv(salesReceiptVO.getCheckv());
			salesReceiptPO.setCheckvBank(salesReceiptVO.getCheckvBank());
		} else {
			salesReceiptPO.setCheckv(SalesReceiptPO.COLUMN_MONEY_INT);
			salesReceiptPO.setCheckvBank("");
		}

		if (salesReceiptVO.getCoupon() != null && salesReceiptVO.getCoupon() != 0) {
			salesReceiptPO.setCoupon(salesReceiptVO.getCoupon());
			salesReceiptPO.setCouponInfo(salesReceiptVO.getCouponInfo());
		} else {
			salesReceiptPO.setCoupon(SalesReceiptPO.COLUMN_MONEY_INT);
			salesReceiptPO.setCouponInfo("");
		}

		if (salesReceiptVO.getAdvance() != null && salesReceiptVO.getAdvance() != 0) {

			AdvancePaymentPO advancePaymentPO = advancePaymentDao.queryAdvancePaymentByOrderId(sales.getOrderId());

			if (advancePaymentPO == null) {
				throw new FLException(150010, "预付款余额不足");
			}

			if (advancePaymentPO.getMaterialBalance() < salesReceiptVO.getAdvance()) {
				throw new FLException(150010, "预付款余额不足");
			}

			paymentService.payPayment(new PaymentVO().trans(sales.getOrderId(), PaymentPO.PAYMENT_PAYMENTTYPE_MATERIAL_INT, salesReceiptVO.getAdvance(), String.format("SA%s", salesPayment.getSpid()), String.format("装修单号:%s,销售单:%s,主材预付款", sales.getOrderId(), sales.getNo())), userId);

			salesReceiptPO.setAdvance(salesReceiptVO.getAdvance());
			salesReceiptPO.setAdvanceType(salesReceiptVO.getAdvanceType());
		} else {
			salesReceiptPO.setAdvance(SalesReceiptPO.COLUMN_MONEY_INT);
			salesReceiptPO.setAdvanceType(SalesReceiptPO.COLUMN_ADVANCETYPE_INT);
		}

		if (salesReceiptVO.getComment() != null) {
			salesReceiptPO.setComment(salesReceiptVO.getComment());
		} else {
			salesReceiptPO.setComment("");
		}

		Long referMoneySR = Arith.add(Arith.add(Arith.add(Arith.add(salesReceiptPO.getCash(), salesReceiptPO.getBank()), salesReceiptPO.getCheckv()), salesReceiptPO.getCoupon()), salesReceiptPO.getAdvance());
		Long referMoneyDB = salesPayment.getReferMoney();

		if (Arith.sub(referMoneySR, referMoneyDB) != SalesReceiptPO.COLUMN_MONEY_INT) {
			throw new FLException(150025, "款项金额不正确");
		}

		salesReceiptPO.setType(SalesReceiptPO.TYPE_PAYMENT_INT);
		salesReceiptPO.setRealMoney(salesReceiptVO.getRealMoney());

		salesReceiptDao.save(salesReceiptPO);

		salesPayment.setSalesReceipt(salesReceiptPO);
		salesPayment.setStatus(SalesPaymentPO.STATUS_PAIDFOR_INT);

		if (sales.getPompany() == CompanyPO.TYPE_HEADQUARTER_INT) {
			salesPayment.setCompany(company);
			sales.setPompany(company);
		} else {
			salesPayment.setCompany(sales.getPompany());
		}

		salesPaymentDao.update(salesPayment);

		if (salesPayment.getType() == SalesPaymentPO.TYPE_DEPOSIT_INT || salesPayment.getType() == SalesPaymentPO.TYPE_NOTDEPOSITREFUND_INT) {
			sales.setDepositpayStatus(SalesPO.DESPOSITPAYSTATUS_PAYED_SHORT);
			salesDao.update(sales);
		} else if (salesPayment.getType() == SalesPaymentPO.TYPE_REPLENISHMENT_INT) {
			sales.setFullpayStatus(SalesPO.FULLPAYSTATUS_PAYED_SHORT);
			sales.setFullpayTime(new Timestamp(System.currentTimeMillis()));
			salesDao.update(sales);
		}

		// 更新pos使用的销售点信息的状态
		if (ptids != null && ptids.size() > 0) {
			paytranDao.updatePaytran(ptids, salesReceiptPO.getSrId(), PaytranPO.STATUS_USED_INT, PaytranPO.TYPE_SALES_INT);
		}

		// 阶梯券配比明细+券行消耗(在重算销售比例之前落表, 计入的券金额即随本次重算生效)
		saveScaleDetails(salesPayment, sales, daiIds, scaleFlags, collecter);

		decorationAdditionService.updateDecorationForSaleScale(new DecorationVO(sales.getOrderId())); // 更新装修单上的销售比例

		decorationService.sendMessage("PAYMENT_SALES_MESSAGE_FLAG", sales.getOrderId(), "主材单", String.format("主材交款金额%.3f元", Arith.div(salesPayment.getReferMoney(), 1000.0)), String.format("pages/payment/receipt/receipt?orderId=%s&rid=%s&paymentType=3", sales.getOrderId(), salesReceiptPO.getSrId()), collecter);

		queuePaymentEvent(salesPayment, "collectSalesPayment", MessageQueuingPO.EVENT_PAYMENT_PAID_STR, userId);

		// 落款之后执行一步确认(2026-11-13需求): 收款+确认同事务原子完成, 全类型无条件自动确认
		confirmSalesPayment(Arrays.asList(salesPayment.getSpid()), userId);

		return 0;
	}

	// 销售落款：直接用主材预付款余额扣减
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int settleSalesPayment(SalesPaymentVO salesPaymentVO, String userId, Integer company) throws FLException {

		SalesPaymentPO salesPaymentPO = salesPaymentDao.get(salesPaymentVO.getSpid());

		if (salesPaymentPO == null) {
			throw new FLException(150003, "款项不存在");
		}

		SalesPO salesPO = salesPaymentPO.getSales();

		if (salesPO == null) {
			throw new FLException(260021, "销售单不存在");
		}

		if (salesPO.getIsAffirm() != SalesPO.ISAFFIRM_AFFIRM_INT || salesPO.getAffirmTime() == null) {
			throw new FLException(260074, "销售单未客户确认,不可落款");
		}

		SalesReceiptVO salesReceiptVO = new SalesReceiptVO();

		salesReceiptVO.setAdvance(salesPaymentPO.getReferMoney());
		salesReceiptVO.setRealMoney(salesPaymentPO.getReferMoney());
		salesReceiptVO.setAdvanceType(salesPaymentVO.getAdvanceType());

		salesPaymentVO.setReferMoney(salesPaymentPO.getReferMoney());

		collectSalesPayment(salesPaymentVO, salesReceiptVO, null, null, null, userId, salesPO.getDompany());

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int collectSalesPayments(List<Long> spids, SalesPaymentVO salesPaymentVO, SalesReceiptVO salesReceiptVO, List<Long> ptids, List<Long> daiIds, List<Integer> scaleFlags, String userId, Integer company) throws FLException {

		// 批量收款不支持使用优惠额度券(拍板: 保持批量不用券)——批量等式无coupon而saveScaleDetails照常落明细+消耗券行, 显式拒收防静默消耗
		if (daiIds != null && !daiIds.isEmpty()) {
			throw new FLException(140118, "批量收款不支持使用优惠额度券");
		}

		SalesPO sales = salesDao.get(salesPaymentVO.getSales().getSid());

		UserPO collecter = userDao.queryUserByUserId(userId);

		if (collecter == null) {
			throw new FLException(190005, "人员不存在");
		}

		SalesReceiptPO salesReceiptPO = new SalesReceiptPO();

		salesReceiptPO.setCollecter(collecter);
		salesReceiptPO.setCollecterName(collecter.getUserName());
		salesReceiptPO.setCollectTime(new Timestamp(System.currentTimeMillis()));

		if (salesReceiptVO.getCash() != null && salesReceiptVO.getCash() != 0) {
			salesReceiptPO.setCash(salesReceiptVO.getCash());
			salesReceiptPO.setCashInfo(salesReceiptVO.getCashInfo());
		} else {
			salesReceiptPO.setCash(SalesReceiptPO.COLUMN_MONEY_INT);
			salesReceiptPO.setCashInfo("");
		}

		if (salesReceiptVO.getBank() != null && salesReceiptVO.getBank() != 0) {
			salesReceiptPO.setBank(salesReceiptVO.getBank());
			salesReceiptPO.setBankInfo(salesReceiptVO.getBankInfo());
		} else {
			salesReceiptPO.setBank(SalesReceiptPO.COLUMN_MONEY_INT);
			salesReceiptPO.setBankInfo("");
		}

		if (salesReceiptVO.getCheckv() != null && salesReceiptVO.getCheckv() != 0) {
			salesReceiptPO.setCheckv(salesReceiptVO.getCheckv());
			salesReceiptPO.setCheckvBank(salesReceiptVO.getCheckvBank());
		} else {
			salesReceiptPO.setCheckv(SalesReceiptPO.COLUMN_MONEY_INT);
			salesReceiptPO.setCheckvBank("");
		}

		if (salesReceiptVO.getAdvance() != null && salesReceiptVO.getAdvance() != 0) {

			AdvancePaymentPO advancePaymentPO = advancePaymentDao.queryAdvancePaymentByOrderId(sales.getOrderId());

			if (advancePaymentPO == null) {
				throw new FLException(150010, "预付款余额不足");
			}

			if (advancePaymentPO.getMaterialBalance() < salesReceiptVO.getAdvance()) {
				throw new FLException(150010, "预付款余额不足");
			}

			salesReceiptPO.setAdvance(salesReceiptVO.getAdvance());
			salesReceiptPO.setAdvanceType(salesReceiptVO.getAdvanceType());
		} else {
			salesReceiptPO.setAdvance(SalesReceiptPO.COLUMN_MONEY_INT);
			salesReceiptPO.setAdvanceType(SalesReceiptPO.COLUMN_ADVANCETYPE_INT);
		}

		if (salesReceiptVO.getComment() != null) {
			salesReceiptPO.setComment(salesReceiptVO.getComment());
		} else {
			salesReceiptPO.setComment("");
		}

		salesReceiptPO.setCoupon(SalesReceiptPO.COLUMN_COUPON_INT);
		salesReceiptPO.setCouponInfo("");

		Long referMoneySR = Arith.add(Arith.add(Arith.add(salesReceiptPO.getCash(), salesReceiptPO.getBank()), salesReceiptPO.getCheckv()), salesReceiptPO.getAdvance());

		Long referMoneyPY = 0L;

		List<SalesPaymentPO> salesPaymentPOs = new ArrayList<SalesPaymentPO>();

		for (Long spid : spids) {

			SalesPaymentPO salesPayment = salesPaymentDao.get(spid);

			salesPaymentPOs.add(salesPayment);

			if (salesPayment.getStatus() != SalesPaymentPO.STATUS_INITIAL_INT) {
				throw new FLException(150036, "款项状态不可操作");
			}

			referMoneyPY = Arith.add(referMoneyPY, salesPayment.getReferMoney());
		}

		if (Arith.sub(referMoneySR, referMoneyPY) != SalesReceiptPO.COLUMN_MONEY_INT) {
			throw new FLException(150025, "款项金额不正确");
		}

		salesReceiptPO.setType(SalesReceiptPO.TYPE_PAYMENT_INT);
		salesReceiptPO.setRealMoney(salesReceiptVO.getRealMoney());

		salesReceiptDao.save(salesReceiptPO);

		long totalMoney = 0;

		for (Long spid : spids) {

			SalesPaymentPO salesPayment = salesPaymentDao.get(spid);

			if (salesPayment == null) {
				throw new FLException(150003, "款项不存在");
			}

			SalesPO salesPO = salesPayment.getSales();

			if (salesPO == null) {
				throw new FLException(260021, "销售单不存在");
			}

			if (salesPO.getPompany() == CompanyPO.TYPE_HEADQUARTER_INT) {
				salesPayment.setCompany(company);
				salesPO.setPompany(company);
			} else {
				salesPayment.setCompany(salesPO.getPompany());
			}

			salesPayment.setSalesReceipt(salesReceiptPO);
			salesPayment.setStatus(SalesPaymentPO.STATUS_PAIDFOR_INT);

			salesPaymentDao.update(salesPayment);

			if (salesPayment.getType() == SalesPaymentPO.TYPE_DEPOSIT_INT || salesPayment.getType() == SalesPaymentPO.TYPE_NOTDEPOSITREFUND_INT) {

				salesPO.setDepositpayStatus(SalesPO.DESPOSITPAYSTATUS_PAYED_SHORT);
				salesDao.update(salesPO);
			} else if (salesPayment.getType() == SalesPaymentPO.TYPE_REPLENISHMENT_INT) {

				salesPO.setFullpayStatus(SalesPO.FULLPAYSTATUS_PAYED_SHORT);
				salesPO.setFullpayTime(new Timestamp(System.currentTimeMillis()));
				salesDao.update(salesPO);
			}

			totalMoney = Arith.add(totalMoney, salesPayment.getReferMoney());

			queuePaymentEvent(salesPayment, "collectSalesPayments", MessageQueuingPO.EVENT_PAYMENT_PAID_STR, userId);
		}

		if (salesReceiptVO.getAdvanceType() != null) {
			paymentService.payPayment(new PaymentVO().trans(sales.getOrderId(), PaymentPO.PAYMENT_PAYMENTTYPE_MATERIAL_INT, salesReceiptVO.getAdvance(), String.format("SA%s", salesReceiptPO.getSrId()), String.format("装修单号:%s,销售单:%s,主材预付款", sales.getOrderId(), sales.getNo())), userId);
		}

		// 更新pos使用的销售点信息的状态
		if (ptids != null && ptids.size() > 0) {
			paytranDao.updatePaytran(ptids, salesReceiptPO.getSrId(), PaytranPO.STATUS_USED_INT, PaytranPO.TYPE_SALES_INT);
		}

		// 阶梯券配比明细(批量=同一装修单, daiIds 对整批生效, spid 可空; 批内 orderId 一致性服务端兜底)
		saveScaleDetails(null, sales, daiIds, scaleFlags, collecter);

		decorationAdditionService.updateDecorationForSaleScale(new DecorationVO(sales.getOrderId())); // 更新装修单上的销售比例

		decorationService.sendMessage("PAYMENT_SALES_MESSAGE_FLAG", sales.getOrderId(), "主材单", String.format("主材交款金额%.3f元", Arith.div(totalMoney, 1000.0)), String.format("pages/payment/receipt/receipt?orderId=%s&rid=%s&paymentType=3", sales.getOrderId(), salesReceiptPO.getSrId()), collecter);

		// 批量落款之后执行一步确认(2026-11-13需求, 与单笔同口径): 全类型无条件自动确认
		confirmSalesPayment(spids, userId);

		return 0;
	}

	/**
	 * 阶梯券配比明细+券行消耗: 选券(daiIds)逐条校验(本单/已领/type=30/一券一用), 落 decorationscaledetail, 券行 state 2→7 消耗(STATUS_CONSUME_INT)+状态流水; scaleFlags 与 daiIds 平行(空=默认计入)。 🔴type=30 不参与 makeDecorationPayment 抵扣(券族{0,10,20}天然隔离)——回归红线见阶梯方案决策11。
	 */
	private void saveScaleDetails(SalesPaymentPO salesPayment, SalesPO sales, List<Long> daiIds, List<Integer> scaleFlags, UserPO operater) throws FLException {

		// 每单一张(深度防御): 该单已有有效配比明细即拒绝再收新券
		if (daiIds != null && !daiIds.isEmpty() && decorationScaleDetailDao.countDecorationScaleDetail(sales.getOrderId()) > 0) {
			throw new FLException(140112, "优惠额度券已被其他收款使用");
		}

		if (daiIds == null || daiIds.size() == 0) {
			return;
		}

		for (int i = 0; i < daiIds.size(); i++) {

			Long daiId = daiIds.get(i);

			if (daiId == null) {
				continue;
			}

			DecorationActivityItemPO couponItem = decorationActivityItemDao.get(daiId.longValue());

			if (couponItem == null || couponItem.getType() != DecorationActivityItemPO.TYPE_LIMIT_COUPON_ACTIVITY_ITEM) {
				throw new FLException(140113, "优惠额度券状态不可用");
			}

			if (!couponItem.getOrderId().equals(sales.getOrderId())) {
				throw new FLException(140115, "批内收款装修单不一致");
			}

			if (couponItem.getState() != DecorationActivityItemPO.STATUS_RECEIVE_INT) {
				throw new FLException(140113, "优惠额度券状态不可用");
			}

			// 有效期闸(生效时按物品级有效期回写expireTime, 空=不设限): 过期券不可抵扣, 选券列表已过滤, 此处fail-closed兜底
			if (couponItem.getExpireTime() != null && couponItem.getExpireTime().before(DateUtil.getDateToTimestamp(new Date()))) {
				throw new FLException(140122, "活动奖品已过期,不可抵扣");
			}

			if (decorationScaleDetailDao.countDecorationScaleDetail(daiId.longValue()) > 0) {
				throw new FLException(140112, "优惠额度券已被其他收款使用");
			}

			if (couponItem.getMoney() <= 0) {
				throw new FLException(140114, "优惠额度券金额无效");
			}

			// 限量券配置了关联品牌时, 销售单品牌必须一致(销售单无品牌视为不一致)
			if (activityItemDao.countActivityItem(couponItem.getAid(), couponItem.getAsid(), sales.getBrand() == null ? 0 : sales.getBrand().getBid()) > 0) {
				throw new FLException(140129, "限量券关联品牌与销售单品牌不一致");
			}

			short isScale = scaleFlags != null && scaleFlags.size() > i && scaleFlags.get(i) != null ? scaleFlags.get(i).shortValue() : DecorationScaleDetailPO.ISSCALE_IN_INT;

			// 券行消耗: 已领(2) → 消耗(7)
			couponItem.setState(DecorationActivityItemPO.STATUS_CONSUME_INT);
			couponItem.setContent((couponItem.getContent() == null ? "" : couponItem.getContent()) + " 收款抵扣:" + sales.getNo());
			decorationActivityItemDao.update(couponItem);

			decorationActivityRecordDao.save(new DecorationActivityRecordPO().init(couponItem.getAid(), couponItem, DecorationActivityItemPO.STATUS_CONSUME_INT, operater, "阶梯券收款抵扣: " + sales.getNo()));

			DecorationScaleDetailPO scaleDetailPO = new DecorationScaleDetailPO();

			scaleDetailPO.setSpid(salesPayment != null ? salesPayment.getSpid() : null);
			scaleDetailPO.setOrderId(sales.getOrderId());
			scaleDetailPO.setSourceType(DecorationScaleDetailPO.SOURCE_LADDER_COUPON_INT);
			scaleDetailPO.setSourceId(daiId);
			scaleDetailPO.setDaiId(daiId);
			scaleDetailPO.setAsid(couponItem.getAsid());
			scaleDetailPO.setMoney(Long.valueOf(couponItem.getMoney()));
			scaleDetailPO.setIsScale(Short.valueOf(isScale));
			scaleDetailPO.setStatus(Short.valueOf(DecorationScaleDetailPO.STATUS_VALID_INT));
			scaleDetailPO.setCreater(operater);
			scaleDetailPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
			scaleDetailPO.setComment("阶梯券收款抵扣");

			decorationScaleDetailDao.save(scaleDetailPO);
		}
	}

	/**
	 * 阶梯券全退回退: 仅全退/倒单退款行(type 7定金退款/8非定金退款)触发, 部分退款(type 4/5/6)不回退, 装修单状态不判定; 配比明细 status 0→1 + 券行 7→2 已领 + 轨迹; 调用点置于 updateDecorationForSaleScale 之前, 配比随本次重算自动修正; 幂等/并发 = 只取 status=0 明细 + 券行仅 7 条件转移(行锁串行化), 重复/并发回退安全
	 */
	private void restoreLadderScaleDetails(String orderId, String salesNo, short refundType, UserPO operater) throws FLException {

		if (refundType != SalesPaymentPO.TYPE_DEPOSITREFUND_INT && refundType != SalesPaymentPO.TYPE_NOTDEPOSITREFUND_INT) {
			return;
		}

		for (DecorationScaleDetailPO scaleDetailPO : decorationScaleDetailDao.queryDecorationScaleDetailValidByOrderId(orderId)) {

			scaleDetailPO.setStatus(Short.valueOf(DecorationScaleDetailPO.STATUS_INVALID_INT));
			scaleDetailPO.setComment(scaleDetailPO.getComment() == null ? "全退回退" : scaleDetailPO.getComment() + " 全退回退");

			decorationScaleDetailDao.update(scaleDetailPO);

			DecorationActivityItemPO couponItem = decorationActivityItemDao.get(scaleDetailPO.getDaiId());

			if (couponItem == null || couponItem.getState() != DecorationActivityItemPO.STATUS_CONSUME_INT) {
				continue;
			}

			couponItem.setState(DecorationActivityItemPO.STATUS_RECEIVE_INT);
			couponItem.setContent((couponItem.getContent() == null ? "" : couponItem.getContent()) + " 全退回退:" + salesNo);

			decorationActivityItemDao.update(couponItem);

			decorationActivityRecordDao.save(new DecorationActivityRecordPO().init(couponItem.getAid(), couponItem, DecorationActivityItemPO.STATUS_RECEIVE_INT, operater, "全退回退"));
		}
	}

	// 销售退款收款
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int refundSalesPayment(SalesPaymentVO salesPaymentVO, SalesReceiptVO salesReceiptVO, String userId, Integer company) throws FLException {

		SalesPaymentPO salesPayment = salesPaymentDao.get(salesPaymentVO.getSpid());

		if (salesPayment == null) {
			throw new FLException(150003, "款项不存在");
		}

		if (salesPayment.getStatus() != SalesPaymentPO.STATUS_INITIAL_INT) {
			throw new FLException(150036, "款项状态不可操作");
		}

		// 验证销售活动积分
		salesActivityService.checkSalesActivity(salesPayment.getSales().getSid(), salesPayment.getReferMoney());

		SalesReceiptPO salesReceiptPO = new SalesReceiptPO();

		UserPO user = userDao.queryUserByUserId(userId);

		salesReceiptPO.setCollecter(user);
		salesReceiptPO.setCollecterName(user.getUserName());
		salesReceiptPO.setCollectTime(new Timestamp(System.currentTimeMillis()));

		if (salesReceiptVO.getComment() != null) {
			salesReceiptPO.setComment(salesReceiptVO.getComment());
		} else {
			salesReceiptPO.setComment("");
		}

		long amount = salesReceiptPO.fillup(salesReceiptVO);

		if (salesPaymentVO.getReferMoney() != amount) {
			throw new FLException(150025, "款项金额不正确");
		}

		SalesPO sales = salesPayment.getSales();

		// 生成预付款相关数据
		if (salesReceiptVO.getAdvance() != null && salesReceiptVO.getAdvance() > 0) {
			paymentService.returnPayment(new PaymentVO().trans(sales.getOrderId(), PaymentPO.PAYMENT_PAYMENTTYPE_MATERIAL_INT, salesReceiptVO.getAdvance(), String.format("SA%sR", salesPayment.getSpid()), String.format("装修单号:%s,销售单:%s,主材预付款", sales.getOrderId(), sales.getNo())), userId);
		}

		// type作为保留字段 目前没有什么用处 原本的意思为: 0 收款 1 退款
		salesReceiptPO.setType(SalesReceiptPO.TYPE_REFUND_INT);
		salesReceiptPO.setRealMoney(salesReceiptVO.getRealMoney());

		salesReceiptDao.save(salesReceiptPO);

		salesPayment.setSalesReceipt(salesReceiptPO);
		salesPayment.setStatus(SalesPaymentPO.STATUS_PAIDFOR_INT);
		salesPayment.setCompany(sales.getPompany());
		salesPaymentDao.update(salesPayment);

		if (salesPayment.getType() == SalesPaymentPO.TYPE_DEPOSITREFUND_INT || salesPayment.getType() == SalesPaymentPO.TYPE_NOTDEPOSITREFUND_INT) {
			sales.setDepositpay(0);
			sales.setDepositpayStatus(SalesPO.DESPOSITPAYSTATUS_UNPAY_SHORT);
			salesDao.update(sales);
		} else if (salesPayment.getType() == SalesPaymentPO.TYPE_MAKEAREFUND_INT) {
			sales.setFullpayTime(new Timestamp(System.currentTimeMillis()));
			sales.setFullpayStatus(SalesPO.FULLPAYSTATUS_PAYED_SHORT);
			salesDao.update(sales);
		} else if (salesPayment.getType() == SalesPaymentPO.TYPE_REFUNDS_INT) {
			salesRefundsDao.updateSalesRefundsForStatusBySpid(salesPaymentVO.getSpid(), SalesPaymentPO.STATUS_PAIDFOR_INT);
		}

		// 阶梯券全退回退(仅全退/倒单 type7/8; 部分退款不回退; 装修单状态不判定): 配比明细作废+券行7→2, 置于销售比例重算之前随本次生效
		restoreLadderScaleDetails(sales.getOrderId(), sales.getNo(), salesPayment.getType(), user);

		decorationAdditionService.updateDecorationForSaleScale(new DecorationVO(sales.getOrderId())); // 更新装修单上的销售比例

		decorationService.sendMessage(sales.getOrderId(), "主材单", String.format("主材退款金额%.3f元", Arith.div(salesPayment.getReferMoney(), 1000.0)), String.format("pages/payment/receipt/receipt?orderId=%s&rid=%s&paymentType=3", sales.getOrderId(), salesReceiptPO.getSrId()));

		// 消息队列: messagequeuing 走款项事件口径(PAYMENT_PAID, 见 queuePaymentEvent); messagecueuing 保持原口径(event=PAYMENT_REFUNDED)不变
		String refundArgs = "{\"orderId\":\"" + sales.getOrderId() + "\",\"sid\":" + sales.getSid() + ",\"spid\":" + salesPayment.getSpid() + ",\"userId\":\"" + userId + "\",\"event\":\"PAYMENT_REFUNDED\",\"paymentType\":\"" + salesPayment.getType() + "\",\"referMoney\":" + salesPayment.getReferMoney() + "}";
		queuePaymentEvent(salesPayment, "refundSalesPayment", MessageQueuingPO.EVENT_PAYMENT_PAID_STR, userId);
		messageQueuingDao.save(new MessageCueuingPO().init(sales.getOrderId(), "refundSalesPayment", refundArgs));

		return 0;
	}

	// 销售撤款：执行未付款的退款类款项行(type=4), 非券金额退回到主材预付款余额并闭环退货单; 非退款类行一律拒绝(防止未收款的定金/补款行被当退款执行造成资损)
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int withdrawSalesPayment(SalesPaymentVO salesPaymentVO, String userId, Integer company) throws FLException {

		SalesPaymentPO salesPaymentPO = salesPaymentDao.get(salesPaymentVO.getSpid());

		if (salesPaymentPO == null) {
			throw new FLException(150003, "款项不存在");
		}

		if (salesPaymentPO.getType() != SalesPaymentPO.TYPE_REFUNDS_INT) {
			throw new FLException(150012, "款项不能进行退款");
		}

		SalesReceiptVO salesReceiptVO = new SalesReceiptVO();

		salesReceiptVO.setAdvance(salesPaymentPO.getReferMoney());
		salesReceiptVO.setRealMoney(salesPaymentPO.getReferMoney());

		salesPaymentVO.setReferMoney(salesPaymentPO.getReferMoney());

		refundSalesPayment(salesPaymentVO, salesReceiptVO, userId, company);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int confirmSalesPayment(List<Long> spids, String userId) throws FLException {

		List<Long> salesIds = new ArrayList<Long>();
		List<Long> salesIds4NotRefundDeposit = new ArrayList<Long>();

		UserPO user = userDao.queryUserByUserId(userId);

		for (Long spid : spids) {

			SalesPaymentPO salesPayment = salesPaymentDao.get(spid);

			if (salesPayment == null) {
				throw new FLException(150003, "款项不存在");
			}

			if (salesPayment.getStatus() != SalesPaymentPO.STATUS_PAIDFOR_INT) {
				throw new FLException(150036, "款项状态不可操作");
			}

			// 不可退定金(后增加的8)也会生成预结算信息
			if (salesPayment.getType() == SalesPaymentPO.TYPE_NOTDEPOSITREFUND_INT) {
				salesIds4NotRefundDeposit.add(salesPayment.getSales().getSid());
			}

			// 补款(3)和补款退款(5)的时候 , 会生成预结算信息
			if (salesPayment.getType() == SalesPaymentPO.TYPE_REPLENISHMENT_INT || salesPayment.getType() == SalesPaymentPO.TYPE_MAKEAREFUND_INT) {
				salesIds.add(salesPayment.getSales().getSid());
			}

			salesPayment.setStatus(SalesPaymentPO.STATUS_CONFIRMED_INT);
			salesPaymentDao.update(salesPayment);

			queuePaymentEvent(salesPayment, "confirmSalesPayment", MessageQueuingPO.EVENT_PAYMENT_CONFIRMED_STR, userId);

			SalesReceiptPO salesReceiptPO = salesPayment.getSalesReceipt();
			salesReceiptPO.setConfirmTime(new Timestamp(System.currentTimeMillis()));

			salesReceiptPO.setConfirmer(user);
			salesReceiptPO.setConfirmerName(user.getUserName());

			salesReceiptDao.update(salesReceiptPO);

			SalesPO salesPO = salesPayment.getSales();

			if (salesPayment.getType() == SalesPaymentPO.TYPE_DEPOSIT_INT || salesPayment.getType() == SalesPaymentPO.TYPE_NOTDEPOSITREFUND_INT) {

				salesPO.setDepositpayStatus(SalesPO.DESPOSITPAYSTATUS_CONFIRM_SHORT);
				salesDao.update(salesPO);
			} else if (salesPayment.getType() == SalesPaymentPO.TYPE_REPLENISHMENT_INT) {

				salesPO.setFullpayStatus(SalesPO.FULLPAYSTATUS_CONFIRM_SHORT);
				salesDao.update(salesPO);
			} else if (salesPayment.getType() == SalesPaymentPO.TYPE_MAKEAREFUND_INT) {

				salesPO.setFullpayStatus(SalesPO.FULLPAYSTATUS_CONFIRM_SHORT);
				salesDao.update(salesPO);
			}
		}

		if (salesIds4NotRefundDeposit.size() > 0) {
			salesBalanceService.advSalesBalance(salesIds4NotRefundDeposit, userId);
		}

		if (salesIds.size() > 0) {
			salesBalanceService.revSalesBalance(salesIds, userId);
			salesBalanceService.preSalesBalance(salesIds, userId);
		}

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int affirmSalesPayment(SalesPaymentVO salesPayment, String securityCode, String verifyCode, String phoneCode, String company) throws FLException {

		if (securityCode != null && verifyCode != null && !FormatUtil.checkVode(verifyCode, securityCode)) {
			throw new FLException(330012, "验证失败,请重新验证");
		}

		String orderId = salesPayment.getSales().getOrderId();

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(orderId);

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		if (salesPayment.getSales().getCustomer() == null) {
			throw new FLException(130002, "客户不存在");
		}

		WeChatPhoneInfoVO weChatPhoneInfoVO = null;

		if (phoneCode != null) {
			weChatPhoneInfoVO = weChatAppService.queryPhoneInfo(phoneCode, company);
		}

		if (weChatPhoneInfoVO != null && weChatPhoneInfoVO.getPhoneNumber() != null) {
			salesPayment.getSales().getCustomer().setPhone(weChatPhoneInfoVO.getPhoneNumber());
		}

		if (salesPayment.getSales().getCustomer().getPhone() != null && !SensitiveDataHelper.phoneEquals(salesPayment.getSales().getCustomer().getPhone(), decorationPO.getCustomer().getPhone())) {
			throw new FLException(130115, "客户电话不匹配");
		}

		com.fanglin.customer.vo.DecorationVO cecorationVO = new com.fanglin.customer.vo.DecorationVO();

		cecorationVO.setOrderId(orderId);
		cecorationVO.setUnionId(salesPayment.getSales().getCustomer().getNo());

		if (salesPayment.getSales().getCustomer().getNo() != null && decorationService.queryDecoration(cecorationVO).getOrderId() == null) {
			throw new FLException(330017, "装修单未绑定");
		}

		SalesPaymentPO salesPaymentPO = salesPaymentDao.get(salesPayment.getSpid());

		if (salesPaymentPO == null) {
			throw new FLException(150003, "款项不存在");
		}

		salesPaymentPO.setIsAffirm(SalesPaymentPO.ISAFFIRM_CONFIRM_SHORT);
		salesPaymentPO.setAffirmTime(new Timestamp(System.currentTimeMillis()));

		salesPaymentDao.update(salesPaymentPO);

		return 0;
	}

	// 撤销定金销售款
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int cancelSalesPaymentForDeposit(SalesPaymentVO salesPaymentVO, String userId) throws FLException {

		long sid = salesPaymentVO.getSales().getSid();

		if (salesPaymentDao.countSalesPayment(sid, Arrays.asList(SalesPaymentPO.TYPE_REPLENISHMENT_INT)) > 0) {
			throw new FLException(150040, "补款已存在");
		}

		List<Short> types = Arrays.asList(SalesPaymentPO.TYPE_DEPOSIT_INT, SalesPaymentPO.TYPE_NOTDEPOSITREFUND_INT);

		SalesPaymentPO depositSalesPaymentPO = salesPaymentDao.querySalesPayment(sid, types);

		if (depositSalesPaymentPO == null) {
			throw new FLException(150037, "定金不存在");
		}

		if (depositSalesPaymentPO.getStatus() != SalesPaymentPO.STATUS_INITIAL_INT) {
			throw new FLException(150036, "款项状态不可操作");
		}

		// 纵深防御(拍板6): 含有效阶梯券配比明细的收款行不可删除(明细仅产生于PAIDFOR, 当前状态机不可达, 防状态松动致配比倒挂)
		if (decorationScaleDetailDao.countDecorationScaleDetailBySpid(depositSalesPaymentPO.getSpid()) > 0) {
			throw new FLException(140119, "收款含优惠额度券配比明细,不可删除");
		}

		SalesPO salesPO = salesDao.get(sid);

		salesPO.setDepositpay(0);
		salesPO.setDepositpayStatus(SalesPO.DESPOSITPAYSTATUS_INIT_SHORT);
		salesPO.setCtype(SalesPO.CTYPE_PASS_INT);
		salesPO.setCvalue(0);

		salesDao.update(salesPO);

		// 删除前取数入队(删除后款项行不存在)
		queuePaymentEvent(depositSalesPaymentPO, "cancelSalesPaymentForDeposit", MessageQueuingPO.EVENT_PAYMENT_CANCELLED_STR, userId);

		salesPaymentDao.delete(depositSalesPaymentPO);

		return 0;
	}

	// 撤销补款销售款
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int cancelSalesPaymentForFullpay(SalesPaymentVO salesPaymentVO, String userId) throws FLException {

		long sid = salesPaymentVO.getSales().getSid();

		List<Short> types = Arrays.asList(SalesPaymentPO.TYPE_REPLENISHMENT_INT, SalesPaymentPO.TYPE_MAKEAREFUND_INT);

		SalesPaymentPO salesPayment = salesPaymentDao.querySalesPayment(sid, types);

		if (salesPayment == null) {
			throw new FLException(150038, "补款不存在");
		}

		if (salesPayment.getStatus() != SalesPaymentPO.STATUS_INITIAL_INT) {
			throw new FLException(150036, "款项状态不可操作");
		}

		// 纵深防御(拍板6): 含有效阶梯券配比明细的收款行不可删除(明细仅产生于PAIDFOR, 当前状态机不可达, 防状态松动致配比倒挂)
		if (decorationScaleDetailDao.countDecorationScaleDetailBySpid(salesPayment.getSpid()) > 0) {
			throw new FLException(140119, "收款含优惠额度券配比明细,不可删除");
		}

		SalesPO salesPO = salesDao.get(sid);

		salesPO.setFullpay(0);
		salesPO.setFullpayStatus(SalesPO.FULLPAYSTATUS_INIT_SHORT);

		salesDao.update(salesPO);

		// 删除前取数入队(删除后款项行不存在)
		queuePaymentEvent(salesPayment, "cancelSalesPaymentForFullpay", MessageQueuingPO.EVENT_PAYMENT_CANCELLED_STR, userId);

		salesPaymentDao.delete(salesPayment);

		return 0;
	}

	// 生成销售款中定金退款
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int refundSalesPaymentForDeposit(SalesPaymentVO salesPaymentVO, String cuid) throws FLException {

		long sid = salesPaymentVO.getSales().getSid();

		SalesPO salesPO = salesDao.get(sid);

		if (salesPaymentDao.countSalesPayment(sid, Arrays.asList(SalesPaymentPO.TYPE_REPLENISHMENT_INT)) > 0) {
			throw new FLException(150040, "补款已存在");
		}

		List<Short> types = Arrays.asList(SalesPaymentPO.TYPE_DEPOSIT_INT);

		SalesPaymentPO depositSalesPaymentPO = salesPaymentDao.querySalesPayment(sid, types);

		if (depositSalesPaymentPO == null) {
			throw new FLException(150037, "定金不存在");
		}

		if (depositSalesPaymentPO.getStatus() != SalesPaymentPO.STATUS_CONFIRMED_INT) {
			throw new FLException(150012, "款项不能进行退款");
		}

		// 验证销售活动积分
		salesActivityService.checkSalesActivity(sid, depositSalesPaymentPO.getReferMoney());

		SalesPaymentPO salesPaymentPO = new SalesPaymentPO(new UserPO(), new SalesPO());

		salesPaymentPO.setSales(salesPO);
		salesPaymentPO.setOrderId(salesPO.getOrderId());
		salesPaymentPO.setType(SalesPaymentPO.TYPE_DEPOSITREFUND_INT);
		salesPaymentPO.setStatus(SalesPaymentPO.STATUS_INITIAL_INT);
		salesPaymentPO.setCategory(salesPO.getCategory());
		salesPaymentPO.setBrand(salesPO.getBrand().getName());

		UserPO userPO = userDao.queryUserByUserId(cuid);
		salesPaymentPO.setCreater(userPO);
		salesPaymentPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
		salesPaymentPO.setReferMoney(depositSalesPaymentPO.getReferMoney());
		salesPaymentPO.setCompany(salesPO.getCompany());

		salesPO.setDepositpay(0);
		salesPO.setDepositpayStatus(SalesPO.DESPOSITPAYSTATUS_INIT_SHORT);
		salesPO.setStatus(SalesPO.STATUS_WAST_SHORT);
		salesDao.update(salesPO);

		decorationAccountStatusService.updateDecorationAccountStatus(salesPO.getOrderId(), DecorationAccountStatusPO.TYPE_SALES_INT);

		salesPaymentDao.save(salesPaymentPO);

		salesPaymentVO.setSpid(salesPaymentPO.getSpid());

		return 0;
	}

	// 生成销售款项中券退款
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int refundSalesPaymentForCoupon(SalesVO salesVO, String cuid) throws FLException {

		long sid = salesVO.getSid();

		SalesPO salesPO = salesDao.get(sid);

		List<Short> types = Arrays.asList(SalesPaymentPO.TYPE_REPLENISHMENT_INT, SalesPaymentPO.TYPE_MAKEAREFUND_INT);

		int counts = salesPaymentDao.countSalesPayment(sid, types);

		if (counts == 0) {
			throw new FLException(150003, "款项不存在");
		}

		List<Short> type = Arrays.asList(SalesPaymentPO.TYPE_VOUCHERREFUND_INT);

		SalesPaymentPO couponSalesPaymentPO = salesPaymentDao.querySalesPayment(sid, type);

		if (couponSalesPaymentPO != null) {
			throw new FLException(150032, "销售退券款项已存在");
		}

		// 验证销售活动积分
		salesActivityService.checkSalesActivity(sid, salesVO.getCoupon());

		SalesPaymentPO salesPaymentPO = new SalesPaymentPO(new UserPO(), new SalesPO());

		salesPaymentPO.setSales(salesPO);
		salesPaymentPO.setOrderId(salesPO.getOrderId());
		salesPaymentPO.setType(SalesPaymentPO.TYPE_VOUCHERREFUND_INT);
		salesPaymentPO.setStatus(SalesPaymentPO.STATUS_INITIAL_INT);
		salesPaymentPO.setCategory(salesPO.getCategory());
		salesPaymentPO.setBrand(salesPO.getBrand().getName());

		UserPO userPO = userDao.queryUserByUserId(cuid);
		salesPaymentPO.setCreater(userPO);
		salesPaymentPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
		salesPaymentPO.setReferMoney(salesVO.getCoupon());
		salesPaymentPO.setCompany(salesPO.getCompany());

		salesPO.setCoupon(salesVO.getCoupon());
		salesPO.setCouponInfo(salesVO.getCouponInfo());
		salesDao.update(salesPO);

		salesPaymentDao.save(salesPaymentPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateSalesPayment(SalesPaymentVO salesPaymentVO, SalesReceiptVO salesReceipt) throws FLException {

		SalesPaymentPO salesPaymentPO = salesPaymentDao.get(salesPaymentVO.getSpid());

		if (salesPaymentPO == null) {
			throw new FLException(150003, "款项不存在");
		}

		SalesReceiptPO salesReceiptPO = salesPaymentPO.getSalesReceipt();

		if (salesPaymentPO.getStatus() != 1) {
			throw new FLException(150036, "款项状态不可操作");
		}

		long amount = salesReceiptPO.fillup(salesReceipt);

		if (salesPaymentVO.getReferMoney() != amount) {
			throw new FLException(150025, "款项金额不正确");
		}

		salesReceiptPO.setRealMoney(salesReceipt.getRealMoney());

		salesReceiptDao.update(salesReceiptPO);
	}

	@Override
	public void sendSalesPayment(SalesPaymentVO salesPaymentVO) throws FLException {

		SalesPaymentPO salesPaymentPO = salesPaymentDao.get(salesPaymentVO.getSpid());

		if (salesPaymentPO == null) {
			throw new FLException(150003, "款项不存在");
		}

		String orderId = salesPaymentPO.getSales().getOrderId();

		decorationService.sendMessage(orderId, "销售收款", String.format("销售待付款金额%.3f元", Arith.div(salesPaymentPO.getReferMoney(), 1000.0)), String.format("pages/payment/redirect/redirect?orderId=%s&pid=%s&paymentType=3&atttype=1", orderId, salesPaymentPO.getSpid()));
	}

	@Override
	public void pushSalesPayment(SalesPaymentVO salesPayment) throws FLException {

		SalesPaymentPO salesPaymentPO = salesPaymentDao.get(salesPayment.getSpid());

		if (salesPaymentPO == null) {
			throw new FLException(150003, "款项不存在");
		}

		String orderId = salesPaymentPO.getSales().getOrderId();

		decorationService.sendMessage(orderId, "销售收款", String.format("销售待付款金额%.3f元", Arith.div(salesPaymentPO.getReferMoney(), 1000.0)), String.format("pages/payment/confirm/confirm?orderId=%s&pid=%s&paymentType=3", orderId, salesPaymentPO.getSpid()));
	}

	// 主材款事件入队(information.messagequeuing): args 统一含 operation/event/款项主键 spid, 由 fastjson 生成保证转义
	private void queuePaymentEvent(SalesPaymentPO salesPayment, String operation, String event, String userId) {

		SalesPO sales = salesPayment.getSales();

		Map<String, Object> args = new LinkedHashMap<String, Object>();

		args.put("operation", operation);
		args.put("event", event);
		args.put("spid", salesPayment.getSpid());
		args.put("sid", sales.getSid());
		args.put("orderId", sales.getOrderId());
		args.put("paymentType", salesPayment.getType());
		args.put("referMoney", salesPayment.getReferMoney());
		args.put("userId", userId);

		messageQueuingDao.save(new MessageQueuingPO().init(sales.getOrderId(), operation, JSON.toJSONString(args)));
	}
}

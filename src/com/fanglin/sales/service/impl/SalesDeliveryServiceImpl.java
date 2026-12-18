package com.fanglin.sales.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.SerializationUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.communion.dao.BrandDao;
import com.fanglin.communion.vo.BrandVO;
import com.fanglin.communion.vo.CustomerVO;
import com.fanglin.communion.vo.DepartmentVO;
import com.fanglin.communion.vo.DutyVO;
import com.fanglin.communion.vo.HouseVO;
import com.fanglin.communion.vo.VillageVO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.data.material.vo.ColorVO;
import com.fanglin.data.material.vo.FormatVO;
import com.fanglin.data.material.vo.GoodsVO;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.dao.UserPartnerDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.personel.po.UserPartnerPO;
import com.fanglin.personel.vo.UserBaseVO;
import com.fanglin.right.dao.SalesDeliveryStatusRightDao;
import com.fanglin.right.po.SalesDeliveryStatusRightPO;
import com.fanglin.sales.dao.SalesBalanceDao;
import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.decoration.vo.DecorationVO;
import com.fanglin.sales.dao.SalesDao;
import com.fanglin.sales.dao.SalesDeliveryDao;
import com.fanglin.sales.dao.SalesDeliveryItemDao;
import com.fanglin.sales.dao.SalesItemDao;
import com.fanglin.sales.po.SalesBalancePO;
import com.fanglin.sales.po.SalesDeliveryItemPO;
import com.fanglin.sales.po.SalesDeliveryPO;
import com.fanglin.sales.po.SalesItemPO;
import com.fanglin.sales.po.SalesPO;
import com.fanglin.sales.service.SalesDeliveryService;
import com.fanglin.sales.vo.SalesDeliveryItemVO;
import com.fanglin.sales.vo.SalesDeliveryVO;
import com.fanglin.sales.vo.SalesItemVO;
import com.fanglin.sales.vo.SalesVO;
import com.fanglin.utils.Arith;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.Paging;

@Service("salesDeliveryService")
@Transactional(readOnly = true)
public class SalesDeliveryServiceImpl implements SalesDeliveryService {

	@Autowired
	private SalesDeliveryDao salesDeliveryDao;

	@Autowired
	private SalesDeliveryItemDao salesDeliveryItemDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private UserPartnerDao userPartnerDao;

	@Autowired
	private SalesDao salesDao;

	@Autowired
	private DecorationDao decorationDao;

	@Autowired
	private SalesItemDao salesItemDao;

	@Autowired
	private SalesDeliveryStatusRightDao salesDeliveryStatusRightDao;

	@Autowired
	private SalesBalanceDao salesBalanceDao;

	@Autowired
	private BrandDao brandDao;

	/**
	 * 楼盘地址统一到装修单口径: 逐行按sales.orderId取装修单, sales.ptv过程赋值sales.decoration(与配送弹窗queryDecorationByOrderId同接口同口径),
	 * 前端列表列优先显示sales.decoration.house(装修单hid的楼盘), 无装修单行回退sales.house; 页行数少(分页20)逐行查询可接受
	 */
	private void fillDecoration(List<SalesDeliveryItemVO> salesDeliveryItemVOs) {

		for (SalesDeliveryItemVO item : salesDeliveryItemVOs) {

			if (item.getSales() == null || item.getSales().getOrderId() == null || item.getSales().getDecoration() != null) continue;

			DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(item.getSales().getOrderId());

			if (decorationPO == null) continue;

			DecorationVO decorationVO = new DecorationVO();

			decorationPO.ptvcascade(decorationVO);

			item.getSales().setDecoration(decorationVO);
		}
	}

	public void pageSalesDeliveryItem(Paging paging, List<Filter> filters, int company, List<Short> statuses, String companyType) throws FLException {

		filters.add(new Filter("statuses", statuses, "in", Filter.RANGE_TYPE_SHORT_INT));

		if (companyType != null) filters.add(new Filter(companyType, String.valueOf(company), "eq"));
		else return;

		List<SalesDeliveryItemPO> salesDeliveryItemPOs = salesDeliveryItemDao.pageSalesDeliveryItem(paging, filters, company);
		List<SalesDeliveryItemVO> salesDeliveryItemVOs = new ArrayList<SalesDeliveryItemVO>();

		for (SalesDeliveryItemPO salesDeliveryItemPO : salesDeliveryItemPOs) {
			salesDeliveryItemVOs.add(salesDeliveryItemPO.ptv(new SalesDeliveryItemVO(new SalesVO(new HouseVO(new VillageVO()), new CustomerVO(), new UserBaseVO(new DutyVO(), new DepartmentVO()), new DepartmentVO(), new DepartmentVO(), new UserBaseVO(new DutyVO(), new DepartmentVO()), new DepartmentVO(), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(), new UserBaseVO(), new UserBaseVO(), new BrandVO()), new SalesItemVO(new GoodsVO(), new ColorVO(), new FormatVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()))));
		}

		fillDecoration(salesDeliveryItemVOs);

		fillDecoration(salesDeliveryItemVOs);

		paging.setData(salesDeliveryItemVOs);
	}

	@Override
	public void pageSalesDeliveryItemForSupplier(Paging paging, List<Filter> filters, String userId, int company, String companyType) throws FLException {

		UserPO userPO = userDao.queryUserByUserId(userId);

		if (userPO == null) return;

		int uid = userPO.getUid();

		// 驻店员经归属关系(userpartner type=5, uid=厂商/puid=驻店员)查其归属厂商的数据
		if (userPO.getType() == UserPO.TYPE_INSTORER_INT) {

			UserPartnerPO partnerPO = userPartnerDao.queryUserPartnerByPuid(userPO.getUid(), UserPartnerPO.TYPE_SUPPLIER_INT, company);

			if (partnerPO == null) return;

			uid = partnerPO.getUid();
		}

		List<SalesDeliveryItemPO> salesDeliveryItemPOs = salesDeliveryItemDao.pageSalesDeliveryItem(paging, filters, company, uid);
		List<SalesDeliveryItemVO> salesDeliveryItemVOs = new ArrayList<SalesDeliveryItemVO>();

		for (SalesDeliveryItemPO salesDeliveryItemPO : salesDeliveryItemPOs) {
			salesDeliveryItemVOs.add(salesDeliveryItemPO.ptv(new SalesDeliveryItemVO(new SalesVO(new HouseVO(new VillageVO()), new CustomerVO(), new UserBaseVO(new DutyVO(), new DepartmentVO()), new DepartmentVO(), new DepartmentVO(), new UserBaseVO(new DutyVO(), new DepartmentVO()), new DepartmentVO(), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(), new UserBaseVO(), new UserBaseVO(), new BrandVO()), new SalesItemVO(new GoodsVO(), new ColorVO(), new FormatVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()))));
		}

		fillDecoration(salesDeliveryItemVOs);

		fillDecoration(salesDeliveryItemVOs);

		paging.setData(salesDeliveryItemVOs);
	}

	@Override
	public void pageSalesDeliveryItemForInstorer(Paging paging, List<Filter> filters, String userId, int company, String companyType) throws FLException {

		// 前端未传companyType时按销售公司维度兜底(对齐老版页面else分支语义), 不再直接返回空
		if (companyType == null) companyType = "company";

		filters.add(new Filter(companyType, String.valueOf(company), "eq"));

		UserPO userPO = userDao.queryUserByUserId(userId);

		if (userPO == null) return;

		List<SalesDeliveryItemPO> salesDeliveryItemPOs = salesDeliveryItemDao.pageSalesDeliveryItemForInstorer(paging, filters, company, userPO.getUid());
		List<SalesDeliveryItemVO> salesDeliveryItemVOs = new ArrayList<SalesDeliveryItemVO>();

		for (SalesDeliveryItemPO salesDeliveryItemPO : salesDeliveryItemPOs) {
			salesDeliveryItemVOs.add(salesDeliveryItemPO.ptv(new SalesDeliveryItemVO(new SalesVO(new HouseVO(new VillageVO()), new CustomerVO(), new UserBaseVO(new DutyVO(), new DepartmentVO()), new DepartmentVO(), new DepartmentVO(), new UserBaseVO(new DutyVO(), new DepartmentVO()), new DepartmentVO(), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(), new UserBaseVO(), new UserBaseVO(), new BrandVO()), new SalesItemVO(new GoodsVO(), new ColorVO(), new FormatVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()))));
		}

		fillDecoration(salesDeliveryItemVOs);

		fillDecoration(salesDeliveryItemVOs);

		paging.setData(salesDeliveryItemVOs);
	}

	@Override
	public List<SalesDeliveryItemVO> querySalesDeliveryItem(SalesDeliveryItemVO salesDeliveryItemVO) {

		List<SalesDeliveryItemPO> salesDeliveryItemPOs = salesDeliveryItemDao.querySalesDeliveryItem(salesDeliveryItemVO.getSales().getSid());
		List<SalesDeliveryItemVO> salesDeliveryItemVOs = new ArrayList<SalesDeliveryItemVO>();

		for (SalesDeliveryItemPO salesDeliveryItemPO : salesDeliveryItemPOs) {
			salesDeliveryItemVOs.add(salesDeliveryItemPO.ptv(new SalesDeliveryItemVO(new SalesVO(new HouseVO(new VillageVO()), new CustomerVO(), new UserBaseVO(new DutyVO(), new DepartmentVO()), new DepartmentVO(), new DepartmentVO(), new UserBaseVO(new DutyVO(), new DepartmentVO()), new DepartmentVO(), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(), new UserBaseVO(), new UserBaseVO(), new BrandVO()), new SalesItemVO(new GoodsVO(), new ColorVO(), new FormatVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()), new UserBaseVO(new DutyVO(), new DepartmentVO()))));
		}

		return salesDeliveryItemVOs;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void tranSalesDeliveryItem(List<SalesDeliveryItemVO> salesDeliveryItems, String userId) throws FLException {

		UserPO traner = userDao.queryUserByUserId(userId);

		for (SalesDeliveryItemVO salesDeliveryItemVO : salesDeliveryItems) {

			SalesDeliveryItemPO salesDeliveryItemPO = salesDeliveryItemDao.get(salesDeliveryItemVO.getSdiid());

			if (salesDeliveryItemPO == null) continue;
			if (salesDeliveryItemPO.getStatus() != SalesDeliveryItemPO.STATUS_INIT_INT) continue;

			salesDeliveryItemPO.setTraner(traner);
			salesDeliveryItemPO.setStatus(SalesDeliveryItemPO.STATUS_TRAN_INT);
			salesDeliveryItemPO.setTranTime(DateUtil.getDateToTimestamp(new Date()));

			salesDeliveryItemDao.update(salesDeliveryItemPO);
			salesDeliveryItemDao.flush();

			List<SalesDeliveryStatusRightPO> rights = salesDeliveryStatusRightDao.querySalesDeliveryStatusRight(salesDeliveryItemPO.getSalesItem().getGoods().getBid());

			if (rights != null && rights.size() != 0) {
				checkSalesDeliveryItem(salesDeliveryItemPO, rights, SalesDeliveryItemPO.STATUS_TRAN_INT, traner);
			}

			salesDeliveryItemDao.update(salesDeliveryItemPO);

			if (salesDeliveryItemVO.getTrnum() == null) continue;

			SalesItemPO salesItemPO = salesDeliveryItemPO.getSalesItem();

			if (salesItemPO == null) continue;

			salesItemPO.setTrnum(salesDeliveryItemVO.getTrnum());

			salesItemDao.update(salesItemPO);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void checkSalesDeliveryItem(List<SalesDeliveryItemVO> salesDeliveryItems, String userId) throws FLException {

		UserPO checker = userDao.queryUserByUserId(userId);

		for (SalesDeliveryItemVO salesDeliveryItemVO : salesDeliveryItems) {

			SalesDeliveryItemPO salesDeliveryItemPO = salesDeliveryItemDao.get(salesDeliveryItemVO.getSdiid());

			if (salesDeliveryItemPO == null) continue;
			if (salesDeliveryItemPO.getStatus() != SalesDeliveryItemPO.STATUS_TRAN_INT) continue;

			salesDeliveryItemPO.setChecker(checker);
			salesDeliveryItemPO.setStatus(SalesDeliveryItemPO.STATUS_CHECK_INT);
			salesDeliveryItemPO.setCheckTime(DateUtil.getDateToTimestamp(new Date()));

			salesDeliveryItemDao.update(salesDeliveryItemPO);
			salesDeliveryItemDao.flush();

			List<SalesDeliveryStatusRightPO> rights = salesDeliveryStatusRightDao.querySalesDeliveryStatusRight(salesDeliveryItemPO.getSalesItem().getGoods().getBid());

			if (rights != null && rights.size() != 0) {
				checkSalesDeliveryItem(salesDeliveryItemPO, rights, SalesDeliveryItemPO.STATUS_CHECK_INT, checker);
			}

			salesDeliveryItemDao.update(salesDeliveryItemPO);
			salesDeliveryItemDao.flush();

			salesBalanceDao.updateSalesBalance(salesDeliveryItemPO.getSales().getSid(), SalesBalancePO.ONETYPE_INIT_INT, "verifyStatus", SalesBalancePO.DELIVERSTATUS_PART_INT);

			if (salesDeliveryItemDao.countSalesDeliveryItem(salesDeliveryItemPO.getSales().getSid(), SalesDeliveryItemPO.STATUS_CHECK_INT) == 0) {
				salesBalanceDao.updateSalesBalance(salesDeliveryItemPO.getSales().getSid(), SalesBalancePO.ONETYPE_INIT_INT, "verifyStatus", SalesBalancePO.DELIVERSTATUS_ALL_INT);
			}

		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void confirmSalesDeliveryItem(List<SalesDeliveryItemVO> salesDeliveryItems, String userId) throws FLException {

		UserPO confirmer = userDao.queryUserByUserId(userId);

		for (SalesDeliveryItemVO salesDeliveryItemVO : salesDeliveryItems) {

			SalesDeliveryItemPO salesDeliveryItemPO = salesDeliveryItemDao.get(salesDeliveryItemVO.getSdiid());

			if (salesDeliveryItemPO == null) continue;
			if (salesDeliveryItemPO.getStatus() != SalesDeliveryItemPO.STATUS_CHECK_INT) continue;

			salesDeliveryItemPO.setConfirmer(confirmer);
			salesDeliveryItemPO.setStatus(SalesDeliveryItemPO.STATUS_CONFIRM_INT);
			salesDeliveryItemPO.setConfirmTime(DateUtil.getDateToTimestamp(new Date()));

			salesDeliveryItemDao.update(salesDeliveryItemPO);
			salesDeliveryItemDao.flush();

			List<SalesDeliveryStatusRightPO> rights = salesDeliveryStatusRightDao.querySalesDeliveryStatusRight(salesDeliveryItemPO.getSalesItem().getGoods().getBid());

			if (rights != null && rights.size() != 0) {
				checkSalesDeliveryItem(salesDeliveryItemPO, rights, SalesDeliveryItemPO.STATUS_CONFIRM_INT, confirmer);
			}

			salesDeliveryItemDao.update(salesDeliveryItemPO);
			salesDeliveryItemDao.flush();

			salesBalanceDao.updateSalesBalance(salesDeliveryItemPO.getSales().getSid(), SalesBalancePO.ONETYPE_INIT_INT, "confirmStatus", SalesBalancePO.DELIVERSTATUS_PART_INT);

			if (salesDeliveryItemDao.countSalesDeliveryItem(salesDeliveryItemPO.getSales().getSid(), SalesDeliveryItemPO.STATUS_CONFIRM_INT) == 0) {
				salesBalanceDao.updateSalesBalance(salesDeliveryItemPO.getSales().getSid(), SalesBalancePO.ONETYPE_INIT_INT, "confirmStatus", SalesBalancePO.DELIVERSTATUS_ALL_INT);
			}
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void finishSalesDeliveryItem(List<SalesDeliveryItemVO> salesDeliveryItems, String userId) throws FLException {

		UserPO finisher = userDao.queryUserByUserId(userId);

		for (SalesDeliveryItemVO salesDeliveryItemVO : salesDeliveryItems) {

			SalesDeliveryItemPO salesDeliveryItemPO = salesDeliveryItemDao.get(salesDeliveryItemVO.getSdiid());

			if (salesDeliveryItemPO == null) continue;
			if (salesDeliveryItemPO.getStatus() != SalesDeliveryItemPO.STATUS_CONFIRM_INT) continue;

			salesDeliveryItemPO.setFinisher(finisher);
			salesDeliveryItemPO.setStatus(SalesDeliveryItemPO.STATUS_FINISH_INT);
			salesDeliveryItemPO.setFinishTime(DateUtil.getDateToTimestamp(new Date()));

			salesDeliveryItemDao.update(salesDeliveryItemPO);
			salesDeliveryItemDao.flush();

			List<SalesDeliveryStatusRightPO> rights = salesDeliveryStatusRightDao.querySalesDeliveryStatusRight(salesDeliveryItemPO.getSalesItem().getGoods().getBid());

			if (rights != null && rights.size() != 0) {
				checkSalesDeliveryItem(salesDeliveryItemPO, rights, SalesDeliveryItemPO.STATUS_FINISH_INT, finisher);
			}

			salesDeliveryItemDao.update(salesDeliveryItemPO);
			salesDeliveryItemDao.flush();

			salesBalanceDao.updateSalesBalance(salesDeliveryItemPO.getSales().getSid(), SalesBalancePO.ONETYPE_INIT_INT, "deliverStatus", SalesBalancePO.DELIVERSTATUS_PART_INT);

			if (salesDeliveryItemDao.countSalesDeliveryItem(salesDeliveryItemPO.getSales().getSid(), SalesDeliveryItemPO.STATUS_FINISH_INT) == 0) {
				salesBalanceDao.updateSalesBalance(salesDeliveryItemPO.getSales().getSid(), SalesBalancePO.ONETYPE_INIT_INT, "deliverStatus", SalesBalancePO.DELIVERSTATUS_ALL_INT);
			}
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deliveSalesDeliveryItem(SalesDeliveryItemVO salesDeliveryItem, String userId) throws FLException {

		SalesPO salesPO = salesDao.get(salesDeliveryItem.getSales().getSid());

		if (salesPO == null) {
			throw new FLException(260021, "销售单不存在");
		}

		if (!Arrays.asList(SalesPO.STATUS_INIT_SHORT, SalesPO.STATUS_END_SHORT).contains(salesPO.getStatus())) {
			throw new FLException(260022, "销售单状态不可操作");
		}

		if (!Arrays.asList(SalesPO.FULLPAYSTATUS_PAYED_SHORT, SalesPO.FULLPAYSTATUS_CONFIRM_SHORT).contains(salesPO.getFullpayStatus())) {
			throw new FLException(260045, "销售项状态不可操作");
		}

		UserPO creater = userDao.queryUserByUserId(userId);

		SalesDeliveryPO salesDeliveryPO = salesDeliveryDao.querySalesDelivery(salesPO.getSid());

		if (salesDeliveryPO == null) {

			salesDeliveryPO = new SalesDeliveryPO();

			salesDeliveryPO.setSales(salesPO);
			salesDeliveryPO.setCreater(creater);
			salesDeliveryPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
			salesDeliveryPO.setPeliveryTime(DateUtil.getDateToTimestamp(new Date()));
			salesDeliveryPO.setCompany(salesPO.getCompany());

			salesDeliveryDao.save(salesDeliveryPO);
		}

		salesDeliveryDao.flush();

		List<SalesItemPO> salesItemPOs = salesItemDao.querySalesItemBySid(salesDeliveryItem.getSales().getSid());

		for (SalesItemPO salesItemPO : salesItemPOs) {

			List<SalesDeliveryStatusRightPO> rights = salesDeliveryStatusRightDao.querySalesDeliveryStatusRight(salesItemPO.getGoods().getBid());

			if (salesDeliveryItemDao.querySalesDeliveryItemBySiid(salesItemPO.getSiid()) != null) continue;
			if (salesItemPO.getType() == SalesItemPO.TYPE_PACKAGE_INT && salesItemPO.getPsiid() == 0) continue;

			SalesDeliveryItemPO salesDeliveryItemPO = new SalesDeliveryItemPO();

			salesDeliveryItemPO.setSalesItem(salesItemPO);
			salesDeliveryItemPO.setCreater(creater);
			salesDeliveryItemPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
			salesDeliveryItemPO.setProtranTime(salesDeliveryPO.getCreateTime());

			salesDeliveryItemPO.setSales(salesPO);
			salesDeliveryItemPO.setCompany(salesItemPO.getGoods().getCompany());

			salesDeliveryItemPO.setGoods(salesItemPO.getGoods());
			salesDeliveryItemPO.setBrand(brandDao.get(salesItemPO.getGoods().getBid()));

			salesDeliveryItemDao.save(salesDeliveryItemPO);

			if (rights != null && rights.size() != 0) {
				checkSalesDeliveryItem(salesDeliveryItemPO, rights, SalesDeliveryItemPO.STATUS_INIT_INT, creater);
			}

			salesDeliveryItemDao.update(salesDeliveryItemPO);
			salesDeliveryItemDao.flush();
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateSalesDeliveryItem(SalesDeliveryItemVO salesDeliveryItem) throws FLException {

		SalesDeliveryItemPO salesDeliveryItemPO = salesDeliveryItemDao.get(salesDeliveryItem.getSdiid());

		SalesPO salesPO = salesDao.get(salesDeliveryItemPO.getSales().getSid());

		if (salesPO == null) {
			throw new FLException(260021, "销售单不存在");
		}

		salesDeliveryItemPO.setProtranTime(salesDeliveryItem.getProtranTime());

		salesDeliveryItemPO.setComment(salesDeliveryItem.getComment());

		salesDeliveryItemDao.update(salesDeliveryItemPO);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deliveSalesDelivery(SalesDeliveryVO salesDeliveryVO, String userId) throws FLException {

		if (salesDeliveryVO == null) {
			throw new FLException(260021, "销售单不存在");
		}

		if (salesDeliveryVO.getSales() == null) {
			throw new FLException(260021, "销售单不存在");
		}

		SalesPO salesPO = salesDao.get(salesDeliveryVO.getSales().getSid());

		if (salesPO == null) {
			throw new FLException(260021, "销售单不存在");
		}

		SalesDeliveryPO salesDeliveryPO = salesDeliveryDao.querySalesDelivery(salesPO.getSid());

		UserPO creater = userDao.queryUserByUserId(userId);

		if (salesDeliveryPO == null) {

			salesDeliveryPO = new SalesDeliveryPO();

			salesDeliveryPO.setSales(salesPO);
			salesDeliveryPO.setCreater(creater);
			salesDeliveryPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
			salesDeliveryPO.setPeliveryTime(DateUtil.getDateToTimestamp(new Date()));
			salesDeliveryPO.setCompany(salesPO.getCompany());
		}

		if (salesDeliveryVO.getPeliveryTime() != null) {
			salesDeliveryPO.setPeliveryTime(salesDeliveryVO.getPeliveryTime());
		}

		salesDeliveryDao.saveOrUpdate(salesDeliveryPO);

		List<SalesDeliveryItemPO> salesDeliveryItemPOs = salesDeliveryItemDao.querySalesDeliveryItem(salesDeliveryPO.getSales().getSid());

		for (SalesDeliveryItemPO salesDeliveryItemPO : salesDeliveryItemPOs) {
			salesDeliveryItemDao.update(salesDeliveryItemPO.setProtranTime(salesDeliveryPO.getPeliveryTime()));
		}
	}

	private void checkSalesDeliveryItem(SalesDeliveryItemPO salesDeliveryItemPO, List<SalesDeliveryStatusRightPO> rights, Short status, UserPO userPO) {

		List<Short> statuses = new ArrayList<Short>();

		for (SalesDeliveryStatusRightPO salesDeliveryStatusRightPO : rights) {
			if (salesDeliveryStatusRightPO.getChecked() == SalesDeliveryStatusRightPO.CHECKED_CHECK_INT) statuses.add(salesDeliveryStatusRightPO.getStatus());
		}

		balanceSalesDeliveryItem(salesDeliveryItemPO, rights, status, userPO);

		if (!statuses.contains(status)) return;

		switch (status) {
			case SalesDeliveryItemPO.STATUS_INIT_INT:

				checkSalesDeliveryItem(salesDeliveryItemPO, rights, SalesDeliveryItemPO.STATUS_TRAN_INT, userPO);

				break;
			case SalesDeliveryItemPO.STATUS_TRAN_INT:

				salesDeliveryItemPO.setStatus(SalesDeliveryItemPO.STATUS_TRAN_INT);
				salesDeliveryItemPO.setTraner(userPO);
				salesDeliveryItemPO.setTranTime(DateUtil.getDateToTimestamp(new Date()));

				checkSalesDeliveryItem(salesDeliveryItemPO, rights, SalesDeliveryItemPO.STATUS_CHECK_INT, userPO);

				break;
			case SalesDeliveryItemPO.STATUS_CHECK_INT:

				salesDeliveryItemPO.setStatus(SalesDeliveryItemPO.STATUS_CHECK_INT);
				salesDeliveryItemPO.setChecker(userPO);
				salesDeliveryItemPO.setCheckTime(DateUtil.getDateToTimestamp(new Date()));

				checkSalesDeliveryItem(salesDeliveryItemPO, rights, SalesDeliveryItemPO.STATUS_CONFIRM_INT, userPO);

				break;
			case SalesDeliveryItemPO.STATUS_CONFIRM_INT:

				salesDeliveryItemPO.setStatus(SalesDeliveryItemPO.STATUS_CONFIRM_INT);
				salesDeliveryItemPO.setConfirmer(userPO);
				salesDeliveryItemPO.setConfirmTime(DateUtil.getDateToTimestamp(new Date()));

				checkSalesDeliveryItem(salesDeliveryItemPO, rights, SalesDeliveryItemPO.STATUS_FINISH_INT, userPO);

				break;
			case SalesDeliveryItemPO.STATUS_FINISH_INT:

				salesDeliveryItemPO.setStatus(SalesDeliveryItemPO.STATUS_FINISH_INT);
				salesDeliveryItemPO.setFinisher(userPO);
				salesDeliveryItemPO.setFinishTime(DateUtil.getDateToTimestamp(new Date()));

				break;
		}
	}

	private void balanceSalesDeliveryItem(SalesDeliveryItemPO salesDeliveryItemPO, List<SalesDeliveryStatusRightPO> rights, Short status, UserPO userPO) {

		SalesDeliveryStatusRightPO salesDeliveryStatusRightBO = null;

		for (SalesDeliveryStatusRightPO salesDeliveryStatusRightPO : rights) {
			if (salesDeliveryStatusRightPO.getStatus() == status) salesDeliveryStatusRightBO = salesDeliveryStatusRightPO;
		}

		if (salesDeliveryStatusRightBO == null) return;
		if (salesDeliveryStatusRightBO.getCrate() == 0) return;

		SalesBalancePO salesBalancePO = salesBalanceDao.querySalesBalance(salesDeliveryItemPO.getSales().getSid(), salesDeliveryItemPO.getSalesItem().getGoods().getBid(), SalesBalancePO.TYPE_BALANCE_INT, SalesBalancePO.ONETYPE_INIT_INT);

		if (salesBalancePO == null) return;

		SalesBalancePO salesBalanceDO = salesBalanceDao.querySalesBalance(salesDeliveryItemPO.getSales().getSid(), salesDeliveryItemPO.getSalesItem().getGoods().getBid(), SalesBalancePO.TYPE_INIT_INT, SalesBalancePO.ONETYPE_INIT_INT, status);

		if (salesBalanceDO != null) return;

		SalesBalancePO salesBalanceCO = SerializationUtils.clone(salesBalancePO);

		salesBalanceCO.setType(SalesBalancePO.TYPE_INIT_INT);

		int rate = salesDeliveryStatusRightBO.getCrate();

		salesBalanceCO.setAllowance(Arith.mul(salesBalancePO.getAllowance(), rate));
		salesBalanceCO.setBalance(Arith.mul(salesBalancePO.getBalance(), rate));
		salesBalanceCO.setVbalance(Arith.mul(salesBalancePO.getVbalance(), rate));
		salesBalanceCO.setPbalance(Arith.mul(salesBalancePO.getPbalance(), rate));
		salesBalanceCO.setDifference(Arith.mul(salesBalancePO.getDifference(), rate));
		salesBalanceCO.setRate(rate);
		salesBalanceCO.setDeliverSchedule(status);

		salesBalanceDao.save(salesBalanceCO);
	}
}

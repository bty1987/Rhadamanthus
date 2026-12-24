package com.fanglin.customer.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.customer.dao.DecorationPaymentDao;
import com.fanglin.customer.service.DecorationPaymentService;
import com.fanglin.customer.vo.DecorationPaymentVO;
import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.payment.po.DecorationPaymentPO;
import com.fanglin.payment.po.PaytranPO;
import com.fanglin.system.dao.SystemConfigDao;
import com.fanglin.system.po.SystemConfigPO;
import com.fanglin.utils.Paging;

@Service("decorationPaymentOrderService")
@Transactional(readOnly = true)
public class DecorationPaymentServiceImpl implements DecorationPaymentService {

	@Autowired
	private DecorationPaymentDao decorationPaymentDao;

	@Autowired
	private DecorationDao decorationDao;

	@Autowired
	private SystemConfigDao systemConfigDao;

	@Override
	public void queryCusDecorationPayment(Paging paging, List<Filter> filters, DecorationPaymentVO decorationPaymentVO) {

		String orderId = decorationPaymentVO.getOrderId();
		String platform = "";

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(orderId);

		// 查无守卫(2026-12-24): 小程序业主端(summary.js)传路由携带的orderId, 装修单不存在时decorationPO为null
		// 直接getGrade()即NPE(Exception Message: null), 照同包queryCusSalesPayment/Aepair/Complain家族口径转140013
		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		String grade = decorationPO.getGrade();
		int company = decorationPO.getCompany();

		SystemConfigPO systemConfigPO = systemConfigDao.querySystemConfig(String.format("PAYMENT_PLATFORM_WXPAY_PATH_%s_%s_STR", PaytranPO.ATTTYPE_DECORATION_INT, grade), company);

		if (systemConfigPO == null) {
			systemConfigPO = systemConfigDao.querySystemConfig(String.format("PAYMENT_PLATFORM_WXPAY_PATH_%s_STR", grade), company);
		}

		if (systemConfigPO == null) {
			systemConfigPO = systemConfigDao.querySystemConfig("PAYMENT_PLATFORM_WXPAY_PATH_STR", company);
		}

		if (systemConfigPO == null) {
			systemConfigPO = systemConfigDao.querySystemConfig("PAYMENT_PLATFORM_PATH_STR", company);
		}

		if (systemConfigPO != null) platform = systemConfigPO.getValue();

		List<DecorationPaymentPO> decorationPaymentPOs = decorationPaymentDao.queryCusDecorationPayment(paging, filters, orderId);
		List<DecorationPaymentVO> decorationPaymentVOs = new ArrayList<DecorationPaymentVO>();

		if (decorationPaymentPOs.size() != 0 && decorationPaymentPOs != null) {

			for (DecorationPaymentPO decorationPaymentPO : decorationPaymentPOs) {

				decorationPaymentVO = new DecorationPaymentVO();

				decorationPaymentVO.setDpid(decorationPaymentPO.getDpid());
				decorationPaymentVO.setOrderId(orderId);
				decorationPaymentVO.setReferMoney(decorationPaymentPO.getReferMoney());
				decorationPaymentVO.setPaymentStatus(decorationPaymentPO.getPaymentStatus());
				decorationPaymentVO.setPaymentType(decorationPaymentPO.getPaymentType());
				decorationPaymentVO.setOnetype(decorationPaymentPO.getOneType());
				decorationPaymentVO.setTwotype(decorationPaymentPO.getTwoType());
				decorationPaymentVO.setSort(decorationPaymentPO.getSort());

				decorationPaymentVO.setPlatform(platform);

				if (decorationPaymentPO.getDecorationReceipt() != null) {
					decorationPaymentVO.setCollectTime(decorationPaymentPO.getDecorationReceipt().getCollectTime());
				}

				decorationPaymentVOs.add(decorationPaymentVO);

			}
		}

		paging.setData(decorationPaymentVOs);
	}

	@Override
	public List<DecorationPaymentVO> queryCusDecorationPaymentForContract(DecorationPaymentVO decorationPaymentVO) {

		List<DecorationPaymentPO> decorationPaymentPOs = decorationPaymentDao.queryCusDecorationPaymentForContract(decorationPaymentVO.getOrderId());
		List<DecorationPaymentVO> decorationPaymentVOs = new ArrayList<DecorationPaymentVO>();

		if (decorationPaymentPOs != null && decorationPaymentPOs.size() != 0) {

			for (DecorationPaymentPO decorationPaymentPO : decorationPaymentPOs) {

				decorationPaymentVO = new DecorationPaymentVO();

				decorationPaymentVO.setOrderId(decorationPaymentVO.getOrderId());
				decorationPaymentVO.setReferMoney(decorationPaymentPO.getReferMoney());
				decorationPaymentVO.setPaymentStatus(decorationPaymentPO.getPaymentStatus());
				decorationPaymentVO.setPaymentType(decorationPaymentPO.getPaymentType());

				decorationPaymentVOs.add(decorationPaymentVO);
			}
		}

		return decorationPaymentVOs;
	}

}

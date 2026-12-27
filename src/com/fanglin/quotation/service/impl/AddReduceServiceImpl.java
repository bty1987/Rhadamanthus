/**
 * @File Name		: AddReduceServiceImpl.java
 * @Package   	: com.fanglin.service.impl.constructionSchedule
 * @Version		: 1.0
 * @Date			: 2014-9-22
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.quotation.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.SensitiveDataHelper;
import com.fanglin.core.vo.Filter;
import com.fanglin.customer.service.DecorationService;
import com.fanglin.data.common.dao.ConstructionNodeDao;
import com.fanglin.data.common.vo.ConstructionNodeVO;
import com.fanglin.data.po.ConstructionNodePO;
import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.decoration.vo.DecorationVO;
import com.fanglin.information.po.MessageQueuingPO;
import com.fanglin.payment.dao.DecorationPaymentDao;
import com.fanglin.payment.po.DecorationPaymentPO;
import com.fanglin.payment.service.DecorationPaymentService;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.personel.vo.UserBaseVO;
import com.fanglin.quotation.dao.AddReduceDao;
import com.fanglin.quotation.dao.AddReduceItemDao;
import com.fanglin.quotation.dao.ExtensionItemDao;
import com.fanglin.quotation.dao.NormChangeRecordDao;
import com.fanglin.quotation.dao.NormtionDao;
import com.fanglin.quotation.po.NormtionPO;
import com.fanglin.quotation.dao.NormoodItemDao;
import com.fanglin.quotation.dao.QuotationDao;
import com.fanglin.quotation.dao.QuotationFunctionAreaDao;
import com.fanglin.quotation.dao.QuotationFunctionAreaItemDao;
import com.fanglin.quotation.dao.SelectionItemDao;
import com.fanglin.quotation.po.AddReduceDO;
import com.fanglin.quotation.po.AddReduceItemPO;
import com.fanglin.quotation.po.AddReducePO;
import com.fanglin.quotation.po.ExtensionItemPO;
import com.fanglin.quotation.po.NormChangeRecordPO;
import com.fanglin.quotation.po.NormoodItemPO;
import com.fanglin.quotation.po.QuotationFunctionAreaItemPO;
import com.fanglin.quotation.po.QuotationFunctionAreaPO;
import com.fanglin.quotation.po.QuotationPO;
import com.fanglin.quotation.po.SelectionItemPO;
import com.fanglin.quotation.service.AddReduceService;
import com.fanglin.quotation.service.NormtionService;
import com.fanglin.quotation.vo.AddReduceVO;
import com.fanglin.quotation.vo.NormtionVO;
import com.fanglin.utils.Arith;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.Paging;
import com.fanglin.wechat.service.WeChatAppService;
import com.fanglin.wechat.vo.WeChatPhoneInfoVO;

@Service("addReduceService")
@Transactional(readOnly = true)
public class AddReduceServiceImpl implements AddReduceService {

	@Autowired
	private AddReduceDao addReduceDao;

	@Autowired
	private DecorationPaymentService decorationPaymentService;

	@Autowired
	private AddReduceItemDao addReduceItemDao;

	@Autowired
	private ExtensionItemDao extensionItemDao;

	@Autowired
	private QuotationDao quotationDao;

	@Autowired
	private QuotationFunctionAreaItemDao quotationFunctionAreaItemDao;

	@Autowired
	private QuotationFunctionAreaDao quotationFunctionAreaDao;

	@Autowired
	private DecorationPaymentDao decorationPaymentDao;

	@Autowired
	private DecorationDao decorationDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private SelectionItemDao selectionItemDao;

	@Autowired
	private NormChangeRecordDao normChangeRecordDao;

	@Autowired
	private AddReduceItemServiceImpl addReduceItemService;

	@Autowired
	private NormtionService normtionService;

	@Autowired
	private NormoodItemDao normoodItemDao;

	@Autowired
	private NormtionDao normtionDao;

	@Autowired
	private DecorationService decorationService;

	@Autowired
	private WeChatAppService weChatAppService;

	@Autowired
	private ConstructionNodeDao constructionNodeDao;

	@Override
	public void pageAddReduce(Paging paging, List<Filter> filters, AddReduceVO addReduceVO, List<Short> statuses, Integer company) throws FLException {

		if (addReduceVO != null && addReduceVO.getOrderId() != null) {
			filters.add(new Filter("decoration.orderId", addReduceVO.getOrderId(), "eq"));
		}

		if (addReduceVO != null && addReduceVO.getStatus() != null) {
			filters.add(new Filter(AddReducePO.COLUMN_STATUS_STR, String.valueOf(addReduceVO.getStatus()), "eq"));
		}

		if (addReduceVO != null && addReduceVO.getType() != null) {
			filters.add(new Filter(AddReducePO.COLUMN_TYPE_STR, String.valueOf(addReduceVO.getType()), "eq"));
		}

		if (addReduceVO != null && addReduceVO.getPaytype() != null) {
			filters.add(new Filter(AddReducePO.COLUMN_PAYTYPE_STR, String.valueOf(addReduceVO.getPaytype()), "eq"));
		}

		if (addReduceVO != null && addReduceVO.getAtttype() != null) {
			filters.add(new Filter(AddReducePO.COLUMN_ATTTYPE_STR, String.valueOf(addReduceVO.getAtttype()), "eq"));
		}

		if (statuses != null) {
			filters.add(new Filter("statuses", statuses, "eq", Filter.RANGE_TYPE_SHORT_INT));
		}

		if (filters.size() == 0) return;

		List<AddReduceDO> addReduceDOs = addReduceDao.pageAddReduce(paging, filters, company);
		List<AddReduceVO> addReduceVOs = new ArrayList<AddReduceVO>();

		for (AddReduceDO addReduceDO : addReduceDOs) {

			addReduceVO = new AddReduceVO(new DecorationVO(), new UserBaseVO(), new ConstructionNodeVO());

			addReduceVO.getDecoration().setSupervisor(new UserBaseVO());

			BeanUtil.copyPropertie(addReduceDO, addReduceVO, Arrays.asList("decoration", "creater", "constructionNode"));

			BeanUtil.copyProperties(addReduceDO.getCreater(), addReduceVO.getCreater(), Arrays.asList("duty", "dept", "role"));

			BeanUtil.copyProperties(addReduceDO.getConstructionNode(), addReduceVO.getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

			addReduceDO.getDecoration().ptvcascade(addReduceVO.getDecoration(), true);

			addReduceVOs.add(addReduceVO);
		}

		paging.setData(addReduceVOs);
	}

	@Override
	public void pageAddReduceByOrderId(Paging paging, List<Filter> filters, AddReduceVO addReduceVO) throws FLException {

		filters.add(new Filter(AddReducePO.COLUMN_ORDERID_STR, addReduceVO.getOrderId(), "eq"));

		List<AddReducePO> addReducePOs = addReduceDao.pageAddReduce(paging, filters, addReduceVO.getOrderId());
		List<AddReduceVO> addReduceVOs = handleAddReduce(addReducePOs);

		paging.setData(addReduceVOs);
	}

	@Override
	public List<AddReduceVO> queryAddReduceByOrderId(AddReduceVO addReduceVO) throws FLException {

		List<AddReducePO> addReducePOs = addReduceDao.queryAddReduce(addReduceVO.getOrderId(), null);
		List<AddReduceVO> addReduceVOs = handleAddReduce(addReducePOs);

		return addReduceVOs;
	}

	@Override
	public List<AddReduceVO> queryAddReduceForPayedByOrderId(AddReduceVO addReduceVO) throws FLException {

		List<Short> statuses = Arrays.asList(AddReducePO.STATUS_PAYED_INT, AddReducePO.STATUS_CONFIRMED_INT);

		List<AddReducePO> addReducePOs = addReduceDao.queryAddReduce(addReduceVO.getOrderId(), statuses);
		List<AddReduceVO> addReduceVOs = handleAddReduce(addReducePOs);

		return addReduceVOs;
	}

	@Override
	public AddReduceVO queryAddReduceByArid(AddReduceVO addReduceVO) throws FLException {

		AddReducePO addReducePO = addReduceDao.get(addReduceVO.getArId());

		if (addReducePO == null) {
			throw new FLException(200060, "增减单不存在");
		}

		BeanUtil.copyProperties(addReducePO, addReduceVO, Arrays.asList("creater", "constructionNode"));

		addReduceVO.setAddReduceItems(addReduceItemService.queryAddReduceItemByAddReduceIds(Collections.singletonList(addReducePO.getArId())));

		return addReduceVO;
	}

	@Override
	public List<AddReduceVO> queryAddReduceByDpid(AddReduceVO addReduceVO) throws FLException {

		List<AddReducePO> addReducePOs = addReduceDao.queryAddReduce(addReduceVO.getDpId());
		List<AddReduceVO> addReduceVOs = handleAddReduce(addReducePOs);

		return addReduceVOs;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int sendAddReduce(AddReduceVO addReduceVO, List<AddReduceVO> addReduceVOs, String userId) throws FLException {

		String orderId = addReduceVO.getOrderId();

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(orderId);

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		UserPO sender = userDao.queryUserByUserId(userId);

		System.out.println(String.format("pages/quotation/addReduce/addReduce?orderId=%s&arids=%s", orderId, addReduceVO.getContent()));

		decorationService.sendMessage(orderId, "装修单", "请您及时查收点确认增减项, 如未付款请付款. ", String.format("pages/quotation/addReduce/addReduce?orderId=%s&arids=%s", orderId, addReduceVO.getContent()), sender);

		for (AddReduceVO addReduce : addReduceVOs) {

			AddReducePO addReducePO = addReduceDao.get(addReduce.getArId());

			addReducePO.setSendTime(DateUtil.getDateToTimestamp(new Date()));

			addReduceDao.update(addReducePO);

			// 变更记录: 增减项制作发送
			normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_ADDREDUCE_MAKE_INT, NormChangeRecordPO.CHANGETYPE_UPDATE_INT, userId).orderId(orderId).refId(addReducePO.getArId()).after("状态: 已发送(客户确认请求)").comment(String.format("明细: %s", addReducePO.getContent())));
		}

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addAddReduce(AddReduceVO addReduceVO, String userId) throws FLException {

		AddReducePO addReducePO = new AddReducePO();

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(addReduceVO.getOrderId());

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		if (addReduceVO.getType() == AddReducePO.TYPE_REDUCE_INT && Arrays.asList(DecorationPO.STATUS_FINAL_INT).contains(decorationPO.getStatus())) {
			throw new FLException(140004, "装修单状态不可操作");
		}

		ConstructionNodePO constructionNodePO = constructionNodeDao.get(decorationPO.getProjectStatus());

		BeanUtil.copyProperties(addReduceVO, addReducePO, Arrays.asList("arId", "creater", "constructionNode"));

		addReducePO.setSchedule(decorationPO.getStatus());
		addReducePO.setConstructionNode(constructionNodePO);

		addReducePO.setCreater(userDao.queryUserByUserId(userId));
		addReducePO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
		addReducePO.setStatus(AddReducePO.STATUS_UNSUBMIT_INT);

		addReducePO.setTotal(0);
		addReducePO.setManageRate(0);
		addReducePO.setManagePrice(0);
		addReducePO.setTaxRate(0);
		addReducePO.setTaxPrice(0);
		addReducePO.setUndisPrice(0);
		addReducePO.setDisPrice(0);
		addReducePO.setUncalPrice(0);
		addReducePO.setCalPrice(0);
		addReducePO.setConsPrice(0);
		addReducePO.setComsPrice(0);

		addReducePO.setIsSalary(AddReducePO.ISSALARY_NONE_INT);

		addReducePO.setAccountDiscount(addReducePO.getDiscount());
		addReducePO.setAccountManageDiscount(addReducePO.getManageDiscount());
		addReducePO.setAccountTaxDiscount(addReducePO.getTaxDiscount());

		if (decorationPO.getType() == DecorationPO.TYPE_HOLONOMY_INT) {
			addReducePO.setDiscount(decorationPO.getDiscount());
		}

		addReduceDao.save(addReducePO);

		addReduceVO.setArId(addReducePO.getArId());

		// 变更记录: 增减项制作
		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_ADDREDUCE_MAKE_INT, NormChangeRecordPO.CHANGETYPE_ADD_INT, userId).orderId(addReducePO.getOrderId()).refId(addReducePO.getArId()).refNo(addReducePO.getOrderId()).after(String.format("类型: %s, 状态: 未提交", addReducePO.getType() == AddReducePO.TYPE_ADD_INT ? "增项" : (addReducePO.getType() == AddReducePO.TYPE_REDUCE_INT ? "减项" : "漏量"))));

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateAddReduce(AddReduceVO addReduceVO) throws FLException {

		AddReducePO addReducePO = addReduceDao.get(addReduceVO.getArId());

		if (addReducePO == null) {
			throw new FLException(200060, "增减单不存在");
		}

		if (addReducePO.getIsSalary() == AddReducePO.ISSALARY_MARKED_INT) {
			throw new FLException(200064, "增减单已开工费,不可操作");
		}

		addReducePO.setUndisPrice(addReduceVO.getUndisPrice());
		addReducePO.setDisPrice(addReduceVO.getDisPrice());
		addReducePO.setUncalPrice(addReduceVO.getUncalPrice());
		addReducePO.setCalPrice(addReduceVO.getCalPrice());
		addReducePO.setConsPrice(addReduceVO.getConsPrice());
		addReducePO.setComsPrice(addReduceVO.getComsPrice());

		addReduceDao.update(addReducePO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateAddReduceForAdvance(AddReduceVO addReduceVO) throws FLException {

		AddReducePO addReducePO = addReduceDao.get(addReduceVO.getArId());

		if (addReducePO == null) {
			throw new FLException(200060, "增减单不存在");
		}

		if (addReducePO.getStatus() != AddReducePO.STATUS_UNSUBMIT_INT) {
			throw new FLException(200061, "增减单状态不可操作");
		}

		if (addReducePO.getIsSalary() == AddReducePO.ISSALARY_MARKED_INT) {
			throw new FLException(200064, "增减单已开工费,不可操作");
		}

		addReducePO.setDiscount(addReduceVO.getDiscount());
		addReducePO.setManagePrice(addReduceVO.getManagePrice());
		addReducePO.setManageRate(addReduceVO.getManageRate());
		addReducePO.setManageDiscount(addReduceVO.getManageDiscount());
		addReducePO.setTaxPrice(addReduceVO.getTaxPrice());
		addReducePO.setTaxRate(addReduceVO.getTaxRate());
		addReducePO.setTaxDiscount(addReduceVO.getTaxDiscount());
		addReducePO.setUndisPrice(addReduceVO.getUndisPrice());
		addReducePO.setDisPrice(addReduceVO.getDisPrice());
		addReducePO.setUncalPrice(addReduceVO.getUncalPrice());
		addReducePO.setCalPrice(addReduceVO.getCalPrice());
		addReducePO.setConsPrice(addReduceVO.getConsPrice());
		addReducePO.setComsPrice(addReduceVO.getComsPrice());
		addReducePO.setTotal(addReduceVO.getTotal());

		addReducePO.setAccountDiscount(addReduceVO.getDiscount());
		addReducePO.setAccountManageDiscount(addReduceVO.getManageDiscount());
		addReducePO.setAccountTaxDiscount(addReduceVO.getTaxDiscount());

		addReduceDao.update(addReducePO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateAddReduceForAccount(AddReduceVO addReduceVO) throws FLException {

		AddReducePO addReducePO = addReduceDao.get(addReduceVO.getArId());

		if (addReducePO == null) {
			throw new FLException(200060, "增减单不存在");
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(addReducePO.getOrderId());

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		if (Arrays.asList(DecorationPO.STATUS_WASTE_INT, DecorationPO.STATUS_TERMINATION_INT, DecorationPO.STATUS_FINAL_INT, DecorationPO.STATUS_COMPLETED_INT).contains(decorationPO.getStatus())) {
			throw new FLException(140004, "装修单状态不可操作");
		}

		addReducePO.setAccountDiscount(addReduceVO.getAccountDiscount());
		addReducePO.setAccountManageDiscount(addReduceVO.getAccountManageDiscount());
		addReducePO.setAccountTaxDiscount(addReduceVO.getAccountTaxDiscount());

		addReduceDao.update(addReducePO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int openAddReduceForSalary(AddReduceVO addReduceVO, String userId) throws FLException {

		AddReducePO addReducePO = addReduceDao.get(addReduceVO.getArId());

		if (addReducePO == null) {
			throw new FLException(200060, "增减单不存在");
		}

		addReducePO.setIsSalary(AddReducePO.ISSALARY_MARKED_INT);

		addReduceDao.update(addReducePO);

		// 开工费即补生成工费/工时定额(未付款先开工费的场景: 工费准入经 isSalary=1 放开), 否则工人工资添加
		// 增加项工费(twotype=ADDITME)时额度基准(nodeSalary=normriceItem 汇总)不含增项份额, 必撞 280014;
		// 节点参数传 null=生成全部施工节点: addreduce.schedule 存的是装修单状态, 不是施工节点序号(constructionnode.sort), 不可用于节点过滤
		QuotationPO openQuotationPO = quotationDao.queryQuotationForDefaultByOrderId(addReducePO.getOrderId());

		if (openQuotationPO != null) {
			normtionService.makeNormtion(new NormtionVO(addReducePO.getOrderId(), openQuotationPO.getQid()), new AddReduceVO(addReducePO.getArId()), null, userId);
		}

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int rejectAddReduceForSalary(AddReduceVO addReduceVO) throws FLException {

		AddReducePO addReducePO = addReduceDao.get(addReduceVO.getArId());

		if (addReducePO == null) {
			throw new FLException(200060, "增减单不存在");
		}

		if (addReducePO.getIsSalary() != AddReducePO.ISSALARY_MARKED_INT) {
			throw new FLException(200065, "增减单未开工费,不可驳回");
		}

		addReducePO.setIsSalary(AddReducePO.ISSALARY_NONE_INT);

		addReduceDao.update(addReducePO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int submitAddReduce(AddReduceVO addReduceVO, List<AddReduceVO> addReduceVOs, String userId) throws FLException {

		String orderId = addReduceVO.getOrderId();

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(orderId);

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		List<AddReducePO> addReducePOs = new ArrayList<AddReducePO>();

		long total = 0l;

		for (AddReduceVO addReduce : addReduceVOs) {

			AddReducePO addReducePO = addReduceDao.get(addReduce.getArId());

			if (addReducePO == null) {
				throw new FLException(200060, "增减单不存在");
			}

			if (addReducePO.getStatus() != AddReducePO.STATUS_UNSUBMIT_INT) {
				throw new FLException(200061, "增减单状态不可操作");
			}

			if (addReducePO.getPaytype() != AddReducePO.PAYTYPE_PAY_INT) {
				throw new FLException(200062, "增减单类型不可操作");
			}

			if (addReducePO.getDpId() != 0) {
				throw new FLException(150095, "款项已存在");
			}

			if (!addReducePO.getOrderId().equals(orderId)) {
				throw new FLException(200061, "增减单状态不可操作");
			}

			total = addReducePO.getType() == AddReducePO.TYPE_ADD_INT ? Arith.add(total, addReducePO.getTotal()) : Arith.sub(total, addReducePO.getTotal());

			addReducePOs.add(addReducePO);
		}

		DecorationPaymentPO decorationPaymentPO = new DecorationPaymentPO();

		if (total < 0) {
			decorationPaymentPO.setReferMoney(Arith.mul(Arith.div(total, 1000000), -1000000));

			decorationPaymentPO.setOneType(DecorationPaymentPO.ONETYPE_REFUND_INT);
			decorationPaymentPO.setTwoType(DecorationPaymentPO.TWOTYPE_ADD_REDUCE_INT);

			decorationPaymentPO.setPaymentType(DecorationPaymentPO.PAYMENTTYPE_REDUCE_STR);
		} else {
			decorationPaymentPO.setReferMoney(Arith.mul(Arith.div(total, 1000000), 1000000));

			decorationPaymentPO.setOneType(DecorationPaymentPO.ONETYPE_ADD_INT);
			decorationPaymentPO.setTwoType(DecorationPaymentPO.TWOTYPE_ADD_REDUCE_INT);

			decorationPaymentPO.setPaymentType(DecorationPaymentPO.PAYMENTTYPE_ADD_STR);
		}

		decorationPaymentPO.setDecoration(decorationPO);

		decorationPaymentPO.setCreater(userDao.queryUserByUserId(userId));
		decorationPaymentPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));

		decorationPaymentPO.setPaymentStatus(DecorationPaymentPO.PAYMENTSTATUS_UNPAY_INT);
		decorationPaymentPO.setCompany(decorationPO.getCompany());

		decorationPaymentDao.save(decorationPaymentPO);

		// 提交即生成材料定额(工费/工时等付款或开工费后再生成, 深度由 makeNormtion(arId) 内部准入自查); 无默认报价不触发
		QuotationPO submitQuotationPO = quotationDao.queryQuotationForDefaultByOrderId(decorationPO.getOrderId());

		for (AddReducePO addReducePO : addReducePOs) {

			addReducePO.setStatus(AddReducePO.STATUS_SUBMIT_INT);
			addReducePO.setDpId(decorationPaymentPO.getDpid());

			addReduceDao.update(addReducePO);

			if (submitQuotationPO != null) {
				normtionService.makeNormtion(new NormtionVO(addReducePO.getOrderId(), submitQuotationPO.getQid()), new AddReduceVO(addReducePO.getArId()), null, userId);
			}
		}

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int cancelAddReduce(AddReduceVO addReduceVO, String userId) throws FLException {

		DecorationPaymentPO decorationPaymentPO = decorationPaymentDao.get(addReduceVO.getDpId());

		if (decorationPaymentPO == null) {
			throw new FLException(150003, "款项不存在");
		}

		if (decorationPaymentPO.getPaymentStatus() != DecorationPaymentPO.PAYMENTSTATUS_UNPAY_INT) {
			throw new FLException(150019, "款项不能撤销");
		}

		List<AddReducePO> addReducePOs = addReduceDao.queryAddReduce(addReduceVO.getDpId());

		for (AddReducePO addReducePO : addReducePOs) {

			if (addReducePO == null) {
				throw new FLException(200060, "增减单不存在");
			}

			if (addReducePO.getStatus() != AddReducePO.STATUS_SUBMIT_INT) {
				throw new FLException(200061, "增减单状态不可操作");
			}

			if (decorationPaymentDao.get(addReducePO.getDpId()) == null) {
				throw new FLException(150003, "款项不存在");
			}

			addReducePO.setStatus(AddReducePO.STATUS_UNSUBMIT_INT);
			addReducePO.setDpId(0);

			addReduceDao.update(addReducePO);
		}

		// 款项事件: 撤回增减单连带删除未付款增减款(删除前入队)
		decorationPaymentService.queueDecorationPaymentEvent(decorationPaymentPO, "cancelAddReduce", MessageQueuingPO.EVENT_PAYMENT_CANCELLED_STR, userId);

		decorationPaymentDao.delete(decorationPaymentPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int unpayAddReduce(AddReduceVO addReduceVO, String userId) throws FLException {

		long arId = addReduceVO.getArId();

		AddReducePO addReducePO = addReduceDao.get(arId);

		if (addReducePO == null) {
			throw new FLException(200060, "增减单不存在");
		}

		if (addReducePO.getStatus() != AddReducePO.STATUS_UNSUBMIT_INT) {
			throw new FLException(200061, "增减单状态不可操作");
		}

		if (AddReducePO.PAYTYPE_PAY_INT != addReducePO.getPaytype()) {
			throw new FLException(200062, "增减单类型不可操作");
		}

		DecorationPaymentPO decorationPaymentPO = decorationPaymentDao.get(addReducePO.getDpId());

		if (decorationPaymentPO != null && decorationPaymentPO.getPaymentStatus() != DecorationPaymentPO.PAYMENTSTATUS_UNPAY_INT) {
			throw new FLException(200061, "增减单状态不可操作");
		}

		QuotationPO quotationPO = quotationDao.queryQuotationForDefaultByOrderId(addReducePO.getOrderId());

		if (quotationPO == null) {
			throw new FLException(200003, "报价不存在");
		}

		// 款项事件: 改为下拨/特批/不退时连带删除未付款增减款(删除前入队)
		if (decorationPaymentPO != null) {
			decorationPaymentService.queueDecorationPaymentEvent(decorationPaymentPO, "unpayAddReduce", MessageQueuingPO.EVENT_PAYMENT_CANCELLED_STR, userId);
		}

		decorationPaymentDao.deleteById(addReducePO.getDpId());

		addReducePO.setPaytype(addReduceVO.getPaytype());

		addReduceDao.update(addReducePO);

		normtionService.makeNormtion(new NormtionVO(addReducePO.getOrderId(), quotationPO.getQid()), new AddReduceVO(addReducePO.getArId()), null, userId);

		// 1: 下拨(增项) , 2: 特批(增项) , 3: 不退(减项)

		if (addReduceVO.getPaytype() == AddReducePO.PAYTYPE_COM_INT) {
			selectionItemDao.updateSelectionItem(addReducePO.getArId(), SelectionItemPO.TYPE_ADDITEM_SHORT, SelectionItemPO.TYPE_ADDITEM_DOWN_SHORT);
		}

		if (addReduceVO.getPaytype() == AddReducePO.PAYTYPE_ARO_INT) {
			selectionItemDao.updateSelectionItem(addReducePO.getArId(), SelectionItemPO.TYPE_ADDITEM_SHORT, SelectionItemPO.TYPE_ADDITEM_ADVANCE_SHORT);
		}

		if (addReduceVO.getPaytype() == AddReducePO.PAYTYPE_REF_INT) {
			selectionItemDao.updateSelectionItem(addReducePO.getArId(), SelectionItemPO.TYPE_MINUSITEM_SHORT, SelectionItemPO.TYPE_MINUSITEM_UNREF_SHORT);
		}

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int affirmAddReduce(DecorationVO decorationVO, List<AddReduceVO> addReduceVOs, String securityCode, String verifyCode, String phoneCode, String company) throws FLException {

		if (securityCode != null && verifyCode != null && !FormatUtil.checkVode(verifyCode, securityCode)) {
			throw new FLException(330012, "验证失败,请重新验证");
		}

		String orderId = decorationVO.getOrderId();

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(orderId);

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		if (decorationVO.getCustomer() == null) {
			throw new FLException(130002, "客户不存在");
		}

		WeChatPhoneInfoVO weChatPhoneInfoVO = null;

		if (phoneCode != null) {
			weChatPhoneInfoVO = weChatAppService.queryPhoneInfo(phoneCode, company);
		}

		if (weChatPhoneInfoVO != null && weChatPhoneInfoVO.getPhoneNumber() != null) {
			decorationVO.getCustomer().setPhone(weChatPhoneInfoVO.getPhoneNumber());
		}

		if (decorationVO.getCustomer().getPhone() != null && !SensitiveDataHelper.phoneEquals(decorationVO.getCustomer().getPhone(), decorationPO.getCustomer().getPhone())) {
			throw new FLException(130115, "客户电话不匹配");
		}

		com.fanglin.customer.vo.DecorationVO cecorationVO = new com.fanglin.customer.vo.DecorationVO();

		cecorationVO.setOrderId(orderId);
		cecorationVO.setUnionId(decorationVO.getCustomer().getNo());

		if (decorationVO.getCustomer().getNo() != null && decorationService.queryDecoration(cecorationVO).getOrderId() == null) {
			throw new FLException(330017, "装修单未绑定");
		}

		for (AddReduceVO addReduce : addReduceVOs) {

			AddReducePO addReducePO = addReduceDao.get(addReduce.getArId());

			if (addReducePO == null) continue;

			addReducePO.setIsAffirm(AddReducePO.ISAFFIRM_CONFIRMED_INT);
			addReducePO.setAffirmTime(DateUtil.getDateToTimestamp(new Date()));

			addReduceDao.update(addReducePO);
		}

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int confirmAddReduce(AddReduceVO addReduceVO) throws FLException {

		List<Short> status = Arrays.asList(AddReducePO.STATUS_PAYED_INT, AddReducePO.STATUS_CONFIRMED_INT);

		long arId = addReduceVO.getArId();

		AddReducePO addReducePO = addReduceDao.get(arId);

		if (addReducePO == null) {
			throw new FLException(200060, "增减单不存在");
		}

		if (status.contains(addReducePO.getStatus())) {
			throw new FLException(200061, "增减单状态不可操作");
		}

		if (AddReducePO.PAYTYPE_PAY_INT == addReducePO.getPaytype()) {
			throw new FLException(200062, "增减单类型不可操作");
		}

		addReducePO.setStatus(AddReducePO.STATUS_CONFIRMED_INT);

		addReducePO.setConfirmTime(DateUtil.getDateToTimestamp(new Date()));

		addReduceDao.update(addReducePO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteAddReduceByArId(AddReduceVO addReduceVO, String userId) throws FLException {

		long arId = addReduceVO.getArId();

		AddReducePO addReducePO = addReduceDao.get(arId);

		if (addReducePO == null) {
			throw new FLException(200060, "增减单不存在");
		}

		if (addReducePO.getStatus() != AddReducePO.STATUS_UNSUBMIT_INT) {
			throw new FLException(200061, "增减单状态不可操作");
		}

		if (addReducePO.getIsSalary() == AddReducePO.ISSALARY_MARKED_INT) {
			throw new FLException(200064, "增减单已开工费,不可操作");
		}

		if (selectionItemDao.countSelectionItem(addReducePO.getOrderId(), addReducePO.getArId()) > 0) {
			throw new FLException(200037, "存在关联选材项");
		}

		DecorationPaymentPO decorationPaymentPO = decorationPaymentDao.get(addReducePO.getDpId());

		if (decorationPaymentPO != null && decorationPaymentPO.getPaymentStatus() != DecorationPaymentPO.PAYMENTSTATUS_UNPAY_INT) {
			throw new FLException(150019, "款项不能撤销");
		}

		QuotationPO quotationPO = quotationDao.queryQuotationForDefaultByOrderId(addReducePO.getOrderId());

		if (quotationPO == null) {
			throw new FLException(200003, "报价不存在");
		}

		List<AddReduceItemPO> addReduceItemPOs = addReduceItemDao.queryAddReduceItem(arId);

		for (AddReduceItemPO addReduceItemPO : addReduceItemPOs) {

			if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_QUOTATION_ITEM_INT) {

				QuotationFunctionAreaPO quotationFunctionAreaPO = quotationFunctionAreaDao.get(addReduceItemPO.getQuotationFunctionArea().getQfaId());
				QuotationFunctionAreaItemPO quotationFunctionAreaItemPO = quotationFunctionAreaItemDao.queryQuotationFunctionAreaItemByQfaiId(QuotationFunctionAreaItemPO.factoryToClazz(quotationFunctionAreaPO.getQfaId(), quotationFunctionAreaPO.getIndex()), addReduceItemPO.getQuoteItemId());

				if (quotationFunctionAreaItemPO == null) {
					throw new FLException(200013, "报价项不存在");
				}

				int quotationFunctionAreaItemNum = quotationFunctionAreaItemPO.getNum();
				int addReduceItemNum = addReduceItemPO.getNum();

				quotationFunctionAreaItemPO.setNum(Arith.add(quotationFunctionAreaItemNum, addReduceItemNum));
				quotationFunctionAreaItemDao.update(quotationFunctionAreaItemPO);
			} else if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_ADD_ITEM_INT) {

				AddReduceItemPO _addReduceItemPO = addReduceItemDao.get(addReduceItemPO.getQuoteItemId());

				if (_addReduceItemPO == null) {
					throw new FLException(140036, "增减项目不存在");
				}

				int _addReduceItemNum = _addReduceItemPO.getNum();
				int addReduceItemNum = addReduceItemPO.getNum();

				_addReduceItemPO.setNum(Arith.add(_addReduceItemNum, addReduceItemNum));
				addReduceItemDao.update(_addReduceItemPO);
			} else if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_EXTENSION_ITEM_INT) {

				ExtensionItemPO extensionItemPO = extensionItemDao.get(addReduceItemPO.getQuoteItemId());

				if (extensionItemPO == null) {
					throw new FLException(200027, "扩展项不存在");
				}

				int _extensionItemNum = extensionItemPO.getNum();
				int addReduceItemNum = addReduceItemPO.getNum();

				extensionItemPO.setNum(Arith.add(_extensionItemNum, addReduceItemNum));
				addReduceItemDao.update(extensionItemPO);
			}

			addReduceItemDao.delete(addReduceItemPO);
		}

		if (decorationPaymentPO != null) {

			// 款项事件: 删除增减单连带删除未付款增减款(删除前入队)
			decorationPaymentService.queueDecorationPaymentEvent(decorationPaymentPO, "deleteAddReduceByArId", MessageQueuingPO.EVENT_PAYMENT_CANCELLED_STR, userId);

			decorationPaymentDao.delete(decorationPaymentPO);
		}

		normoodItemDao.deleteNormoodItem(resolveIndex(quotationPO), quotationPO.getQid(), arId, NormoodItemPO.TYPE_ADDCUT_INT);

		addReduceDao.delete(addReducePO);

		// 变更记录: 增减单删除(含连带影响: 回滚报价项数量+删款项+删下定材)
		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_ADDREDUCE_DELETE_INT, NormChangeRecordPO.CHANGETYPE_DELETE_INT, userId).orderId(addReducePO.getOrderId()).qid(quotationPO.getQid()).refId(arId).before(String.format("类型: %s, 明细: %d行, 金额: %d", addReducePO.getType() == AddReducePO.TYPE_ADD_INT ? "增项" : (addReducePO.getType() == AddReducePO.TYPE_REDUCE_INT ? "减项" : "漏量"), addReduceItemPOs.size(), addReducePO.getTotal())).comment("连带: 回滚报价项数量+删款项+删下定材(TYPE_ADDCUT)"));

		return 0;
	}

	private List<AddReduceVO> handleAddReduce(List<AddReducePO> addReducePOs) throws FLException {

		List<AddReduceVO> addReduceVOs = new ArrayList<AddReduceVO>();

		for (AddReducePO addReducePO : addReducePOs) {

			AddReduceVO addReduceVO = new AddReduceVO();

			BeanUtil.copyProperties(addReducePO, addReduceVO, Arrays.asList("creater", "constructionNode"));

			addReduceVO.setAddReduceItems(addReduceItemService.queryAddReduceItemByAddReduceIds(Collections.singletonList(addReducePO.getArId())));

			addReduceVOs.add(addReduceVO);
		}

		return addReduceVOs;
	}


	/**
	 * 分表路由解析: 装修单 → normtion.index。normtion 不存在按 0(原表)处理。
	 */
	private int resolveIndex(QuotationPO quotationPO) {

		NormtionPO normtionPO = normtionDao.queryNormtion(quotationPO.getOrderId(), quotationPO.getQid());

		return normtionPO == null ? 0 : normtionPO.getIndex();
	}
}

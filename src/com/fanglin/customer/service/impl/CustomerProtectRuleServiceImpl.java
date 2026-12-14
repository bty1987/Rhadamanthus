package com.fanglin.customer.service.impl;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.approval.service.ApprovalDecorationBelongService;
import com.fanglin.communion.dao.CustomerDao;
import com.fanglin.communion.dao.CustomerPhoneDao;
import com.fanglin.communion.dao.DutyDao;
import com.fanglin.communion.po.CustomerPO;
import com.fanglin.communion.po.CustomerPhonePO;
import com.fanglin.communion.po.DutyPO;
import com.fanglin.communion.vo.DepartmentVO;
import com.fanglin.communion.vo.DutyVO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.SensitiveDataHelper;
import com.fanglin.core.vo.Filter;
import com.fanglin.customer.dao.CustomerProtectRuleDao;
import com.fanglin.customer.po.CustomerProtectRulePO;
import com.fanglin.customer.service.CustomerProtectRuleService;
import com.fanglin.customer.vo.CustomerProtectRuleVO;
import com.fanglin.data.common.dao.DecorationMeasureRuleDao;
import com.fanglin.data.po.DecorationMeasureRuleItemPO;
import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.po.DecorationBelongPO;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.decoration.service.impl.DecorationBelongServiceImpl;
import com.fanglin.payment.dao.DecorationPaymentDao;
import com.fanglin.payment.dao.PaymentDao;
import com.fanglin.payment.po.DecorationPaymentPO;
import com.fanglin.payment.po.PaymentPO;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.personel.vo.UserVO;
import com.fanglin.system.vo.RoleVO;
import com.fanglin.utils.Arith;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.Paging;

@Service("customerProtectRuleService")
@Transactional(readOnly = true)
public class CustomerProtectRuleServiceImpl implements CustomerProtectRuleService {

	@Autowired
	private CustomerProtectRuleDao customerProtectRuleDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private DutyDao dutyDao;

	@Autowired
	private DecorationMeasureRuleDao decorationMeasureRuleDao;

	@Autowired
	private DecorationDao decorationDao;

	@Autowired
	private CustomerDao customerDao;

	@Autowired
	private CustomerPhoneDao customerPhoneDao;

	@Autowired
	private PaymentDao paymentDao;

	@Autowired
	private DecorationPaymentDao decorationPaymentDao;

	@Autowired
	private ApprovalDecorationBelongService approvalDecorationBelongService;

	@Autowired
	private DecorationBelongServiceImpl decorationBelongService;

	@Override
	public void pageCustomerProtectRule(Paging paging, List<Filter> filters, int company) {

		List<CustomerProtectRulePO> customerProtectRulePOs = customerProtectRuleDao.pageCustomerProtectRule(paging, filters, company);
		List<CustomerProtectRuleVO> customerProtectRuleVOs = new ArrayList<CustomerProtectRuleVO>();

		for (CustomerProtectRulePO customerProtectRulePO : customerProtectRulePOs) {

			CustomerProtectRuleVO customerProtectRuleVO = new CustomerProtectRuleVO(new UserVO(new RoleVO(), new DepartmentVO(), new DutyVO()));

			customerProtectRuleVOs.add(customerProtectRulePO.ptv(customerProtectRuleVO));
		}

		paging.setData(customerProtectRuleVOs);
	}

	@Override
	public List<CustomerProtectRuleVO> queryCustomerProtectRule(CustomerProtectRuleVO customerProtectRule) {

		List<CustomerProtectRulePO> customerProtectRulePOs = customerProtectRuleDao.queryCustomerProtectRule(customerProtectRule.getType(), customerProtectRule.getUppval(), customerProtectRule.getLowval(), customerProtectRule.getDays());
		List<CustomerProtectRuleVO> customerProtectRuleVOs = new ArrayList<CustomerProtectRuleVO>();

		for (CustomerProtectRulePO customerProtectRulePO : customerProtectRulePOs) {

			CustomerProtectRuleVO customerProtectRuleVO = new CustomerProtectRuleVO(new UserVO(new RoleVO(), new DepartmentVO(), new DutyVO()));

			customerProtectRuleVOs.add(customerProtectRulePO.ptv(customerProtectRuleVO));
		}

		return customerProtectRuleVOs;
	}

	@Override
	public CustomerProtectRuleVO checkCustomerProtectRule(CustomerProtectRuleVO customerProtectRuleVO, String userId, int company) throws FLException {

		if (customerProtectRuleVO.getOrderId() == null) return customerProtectRuleVO;

		List<Integer> companys = new ArrayList<Integer>(Arrays.asList(company));

		List<DecorationMeasureRuleItemPO> measures = decorationMeasureRuleDao.queryDecorationMeasureRule(company);

		for (DecorationMeasureRuleItemPO measure : measures) {
			companys.add(measure.getCompany());
		}

		// 保护匹配口径同撞单: 楼盘楼号独立判断 或 电话前三后四×公司
		DecorationPO decorationPO = queryOverDecoration(customerProtectRuleVO.getCid(), customerProtectRuleVO.getHid(), companys);

		if (decorationPO == null) return customerProtectRuleVO;

		// 检查装修单状态（与 protect 方法一致）
		if (Arrays.asList(DecorationPO.STATUS_PROSIGN_INT, DecorationPO.STATUS_SIGNED_INT, DecorationPO.STATUS_RESIGNED_INT, DecorationPO.STATUS_COMPLETED_INT).contains(decorationPO.getStatus())) {
			return new CustomerProtectRuleVO();
		}

		// 终态/已决算的装修单不需要保护
		if (Arrays.asList(DecorationPO.STATUS_WASTE_INT, DecorationPO.STATUS_TERMINATION_INT, DecorationPO.STATUS_FINAL_INT).contains(decorationPO.getStatus()) || DecorationPO.BALANCESTATUS_CONDUCT_INT == decorationPO.getBalanceStatus()) {
			return new CustomerProtectRuleVO();
		}

		// 当前用户已是装修单归属人（业务员/设计师），无需保护检查
		if (decorationPO.getSalesman() != null && userId.equals(decorationPO.getSalesman().getUserId())) {
			return customerProtectRuleVO;
		}
		if (decorationPO.getDesigner() != null && userId.equals(decorationPO.getDesigner().getUserId())) {
			return customerProtectRuleVO;
		}

		customerProtectRuleVO.setOrderId(decorationPO.getOrderId());

		// 标准VO，用于存储当前最大保护天数的规则
		CustomerProtectRuleVO maxRuleVO = new CustomerProtectRuleVO();
		int maxRemainingDays = 0;

		Timestamp now = DateUtil.getDateToTimestamp(new Date());

		// 1. 面积规则检查
		CustomerProtectRulePO areaRule = customerProtectRuleDao.queryCustomerProtectRule(CustomerProtectRulePO.TYPE_AREA_INT, decorationPO.getHouse().getInnerArea());
		if (areaRule != null && decorationPO.getMeasureTime() != null) {
			long daysPassed = DateUtil.diffDay(decorationPO.getMeasureTime(), now);
			int protectDays = Arith.div(areaRule.getDays(), 10000000);
			if (daysPassed < protectDays) {
				int remaining = (int) (protectDays - daysPassed);
				if (remaining > maxRemainingDays) {
					maxRemainingDays = remaining;
					maxRuleVO = areaRule.ptv(new CustomerProtectRuleVO());
				}
			}
		}

		// 2. 预付款规则检查
		int advanceAmount = paymentDao.amountPayment(decorationPO.getOrderId(), PaymentPO.PAYMENT_PAYMENTTYPE_BALANCE_INT, decorationPO.getDepositTime());
		CustomerProtectRulePO advanceRule = customerProtectRuleDao.queryCustomerProtectRule(CustomerProtectRulePO.TYPE_PAYMENT_ADVANCE_INT, advanceAmount);
		if (advanceRule != null && decorationPO.getDepositTime() != null) {
			long daysPassed = DateUtil.diffDay(decorationPO.getDepositTime(), now);
			int protectDays = Arith.div(advanceRule.getDays(), 1000000);
			if (daysPassed < protectDays) {
				int remaining = (int) (protectDays - daysPassed);
				if (remaining > maxRemainingDays) {
					maxRemainingDays = remaining;
					maxRuleVO = advanceRule.ptv(new CustomerProtectRuleVO());
				}
			}
		}

		// 3. 设计费规则检查
		DecorationPaymentPO decorationPaymentPO = decorationPaymentDao.queryDecorationPayment(decorationPO.getOrderId(), DecorationPaymentPO.PAYMENTTYPE_DESIGN_STR);
		int designAmount = (int) (decorationPaymentPO != null ? decorationPaymentPO.getReferMoney() : 0);
		CustomerProtectRulePO designRule = customerProtectRuleDao.queryCustomerProtectRule(CustomerProtectRulePO.TYPE_PAYMENT_DESIGN_INT, designAmount);
		if (designRule != null && decorationPO.getDepositTime() != null) {
			long daysPassed = DateUtil.diffDay(decorationPO.getDepositTime(), now);
			int protectDays = Arith.div(designRule.getDays(), 1000000);
			if (daysPassed < protectDays) {
				int remaining = (int) (protectDays - daysPassed);
				if (remaining > maxRemainingDays) {
					maxRemainingDays = remaining;
					maxRuleVO = designRule.ptv(new CustomerProtectRuleVO());
				}
			}
		}

		// 4. 定金规则检查（预付款+设计费）
		int depositAmount = advanceAmount + designAmount;
		CustomerProtectRulePO depositRule = customerProtectRuleDao.queryCustomerProtectRule(CustomerProtectRulePO.TYPE_DEPOSIT_INT, depositAmount);
		if (depositRule != null && decorationPO.getDepositTime() != null) {
			long daysPassed = DateUtil.diffDay(decorationPO.getDepositTime(), now);
			int protectDays = Arith.div(depositRule.getDays(), 1000000);
			if (daysPassed < protectDays) {
				int remaining = (int) (protectDays - daysPassed);
				if (remaining > maxRemainingDays) {
					maxRemainingDays = remaining;
					maxRuleVO = depositRule.ptv(new CustomerProtectRuleVO());
				}
			}
		}

		// 5. 岗位规则检查（合尺逻辑）
		if (customerProtectRuleVO.getDuty() != null && customerProtectRuleVO.getDuty().getDid() != null) {
			// 按传入的新业务员岗位ID查询规则
			CustomerProtectRulePO dutyRule = customerProtectRuleDao.queryCustomerProtectRule(customerProtectRuleVO.getDuty().getDid(), company);

			// 检查装修单的业务员岗位是否等于传入的岗位（同岗位）
			if (decorationPO.getSalesman() != null && decorationPO.getSalesman().getDuty() != null && decorationPO.getSalesman().getDuty().getDid() == customerProtectRuleVO.getDuty().getDid()) {
				// 同岗位：直接合尺，返回带 orderId + mergeFlag 的 VO（无 cprid，前端走直接合尺分支）
				customerProtectRuleVO.setMergeFlag((short) 1);
				return customerProtectRuleVO;
			}

			// 异岗位 + 无规则：不需要岗位保护，跳过
			if (dutyRule == null) {
				// 不return，前面4个规则可能已有匹配结果，交给最后的最大天数判断
			} else {
				// 异岗位：有规则，检查保护期
				long daysPassed = DateUtil.diffDay(decorationPO.getCreateTime(), now);
				int protectDays = dutyRule.getDays();
				if (daysPassed < protectDays) {
					// 保护期内：审批后合尺
					int remaining = (int) (protectDays - daysPassed);
					if (remaining > maxRemainingDays) {
						maxRemainingDays = remaining;
						maxRuleVO = dutyRule.ptv(new CustomerProtectRuleVO());
						maxRuleVO.setMergeFlag((short) 1);
					}
				} else {
					// 过保护期：前端走待确认合尺
					customerProtectRuleVO.setMergeFlag((short) 2);
				}
			}
		}

		// 如果有匹配的规则，返回最大天数的规则
		if (maxRemainingDays > 0) {
			return maxRuleVO;
		}

		return customerProtectRuleVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void addCustomerProtectRule(CustomerProtectRuleVO customerProtectRuleVO, String userId, int company) throws FLException {

		List<CustomerProtectRulePO> customerProtectRulePOs = customerProtectRuleDao.queryCustomerProtectRule(customerProtectRuleVO.getType(), customerProtectRuleVO.getUppval(), customerProtectRuleVO.getLowval());

		if (customerProtectRulePOs.size() > 0) {
			throw new FLException(330080, "规则已存在");
		}

		UserPO creater = userDao.queryUserByUserId(userId);

		CustomerProtectRulePO customerProtectRulePO = new CustomerProtectRulePO(creater);

		BeanUtil.copyProperties(customerProtectRuleVO, customerProtectRulePO, Arrays.asList("creater", "duty"));

		// 处理岗位关联
		if (customerProtectRuleVO.getDuty() != null && customerProtectRuleVO.getDuty().getDid() != null) {
			DutyPO dutyPO = dutyDao.get(customerProtectRuleVO.getDuty().getDid());
			customerProtectRulePO.setDuty(dutyPO);
		}

		customerProtectRulePO.setCompany(company);

		customerProtectRuleDao.save(customerProtectRulePO);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteCustomerProtectRule(CustomerProtectRuleVO customerProtectRule) throws FLException {

		CustomerProtectRulePO customerProtectRulePO = customerProtectRuleDao.get(customerProtectRule.getCprid());

		if (customerProtectRulePO == null) {
			throw new FLException(330081, "无匹配规则");
		}

		customerProtectRuleDao.delete(customerProtectRulePO);
	}

	/**
	 * 保护匹配口径同撞单: 楼盘楼号独立判断(同 hid 任意公司) 或 电话前三后四×公司(本公司+量房规则关联公司)的有效装修单
	 * hid 优先命中; 电话按启用客户电话行全形态等值(getAllPhoneForms)取 cid 集合, 入参 cid 自身恒在集合内
	 */
	private DecorationPO queryOverDecoration(Long cid, Long hid, List<Integer> companys) {

		if (hid != null && hid > 0) {

			List<DecorationPO> decorationPOs = decorationDao.queryDecorationByHid(hid, true);

			if (!decorationPOs.isEmpty()) return decorationPOs.get(0);
		}

		if (cid == null || cid <= 0) return null;

		CustomerPO customerPO = customerDao.get(cid);

		if (customerPO == null || customerPO.getPhone() == null || customerPO.getPhone().trim().isEmpty()) return null;

		String phone = SensitiveDataHelper.decrypt(customerPO.getPhone());

		if (phone == null || phone.trim().isEmpty()) return null;

		List<Long> cids = new ArrayList<Long>();
		cids.add(cid);

		for (CustomerPhonePO customerPhonePO : customerPhoneDao.queryCustomerPhone(SensitiveDataHelper.getAllPhoneForms(phone), CustomerPhonePO.STATUS_ENABLE_INT, null, null)) {

			if (!cids.contains(customerPhonePO.getCid())) cids.add(customerPhonePO.getCid());
		}

		List<DecorationPO> decorationPOs = decorationDao.queryDecorationByCustomerIds(cids, companys, true);

		return decorationPOs.isEmpty() ? null : decorationPOs.get(0);
	}

	public boolean protect(long cid, long hid, String userId, int company) throws FLException {

		List<Integer> companys = new ArrayList<Integer>(Arrays.asList(company));

		List<DecorationMeasureRuleItemPO> measures = decorationMeasureRuleDao.queryDecorationMeasureRule(company);

		for (DecorationMeasureRuleItemPO measure : measures) {
			companys.add(measure.getCompany());
		}

		// 保护匹配口径同撞单: 楼盘楼号独立判断 或 电话前三后四×公司
		DecorationPO decorationPO = queryOverDecoration(cid, hid, companys);

		if (decorationPO == null) return true;

		if (Arrays.asList(DecorationPO.STATUS_PROSIGN_INT, DecorationPO.STATUS_SIGNED_INT, DecorationPO.STATUS_RESIGNED_INT, DecorationPO.STATUS_COMPLETED_INT).contains(decorationPO.getStatus())) {
			throw new FLException(140004, "装修单状态不可操作");
		}

		if (Arrays.asList(DecorationPO.STATUS_WASTE_INT, DecorationPO.STATUS_TERMINATION_INT, DecorationPO.STATUS_FINAL_INT).contains(decorationPO.getStatus()) || DecorationPO.BALANCESTATUS_CONDUCT_INT == decorationPO.getBalanceStatus()) return true;

		Timestamp now = DateUtil.getDateToTimestamp(new Date());
		CustomerProtectRulePO customerProtectRulePO = null;

		// 1. 面积规则检查（初始状态）
		customerProtectRulePO = customerProtectRuleDao.queryCustomerProtectRule(CustomerProtectRulePO.TYPE_AREA_INT, decorationPO.getHouse().getInnerArea());
		if (customerProtectRulePO != null && decorationPO.getMeasureTime() != null) {
			long daysPassed = DateUtil.diffDay(decorationPO.getMeasureTime(), now);
			int protectDays = Arith.div(customerProtectRulePO.getDays(), 10000000);
			if (daysPassed < protectDays) {
				approvalDecorationBelongService.tranApprovalForDecorationBelong(decorationPO.getOrderId(), DecorationBelongPO.BELONGTYPE_DESIGN_INT, userId, company, null, null);
				return false;
			}
		}

		// 2. 预付款规则检查（定金状态）
		int advanceAmount = paymentDao.amountPayment(decorationPO.getOrderId(), PaymentPO.PAYMENT_PAYMENTTYPE_BALANCE_INT, decorationPO.getDepositTime());
		customerProtectRulePO = customerProtectRuleDao.queryCustomerProtectRule(CustomerProtectRulePO.TYPE_PAYMENT_ADVANCE_INT, advanceAmount);
		if (customerProtectRulePO != null && decorationPO.getDepositTime() != null) {
			long daysPassed = DateUtil.diffDay(decorationPO.getDepositTime(), now);
			int protectDays = Arith.div(customerProtectRulePO.getDays(), 1000000);
			if (daysPassed < protectDays) {
				approvalDecorationBelongService.tranApprovalForDecorationBelong(decorationPO.getOrderId(), DecorationBelongPO.BELONGTYPE_DESIGN_INT, userId, company, null, null);
				return false;
			}
		}

		// 3. 设计费规则检查（定金状态）
		DecorationPaymentPO decorationPaymentPO = decorationPaymentDao.queryDecorationPayment(decorationPO.getOrderId(), DecorationPaymentPO.PAYMENTTYPE_DESIGN_STR);
		int designAmount = (int) (decorationPaymentPO != null ? decorationPaymentPO.getReferMoney() : 0);
		customerProtectRulePO = customerProtectRuleDao.queryCustomerProtectRule(CustomerProtectRulePO.TYPE_PAYMENT_DESIGN_INT, designAmount);
		if (customerProtectRulePO != null && decorationPO.getDepositTime() != null) {
			long daysPassed = DateUtil.diffDay(decorationPO.getDepositTime(), now);
			int protectDays = Arith.div(customerProtectRulePO.getDays(), 1000000);
			if (daysPassed < protectDays) {
				approvalDecorationBelongService.tranApprovalForDecorationBelong(decorationPO.getOrderId(), DecorationBelongPO.BELONGTYPE_DESIGN_INT, userId, company, null, null);
				return false;
			}
		}

		// 4. 定金规则检查（预付款+设计费）
		advanceAmount = paymentDao.amountPayment(decorationPO.getOrderId(), PaymentPO.PAYMENT_PAYMENTTYPE_BALANCE_INT, decorationPO.getDepositTime());
		decorationPaymentPO = decorationPaymentDao.queryDecorationPayment(decorationPO.getOrderId(), DecorationPaymentPO.PAYMENTTYPE_DESIGN_STR);
		designAmount = (int) (decorationPaymentPO != null ? decorationPaymentPO.getReferMoney() : 0);
		int depositAmount = advanceAmount + designAmount;
		customerProtectRulePO = customerProtectRuleDao.queryCustomerProtectRule(CustomerProtectRulePO.TYPE_DEPOSIT_INT, depositAmount);
		if (customerProtectRulePO != null && decorationPO.getDepositTime() != null) {
			long daysPassed = DateUtil.diffDay(decorationPO.getDepositTime(), now);
			int protectDays = Arith.div(customerProtectRulePO.getDays(), 1000000);
			if (daysPassed < protectDays) {
				approvalDecorationBelongService.tranApprovalForDecorationBelong(decorationPO.getOrderId(), DecorationBelongPO.BELONGTYPE_DESIGN_INT, userId, company, null, null);
				return false;
			}
		}

		// 5. 岗位规则检查（合尺模式）
		UserPO userPO = userDao.queryUserByUserId(userId);
		if (userPO != null && userPO.getDuty() != null) {
			CustomerProtectRulePO dutyRule = customerProtectRuleDao.queryCustomerProtectRule(userPO.getDuty().getDid(), company);

			// 检查装修单的业务员岗位是否等于新业务员的岗位
			if (decorationPO.getSalesman() != null && decorationPO.getSalesman().getDuty() != null && decorationPO.getSalesman().getDuty().getDid() == userPO.getDuty().getDid()) {
				// 场景1: 原业务员岗位 == 新业务员岗位 → 直接合尺，不走审批
				decorationBelongService.mergeDecorationBelong(decorationPO.getOrderId(), DecorationBelongPO.BELONGTYPE_DESIGN_INT, userId);
				return false;
			}

			// 场景2/3: 原业务员岗位 != 新业务员岗位，检查保护期
			if (dutyRule != null) {
				long daysPassed = DateUtil.diffDay(decorationPO.getCreateTime(), now);
				int protectDays = dutyRule.getDays();
				if (daysPassed < protectDays) {
					// 场景2: 保护期内 → 提交审批，审批通过后合尺（mergeFlag=1）
					approvalDecorationBelongService.tranApprovalForDecorationBelong(decorationPO.getOrderId(), DecorationBelongPO.BELONGTYPE_DESIGN_INT, userId, company, null, null, (short) 1);
					return false;
				}
			}
		}

		// 场景3: 不同岗位 + 过保护期 → 生成待确认的合尺归属(STATUS_CONFIRM)，等待客户确认
		// decorationBelongService.confirmMergeDecorationBelong(decorationPO.getOrderId(), DecorationBelongPO.BELONGTYPE_DESIGN_INT, userId);

		return false;
	}

}

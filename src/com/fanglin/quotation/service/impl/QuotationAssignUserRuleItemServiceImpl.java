package com.fanglin.quotation.service.impl;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.communion.po.DepartmentPO;
import com.fanglin.communion.vo.DepartmentVO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.personel.vo.UserBaseVO;
import com.fanglin.quotation.dao.QuotationAssignUserRuleDao;
import com.fanglin.quotation.dao.QuotationAssignUserRuleItemDao;
import com.fanglin.quotation.po.QuotationAssignUserRuleItemPO;
import com.fanglin.quotation.po.QuotationAssignUserRulePO;
import com.fanglin.quotation.service.QuotationAssignService;
import com.fanglin.quotation.service.QuotationAssignUserRuleItemService;
import com.fanglin.quotation.vo.QuotationAssignUserRuleItemVO;
import com.fanglin.quotation.vo.QuotationAssignUserRuleVO;
import com.fanglin.system.dao.CompanyDao;
import com.fanglin.system.po.CompanyPO;
import com.fanglin.system.service.impl.CompanyServiceImpl;
import com.fanglin.system.vo.CompanyVO;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.Paging;

@Service("quotationAssignUserRuleItemService")
@Transactional(readOnly = true)
public class QuotationAssignUserRuleItemServiceImpl implements QuotationAssignUserRuleItemService {

	@Autowired
	private QuotationAssignUserRuleItemDao quotationAssignUserRuleItemDao;

	@Autowired
	private QuotationAssignService quotationAssignService;

	@Autowired
	private QuotationAssignUserRuleDao quotationAssignUserRuleDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private CompanyDao companyDao;

	@Override
	public List<QuotationAssignUserRuleItemVO> queryQuotationAssignUserRuleItem(QuotationAssignUserRuleItemVO quotationAssignUserRuleItem) throws FLException {

		List<QuotationAssignUserRuleItemPO> itemPOs = quotationAssignUserRuleItemDao.queryQuotationAssignUserRuleItemByQaurid(quotationAssignUserRuleItem.getQaurid());
		List<QuotationAssignUserRuleItemVO> itemVOs = new ArrayList<QuotationAssignUserRuleItemVO>();

		for (QuotationAssignUserRuleItemPO itemPO : itemPOs) {
			itemVOs.add(itemPO.ptv(new QuotationAssignUserRuleItemVO(new CompanyVO(), new DepartmentVO())));
		}

		return itemVOs;
	}

	@Override
	public void pageQuotationAssignUserRuleItem(Paging paging, List<Filter> filters, QuotationAssignUserRuleItemVO quotationAssignUserRuleItemVO) throws FLException {

		// 子页面模式(由"项目"按钮进入)带 qaurid 固定该规则下的明细; 独立页面模式不带, 查全部
		Long qaurid = quotationAssignUserRuleItemVO != null ? quotationAssignUserRuleItemVO.getQaurid() : null;

		List<QuotationAssignUserRuleItemPO> itemPOs = quotationAssignUserRuleItemDao.pageQuotationAssignUserRuleItem(paging, filters, qaurid);
		List<QuotationAssignUserRuleItemVO> itemVOs = new ArrayList<QuotationAssignUserRuleItemVO>();

		for (QuotationAssignUserRuleItemPO itemPO : itemPOs) {

			// ptv 一并填所属规则(主键+状态)与预算员基本信息
			QuotationAssignUserRuleItemVO quotationAssignUserRuleItemVO = new QuotationAssignUserRuleItemVO(new CompanyVO(), new DepartmentVO());
			quotationAssignUserRuleItemVO.setUserRule(new QuotationAssignUserRuleVO());
			quotationAssignUserRuleItemVO.setUser(new UserBaseVO());

			itemVOs.add(itemPO.ptv(quotationAssignUserRuleItemVO));
		}

		paging.setData(itemVOs);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addQuotationAssignUserRuleItem(QuotationAssignUserRuleItemVO quotationAssignUserRuleItemVO) throws FLException {
		if (quotationAssignUserRuleItemVO == null || quotationAssignUserRuleItemVO.getUserRule() == null || quotationAssignUserRuleItemVO.getUserRule().getQaurid() == null) {
			throw new FLException(0, "请选择预算员规则");
		}

		QuotationAssignUserRulePO rulePO = quotationAssignUserRuleDao.get(quotationAssignUserRuleItemVO.getUserRule().getQaurid());
		if (rulePO == null) {
			throw new FLException(0, "预算员规则不存在");
		}

		Timestamp now = DateUtil.getDateToTimestamp(new Date());

		QuotationAssignUserRuleItemPO itemPO = new QuotationAssignUserRuleItemPO();
		itemPO.setUserRule(rulePO);

		// 公司
		if (quotationAssignUserRuleItemVO.getCompany() != null && quotationAssignUserRuleItemVO.getCompany().getCid() != null) {
			CompanyPO companyPO = companyDao.get(CompanyServiceImpl.decode(quotationAssignUserRuleItemVO.getCompany().getCid()));
			if (companyPO != null) itemPO.setCompany(companyPO);
		}

		// 部门（可选）
		if (quotationAssignUserRuleItemVO.getDepartment() != null && quotationAssignUserRuleItemVO.getDepartment().getDid() != null) {
			DepartmentPO deptPO = new DepartmentPO();
			deptPO.setDid(quotationAssignUserRuleItemVO.getDepartment().getDid());
			itemPO.setDepartment(deptPO);
		}

		// 支持类型
		itemPO.setSupportedType(quotationAssignUserRuleItemVO.getSupportedType() != null ? quotationAssignUserRuleItemVO.getSupportedType() : QuotationAssignUserRulePO.SUPPORTED_TYPE_ALL_INT);
		itemPO.setCreateTime(now);
		itemPO.setUpdateTime(now);

		quotationAssignUserRuleItemDao.save(itemPO);

		// 可接单的预算员/匹配条件可能增加, 队列派单
		quotationAssignService.dispatchQuotationAssignQueue();

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateQuotationAssignUserRuleItem(QuotationAssignUserRuleItemVO quotationAssignUserRuleItemVO) throws FLException {
		if (quotationAssignUserRuleItemVO == null || quotationAssignUserRuleItemVO.getQauriid() == null) {
			throw new FLException(0, "规则明细ID不能为空");
		}

		QuotationAssignUserRuleItemPO itemPO = quotationAssignUserRuleItemDao.get(quotationAssignUserRuleItemVO.getQauriid());
		if (itemPO == null) {
			throw new FLException(0, "规则明细不存在");
		}

		Timestamp now = DateUtil.getDateToTimestamp(new Date());

		// 公司
		if (quotationAssignUserRuleItemVO.getCompany() != null && quotationAssignUserRuleItemVO.getCompany().getCid() != null) {
			CompanyPO companyPO = companyDao.get(CompanyServiceImpl.decode(quotationAssignUserRuleItemVO.getCompany().getCid()));
			if (companyPO != null) itemPO.setCompany(companyPO);
		}

		// 部门（可选，允许清空）
		if (quotationAssignUserRuleItemVO.getDepartment() != null && quotationAssignUserRuleItemVO.getDepartment().getDid() != null) {
			DepartmentPO deptPO = new DepartmentPO();
			deptPO.setDid(quotationAssignUserRuleItemVO.getDepartment().getDid());
			itemPO.setDepartment(deptPO);
		} else {
			itemPO.setDepartment(null);
		}

		// 支持类型
		itemPO.setSupportedType(quotationAssignUserRuleItemVO.getSupportedType() != null ? quotationAssignUserRuleItemVO.getSupportedType() : QuotationAssignUserRulePO.SUPPORTED_TYPE_ALL_INT);
		itemPO.setUpdateTime(now);

		quotationAssignUserRuleItemDao.update(itemPO);

		// 可接单的预算员/匹配条件可能增加, 队列派单
		quotationAssignService.dispatchQuotationAssignQueue();

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteQuotationAssignUserRuleItem(QuotationAssignUserRuleItemVO quotationAssignUserRuleItemVO) throws FLException {
		if (quotationAssignUserRuleItemVO == null || quotationAssignUserRuleItemVO.getQauriid() == null) {
			throw new FLException(0, "规则明细ID不能为空");
		}

		QuotationAssignUserRuleItemPO itemPO = quotationAssignUserRuleItemDao.get(quotationAssignUserRuleItemVO.getQauriid());
		if (itemPO == null) {
			throw new FLException(0, "规则明细不存在");
		}

		quotationAssignUserRuleItemDao.delete(itemPO);
		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void addQuotationAssignUserRuleItem(QuotationAssignUserRuleVO quotationAssignUserRuleVO) throws FLException {

		List<QuotationAssignUserRuleItemVO> items = quotationAssignUserRuleVO.getItems();

		if (items == null || items.isEmpty()) {
			return; // 允许先创建人员规则，后续再添加 items
		}

		QuotationAssignUserRulePO rulePO = quotationAssignUserRuleDao.get(quotationAssignUserRuleVO.getQaurid());
		if (rulePO == null) {
			throw new FLException(0, "预算员规则不存在");
		}

		Timestamp currentTime = DateUtil.getDateToTimestamp(new Date());

		for (QuotationAssignUserRuleItemVO quotationAssignUserRuleItemVO : items) {

			if (quotationAssignUserRuleItemVO.getCompany() == null || quotationAssignUserRuleItemVO.getCompany().getCid() == null) {
				throw new FLException(0, "明细中公司信息不能为空");
			}

			QuotationAssignUserRuleItemPO itemPO = new QuotationAssignUserRuleItemPO();
			itemPO.setUserRule(rulePO);
			CompanyPO companyPO = companyDao.get(CompanyServiceImpl.decode(quotationAssignUserRuleItemVO.getCompany().getCid()));
			if (companyPO != null) itemPO.setCompany(companyPO);

			// Department 可能为 NULL（公司级）
			if (quotationAssignUserRuleItemVO.getDepartment() != null && quotationAssignUserRuleItemVO.getDepartment().getDid() != null) {
				itemPO.setDepartment(new DepartmentPO(quotationAssignUserRuleItemVO.getDepartment().getDid()));
			}

			itemPO.setSupportedType(quotationAssignUserRuleItemVO.getSupportedType() != null ? quotationAssignUserRuleItemVO.getSupportedType() : QuotationAssignUserRulePO.SUPPORTED_TYPE_ALL_INT);
			itemPO.setCreateTime(currentTime);
			itemPO.setUpdateTime(currentTime);

			quotationAssignUserRuleItemDao.save(itemPO);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteQuotationAssignUserRuleItem(QuotationAssignUserRuleVO quotationAssignUserRuleVO) throws FLException {
		quotationAssignUserRuleItemDao.deleteQuotationAssignUserRuleItemByQaurid(quotationAssignUserRuleVO.getQaurid());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addQuotationAssignUserRuleItemForRule(QuotationAssignUserRuleItemVO quotationAssignUserRuleItemVO) throws FLException {

		// 校验：必须指定预算员
		if (quotationAssignUserRuleItemVO.getUser() == null || quotationAssignUserRuleItemVO.getUser().getUserId() == null || quotationAssignUserRuleItemVO.getUser().getUserId().trim().isEmpty()) {
			throw new FLException(0, "请选择预算员");
		}

		// 校验：必须指定公司
		if (quotationAssignUserRuleItemVO.getCompany() == null || quotationAssignUserRuleItemVO.getCompany().getCid() == null) {
			throw new FLException(0, "公司信息不能为空");
		}

		String userId = quotationAssignUserRuleItemVO.getUser().getUserId().trim();
		int companyId = CompanyServiceImpl.decode(quotationAssignUserRuleItemVO.getCompany().getCid());

		// 查找或创建 UserRule
		QuotationAssignUserRulePO rulePO = quotationAssignUserRuleDao.queryQuotationAssignUserRuleByUserId(userId);
		Timestamp now = DateUtil.getDateToTimestamp(new Date());

		if (rulePO == null) {
			// 自动创建 UserRule
			UserPO userPO = userDao.queryUserByUserId(userId);
			if (userPO == null) {
				throw new FLException(0, "用户不存在: " + userId);
			}

			rulePO = new QuotationAssignUserRulePO();
			rulePO.setUser(userPO);
			rulePO.setStatus(QuotationAssignUserRulePO.STATUS_AVAILABLE_INT);
			rulePO.setCurrentTaskCount(0);
			rulePO.setCreateTime(now);
			rulePO.setUpdateTime(now);
			quotationAssignUserRuleDao.save(rulePO);
		}

		// 创建 Item
		QuotationAssignUserRuleItemPO itemPO = new QuotationAssignUserRuleItemPO();
		itemPO.setUserRule(rulePO);
		CompanyPO companyPO = companyDao.get(companyId);
		if (companyPO != null) itemPO.setCompany(companyPO);

		// 部门（可选）
		if (quotationAssignUserRuleItemVO.getDepartment() != null && quotationAssignUserRuleItemVO.getDepartment().getDid() != null) {
			DepartmentPO deptPO = new DepartmentPO();
			deptPO.setDid(quotationAssignUserRuleItemVO.getDepartment().getDid());
			itemPO.setDepartment(deptPO);
		}

		// 支持类型
		itemPO.setSupportedType(quotationAssignUserRuleItemVO.getSupportedType() != null ? quotationAssignUserRuleItemVO.getSupportedType() : QuotationAssignUserRulePO.SUPPORTED_TYPE_ALL_INT);
		itemPO.setCreateTime(now);
		itemPO.setUpdateTime(now);

		quotationAssignUserRuleItemDao.save(itemPO);

		// 可接单的预算员/匹配条件可能增加, 队列派单
		quotationAssignService.dispatchQuotationAssignQueue();

		return 0;
	}
}

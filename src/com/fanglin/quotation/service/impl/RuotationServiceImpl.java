package com.fanglin.quotation.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.data.po.QuotationVersionPO;
import com.fanglin.data.quotation.dao.QuotationVersionDao;
import com.fanglin.data.quotation.vo.QuotationVersionVO;
import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.decoration.vo.DecorationVO;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.vo.UserBaseVO;
import com.fanglin.quotation.dao.QuotationDao;
import com.fanglin.quotation.dao.RuotationDao;
import com.fanglin.quotation.dao.RuotationItemDao;
import com.fanglin.quotation.po.QuotationPO;
import com.fanglin.quotation.po.RuotationPO;
import com.fanglin.quotation.service.RuotationService;
import com.fanglin.quotation.vo.RuotationVO;
import com.fanglin.quotation.vo.QuotationVO;
import com.fanglin.system.dao.SystemConfigDao;
import com.fanglin.system.po.SystemConfigPO;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.Paging;

@Service("ruotationService")
@Transactional(readOnly = true)
public class RuotationServiceImpl implements RuotationService {

	@Autowired
	private RuotationDao ruotationDao;

	/** 线上开关(communion.systemconfig): 1=合同终止强制校验退报单, 其他/缺省=软关联(仅预填提示) */
	public static final String CONFIG_TERMINAL_HARD_STR = "RUOTATION_TERMINAL_HARD";

	@Autowired
	private RuotationItemDao ruotationItemDao;

	@Autowired
	private SystemConfigDao systemConfigDao;

	@Autowired
	private RuotationPricer ruotationPricer;

	@Autowired
	private DecorationDao decorationDao;

	@Autowired
	private QuotationDao quotationDao;

	@Autowired
	private QuotationVersionDao quotationVersionDao;

	@Autowired
	private UserDao userDao;

	@Override
	public void pageRuotation(Paging paging, List<Filter> filters, Integer company) throws FLException {

		if (filters.size() == 0) return;

		List<RuotationPO> ruotationPOs = ruotationDao.pageRuotation(paging, filters, company);

		List<RuotationVO> ruotationVOs = new ArrayList<RuotationVO>();

		for (RuotationPO ruotationPO : ruotationPOs) {

			ruotationVOs.add(ruotationPO.ptv(new RuotationVO(new DecorationVO(), new QuotationVO(), new QuotationVersionVO(), new UserBaseVO())));
		}

		paging.setData(ruotationVOs);
	}

	@Override
	public RuotationVO queryRuotationById(RuotationVO ruotationVO) throws FLException {

		RuotationPO ruotationPO = ruotationDao.get(ruotationVO.getQrid());

		if (ruotationPO == null) {
			throw new FLException(200126, "退报单不存在");
		}

		return ruotationPO.ptv(new RuotationVO(new DecorationVO(), new QuotationVO(), new QuotationVersionVO(), new UserBaseVO()));
	}

	@Override
	public RuotationVO queryRuotationByOrderId(RuotationVO ruotationVO) throws FLException {

		RuotationPO ruotationPO = ruotationDao.queryRuotationByOrderId(ruotationVO.getDecoration().getOrderId(), Arrays.asList(RuotationPO.STATUS_INIT_INT, RuotationPO.STATUS_SUBMIT_INT, RuotationPO.STATUS_EFFECT_INT));

		if (ruotationPO == null) {
			return null;
		}

		return ruotationPO.ptv(new RuotationVO(new DecorationVO(), new QuotationVO(), new QuotationVersionVO(), new UserBaseVO()));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addRuotation(RuotationVO ruotationVO, String userId) throws FLException {

		RuotationPO ruotationPO = new RuotationPO();

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(ruotationVO.getDecoration().getOrderId());

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		// 仅预签/签约(含审批通过后的可终止态)可建; 终止审批中会绕过提交锁定, 已终止/废单建了也永远落不了地
		List<Short> allowStatus = Arrays.asList(DecorationPO.STATUS_PROSIGN_INT, DecorationPO.STATUS_SIGNED_INT, DecorationPO.STATUS_PROSIGNTERMINABLE_INT, DecorationPO.STATUS_SIGNEDTERMINABLE_INT);

		if (!allowStatus.contains(decorationPO.getStatus())) {
			throw new FLException(200149, "装修单当前状态不可创建退报单");
		}

		RuotationPO ruotation = ruotationDao.queryRuotationByOrderId(decorationPO.getOrderId(), Arrays.asList(RuotationPO.STATUS_INIT_INT, RuotationPO.STATUS_SUBMIT_INT, RuotationPO.STATUS_EFFECT_INT));

		if (ruotation != null) {
			throw new FLException(200112, "退报单已存在");
		}

		QuotationPO quotationPO = quotationDao.get(ruotationVO.getQuotation().getQid());

		if (quotationPO == null) {
			throw new FLException(200003, "报价不存在");
		}

		// 候选项目取自订单默认报价(合同依据), 退报单须挂同一报价, 否则功能区/折算口径错位
		QuotationPO defaultQuotationPO = quotationDao.queryQuotationForDefaultByOrderId(decorationPO.getOrderId());

		if (defaultQuotationPO == null || defaultQuotationPO.getQid() != quotationPO.getQid()) {
			throw new FLException(200155, "退报单须基于订单默认报价创建");
		}

		QuotationVersionPO quotationVersionPO = quotationVersionDao.queryQuotationVersionByQvId(quotationPO.getVersion().getQvId());

		if (quotationVersionPO == null) {
			throw new FLException(200022, "报价版本不存在");
		}

		BeanUtil.copyPropertie(ruotationVO, ruotationPO, Arrays.asList("decoration", "quotation", "version", "creater", "status", "totalPrice", "computePrice", "adjustPrice", "adjustReason", "contractPrice", "listPrice"));

		ruotationPO.setDecoration(decorationPO);
		ruotationPO.setQuotation(quotationPO);
		ruotationPO.setVersion(quotationVersionPO);

		ruotationPO.setCreater(userDao.queryUserByUserId(userId));
		ruotationPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));

		ruotationPO.setStatus(RuotationPO.STATUS_INIT_INT);

		// 折算快照(口径 2026-12-20): 报价折后总额 / 报价原价计入合计, 建单即冻结, 后续报价变动不影响本单
		ruotationPO.setContractPrice(quotationPO.getTotalPrice());
		ruotationPO.setListPrice(ruotationPricer.quotationListPrice(quotationPO));
		ruotationPO.setComputePrice(0);
		ruotationPO.setAdjustPrice(0);
		ruotationPO.setTotalPrice(0);

		ruotationDao.save(ruotationPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateRuotation(RuotationVO ruotationVO) throws FLException {

		RuotationPO ruotationPO = ruotationDao.get(ruotationVO.getQrid());

		if (ruotationPO == null) {
			throw new FLException(200126, "退报单不存在");
		}

		if (ruotationPO.getStatus() != RuotationPO.STATUS_INIT_INT) {
			throw new FLException(200125, "退报单状态不可操作");
		}

		// 人工调整(口径 2026-12-20): 调整额可正可负, 非 0 必填原因; 总额 = 计算金额 + 调整额, 后端重算
		long adjustPrice = ruotationVO.getAdjustPrice() == null ? 0 : ruotationVO.getAdjustPrice();
		String adjustReason = ruotationVO.getAdjustReason() == null ? "" : ruotationVO.getAdjustReason().trim();

		if ((adjustPrice != 0 && adjustReason.length() == 0) || adjustReason.length() > 200) {
			throw new FLException(200156, "调整额不为0时须填写调整原因(不超过200字)");
		}

		ruotationPO.setAdjustPrice(adjustPrice);
		ruotationPO.setAdjustReason(adjustReason.length() == 0 ? null : adjustReason);

		if (ruotationVO.getContent() != null) {
			ruotationPO.setContent(ruotationVO.getContent());
		}

		ruotationPricer.recalc(ruotationPO);

		ruotationDao.update(ruotationPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteRuotation(RuotationVO ruotationVO) throws FLException {

		RuotationPO ruotationPO = ruotationDao.get(ruotationVO.getQrid());

		if (ruotationPO == null) {
			throw new FLException(200126, "退报单不存在");
		}

		if (ruotationPO.getStatus() != RuotationPO.STATUS_INIT_INT) {
			throw new FLException(200125, "退报单状态不可操作");
		}

		ruotationItemDao.deleteRuotationItemByQrid(ruotationPO.getQrid());

		ruotationDao.delete(ruotationPO);

		return 0;
	}

	@Override
	public void verifyTerminalRetain(RuotationVO ruotationVO, Long retain, int company) throws FLException {

		if (!isTerminalHard(company)) return;

		String orderId = ruotationVO.getDecoration().getOrderId();

		// 终止落地时: 直接终止路径为 0, 审批路径为 1(提交即锁定); 生效(2)/作废(3)不参与
		RuotationPO ruotationPO = ruotationDao.queryRuotationByOrderId(orderId, Arrays.asList(RuotationPO.STATUS_INIT_INT, RuotationPO.STATUS_SUBMIT_INT));

		if (ruotationPO == null) {
			throw new FLException(200150, "未创建退报单, 不能终止合同");
		}

		// 退给客户 = 已收工程款 - 扣留款项(retain), 约束 退款 <= 已收 - 已发生 等价于 扣留 >= 退报单已发生项目金额
		// retain 为空 = 提交终止审批阶段(扣留款项在审批通过后的终止落地时才录入), 只校验退报单存在
		if (retain != null && retain < ruotationPO.getTotalPrice()) {
			throw new FLException(200151, "扣留款项低于退报单已发生项目金额, 不能终止合同");
		}
	}

	/**
	 * 开关按公司取, 公司未配置回落集团(company=0)
	 */
	private boolean isTerminalHard(int company) {

		SystemConfigPO systemConfigPO = systemConfigDao.querySystemConfig(CONFIG_TERMINAL_HARD_STR, company);

		if (systemConfigPO == null && company != 0) {
			systemConfigPO = systemConfigDao.querySystemConfig(CONFIG_TERMINAL_HARD_STR, 0);
		}

		return systemConfigPO != null && systemConfigPO.getValue() != null && "1".equals(systemConfigPO.getValue().trim());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int obsoleteRuotation(RuotationVO ruotationVO) throws FLException {

		RuotationPO ruotationPO = ruotationDao.get(ruotationVO.getQrid());

		if (ruotationPO == null) {
			throw new FLException(200126, "退报单不存在");
		}

		// 手动作废(口径 2026-12-20): 仅编辑中可作废; 审批中先走拒绝回退, 已生效为终止凭据不可作废. 作废后订单可重建新退报单
		if (ruotationPO.getStatus() != RuotationPO.STATUS_INIT_INT) {
			throw new FLException(200125, "退报单状态不可操作");
		}

		ruotationPO.setStatus(RuotationPO.STATUS_OBSOLETE_INT);

		ruotationDao.update(ruotationPO);

		return 0;
	}

}

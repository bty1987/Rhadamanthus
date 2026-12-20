package com.fanglin.quotation.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.quotation.dao.AddReduceDao;
import com.fanglin.quotation.dao.AddReduceItemDao;
import com.fanglin.quotation.dao.ExtensionDao;
import com.fanglin.quotation.dao.ExtensionItemDao;
import com.fanglin.quotation.dao.QuotationFunctionAreaDao;
import com.fanglin.quotation.dao.QuotationFunctionAreaItemDao;
import com.fanglin.quotation.dao.RuotationItemDao;
import com.fanglin.quotation.po.AddReduceItemPO;
import com.fanglin.quotation.po.AddReducePO;
import com.fanglin.quotation.po.ExtensionItemPO;
import com.fanglin.quotation.po.ExtensionPO;
import com.fanglin.quotation.po.QuotationFunctionAreaItemPO;
import com.fanglin.quotation.po.QuotationFunctionAreaPO;
import com.fanglin.quotation.po.QuotationPO;
import com.fanglin.quotation.po.RuotationItemPO;
import com.fanglin.quotation.po.RuotationPO;

/**
 * 退报单计价器(口径 2026-12-20 用户拍板)
 *
 * <pre>
 * 1) 价格按来源单据折算: 行金额 = 数量 × 原价 × 折算系数, 折算系数 = 来源单据实收 ÷ 来源单据原价计入合计
 *    - 报价: 实收 = quotation.totalPrice(折后总额, 含管理费/税/优惠); 原价合计按下方功能区规则对全单汇总
 *    - 扩展/增减: 实收 = 单据 total; 原价合计 = Σ(行 unitPrice × num)
 *    不变式: 一张来源单据全部项目按原数量选入, 折后金额 = 该单据实收
 * 2) 功能区规则(沿用原前端口径):
 *    - 工程量/非业绩/隐藏/综合功能区: 按明细计入, 报价源仅计 标准/自定义/非业绩/隐藏/综合 类型项目
 *    - 总额功能区(A 口径): 退报单在该功能区下有任一项目 → 计入功能区总额 × 报价折算系数, 明细本身不再单计
 *    - 成本/不计算/管理功能区: 不计入
 * 3) 退报单总额 = 计算金额(computePrice) + 人工调整额(adjustPrice)
 * 金额单位: 厘(×1000); 数量 ×1000; 折算系数 ×1000000
 * </pre>
 */
@Component("ruotationPricer")
public class RuotationPricer {

	public static final long RATIO_SCALE = 1000000L;

	// 前端 constant quotationFunctionArea.type(后端 PO 未全量声明, 见 docs/12-规范标准/CONSTANTS.md)
	public static final short AREA_MANAGEMENT = 0;
	public static final short AREA_PROJECT_NUM = 1;
	public static final short AREA_TOTAL = 2;
	public static final short AREA_NOT_COUNT = 3;
	public static final short AREA_COST = 4;

	// 前端 constant quotationFunctionAreaItem.type: 计入的报价项类型
	private static final List<Short> COUNTED_ITEM_TYPES = Arrays.asList((short) 0, (short) 1, (short) 6, (short) 7, (short) 9);

	@Autowired
	private QuotationFunctionAreaDao quotationFunctionAreaDao;

	@Autowired
	private QuotationFunctionAreaItemDao quotationFunctionAreaItemDao;

	@Autowired
	private ExtensionDao extensionDao;

	@Autowired
	private ExtensionItemDao extensionItemDao;

	@Autowired
	private AddReduceDao addReduceDao;

	@Autowired
	private AddReduceItemDao addReduceItemDao;

	@Autowired
	private RuotationItemDao ruotationItemDao;

	/**
	 * 功能区是否按明细计入
	 */
	public static boolean isItemArea(short areaType) {
		return areaType != AREA_MANAGEMENT && areaType != AREA_TOTAL && areaType != AREA_NOT_COUNT && areaType != AREA_COST;
	}

	/**
	 * 原价金额(厘) = 单价(厘) × 数量(×1000) / 1000
	 */
	public static long listAmount(long unitPrice, long num) {
		return BigDecimal.valueOf(unitPrice).multiply(BigDecimal.valueOf(num)).divide(BigDecimal.valueOf(1000), 0, RoundingMode.HALF_UP).longValue();
	}

	/**
	 * 折算系数(×1000000) = 实收 / 原价合计; 原价合计为 0(无计价项目)时为 0
	 */
	public static long ratio(long actual, long list) {

		if (list <= 0) return 0;

		return BigDecimal.valueOf(actual).multiply(BigDecimal.valueOf(RATIO_SCALE)).divide(BigDecimal.valueOf(list), 0, RoundingMode.HALF_UP).longValue();
	}

	public static long applyRatio(long amount, long ratio) {
		return BigDecimal.valueOf(amount).multiply(BigDecimal.valueOf(ratio)).divide(BigDecimal.valueOf(RATIO_SCALE), 0, RoundingMode.HALF_UP).longValue();
	}

	/**
	 * 报价原价计入合计: 按功能区规则汇总全单(总额功能区取功能区总额)
	 */
	public long quotationListPrice(QuotationPO quotationPO) throws FLException {

		long sum = 0;

		Map<Short, List<Long>> areaGroups = new HashMap<Short, List<Long>>();

		for (QuotationFunctionAreaPO quotationFunctionAreaPO : quotationFunctionAreaDao.queryQuotationFunctionAreaByQuotationId(quotationPO.getQid())) {

			if (quotationFunctionAreaPO.getType() == AREA_TOTAL) {
				sum += quotationFunctionAreaPO.getTotal();
				continue;
			}

			if (!isItemArea(quotationFunctionAreaPO.getType())) continue;

			List<Long> qfaIds = areaGroups.get(quotationFunctionAreaPO.getIndex());

			if (qfaIds == null) {
				qfaIds = new ArrayList<Long>();
				areaGroups.put(quotationFunctionAreaPO.getIndex(), qfaIds);
			}

			qfaIds.add(quotationFunctionAreaPO.getQfaId());
		}

		for (Short index : areaGroups.keySet()) {

			List<Long> qfaIds = areaGroups.get(index);

			for (QuotationFunctionAreaItemPO quotationFunctionAreaItemPO : quotationFunctionAreaItemDao.queryQuotationFunctionAreaItemByFunctionAreaIds(QuotationFunctionAreaItemPO.factoryToClazz(qfaIds.get(0), index), qfaIds)) {

				if (!COUNTED_ITEM_TYPES.contains(quotationFunctionAreaItemPO.getType())) continue;

				sum += listAmount(quotationFunctionAreaItemPO.getUnitPrice(), quotationFunctionAreaItemPO.getNum());
			}
		}

		return sum;
	}

	/**
	 * 按来源行定价: 用来源行的单价/数量/类型覆盖前端传值, 并回填折算系数; 返回来源行原数量(×1000)作为数量上限
	 */
	public int priceFromSource(RuotationItemPO ruotationItemPO, RuotationPO ruotationPO) throws FLException {

		Long sourceItemId = ruotationItemPO.getSourceItemId();

		if (sourceItemId == null) {
			throw new FLException(200152, "退报项来源行不存在");
		}

		if (ruotationItemPO.getSource() == RuotationItemPO.SOURCE_EXTENSION_INT) {

			ExtensionItemPO extensionItemPO = extensionItemDao.get(sourceItemId);

			if (extensionItemPO == null) {
				throw new FLException(200152, "退报项来源行不存在");
			}

			ExtensionPO extensionPO = extensionDao.get(extensionItemPO.getEid());

			long list = 0;

			for (ExtensionItemPO itemPO : extensionItemDao.queryExtensionItem(extensionItemPO.getEid())) {
				list += listAmount(itemPO.getUnitPrice(), itemPO.getNum());
			}

			ruotationItemPO.setUnitPrice(extensionItemPO.getUnitPrice());
			ruotationItemPO.setRatio(ratio(extensionPO == null ? 0 : extensionPO.getTotal(), list));

			return extensionItemPO.getNum();
		}

		if (ruotationItemPO.getSource() == RuotationItemPO.SOURCE_ADDREDUCE_INT) {

			AddReduceItemPO addReduceItemPO = addReduceItemDao.get(sourceItemId);

			if (addReduceItemPO == null) {
				throw new FLException(200152, "退报项来源行不存在");
			}

			AddReducePO addReducePO = addReduceDao.get(addReduceItemPO.getArId());

			long list = 0;

			for (AddReduceItemPO itemPO : addReduceItemDao.queryAddReduceItem(addReduceItemPO.getArId())) {
				list += listAmount(itemPO.getUnitPrice(), itemPO.getNum());
			}

			ruotationItemPO.setUnitPrice(addReduceItemPO.getUnitPrice());
			ruotationItemPO.setRatio(ratio(addReducePO == null ? 0 : addReducePO.getTotal(), list));

			return addReduceItemPO.getNum();
		}

		// 报价源: sourceItemId = qfaiId, 分表按功能区 index 路由
		QuotationFunctionAreaPO quotationFunctionAreaPO = ruotationItemPO.getQuotationFunctionArea();

		if (quotationFunctionAreaPO == null) {
			throw new FLException(200152, "退报项来源行不存在");
		}

		QuotationFunctionAreaItemPO quotationFunctionAreaItemPO = quotationFunctionAreaItemDao.queryQuotationFunctionAreaItemByQfaiId(QuotationFunctionAreaItemPO.factoryToClazz(quotationFunctionAreaPO.getQfaId(), quotationFunctionAreaPO.getIndex()), sourceItemId);

		if (quotationFunctionAreaItemPO == null) {
			throw new FLException(200152, "退报项来源行不存在");
		}

		ruotationItemPO.setUnitPrice(quotationFunctionAreaItemPO.getUnitPrice());
		ruotationItemPO.setType(quotationFunctionAreaItemPO.getType());
		ruotationItemPO.setRatio(ratio(ruotationPO.getContractPrice(), ruotationPO.getListPrice()));

		return quotationFunctionAreaItemPO.getNum();
	}

	/**
	 * 行折后金额: 总额/成本/不计算功能区下的行为 0(总额功能区在单头按 A 口径整块计入); 报价源非计入类型为 0
	 */
	public void amountItem(RuotationItemPO ruotationItemPO) {

		QuotationFunctionAreaPO quotationFunctionAreaPO = ruotationItemPO.getQuotationFunctionArea();

		boolean counted = quotationFunctionAreaPO != null && isItemArea(quotationFunctionAreaPO.getType());

		if (counted && ruotationItemPO.getSource() == RuotationItemPO.SOURCE_QUOTATION_INT) {
			counted = COUNTED_ITEM_TYPES.contains(ruotationItemPO.getType());
		}

		ruotationItemPO.setAmount(counted ? applyRatio(listAmount(ruotationItemPO.getUnitPrice(), ruotationItemPO.getNum()), ruotationItemPO.getRatio()) : 0);
	}

	/**
	 * 重算单头: computePrice = Σ行折后金额 + Σ(含项目的总额功能区总额 × 报价折算系数); totalPrice = computePrice + adjustPrice
	 */
	public void recalc(RuotationPO ruotationPO) {

		long compute = 0;

		Set<Long> totalAreas = new HashSet<Long>();

		for (RuotationItemPO ruotationItemPO : ruotationItemDao.queryRuotationItemByQrid(ruotationPO.getQrid())) {

			compute += ruotationItemPO.getAmount();

			QuotationFunctionAreaPO quotationFunctionAreaPO = ruotationItemPO.getQuotationFunctionArea();

			if (quotationFunctionAreaPO != null && quotationFunctionAreaPO.getType() == AREA_TOTAL && totalAreas.add(quotationFunctionAreaPO.getQfaId())) {
				compute += applyRatio(quotationFunctionAreaPO.getTotal(), ratio(ruotationPO.getContractPrice(), ruotationPO.getListPrice()));
			}
		}

		ruotationPO.setComputePrice(compute);
		ruotationPO.setTotalPrice(compute + ruotationPO.getAdjustPrice());
	}
}

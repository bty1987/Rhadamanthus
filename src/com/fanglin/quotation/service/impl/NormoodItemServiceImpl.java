package com.fanglin.quotation.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.data.material.dao.NoodsDao;
import com.fanglin.data.material.vo.NoodsVO;
import com.fanglin.data.po.NoodsPO;
import com.fanglin.data.po.NormpackItemPO;
import com.fanglin.data.quotation.dao.impl.NormpackItemDaoImpl;
import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.quotation.dao.NormoodItemDao;
import com.fanglin.quotation.dao.NormChangeRecordDao;
import com.fanglin.quotation.dao.NormtionDao;
import com.fanglin.inventory.dao.AccessoriesItemDao;
import com.fanglin.quotation.dao.QuotationDao;
import com.fanglin.quotation.po.NormChangeRecordPO;
import com.fanglin.quotation.po.NormoodItemPO;
import com.fanglin.quotation.po.NormtionPO;
import com.fanglin.quotation.po.QuotationPO;
import com.fanglin.quotation.service.NormoodItemService;
import com.fanglin.quotation.service.NormtionService;
import com.fanglin.quotation.vo.NormoodItemVO;
import com.fanglin.quotation.vo.NormtionVO;
import com.fanglin.quotation.vo.QuotationVO;
import com.fanglin.system.dao.SystemConfigDao;
import com.fanglin.system.po.SystemConfigPO;
import com.fanglin.utils.BeanUtil;

@Service("normoodItemService")
@Transactional(readOnly = true)
public class NormoodItemServiceImpl implements NormoodItemService {

	@Autowired
	private NormoodItemDao normoodItemDao;

	@Autowired
	private QuotationDao quotationDao;

	@Autowired
	private NormtionDao normtionDao;

	@Autowired
	private NormtionService normtionService;

	@Autowired
	private AccessoriesItemDao accessoriesItemDao;

	@Autowired
	private DecorationDao decorationDao;

	@Autowired
	private SystemConfigDao systemConfigDao;

	@Autowired
	private NormpackItemDaoImpl normpackItemDaoImpl;

	@Autowired
	private NoodsDao noodsDao;

	@Autowired
	private NormChangeRecordDao normChangeRecordDao;

	@Override
	public List<NormoodItemVO> queryNormoodItem(NormoodItemVO normoodItem) {

		int index = resolveIndex(normoodItem.getQid());
		List<NormoodItemPO> normoodItemPOs = normoodItemDao.queryNormoodItem(index, normoodItem.getQid());
		List<NormoodItemVO> normoodItemVOs = new ArrayList<NormoodItemVO>();

		for (NormoodItemPO normoodItemPO : normoodItemPOs) {

			normoodItem = new NormoodItemVO(new NoodsVO());

			BeanUtil.copyProperties(normoodItemPO, normoodItem, Arrays.asList("noods"));
			BeanUtil.copyPropertie(normoodItemPO.getNoods(), normoodItem.getNoods());

			normoodItemVOs.add(normoodItem);
		}

		return normoodItemVOs;
	}

	@Override
	public List<NormoodItemVO> queryNormoodItemByType(NormoodItemVO normoodItem) {

		int index = resolveIndex(normoodItem.getQid());
		List<NormoodItemPO> normoodItemPOs = normoodItemDao.queryNormoodItemByType(index, normoodItem.getQid(), normoodItem.getType());
		List<NormoodItemVO> normoodItemVOs = new ArrayList<NormoodItemVO>();

		for (NormoodItemPO normoodItemPO : normoodItemPOs) {

			NormoodItemVO normoodItemVO = new NormoodItemVO(new NoodsVO());

			BeanUtil.copyProperties(normoodItemPO, normoodItemVO, Arrays.asList("noods"));
			BeanUtil.copyPropertie(normoodItemPO.getNoods(), normoodItemVO.getNoods());

			normoodItemVOs.add(normoodItemVO);
		}

		return normoodItemVOs;
	}

	@Override
	public int amountNormoodItem(NormoodItemVO normoodItemVO) {

		int index = resolveIndex(normoodItemVO.getQid());
		NormtionPO normtionPO = queryNormtion(normoodItemVO.getQid());
		short splitLocked = (short) (normtionPO != null && normtionPO.getSplit() == NormtionPO.SPLIT_LOCKED_INT ? 1 : 0);
		long amount = normoodItemDao.amountNormoodItem(index, normoodItemVO.getQid(), normoodItemVO.getNoods().getNid(), splitLocked);

		normoodItemVO.setAmount(amount);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int confirmNormoodItem(NormoodItemVO normoodItemVO, String userId) throws FLException {

		if (normtionDao.isNormtionLocked(normoodItemVO.getQid())) {
			throw new FLException(200185, "定额单已锁定, 不可操作");
		}

		IndexedItem indexed = fetchNormoodItem(normoodItemVO.getQid(), normoodItemVO.getNgiid());

		if (indexed == null) {
			return 0;
		}

		// 附加材料确认(照 confirmNormriceItem 模式): INIT/REJECTED -> CONFIRMED, 确认后计入辅料量
		normoodItemDao.confirmNormoodItem(indexed.index, indexed.item.getQid(), indexed.item.getNgiid(), userId);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int rejectNormoodItem(NormoodItemVO normoodItemVO) throws FLException {

		if (normtionDao.isNormtionLocked(normoodItemVO.getQid())) {
			throw new FLException(200185, "定额单已锁定, 不可操作");
		}

		IndexedItem indexed = fetchNormoodItem(normoodItemVO.getQid(), normoodItemVO.getNgiid());

		if (indexed == null) {
			return 0;
		}

		// 附加材料驳回: -> REJECTED, 不计入辅料量
		normoodItemDao.rejectNormoodItem(indexed.index, indexed.item.getQid(), indexed.item.getNgiid());

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public List<NormoodItemVO> addNormoodItem(QuotationVO quotationVO, List<NormoodItemVO> normoodItemVOs, String userId) throws FLException {

		if (normtionDao.isNormtionLocked(quotationVO.getQid())) {
			throw new FLException(200185, "定额单已锁定, 不可操作");
		}

		QuotationPO quotationPO = quotationDao.get(quotationVO.getQid());

		if (quotationPO == null) {
			throw new FLException(200003, "报价不存在");
		}

		// 有明细必有单据头: 没有则新建(幂等), 同时取得分表路由 index
		normtionService.addNormtion(new NormtionVO(quotationPO.getOrderId(), quotationPO.getQid()), userId);

		NormtionPO normtionPO = normtionDao.queryNormtion(quotationPO.getOrderId(), quotationPO.getQid());

		int index = normtionPO.getIndex();

		List<NormpackItemPO> normpackItems = new ArrayList<NormpackItemPO>();

		for (NormoodItemVO normoodItemVO : normoodItemVOs) {

			if (normoodItemVO.getSid() != null) {

				List<NormpackItemPO> normpackItemPOs = normpackItemDaoImpl.queryNormpackItem(normoodItemVO.getSid());

				normpackItems.addAll(normpackItemPOs);

			} else {

				normpackItems = null;

				normoodItemVOs = new ArrayList<NormoodItemVO>();

				NormoodItemPO normoodItemPO = NormoodItemPO.factoryToInstance(index);

				normoodItemPO.setQid(quotationPO.getQid());

				normoodItemPO.setType(NormoodItemPO.TYPE_QUOTA_INT);
				normoodItemPO.setNormtype(NormoodItemPO.NORMTYPE_MATERIAL_INT);
				normoodItemPO.setAtttype(NormoodItemPO.ATTTYPE_COLLECTION_INT);

				// 单位兜底(2026-12-29): 拆单页不传单位, NOT NULL列显式NULL被MySQL 1048拒入(could not insert)
				normoodItemPO.setNormunit(normoodItemVO.getNormunit() == null ? "" : normoodItemVO.getNormunit());
				normoodItemPO.setNormnum(normoodItemVO.getNormnum());
				normoodItemPO.setStoreunit(normoodItemVO.getStoreunit() == null ? "" : normoodItemVO.getStoreunit());
				normoodItemPO.setStorenum(normoodItemVO.getStorenum());

				// 归属(可选): 功能区=areald / 扩展单行或增减单行=quoteld, 不传落附加项区
				if (normoodItemVO.getAreald() != null) {
					normoodItemPO.setAreald(normoodItemVO.getAreald());
				}
				if (normoodItemVO.getQuoteld() != null) {
					normoodItemPO.setQuoteld(normoodItemVO.getQuoteld());
				}

				// 材料守卫(2026-12-29): nid缺失/材料不存在抛业务异常, 替代session.get(null)裸错(id to load is required for loading)
				if (normoodItemVO.getNoods() == null || normoodItemVO.getNoods().getNid() == null) {
					throw new FLException(200182, "下定材材料不存在");
				}

				NoodsPO noodsPO = noodsDao.get(normoodItemVO.getNoods().getNid());

				if (noodsPO == null) {
					throw new FLException(200182, "下定材材料不存在");
				}

				normoodItemPO.setNoods(noodsPO);

				normoodItemDao.save(normoodItemPO);

				normoodItemVO = new NormoodItemVO(new NoodsVO());

				BeanUtil.copyProperties(normoodItemPO, normoodItemVO, Arrays.asList("noods"));
				BeanUtil.copyPropertie(normoodItemPO.getNoods(), normoodItemVO.getNoods());

				normoodItemVOs.add(normoodItemVO);
			}
		}

		if (normpackItems == null || normpackItems.size() == 0) {
			// 变更记录: 下定材添加(单条/自定)
			normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMOODITEM_INT, NormChangeRecordPO.CHANGETYPE_ADD_INT, userId)
					.qid(quotationPO.getQid()).refId(quotationPO.getQid()).refNo(quotationPO.getOrderId())
					.after(String.format("添加下定材 %d 行", normoodItemVOs.size())));
			return normoodItemVOs;
		}

		normoodItemVOs = new ArrayList<NormoodItemVO>();

		for (NormpackItemPO normpackItemPO : normpackItems) {

			NormoodItemPO normoodItemPO = NormoodItemPO.factoryToInstance(index);

			normoodItemPO.setQid(quotationPO.getQid());
			normoodItemPO.setSid(quotationPO.getQid());

			normoodItemPO.setType(NormoodItemPO.TYPE_QUOTA_INT);
			normoodItemPO.setNormtype(NormoodItemPO.NORMTYPE_PACK_INT);
			normoodItemPO.setAtttype(NormoodItemPO.ATTTYPE_COLLECTION_INT);

			if (normpackItemPO.getNoods() != null) {
				normoodItemPO.setNoods(new NoodsPO(normpackItemPO.getNoods().getNid()));
			}

			normoodItemPO.setNormunit(normpackItemPO.getNormunit());
			normoodItemPO.setNormnum(normpackItemPO.getNormnum());
			normoodItemPO.setStoreunit(normpackItemPO.getStoreunit());
			normoodItemPO.setStorenum(normpackItemPO.getStorenum());
			normoodItemPO.setNoods(normpackItemPO.getNoods());

			normoodItemDao.save(normoodItemPO);

			NormoodItemVO normoodItemVO = new NormoodItemVO(new NoodsVO());

			BeanUtil.copyProperties(normoodItemPO, normoodItemVO, Arrays.asList("noods"));
			BeanUtil.copyPropertie(normoodItemPO.getNoods(), normoodItemVO.getNoods());

			normoodItemVOs.add(normoodItemVO);
		}

		// 变更记录: 下定材添加(套餐展开)
		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMOODITEM_INT, NormChangeRecordPO.CHANGETYPE_ADD_INT, userId)
				.qid(quotationPO.getQid()).refId(quotationPO.getQid()).refNo(quotationPO.getOrderId())
				.after(String.format("添加下定材(套餐展开) %d 行", normoodItemVOs.size())));

		return normoodItemVOs;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteNormoodItem(NormoodItemVO normoodItemVO, String userId) throws FLException {

		if (normtionDao.isNormtionLocked(normoodItemVO.getQid())) {
			throw new FLException(200185, "定额单已锁定, 不可操作");
		}

		// 路由兜底: 前端未传 qid 时按分表序遍历定位行
		IndexedItem indexed = fetchNormoodItem(normoodItemVO.getQid(), normoodItemVO.getNgiid());

		// 守卫: 不存在幂等返回(原实现此处为空 if 体直接硬删)
		if (indexed == null) {
			return 0;
		}

		NormoodItemPO normoodItemPO = indexed.item;

		// 禁用态不可删除
		if (normoodItemPO.getStatus() == NormoodItemPO.STATUS_DISABLED_INT) {
			throw new FLException(200137, "定额明细状态不可操作");
		}

		boolean confirmed = normoodItemPO.getStatus() == NormoodItemPO.STATUS_CONFIRMED_INT;

		QuotationPO quotationPO = quotationDao.get(normoodItemPO.getQid());

		String noodsName = normoodItemPO.getNoods() != null ? normoodItemPO.getNoods().getName() : "---";

		normoodItemDao.deleteNormoodItemByNgiid(indexed.index, normoodItemPO.getQid(), normoodItemPO.getNgiid());

		// 项目确认明细删除后校验(不满足即拒, 事务回滚恢复被删行)
		if (confirmed && quotationPO != null) {
			ensureAccessoriesAmount(normoodItemPO, quotationPO.getOrderId());
		}

		// 变更记录: 下定材删除(行快照)
		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMOODITEM_INT, NormChangeRecordPO.CHANGETYPE_DELETE_INT, userId)
				.qid(normoodItemPO.getQid()).refId(normoodItemPO.getNgiid()).refNo(noodsName)
				.before(String.format("定材: %s, 定额数量: %s, 库房数量: %s", noodsName, normoodItemPO.getNormnum(), normoodItemPO.getStorenum())));

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateNormoodItemForNum(NormoodItemVO normoodItemVO, String userId) throws FLException {

		if (normtionDao.isNormtionLocked(normoodItemVO.getQid())) {
			throw new FLException(200185, "定额单已锁定, 不可操作");
		}

		// 路由兜底: 前端未传 qid 时按分表序遍历定位行
		IndexedItem indexed = fetchNormoodItem(normoodItemVO.getQid(), normoodItemVO.getNgiid());

		if (indexed == null) {
			return 0;
		}

		NormoodItemPO normoodItemPO = indexed.item;

		if (normoodItemPO.getStatus() == NormoodItemPO.STATUS_DISABLED_INT) {
			throw new FLException(200137, "定额明细状态不可操作");
		}

		QuotationPO quotationPO = quotationDao.get(normoodItemPO.getQid());

		if (quotationPO == null) {
			throw new FLException(200003, "报价不存在");
		}

		Integer oldNormnum = normoodItemPO.getNormnum();
		Integer oldStorenum = normoodItemPO.getStorenum();

		normoodItemPO.setNormnum(normoodItemVO.getNormnum());
		normoodItemPO.setStorenum(normoodItemVO.getStorenum());

		normoodItemDao.update(normoodItemPO);

		// 项目确认明细修改后校验(不满足即拒, 事务回滚恢复原数量)
		if (normoodItemPO.getStatus() == NormoodItemPO.STATUS_CONFIRMED_INT) {

			// 先flush: 汇总为原生SQL(Hibernate3不auto-flush原生查询), 否则读到的仍是修改前数量, 校验失效
			normoodItemDao.flush();

			ensureAccessoriesAmount(normoodItemPO, quotationPO.getOrderId());
		}

		// 变更记录: 下定材数量修改(行快照)
		String noodsName = normoodItemPO.getNoods() != null ? normoodItemPO.getNoods().getName() : "---";

		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMOODITEM_INT, NormChangeRecordPO.CHANGETYPE_UPDATE_INT, userId)
				.qid(normoodItemPO.getQid()).refId(normoodItemPO.getNgiid()).refNo(noodsName)
				.before(String.format("定额数量: %s, 库房数量: %s", oldNormnum, oldStorenum))
				.after(String.format("定额数量: %s, 库房数量: %s", normoodItemVO.getNormnum(), normoodItemVO.getStorenum())));

		return 0;
	}

	/**
	 * 已确认材料改/删后校验: 同族定额辅料量 + 定材浮动量 >= 已申请辅料量。
	 * 口径同领料校验(AccessoriesItemServiceImpl.checkAccessoriesItem 260082): 定额单禁用或定材不参与核算时不管控。
	 */
	private void ensureAccessoriesAmount(NormoodItemPO normoodItemPO, String orderId) throws FLException {

		NormtionPO normtionPO = normtionDao.queryNormtion(orderId, normoodItemPO.getQid());

		if (normtionPO == null || normtionPO.getStatus() != NormtionPO.STATUS_INIT_INT) return;

		NoodsPO noodsPO = queryNoodsForOrder(normoodItemPO.getNid(), orderId);

		if (noodsPO == null || noodsPO.getCalc() != NoodsPO.CALC_CACL_INT) return;

		short splitLocked = (short) (normtionPO.getSplit() == NormtionPO.SPLIT_LOCKED_INT ? 1 : 0);

		long normamount = normoodItemDao.amountNormoodItem(normtionPO.getIndex(), normoodItemPO.getQid(), noodsPO.getNid(), splitLocked);

		long acceamount = accessoriesItemDao.amountAccessoriesItem(orderId, noodsPO.getNid());

		if (normamount + noodsPO.getSurplus() < acceamount) {
			throw new FLException(200141, "修改后定额辅料量低于已申请辅料量, 不允许修改");
		}
	}

	// 铺法全局共享, 明细可能挂其他公司的同族定材; 浮动量/核算标志按公司维护, 优先取装修单所属公司的实例(领料即用该实例), 无则用明细自身定材
	private NoodsPO queryNoodsForOrder(long nid, String orderId) {

		NoodsPO noodsPO = noodsDao.get(nid);

		if (noodsPO == null || noodsPO.getPnid() == 0) return noodsPO;

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(orderId);

		if (decorationPO == null || decorationPO.getCompany() == noodsPO.getCompany()) return noodsPO;

		List<NoodsPO> noodsPOs = noodsDao.queryNoodsByPnids(Arrays.asList(noodsPO.getPnid()), decorationPO.getCompany());

		return noodsPOs.isEmpty() ? noodsPO : noodsPOs.get(0);
	}

	/**
	 * 分表路由解析: qid → normtion.index。normtion 不存在(尚未做过定额操作)按 0(原表)处理。
	 */
	private int resolveIndex(Long qid) {

		NormtionPO normtionPO = queryNormtion(qid);

		return normtionPO == null ? 0 : normtionPO.getIndex();
	}

	// 按报价所属装修单查定额单, 报价或定额单不存在返回 null
	private NormtionPO queryNormtion(Long qid) {

		QuotationPO quotationPO = qid == null ? null : quotationDao.get(qid);

		return quotationPO == null ? null : normtionDao.queryNormtion(quotationPO.getOrderId(), qid);
	}

	/**
	 * 行定位: qid 可用则路由直达; qid 缺失(历史前端只传主键)时按分表序遍历兜底。
	 */
	private IndexedItem fetchNormoodItem(Long qid, long ngiid) {

		if (qid != null) {
			int index = resolveIndex(qid);
			NormoodItemPO itemPO = normoodItemDao.getNormoodItem(index, ngiid);
			return itemPO == null ? null : new IndexedItem(index, itemPO);
		}

		int curIndex = currentBatchIndex();

		for (int index = 0; index <= curIndex; index++) {

			NormoodItemPO itemPO = normoodItemDao.getNormoodItem(index, ngiid);

			if (itemPO != null) {
				return new IndexedItem(index, itemPO);
			}
		}

		return null;
	}

	private int currentBatchIndex() {

		SystemConfigPO indexConfig = systemConfigDao.querySystemConfig("normtionIndex");

		return indexConfig == null ? 0 : Integer.valueOf(indexConfig.getValue());
	}

	/** 分表定位结果: index + 行 */
	private static class IndexedItem {

		private final int index;

		private final NormoodItemPO item;

		private IndexedItem(int index, NormoodItemPO item) {
			this.index = index;
			this.item = item;
		}
	}

}

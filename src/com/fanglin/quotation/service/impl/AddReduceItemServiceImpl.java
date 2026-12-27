/**
 * @File Name		: AddReduceItemServiceImpl.java
 * @Package   	: com.fanglin.decoration.service.impl
 * @Version		: 1.0
 * @Date			: 2016-6-11
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.quotation.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.data.po.GoodsPO;
import com.fanglin.data.po.QuotationItemPO;
import com.fanglin.data.po.SystemDefineItemPO;
import com.fanglin.data.quotation.dao.QuotationItemDao;
import com.fanglin.data.quotation.dao.SystemDefineItemDao;
import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.payment.dao.DecorationPaymentDao;
import com.fanglin.payment.po.DecorationPaymentPO;
import com.fanglin.quotation.dao.AddReduceDao;
import com.fanglin.quotation.dao.AddReduceItemDao;
import com.fanglin.quotation.dao.ExtensionItemDao;
import com.fanglin.quotation.dao.NormtionDao;
import com.fanglin.quotation.po.NormtionPO;
import com.fanglin.quotation.dao.NormoodItemDao;
import com.fanglin.quotation.dao.NormChangeRecordDao;
import com.fanglin.quotation.dao.QuotationDao;
import com.fanglin.quotation.dao.QuotationFunctionAreaDao;
import com.fanglin.quotation.dao.QuotationFunctionAreaItemDao;
import com.fanglin.quotation.dao.SelectionDao;
import com.fanglin.quotation.dao.SelectionItemDao;
import com.fanglin.quotation.po.AddReduceItemPO;
import com.fanglin.quotation.po.AddReducePO;
import com.fanglin.quotation.po.ExtensionItemPO;
import com.fanglin.quotation.po.NormChangeRecordPO;
import com.fanglin.quotation.po.NormoodItemPO;
import com.fanglin.quotation.po.QuotationFunctionAreaItemPO;
import com.fanglin.quotation.po.QuotationFunctionAreaPO;
import com.fanglin.quotation.po.QuotationPO;
import com.fanglin.quotation.po.SelectionItemPO;
import com.fanglin.quotation.po.SelectionPO;
import com.fanglin.quotation.service.AddReduceItemService;
import com.fanglin.quotation.vo.AddReduceItemVO;
import com.fanglin.quotation.vo.AddReduceVO;
import com.fanglin.utils.Arith;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.DateUtil;

@Service("addReduceItemService")
@Transactional(readOnly = true)
public class AddReduceItemServiceImpl implements AddReduceItemService {

	@Autowired
	private AddReduceDao addReduceDao;

	@Autowired
	private AddReduceItemDao addReduceItemDao;

	@Autowired
	private QuotationItemDao quotationItemDao;

	@Autowired
	private SystemDefineItemDao systemDefineItemDao;

	@Autowired
	private NormChangeRecordDao normChangeRecordDao;

	@Autowired
	private QuotationDao quotationDao;

	@Autowired
	private QuotationFunctionAreaDao quotationFunctionAreaDao;

	@Autowired
	private QuotationFunctionAreaItemDao quotationFunctionAreaItemDao;

	@Autowired
	private DecorationPaymentDao decorationPaymentDao;

	@Autowired
	private DecorationDao decorationDao;

	@Autowired
	private ExtensionItemDao extensionItemDao;

	@Autowired
	private SelectionItemDao selectionItemDao;

	@Autowired
	private NormoodItemDao normoodItemDao;

	@Autowired
	private NormtionDao normtionDao;

	@Autowired
	private SelectionDao selectionDao;

	@Override
	public List<AddReduceItemVO> queryAddReduceItemByAddReduceId(AddReduceVO addReduceVO) throws FLException {

		List<AddReduceItemPO> addReduceItemPOs = addReduceItemDao.queryAddReduceItem(addReduceVO.getArId());
		List<AddReduceItemVO> addReduceItemVOs = new ArrayList<AddReduceItemVO>();

		for (AddReduceItemPO addReduceItemPO : addReduceItemPOs) {
			addReduceItemVOs.add(queryAddReduceItemVO(addReduceItemPO));
		}

		return addReduceItemVOs;
	}

	@Override
	public List<AddReduceItemVO> queryAddReduceItemByAddReduceIds(List<Long> arids) throws FLException {

		List<AddReduceItemVO> addReduceItemVOs = new ArrayList<AddReduceItemVO>();

		if (arids != null && arids.size() > 0) {

			List<AddReduceItemPO> addReduceItemPOs = addReduceItemDao.queryAddReduceItem(arids);

			for (AddReduceItemPO addReduceItemPO : addReduceItemPOs) {
				addReduceItemVOs.add(queryAddReduceItemVO(addReduceItemPO));
			}
		}

		return addReduceItemVOs;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateAddReduceItem(AddReduceVO addReduceVO, AddReduceItemVO addReduceItemVO) throws FLException {

		AddReducePO addReducePO = addReduceDao.get(addReduceVO.getArId());

		if (addReducePO == null) {
			throw new FLException(140018, "增减项不存在");
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(addReducePO.getOrderId());

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		if (addReducePO.getStatus() != AddReducePO.STATUS_UNSUBMIT_INT) {
			throw new FLException(200061, "增减单状态不可操作");
		}

		if (addReducePO.getIsSalary() == AddReducePO.ISSALARY_MARKED_INT) {
			throw new FLException(200064, "增减单已开工费,不可操作");
		}

		addReducePO.ptvadvance(addReduceVO);

		QuotationFunctionAreaPO quotationFunctionAreaPO = quotationFunctionAreaDao.get(addReduceItemVO.getQuotationFunctionAreaId());

		AddReduceItemPO addReduceItemPO = null;

		Long areaId = null;

		if (addReduceItemVO.getAriId() == null) {

			if (addReduceItemVO.getType() != AddReduceItemPO.TYPE_CUSTOM_QUOTATION_INT && addReduceItemVO.getQuoteItemId() == null) {
				throw new FLException(140038, "非自定义增减项目需要引用项");
			}

			addReduceItemPO = new AddReduceItemPO();

			BeanUtil.copyProperties(addReduceItemVO, addReduceItemPO, Arrays.asList("num", "initNum"));

			if (addReduceItemVO.getQuoteItemId() != null) addReduceItemPO.setQiid(addReduceItemVO.getQuoteItemId());

			addReduceItemPO.setQuotationFunctionArea(quotationFunctionAreaPO);

			if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_QUOTATION_ITEM_INT) {
				areaId = handleQuotationItem(addReduceItemPO, quotationFunctionAreaPO.getQfaId(), quotationFunctionAreaPO.getIndex(), addReduceItemPO.getQuoteItemId(), addReduceItemVO.getNum(), 0);
			} else if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_ADD_ITEM_INT) {
				areaId = handleAddReduceItem(addReduceItemPO, addReduceItemPO.getQuoteItemId(), addReduceItemVO.getNum(), 0);
			} else if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_EXTENSION_ITEM_INT) {
				areaId = handleExtensionItem(addReduceItemPO, addReduceItemPO.getQuoteItemId(), addReduceItemVO.getNum(), 0);
			}

		} else {
			addReduceItemPO = addReduceItemDao.get(addReduceItemVO.getAriId());

			if (addReduceItemPO == null) {
				throw new FLException(140036, "增减项目不存在");
			}

			if (selectionItemDao.countSelectionItem(addReducePO.getOrderId(), addReducePO.getArId(), addReduceItemPO.getAriId()) > 0) {
				throw new FLException(200037, "存在关联选材项");
			}

			if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_QUOTATION_ITEM_INT) {
				areaId = handleQuotationItem(addReduceItemPO, quotationFunctionAreaPO.getQfaId(), quotationFunctionAreaPO.getIndex(), addReduceItemPO.getQuoteItemId(), addReduceItemVO.getNum(), addReduceItemPO.getNum());
			} else if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_ADD_ITEM_INT) {
				areaId = handleAddReduceItem(addReduceItemPO, addReduceItemPO.getQuoteItemId(), addReduceItemVO.getNum(), addReduceItemPO.getNum());
			} else if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_EXTENSION_ITEM_INT) {
				areaId = handleExtensionItem(addReduceItemPO, addReduceItemPO.getQuoteItemId(), addReduceItemVO.getNum(), addReduceItemPO.getNum());
			}
		}

		addReduceItemPO.setNum(addReduceItemVO.getNum());
		addReduceItemPO.setInitnum(addReduceItemVO.getNum());

		handleDecorationPayment(addReducePO);

		addReduceItemDao.saveOrUpdate(addReduceItemPO);

		addSelectionItem(addReducePO, addReduceItemPO, areaId);

		addReduceDao.update(addReducePO);

		addReduceItemVO.setAriId(addReduceItemPO.getAriId());

		return 0;
	}

	// 换绑增减项明细行关联报价项(换规格): 同版本+同项目兄弟项, 工程量/位置不动, 价格随新规格刷新; 变更记录受控(operation through=0, 45号SQL)
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateAddReduceItemForFormat(AddReduceVO addReduceVO, AddReduceItemVO addReduceItemVO, String userId) throws FLException {

		AddReducePO addReducePO = addReduceDao.get(addReduceVO.getArId());

		if (addReducePO == null) {
			throw new FLException(140018, "增减项不存在");
		}

		if (addReducePO.getStatus() != AddReducePO.STATUS_UNSUBMIT_INT) {
			throw new FLException(200061, "增减单状态不可操作");
		}

		if (addReducePO.getIsSalary() == AddReducePO.ISSALARY_MARKED_INT) {
			throw new FLException(200064, "增减单已开工费,不可操作");
		}

		AddReduceItemPO addReduceItemPO = addReduceItemDao.get(addReduceItemVO.getAriId());

		if (addReduceItemPO == null) {
			throw new FLException(140036, "增减项目不存在");
		}

		if (selectionItemDao.countSelectionItem(addReducePO.getOrderId(), addReducePO.getArId(), addReduceItemPO.getAriId()) > 0) {
			throw new FLException(200037, "存在关联选材项");
		}

		long oldQiid = addReduceItemPO.getQiid();
		long targetQiid = addReduceItemVO.getQuotationItemId();

		QuotationItemPO oldItemPO = oldQiid > 0 ? quotationItemDao.get(oldQiid) : null;
		QuotationItemPO targetItemPO = quotationItemDao.get(targetQiid);

		if (oldItemPO == null || targetItemPO == null || targetItemPO.getStatus() != QuotationItemPO.STATUS_ENABLE_INT) {
			throw new FLException(200013, "报价项不存在");
		}

		if (targetQiid == oldQiid) {
			return 0;
		}

		// 同项目校验(quotationCtem关联, 任一侧未挂项目/qcid<=0 无关联数据按不一致拦截)
		if (oldItemPO.getQuotationCtem() == null || targetItemPO.getQuotationCtem() == null || oldItemPO.getQuotationCtem().getQcid() <= 0 || targetItemPO.getQuotationCtem().getQcid() <= 0 || oldItemPO.getQuotationCtem().getQcid() != targetItemPO.getQuotationCtem().getQcid()) {
			throw new FLException(200073, "报价项与原项目不一致");
		}

		// 同版本校验(目标项须与原引用项同版本)
		if (targetItemPO.getQuotationVersion() == null || oldItemPO.getQuotationVersion() == null || !targetItemPO.getQuotationVersion().getNo().equals(oldItemPO.getQuotationVersion().getNo())) {
			throw new FLException(200081, "报价项版本与原报价项版本不一致");
		}

		// 换绑引用+快照随新规格刷新(qiid=quoteItemId镜像, num/initnum/index/subtype/content不动)
		addReduceItemPO.setQiid(targetItemPO.getQiid());
		addReduceItemPO.setQuoteItemId(targetItemPO.getQiid());
		addReduceItemPO.setItemName(targetItemPO.getName());
		addReduceItemPO.setMeasurementUnit(targetItemPO.getMeasurementUnit().getName());
		addReduceItemPO.setWorkType(targetItemPO.getWorkType().getName());
		addReduceItemPO.setUnitPrice(targetItemPO.getUnitPrice());
		addReduceItemPO.setAddPrice(targetItemPO.getAddPrice());
		addReduceItemPO.setSubPrice(targetItemPO.getSubPrice());
		addReduceItemPO.setDiscount(targetItemPO.getDiscount());

		addReduceItemDao.update(addReduceItemPO);

		addReducePO.ptvadvance(addReduceVO);

		handleDecorationPayment(addReducePO);

		addReduceDao.update(addReducePO);

		// 变更记录: 增减项明细行换绑报价项(换规格)
		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_ADDREDUCEITEM_QIID_INT, NormChangeRecordPO.CHANGETYPE_UPDATE_INT, userId).refId(addReduceItemPO.getAriId()).refNo(targetItemPO.getName()).before(String.format("规格: qiid=%d qfid=%d %s 单价%d", oldItemPO.getQiid(), oldItemPO.getQfid(), oldItemPO.getName(), oldItemPO.getUnitPrice())).after(String.format("规格: qiid=%d qfid=%d %s 单价%d", targetItemPO.getQiid(), targetItemPO.getQfid(), targetItemPO.getName(), targetItemPO.getUnitPrice())));

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateAddReduceItemForAdvance(AddReduceVO addReduceVO, AddReduceItemVO addReduceItemVO) throws FLException {

		AddReducePO addReducePO = addReduceDao.get(addReduceVO.getArId());

		if (addReducePO == null) {
			throw new FLException(140018, "增减项不存在");
		}

		if (addReducePO.getIsSalary() == AddReducePO.ISSALARY_MARKED_INT) {
			throw new FLException(200064, "增减单已开工费,不可操作");
		}

		AddReduceItemPO addReduceItemPO = addReduceItemDao.get(addReduceItemVO.getAriId());

		if (addReduceItemPO == null) {
			throw new FLException(140036, "增减项目不存在");
		}

		addReducePO.setUncalPrice(addReduceVO.getUncalPrice());
		addReducePO.setCalPrice(addReduceVO.getCalPrice());

		addReduceItemPO.setDiscount(addReduceItemVO.getDiscount());

		addReduceItemDao.update(addReduceItemPO);
		addReduceDao.update(addReducePO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateAddReduceItemForIndex(List<AddReduceItemVO> addReduceItemVOs) throws FLException {

		for (AddReduceItemVO addReduceItemVO : addReduceItemVOs) {

			AddReduceItemPO addReduceItemPO = addReduceItemDao.get(addReduceItemVO.getAriId());

			if (addReduceItemPO == null) {
				throw new FLException(140036, "增减项目不存在");
			}

			AddReducePO addReducePO = addReduceDao.get(addReduceItemPO.getArId());

			if (addReducePO == null) {
				throw new FLException(200060, "增减单不存在");
			}

			if (addReducePO.getIsSalary() == AddReducePO.ISSALARY_MARKED_INT) {
				throw new FLException(200064, "增减单已开工费,不可操作");
			}

			addReduceItemDao.updateAddReduceItemForIndex(addReduceItemVO.getAriId(), addReduceItemVO.getIndex());
		}

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteAddReduceItem(AddReduceVO addReduceVO, AddReduceItemVO addReduceItemVO, String userId) throws FLException {

		AddReducePO addReducePO = addReduceDao.get(addReduceVO.getArId());

		if (addReducePO == null) {
			throw new FLException(140018, "增减项不存在");
		}

		if (addReducePO.getStatus() != AddReducePO.STATUS_UNSUBMIT_INT) {
			throw new FLException(200061, "增减单状态不可操作");
		}

		if (addReducePO.getIsSalary() == AddReducePO.ISSALARY_MARKED_INT) {
			throw new FLException(200064, "增减单已开工费,不可操作");
		}

		QuotationPO quotationPO = quotationDao.queryQuotationForDefaultByOrderId(addReducePO.getOrderId());

		if (quotationPO == null) {
			throw new FLException(200003, "报价不存在");
		}

		AddReduceItemPO addReduceItemPO = addReduceItemDao.get(addReduceItemVO.getAriId());

		if (addReduceItemPO == null) {
			throw new FLException(140036, "增减项目不存在");
		}

		if (selectionItemDao.countSelectionItem(addReducePO.getOrderId(), addReducePO.getArId(), addReduceItemPO.getAriId()) > 0) {
			throw new FLException(200037, "存在关联选材项");
		}

		QuotationFunctionAreaPO quotationFunctionAreaPO = quotationFunctionAreaDao.get(addReduceItemPO.getQuotationFunctionArea().getQfaId());

		if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_QUOTATION_ITEM_INT) {
			handleQuotationItem(addReduceItemPO, quotationFunctionAreaPO.getQfaId(), quotationFunctionAreaPO.getIndex(), addReduceItemPO.getQuoteItemId(), 0, addReduceItemPO.getNum());
		} else if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_ADD_ITEM_INT) {
			handleAddReduceItem(addReduceItemPO, addReduceItemPO.getQuoteItemId(), 0, addReduceItemPO.getNum());
		} else if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_EXTENSION_ITEM_INT) {
			handleExtensionItem(addReduceItemPO, addReduceItemPO.getQuoteItemId(), 0, addReduceItemPO.getNum());
		}

		addReducePO.ptvadvance(addReduceVO);

		handleDecorationPayment(addReducePO);

		normoodItemDao.deleteNormoodItem(resolveIndex(quotationPO), quotationPO.getQid(), addReducePO.getArId(), addReduceItemPO.getAriId(), NormoodItemPO.TYPE_ADDCUT_INT);

		addReduceItemDao.delete(addReduceItemPO);
		addReduceDao.update(addReducePO);

		// 变更记录: 增减明细删除(连带删下定材行+回滚数量+重算款项)
		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_ADDREDUCE_DELETE_INT, NormChangeRecordPO.CHANGETYPE_DELETE_INT, userId)
				.orderId(addReducePO.getOrderId()).qid(quotationPO.getQid()).refId(addReduceItemPO.getAriId()).refNo(addReduceItemPO.getItemName())
				.before(String.format("项目: %s, 数量: %s", addReduceItemPO.getItemName(), addReduceItemPO.getNum()))
				.comment("连带: 回滚数量+删下定材(TYPE_ADDCUT)+重算款项"));

		return 0;
	}

	private Long handleQuotationItem(AddReduceItemPO addReduceItemPO, long quotationFunctionAreaId, short index, long quotationItemId, int vonum, int ponum) throws FLException {

		QuotationFunctionAreaItemPO quotationFunctionAreaItemPO = quotationFunctionAreaItemDao.queryQuotationFunctionAreaItemByQfaiId(QuotationFunctionAreaItemPO.factoryToClazz(quotationFunctionAreaId, index), quotationItemId);

		if (quotationFunctionAreaItemPO == null) {
			throw new FLException(200013, "报价项不存在");
		}

		int quotationFunctionAreaItemNum = quotationFunctionAreaItemPO.getNum();
		int _diff = Arith.sub(vonum, ponum);

		if (_diff > 0 && quotationFunctionAreaItemNum < _diff) {
			throw new FLException(140039, "减项工程量大于引用项目");
		}

		quotationFunctionAreaItemPO.setNum(Arith.add(quotationFunctionAreaItemNum, Arith.sub(ponum, vonum)));

		quotationFunctionAreaItemDao.update(quotationFunctionAreaItemPO);

		if (quotationFunctionAreaItemPO.getQuotationItem() != null) {
			addReduceItemPO.setQiid(quotationFunctionAreaItemPO.getQuotationItem().getQiid());
		}

		return quotationFunctionAreaItemPO.getQuotationFunctionArea().getQfaId();
	}

	private Long handleAddReduceItem(AddReduceItemPO addReduceItemPO, long quotationItemId, int vonum, int ponum) throws FLException {

		AddReduceItemPO _addReduceItemPO = addReduceItemDao.get(quotationItemId);

		if (_addReduceItemPO == null) {
			throw new FLException(140036, "增减项目不存在");
		}

		int _addReduceItemNum = _addReduceItemPO.getNum();
		int _diff = Arith.sub(vonum, ponum);

		if (_diff > 0 && _addReduceItemNum < _diff) {
			throw new FLException(140039, "减项工程量大于引用项目");
		}

		_addReduceItemPO.setNum(Arith.add(_addReduceItemNum, Arith.sub(ponum, vonum)));

		addReduceItemDao.update(_addReduceItemPO);

		addReduceItemPO.setQiid(_addReduceItemPO.getQiid());

		return _addReduceItemPO.getArId();
	}

	private Long handleExtensionItem(AddReduceItemPO addReduceItemPO, long quotationItemId, int vonum, int ponum) throws FLException {

		ExtensionItemPO _extensionItemPO = extensionItemDao.get(quotationItemId);

		if (_extensionItemPO == null) {
			throw new FLException(140036, "增减项目不存在");
		}

		int _extensionItemNum = _extensionItemPO.getNum();
		int _diff = Arith.sub(vonum, ponum);

		if (_diff > 0 && _extensionItemNum < _diff) {
			throw new FLException(140039, "减项工程量大于引用项目");
		}

		_extensionItemPO.setNum(Arith.add(_extensionItemNum, Arith.sub(ponum, vonum)));

		extensionItemDao.update(_extensionItemPO);

		addReduceItemPO.setQiid(_extensionItemPO.getQiid());

		return _extensionItemPO.getEid();
	}

	private int handleDecorationPayment(AddReducePO addReducePO) throws FLException {

		DecorationPaymentPO decorationPaymentPO = decorationPaymentDao.get(addReducePO.getDpId());

		if (decorationPaymentPO == null) return 0;

		if (decorationPaymentPO.getPaymentStatus() != DecorationPaymentPO.PAYMENTSTATUS_UNPAY_INT) {
			throw new FLException(140099, "当前增减项款项状态不可操作");
		}

		decorationPaymentPO.setReferMoney(Arith.mul(Arith.div(addReducePO.getTotal(), 1000000), 1000000));

		decorationPaymentDao.update(decorationPaymentPO);

		return 0;
	}

	private void addSelectionItem(AddReducePO addReducePO, AddReduceItemPO addReduceItemPO, Long areaId) throws FLException {

		if (addReducePO.getType() == 0) return;

		SelectionItemPO querySelectionItem = null;

		if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_QUOTATION_ITEM_INT) {
			querySelectionItem = selectionItemDao.querySelectionItem(addReducePO.getOrderId(), areaId, addReduceItemPO.getQuoteItemId(), SelectionItemPO.TYPE_QUOTATION_SHORT);
		} else if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_ADD_ITEM_INT) {
			querySelectionItem = selectionItemDao.querySelectionItem(addReducePO.getOrderId(), areaId, addReduceItemPO.getQuoteItemId(), Arrays.asList(SelectionItemPO.TYPE_ADDITEM_SHORT, SelectionItemPO.TYPE_ADDITEM_DOWN_SHORT, SelectionItemPO.TYPE_ADDITEM_ADVANCE_SHORT));
		} else if (addReduceItemPO.getType() == AddReduceItemPO.TYPE_EXTENSION_ITEM_INT) {
			querySelectionItem = selectionItemDao.querySelectionItem(addReducePO.getOrderId(), areaId, addReduceItemPO.getQuoteItemId(), SelectionItemPO.TYPE_EXTENSIONADD_SHORT);
		}

		if (querySelectionItem == null) return;

		int num = addReduceItemPO.getNum();

		if (num > querySelectionItem.getNum()) {
			throw new FLException(140039, "减项工程量大于引用项目");
		}

		QuotationItemPO quotationItemPO = quotationItemDao.get(addReduceItemPO.getQiid());

		if (quotationItemPO == null) {
			throw new FLException(200013, "报价项不存在");
		}

		long gid = querySelectionItem.getGoods().getGid();

		SelectionItemPO selectionItemPO = new SelectionItemPO(new GoodsPO(gid));

		BeanUtil.copyProperties(querySelectionItem, selectionItemPO, Arrays.asList("siid", "goods", "traner", "checker", "confirmer", "balancer", "finish"));

		QuotationFunctionAreaPO quotationFunctionAreaPO = quotationFunctionAreaDao.get(addReduceItemPO.getQuotationFunctionArea().getQfaId());

		selectionItemPO.setAreaName(quotationFunctionAreaPO.getFunctionAreaName());
		selectionItemPO.setAreaId(addReducePO.getArId());
		selectionItemPO.setQuoteId(addReduceItemPO.getAriId());
		selectionItemPO.setType(SelectionItemPO.TYPE_MINUSITEM_SHORT);
		selectionItemPO.setStatus(SelectionItemPO.STATUS_INIT_SHORT);
		selectionItemPO.setNum(num);
		selectionItemPO.setInitNum(num);
		selectionItemPO.setPreprice(quotationItemPO.getUnitPrice());
		selectionItemPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));

		selectionItemDao.save(selectionItemPO);

		SelectionPO selectionPO = selectionDao.get(querySelectionItem.getSid());

		int price = Arith.mul(querySelectionItem.getPostprice(), num);
		long newAddReduceMinusTotal = Arith.add(selectionPO.getAddReduceMinusTotal(), price);
		long newTotal = Arith.sub(selectionPO.getTotal(), price);

		selectionPO.setTotal(newTotal);
		selectionPO.setAddReduceMinusTotal(newAddReduceMinusTotal);

		selectionDao.update(selectionPO);
	}

	private AddReduceItemVO queryAddReduceItemVO(AddReduceItemPO addReduceItemPO) throws FLException {

		AddReduceItemVO addReduceItemVO = addReduceItemPO.ptv(new AddReduceItemVO());

		short addReduceItemType = addReduceItemPO.getType();

		if (addReduceItemType == AddReduceItemPO.TYPE_COMMON_QUOTATION_INT) {
			QuotationItemPO quotationItemPO = quotationItemDao.get(addReduceItemPO.getQuoteItemId());

			if (quotationItemPO != null) {
				addReduceItemVO.setContent(quotationItemPO.getComment());
			}
		} else if (addReduceItemType == AddReduceItemPO.TYPE_SYSTEM_QUOTATION_INT) {
			SystemDefineItemPO systemDefineItemPO = systemDefineItemDao.get(addReduceItemPO.getQuoteItemId());

			if (systemDefineItemPO != null) {
				addReduceItemVO.setContent(systemDefineItemPO.getComment());
			}
		} else if (addReduceItemType == AddReduceItemPO.TYPE_QUOTATION_ITEM_INT) {

			QuotationFunctionAreaPO quotationFunctionAreaPO = addReduceItemPO.getQuotationFunctionArea() != null ? quotationFunctionAreaDao.get(addReduceItemPO.getQuotationFunctionArea().getQfaId()) : null;

			if (quotationFunctionAreaPO != null) {
				QuotationFunctionAreaItemPO quotationFunctionAreaItemPO = quotationFunctionAreaItemDao.queryQuotationFunctionAreaItemByQfaiId(QuotationFunctionAreaItemPO.factoryToClazz(quotationFunctionAreaPO.getQfaId(), quotationFunctionAreaPO.getIndex()), addReduceItemPO.getQuoteItemId());

				if (quotationFunctionAreaItemPO != null) {
					if (quotationFunctionAreaItemPO.getQuotationItem() != null) {
						addReduceItemVO.setContent(quotationFunctionAreaItemPO.getQuotationItem().getComment());
						addReduceItemVO.setQuotationItemId(quotationFunctionAreaItemPO.getQuotationItem().getQiid());
					} else {
						addReduceItemVO.setContent(quotationFunctionAreaItemPO.getContent());
					}
				} else {
					addReduceItemVO.setContent("报价项已被删除");
				}
			} else {
				addReduceItemVO.setContent("报价项已被删除");
			}
		} else if (addReduceItemType == AddReduceItemPO.TYPE_ADD_ITEM_INT) {

			AddReduceItemPO _addReduceItemPO = addReduceItemDao.get(addReduceItemPO.getQuoteItemId());

			if (_addReduceItemPO != null) {
				addReduceItemVO.setQuotationItemId(_addReduceItemPO.getQuoteItemId());
			}
		} else if (addReduceItemType == AddReduceItemPO.TYPE_EXTENSION_ITEM_INT) {

			ExtensionItemPO extensionItemPO = extensionItemDao.get(addReduceItemPO.getQuoteItemId());

			if (extensionItemPO != null) {
				addReduceItemVO.setContent(extensionItemPO.getContent());
				addReduceItemVO.setQuotationItemId(extensionItemPO.getQuoteItemId());
			}
		}

		return addReduceItemVO;
	}

	/**
	 * 分表路由解析: 装修单 → normtion.index。normtion 不存在按 0(原表)处理。
	 */
	private int resolveIndex(QuotationPO quotationPO) {

		NormtionPO normtionPO = normtionDao.queryNormtion(quotationPO.getOrderId(), quotationPO.getQid());

		return normtionPO == null ? 0 : normtionPO.getIndex();
	}
}

package com.fanglin.quotation.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.data.common.dao.ConstructionNodeDao;
import com.fanglin.data.common.vo.ConstructionNodeVO;
import com.fanglin.data.po.ConstructionNodePO;
import com.fanglin.quotation.dao.NormChangeRecordDao;
import com.fanglin.quotation.dao.NormtimeItemDao;
import com.fanglin.quotation.dao.QuotationDao;
import com.fanglin.quotation.po.NormChangeRecordPO;
import com.fanglin.quotation.po.NormtimeItemPO;
import com.fanglin.quotation.po.QuotationPO;
import com.fanglin.quotation.service.NormtimeItemService;
import com.fanglin.quotation.service.NormtionService;
import com.fanglin.quotation.vo.NormtimeItemVO;
import com.fanglin.quotation.vo.NormtionVO;
import com.fanglin.utils.BeanUtil;

@Service("normtimeItemService")
@Transactional(readOnly = true)
public class NormtimeItemServiceImpl implements NormtimeItemService {

	@Autowired
	private NormtimeItemDao normtimeItemDao;

	@Autowired
	private QuotationDao quotationDao;

	@Autowired
	private NormtionService normtionService;

	@Autowired
	private ConstructionNodeDao constructionNodeDao;

	@Autowired
	private NormChangeRecordDao normChangeRecordDao;

	@Override
	public List<NormtimeItemVO> queryNormtimeItem(NormtimeItemVO normtimeItem) {

		List<NormtimeItemPO> normtimeItemPOs = normtimeItemDao.queryNormtimeItem(normtimeItem.getQid());
		List<NormtimeItemVO> normtimeItemVOs = new ArrayList<NormtimeItemVO>();

		for (NormtimeItemPO normtimeItemPO : normtimeItemPOs) {

			normtimeItem = new NormtimeItemVO(new ConstructionNodeVO());

			BeanUtil.copyProperties(normtimeItemPO, normtimeItem, Arrays.asList("constructionNode"));
			BeanUtil.copyPropertie(normtimeItemPO.getConstructionNode(), normtimeItem.getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

			normtimeItemVOs.add(normtimeItem);
		}

		return normtimeItemVOs;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addNormtimeItem(NormtionVO normtionVO, NormtimeItemVO normtimeItemVO, String userId) throws FLException {

		QuotationPO quotationPO = checkQuotationForStatusByEnabled(normtionVO.getQid());

		// 有明细必有单据头: 没有则新建(幂等)
		normtionService.addNormtion(new NormtionVO(quotationPO.getOrderId(), quotationPO.getQid()), userId);

		NormtimeItemPO normtimeItemPO = new NormtimeItemPO();

		normtimeItemPO.setQid(quotationPO.getQid());

		ConstructionNodePO constructionNodePO = constructionNodeDao.get(normtimeItemVO.getConstructionNode().getCnid());

		normtimeItemPO.setConstructionNode(constructionNodePO);

		// 名称/单位兜底: 拆单页弹窗没有这两项, 名称取施工节点, 单位落空串(与addNormriceItem一致)
		normtimeItemPO.setName(normtimeItemVO.getName() == null && constructionNodePO != null ? constructionNodePO.getName() : normtimeItemVO.getName());
		normtimeItemPO.setUnit(normtimeItemVO.getUnit() == null ? "" : normtimeItemVO.getUnit());
		normtimeItemPO.setNum(normtimeItemVO.getNum());
		normtimeItemPO.setTrannum(normtimeItemVO.getTrannum());
		normtimeItemPO.setWorkdays(normtimeItemVO.getWorkdays());

		normtimeItemPO.setType(NormtimeItemPO.TYPE_QUOTA_INT);
		normtimeItemPO.setNormtype(NormtimeItemPO.NORMTYPE_WORKDAYS_INT);
		normtimeItemPO.setAtttype(NormtimeItemPO.ATTTYPE_COLLECTION_INT);

		// 归属(2026-12-22): 照addNormoodItem/addNormriceItem家法, 支持挂功能区(areald)或来源行(quoteld), 不传=附加项区
		normtimeItemPO.setAreald(normtimeItemVO.getAreald() == null ? 0 : normtimeItemVO.getAreald());
		normtimeItemPO.setQuoteld(normtimeItemVO.getQuoteld() == null ? 0 : normtimeItemVO.getQuoteld());

		normtimeItemDao.save(normtimeItemPO);

		normtimeItemVO.setConstructionNode(new ConstructionNodeVO());

		BeanUtil.copyProperties(normtimeItemPO, normtimeItemVO, Arrays.asList("constructionNode"));
		BeanUtil.copyPropertie(normtimeItemPO.getConstructionNode(), normtimeItemVO.getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteNormtimeItem(NormtionVO normtionVO, NormtimeItemVO normtimeItemVO) throws FLException {

		NormtimeItemPO normtimeItemPO = normtimeItemDao.get(normtimeItemVO.getNtiid());

		if (normtimeItemPO == null) {
			return 0;
		}

		normtionService.checkLocked(normtimeItemPO.getQid(), normtimeItemPO.getType());

		// 仅"待确认"状态允许删除, 已确认的工时不能删除(与deleteNormriceItem一致)
		if (normtimeItemPO.getStatus() != NormtimeItemPO.STATUS_INIT_INT) {
			throw new FLException(200063, "附加项状态不可操作");
		}

		checkQuotationForStatusByEnabled(normtimeItemPO.getQid());

		normtimeItemDao.delete(normtimeItemPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateNormtimeItemForNum(NormtimeItemVO normtimeItemVO, String userId) throws FLException {

		NormtimeItemPO normtimeItemPO = normtimeItemDao.get(normtimeItemVO.getNtiid());

		if (normtimeItemPO == null) {
			return 0;
		}

		normtionService.checkLocked(normtimeItemPO.getQid(), normtimeItemPO.getType());

		if (normtimeItemPO.getStatus() == NormtimeItemPO.STATUS_DISABLED_INT) {
			throw new FLException(200137, "定额明细状态不可操作");
		}

		QuotationPO quotationPO = checkQuotationForStatusByEnabled(normtimeItemPO.getQid());

		Integer oldNum = normtimeItemPO.getNum();

		normtimeItemPO.setNum(normtimeItemVO.getNum());

		normtimeItemDao.update(normtimeItemPO);

		// 变更记录: 工时项数量修改
		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMTIMEITEM_NUM_INT, NormChangeRecordPO.CHANGETYPE_UPDATE_INT, userId)
				.orderId(quotationPO.getOrderId()).qid(normtimeItemPO.getQid()).refId(normtimeItemPO.getNtiid()).refNo(normtimeItemPO.getName())
				.before(String.format("数量: %s", oldNum))
				.after(String.format("数量: %s", normtimeItemVO.getNum())));

		return 0;
	}

	private QuotationPO checkQuotationForStatusByEnabled(long qid) throws FLException {

		QuotationPO quotationPO = quotationDao.get(qid);

		if (quotationPO == null) {
			throw new FLException(200003, "报价不存在");
		}

		return quotationPO;
	}
}

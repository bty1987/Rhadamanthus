/**
 * @File Name		: QuotationFunctionAreaServiceImpl.java
 * @Package   	: com.fanglin.quotation.service.impl
 * @Version		: 1.0
 * @Date			: 2016-6-6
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

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.data.common.vo.ConstructionNodeVO;
import com.fanglin.data.material.vo.NoodsVO;
import com.fanglin.data.po.ConstructionNodePO;
import com.fanglin.data.po.QuotationVersionPO;
import com.fanglin.data.po.NoodsPO;
import com.fanglin.data.po.NormoodPO;
import com.fanglin.data.po.NormricePO;
import com.fanglin.data.po.NormtimePO;
import com.fanglin.data.quotation.vo.NormoodVO;
import com.fanglin.data.quotation.vo.NormriceVO;
import com.fanglin.data.quotation.vo.NormtimeVO;
import com.fanglin.decoration.vo.DecorationVO;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.vo.UserBaseVO;
import com.fanglin.quotation.dao.AddReduceDao;
import com.fanglin.quotation.dao.ExtensionDao;
import com.fanglin.quotation.dao.NormChangeRecordDao;
import com.fanglin.quotation.dao.NormoodItemDao;
import com.fanglin.quotation.dao.NormriceItemDao;
import com.fanglin.quotation.dao.NormtimeItemDao;
import com.fanglin.quotation.dao.NormtionDao;
import com.fanglin.quotation.dao.QuotationDao;
import com.fanglin.quotation.dao.QuotationFunctionAreaDao;
import com.fanglin.quotation.dao.QuotationNormoodDao;
import com.fanglin.quotation.dao.QuotationNormriceDao;
import com.fanglin.quotation.dao.QuotationNormtimeDao;
import com.fanglin.quotation.po.AddReduceItemPO;
import com.fanglin.quotation.po.AddReducePO;
import com.fanglin.quotation.po.ExtensionItemPO;
import com.fanglin.quotation.po.ExtensionPO;
import com.fanglin.quotation.po.NormChangeRecordPO;
import com.fanglin.quotation.po.NormoodItemPO;
import com.fanglin.quotation.po.NormriceItemPO;
import com.fanglin.quotation.po.NormtimeItemPO;
import com.fanglin.quotation.po.NormtionDO;
import com.fanglin.quotation.po.NormtionPO;
import com.fanglin.quotation.po.QuotationFunctionAreaItemAO;
import com.fanglin.quotation.po.QuotationFunctionAreaItemMO;
import com.fanglin.quotation.po.QuotationFunctionAreaPO;
import com.fanglin.quotation.po.QuotationPO;
import com.fanglin.quotation.service.NormtionService;
import com.fanglin.quotation.vo.AddReduceItemVO;
import com.fanglin.quotation.vo.AddReduceVO;
import com.fanglin.quotation.vo.ExtensionItemVO;
import com.fanglin.quotation.vo.ExtensionVO;
import com.fanglin.quotation.vo.NormtionVO;
import com.fanglin.quotation.vo.QuotationFunctionAreaItemVO;
import com.fanglin.quotation.vo.QuotationFunctionAreaVO;
import com.fanglin.quotation.vo.QuotationVO;
import com.fanglin.system.dao.SystemConfigDao;
import com.fanglin.system.po.SystemConfigPO;
import com.fanglin.utils.Arith;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.Paging;

@Service("normtionService")
@Transactional(readOnly = true)
public class NormtionServiceImpl implements NormtionService {

	// 定额明细类别: 工费/材料/工时
	private static final String ITEMTYPE_RICE_STR = "rice";

	private static final String ITEMTYPE_OOD_STR = "ood";

	private static final String ITEMTYPE_TIME_STR = "time";

	private static final Logger logger = LoggerFactory.getLogger(NormtionServiceImpl.class);

	@Autowired
	private QuotationNormoodDao quotationNormoodDao;

	@Autowired
	private QuotationNormriceDao quotationNormriceDao;

	@Autowired
	private QuotationDao quotationDao;

	@Autowired
	private QuotationFunctionAreaDao quotationFunctionAreaDao;

	@Autowired
	private ExtensionDao extensionDao;

	@Autowired
	private AddReduceDao addReduceDao;

	@Autowired
	private NormtionDao normtionDao;

	@Autowired
	private NormChangeRecordDao normChangeRecordDao;

	@Autowired
	private UserDao userDao;

	@Autowired
	private NormoodItemDao normoodItemDao;

	@Autowired
	private NormriceItemDao normriceItemDao;

	@Autowired
	private NormtimeItemDao normtimeItemDao;

	@Autowired
	private QuotationNormtimeDao quotationNormtimeDao;

	@Autowired
	private SystemConfigDao systemConfigDao;

	@Autowired
	private DecorationDao decorationDao;

	@Override
	public void pageNormtion(Paging paging, List<Filter> filters, Integer company) throws FLException {

		List<NormtionDO> normtionDOs = normtionDao.pageNormtion(paging, filters, company);

		List<NormtionVO> normtionVOs = new ArrayList<NormtionVO>();

		for (NormtionDO normtionDO : normtionDOs) {

			NormtionVO normtionVO = new NormtionVO(new DecorationVO(), new UserBaseVO());

			normtionVO.getDecoration().setSupervisor(new UserBaseVO());

			BeanUtil.copyPropertie(normtionDO, normtionVO, Arrays.asList("decoration", "creater"));

			BeanUtil.copyProperties(normtionDO.getCreater(), normtionVO.getCreater(), Arrays.asList("duty", "dept", "role"));

			normtionDO.getDecoration().ptvcascade(normtionVO.getDecoration(), true);

			normtionVOs.add(normtionVO);
		}
		paging.setData(normtionVOs);

	}

	@Override
	public List<QuotationFunctionAreaVO> queryQuotationNormood(QuotationVO quotationVO) throws FLException {

		List<QuotationFunctionAreaPO> QuotationFunctionAreaPOs = quotationFunctionAreaDao.queryQuotationFunctionAreaByQuotationId(quotationVO.getQid());
		List<QuotationFunctionAreaVO> quotationFunctionAreaVOs = new ArrayList<QuotationFunctionAreaVO>();

		for (QuotationFunctionAreaPO quotationFunctionAreaPO : QuotationFunctionAreaPOs) {

			QuotationFunctionAreaVO quotationFunctionAreaVO = new QuotationFunctionAreaVO();

			BeanUtil.copyProperties(quotationFunctionAreaPO, quotationFunctionAreaVO);

			List<QuotationFunctionAreaItemVO> quotationFunctionAreaItemVOs = new ArrayList<QuotationFunctionAreaItemVO>();
			List<?> quotationFunctionAreaItemAOs = quotationNormoodDao.queryQuotationFunctionAreaItem(quotationFunctionAreaPO.getIndex(), quotationFunctionAreaPO.getQfaId());

			for (Object quotationFunctionAreaItemAO : quotationFunctionAreaItemAOs) {

				Object[] data = (Object[]) quotationFunctionAreaItemAO;

				QuotationFunctionAreaItemAO item = (QuotationFunctionAreaItemAO) data[0];
				NormoodPO normoodPO = (NormoodPO) data[1];
				NoodsPO noodsPO = (NoodsPO) data[2];

				QuotationFunctionAreaItemVO quotationFunctionAreaItemVO = new QuotationFunctionAreaItemVO(new NormoodVO(new NoodsVO(), null));

				BeanUtil.copyProperties(item, quotationFunctionAreaItemVO, Arrays.asList("normood", "normrice"));

				BeanUtil.copyProperties(normoodPO, quotationFunctionAreaItemVO.getNormood(), Arrays.asList("noods", "quotationItem"));
				BeanUtil.copyProperties(noodsPO, quotationFunctionAreaItemVO.getNormood().getNoods(), Arrays.asList("quotationItem"));

				quotationFunctionAreaItemVO.setQuotationFunctionAreaId(quotationFunctionAreaPO.getQfaId());

				quotationFunctionAreaItemVOs.add(quotationFunctionAreaItemVO);
			}

			quotationFunctionAreaVO.setQuotationFunctionAreaItems(quotationFunctionAreaItemVOs);

			quotationFunctionAreaVOs.add(quotationFunctionAreaVO);
		}

		return quotationFunctionAreaVOs;
	}

	@Override
	public List<ExtensionVO> queryExtensionNormood(ExtensionVO extensionVO) throws FLException {

		List<ExtensionPO> extensionPOs = extensionDao.queryExtensionByOrderId(extensionVO.getOrderId());
		List<ExtensionVO> extensionVOs = new ArrayList<ExtensionVO>();

		for (ExtensionPO extensionPO : extensionPOs) {

			extensionVO = new ExtensionVO();

			BeanUtil.copyPropertie(extensionPO, extensionVO, Arrays.asList("creater"));

			List<ExtensionItemVO> extensionItemVOs = new ArrayList<ExtensionItemVO>();
			List<?> extensionItemAOs = quotationNormoodDao.queryExtensionItem(extensionPO.getEid());

			for (Object extensionItemAO : extensionItemAOs) {

				Object[] data = (Object[]) extensionItemAO;

				ExtensionItemPO extensionItemPO = (ExtensionItemPO) data[0];
				NormoodPO normoodPO = (NormoodPO) data[1];
				NoodsPO noodsPO = (NoodsPO) data[2];

				ExtensionItemVO extensionItemVO = new ExtensionItemVO(new NormoodVO(new NoodsVO(), null));

				BeanUtil.copyProperties(extensionItemPO, extensionItemVO, Arrays.asList("quotationFunctionArea"));

				BeanUtil.copyProperties(normoodPO, extensionItemVO.getNormood(), Arrays.asList("noods", "quotationItem"));
				BeanUtil.copyProperties(noodsPO, extensionItemVO.getNormood().getNoods(), Arrays.asList("quotationItem"));

				extensionItemVO.setQuotationFunctionAreaId(extensionItemPO.getQuotationFunctionArea().getQfaId());
				extensionItemVO.setQuotationFunctionAreaName(extensionItemPO.getQuotationFunctionArea().getFunctionAreaName());

				extensionItemVOs.add(extensionItemVO);
			}

			extensionVO.setExtensionItems(extensionItemVOs);

			extensionVOs.add(extensionVO);
		}

		return extensionVOs;
	}

	@Override
	public List<AddReduceVO> queryAddReduceNormood(AddReduceVO addReduceVO) throws FLException {

		List<AddReducePO> addReducePOs = addReduceDao.queryAddReduceByOrderId(addReduceVO.getOrderId());
		List<AddReduceVO> addReduceVOs = new ArrayList<AddReduceVO>();

		for (AddReducePO addReducePO : addReducePOs) {

			addReduceVO = new AddReduceVO();

			BeanUtil.copyPropertie(addReducePO, addReduceVO, Arrays.asList("creater", "constructionNode"));

			List<AddReduceItemVO> addReduceItemVOs = new ArrayList<AddReduceItemVO>();
			List<?> addReduceItemAOs = quotationNormoodDao.queryAddReduceItem(addReducePO.getArId());

			for (Object addReduceItemAO : addReduceItemAOs) {

				Object[] data = (Object[]) addReduceItemAO;

				AddReduceItemPO addReduceItemPO = (AddReduceItemPO) data[0];
				NormoodPO normoodPO = (NormoodPO) data[1];
				NoodsPO noodsPO = (NoodsPO) data[2];

				AddReduceItemVO addReduceItemVO = new AddReduceItemVO(new NormoodVO(new NoodsVO(), null));

				BeanUtil.copyProperties(addReduceItemPO, addReduceItemVO);

				BeanUtil.copyProperties(normoodPO, addReduceItemVO.getNormood(), Arrays.asList("noods", "quotationItem"));
				BeanUtil.copyProperties(noodsPO, addReduceItemVO.getNormood().getNoods(), Arrays.asList("quotationItem"));

				addReduceItemVO.setQuotationFunctionAreaId(addReduceItemPO.getQuotationFunctionArea().getQfaId());
				addReduceItemVO.setQuotationFunctionAreaName(addReduceItemPO.getQuotationFunctionArea().getFunctionAreaName());

				addReduceItemVOs.add(addReduceItemVO);
			}

			addReduceVO.setAddReduceItems(addReduceItemVOs);

			addReduceVOs.add(addReduceVO);
		}

		return addReduceVOs;
	}

	@Override
	public List<QuotationFunctionAreaVO> queryQuotationNormrice(QuotationVO quotationVO, Short schedule) throws FLException {

		List<QuotationFunctionAreaPO> quotationFunctionAreaPOs = quotationFunctionAreaDao.queryQuotationFunctionAreaByQuotationId(quotationVO.getQid());
		List<QuotationFunctionAreaVO> quotationFunctionAreaVOs = new ArrayList<QuotationFunctionAreaVO>();

		for (QuotationFunctionAreaPO quotationFunctionAreaPO : quotationFunctionAreaPOs) {

			QuotationFunctionAreaVO quotationFunctionAreaVO = new QuotationFunctionAreaVO();

			BeanUtil.copyProperties(quotationFunctionAreaPO, quotationFunctionAreaVO);

			List<QuotationFunctionAreaItemVO> quotationFunctionAreaItemVOs = new ArrayList<QuotationFunctionAreaItemVO>();
			List<?> quotationFunctionAreaItemMOs = quotationNormriceDao.queryQuotationFunctionAreaItem(quotationFunctionAreaPO.getIndex(), quotationFunctionAreaPO.getQfaId(), schedule);

			for (Object quotationFunctionAreaItemMO : quotationFunctionAreaItemMOs) {

				Object[] data = (Object[]) quotationFunctionAreaItemMO;

				QuotationFunctionAreaItemMO item = (QuotationFunctionAreaItemMO) data[0];
				NormricePO normricePO = (NormricePO) data[1];
				ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[2];

				QuotationFunctionAreaItemVO quotationFunctionAreaItemVO = new QuotationFunctionAreaItemVO(new NormriceVO(new ConstructionNodeVO(), null));

				BeanUtil.copyProperties(item, quotationFunctionAreaItemVO, Arrays.asList("normood", "normrice"));

				BeanUtil.copyProperties(normricePO, quotationFunctionAreaItemVO.getNormrice(), Arrays.asList("constructionNode", "quotationItem"));
				BeanUtil.copyProperties(constructionNodePO, quotationFunctionAreaItemVO.getNormrice().getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

				quotationFunctionAreaItemVO.setQuotationFunctionAreaId(quotationFunctionAreaPO.getQfaId());

				quotationFunctionAreaItemVOs.add(quotationFunctionAreaItemVO);
			}

			quotationFunctionAreaVO.setQuotationFunctionAreaItems(quotationFunctionAreaItemVOs);

			quotationFunctionAreaVOs.add(quotationFunctionAreaVO);
		}

		return quotationFunctionAreaVOs;
	}

	@Override
	public List<ExtensionVO> queryExtensionNormrice(ExtensionVO extensionVO, Short schedule) throws FLException {

		List<ExtensionPO> extensionPOs = extensionDao.queryExtensionByOrderId(extensionVO.getOrderId());
		List<ExtensionVO> extensionVOs = new ArrayList<ExtensionVO>();

		for (ExtensionPO extensionPO : extensionPOs) {

			extensionVO = new ExtensionVO();

			BeanUtil.copyPropertie(extensionPO, extensionVO, Arrays.asList("creater"));

			List<ExtensionItemVO> extensionItemVOs = new ArrayList<ExtensionItemVO>();
			List<?> extensionItemMOs = quotationNormriceDao.queryExtensionItem(extensionPO.getEid(), schedule);

			for (Object extensionItemMO : extensionItemMOs) {

				Object[] data = (Object[]) extensionItemMO;

				ExtensionItemPO extensionItemPO = (ExtensionItemPO) data[0];
				NormricePO normricePO = (NormricePO) data[1];
				ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[2];

				ExtensionItemVO extensionItemVO = new ExtensionItemVO(new NormriceVO(new ConstructionNodeVO(), null));

				BeanUtil.copyProperties(extensionItemPO, extensionItemVO, Arrays.asList("quotationFunctionArea"));

				BeanUtil.copyProperties(normricePO, extensionItemVO.getNormrice(), Arrays.asList("constructionNode", "quotationItem"));
				BeanUtil.copyProperties(constructionNodePO, extensionItemVO.getNormrice().getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

				extensionItemVO.setQuotationFunctionAreaId(extensionItemPO.getQuotationFunctionArea().getQfaId());
				extensionItemVO.setQuotationFunctionAreaName(extensionItemPO.getQuotationFunctionArea().getFunctionAreaName());

				extensionItemVOs.add(extensionItemVO);
			}

			extensionVO.setExtensionItems(extensionItemVOs);

			extensionVOs.add(extensionVO);
		}

		return extensionVOs;
	}

	@Override
	public List<AddReduceVO> queryAddReduceNormrice(AddReduceVO addReduceVO, Short schedule) throws FLException {

		List<AddReducePO> addReducePOs = addReduceDao.queryAddReduceByOrderId(addReduceVO.getOrderId());
		List<AddReduceVO> addReduceVOs = new ArrayList<AddReduceVO>();

		Short status = addReduceVO.getStatus();

		for (AddReducePO addReducePO : addReducePOs) {

			if (status == null && !Arrays.asList(AddReducePO.STATUS_PAYED_INT, AddReducePO.STATUS_CONFIRMED_INT).contains(addReducePO.getStatus()) && addReducePO.getType() == AddReducePO.TYPE_ADD_INT && addReducePO.getPaytype() == AddReducePO.PAYTYPE_PAY_INT) continue;

			addReduceVO = new AddReduceVO();

			BeanUtil.copyPropertie(addReducePO, addReduceVO, Arrays.asList("creater", "constructionNode"));

			List<AddReduceItemVO> addReduceItemVOs = new ArrayList<AddReduceItemVO>();
			List<?> addReduceItemAOs = quotationNormriceDao.queryAddReduceItem(addReducePO.getArId(), schedule);

			for (Object addReduceItemAO : addReduceItemAOs) {

				Object[] data = (Object[]) addReduceItemAO;

				AddReduceItemPO addReduceItemPO = (AddReduceItemPO) data[0];
				NormricePO normricePO = (NormricePO) data[1];
				ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[2];

				AddReduceItemVO addReduceItemVO = new AddReduceItemVO(new NormriceVO(new ConstructionNodeVO(), null));

				BeanUtil.copyProperties(addReduceItemPO, addReduceItemVO);

				BeanUtil.copyProperties(normricePO, addReduceItemVO.getNormrice(), Arrays.asList("constructionNode", "quotationItem"));
				BeanUtil.copyProperties(constructionNodePO, addReduceItemVO.getNormrice().getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

				addReduceItemVO.setQuotationFunctionAreaId(addReduceItemPO.getQuotationFunctionArea().getQfaId());
				addReduceItemVO.setQuotationFunctionAreaName(addReduceItemPO.getQuotationFunctionArea().getFunctionAreaName());

				addReduceItemVOs.add(addReduceItemVO);
			}

			addReduceVO.setAddReduceItems(addReduceItemVOs);

			addReduceVOs.add(addReduceVO);
		}

		return addReduceVOs;
	}

	@Override
	public List<NormoodVO> amountQuotationNormood(QuotationVO quotationVO) throws FLException {

		List<QuotationFunctionAreaPO> QuotationFunctionAreaPOs = quotationFunctionAreaDao.queryQuotationFunctionAreaByQuotationId(quotationVO.getQid());

		List<NormoodVO> normoodVOs = new ArrayList<NormoodVO>();

		for (QuotationFunctionAreaPO quotationFunctionAreaPO : QuotationFunctionAreaPOs) {

			List<?> normoods = quotationNormoodDao.amountQuotationNormood(quotationFunctionAreaPO.getIndex(), quotationFunctionAreaPO.getQfaId());

			for (Object normood : normoods) {

				Object[] data = (Object[]) normood;

				NormoodPO normoodPO = (NormoodPO) data[0];
				NoodsPO noodsPO = (NoodsPO) data[1];

				Integer normnum = (Integer) data[2];
				Integer storenum = (Integer) data[3];

				Integer initnum = (Integer) data[4];

				NormoodVO normoodVO = new NormoodVO(new NoodsVO(), null);

				BeanUtil.copyProperties(normoodPO, normoodVO, Arrays.asList("noods", "quotationItem", "normnum", "storenum"));
				BeanUtil.copyProperties(noodsPO, normoodVO.getNoods());

				normoodVO.setNormnum(Arith.mul(normnum, initnum));
				normoodVO.setStorenum(Arith.mul(storenum, initnum));

				normoodVOs.add(normoodVO);
			}
		}

		return normoodVOs;
	}

	@Override
	public List<NormoodVO> amountExtensionNormood(ExtensionVO extensionVO) throws FLException {

		List<ExtensionPO> extensionPOs = extensionDao.queryExtensionByOrderId(extensionVO.getOrderId());

		List<NormoodVO> normoodVOs = new ArrayList<NormoodVO>();

		for (ExtensionPO extensionPO : extensionPOs) {

			List<?> normoods = quotationNormoodDao.amountExtensionNormood(extensionPO.getEid());

			for (Object normood : normoods) {

				Object[] data = (Object[]) normood;

				NormoodPO normoodPO = (NormoodPO) data[0];
				NoodsPO noodsPO = (NoodsPO) data[1];

				Integer normnum = (Integer) data[2];
				Integer storenum = (Integer) data[3];

				Integer num = (Integer) data[4];

				NormoodVO normoodVO = new NormoodVO(new NoodsVO(), null);

				BeanUtil.copyProperties(normoodPO, normoodVO, Arrays.asList("noods", "quotationItem", "normnum", "storenum"));
				BeanUtil.copyProperties(noodsPO, normoodVO.getNoods());

				normoodVO.setNormnum(Arith.mul(normnum, num));
				normoodVO.setStorenum(Arith.mul(storenum, num));

				normoodVOs.add(normoodVO);
			}
		}

		return normoodVOs;
	}

	@Override
	public List<NormoodVO> amountAddReduceNormood(AddReduceVO addReduceVO) throws FLException {

		List<AddReducePO> addReducePOs = addReduceDao.queryAddReduceByOrderId(addReduceVO.getOrderId());

		List<NormoodVO> normoodVOs = new ArrayList<NormoodVO>();

		for (AddReducePO addReducePO : addReducePOs) {

			List<?> normoods = quotationNormoodDao.amountAddReduceNormood(addReducePO.getArId());

			for (Object normood : normoods) {

				Object[] data = (Object[]) normood;

				NormoodPO normoodPO = (NormoodPO) data[0];
				NoodsPO noodsPO = (NoodsPO) data[1];

				Integer normnum = (Integer) data[2];
				Integer storenum = (Integer) data[3];

				Integer num = (Integer) data[4];

				NormoodVO normoodVO = new NormoodVO(new NoodsVO(), null);

				BeanUtil.copyProperties(normoodPO, normoodVO, Arrays.asList("noods", "quotationItem", "normnum", "storenum"));
				BeanUtil.copyProperties(noodsPO, normoodVO.getNoods());

				normoodVO.setNormnum(Arith.mul(normnum, num));
				normoodVO.setStorenum(Arith.mul(storenum, num));

				normoodVOs.add(normoodVO);
			}
		}

		return normoodVOs;
	}

	@Override
	public List<NormriceVO> amountQuotationNormrice(QuotationVO quotationVO) throws FLException {

		List<QuotationFunctionAreaPO> QuotationFunctionAreaPOs = quotationFunctionAreaDao.queryQuotationFunctionAreaByQuotationId(quotationVO.getQid());

		List<NormriceVO> normriceVOs = new ArrayList<NormriceVO>();

		for (QuotationFunctionAreaPO quotationFunctionAreaPO : QuotationFunctionAreaPOs) {

			List<?> normrices = quotationNormriceDao.amountQuotationNormrice(quotationFunctionAreaPO.getIndex(), quotationFunctionAreaPO.getQfaId());

			for (Object normrice : normrices) {

				Object[] data = (Object[]) normrice;

				NormricePO normricePO = (NormricePO) data[0];
				ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[1];
				Long amount = (Long) data[2];
				Integer stuff = (Integer) data[3];
				Integer num = (Integer) data[4];

				NormriceVO normriceVO = new NormriceVO(new ConstructionNodeVO(), null);

				BeanUtil.copyProperties(normricePO, normriceVO, Arrays.asList("constructionNode", "quotationItem"));
				BeanUtil.copyProperties(constructionNodePO, normriceVO.getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

				normriceVO.setAmount(amount);
				normriceVO.setStuff(stuff);
				normriceVO.setNum(num);

				normriceVOs.add(normriceVO);
			}
		}

		return normriceVOs;
	}

	@Override
	public List<NormriceVO> amountExtensionNormrice(ExtensionVO extensionVO) throws FLException {

		List<ExtensionPO> extensionPOs = extensionDao.queryExtensionByOrderId(extensionVO.getOrderId());

		List<NormriceVO> normriceVOs = new ArrayList<NormriceVO>();

		for (ExtensionPO extensionPO : extensionPOs) {

			List<?> normrices = quotationNormriceDao.amountExtensionNormrice(extensionPO.getEid());

			for (Object normrice : normrices) {

				Object[] data = (Object[]) normrice;

				NormricePO normricePO = (NormricePO) data[0];
				ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[1];
				Long amount = (Long) data[2];
				Integer stuff = (Integer) data[3];
				Integer num = (Integer) data[4];

				NormriceVO normriceVO = new NormriceVO(new ConstructionNodeVO(), null);

				BeanUtil.copyProperties(normricePO, normriceVO, Arrays.asList("constructionNode", "quotationItem"));
				BeanUtil.copyProperties(constructionNodePO, normriceVO.getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

				normriceVO.setAmount(amount);
				normriceVO.setStuff(stuff);
				normriceVO.setNum(num);

				normriceVOs.add(normriceVO);
			}
		}

		return normriceVOs;
	}

	@Override
	public List<NormriceVO> amountAddReduceNormrice(AddReduceVO addReduceVO) throws FLException {

		List<AddReducePO> addReducePOs = addReduceDao.queryAddReduceByOrderId(addReduceVO.getOrderId());

		List<NormriceVO> normriceVOs = new ArrayList<NormriceVO>();

		for (AddReducePO addReducePO : addReducePOs) {

			List<?> normrices = quotationNormriceDao.amountAddReduceNormrice(addReducePO.getArId());

			for (Object normrice : normrices) {

				Object[] data = (Object[]) normrice;

				NormricePO normricePO = (NormricePO) data[0];
				ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[1];
				Long amount = (Long) data[2];
				Integer stuff = (Integer) data[3];
				Integer num = (Integer) data[4];

				NormriceVO normriceVO = new NormriceVO(new ConstructionNodeVO(), null);

				BeanUtil.copyProperties(normricePO, normriceVO, Arrays.asList("constructionNode", "quotationItem"));
				BeanUtil.copyProperties(constructionNodePO, normriceVO.getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

				normriceVO.setAmount(amount);
				normriceVO.setStuff(stuff);
				normriceVO.setNum(num);

				normriceVOs.add(normriceVO);
			}
		}

		return normriceVOs;
	}

	@Override
	public NormtionVO queryNormtion(NormtionVO normtionVO) throws FLException {

		NormtionPO normtionPO = queryNormtionByQid(normtionVO.getQid());

		if (normtionPO == null) {
			throw new FLException(200071, "报价定额不存在");
		}

		BeanUtil.copyPropertie(normtionPO, normtionVO, Arrays.asList("creater"));

		return normtionVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int makeNormtion(NormtionVO normtionVO, String userId) throws FLException {
		return makeNormtionForAll(normtionVO, null, userId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int makeNormtionForNormrice(NormtionVO normtionVO, String userId) throws FLException {
		return makeNormtionForAll(normtionVO, ITEMTYPE_RICE_STR, userId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int makeNormtionForNormood(NormtionVO normtionVO, String userId) throws FLException {
		return makeNormtionForAll(normtionVO, ITEMTYPE_OOD_STR, userId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int makeNormtionForNormtime(NormtionVO normtionVO, String userId) throws FLException {
		return makeNormtionForAll(normtionVO, ITEMTYPE_TIME_STR, userId);
	}

	// 本次生成是否包含该类明细: itemType 为 null 表示工费/材料/工时全部生成
	private static boolean isMake(String itemType, String target) {
		return itemType == null || itemType.equals(target);
	}

	// 整单重算(报价+拓展+增减): itemType 限定只重算工费/材料/工时其中一类, 其余两类明细不动; null=三类全部
	// 已拆单(keepNum): 拆单改的是工程量, 故保留已有明细的数量与确认状态, 只刷新单价/系数/节点/材料等非工程量内容;
	// 基础数据新增的明细按来源数量生成(待确认), 已移除的只清理待确认行, 已确认行保留
	private int makeNormtionForAll(NormtionVO normtionVO, String itemType, String userId) throws FLException {

		boolean makeRice = isMake(itemType, ITEMTYPE_RICE_STR);
		boolean makeOod = isMake(itemType, ITEMTYPE_OOD_STR);
		boolean makeTime = isMake(itemType, ITEMTYPE_TIME_STR);

		NormtionPO normtionPO = resolveNormtion(normtionVO, userId);

		checkLocked(normtionPO);

		boolean keepNum = normtionPO.getSplit() == NormtionPO.SPLIT_LOCKED_INT;

		// 拆单版本首次生成报价项后即落拆单锁, 只生成一类时放线等自动入口会因已拆单跳过, 另外两类漏生成, 故首次须整单生成
		if (!keepNum && itemType != null && isSplitVersion(quotationDao.get(normtionVO.getQid()))) {
			throw new FLException(200187, "拆单版本的报价首次须整单生成定额, 不能单独更新");
		}

		// 已拆单时由各来源自行禁用待确认行, 不做整单禁用(否则丢失确认状态)
		if (makeOod && !keepNum) normoodItemDao.disableNormoodItem(normtionPO.getIndex(), normtionVO.getQid());
		if (makeRice && !keepNum) normriceItemDao.disabledNormriceItem(normtionPO.getIndex(), normtionVO.getQid());
		if (makeTime && !keepNum) normtimeItemDao.disabledNormtimeItem(normtionVO.getQid());

		normoodItemDao.flush();

		// 拆单版本首次整单生成: 报价项生成后即落锁, 拓展/增减旧行(已禁用)若保留会被锁定分支判为"已生成"而跳过, 再被下方自清理删除;
		// 故先清掉, 由后续步骤按新来源重新生成
		if (!keepNum && isSplitVersion(quotationDao.get(normtionVO.getQid()))) {
			for (short type : new short[] { NormoodItemPO.TYPE_EXPAND_INT, NormoodItemPO.TYPE_ADDCUT_INT }) {
				normoodItemDao.deleteNormoodItem(normtionPO.getIndex(), normtionVO.getQid(), type, NormoodItemPO.STATUS_DISABLED_INT);
				normriceItemDao.deleteNormriceItem(normtionPO.getIndex(), normtionVO.getQid(), type, NormriceItemPO.STATUS_DISABLED_INT);
				normtimeItemDao.deleteNormtimeItem(normtionVO.getQid(), type, NormtimeItemPO.STATUS_DISABLED_INT);
			}
		}

		normtionVO.setOrderId(normtionPO.getOrderId());

		makeNormtionForQuotation(normtionVO, null, itemType, keepNum, userId);

		List<ExtensionPO> extensionPOs = extensionDao.queryExtensionByOrderId(normtionPO.getOrderId());

		for (ExtensionPO extensionPO : extensionPOs) {
			makeNormtionForExtension(normtionVO, new ExtensionVO(extensionPO.getEid()), null, itemType, keepNum, userId);
		}

		List<AddReducePO> addReducePOs = addReduceDao.queryAddReduceByOrderId(normtionPO.getOrderId());

		for (AddReducePO addReducePO : addReducePOs) {

			// 全部增减单参与重算: 材料创建即生成(不看提交状态, 未提交草稿也生成);
			// 工费/工时深度由 makeNormtion(arId) 内部按付款/开工费口径自查
			makeNormtionForAddReduce(normtionVO, new AddReduceVO(addReducePO.getArId()), null, itemType, keepNum, userId);
		}

		// 🔴 时序守卫: 清理 delete 前必须先 flush —— 复活行的 update(内存status=0)延迟到此刻才发SQL,
		// 若先执行 DELETE WHERE status=1 会把「内存已复活但DB仍是status=1」的行物理删除, 提交flush时报StaleStateException(0/1)
		normoodItemDao.flush();
		normriceItemDao.flush();
		// 重算自清理: 回收本次与历史的 DISABLED 旧明细(仅 type 0/1/2; QUOTA 附加项不参与重算永不清理),
		// 镜像未开工单分支的删除三连先例 —— 活跃报价每次重算后零死行残留, 存量随重算逐步消化
		if (makeOod) normoodItemDao.deleteNormoodItem(normtionPO.getIndex(), normtionVO.getQid(), NormoodItemPO.TYPE_OFFER_INT, NormoodItemPO.STATUS_DISABLED_INT);
		if (makeOod) normoodItemDao.deleteNormoodItem(normtionPO.getIndex(), normtionVO.getQid(), NormoodItemPO.TYPE_EXPAND_INT, NormoodItemPO.STATUS_DISABLED_INT);
		if (makeOod) normoodItemDao.deleteNormoodItem(normtionPO.getIndex(), normtionVO.getQid(), NormoodItemPO.TYPE_ADDCUT_INT, NormoodItemPO.STATUS_DISABLED_INT);
		if (makeRice) normriceItemDao.deleteNormriceItem(normtionPO.getIndex(), normtionVO.getQid(), NormriceItemPO.TYPE_OFFER_INT, NormriceItemPO.STATUS_DISABLED_INT);
		if (makeRice) normriceItemDao.deleteNormriceItem(normtionPO.getIndex(), normtionVO.getQid(), NormriceItemPO.TYPE_EXPAND_INT, NormriceItemPO.STATUS_DISABLED_INT);
		if (makeRice) normriceItemDao.deleteNormriceItem(normtionPO.getIndex(), normtionVO.getQid(), NormriceItemPO.TYPE_ADDCUT_INT, NormriceItemPO.STATUS_DISABLED_INT);
		if (makeTime) normtimeItemDao.deleteNormtimeItem(normtionVO.getQid(), NormtimeItemPO.TYPE_OFFER_INT, NormtimeItemPO.STATUS_DISABLED_INT);
		if (makeTime) normtimeItemDao.deleteNormtimeItem(normtionVO.getQid(), NormtimeItemPO.TYPE_EXPAND_INT, NormtimeItemPO.STATUS_DISABLED_INT);
		if (makeTime) normtimeItemDao.deleteNormtimeItem(normtionVO.getQid(), NormtimeItemPO.TYPE_ADDCUT_INT, NormtimeItemPO.STATUS_DISABLED_INT);
		return 0;
	}

	// 报价版本是否配置拆单口径
	private static boolean isSplitVersion(QuotationPO quotationPO) {

		QuotationVersionPO versionPO = quotationPO == null ? null : quotationPO.getVersion();

		return versionPO != null && versionPO.getSplit() == QuotationVersionPO.SPLIT_YES_INT;
	}

	// 版本拆单标识同步(单向): 报价版本配置拆单(QuotationVersionPO.split=1)且报价项定额已生成、定额单未锁定时, 置定额单拆单锁定; 已锁定不回退
	private void syncSplitFromVersion(QuotationPO quotationPO, NormtionPO normtionPO, String userId) {

		if (!isSplitVersion(quotationPO) || normtionPO.getSplit() == NormtionPO.SPLIT_LOCKED_INT) {
			return;
		}

		// 报价项定额尚未生成时不落锁: 锁定后报价项不再生成, 先锁会导致首单无任何报价项定额
		if (normtionDao.countNormItemBySource(normtionPO.getIndex(), normtionPO.getQid(), normtionPO.getQid(), NormoodItemPO.TYPE_OFFER_INT) == 0) {
			return;
		}

		normtionPO.setSplit(NormtionPO.SPLIT_LOCKED_INT);

		normtionDao.update(normtionPO);

		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMTION_SPLIT_INT, NormChangeRecordPO.CHANGETYPE_ENABLE_INT, userId).orderId(normtionPO.getOrderId()).qid(normtionPO.getQid()).refId(normtionPO.getNid()).before("拆单: 未锁定").after("拆单: 已锁定(版本拆单标识)"));
	}

	// 按报价所属装修单查定额单, 报价或定额单不存在返回 null
	private NormtionPO queryNormtionByQid(Long qid) {

		QuotationPO quotationPO = qid == null ? null : quotationDao.get(qid);

		return quotationPO == null ? null : normtionDao.queryNormtion(quotationPO.getOrderId(), qid);
	}

	// 拆单/确认前置: 定额单须存在且当前对应该报价
	private NormtionPO checkNormtion(Long qid) throws FLException {

		NormtionPO normtionPO = queryNormtionByQid(qid);

		if (normtionPO == null || normtionPO.getQid() != qid) {
			throw new FLException(200180, "定额单不存在");
		}

		return normtionPO;
	}

	// 定额单定位(四个 makeNormtion 统一口径): 一个装修单一张定额单, 只按默认报价生成; 未传报价ID取装修单默认报价, 定额单不存在则新建
	private NormtionPO resolveNormtion(NormtionVO normtionVO, String userId) throws FLException {

		QuotationPO quotationPO = normtionVO.getQid() == null ? quotationDao.queryQuotationForDefaultByOrderId(normtionVO.getOrderId()) : quotationDao.get(normtionVO.getQid());

		if (quotationPO == null) {
			throw new FLException(200003, "报价不存在");
		}

		if (quotationPO.getDefaults() != QuotationPO.DEFAULTS_DEFAULT_INT) {
			throw new FLException(200181, "非默认报价不能生成定额");
		}

		normtionVO.setQid(quotationPO.getQid());
		normtionVO.setOrderId(quotationPO.getOrderId());

		addNormtion(normtionVO, userId);

		NormtionPO normtionPO = normtionDao.queryNormtion(quotationPO.getOrderId(), quotationPO.getQid());

		// 版本拆单标识同步: 已有报价项定额的定额单在生成触点前按报价版本配置落锁定(首次生成不落锁, 由报价项生成完成后同步)
		syncSplitFromVersion(quotationPO, normtionPO, userId);

		return normtionPO;
	}

	// 增减单是否参与定额生成: 已付款/已确认, 或无需收款的付款方式(下拨/特批/不退), 或已开工费(isSalary=1, 未付款先开工费的工费也放开生成)
	private static boolean isAddReduceNormable(AddReducePO addReducePO) {

		if (addReducePO.getIsSalary() == AddReducePO.ISSALARY_MARKED_INT) {
			return true;
		}

		if (addReducePO.getStatus() == AddReducePO.STATUS_PAYED_INT || addReducePO.getStatus() == AddReducePO.STATUS_CONFIRMED_INT) {
			return true;
		}

		return addReducePO.getPaytype() != AddReducePO.PAYTYPE_PAY_INT;
	}

	// 增减单工费/工时定额准入: 付款口径(已付款/已确认/无需收款) 或 已开工费
	private static boolean isAddReduceNormableSalary(AddReducePO addReducePO) {

		return addReducePO.getIsSalary() == AddReducePO.ISSALARY_MARKED_INT || isAddReduceNormable(addReducePO);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int makeNormtion(NormtionVO normtionVO, Short schedule, String userId) throws FLException {
		return makeNormtionForQuotation(normtionVO, schedule, null, false, userId);
	}

	// 材料数量以单位计量, 已拆单保留数量时单位也须保留; 基础数据单位已变的行不换定材, 避免数量与单位错配
	private static boolean isSameUnit(NormoodItemPO normoodItemPO, NormoodPO normoodPO) {
		return StringUtils.equals(normoodItemPO.getNormunit(), normoodPO.getNormunit()) && StringUtils.equals(normoodItemPO.getStoreunit(), normoodPO.getStoreunit());
	}

	// 报价项定额生成, itemType/keepNum 含义同 makeNormtionForAll
	private int makeNormtionForQuotation(NormtionVO normtionVO, Short schedule, String itemType, boolean keepNum, String userId) throws FLException {

		NormtionPO normtionPO = resolveNormtion(normtionVO, userId);

		// 拆单锁: 已拆单则跳过报价项定额重算(施工流程等自动入口静默跳过, 不阻断业务)
		if (!keepNum && normtionPO.getSplit() == NormtionPO.SPLIT_LOCKED_INT) {
			logger.info("makeNormtion skip: normtion split locked, qid={}", normtionPO.getQid());
			return 0;
		}

		// 定额单锁定: 已生成的报价项定额不再重算(自动入口静默跳过, 不阻断业务)
		if (normtionPO.getLockStatus() == NormtionPO.LOCK_STATUS_LOCKED_INT && normtionDao.countNormItemBySource(normtionPO.getIndex(), normtionPO.getQid(), normtionPO.getQid(), NormoodItemPO.TYPE_OFFER_INT) > 0) {
			logger.info("makeNormtion skip: normtion locked, qid={}", normtionPO.getQid());
			return 0;
		}

		boolean makeRice = isMake(itemType, ITEMTYPE_RICE_STR);
		boolean makeOod = isMake(itemType, ITEMTYPE_OOD_STR);
		boolean makeTime = isMake(itemType, ITEMTYPE_TIME_STR);

		if (makeOod) {
			if (keepNum) normoodItemDao.disableNormoodItemForInit(normtionPO.getIndex(), normtionVO.getQid(), normtionVO.getQid(), NormoodItemPO.TYPE_OFFER_INT);
			else normoodItemDao.disableNormoodItem(normtionPO.getIndex(), normtionVO.getQid(), NormoodItemPO.TYPE_OFFER_INT);
		}
		if (makeRice) {
			if (keepNum) normriceItemDao.disableNormriceItemForInit(normtionPO.getIndex(), normtionVO.getQid(), normtionVO.getQid(), NormriceItemPO.TYPE_OFFER_INT);
			else normriceItemDao.disabledNormriceItem(normtionPO.getIndex(), normtionVO.getQid(), NormriceItemPO.TYPE_OFFER_INT);
		}
		if (makeTime) {
			if (keepNum) normtimeItemDao.disableNormtimeItemForInit(normtionVO.getQid(), normtionVO.getQid(), NormtimeItemPO.TYPE_OFFER_INT);
			else normtimeItemDao.disabledNormtimeItem(normtionVO.getQid(), NormtimeItemPO.TYPE_OFFER_INT);
		}

		normoodItemDao.flush();

		List<QuotationFunctionAreaPO> QuotationFunctionAreaPOs = quotationFunctionAreaDao.queryQuotationFunctionAreaByQuotationId(normtionVO.getQid());

		for (QuotationFunctionAreaPO quotationFunctionAreaPO : QuotationFunctionAreaPOs) {

			List<?> quotationFunctionAreaItemAOs = makeOod ? quotationNormoodDao.queryQuotationFunctionAreaItem(quotationFunctionAreaPO.getIndex(), quotationFunctionAreaPO.getQfaId()) : Collections.emptyList();

			for (Object quotationFunctionAreaItemAO : quotationFunctionAreaItemAOs) {

				Object[] data = (Object[]) quotationFunctionAreaItemAO;

				QuotationFunctionAreaItemAO itemPO = (QuotationFunctionAreaItemAO) data[0];
				NormoodPO normoodPO = (NormoodPO) data[1];
				NoodsPO noodsPO = (NoodsPO) data[2];

				NormoodItemPO normoodItemPO = normoodItemDao.queryNormoodItem(normtionPO.getIndex(), normtionVO.getQid(), itemPO.getQfaiId(), normoodPO.getNgid(), NormoodItemPO.TYPE_OFFER_INT);

				if (normoodItemPO != null) {

					if (!keepNum || normoodItemPO.getStatus() == NormoodItemPO.STATUS_DISABLED_INT) normoodItemPO.setStatus(NormoodItemPO.STATUS_INIT_INT);

					// 已拆单: 数量不动, 仅刷新定材
					if (keepNum && isSameUnit(normoodItemPO, normoodPO)) normoodItemPO.setNoods(noodsPO);

					if (!keepNum) {
						normoodItemPO.setNormunit(normoodPO.getNormunit());
						normoodItemPO.setNormnum(Arith.mul(itemPO.getInitNum(), normoodPO.getNormnum()));
						normoodItemPO.setStoreunit(normoodPO.getStoreunit());
						normoodItemPO.setStorenum(Arith.mul(itemPO.getInitNum(), normoodPO.getStorenum()));
					}

					normoodItemDao.update(normoodItemPO);

					continue;
				}

				normoodItemPO = NormoodItemPO.factoryToInstance(normtionPO.getIndex());

				normoodItemPO.setQid(normtionVO.getQid());
				normoodItemPO.setSid(normtionVO.getQid());
				normoodItemPO.setAreald(itemPO.getQuotationFunctionAreaId());
				normoodItemPO.setQuoteld(itemPO.getQfaiId());
				normoodItemPO.setQiid(itemPO.getQuotationItemId());
				normoodItemPO.setNgid(normoodPO.getNgid());

				normoodItemPO.setType(NormoodItemPO.TYPE_OFFER_INT);
				normoodItemPO.setNormtype(NormoodItemPO.NORMTYPE_MATERIAL_INT);
				normoodItemPO.setAtttype(NormoodItemPO.ATTTYPE_COLLECTION_INT);

				normoodItemPO.setNormunit(normoodPO.getNormunit());
				normoodItemPO.setNormnum(Arith.mul(itemPO.getInitNum(), normoodPO.getNormnum()));
				normoodItemPO.setStoreunit(normoodPO.getStoreunit());
				normoodItemPO.setStorenum(Arith.mul(itemPO.getInitNum(), normoodPO.getStorenum()));
				normoodItemPO.setNoods(noodsPO);

				normoodItemDao.save(normoodItemPO);
			}

			List<?> quotationFunctionAreaItemMOs = makeRice ? quotationNormriceDao.queryQuotationFunctionAreaItem(quotationFunctionAreaPO.getIndex(), quotationFunctionAreaPO.getQfaId(), schedule) : Collections.emptyList();

			for (Object quotationFunctionAreaItemMO : quotationFunctionAreaItemMOs) {

				Object[] data = (Object[]) quotationFunctionAreaItemMO;

				QuotationFunctionAreaItemMO item = (QuotationFunctionAreaItemMO) data[0];
				NormricePO normricePO = (NormricePO) data[1];
				ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[2];

				NormriceItemPO normriceItemPO = normriceItemDao.queryNormriceItem(normtionPO.getIndex(), normtionVO.getQid(), item.getQfaiid(), normricePO.getNpid(), NormriceItemPO.TYPE_OFFER_INT);

				if (normriceItemPO != null) {

					if (!keepNum || normriceItemPO.getStatus() == NormriceItemPO.STATUS_DISABLED_INT) normriceItemPO.setStatus(NormriceItemPO.STATUS_INIT_INT);

					normriceItemPO.setConstructionNode(constructionNodePO);

					normriceItemPO.setName(constructionNodePO.getName());
					normriceItemPO.setUnit(normricePO.getUnit());
					normriceItemPO.setTrannum(normricePO.getTrannum());
					normriceItemPO.setSalary(normricePO.getSalary());
					if (!keepNum) normriceItemPO.setNum(item.getInitNum());

					normriceItemDao.update(normriceItemPO);

					continue;
				}

				normriceItemPO = NormriceItemPO.factoryToInstance(normtionPO.getIndex());

				normriceItemPO.setQid(normtionVO.getQid());
				normriceItemPO.setSid(normtionVO.getQid());
				normriceItemPO.setAreald(item.getQuotationFunctionAreaId());
				normriceItemPO.setQuoteld(item.getQfaiid());
				normriceItemPO.setQiid(item.getQuotationItemId());
				normriceItemPO.setNpid(normricePO.getNpid());

				normriceItemPO.setType(NormriceItemPO.TYPE_OFFER_INT);
				normriceItemPO.setNormtype(NormriceItemPO.NORMTYPE_WORKFEE_INT);
				normriceItemPO.setAtttype(NormriceItemPO.ATTTYPE_COLLECTION_INT);

				normriceItemPO.setConstructionNode(constructionNodePO);

				normriceItemPO.setName(constructionNodePO.getName());
				normriceItemPO.setUnit(normricePO.getUnit());
				normriceItemPO.setTrannum(normricePO.getTrannum());
				normriceItemPO.setSalary(normricePO.getSalary());
				normriceItemPO.setNum(item.getInitNum());

				normriceItemDao.save(normriceItemPO);
			}

			List<?> quotationFunctionAreaItemTimeMOs = makeTime ? quotationNormtimeDao.queryQuotationFunctionAreaItem(quotationFunctionAreaPO.getIndex(), quotationFunctionAreaPO.getQfaId(), schedule) : Collections.emptyList();

			for (Object quotationFunctionAreaItemTimeMO : quotationFunctionAreaItemTimeMOs) {

				Object[] data = (Object[]) quotationFunctionAreaItemTimeMO;

				QuotationFunctionAreaItemMO item = (QuotationFunctionAreaItemMO) data[0];
				NormtimePO normtimePO = (NormtimePO) data[1];
				ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[2];

				NormtimeItemPO normtimeItemPO = normtimeItemDao.queryNormtimeItem(normtionVO.getQid(), item.getQfaiid(), normtimePO.getNtid(), NormtimeItemPO.TYPE_OFFER_INT);

				if (normtimeItemPO != null) {

					if (!keepNum || normtimeItemPO.getStatus() == NormtimeItemPO.STATUS_DISABLED_INT) normtimeItemPO.setStatus(NormtimeItemPO.STATUS_INIT_INT);

					normtimeItemPO.setConstructionNode(constructionNodePO);

					normtimeItemPO.setName(constructionNodePO.getName());
					normtimeItemPO.setUnit(normtimePO.getUnit());
					normtimeItemPO.setTrannum(normtimePO.getTrannum());
					normtimeItemPO.setWorkdays(normtimePO.getWorkdays().intValue());
					if (!keepNum) normtimeItemPO.setNum(item.getInitNum());

					normtimeItemDao.update(normtimeItemPO);

					continue;
				}

				normtimeItemPO = new NormtimeItemPO();

				normtimeItemPO.setQid(normtionVO.getQid());
				normtimeItemPO.setSid(normtionVO.getQid());
				normtimeItemPO.setAreald(item.getQuotationFunctionAreaId());
				normtimeItemPO.setQuoteld(item.getQfaiid());
				normtimeItemPO.setQiid(item.getQuotationItemId());
				normtimeItemPO.setNtid(normtimePO.getNtid());

				normtimeItemPO.setType(NormtimeItemPO.TYPE_OFFER_INT);
				normtimeItemPO.setNormtype(NormtimeItemPO.NORMTYPE_WORKDAYS_INT);
				normtimeItemPO.setAtttype(NormtimeItemPO.ATTTYPE_COLLECTION_INT);

				normtimeItemPO.setConstructionNode(constructionNodePO);

				normtimeItemPO.setName(constructionNodePO.getName());
				normtimeItemPO.setUnit(normtimePO.getUnit());
				normtimeItemPO.setTrannum(normtimePO.getTrannum());
				normtimeItemPO.setWorkdays(normtimePO.getWorkdays().intValue());
				normtimeItemPO.setNum(item.getInitNum());

				normtimeItemDao.save(normtimeItemPO);
			}
		}

		// 🔴 时序守卫: 清理 delete 前必须先 flush —— 复活行的 update(内存status=0)延迟到此刻才发SQL,
		// 若先执行 DELETE WHERE status=1 会把「内存已复活但DB仍是status=1」的行物理删除, 提交flush时报StaleStateException(0/1)
		normoodItemDao.flush();
		normriceItemDao.flush();
		// 重算自清理: 回收本来源(OFFER)的 DISABLED 旧明细(工费/材料/工时)
		if (makeOod) normoodItemDao.deleteNormoodItem(normtionPO.getIndex(), normtionVO.getQid(), NormoodItemPO.TYPE_OFFER_INT, NormoodItemPO.STATUS_DISABLED_INT);
		if (makeRice) normriceItemDao.deleteNormriceItem(normtionPO.getIndex(), normtionVO.getQid(), NormriceItemPO.TYPE_OFFER_INT, NormriceItemPO.STATUS_DISABLED_INT);
		if (makeTime) normtimeItemDao.deleteNormtimeItem(normtionVO.getQid(), NormtimeItemPO.TYPE_OFFER_INT, NormtimeItemPO.STATUS_DISABLED_INT);

		// 报价项首次生成完成即按版本配置落拆单锁(后续拓展/增减为新来源, 锁定状态下照常生成)
		syncSplitFromVersion(quotationDao.get(normtionVO.getQid()), normtionPO, userId);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int makeNormtion(NormtionVO normtionVO, ExtensionVO extensionVO, Short schedule, String userId) throws FLException {
		return makeNormtionForExtension(normtionVO, extensionVO, schedule, null, false, userId);
	}

	// 拓展单定额生成, itemType/keepNum 含义同 makeNormtionForAll
	private int makeNormtionForExtension(NormtionVO normtionVO, ExtensionVO extensionVO, Short schedule, String itemType, boolean keepNum, String userId) throws FLException {

		NormtionPO normtionPO = resolveNormtion(normtionVO, userId);

		// 拆单锁/定额单锁定: 已生成过定额的拓展单跳过(保留手改数量), 新拓展单照常生成新行
		if (!keepNum && (normtionPO.getSplit() == NormtionPO.SPLIT_LOCKED_INT || normtionPO.getLockStatus() == NormtionPO.LOCK_STATUS_LOCKED_INT) && normtionDao.countNormItemBySource(normtionPO.getIndex(), normtionPO.getQid(), extensionVO.getEid(), NormoodItemPO.TYPE_EXPAND_INT) > 0) {
			logger.info("makeNormtion skip: normtion split or locked, qid={}, eid={}", normtionPO.getQid(), extensionVO.getEid());
			return 0;
		}

		boolean makeRice = isMake(itemType, ITEMTYPE_RICE_STR);
		boolean makeOod = isMake(itemType, ITEMTYPE_OOD_STR);
		boolean makeTime = isMake(itemType, ITEMTYPE_TIME_STR);

		if (makeOod) {
			if (keepNum) normoodItemDao.disableNormoodItemForInit(normtionPO.getIndex(), normtionVO.getQid(), extensionVO.getEid(), NormoodItemPO.TYPE_EXPAND_INT);
			else normoodItemDao.disableNormoodItem(normtionPO.getIndex(), normtionVO.getQid(), extensionVO.getEid(), NormoodItemPO.TYPE_EXPAND_INT);
		}
		if (makeRice) {
			if (keepNum) normriceItemDao.disableNormriceItemForInit(normtionPO.getIndex(), normtionVO.getQid(), extensionVO.getEid(), NormriceItemPO.TYPE_EXPAND_INT);
			else normriceItemDao.disabledNormriceItem(normtionPO.getIndex(), normtionVO.getQid(), extensionVO.getEid(), NormriceItemPO.TYPE_EXPAND_INT);
		}
		if (makeTime) {
			if (keepNum) normtimeItemDao.disableNormtimeItemForInit(normtionVO.getQid(), extensionVO.getEid(), NormtimeItemPO.TYPE_EXPAND_INT);
			else normtimeItemDao.disabledNormtimeItem(normtionVO.getQid(), extensionVO.getEid(), NormtimeItemPO.TYPE_EXPAND_INT);
		}

		normoodItemDao.flush();

		List<?> extensionItemAOs = makeOod ? quotationNormoodDao.queryExtensionItem(extensionVO.getEid()) : Collections.emptyList();

		for (Object extensionItemAO : extensionItemAOs) {

			Object[] data = (Object[]) extensionItemAO;

			ExtensionItemPO itemPO = (ExtensionItemPO) data[0];
			NormoodPO normoodPO = (NormoodPO) data[1];
			NoodsPO noodsPO = (NoodsPO) data[2];

			NormoodItemPO normoodItemPO = normoodItemDao.queryNormoodItem(normtionPO.getIndex(), extensionVO.getEid(), itemPO.getEiid(), normoodPO.getNgid(), NormoodItemPO.TYPE_EXPAND_INT);

			if (normoodItemPO != null) {

				if (!keepNum || normoodItemPO.getStatus() == NormoodItemPO.STATUS_DISABLED_INT) normoodItemPO.setStatus(NormoodItemPO.STATUS_INIT_INT);

				// 复用已有行时同步刷新来源归属(功能区/报价项/定材/增扣), 与新建行口径一致
				normoodItemPO.setAreald(itemPO.getQuotationFunctionArea().getQfaId());
				normoodItemPO.setQiid(itemPO.getQiid());
				if (!keepNum || isSameUnit(normoodItemPO, normoodPO)) normoodItemPO.setNoods(noodsPO);
				normoodItemPO.setAtttype(Arrays.asList(ExtensionItemPO.TYPE_ADD_DATA_INT, ExtensionItemPO.TYPE_ADD_CUSTOM_INT, ExtensionItemPO.TYPE_ADD_QUOTE_INT).contains(itemPO.getType()) ? NormoodItemPO.ATTTYPE_COLLECTION_INT : NormoodItemPO.ATTTYPE_SUB_INT);

				if (!keepNum) {
					normoodItemPO.setNormunit(normoodPO.getNormunit());
					normoodItemPO.setNormnum(Arith.mul(itemPO.getInitnum(), normoodPO.getNormnum()));
					normoodItemPO.setStoreunit(normoodPO.getStoreunit());
					normoodItemPO.setStorenum(Arith.mul(itemPO.getInitnum(), normoodPO.getStorenum()));
				}

				normoodItemDao.update(normoodItemPO);

				continue;
			}

			normoodItemPO = NormoodItemPO.factoryToInstance(normtionPO.getIndex());

			normoodItemPO.setQid(normtionVO.getQid());
			normoodItemPO.setSid(itemPO.getEid());
			normoodItemPO.setAreald(itemPO.getQuotationFunctionArea().getQfaId());
			normoodItemPO.setQuoteld(itemPO.getEiid());
			normoodItemPO.setQiid(itemPO.getQiid());
			normoodItemPO.setNgid(normoodPO.getNgid());

			normoodItemPO.setType(NormoodItemPO.TYPE_EXPAND_INT);
			normoodItemPO.setNormtype(NormoodItemPO.NORMTYPE_MATERIAL_INT);

			if (Arrays.asList(ExtensionItemPO.TYPE_ADD_DATA_INT, ExtensionItemPO.TYPE_ADD_CUSTOM_INT, ExtensionItemPO.TYPE_ADD_QUOTE_INT).contains(itemPO.getType())) {
				normoodItemPO.setAtttype(NormoodItemPO.ATTTYPE_COLLECTION_INT);
			} else {
				normoodItemPO.setAtttype(NormoodItemPO.ATTTYPE_SUB_INT);
			}

			normoodItemPO.setNormunit(normoodPO.getNormunit());
			normoodItemPO.setNormnum(Arith.mul(itemPO.getInitnum(), normoodPO.getNormnum()));
			normoodItemPO.setStoreunit(normoodPO.getStoreunit());
			normoodItemPO.setStorenum(Arith.mul(itemPO.getInitnum(), normoodPO.getStorenum()));
			normoodItemPO.setNoods(noodsPO);

			normoodItemDao.save(normoodItemPO);
		}

		List<?> extensionItemMOs = makeRice ? quotationNormriceDao.queryExtensionItem(extensionVO.getEid(), schedule) : Collections.emptyList();

		for (Object extensionItemMO : extensionItemMOs) {

			Object[] data = (Object[]) extensionItemMO;

			ExtensionItemPO itemPO = (ExtensionItemPO) data[0];
			NormricePO normricePO = (NormricePO) data[1];
			ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[2];

			NormriceItemPO normriceItemPO = normriceItemDao.queryNormriceItem(normtionPO.getIndex(), extensionVO.getEid(), itemPO.getEiid(), normricePO.getNpid(), NormriceItemPO.TYPE_EXPAND_INT);

			if (normriceItemPO != null) {

				if (!keepNum || normriceItemPO.getStatus() == NormriceItemPO.STATUS_DISABLED_INT) normriceItemPO.setStatus(NormriceItemPO.STATUS_INIT_INT);

				// 复用已有行时同步刷新来源归属(功能区/报价项/增扣), 与新建行口径一致
				normriceItemPO.setAreald(itemPO.getQuotationFunctionArea().getQfaId());
				normriceItemPO.setQiid(itemPO.getQiid());
				normriceItemPO.setAtttype(Arrays.asList(ExtensionItemPO.TYPE_ADD_DATA_INT, ExtensionItemPO.TYPE_ADD_CUSTOM_INT, ExtensionItemPO.TYPE_ADD_QUOTE_INT).contains(itemPO.getType()) ? NormriceItemPO.ATTTYPE_COLLECTION_INT : NormriceItemPO.ATTTYPE_SUB_INT);

				normriceItemPO.setConstructionNode(constructionNodePO);

				normriceItemPO.setName(constructionNodePO.getName());
				normriceItemPO.setUnit(normricePO.getUnit());
				normriceItemPO.setTrannum(normricePO.getTrannum());
				normriceItemPO.setSalary(normricePO.getSalary());
				if (!keepNum) normriceItemPO.setNum(itemPO.getInitnum());

				normriceItemDao.update(normriceItemPO);

				continue;
			}

			normriceItemPO = NormriceItemPO.factoryToInstance(normtionPO.getIndex());

			normriceItemPO.setQid(normtionVO.getQid());
			normriceItemPO.setSid(itemPO.getEid());
			normriceItemPO.setAreald(itemPO.getQuotationFunctionArea().getQfaId());
			normriceItemPO.setQuoteld(itemPO.getEiid());
			normriceItemPO.setQiid(itemPO.getQiid());
			normriceItemPO.setNpid(normricePO.getNpid());

			normriceItemPO.setType(NormriceItemPO.TYPE_EXPAND_INT);
			normriceItemPO.setNormtype(NormriceItemPO.NORMTYPE_WORKFEE_INT);

			if (Arrays.asList(ExtensionItemPO.TYPE_ADD_DATA_INT, ExtensionItemPO.TYPE_ADD_CUSTOM_INT, ExtensionItemPO.TYPE_ADD_QUOTE_INT).contains(itemPO.getType())) {
				normriceItemPO.setAtttype(NormriceItemPO.ATTTYPE_COLLECTION_INT);
			} else {
				normriceItemPO.setAtttype(NormriceItemPO.ATTTYPE_SUB_INT);
			}

			normriceItemPO.setConstructionNode(constructionNodePO);

			normriceItemPO.setName(constructionNodePO.getName());
			normriceItemPO.setUnit(normricePO.getUnit());
			normriceItemPO.setTrannum(normricePO.getTrannum());
			normriceItemPO.setSalary(normricePO.getSalary());
			normriceItemPO.setNum(itemPO.getInitnum());

			normriceItemDao.save(normriceItemPO);
		}

		List<?> extensionItemTimeMOs = makeTime ? quotationNormtimeDao.queryExtensionItem(extensionVO.getEid(), schedule) : Collections.emptyList();

		for (Object extensionItemTimeMO : extensionItemTimeMOs) {

			Object[] data = (Object[]) extensionItemTimeMO;

			ExtensionItemPO itemPO = (ExtensionItemPO) data[0];
			NormtimePO normtimePO = (NormtimePO) data[1];
			ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[2];

			NormtimeItemPO normtimeItemPO = normtimeItemDao.queryNormtimeItem(extensionVO.getEid(), itemPO.getEiid(), normtimePO.getNtid(), NormtimeItemPO.TYPE_EXPAND_INT);

			if (normtimeItemPO != null) {

				if (!keepNum || normtimeItemPO.getStatus() == NormtimeItemPO.STATUS_DISABLED_INT) normtimeItemPO.setStatus(NormtimeItemPO.STATUS_INIT_INT);

				// 复用已有行时同步刷新来源归属(功能区/报价项/增扣), 与新建行口径一致
				normtimeItemPO.setAreald(itemPO.getQuotationFunctionArea().getQfaId());
				normtimeItemPO.setQiid(itemPO.getQiid());
				normtimeItemPO.setAtttype(Arrays.asList(ExtensionItemPO.TYPE_ADD_DATA_INT, ExtensionItemPO.TYPE_ADD_CUSTOM_INT, ExtensionItemPO.TYPE_ADD_QUOTE_INT).contains(itemPO.getType()) ? NormtimeItemPO.ATTTYPE_COLLECTION_INT : NormtimeItemPO.ATTTYPE_SUB_INT);

				normtimeItemPO.setConstructionNode(constructionNodePO);

				normtimeItemPO.setName(constructionNodePO.getName());
				normtimeItemPO.setUnit(normtimePO.getUnit());
				normtimeItemPO.setTrannum(normtimePO.getTrannum());
				normtimeItemPO.setWorkdays(normtimePO.getWorkdays().intValue());
				if (!keepNum) normtimeItemPO.setNum(itemPO.getInitnum());

				normtimeItemDao.update(normtimeItemPO);

				continue;
			}

			normtimeItemPO = new NormtimeItemPO();

			normtimeItemPO.setQid(normtionVO.getQid());
			normtimeItemPO.setSid(itemPO.getEid());
			normtimeItemPO.setAreald(itemPO.getQuotationFunctionArea().getQfaId());
			normtimeItemPO.setQuoteld(itemPO.getEiid());
			normtimeItemPO.setQiid(itemPO.getQiid());
			normtimeItemPO.setNtid(normtimePO.getNtid());

			normtimeItemPO.setType(NormtimeItemPO.TYPE_EXPAND_INT);
			normtimeItemPO.setNormtype(NormtimeItemPO.NORMTYPE_WORKDAYS_INT);

			if (Arrays.asList(ExtensionItemPO.TYPE_ADD_DATA_INT, ExtensionItemPO.TYPE_ADD_CUSTOM_INT, ExtensionItemPO.TYPE_ADD_QUOTE_INT).contains(itemPO.getType())) {
				normtimeItemPO.setAtttype(NormtimeItemPO.ATTTYPE_COLLECTION_INT);
			} else {
				normtimeItemPO.setAtttype(NormtimeItemPO.ATTTYPE_SUB_INT);
			}

			normtimeItemPO.setConstructionNode(constructionNodePO);

			normtimeItemPO.setName(constructionNodePO.getName());
			normtimeItemPO.setUnit(normtimePO.getUnit());
			normtimeItemPO.setTrannum(normtimePO.getTrannum());
			normtimeItemPO.setWorkdays(normtimePO.getWorkdays().intValue());
			normtimeItemPO.setNum(itemPO.getInitnum());

			normtimeItemDao.save(normtimeItemPO);
		}

		// 🔴 时序守卫: 清理 delete 前必须先 flush —— 复活行的 update(内存status=0)延迟到此刻才发SQL,
		// 若先执行 DELETE WHERE status=1 会把「内存已复活但DB仍是status=1」的行物理删除, 提交flush时报StaleStateException(0/1)
		normoodItemDao.flush();
		normriceItemDao.flush();
		// 重算自清理: 只回收本拓展单(sid=eid)的 DISABLED 旧明细, 不波及同报价下其他拓展单(整单重算逐单处理时, 未轮到的拓展单行须保留以便复用)
		if (makeOod) normoodItemDao.deleteNormoodItemBySource(normtionPO.getIndex(), normtionVO.getQid(), extensionVO.getEid(), NormoodItemPO.TYPE_EXPAND_INT, NormoodItemPO.STATUS_DISABLED_INT);
		if (makeRice) normriceItemDao.deleteNormriceItemBySource(normtionPO.getIndex(), normtionVO.getQid(), extensionVO.getEid(), NormriceItemPO.TYPE_EXPAND_INT, NormriceItemPO.STATUS_DISABLED_INT);
		if (makeTime) normtimeItemDao.deleteNormtimeItemBySource(normtionVO.getQid(), extensionVO.getEid(), NormtimeItemPO.TYPE_EXPAND_INT, NormtimeItemPO.STATUS_DISABLED_INT);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int makeNormtion(NormtionVO normtionVO, AddReduceVO addReduceVO, Short schedule, String userId) throws FLException {
		return makeNormtionForAddReduce(normtionVO, addReduceVO, schedule, null, false, userId);
	}

	// 增减单定额生成, itemType/keepNum 含义同 makeNormtionForAll
	private int makeNormtionForAddReduce(NormtionVO normtionVO, AddReduceVO addReduceVO, Short schedule, String itemType, boolean keepNum, String userId) throws FLException {

		NormtionPO normtionPO = resolveNormtion(normtionVO, userId);

		AddReducePO addReducePO = addReduceDao.get(addReduceVO.getArId());

		if (addReducePO == null) {
			throw new FLException(200060, "增减单不存在");
		}

		// 分段生成: 材料创建即生成(不看提交状态); 付款(或开工费 isSalary=1)后补生成工费/工时
		boolean salaryStage = isAddReduceNormableSalary(addReducePO);

		// 拆单锁: 已拆单时跳过材料重算(保护手改数量); 但付款/开工费到达且工费尚未生成的, 单独补生成工费/工时段(不动材料)
		boolean salaryBackfill = false;

		if (!keepNum && normtionPO.getSplit() == NormtionPO.SPLIT_LOCKED_INT && normtionDao.countNormItemBySource(normtionPO.getIndex(), normtionPO.getQid(), addReduceVO.getArId(), NormoodItemPO.TYPE_ADDCUT_INT) > 0) {

			if (salaryStage && normriceItemDao.countNormriceItemBySource(normtionPO.getIndex(), normtionPO.getQid(), addReduceVO.getArId(), NormriceItemPO.TYPE_ADDCUT_INT) == 0) {
				salaryBackfill = true;
				logger.info("makeNormtion salary stage backfill: qid={}, arId={}", normtionPO.getQid(), addReduceVO.getArId());
			} else {
				logger.info("makeNormtion skip: normtion split locked, qid={}, arId={}", normtionPO.getQid(), addReduceVO.getArId());
				return 0;
			}
		}

		// 材料: 补生成工费时不动; 工费/工时: 付款(或开工费)后才生成
		boolean makeRice = salaryStage && isMake(itemType, ITEMTYPE_RICE_STR);
		boolean makeOod = !salaryBackfill && isMake(itemType, ITEMTYPE_OOD_STR);
		boolean makeTime = salaryStage && isMake(itemType, ITEMTYPE_TIME_STR);

		if (makeOod) {
			if (keepNum) normoodItemDao.disableNormoodItemForInit(normtionPO.getIndex(), normtionVO.getQid(), addReduceVO.getArId(), NormoodItemPO.TYPE_ADDCUT_INT);
			else normoodItemDao.disableNormoodItem(normtionPO.getIndex(), normtionVO.getQid(), addReduceVO.getArId(), NormoodItemPO.TYPE_ADDCUT_INT);
		}

		// 工费/工时未到付款(或开工费)阶段: 不 disable 不生成, 保留既有行(驳回开工费回退场景不误删已生成数据)
		if (makeRice) {
			if (keepNum) normriceItemDao.disableNormriceItemForInit(normtionPO.getIndex(), normtionVO.getQid(), addReduceVO.getArId(), NormriceItemPO.TYPE_ADDCUT_INT);
			else normriceItemDao.disabledNormriceItem(normtionPO.getIndex(), normtionVO.getQid(), addReduceVO.getArId(), NormriceItemPO.TYPE_ADDCUT_INT);
		}

		if (makeTime) {
			if (keepNum) normtimeItemDao.disableNormtimeItemForInit(normtionVO.getQid(), addReduceVO.getArId(), NormtimeItemPO.TYPE_ADDCUT_INT);
			else normtimeItemDao.disabledNormtimeItem(normtionVO.getQid(), addReduceVO.getArId(), NormtimeItemPO.TYPE_ADDCUT_INT);
		}

		if (makeOod) {

		normoodItemDao.flush();

		List<?> addReduceItemAOs = quotationNormoodDao.queryAddReduceItem(addReduceVO.getArId());

		for (Object addReduceItemAO : addReduceItemAOs) {

			Object[] data = (Object[]) addReduceItemAO;

			AddReduceItemPO itemPO = (AddReduceItemPO) data[0];
			NormoodPO normoodPO = (NormoodPO) data[1];
			NoodsPO noodsPO = (NoodsPO) data[2];

			NormoodItemPO normoodItemPO = normoodItemDao.queryNormoodItem(normtionPO.getIndex(), addReduceVO.getArId(), itemPO.getAriId(), normoodPO.getNgid(), NormoodItemPO.TYPE_ADDCUT_INT);

			if (normoodItemPO != null) {

				if (!keepNum || normoodItemPO.getStatus() == NormoodItemPO.STATUS_DISABLED_INT) normoodItemPO.setStatus(NormoodItemPO.STATUS_INIT_INT);

				// 复用已有行时同步刷新来源归属(功能区/报价项/定材/增扣), 与新建行口径一致
				normoodItemPO.setAreald(itemPO.getQuotationFunctionArea().getQfaId());
				normoodItemPO.setQiid(itemPO.getQiid());
				if (!keepNum || isSameUnit(normoodItemPO, normoodPO)) normoodItemPO.setNoods(noodsPO);
				normoodItemPO.setAtttype(Arrays.asList(AddReduceItemPO.TYPE_COMMON_QUOTATION_INT, AddReduceItemPO.TYPE_CUSTOM_QUOTATION_INT).contains(itemPO.getType()) ? NormoodItemPO.ATTTYPE_COLLECTION_INT : NormoodItemPO.ATTTYPE_SUB_INT);

				if (!keepNum) {
					normoodItemPO.setNormunit(normoodPO.getNormunit());
					normoodItemPO.setNormnum(Arith.mul(itemPO.getInitnum(), normoodPO.getNormnum()));
					normoodItemPO.setStoreunit(normoodPO.getStoreunit());
					normoodItemPO.setStorenum(Arith.mul(itemPO.getInitnum(), normoodPO.getStorenum()));
				}

				normoodItemDao.update(normoodItemPO);

				continue;
			}

			normoodItemPO = NormoodItemPO.factoryToInstance(normtionPO.getIndex());

			normoodItemPO.setQid(normtionVO.getQid());
			normoodItemPO.setSid(itemPO.getArId());
			normoodItemPO.setAreald(itemPO.getQuotationFunctionArea().getQfaId());
			normoodItemPO.setQuoteld(itemPO.getAriId());
			normoodItemPO.setQiid(itemPO.getQiid());
			normoodItemPO.setNgid(normoodPO.getNgid());

			normoodItemPO.setType(NormoodItemPO.TYPE_ADDCUT_INT);
			normoodItemPO.setNormtype(NormoodItemPO.NORMTYPE_MATERIAL_INT);

			if (Arrays.asList(AddReduceItemPO.TYPE_COMMON_QUOTATION_INT, AddReduceItemPO.TYPE_CUSTOM_QUOTATION_INT).contains(itemPO.getType())) {
				normoodItemPO.setAtttype(NormoodItemPO.ATTTYPE_COLLECTION_INT);
			} else {
				normoodItemPO.setAtttype(NormoodItemPO.ATTTYPE_SUB_INT);
			}

			normoodItemPO.setNormunit(normoodPO.getNormunit());
			normoodItemPO.setNormnum(Arith.mul(itemPO.getInitnum(), normoodPO.getNormnum()));
			normoodItemPO.setStoreunit(normoodPO.getStoreunit());
			normoodItemPO.setStorenum(Arith.mul(itemPO.getInitnum(), normoodPO.getStorenum()));
			normoodItemPO.setNoods(noodsPO);

			normoodItemDao.save(normoodItemPO);
		}
		}

		// 工费段: 付款(或开工费)准入通过才生成; 未到阶段保持现状(不 disable 不生成)
		if (makeRice) {

		List<?> addReduceItemMOs = quotationNormriceDao.queryAddReduceItem(addReduceVO.getArId(), schedule);

		for (Object addReduceItemMO : addReduceItemMOs) {

			Object[] data = (Object[]) addReduceItemMO;

			AddReduceItemPO itemPO = (AddReduceItemPO) data[0];
			NormricePO normricePO = (NormricePO) data[1];
			ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[2];

			NormriceItemPO normriceItemPO = normriceItemDao.queryNormriceItem(normtionPO.getIndex(), addReduceVO.getArId(), itemPO.getAriId(), normricePO.getNpid(), NormriceItemPO.TYPE_ADDCUT_INT);

			if (normriceItemPO != null) {

				if (!keepNum || normriceItemPO.getStatus() == NormriceItemPO.STATUS_DISABLED_INT) normriceItemPO.setStatus(NormriceItemPO.STATUS_INIT_INT);

				// 复用已有行时同步刷新来源归属(功能区/报价项/增扣), 与新建行口径一致
				normriceItemPO.setAreald(itemPO.getQuotationFunctionArea().getQfaId());
				normriceItemPO.setQiid(itemPO.getQiid());
				normriceItemPO.setAtttype(Arrays.asList(AddReduceItemPO.TYPE_COMMON_QUOTATION_INT, AddReduceItemPO.TYPE_CUSTOM_QUOTATION_INT).contains(itemPO.getType()) ? NormriceItemPO.ATTTYPE_COLLECTION_INT : NormriceItemPO.ATTTYPE_SUB_INT);

				normriceItemPO.setConstructionNode(constructionNodePO);

				normriceItemPO.setName(constructionNodePO.getName());
				normriceItemPO.setUnit(normricePO.getUnit());
				normriceItemPO.setTrannum(normricePO.getTrannum());
				normriceItemPO.setSalary(normricePO.getSalary());
				if (!keepNum) normriceItemPO.setNum(itemPO.getInitnum());

				normriceItemDao.update(normriceItemPO);

				continue;
			}

			normriceItemPO = NormriceItemPO.factoryToInstance(normtionPO.getIndex());

			normriceItemPO.setQid(normtionVO.getQid());
			normriceItemPO.setSid(itemPO.getArId());
			normriceItemPO.setAreald(itemPO.getQuotationFunctionArea().getQfaId());
			normriceItemPO.setQuoteld(itemPO.getAriId());
			normriceItemPO.setQiid(itemPO.getQiid());
			normriceItemPO.setNpid(normricePO.getNpid());

			normriceItemPO.setType(NormriceItemPO.TYPE_ADDCUT_INT);
			normriceItemPO.setNormtype(NormriceItemPO.NORMTYPE_WORKFEE_INT);

			if (Arrays.asList(AddReduceItemPO.TYPE_COMMON_QUOTATION_INT, AddReduceItemPO.TYPE_CUSTOM_QUOTATION_INT).contains(itemPO.getType())) {
				normriceItemPO.setAtttype(NormoodItemPO.ATTTYPE_COLLECTION_INT);
			} else {
				normriceItemPO.setAtttype(NormoodItemPO.ATTTYPE_SUB_INT);
			}

			normriceItemPO.setConstructionNode(constructionNodePO);

			normriceItemPO.setName(constructionNodePO.getName());
			normriceItemPO.setUnit(normricePO.getUnit());
			normriceItemPO.setTrannum(normricePO.getTrannum());
			normriceItemPO.setSalary(normricePO.getSalary());
			normriceItemPO.setNum(itemPO.getInitnum());

			normriceItemDao.save(normriceItemPO);
		}
		}

		// 工时段: 与工费同口径(付款/开工费后生成)
		if (makeTime) {

		List<?> addReduceItemTimeMOs = quotationNormtimeDao.queryAddReduceItem(addReduceVO.getArId(), schedule);

		for (Object addReduceItemTimeMO : addReduceItemTimeMOs) {

			Object[] data = (Object[]) addReduceItemTimeMO;

			AddReduceItemPO itemPO = (AddReduceItemPO) data[0];
			NormtimePO normtimePO = (NormtimePO) data[1];
			ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[2];

			NormtimeItemPO normtimeItemPO = normtimeItemDao.queryNormtimeItem(addReduceVO.getArId(), itemPO.getAriId(), normtimePO.getNtid(), NormtimeItemPO.TYPE_ADDCUT_INT);

			if (normtimeItemPO != null) {

				if (!keepNum || normtimeItemPO.getStatus() == NormtimeItemPO.STATUS_DISABLED_INT) normtimeItemPO.setStatus(NormtimeItemPO.STATUS_INIT_INT);

				// 复用已有行时同步刷新来源归属(功能区/报价项/增扣), 与新建行口径一致
				normtimeItemPO.setAreald(itemPO.getQuotationFunctionArea().getQfaId());
				normtimeItemPO.setQiid(itemPO.getQiid());
				normtimeItemPO.setAtttype(Arrays.asList(AddReduceItemPO.TYPE_COMMON_QUOTATION_INT, AddReduceItemPO.TYPE_CUSTOM_QUOTATION_INT).contains(itemPO.getType()) ? NormtimeItemPO.ATTTYPE_COLLECTION_INT : NormtimeItemPO.ATTTYPE_SUB_INT);

				normtimeItemPO.setConstructionNode(constructionNodePO);

				normtimeItemPO.setName(constructionNodePO.getName());
				normtimeItemPO.setUnit(normtimePO.getUnit());
				normtimeItemPO.setTrannum(normtimePO.getTrannum());
				normtimeItemPO.setWorkdays(normtimePO.getWorkdays().intValue());
				if (!keepNum) normtimeItemPO.setNum(itemPO.getInitnum());

				normtimeItemDao.update(normtimeItemPO);

				continue;
			}

			normtimeItemPO = new NormtimeItemPO();

			normtimeItemPO.setQid(normtionVO.getQid());
			normtimeItemPO.setSid(itemPO.getArId());
			normtimeItemPO.setAreald(itemPO.getQuotationFunctionArea().getQfaId());
			normtimeItemPO.setQuoteld(itemPO.getAriId());
			normtimeItemPO.setQiid(itemPO.getQiid());
			normtimeItemPO.setNtid(normtimePO.getNtid());

			normtimeItemPO.setType(NormtimeItemPO.TYPE_ADDCUT_INT);
			normtimeItemPO.setNormtype(NormtimeItemPO.NORMTYPE_WORKDAYS_INT);

			if (Arrays.asList(AddReduceItemPO.TYPE_COMMON_QUOTATION_INT, AddReduceItemPO.TYPE_CUSTOM_QUOTATION_INT).contains(itemPO.getType())) {
				normtimeItemPO.setAtttype(NormtimeItemPO.ATTTYPE_COLLECTION_INT);
			} else {
				normtimeItemPO.setAtttype(NormtimeItemPO.ATTTYPE_SUB_INT);
			}

			normtimeItemPO.setConstructionNode(constructionNodePO);

			normtimeItemPO.setName(constructionNodePO.getName());
			normtimeItemPO.setUnit(normtimePO.getUnit());
			normtimeItemPO.setTrannum(normtimePO.getTrannum());
			normtimeItemPO.setWorkdays(normtimePO.getWorkdays().intValue());
			normtimeItemPO.setNum(itemPO.getInitnum());

			normtimeItemDao.save(normtimeItemPO);
		}
		}

		// 🔴 时序守卫: 清理 delete 前必须先 flush —— 复活行的 update(内存status=0)延迟到此刻才发SQL,
		// 若先执行 DELETE WHERE status=1 会把「内存已复活但DB仍是status=1」的行物理删除, 提交flush时报StaleStateException(0/1)
		normoodItemDao.flush();
		normriceItemDao.flush();
		// 重算自清理: 只回收本增减单(sid=arId)的 DISABLED 旧明细, 不波及同报价下其他增减单
		if (isMake(itemType, ITEMTYPE_OOD_STR)) normoodItemDao.deleteNormoodItemBySource(normtionPO.getIndex(), normtionVO.getQid(), addReduceVO.getArId(), NormoodItemPO.TYPE_ADDCUT_INT, NormoodItemPO.STATUS_DISABLED_INT);
		if (isMake(itemType, ITEMTYPE_RICE_STR)) normriceItemDao.deleteNormriceItemBySource(normtionPO.getIndex(), normtionVO.getQid(), addReduceVO.getArId(), NormriceItemPO.TYPE_ADDCUT_INT, NormriceItemPO.STATUS_DISABLED_INT);
		if (isMake(itemType, ITEMTYPE_TIME_STR)) normtimeItemDao.deleteNormtimeItemBySource(normtionVO.getQid(), addReduceVO.getArId(), NormtimeItemPO.TYPE_ADDCUT_INT, NormtimeItemPO.STATUS_DISABLED_INT);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int printNormtion(NormtionVO normtionVO) throws FLException {

		NormtionPO normtionPO = queryNormtionByQid(normtionVO.getQid());

		if (normtionPO == null) {
			throw new FLException(200071, "报价定额不存在");
		}

		normtionPO.setMoodPrintNum(normtionVO.getMoodPrintNum() + 1);
		normtionPO.setMricePriceNum(normtionVO.getMricePriceNum() + 1);

		normtionDao.update(normtionPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int addNormtion(NormtionVO normtionVO, String userId) throws FLException {

		QuotationPO quotationPO = quotationDao.get(normtionVO.getQid());

		if (quotationPO == null) {
			throw new FLException(200003, "报价不存在");
		}

		// 定额单对应装修单的默认报价
		if (quotationPO.getDefaults() != QuotationPO.DEFAULTS_DEFAULT_INT) {

			QuotationPO defaultPO = quotationDao.queryQuotationForDefaultByOrderId(quotationPO.getOrderId());

			if (defaultPO != null) {
				quotationPO = defaultPO;
			}
		}

		NormtionPO normtionPO = normtionDao.queryNormtion(quotationPO.getOrderId(), quotationPO.getQid());

		if (normtionPO == null) {

			normtionPO = new NormtionPO();

			normtionPO.setQid(quotationPO.getQid());
			normtionPO.setOrderId(quotationPO.getOrderId());

			normtionPO.setCreater(userDao.queryUserByUserId(userId));
			normtionPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
			normtionPO.setIndex(assignIndex());

			normtionDao.save(normtionPO);

			return 0;
		}

		if (normtionPO.getQid() == quotationPO.getQid()) return 0;

		// 默认报价已切换: 定额单跟随新默认报价; 拆单锁属于原报价的明细, 须解除, 否则新报价项不会生成定额
		if (normtionPO.getSplit() == NormtionPO.SPLIT_LOCKED_INT) {

			normtionPO.setSplit(NormtionPO.SPLIT_NONE_INT);

			normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMTION_SPLIT_INT, NormChangeRecordPO.CHANGETYPE_DISABLE_INT, userId).orderId(normtionPO.getOrderId()).qid(quotationPO.getQid()).refId(normtionPO.getNid()).before("拆单: 已锁定").after("拆单: 已解除(切换默认报价)"));
		}

		// 人工锁定同属原报价, 一并解除, 否则新报价一直带着旧锁无法编辑
		if (normtionPO.getLockStatus() == NormtionPO.LOCK_STATUS_LOCKED_INT) {

			normtionPO.setLockStatus(NormtionPO.LOCK_STATUS_INIT_INT);

			normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMTION_SPLIT_INT, NormChangeRecordPO.CHANGETYPE_DISABLE_INT, userId).orderId(normtionPO.getOrderId()).qid(quotationPO.getQid()).refId(normtionPO.getNid()).before("定额单锁定: 已锁定").after("定额单锁定: 已解除(切换默认报价)"));
		}

		normtionPO.setQid(quotationPO.getQid());

		normtionDao.update(normtionPO);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int createNormtion(NormtionVO normtionVO, String userId, int company) throws FLException {

		String orderId = normtionVO == null ? null : StringUtils.trimToNull(normtionVO.getOrderId());

		DecorationPO decorationPO = orderId == null ? null : decorationDao.queryDecorationByOrderId(orderId);

		// 列表按公司隔离, 其他公司的装修单同样按不存在处理
		if (decorationPO == null || decorationPO.getCompany() != company) {
			throw new FLException(140013, "装修单不存在");
		}

		QuotationPO quotationPO = quotationDao.queryQuotationForDefaultByOrderId(decorationPO.getOrderId());

		if (quotationPO == null) {
			throw new FLException(200003, "报价不存在");
		}

		if (normtionDao.queryNormtion(quotationPO.getOrderId(), quotationPO.getQid()) != null) {
			throw new FLException(200188, "该装修单已有定额单, 无需创建");
		}

		return addNormtion(new NormtionVO(quotationPO.getOrderId(), quotationPO.getQid()), userId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateNormtionForStatus(NormtionVO normtionVO, String userId) throws FLException {

		NormtionPO normtionPO = normtionDao.get(normtionVO.getNid());

		if (normtionPO == null) {
			throw new FLException(200180, "定额单不存在");
		}

		short oldStatus = normtionPO.getStatus();

		if (oldStatus != normtionVO.getStatus()) {

			normtionPO.setStatus(normtionVO.getStatus());

			normtionDao.update(normtionPO);

			// 变更记录: 定额单启用/禁用
			normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMTION_STATUS_INT, normtionVO.getStatus() == NormtionPO.STATUS_INIT_INT ? NormChangeRecordPO.CHANGETYPE_ENABLE_INT : NormChangeRecordPO.CHANGETYPE_DISABLE_INT, userId).orderId(normtionPO.getOrderId()).qid(normtionPO.getQid()).refId(normtionPO.getNid()).before(String.format("状态: %s", oldStatus == NormtionPO.STATUS_INIT_INT ? "启用" : "禁用")).after(String.format("状态: %s", normtionVO.getStatus() == NormtionPO.STATUS_INIT_INT ? "启用" : "禁用")));
		}

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int splitNormtion(NormtionVO normtionVO, String userId) throws FLException {

		if (normtionVO == null) {
			throw new FLException(200180, "定额单不存在");
		}

		NormtionPO normtionPO = checkNormtion(normtionVO.getQid());

		if (normtionPO.getSplit() == NormtionPO.SPLIT_LOCKED_INT) {
			return 0;
		}

		checkLocked(normtionPO);

		normtionPO.setSplit(NormtionPO.SPLIT_LOCKED_INT);

		normtionDao.update(normtionPO);

		// 变更记录: 拆单锁定
		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMTION_SPLIT_INT, NormChangeRecordPO.CHANGETYPE_ENABLE_INT, userId).orderId(normtionPO.getOrderId()).qid(normtionPO.getQid()).refId(normtionPO.getNid()).before("拆单: 未锁定").after("拆单: 已锁定(进入拆单页)"));

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int unsplitNormtion(NormtionVO normtionVO, String userId) throws FLException {

		if (normtionVO == null || normtionVO.getNid() == null) {
			throw new FLException(200180, "定额单不存在");
		}

		NormtionPO normtionPO = normtionDao.get(normtionVO.getNid());

		if (normtionPO == null) {
			throw new FLException(200180, "定额单不存在");
		}

		if (normtionPO.getSplit() != NormtionPO.SPLIT_LOCKED_INT) {
			return 0;
		}

		checkLocked(normtionPO);

		normtionPO.setSplit(NormtionPO.SPLIT_NONE_INT);

		normtionDao.update(normtionPO);

		// 变更记录: 回退拆单(之后可按基础数据重新生成, 手改数量会被覆盖)
		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMTION_SPLIT_INT, NormChangeRecordPO.CHANGETYPE_DISABLE_INT, userId).orderId(normtionPO.getOrderId()).qid(normtionPO.getQid()).refId(normtionPO.getNid()).before("拆单: 已锁定").after("拆单: 已回退"));

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int confirmNormtionSource(NormtionVO normtionVO, short type, long quoteld, String userId) throws FLException {

		NormtionPO normtionPO = checkNormtion(normtionVO.getQid());

		checkLocked(normtionPO.getQid(), type);

		// 拆单状态才允许项目确认: 未拆单单据由 makeNormtion 整单覆盖生成, 逐项确认无意义
		if (normtionPO.getSplit() != NormtionPO.SPLIT_LOCKED_INT) {
			throw new FLException(200140, "未拆单不允许项目确认");
		}

		// type=3 定额附加走既有单条确认流(confirmNormriceItem), 不经项目确认
		if (type == NormriceItemPO.TYPE_QUOTA_INT) {
			throw new FLException(200143, "定额附加项请走附加项确认流程");
		}

		int affected = 0;

		affected += normriceItemDao.confirmNormtionItemBySource(normtionPO.getIndex(), normtionPO.getQid(), type, quoteld, userId);

		affected += normoodItemDao.confirmNormtionItemBySource(normtionPO.getIndex(), normtionPO.getQid(), type, quoteld, userId);

		affected += normtimeItemDao.confirmNormtionItemBySource(normtionPO.getQid(), type, quoteld, userId);

		if (affected == 0) {
			throw new FLException(200142, "项目无待确认定额明细");
		}

		// 变更记录: 项目确认(来源项目快照)
		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMTION_SPLIT_INT, NormChangeRecordPO.CHANGETYPE_UPDATE_INT, userId).orderId(normtionPO.getOrderId()).qid(normtionPO.getQid()).refId(quoteld).before("项目确认: 待确认").after("项目确认: 已确认(type=" + type + ")"));

		return affected;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int lockNormtion(NormtionVO normtionVO, String userId) throws FLException {

		NormtionPO normtionPO = checkNormtion(normtionVO.getQid());

		if (normtionPO.getLockStatus() == NormtionPO.LOCK_STATUS_LOCKED_INT) {
			throw new FLException(200183, "定额单已锁定");
		}

		normtionPO.setLockStatus(NormtionPO.LOCK_STATUS_LOCKED_INT);

		normtionDao.update(normtionPO);

		// 变更记录: 定额单锁定
		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMTION_SPLIT_INT, NormChangeRecordPO.CHANGETYPE_ENABLE_INT, userId).orderId(normtionPO.getOrderId()).qid(normtionPO.getQid()).refId(normtionPO.getNid()).before("定额单锁定: 未锁定").after("定额单锁定: 已锁定"));

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int unlockNormtion(NormtionVO normtionVO, String userId) throws FLException {

		NormtionPO normtionPO = checkNormtion(normtionVO.getQid());

		if (normtionPO.getLockStatus() != NormtionPO.LOCK_STATUS_LOCKED_INT) {
			throw new FLException(200184, "定额单未锁定");
		}

		normtionPO.setLockStatus(NormtionPO.LOCK_STATUS_INIT_INT);

		normtionDao.update(normtionPO);

		// 变更记录: 定额单解锁
		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMTION_SPLIT_INT, NormChangeRecordPO.CHANGETYPE_DISABLE_INT, userId).orderId(normtionPO.getOrderId()).qid(normtionPO.getQid()).refId(normtionPO.getNid()).before("定额单锁定: 已锁定").after("定额单锁定: 未锁定"));

		return 0;
	}

	@Override
	public short queryNormtionLockStatus(NormtionVO normtionVO) throws FLException {

		return checkNormtion(normtionVO.getQid()).getLockStatus();
	}

	@Override
	public void checkLocked(long qid, short type) throws FLException {

		if (isLockType(type) && normtionDao.isLocked(qid)) {
			throw new FLException(200185, "定额单已锁定, 不可操作");
		}
	}

	// 受定额单锁定管控的明细类型: 报价/拓展; 增减与定额附加项锁定后仍可操作
	private static boolean isLockType(short type) {
		return type == NormriceItemPO.TYPE_OFFER_INT || type == NormriceItemPO.TYPE_EXPAND_INT;
	}

	private static void checkLocked(NormtionPO normtionPO) throws FLException {

		if (normtionPO.getLockStatus() == NormtionPO.LOCK_STATUS_LOCKED_INT) {
			throw new FLException(200185, "定额单已锁定, 不可操作");
		}
	}

	// 明细行类型(0报价/1拓展/2增减/3定额附加)
	private short queryItemType(NormtionPO normtionPO, String itemType, long itemId) throws FLException {

		if ("rice".equals(itemType)) {

			NormriceItemPO normriceItemPO = normriceItemDao.getNormriceItem(normtionPO.getIndex(), itemId);

			if (normriceItemPO != null) return normriceItemPO.getType();
		} else if ("ood".equals(itemType)) {

			NormoodItemPO normoodItemPO = normoodItemDao.getNormoodItem(normtionPO.getIndex(), itemId);

			if (normoodItemPO != null) return normoodItemPO.getType();
		} else if ("time".equals(itemType)) {

			NormtimeItemPO normtimeItemPO = normtimeItemDao.get(itemId);

			if (normtimeItemPO != null) return normtimeItemPO.getType();
		}

		throw new FLException(200145, "定额明细不存在");
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int confirmNormtionItem(NormtionVO normtionVO, String itemType, long itemId, String userId) throws FLException {

		NormtionPO normtionPO = checkNormtion(normtionVO.getQid());

		checkLocked(normtionPO.getQid(), queryItemType(normtionPO, itemType, itemId));

		// 版本拆单标识同步(在拆单闸判定前落锁): 配了版本拆单标识的报价, 行确认即带入拆单口径
		syncSplitFromVersion(quotationDao.get(normtionVO.getQid()), normtionPO, userId);

		// 拆单状态才允许行确认(与项目组确认同闸): 未拆单单据由 makeNormtion 整单覆盖生成, 逐行确认无意义
		if (normtionPO.getSplit() != NormtionPO.SPLIT_LOCKED_INT) {
			throw new FLException(200140, "未拆单不允许项目确认");
		}

		int affected;

		// 分派三表单条确认(复用既有DAO, 附加项type=3行的重复确认与专属流语义一致无冲突)
		if ("rice".equals(itemType)) {
			affected = normriceItemDao.confirmNormriceItem(normtionPO.getIndex(), normtionPO.getQid(), itemId, userId);
		} else if ("ood".equals(itemType)) {
			affected = normoodItemDao.confirmNormoodItem(normtionPO.getIndex(), normtionPO.getQid(), itemId, userId);
		} else if ("time".equals(itemType)) {
			affected = normtimeItemDao.confirmNormtimeItem(normtionPO.getQid(), itemId, userId);
		} else {
			throw new FLException(200145, "定额明细不存在");
		}

		if (affected == 0) {
			throw new FLException(200145, "定额明细不存在");
		}

		// 变更记录: 行确认
		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMTION_SPLIT_INT, NormChangeRecordPO.CHANGETYPE_UPDATE_INT, userId).orderId(normtionPO.getOrderId()).qid(normtionPO.getQid()).refId(itemId).before("行确认: 待确认").after("行确认: 已确认(" + itemType + ")"));

		return affected;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int confirmNormtionArea(NormtionVO normtionVO, long areaId, String userId) throws FLException {

		NormtionPO normtionPO = checkNormtion(normtionVO.getQid());

		// 功能区确认会批量确认区内报价/拓展明细, 锁定后整体不可用(增减明细走行确认)
		checkLocked(normtionPO);

		// 拆单状态才允许功能区确认(同项目确认口径)
		if (normtionPO.getSplit() != NormtionPO.SPLIT_LOCKED_INT) {
			throw new FLException(200140, "未拆单不允许项目确认");
		}

		int affected = 0;

		affected += normriceItemDao.confirmNormtionItemByArea(normtionPO.getIndex(), normtionPO.getQid(), areaId, userId);

		affected += normoodItemDao.confirmNormtionItemByArea(normtionPO.getIndex(), normtionPO.getQid(), areaId, userId);

		affected += normtimeItemDao.confirmNormtionItemByArea(normtionPO.getQid(), areaId, userId);

		if (affected == 0) {
			throw new FLException(200142, "项目无待确认定额明细");
		}

		// 变更记录: 功能区确认
		normChangeRecordDao.save(new NormChangeRecordPO().init(NormChangeRecordPO.TYPE_NORMTION_SPLIT_INT, NormChangeRecordPO.CHANGETYPE_UPDATE_INT, userId).orderId(normtionPO.getOrderId()).qid(normtionPO.getQid()).refId(areaId).before("功能区确认: 有待确认").after("功能区确认: 已确认(areaId=" + areaId + ")"));

		return affected;
	}

	@Override
	public List<QuotationFunctionAreaVO> queryQuotationNormtime(QuotationVO quotationVO, Short schedule) throws FLException {

		List<QuotationFunctionAreaPO> quotationFunctionAreaPOs = quotationFunctionAreaDao.queryQuotationFunctionAreaByQuotationId(quotationVO.getQid());
		List<QuotationFunctionAreaVO> quotationFunctionAreaVOs = new ArrayList<QuotationFunctionAreaVO>();

		for (QuotationFunctionAreaPO quotationFunctionAreaPO : quotationFunctionAreaPOs) {

			QuotationFunctionAreaVO quotationFunctionAreaVO = new QuotationFunctionAreaVO();

			BeanUtil.copyProperties(quotationFunctionAreaPO, quotationFunctionAreaVO);

			List<QuotationFunctionAreaItemVO> quotationFunctionAreaItemVOs = new ArrayList<QuotationFunctionAreaItemVO>();
			List<?> quotationFunctionAreaItemMOs = quotationNormtimeDao.queryQuotationFunctionAreaItem(quotationFunctionAreaPO.getIndex(), quotationFunctionAreaPO.getQfaId(), schedule);

			for (Object quotationFunctionAreaItemMO : quotationFunctionAreaItemMOs) {

				Object[] data = (Object[]) quotationFunctionAreaItemMO;

				QuotationFunctionAreaItemMO item = (QuotationFunctionAreaItemMO) data[0];
				NormtimePO normtimePO = (NormtimePO) data[1];
				ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[2];

				QuotationFunctionAreaItemVO quotationFunctionAreaItemVO = new QuotationFunctionAreaItemVO();
				quotationFunctionAreaItemVO.setNormtime(new NormtimeVO(new ConstructionNodeVO(), null));

				BeanUtil.copyProperties(item, quotationFunctionAreaItemVO, Arrays.asList("normood", "normrice"));

				BeanUtil.copyProperties(normtimePO, quotationFunctionAreaItemVO.getNormtime(), Arrays.asList("constructionNode", "quotationItem"));
				BeanUtil.copyProperties(constructionNodePO, quotationFunctionAreaItemVO.getNormtime().getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

				quotationFunctionAreaItemVO.setQuotationFunctionAreaId(quotationFunctionAreaPO.getQfaId());

				quotationFunctionAreaItemVOs.add(quotationFunctionAreaItemVO);
			}

			quotationFunctionAreaVO.setQuotationFunctionAreaItems(quotationFunctionAreaItemVOs);

			quotationFunctionAreaVOs.add(quotationFunctionAreaVO);
		}

		return quotationFunctionAreaVOs;
	}

	@Override
	public List<ExtensionVO> queryExtensionNormtime(ExtensionVO extensionVO, Short schedule) throws FLException {

		List<ExtensionPO> extensionPOs = extensionDao.queryExtensionByOrderId(extensionVO.getOrderId());
		List<ExtensionVO> extensionVOs = new ArrayList<ExtensionVO>();

		for (ExtensionPO extensionPO : extensionPOs) {

			extensionVO = new ExtensionVO();

			BeanUtil.copyPropertie(extensionPO, extensionVO, Arrays.asList("creater"));

			List<ExtensionItemVO> extensionItemVOs = new ArrayList<ExtensionItemVO>();
			List<?> extensionItemMOs = quotationNormtimeDao.queryExtensionItem(extensionPO.getEid(), schedule);

			for (Object extensionItemMO : extensionItemMOs) {

				Object[] data = (Object[]) extensionItemMO;

				ExtensionItemPO extensionItemPO = (ExtensionItemPO) data[0];
				NormtimePO normtimePO = (NormtimePO) data[1];
				ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[2];

				ExtensionItemVO extensionItemVO = new ExtensionItemVO();
				extensionItemVO.setNormtime(new NormtimeVO(new ConstructionNodeVO(), null));

				BeanUtil.copyProperties(extensionItemPO, extensionItemVO, Arrays.asList("quotationFunctionArea"));

				BeanUtil.copyProperties(normtimePO, extensionItemVO.getNormtime(), Arrays.asList("constructionNode", "quotationItem"));
				BeanUtil.copyProperties(constructionNodePO, extensionItemVO.getNormtime().getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

				extensionItemVO.setQuotationFunctionAreaId(extensionItemPO.getQuotationFunctionArea().getQfaId());
				extensionItemVO.setQuotationFunctionAreaName(extensionItemPO.getQuotationFunctionArea().getFunctionAreaName());

				extensionItemVOs.add(extensionItemVO);
			}

			extensionVO.setExtensionItems(extensionItemVOs);

			extensionVOs.add(extensionVO);
		}

		return extensionVOs;
	}

	@Override
	public List<AddReduceVO> queryAddReduceNormtime(AddReduceVO addReduceVO, Short schedule) throws FLException {

		List<AddReducePO> addReducePOs = addReduceDao.queryAddReduceByOrderId(addReduceVO.getOrderId());
		List<AddReduceVO> addReduceVOs = new ArrayList<AddReduceVO>();

		Short status = addReduceVO.getStatus();

		for (AddReducePO addReducePO : addReducePOs) {

			if (status == null && !Arrays.asList(AddReducePO.STATUS_PAYED_INT, AddReducePO.STATUS_CONFIRMED_INT).contains(addReducePO.getStatus()) && addReducePO.getType() == AddReducePO.TYPE_ADD_INT && addReducePO.getPaytype() == AddReducePO.PAYTYPE_PAY_INT) continue;

			addReduceVO = new AddReduceVO();

			BeanUtil.copyPropertie(addReducePO, addReduceVO, Arrays.asList("creater", "constructionNode"));

			List<AddReduceItemVO> addReduceItemVOs = new ArrayList<AddReduceItemVO>();
			List<?> addReduceItemMOs = quotationNormtimeDao.queryAddReduceItem(addReducePO.getArId(), schedule);

			for (Object addReduceItemMO : addReduceItemMOs) {

				Object[] data = (Object[]) addReduceItemMO;

				AddReduceItemPO addReduceItemPO = (AddReduceItemPO) data[0];
				NormtimePO normtimePO = (NormtimePO) data[1];
				ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[2];

				AddReduceItemVO addReduceItemVO = new AddReduceItemVO();
				addReduceItemVO.setNormtime(new NormtimeVO(new ConstructionNodeVO(), null));

				BeanUtil.copyProperties(addReduceItemPO, addReduceItemVO);

				BeanUtil.copyProperties(normtimePO, addReduceItemVO.getNormtime(), Arrays.asList("constructionNode", "quotationItem"));
				BeanUtil.copyProperties(constructionNodePO, addReduceItemVO.getNormtime().getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

				addReduceItemVO.setQuotationFunctionAreaId(addReduceItemPO.getQuotationFunctionArea().getQfaId());
				addReduceItemVO.setQuotationFunctionAreaName(addReduceItemPO.getQuotationFunctionArea().getFunctionAreaName());

				addReduceItemVOs.add(addReduceItemVO);
			}

			addReduceVO.setAddReduceItems(addReduceItemVOs);

			addReduceVOs.add(addReduceVO);
		}

		return addReduceVOs;
	}

	@Override
	public List<NormtimeVO> amountQuotationNormtime(QuotationVO quotationVO) throws FLException {

		List<QuotationFunctionAreaPO> QuotationFunctionAreaPOs = quotationFunctionAreaDao.queryQuotationFunctionAreaByQuotationId(quotationVO.getQid());

		List<NormtimeVO> normtimeVOs = new ArrayList<NormtimeVO>();

		for (QuotationFunctionAreaPO quotationFunctionAreaPO : QuotationFunctionAreaPOs) {

			List<?> normtimes = quotationNormtimeDao.amountQuotationNormtime(quotationFunctionAreaPO.getIndex(), quotationFunctionAreaPO.getQfaId());

			for (Object normtime : normtimes) {

				Object[] data = (Object[]) normtime;

				NormtimePO normtimePO = (NormtimePO) data[0];
				ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[1];
				Double totalDays = (Double) data[2];
				Integer num = (Integer) data[4];

				NormtimeVO normtimeVO = new NormtimeVO(new ConstructionNodeVO(), null);

				BeanUtil.copyProperties(normtimePO, normtimeVO, Arrays.asList("constructionNode", "quotationItem"));
				BeanUtil.copyProperties(constructionNodePO, normtimeVO.getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

				normtimeVO.setTotalDays(new java.math.BigDecimal(totalDays));
				normtimeVO.setNum(num);

				normtimeVOs.add(normtimeVO);
			}
		}

		return normtimeVOs;
	}

	@Override
	public List<NormtimeVO> amountExtensionNormtime(ExtensionVO extensionVO) throws FLException {

		List<ExtensionPO> extensionPOs = extensionDao.queryExtensionByOrderId(extensionVO.getOrderId());

		List<NormtimeVO> normtimeVOs = new ArrayList<NormtimeVO>();

		for (ExtensionPO extensionPO : extensionPOs) {

			List<?> normtimes = quotationNormtimeDao.amountExtensionNormtime(extensionPO.getEid());

			for (Object normtime : normtimes) {

				Object[] data = (Object[]) normtime;

				NormtimePO normtimePO = (NormtimePO) data[0];
				ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[1];
				Double totalDays = (Double) data[2];
				Integer num = (Integer) data[4];

				NormtimeVO normtimeVO = new NormtimeVO(new ConstructionNodeVO(), null);

				BeanUtil.copyProperties(normtimePO, normtimeVO, Arrays.asList("constructionNode", "quotationItem"));
				BeanUtil.copyProperties(constructionNodePO, normtimeVO.getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

				normtimeVO.setTotalDays(new java.math.BigDecimal(totalDays));
				normtimeVO.setNum(num);

				normtimeVOs.add(normtimeVO);
			}
		}

		return normtimeVOs;
	}

	@Override
	public List<NormtimeVO> amountAddReduceNormtime(AddReduceVO addReduceVO) throws FLException {

		List<AddReducePO> addReducePOs = addReduceDao.queryAddReduceByOrderId(addReduceVO.getOrderId());

		List<NormtimeVO> normtimeVOs = new ArrayList<NormtimeVO>();

		for (AddReducePO addReducePO : addReducePOs) {

			List<?> normtimes = quotationNormtimeDao.amountAddReduceNormtime(addReducePO.getArId());

			for (Object normtime : normtimes) {

				Object[] data = (Object[]) normtime;

				NormtimePO normtimePO = (NormtimePO) data[0];
				ConstructionNodePO constructionNodePO = (ConstructionNodePO) data[1];
				Double totalDays = (Double) data[2];
				Integer num = (Integer) data[4];

				NormtimeVO normtimeVO = new NormtimeVO(new ConstructionNodeVO(), null);

				BeanUtil.copyProperties(normtimePO, normtimeVO, Arrays.asList("constructionNode", "quotationItem"));
				BeanUtil.copyProperties(constructionNodePO, normtimeVO.getConstructionNode(), Arrays.asList("startSurvey", "endSurvey"));

				normtimeVO.setTotalDays(new java.math.BigDecimal(totalDays));
				normtimeVO.setNum(num);

				normtimeVOs.add(normtimeVO);
			}
		}

		return normtimeVOs;
	}

	/**
	 * 定额明细分表路由批次: systemConfig normtionIndex 决定新建定额单的 index, 0=原表 normxxxitem, >0=normxxxitem{index} 分表(与 qfai 的 quotationFunctionAreaIndex 同款机制)
	 */
	private int assignIndex() {

		SystemConfigPO systemConfigPO = systemConfigDao.querySystemConfig("normtionIndex");

		return systemConfigPO == null ? 0 : Integer.valueOf(systemConfigPO.getValue());
	}
}

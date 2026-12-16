package com.fanglin.quotation.service;

import java.util.List;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.quotation.vo.NormoodItemVO;
import com.fanglin.quotation.vo.QuotationVO;

public interface NormoodItemService {

	public List<NormoodItemVO> queryNormoodItem(NormoodItemVO normoodItem);

	public List<NormoodItemVO> queryNormoodItemByType(NormoodItemVO normoodItem);

	public List<NormoodItemVO> addNormoodItem(QuotationVO quotationVO, List<NormoodItemVO> normoodItemVOs, String userId) throws FLException;

	public int deleteNormoodItem(NormoodItemVO normoodItemVO, String userId) throws FLException;

	public int updateNormoodItemForNum(NormoodItemVO normoodItemVO, String userId) throws FLException;

	public int amountNormoodItem(NormoodItemVO normoodItemVO);

	// 附加材料(type=3)确认(normtionSplit 页面): 确认后计入辅料量
	public int confirmNormoodItem(NormoodItemVO normoodItemVO, String userId) throws FLException;

	// 附加材料(type=3)驳回: 不计入辅料量
	public int rejectNormoodItem(NormoodItemVO normoodItemVO) throws FLException;

}

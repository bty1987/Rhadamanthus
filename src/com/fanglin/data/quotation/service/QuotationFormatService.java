package com.fanglin.data.quotation.service;

import java.util.List;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.data.quotation.vo.QuotationFormatVO;
import com.fanglin.utils.Paging;

public interface QuotationFormatService {

	public void pageQuotationFormat(Paging paging, List<Filter> filters);

	public List<QuotationFormatVO> queryQuotationFormat(QuotationFormatVO quotationFormatVO);

	public List<QuotationFormatVO> queryQuotationFormatByQcid(Long qcid, List<Filter> filters);

	public int addQuotationFormat(QuotationFormatVO quotationFormatVO) throws FLException;

	public int updateQuotationFormat(QuotationFormatVO quotationFormatVO) throws FLException;

	public int updateQuotationFormatForStatus(QuotationFormatVO quotationFormatVO) throws FLException;

	public int deleteQuotationFormat(QuotationFormatVO quotationFormatVO);

}

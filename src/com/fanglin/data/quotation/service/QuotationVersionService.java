/**
 * @File Name		: QuotationVersionService.java
 * @Package   	: com.fanglin.service
 * @Version		: 1.0
 * @Date			: 2014-7-25
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.data.quotation.service;

import java.util.List;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.data.quotation.vo.QuotationVersionVO;
import com.fanglin.utils.Paging;

public interface QuotationVersionService {

	public void pageQuotationVersion(Paging paging, List<Filter> filters, int company);

	public List<QuotationVersionVO> queryQuotationVersion(int company);

	public QuotationVersionVO queryQuotationVersionById(QuotationVersionVO quotationVersionVO) throws FLException;

	public void saveQuotationVersion(QuotationVersionVO quotationVersionVO, int company) throws FLException;

	public void updateQuotationVersion(QuotationVersionVO quotationVersionVO) throws FLException;

	public int updateQuotationVersionForDefault(QuotationVersionVO quotationVersionVO, int company) throws FLException;

	public int updateQuotationVersionForStatus(QuotationVersionVO quotationVersionVO) throws FLException;

}

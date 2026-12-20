package com.fanglin.quotation.service;

import java.util.List;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.quotation.vo.RuotationVO;
import com.fanglin.utils.Paging;

public interface RuotationService {

	public void pageRuotation(Paging paging, List<Filter> filters, Integer company) throws FLException;

	public RuotationVO queryRuotationById(RuotationVO ruotationVO) throws FLException;

	public RuotationVO queryRuotationByOrderId(RuotationVO ruotationVO) throws FLException;

	public int addRuotation(RuotationVO ruotationVO, String userId) throws FLException;

	public int updateRuotation(RuotationVO ruotationVO) throws FLException;

	public int deleteRuotation(RuotationVO ruotationVO) throws FLException;

	public int obsoleteRuotation(RuotationVO ruotationVO) throws FLException;

	/**
	 * 合同终止退报单硬约束(线上开关 RUOTATION_TERMINAL_HARD=1 生效): 须有编辑中/已提交退报单; retain 非空时再校验扣留款项 >= 退报单已发生项目金额
	 */
	public void verifyTerminalRetain(RuotationVO ruotationVO, Long retain, int company) throws FLException;
}

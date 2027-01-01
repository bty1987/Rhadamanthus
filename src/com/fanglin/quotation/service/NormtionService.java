/**
 * @File Name		: QuotationFunctionAreaService.java
 * @Package   	: com.fanglin.quotation.service
 * @Version		: 1.0
 * @Date			: 2016-6-5
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.quotation.service;

import java.util.List;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.data.quotation.vo.NormoodVO;
import com.fanglin.data.quotation.vo.NormriceVO;
import com.fanglin.data.quotation.vo.NormtimeVO;
import com.fanglin.quotation.vo.AddReduceVO;
import com.fanglin.quotation.vo.ExtensionVO;
import com.fanglin.quotation.vo.NormtionVO;
import com.fanglin.quotation.vo.QuotationFunctionAreaVO;
import com.fanglin.quotation.vo.QuotationVO;
import com.fanglin.utils.Paging;

public interface NormtionService {

	public void pageNormtion(Paging paging, List<Filter> filters, Integer company) throws FLException;

	public List<QuotationFunctionAreaVO> queryQuotationNormood(QuotationVO quotationVO) throws FLException;

	public List<ExtensionVO> queryExtensionNormood(ExtensionVO extensionVO) throws FLException;

	public List<AddReduceVO> queryAddReduceNormood(AddReduceVO addReduceVO) throws FLException;

	public List<QuotationFunctionAreaVO> queryQuotationNormrice(QuotationVO quotationVO, Short schedule) throws FLException;

	public List<ExtensionVO> queryExtensionNormrice(ExtensionVO extensionVO, Short schedule) throws FLException;

	public List<AddReduceVO> queryAddReduceNormrice(AddReduceVO addReduceVO, Short schedule) throws FLException;

	public List<QuotationFunctionAreaVO> queryQuotationNormtime(QuotationVO quotationVO, Short schedule) throws FLException;

	public List<ExtensionVO> queryExtensionNormtime(ExtensionVO extensionVO, Short schedule) throws FLException;

	public List<AddReduceVO> queryAddReduceNormtime(AddReduceVO addReduceVO, Short schedule) throws FLException;

	public List<NormoodVO> amountQuotationNormood(QuotationVO quotationVO) throws FLException;

	public List<NormoodVO> amountExtensionNormood(ExtensionVO extensionVO) throws FLException;

	public List<NormoodVO> amountAddReduceNormood(AddReduceVO addReduceVO) throws FLException;

	public List<NormriceVO> amountQuotationNormrice(QuotationVO quotationVO) throws FLException;

	public List<NormriceVO> amountExtensionNormrice(ExtensionVO extensionVO) throws FLException;

	public List<NormriceVO> amountAddReduceNormrice(AddReduceVO addReduceVO) throws FLException;

	public List<NormtimeVO> amountQuotationNormtime(QuotationVO quotationVO) throws FLException;

	public List<NormtimeVO> amountExtensionNormtime(ExtensionVO extensionVO) throws FLException;

	public List<NormtimeVO> amountAddReduceNormtime(AddReduceVO addReduceVO) throws FLException;

	public NormtionVO queryNormtion(NormtionVO normtionVO) throws FLException;

	public int makeNormtion(NormtionVO normtionVO, String userId) throws FLException;

	// 整单只更新工费定额(报价+拓展+增减), 其余两类不动
	public int makeNormtionForNormrice(NormtionVO normtionVO, String userId) throws FLException;

	// 整单只更新材料定额(报价+拓展+增减), 其余两类不动
	public int makeNormtionForNormood(NormtionVO normtionVO, String userId) throws FLException;

	// 整单只更新工时定额(报价+拓展+增减), 其余两类不动
	public int makeNormtionForNormtime(NormtionVO normtionVO, String userId) throws FLException;

	public int makeNormtion(NormtionVO normtionVO, Short schedule, String userId) throws FLException;

	public int makeNormtion(NormtionVO normtionVO, ExtensionVO extensionVO, Short schedule, String userId) throws FLException;

	public int makeNormtion(NormtionVO normtionVO, AddReduceVO addReduceVO, Short schedule, String userId) throws FLException;

	public int lockNormtion(NormtionVO normtionVO, String userId) throws FLException;

	public int unlockNormtion(NormtionVO normtionVO, String userId) throws FLException;

	public short queryNormtionLockStatus(NormtionVO normtionVO) throws FLException;

	// 定额单已锁定且明细为报价/拓展类型则抛200185(增减/定额附加不受锁定影响); 明细操作须传明细行自身的qid(前端可能只传主键)
	public void checkLocked(long qid, short type) throws FLException;

	public int printNormtion(NormtionVO normtionVO) throws FLException;

	public int addNormtion(NormtionVO normtionVO, String userId) throws FLException;

	// 手动补建定额单(老数据装修单没有定额单时使用): 只建单不生成明细, 已有定额单报错
	public int createNormtion(NormtionVO normtionVO, String userId, int company) throws FLException;

	public int updateNormtionForStatus(NormtionVO normtionVO, String userId) throws FLException;

	public int splitNormtion(NormtionVO normtionVO, String userId) throws FLException;

	public int unsplitNormtion(NormtionVO normtionVO, String userId) throws FLException;

	// 项目确认(normtionSplit 页面): 来源项目(type=0报价/1拓展/2增减)+quoteld 全组定额明细 INIT->CONFIRMED, 确认后才计入工费/辅料; 仅拆单状态可确认
	public int confirmNormtionSource(NormtionVO normtionVO, short type, long quoteld, String userId) throws FLException;

	/**
	 * 行级确认: 单条定额明细(工费/材料/工时)置 CONFIRMED, 确认后才计入工费/辅料(normtionSplit 行确认)
	 */
	public int confirmNormtionItem(NormtionVO normtionVO, String itemType, long itemId, String userId) throws FLException;

	// 功能区确认(normtionSplit 页面): 功能区内全部来源项目(type!=3)定额明细批量 INIT->CONFIRMED
	public int confirmNormtionArea(NormtionVO normtionVO, long areaId, String userId) throws FLException;

}

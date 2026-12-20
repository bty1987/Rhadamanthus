package com.fanglin.quotation.service;

import java.sql.Timestamp;
import java.util.List;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.quotation.po.QuotationAssignUserRulePO;
import com.fanglin.quotation.vo.QuotationAssignUserRuleItemVO;
import com.fanglin.utils.Paging;

/**
 * 预算员规则明细 Service 接口
 * 
 * @author AI
 */
public interface QuotationAssignUserRuleItemService {

	/**
	 * 根据规则ID查询明细列表
	 */
	List<QuotationAssignUserRuleItemVO> queryQuotationAssignUserRuleItem(QuotationAssignUserRuleItemVO quotationAssignUserRuleItem) throws FLException;

	/**
	 * 根据规则ID查询明细列表（内部调用，不含 qaurid 填充）
	 */
	List<QuotationAssignUserRuleItemVO> queryQuotationAssignUserRuleItemByRuleId(long qaurid) throws FLException;

	/**
	 * 分页查询预算规则明细列表（含预算员姓名）
	 *
	 * @param paging 分页对象
	 * @param filters 过滤条件（支持 company、supportedType、userName）
	 * @param qaurid 所属预算员规则ID（子页面模式固定该规则明细；为 null 时查全部，用于独立页面模式）
	 */
	void pageQuotationAssignUserRuleItem(Paging paging, List<Filter> filters, Long qaurid) throws FLException;

	/**
	 * 新增预算规则明细
	 */
	int addQuotationAssignUserRuleItem(QuotationAssignUserRuleItemVO quotationAssignUserRuleItemVO) throws FLException;

	/**
	 * 更新预算规则明细
	 */
	int updateQuotationAssignUserRuleItem(QuotationAssignUserRuleItemVO quotationAssignUserRuleItemVO) throws FLException;

	/**
	 * 删除预算规则明细
	 */
	int deleteQuotationAssignUserRuleItem(QuotationAssignUserRuleItemVO quotationAssignUserRuleItemVO) throws FLException;

	/**
	 * 批量保存规则明细（Rule 创建/更新时调用）
	 */
	void addQuotationAssignUserRuleItem(QuotationAssignUserRulePO rulePO, List<QuotationAssignUserRuleItemVO> items, Timestamp currentTime) throws FLException;

	/**
	 * 根据规则ID删除全部明细（Rule 删除时调用）
	 */
	void deleteQuotationAssignUserRuleItemByRuleId(long qaurid) throws FLException;

	/**
	 * 独立页面创建规则明细（自动查找或创建 UserRule）
	 * 
	 * <p>
	 * 根据用户ID查找已有的 UserRule，不存在则自动创建，然后在其下创建 Item 公司使用操作公司（前端传入），不需要前端选公司
	 * </p>
	 * 
	 * @param quotationAssignUserRuleItemVO 明细信息（含 user.userId、department、supportedType、company.cid）
	 * @return 0 表示成功
	 * @throws FLException 业务异常
	 */
	int addQuotationAssignUserRuleItemForRule(QuotationAssignUserRuleItemVO quotationAssignUserRuleItemVO) throws FLException;
}

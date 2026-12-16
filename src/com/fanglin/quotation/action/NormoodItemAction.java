package com.fanglin.quotation.action;

import java.util.List;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseListAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.quotation.service.NormoodItemService;
import com.fanglin.quotation.vo.NormoodItemVO;
import com.fanglin.quotation.vo.QuotationVO;

@ParentPackage("base")
@Namespace("/")
@Controller
public class NormoodItemAction extends BaseListAction {

	private static final long serialVersionUID = -3174642141430291080L;

	@Autowired
	private NormoodItemService normoodItemService;

	private QuotationVO quotation;

	private NormoodItemVO normoodItem;

	private List<NormoodItemVO> normoodItems;

	@Action(value = "queryNormoodItem", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryNormoodItem() {

		normoodItems = normoodItemService.queryNormoodItem(normoodItem);

		return SUCCESS;
	}

	@Action(value = "queryNormoodItemByType", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryNormoodItemByType() {

		normoodItems = normoodItemService.queryNormoodItemByType(normoodItem);

		return SUCCESS;
	}

	@Action(value = "addNormoodItem", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String addNormoodItem() throws FLException {

		normoodItems = normoodItemService.addNormoodItem(quotation, normoodItems, queryUserId());

		return SUCCESS;
	}

	@Action(value = "updateNormoodItemForNum", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String updateNormoodItemForNum() throws FLException {

		normoodItemService.updateNormoodItemForNum(normoodItem, queryUserId());

		return SUCCESS;
	}

	@Action(value = "deleteNormoodItem", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String deleteNormoodItem() throws FLException {

		normoodItemService.deleteNormoodItem(normoodItem, queryUserId());

		return SUCCESS;
	}

	@Action(value = "amountNormoodItem", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String amountNormoodItem() {

		normoodItemService.amountNormoodItem(normoodItem);

		return SUCCESS;
	}

	public QuotationVO getQuotation() {
		return quotation;
	}

	public void setQuotation(QuotationVO quotation) {
		this.quotation = quotation;
	}

	public NormoodItemVO getNormoodItem() {
		return normoodItem;
	}

	public void setNormoodItem(NormoodItemVO normoodItem) {
		this.normoodItem = normoodItem;
	}

	public List<NormoodItemVO> getNormoodItems() {
		return normoodItems;
	}

	public void setNormoodItems(List<NormoodItemVO> normoodItems) {
		this.normoodItems = normoodItems;
	}


	// 附加材料(type=3)确认(normtionSplit 页面): 确认后计入辅料量
	@Action(value = "confirmNormoodItem", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String confirmNormoodItem() throws FLException {

		normoodItemService.confirmNormoodItem(normoodItem, queryUserId());

		return SUCCESS;
	}

	// 附加材料(type=3)驳回: 不计入辅料量
	@Action(value = "rejectNormoodItem", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String rejectNormoodItem() throws FLException {

		normoodItemService.rejectNormoodItem(normoodItem);

		return SUCCESS;
	}

}
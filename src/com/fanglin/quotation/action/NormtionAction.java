/**
 * @File Name		: QuotationFunctionAreaAction.java
 * @Package   	: com.fanglin.quotation.action
 * @Version		: 1.0
 * @Date			: 2016-6-5
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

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
import com.fanglin.data.quotation.vo.NormoodVO;
import com.fanglin.data.quotation.vo.NormriceVO;
import com.fanglin.data.quotation.vo.NormtimeVO;
import com.fanglin.quotation.service.NormtionService;
import com.fanglin.quotation.vo.AddReduceVO;
import com.fanglin.quotation.vo.ExtensionVO;
import com.fanglin.quotation.vo.NormtionVO;
import com.fanglin.quotation.vo.QuotationFunctionAreaVO;
import com.fanglin.quotation.vo.QuotationVO;

@ParentPackage("base")
@Namespace("/")
@Controller
public class NormtionAction extends BaseListAction {

	private static final long serialVersionUID = 5551824414631095737L;

	@Autowired
	private NormtionService normtionService;

	private QuotationVO quotation;

	private ExtensionVO extension;

	private AddReduceVO addReduce;

	private List<QuotationFunctionAreaVO> quotationFunctionAreas;

	private List<ExtensionVO> extensions;

	private List<AddReduceVO> addReduces;

	private List<NormoodVO> normoods;

	private List<NormriceVO> normrices;

	private List<NormtimeVO> normtimes;

	private NormtionVO normtion;

	private short lockStatus;

	private Short type; // 项目确认: 来源类型(0报价/1拓展/2增减)

	private Long quoteld; // 项目确认: 来源行id(qfaiId/eiid/ariId)

	private String itemType; // 行级确认: 明细类型(rice工费/ood材料/time工时)

	private Long itemId; // 行级确认: 明细行id(npiid/ngiid/ntiid)

	private Long areaId; // 功能区确认: 功能区id(qfaId)

	private Short schedule;

	@Action(value = "pageNormtion", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String pageNormtion() throws FLException {

		normtionService.pageNormtion(getPaging(), getFilters(), queryCompany());

		return SUCCESS;
	}

	@Action(value = "queryQuotationNormood", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryQuotationNormood() throws FLException {

		quotationFunctionAreas = normtionService.queryQuotationNormood(quotation);

		return SUCCESS;
	}

	@Action(value = "queryExtensionNormood", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryExtensionNormood() throws FLException {

		extensions = normtionService.queryExtensionNormood(extension);

		return SUCCESS;
	}

	@Action(value = "queryAddReduceNormood", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryAddReduceNormood() throws FLException {

		addReduces = normtionService.queryAddReduceNormood(addReduce);

		return SUCCESS;
	}

	@Action(value = "queryQuotationNormrice", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryQuotationNormrice() throws FLException {

		quotationFunctionAreas = normtionService.queryQuotationNormrice(quotation, schedule);

		return SUCCESS;
	}

	@Action(value = "queryExtensionNormrice", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryExtensionNormrice() throws FLException {

		extensions = normtionService.queryExtensionNormrice(extension, schedule);

		return SUCCESS;
	}

	@Action(value = "queryAddReduceNormrice", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryAddReduceNormrice() throws FLException {

		addReduces = normtionService.queryAddReduceNormrice(addReduce, schedule);

		return SUCCESS;
	}

	@Action(value = "amountQuotationNormood", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String amountQuotationNormood() throws FLException {

		normoods = normtionService.amountQuotationNormood(quotation);

		return SUCCESS;
	}

	@Action(value = "amountExtensionNormood", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String amountExtensionNormood() throws FLException {

		normoods = normtionService.amountExtensionNormood(extension);

		return SUCCESS;
	}

	@Action(value = "amountAddReduceNormood", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String amountAddReduceNormood() throws FLException {

		normoods = normtionService.amountAddReduceNormood(addReduce);

		return SUCCESS;
	}

	@Action(value = "amountQuotationNormrice", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String amountQuotationNormrice() throws FLException {

		normrices = normtionService.amountQuotationNormrice(quotation);

		return SUCCESS;
	}

	@Action(value = "amountExtensionNormrice", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String amountExtensionNormrice() throws FLException {

		normrices = normtionService.amountExtensionNormrice(extension);

		return SUCCESS;
	}

	@Action(value = "amountAddReduceNormrice", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String amountAddReduceNormrice() throws FLException {

		normrices = normtionService.amountAddReduceNormrice(addReduce);

		return SUCCESS;
	}

	@Action(value = "queryQuotationNormtime", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryQuotationNormtime() throws FLException {

		quotationFunctionAreas = normtionService.queryQuotationNormtime(quotation, schedule);

		return SUCCESS;
	}

	@Action(value = "queryExtensionNormtime", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryExtensionNormtime() throws FLException {

		extensions = normtionService.queryExtensionNormtime(extension, schedule);

		return SUCCESS;
	}

	@Action(value = "queryAddReduceNormtime", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryAddReduceNormtime() throws FLException {

		addReduces = normtionService.queryAddReduceNormtime(addReduce, schedule);

		return SUCCESS;
	}

	@Action(value = "amountQuotationNormtime", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String amountQuotationNormtime() throws FLException {

		normtimes = normtionService.amountQuotationNormtime(quotation);

		return SUCCESS;
	}

	@Action(value = "amountExtensionNormtime", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String amountExtensionNormtime() throws FLException {

		normtimes = normtionService.amountExtensionNormtime(extension);

		return SUCCESS;
	}

	@Action(value = "amountAddReduceNormtime", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String amountAddReduceNormtime() throws FLException {

		normtimes = normtionService.amountAddReduceNormtime(addReduce);

		return SUCCESS;
	}

	@Action(value = "queryNormtion", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryNormtion() throws FLException {

		normtion = normtionService.queryNormtion(normtion);

		return SUCCESS;
	}

	@Action(value = "printNormtion", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String printNormtion() throws FLException {

		normtionService.printNormtion(normtion);

		return SUCCESS;
	}

	@Action(value = "lockNormtion", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String lockNormtion() throws FLException {

		normtionService.lockNormtion(normtion, queryUserId());

		return SUCCESS;
	}

	@Action(value = "unlockNormtion", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String unlockNormtion() throws FLException {

		normtionService.unlockNormtion(normtion, queryUserId());

		return SUCCESS;
	}

	@Action(value = "queryNormtionLockStatus", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryNormtionLockStatus() throws FLException {

		lockStatus = normtionService.queryNormtionLockStatus(normtion);

		return SUCCESS;
	}

	@Action(value = "makeNormtion", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String makeNormtion() throws FLException {

		normtionService.makeNormtion(normtion, queryUserId());

		return SUCCESS;
	}

	@Action(value = "makeNormtionForNormrice", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String makeNormtionForNormrice() throws FLException {

		normtionService.makeNormtionForNormrice(normtion, queryUserId());

		return SUCCESS;
	}

	@Action(value = "makeNormtionForNormood", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String makeNormtionForNormood() throws FLException {

		normtionService.makeNormtionForNormood(normtion, queryUserId());

		return SUCCESS;
	}

	@Action(value = "createNormtion", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String createNormtion() throws FLException {

		normtionService.createNormtion(normtion, queryUserId(), queryCompany());

		return SUCCESS;
	}

	@Action(value = "makeNormtionForNormtime", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String makeNormtionForNormtime() throws FLException {

		normtionService.makeNormtionForNormtime(normtion, queryUserId());

		return SUCCESS;
	}

	@Action(value = "makeNormtionForQuotation", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String makeNormtionForQuotation() throws FLException {

		normtionService.makeNormtion(normtion, schedule, queryUserId());

		return SUCCESS;
	}

	@Action(value = "makeNormtionForExtension", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String makeNormtionForExtension() throws FLException {

		normtionService.makeNormtion(normtion, extension, schedule, queryUserId());

		return SUCCESS;
	}

	@Action(value = "makeNormtionForAddReduce", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String makeNormtionForAddReduce() throws FLException {

		normtionService.makeNormtion(normtion, addReduce, schedule, queryUserId());

		return SUCCESS;
	}

	@Action(value = "updateNormtionForStatus", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String updateNormtionForStatus() throws FLException {

		normtionService.updateNormtionForStatus(normtion, queryUserId());

		return SUCCESS;
	}

	// 拆单标记: 进入拆单页即锁定(normtion.qid), 锁定后不再按基础数据覆盖已有定额行
	@Action(value = "splitNormtion", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String splitNormtion() throws FLException {

		normtionService.splitNormtion(normtion, queryUserId());

		return SUCCESS;
	}

	// 回退拆单(normtion.nid): 解除锁定, 之后可重新按基础数据生成定额(强权限, 暂不授权)
	@Action(value = "unsplitNormtion", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String unsplitNormtion() throws FLException {

		normtionService.unsplitNormtion(normtion, queryUserId());

		return SUCCESS;
	}

	// 项目确认(normtionSplit 页面): 来源项目(type=0报价/1拓展/2增减)+quoteld 全组定额明细确认, 确认后才计入工费/辅料
	@Action(value = "confirmNormtionSource", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String confirmNormtionSource() throws FLException {

		if (type == null || quoteld == null) {
			throw new FLException(200144, "项目确认参数缺失");
		}

		normtionService.confirmNormtionSource(normtion, type, quoteld, queryUserId());

		return SUCCESS;
	}

	// 行级确认(normtionSplit 页面): 单条定额明细(工费/材料/工时)确认, 确认后才计入工费/辅料
	@Action(value = "confirmNormtionItem", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String confirmNormtionItem() throws FLException {

		if (itemType == null || itemId == null) {
			throw new FLException(200144, "项目确认参数缺失");
		}

		normtionService.confirmNormtionItem(normtion, itemType, itemId, queryUserId());

		return SUCCESS;
	}

	// 功能区确认(normtionSplit 页面): 功能区内全部来源项目定额明细批量确认
	@Action(value = "confirmNormtionArea", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String confirmNormtionArea() throws FLException {

		if (areaId == null) {
			throw new FLException(200144, "项目确认参数缺失");
		}

		normtionService.confirmNormtionArea(normtion, areaId, queryUserId());

		return SUCCESS;
	}

	public QuotationVO getQuotation() {
		return quotation;
	}

	public void setQuotation(QuotationVO quotation) {
		this.quotation = quotation;
	}

	public ExtensionVO getExtension() {
		return extension;
	}

	public void setExtension(ExtensionVO extension) {
		this.extension = extension;
	}

	public AddReduceVO getAddReduce() {
		return addReduce;
	}

	public void setAddReduce(AddReduceVO addReduce) {
		this.addReduce = addReduce;
	}

	public List<QuotationFunctionAreaVO> getQuotationFunctionAreas() {
		return quotationFunctionAreas;
	}

	public void setQuotationFunctionAreas(List<QuotationFunctionAreaVO> quotationFunctionAreas) {
		this.quotationFunctionAreas = quotationFunctionAreas;
	}

	public List<ExtensionVO> getExtensions() {
		return extensions;
	}

	public void setExtensions(List<ExtensionVO> extensions) {
		this.extensions = extensions;
	}

	public List<AddReduceVO> getAddReduces() {
		return addReduces;
	}

	public void setAddReduces(List<AddReduceVO> addReduces) {
		this.addReduces = addReduces;
	}

	public List<NormoodVO> getNormoods() {
		return normoods;
	}

	public void setNormoods(List<NormoodVO> normoods) {
		this.normoods = normoods;
	}

	public List<NormriceVO> getNormrices() {
		return normrices;
	}

	public void setNormrices(List<NormriceVO> normrices) {
		this.normrices = normrices;
	}

	public List<NormtimeVO> getNormtimes() {
		return normtimes;
	}

	public void setNormtimes(List<NormtimeVO> normtimes) {
		this.normtimes = normtimes;
	}

	public Short getSchedule() {
		return schedule;
	}

	public void setSchedule(Short schedule) {
		this.schedule = schedule;
	}

	public NormtionVO getNormtion() {
		return normtion;
	}

	public void setNormtion(NormtionVO normtion) {
		this.normtion = normtion;
	}

	public Short getType() {
		return type;
	}

	public void setType(Short type) {
		this.type = type;
	}

	public Long getQuoteld() {
		return quoteld;
	}

	public void setQuoteld(Long quoteld) {
		this.quoteld = quoteld;
	}

	public String getItemType() {
		return itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public Long getItemId() {
		return itemId;
	}

	public void setItemId(Long itemId) {
		this.itemId = itemId;
	}

	public Long getAreaId() {
		return areaId;
	}

	public void setAreaId(Long areaId) {
		this.areaId = areaId;
	}


	public short getLockStatus() {
		return lockStatus;
	}

	public void setLockStatus(short lockStatus) {
		this.lockStatus = lockStatus;
	}
}

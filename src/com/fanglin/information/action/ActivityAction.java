package com.fanglin.information.action;

import java.util.List;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseListAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.information.service.ActivityItemService;
import com.fanglin.information.service.ActivityRuleService;
import com.fanglin.information.service.ActivityService;
import com.fanglin.information.vo.ActivityItemVO;
import com.fanglin.information.vo.ActivityRuleVO;
import com.fanglin.information.vo.ActivityVO;
import com.fanglin.system.vo.CompanyVO;

@ParentPackage("base")
@Namespace("/")
@Controller
public class ActivityAction extends BaseListAction {

	private static final long serialVersionUID = 5861898517086836202L;

	@Autowired
	private ActivityService activityService;

	@Autowired
	private ActivityItemService activityItemService;

	@Autowired
	private ActivityRuleService activityRuleService;

	private ActivityVO activity;

	private ActivityItemVO activityItem;

	private ActivityRuleVO activityRule;

	private List<ActivityVO> activitys;

	private List<ActivityItemVO> activityItems;

	private List<ActivityRuleVO> activityRules;

	private List<CompanyVO> companys;

	@Action(value = "pageActivity", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String pageActivity() throws FLException {

		activityService.pageActivity(getPaging(), getFilters(), queryUserId(), queryCompany());

		return SUCCESS;
	}

	@Action(value = "queryActivityForValid", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryActivityForValid() throws FLException {

		activitys = activityService.queryActivityForValid(activity, queryCompany());

		return SUCCESS;
	}

	@Action(value = "queryActivityItemByAid", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryActivityItemByAid() {

		activityItems = activityItemService.queryActivityItemByAid(activity);

		return SUCCESS;
	}

	@Action(value = "queryActivityItemByAiid", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryActivityItemByAiid() throws FLException {

		activityItem = activityItemService.queryActivityItemByAiid(activityItem);

		return SUCCESS;
	}

	@Action(value = "addActivity", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String addActivity() throws FLException {

		activityService.addActivity(activity, queryUserId(), queryCompany());

		return SUCCESS;
	}

	@Action(value = "addActivityItem", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String addActivityItem() throws FLException {

		activityItemService.addActivityItem(activity, activityItem);

		return SUCCESS;
	}

	@Action(value = "updateActivity", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String updateActivity() throws FLException {

		activityService.updateActivity(activity);

		return SUCCESS;
	}

	@Action(value = "updateActivityForStatus", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String updateActivityForStatus() throws FLException {

		activityService.updateActivityForStatus(activity);

		return SUCCESS;
	}

	@Action(value = "updateActivityForDefault", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String updateActivityForDefault() throws FLException {

		activityService.updateActivityForDefault(activity);

		return SUCCESS;
	}

	@Action(value = "copyActivity", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String copyActivity() throws FLException {

		activityService.copyActivity(activity, companys, queryUserId());

		return SUCCESS;
	}

	@Action(value = "deleteActivityItem", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String deleteActivityItem() {

		activityItemService.deleteActivityItem(activity, activityItem);

		return SUCCESS;
	}

	@Action(value = "enableActivityItem", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String enableActivityItem() throws FLException {

		activityItemService.enableActivityItem(activityItem);

		return SUCCESS;
	}

	@Action(value = "disableActivityItem", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String disableActivityItem() throws FLException {

		activityItemService.disableActivityItem(activityItem);

		return SUCCESS;
	}

	@Action(value = "queryActivityRuleByAid", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryActivityRuleByAid() {

		activityRules = activityRuleService.queryActivityRuleByAid(activityRule);

		return SUCCESS;
	}

	@Action(value = "addActivityRule", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String addActivityRule() throws FLException {

		activityRuleService.addActivityRule(activityRule);

		return SUCCESS;
	}

	@Action(value = "updateActivityRule", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String updateActivityRule() throws FLException {

		activityRuleService.updateActivityRule(activityRule);

		return SUCCESS;
	}

	@Action(value = "deleteActivityRule", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String deleteActivityRule() throws FLException {

		activityRuleService.deleteActivityRule(activityRule);

		return SUCCESS;
	}

	@Action(value = "enableActivityRule", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String enableActivityRule() throws FLException {

		activityRuleService.enableActivityRule(activityRule);

		return SUCCESS;
	}

	@Action(value = "disableActivityRule", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String disableActivityRule() throws FLException {

		activityRuleService.disableActivityRule(activityRule);

		return SUCCESS;
	}

	public ActivityVO getActivity() {
		return activity;
	}

	public void setActivity(ActivityVO activity) {
		this.activity = activity;
	}

	public ActivityItemVO getActivityItem() {
		return activityItem;
	}

	public void setActivityItem(ActivityItemVO activityItem) {
		this.activityItem = activityItem;
	}

	public List<ActivityItemVO> getActivityItems() {
		return activityItems;
	}

	public void setActivityItems(List<ActivityItemVO> activityItems) {
		this.activityItems = activityItems;
	}

	public List<CompanyVO> getCompanys() {
		return companys;
	}

	public void setCompanys(List<CompanyVO> companys) {
		this.companys = companys;
	}

	public List<ActivityVO> getActivitys() {
		return activitys;
	}

	public void setActivitys(List<ActivityVO> activitys) {
		this.activitys = activitys;
	}

	public ActivityRuleVO getActivityRule() {
		return activityRule;
	}

	public void setActivityRule(ActivityRuleVO activityRule) {
		this.activityRule = activityRule;
	}

	public List<ActivityRuleVO> getActivityRules() {
		return activityRules;
	}

	public void setActivityRules(List<ActivityRuleVO> activityRules) {
		this.activityRules = activityRules;
	}
}

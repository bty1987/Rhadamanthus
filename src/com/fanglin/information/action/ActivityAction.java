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
import com.fanglin.information.service.ActivityService;
import com.fanglin.information.vo.ActivityItemVO;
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

	private ActivityVO activity;

	private ActivityItemVO activityItem;

	private List<ActivityVO> activitys;

	private List<ActivityItemVO> activityItems;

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
}

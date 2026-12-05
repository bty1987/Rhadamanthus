package com.fanglin.customer.action;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseListAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.customer.service.MemberService;
import com.fanglin.customer.vo.MemberActivityVO;
import com.fanglin.customer.vo.MemberGoodsVO;
import com.fanglin.customer.vo.MemberMatchItemVO;
import com.fanglin.customer.vo.MemberOrderItemVO;
import com.fanglin.customer.vo.MemberOrderVO;
import com.fanglin.customer.vo.MemberPointDetailVO;
import com.fanglin.customer.vo.MemberPointVO;
import com.fanglin.customer.vo.MemberVO;

@ParentPackage("base")
@Namespace("/")
@Controller("CusMemberAction")
public class MemberAction extends BaseListAction {

	private static final long serialVersionUID = 942703705705538577L;

	@Autowired
	private MemberService memberService;

	private MemberVO member;

	private List<MemberVO> members;

	private Map<String, List<MemberVO>> resultMap;

	private List<MemberPointVO> memberPoints;

	private List<MemberPointDetailVO> decorationPointDetails;

	private List<MemberPointDetailVO> materialPointDetails;

	private List<MemberPointDetailVO> operatePointDetails;

	private MemberActivityVO memberActivity;

	private MemberOrderVO memberOrder;

	private List<MemberOrderVO> memberOrders;

	private MemberOrderItemVO memberOrderItem;

	private List<MemberOrderItemVO> memberOrderItems;

	private MemberGoodsVO memberGoods;

	private List<String> companys;

	/** 集成方请求追踪 ID, 原样回传(只接受 64 位以内的字母数字及 -_.:) */
	private String requestId;

	/** 手机号前三后四逐项候选结果(与 resultMap 并存; 判重/判唯一以此为准) */
	private List<MemberMatchItemVO> items;

	private static final Pattern REQUEST_ID_PATTERN = Pattern.compile("^[A-Za-z0-9_.:\\-]{1,64}$");

	@Action(value = "queryMemberByPhone", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryMemberByPhone() throws FLException {

		resultMap = memberService.queryMember(members);

		items = memberService.queryMemberMatch(members, queryCompany(), false);

		return SUCCESS;
	}

	@Action(value = "queryMemberPoint", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryMemberPoint() throws FLException {

		memberPoints = memberService.queryMemberPoint(memberPoints);

		return SUCCESS;
	}

	@Action(value = "queryMemberPointDetail", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryMemberPointDetail() throws FLException {

		if (memberPoints != null && !memberPoints.isEmpty() && memberPoints.get(0).getOrderId() != null) {
			String orderId = memberPoints.get(0).getOrderId();
			decorationPointDetails = memberService.queryDecorationPointDetailByOrderId(orderId);
			materialPointDetails = memberService.queryMaterialPointDetailByOrderId(orderId);
			operatePointDetails = memberService.queryOperatePointDetailByOrderId(orderId);
		}

		return SUCCESS;
	}

	@Action(value = "addMemberActivity", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String addMemberActivity() throws FLException {

		memberService.addMemberActivity(memberActivity, companys, queryUserId());

		return SUCCESS;
	}

	@Action(value = "makeMemberOrder", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String makeMemberOrder() throws FLException {

		// 多单形态 memberOrders[i].items[j] 优先; 无则回退旧单形态 memberOrder + memberOrderItems
		if (memberOrders != null && !memberOrders.isEmpty()) {
			memberService.makeMemberOrder(memberOrders, queryUserId());
		} else {
			memberService.makeMemberOrder(memberOrder, memberOrderItems, queryUserId());
		}

		return SUCCESS;
	}

	@Action(value = "cancelMemberOrder", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String cancelMemberOrder() throws FLException {

		memberService.cancelMemberOrder(memberOrder, queryUserId());

		return SUCCESS;
	}

	@Action(value = "makeMemberOrderItem", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String makeMemberOrderItem() throws FLException {

		memberService.makeMemberOrderItem(memberOrder, memberOrderItem, queryUserId());

		return SUCCESS;
	}

	@Action(value = "cancelMemberOrderItem", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String cancelMemberOrderItem() throws FLException {

		memberService.cancelMemberOrderItem(memberOrder, memberOrderItem, queryUserId());

		return SUCCESS;
	}

	@Action(value = "updateMemberGoods", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String updateMemberGoods() throws FLException {

		memberService.updateMemberGoods(memberGoods);

		return SUCCESS;
	}

	@Action(value = "queryMemberForInfo", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryMemberForInfo() throws FLException {

		resultMap = memberService.queryMemberForInfo(members, queryCompany());

		items = memberService.queryMemberMatch(members, queryCompany(), true);

		return SUCCESS;
	}

	public String getRequestId() {
		return requestId;
	}

	public void setRequestId(String requestId) {
		this.requestId = requestId != null && REQUEST_ID_PATTERN.matcher(requestId).matches() ? requestId : null;
	}

	public List<MemberMatchItemVO> getItems() {
		return items;
	}

	public MemberVO getMember() {
		return member;
	}

	public void setMember(MemberVO member) {
		this.member = member;
	}

	public List<MemberVO> getMembers() {
		return members;
	}

	public void setMembers(List<MemberVO> members) {
		this.members = members;
	}

	public List<MemberPointVO> getMemberPoints() {
		return memberPoints;
	}

	public void setMemberPoints(List<MemberPointVO> memberPoints) {
		this.memberPoints = memberPoints;
	}

	public MemberActivityVO getMemberActivity() {
		return memberActivity;
	}

	public void setMemberActivity(MemberActivityVO memberActivity) {
		this.memberActivity = memberActivity;
	}

	public MemberOrderVO getMemberOrder() {
		return memberOrder;
	}

	public void setMemberOrder(MemberOrderVO memberOrder) {
		this.memberOrder = memberOrder;
	}

	public List<MemberOrderVO> getMemberOrders() {
		return memberOrders;
	}

	public void setMemberOrders(List<MemberOrderVO> memberOrders) {
		this.memberOrders = memberOrders;
	}

	public MemberOrderItemVO getMemberOrderItem() {
		return memberOrderItem;
	}

	public void setMemberOrderItem(MemberOrderItemVO memberOrderItem) {
		this.memberOrderItem = memberOrderItem;
	}

	public List<MemberOrderItemVO> getMemberOrderItems() {
		return memberOrderItems;
	}

	public void setMemberOrderItems(List<MemberOrderItemVO> memberOrderItems) {
		this.memberOrderItems = memberOrderItems;
	}

	public MemberGoodsVO getMemberGoods() {
		return memberGoods;
	}

	public void setMemberGoods(MemberGoodsVO memberGoods) {
		this.memberGoods = memberGoods;
	}

	public List<String> getCompanys() {
		return companys;
	}

	public void setCompanys(List<String> companys) {
		this.companys = companys;
	}

	public Map<String, List<MemberVO>> getResultMap() {
		return resultMap;
	}

	public void setResultMap(Map<String, List<MemberVO>> resultMap) {
		this.resultMap = resultMap;
	}

	public List<MemberPointDetailVO> getDecorationPointDetails() {
		return decorationPointDetails;
	}

	public void setDecorationPointDetails(List<MemberPointDetailVO> decorationPointDetails) {
		this.decorationPointDetails = decorationPointDetails;
	}

	public List<MemberPointDetailVO> getMaterialPointDetails() {
		return materialPointDetails;
	}

	public void setMaterialPointDetails(List<MemberPointDetailVO> materialPointDetails) {
		this.materialPointDetails = materialPointDetails;
	}

	public List<MemberPointDetailVO> getOperatePointDetails() {
		return operatePointDetails;
	}

	public void setOperatePointDetails(List<MemberPointDetailVO> operatePointDetails) {
		this.operatePointDetails = operatePointDetails;
	}

}

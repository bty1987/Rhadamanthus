/**
 * @File Name		: MessagePushAction.java
 * @Package   	: com.fanglin.information.action
 * @Version		: 1.0
 * @Date			: 2017-7-3
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.information.action;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.common.bean.Construction;
import com.fanglin.common.bean.MemberCard;
import com.fanglin.information.service.MessagePushService;
import com.fanglin.information.service.PhoneCallbackService;
import com.fanglin.information.vo.DecorationSign;
import com.fanglin.information.vo.Notice;
import com.fanglin.information.vo.Payment;
import com.fanglin.information.vo.PhoneCallback;
import com.fanglin.information.vo.ServiceSchedule;

@ParentPackage("base")
@Namespace("/")
@Controller
public class MessagePushAction extends BaseAction {

	private static final long serialVersionUID = -8223919310305883375L;
	
	@Autowired
	private MessagePushService messagePushService;
	
	@Autowired
	private PhoneCallbackService phoneCallbackService;
	
	private DecorationSign decorationSign;
	
	private MemberCard memberCard;
	
	private Construction construction;
	
	private PhoneCallback phoneCallback;
	
	private Payment payment;
	
	private Notice notice;
	
	private ServiceSchedule serviceSchedule;
	
	// 平台war合并: 原 sendPayment.do 与 ERP 收款推送(PaymentAction.sendPayment)同名冲突, 改名 sendPaymentMessage.do;
	// 平台调用方由 nginx rewrite /sendPayment.do → /sendPaymentMessage.do(仅 service-erp 域名)兼容
	@Action(value = "sendPaymentMessage", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String sendPayment() throws FLException{
		
		messagePushService.sendPayment(payment);
		
		return SUCCESS;
	}
	
	@Action(value = "sendServiceSchedule", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String sendServiceSchedule() throws FLException{
		
		// http://www.fanglinserver.com/sendServiceSchedule.do?serviceSchedule.unionId=osRq-w2JGDFtndDf9jwFkDbndMT4&serviceSchedule.name=%E8%A3%85%E4%BF%AE%E5%8D%95&serviceSchedule.content=%E6%B5%8B%E8%AF%95 
		
		messagePushService.sendServiceSchedule(serviceSchedule);
		
		return SUCCESS;
	}
	
	@Action(value = "sendNotice", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String sendNotice() throws FLException{
		
		// http://www.fanglinserver.com/sendNotice.do?notice.unionId=osRq-w2JGDFtndDf9jwFkDbndMT4&notice.name=测试&notice.phone=111&notice.content=测试&notice.time=2018-01-01&notice.company=101&notice.type=0 
		
		messagePushService.sendNotice(notice);
		
		return SUCCESS;
	}
	
	@Action(value = "phoneCallback", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String phoneCallback() throws FLException{
		
		phoneCallbackService.callback(phoneCallback);
		
		return SUCCESS;
	}
	
	@Action(value = "callhangup", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String callhangup() throws FLException{
		
		phoneCallbackService.callhangup(phoneCallback);
		
		return SUCCESS;
	}
	
	@Action(value = "recordend", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String recordend() throws FLException{
		
		phoneCallbackService.recordend(phoneCallback);
		
		return SUCCESS;
	}

	public DecorationSign getDecorationSign() {
		return decorationSign;
	}

	public void setDecorationSign(DecorationSign decorationSign) {
		this.decorationSign = decorationSign;
	}

	public MemberCard getMemberCard() {
		return memberCard;
	}

	public void setMemberCard(MemberCard memberCard) {
		this.memberCard = memberCard;
	}

	public Construction getConstruction() {
		return construction;
	}

	public void setConstruction(Construction construction) {
		this.construction = construction;
	}

	public PhoneCallback getPhoneCallback() {
		return phoneCallback;
	}

	public void setPhoneCallback(PhoneCallback phoneCallback) {
		this.phoneCallback = phoneCallback;
	}

	public Payment getPayment() {
		return payment;
	}

	public void setPayment(Payment payment) {
		this.payment = payment;
	}

	public Notice getNotice() {
		return notice;
	}

	public void setNotice(Notice notice) {
		this.notice = notice;
	}

	public ServiceSchedule getServiceSchedule() {
		return serviceSchedule;
	}

	public void setServiceSchedule(ServiceSchedule serviceSchedule) {
		this.serviceSchedule = serviceSchedule;
	}
	
}

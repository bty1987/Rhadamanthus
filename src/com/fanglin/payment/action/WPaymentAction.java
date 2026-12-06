/**
 * @File Name		: WPaymentAction.java
 * @Package   	: com.fanglin.payment.action
 * @Version		: 1.0
 * @Date			: 2016-6-7
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.payment.action;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseListAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.common.bean.WPayment;
import com.fanglin.payment.service.WPaymentService;
import com.fanglin.utils.IPUtil;

@ParentPackage("base")
@Namespace("/")
@Controller
public class WPaymentAction extends BaseListAction {

	private static final long serialVersionUID = 6074759145246534723L;
	
	@Autowired
	private WPaymentService wPaymentService;
	
	private WPayment wpayment;
	
	private String company;
	
	@Action(value = "makeWPayment", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String makeWPayment() throws FLException{
		
		String ip = IPUtil.getIpAddr(request);
		
		System.out.println(ip);
		System.out.println(request.getRemoteAddr());
		
		ip = "114.215.183.148";
		
		wpayment = wPaymentService.makeWPayment(wpayment, ip);
		
		return SUCCESS;
	}
	
	@Action(value = "payWPayment", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String payWPayment() throws FLException{
		
		// payWPayment.do?wpayment.money=1&wpayment.orderId=tes00004&wpayment.desc=积分提现&wpayment.company=301&wpayment.openid=owA0E5v7iq0Bf0a8-4nd4NPglNLU&wpayment.username=白添宇%wpayment.type=applet
		// payWPayment.do?wpayment.money=500&wpayment.orderId=FLPAY0001&wpayment.desc=积分提现&wpayment.company=101&wpayment.openid=opMiKuCjzEOOBzHlvhuAuWgTw1as&wpayment.username=赵新&wpayment.type=public
		// payWPayment.do?wpayment.money=2750&wpayment.orderId=FLPAY0007&wpayment.desc=积分提现&wpayment.company=101&wpayment.openid=opMiKuHozFLpaNMTwikQ9Hh4KPRM&wpayment.username=赵新&wpayment.type=public
		// payWPayment.do?wpayment.money=1000&wpayment.orderId=FLPAY0010&wpayment.desc=积分提现&wpayment.company=101&wpayment.openid=opMiKuCCfbeJQfUDh1ImF6_8j7aE&wpayment.username=郭锦鹏&wpayment.type=public
		
		String ip = IPUtil.getIpAddr(request);
		
		System.out.println(ip);
		System.out.println(request.getRemoteAddr());
		
		ip = "114.215.183.148";
		
		wPaymentService.payWPayment(wpayment, ip);
		
		return SUCCESS;
	}
	
	@Action(value = "finishWPayment", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String finishWPayment() throws FLException{
		
		wPaymentService.finishWPayment(wpayment);
		
		return SUCCESS;
	}

	public WPayment getWpayment() {
		return wpayment;
	}

	public void setWpayment(WPayment wpayment) {
		this.wpayment = wpayment;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}
	
}

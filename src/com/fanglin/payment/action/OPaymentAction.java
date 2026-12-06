/**
 * @File Name		: OPaymentAction.java
 * @Package   	: com.fanglin.payment.action
 * @Version		: 1.0
 * @Date			: 2017-8-18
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
import com.fanglin.common.bean.OPayment;
import com.fanglin.payment.service.OPaymentService;

@ParentPackage("base")
@Namespace("/")
@Controller
public class OPaymentAction extends BaseListAction {
	
	private static final long serialVersionUID = -5027502166371230515L;
	
	@Autowired
	private OPaymentService oPaymentService;
	
	private OPayment opayment;
	
	@Action(value = "makeOPayment", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String makeOPayment() throws FLException{
		
		oPaymentService.makeOPayment(opayment);
		
		return SUCCESS;
	}

	public OPayment getOpayment() {
		return opayment;
	}

	public void setOpayment(OPayment opayment) {
		this.opayment = opayment;
	}

}

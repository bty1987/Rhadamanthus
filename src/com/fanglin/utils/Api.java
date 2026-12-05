/**
 * @File Name		: Api.java
 * @Package   	: com.fanglin.utils
 * @Version		: 1.0
 * @Date			: 2016-5-12
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.utils;

public interface Api {
	
	public static final String API_CVLIBHQMVWFSPQWU_STR = "%s/CVLIBHQMVWFSPQWU.do?authentication=%s&VZYKHFFK=%s";
	public static final String API_KGZPHFBAOKWVMWGW_STR = "%s/KGZPHFBAOKWVMWGW.do?authentication=%s&FAKKGDAZ=%s";
	
	public static final String API_REQUESTAUTHCODE_STR = "%s/requestAuthCode.do?userId=%s&code=%s&secret=%s&company=%s";
	
	public static final String API_QUERY_DECORATION_COMMON_ORDERID_STR = "%s/queryDecorationForCommonByOrderId.do?authentication=%s&decoration.orderId=%s";
	public static final String API_QUERY_DECORATIONPICTURE_ORDERID_STR = "%s/queryDecorationPictureByOrderId.do?authentication=%s&decorationPicture.orderId=%s";
	
	public static final String API_QUERY_PAYMENT_ORDERID_STR = "%s/queryPaymentByOrderId.do?authentication=%s&payment.orderId=%s";
	public static final String API_QUERY_DECORATIONPAYMENT_ORDERID_STR = "%s/queryDecorationPaymentByOrderId.do?authentication=%s&decorationPayment.decoration.orderId=%s";
	public static final String API_QUERY_MATERIALPAYMENT_ORDERID_STR = "%s/queryMaterialPaymentByOrderId.do?authentication=%s&materialPayment.material.orderId=%s";
	public static final String API_QUERY_SERVICEPAYMENT_ORDERID_STR = "%s/queryServicePaymentByOrderId.do?authentication=%s&servicePayment.decoration.orderId=%s";
	
	public static final String API_QUERY_VPAYMENT_NO_STR = "%s/queryVpaymentByNo.do?authentication=%s&vpayment.mno=%s";
	
	public static final String API_COLLECT_PAYMENT_STR = "%s/collectPayment.do?authentication=%s&payment.bank=%f&payment.bankInfo=%s&payment.customer.cid=%s&payment.orderId=%s&payment.paymentType=%s&payment.type=收款";
	public static final String API_FINISH_PAYMENT_STR = "%s/finishPayment.do?wpayment.attach=%s&wpayment.openid=%s&wpayment.out_trade_no=%s&wpayment.total_fee=%s";
	
	public static final String API_FINISH_WPAYMENT_STR = "%s/finishWPayment.do?wpayment.openid=%s&wpayment.out_trade_no=%s";
	
	public static final String API_QUERY_CUSTOMER_ADVANCE_CUSTOMERID_STR = "%s/queryAdvancePaymentByCustomerId.do?authentication=%s&customer.cid=%s";
	
	public static final String API_CHECK_DECORATIONPAYMENT_STR = "%s/checkDecorationPayment.do?decorationPayment.dpid=%s";
	public static final String API_COLLECT_DECORATIONPAYMENT_STR = "%s/collectDecorationPayment.do?decorationPayment.xml=%s&company=101";
	
	public static final String API_CHECK_MATERIALPAYMENT_STR = "%s/checkMaterialPayment.do?materialPayment.mpId=%s";
	public static final String API_COLLECT_MATERIALPAYMENT_STR = "%s/collectMaterialPayment.do?materialPayment.xml=%s&company=101";
	
	public static final String API_QUERY_CONSTRUCTION_STR = "%s/queryConstructionByOrderId.do?authentication=%s&construction.orderId=%s";
	public static final String API_QUERY_CONSTRUCTIONSCHEDULE_STR = "%s/queryConstructionScheduleByOrderId.do?authentication=%s&constructionSchedule.orderId=%s";
	public static final String API_QUERY_CONSTRUCTION_DRAWING_STR = "%s/queryConstructionDrawingByCid.do?authentication=%s&constructionDrawing.cid=%s&constructionDrawing.schedule=%s";
	public static final String API_QUERY_CONSTRUCTER_STR = "%s/queryConstructerByOrderId.do?authentication=%s&constructer.orderId=%s";
	
	public static final String API_QUERY_MEMBERCARD_STR = "%s/queryMemberCardByOrderId.do?authentication=%s&memberCard.orderId=%s";
	public static final String API_QUERY_MEMBERDETAIL_STR = "%s/queryMemberDetailByOrderId.do?authentication=%s&memberCard.orderId=%s";
	public static final String API_ADD_MEMBERCARD_STR = "%s/addMemberCard.do?authentication=%s&memberCard.orderId=%s";
	
	public static final String API_CALLHANGUP_STR = "%s/callhangup.do?phoneCallback.callbackId=%s&phoneCallback.pcid=%s&phoneCallback.startTime=%s&phoneCallback.endTime=%s&phoneCallback.stopReason=%s&phoneCallback.ti=%s&phoneCallback.au=%s";
	public static final String API_RECORDEND_STR = "%s/recordend.do?phoneCallback.callbackId=%s&phoneCallback.ti=%s&phoneCallback.au=%s";
	
	public static final String API_UPDATE_PHONECALL_INFO_STR = "%s/updatePhoneCallForInfo.do?phoneCall.callbackId=%s&phoneCall.startTime=%s&phoneCall.endTime=%s&phoneCall.stopReason=%s&phoneCall.duration=%s";
	public static final String API_UPDATE_PHONECALL_RECORD_STR = "%s/updatePhoneCallForRecord.do?phoneCall.callbackId=%s&phoneCall.recordType=%s&phoneCall.recordUrl=%s";
	
	public static final String API_QUERY_VUSTOMER_STR = "%s/queryVustomerByIdent.do?authentication=%s&vustomer.ident=%s";
	public static final String API_ADD_VUSTOMER_STR = "%s/addVustomer.do?authentication=%s&vustomer.ident=%s&vustomer.name=%s&vustomer.phone=%s&vustomer.address=%s";
	public static final String API_DELETE_VUSTOMER_STR = "%s/deleteVustomer.do?authentication=%s&vustomer.vcid=%s&vustomer.ident=%s";
	
	public static final String API_UPDATE_VTICKET_ISCOME_STR = "%s/comeVticket.do?authentication=%s&vticket.tno=%s";
	public static final String API_UPDATE_VTICKET_ISREGIST_STR = "%s/registVticket.do?authentication=%s&vticket.tno=%s";
	
	public static final String API_QUERY_USER_BY_USERID_STR = "%s/queryUserByUserId.do?authentication=%s&user.userId=%s";
	public static final String API_QUERY_USER_BY_UIDS_STR = "%s/queryUserByUids.do?%sauthentication=%s";
	
	
	
}
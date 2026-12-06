/**
 * @File Name		: WPayment.java
 * @Package   	: com.fanglin.common.bean
 * @Version		: 1.0
 * @Date			: 2016-6-7
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.bean;

import java.io.Serializable;
import java.util.UUID;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.AESHelper;
import com.fanglin.utils.Arith;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.SystemConfig;
import com.fanglin.wechat.utils.WXApi;

public class WPayment implements Serializable{
	
	private static final long serialVersionUID = 4831962454080765799L;
	
	public static final String TYPE_PUBLIC_STR = "public";
	
	public static final String TYPE_APPLET_STR = "applet";
	
	private String mch_appid;
	
	private String mchid;
	
	private String partner_trade_no;
	
	private String check_name;
	
	private String re_user_name;
	
	private Integer amount;
	
	private String desc;
	
	
	private String appid;
	
	private String attach;
	
	private String body;
    
	private String mch_id;
	
	private String nonce_str;
	
	private String notify_url;
	
	private String openid;
	
	private String out_trade_no;
	
	private String spbill_create_ip;
	
	private Integer total_fee;
    
	private String device_info;
    
	private String sign;
    
	private String trade_type;
    
	private String orderId;
	
	private Float money;
	
	private String prepay_id;
	
	private Long timeStamp;
	
	private String company;
	
	private String username;
	
	private String type; // 0: public , 1: applet
	
	private String way; // decoration/material/payment/store/

	public String getAppid() {
		return appid;
	}

	public void setAppid(String appid) {
		this.appid = appid;
	}

	public String getMch_appid() {
		return mch_appid;
	}

	public void setMch_appid(String mch_appid) {
		this.mch_appid = mch_appid;
	}

	public String getMch_id() {
		return mch_id;
	}

	public void setMch_id(String mch_id) {
		this.mch_id = mch_id;
	}

	public String getMchid() {
		return mchid;
	}

	public void setMchid(String mchid) {
		this.mchid = mchid;
	}

	public String getDevice_info() {
		return device_info;
	}

	public void setDevice_info(String device_info) {
		this.device_info = device_info;
	}

	public String getNonce_str() {
		return nonce_str;
	}

	public void setNonce_str(String nonce_str) {
		this.nonce_str = nonce_str;
	}

	public String getSign() {
		return sign;
	}

	public void setSign(String sign) {
		this.sign = sign;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public String getAttach() {
		return attach;
	}

	public void setAttach(String attach) {
		this.attach = attach;
	}

	public String getOut_trade_no() {
		return out_trade_no;
	}

	public void setOut_trade_no(String out_trade_no) {
		this.out_trade_no = out_trade_no;
	}

	public String getPartner_trade_no() {
		return partner_trade_no;
	}

	public void setPartner_trade_no(String partner_trade_no) {
		this.partner_trade_no = partner_trade_no;
	}

	public String getRe_user_name() {
		return re_user_name;
	}

	public void setRe_user_name(String re_user_name) {
		this.re_user_name = re_user_name;
	}

	public Integer getTotal_fee() {
		return total_fee;
	}

	public void setTotal_fee(Integer total_fee) {
		this.total_fee = total_fee;
	}

	public String getSpbill_create_ip() {
		return spbill_create_ip;
	}

	public void setSpbill_create_ip(String spbill_create_ip) {
		this.spbill_create_ip = spbill_create_ip;
	}

	public String getNotify_url() {
		return notify_url;
	}

	public void setNotify_url(String notify_url) {
		this.notify_url = notify_url;
	}

	public String getTrade_type() {
		return trade_type;
	}

	public void setTrade_type(String trade_type) {
		this.trade_type = trade_type;
	}

	public String getOpenid() {
		return openid;
	}

	public void setOpenid(String openid) {
		this.openid = openid;
	}
	
	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public Float getMoney() {
		return money;
	}

	public void setMoney(Float money) {
		this.money = money;
	}

	public String getPrepay_id() {
		return prepay_id;
	}

	public void setPrepay_id(String prepay_id) {
		this.prepay_id = prepay_id;
	}

	public Long getTimeStamp() {
		return timeStamp;
	}

	public void setTimeStamp(Long timeStamp) {
		this.timeStamp = timeStamp;
	}

	public String getCompany() {
		return company;
	}

	public void setCompany(String company) {
		this.company = company;
	}

	public String getCheck_name() {
		return check_name;
	}

	public void setCheck_name(String check_name) {
		this.check_name = check_name;
	}

	public Integer getAmount() {
		return amount;
	}

	public void setAmount(Integer amount) {
		this.amount = amount;
	}

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getWay() {
		return way;
	}

	public void setWay(String way) {
		this.way = way;
	}

	public static WPayment createWPayment(String appid, String mchid, String openId, String orderId, String attach, Float money, String content, String url, String ip) throws FLException{
		
		WPayment wPayment = new WPayment();
		
		wPayment.setAppid(appid);
        wPayment.setDevice_info("WEB");
        wPayment.setMch_id(mchid);
        wPayment.setNonce_str(UUID.randomUUID().toString().replace("-", ""));
        wPayment.setBody(content);
        wPayment.setOut_trade_no(String.format("%s%s", orderId, DateUtil.current("MMddHHmmss")));
        wPayment.setTotal_fee((int)(Arith.mul(money, 100)));
        wPayment.setSpbill_create_ip(ip);
        wPayment.setNotify_url(String.format(WXApi.WXAPI_PAYMENT_URL_STR, SystemConfig.getString("hostServer"), url));
        wPayment.setTrade_type("JSAPI");
        wPayment.setOpenid(openId);
        
        try {
			wPayment.setAttach(AESHelper.encrypt(attach, SystemConfig.getString("encryptKey"), SystemConfig.getString("encryptIv")));
		} catch (Exception e) {
			throw new FLException(910000, "系统处理问题");
		}
		
		return wPayment;
	}
	
	public static WPayment createWPaymentForPay(String appid, String mchid, String openId, String username, Float money, String content, String ip){
		
		WPayment wPayment = new WPayment();
		
		wPayment.setAmount((int)(Arith.mul(money, 100)));
		wPayment.setCheck_name("FORCE_CHECK");
		wPayment.setDesc(content);
		wPayment.setMchid(mchid);
		wPayment.setMch_appid(appid);
        wPayment.setNonce_str(UUID.randomUUID().toString().replace("-", ""));
        wPayment.setOpenid(openId);
        wPayment.setPartner_trade_no(DateUtil.current("MMddHHmmss"));
        wPayment.setRe_user_name(username);
        wPayment.setSpbill_create_ip(ip);
        
		return wPayment;
	}
	
	public void clear(){
		
		setMch_id("");
		setTrade_type("");
		setDevice_info("");
		setSpbill_create_ip("");
	}
}

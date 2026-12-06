/**
 * @File Name		: OPaymentServiceImpl.java
 * @Package   	: com.fanglin.payment.service.impl
 * @Version		: 1.0
 * @Date			: 2017-8-18
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.payment.service.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.MD5Helper;
import com.fanglin.common.bean.OPayment;
import com.fanglin.common.bean.OPaymentResult;
import com.fanglin.payment.service.OPaymentService;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.XmlUtil;

@Service("oPaymentService")
@Transactional(readOnly=true)
public class OPaymentServiceImpl implements OPaymentService {
	
	@Autowired
	private IsvConfigDao isvConfigDao;

	@Override
	@Transactional(rollbackFor=Exception.class)
	public OPaymentResult makeOPayment(OPayment oPayment) throws FLException {
		
		String encoding = "utf-8";
		
		Map<String, String> params = new HashMap<String, String>();
		
		String notifyUrl = ""; // 不同款项类型通知地址不同
		
		if(oPayment.getType() == 0){
			notifyUrl = "http://www.fanglinserver.com/decorationPaymentServlet";
		}else if(oPayment.getType() == 1){
			notifyUrl = "http://www.fanglinserver.com/materialPaymentServlet";
		}
		
		String payurl = isvConfigDao.queryIsvConfig("payurl").getValue();
		String paymch = isvConfigDao.queryIsvConfig("paymch").getValue();
		String paykey = isvConfigDao.queryIsvConfig("paykey").getValue();
		
		params.put("service", "pay.weixin.jspay");
		params.put("mch_id", paymch);
		params.put("is_raw", String.valueOf(oPayment.getIsRaw()));
		params.put("out_trade_no", String.valueOf(oPayment.getPaymentId()));
		params.put("body", oPayment.getBody());
//		params.put("sub_openid", oPayment.getOpenid());
		params.put("total_fee", String.valueOf(oPayment.getTotalFee()));
		params.put("mch_create_ip", isvConfigDao.queryIsvConfig("payip").getValue());
		params.put("notify_url", notifyUrl);
		params.put("nonce_str", String.valueOf(new Date().getTime()));
		
		String sign = MD5Helper.sign(String.format("%s&key=%s", FormatUtil.paramsToStr(params, false), paykey), encoding);
		
		params.put("sign", sign);
		
        CloseableHttpResponse response = null;
        CloseableHttpClient client = null;
        
        try {
			HttpPost httpPost = new HttpPost(payurl);
			StringEntity entityParams = new StringEntity(XmlUtil.toXML(params), "utf-8");
			httpPost.setEntity(entityParams);
			httpPost.setHeader("Content-Type", "text/xml;charset=ISO-8859-1");
			client = HttpClients.createDefault();
			response = client.execute(httpPost);
			
			if (response != null && response.getEntity() != null) {
			    Map<String, String> result = XmlUtil.toMap(EntityUtils.toByteArray(response.getEntity()), "utf-8");
			    
			    System.out.println(result);
			    
		    	if (!checkParam(result, paykey)) {
                    throw new FLException(910123, "款项验证错误");
                } else {
                    if ("0".equals(result.get("status")) && "0".equals(result.get("result_code"))) {
                        
                        OPaymentResult oPaymentResult = new OPaymentResult();
                        
                        oPaymentResult.setPayinfo(result.get("pay_info"));
                        oPaymentResult.setTokenId(result.get("token_id"));
                        
                        return oPaymentResult;
                    }else{
                    	throw new FLException(910124, result.get("err_msg"));
                    }
                }
			}
		} catch (Exception e) {
			throw new FLException(910123, "款项验证错误");
		}
        
		return null;
	}
	
	private static boolean checkParam(Map<String,String> params, String key){
        boolean result = false;
        
        if(params.containsKey("sign")){
            String sign = params.get("sign");
            params.remove("sign");
            String signRecieve = MD5Helper.sign(String.format("%s&key=%s", FormatUtil.paramsToStr(params, false), key), "utf-8");
            result = sign.equalsIgnoreCase(signRecieve);
        }
        return result;
    }
	
}

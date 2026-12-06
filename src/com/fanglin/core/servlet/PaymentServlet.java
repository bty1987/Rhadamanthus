/**
 * @File Name		: PaymentServlet.java
 * @Package   	: com.fanglin.core.servlet
 * @Version		: 1.0
 * @Date			: 2016-6-12
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.core.servlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.alibaba.fastjson.JSONObject;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.common.bean.WPaymentResult;
import com.fanglin.utils.Api;
import com.fanglin.utils.HttpHelper;
import com.fanglin.utils.SystemConfig;
import com.fanglin.utils.XmlUtil;

public class PaymentServlet extends HttpServlet {

	private static final long serialVersionUID = -1749400096665605608L;
	
	@Override
	protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String returnCode = "SUCCESS";
		String returnMsg = "";
		
		StringBuffer sb = new StringBuffer();
        InputStream is = request.getInputStream();
        InputStreamReader isr = new InputStreamReader(is, "UTF-8");
        BufferedReader br = new BufferedReader(isr);
        String s = "";
        while ((s = br.readLine()) != null) {
            sb.append(s);
        }
        
        String xml = sb.toString(); //次即为接收到微信端发送过来的xml数据
        
//        System.out.println(xml);
        
        try {
			Map<String, String> result = XmlUtil.parseXml(xml);
			
			System.out.println(result.get("return_code"));
			System.out.println(result.get("return_msg"));
			System.out.println(result.get("mch_id"));
			System.out.println(result.get("total_fee"));
			System.out.println(result.get("out_trade_no"));
			System.out.println(result.get("openid"));
			System.out.println(result.get("attach"));
			System.out.println(result.get("nonce_str"));
			
			if(!"SUCCESS".equals(result.get("return_code"))){
				throw new FLException(910111, "收款失败");
			}
			
			String url = String.format(Api.API_FINISH_WPAYMENT_STR, SystemConfig.getString("hostServer"), result.get("attach"), result.get("openid"), result.get("out_trade_no"), result.get("total_fee"));
			
			JSONObject res = HttpHelper.httpGet(url);
			
			if(res != null && res.containsKey("errorCode")){
				returnCode = "SUCCESS";
			}else{
				throw new FLException(910111, "收款失败");
			}
			
		} catch (FLException e) {
			returnCode = "FAIL";
			returnMsg = e.getMessage();
		}
        
		PrintWriter out = response.getWriter();
		
		out.write(XmlUtil.toXml(new WPaymentResult(returnCode, returnMsg), WPaymentResult.class));
		
		out.close();  
        out = null;
	}
	
}

/**
 * @File Name		: DecorationPaymentServlet.java
 * @Package   	: com.fanglin.core.servlet
 * @Version		: 1.0
 * @Date			: 2017-8-19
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

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.alibaba.fastjson.JSONObject;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.utils.Api;
import com.fanglin.utils.HttpHelper;
import com.fanglin.utils.SystemConfig;

public class DecorationPaymentServlet extends HttpServlet {

	private static final long serialVersionUID = -1126240957252412292L;
	
	@Override
	protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String returnCode = "success";
		
		StringBuffer sb = new StringBuffer();
        InputStream is = request.getInputStream();
        InputStreamReader isr = new InputStreamReader(is, "UTF-8");
        BufferedReader br = new BufferedReader(isr);
        String s = "";
        while ((s = br.readLine()) != null) {
            sb.append(s);
        }
        
        String xml = sb.toString(); //次即为接收到微信端发送过来的xml数据
        
        System.out.println(xml);
        
        try {
        	
			String url = String.format(Api.API_COLLECT_DECORATIONPAYMENT_STR, SystemConfig.getString("hostServer"), xml);
			
			JSONObject res = HttpHelper.httpGet(url);
			
			if(res != null && res.containsKey("errorCode")){
				returnCode = "success";
			}else{
				throw new FLException(910111, "收款失败");
			}
			
		} catch (FLException e) {
			returnCode = "fail";
			
			System.out.println(e.getMessage());
		}
        
		PrintWriter out = response.getWriter();
		
		out.write(returnCode);
		
		out.close();  
        out = null;
	}

}

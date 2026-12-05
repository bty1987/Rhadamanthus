/**
 * @File Name		: PhoneCallbackServlet.java
 * @Package   	: com.fanglin.core.servlet
 * @Version		: 1.0
 * @Date			: 2017-8-27
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.core.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServlet;

import com.alibaba.fastjson.JSONObject;
import com.fanglin.utils.Api;
import com.fanglin.utils.HttpHelper;
import com.fanglin.utils.SystemConfig;

public class PhoneCallbackServlet extends HttpServlet {

	private static final long serialVersionUID = -5219555817323017992L;

	@Override
	public void service(ServletRequest request, ServletResponse response) throws ServletException, IOException {
		
		String action = (String) request.getParameter("action");
		
		int resultCode = 0;
		String resultMsg = "";
		
		String url = "";
		
		System.out.println("--------------phone callback servlet-------------------");
		
		System.out.println(action);
		
		if("callhangup".equals(action)){
			String callbackId = request.getParameter("fyCallId");
			String pcid = request.getParameter("appServerExtraData");
			Long startTime =  Long.parseLong(request.getParameter("callbackFirstStartTime"));
			Long endTime =  Long.parseLong(request.getParameter("callEndTime"));
			Integer stopReason = Integer.parseInt(request.getParameter("stopReason"));
			Long ti = Long.parseLong(request.getParameter("ti"));
			String au = request.getParameter("au");
			
			System.out.println(callbackId);
			System.out.println(pcid);
			System.out.println(startTime);
			System.out.println(endTime);
			System.out.println(stopReason);
			System.out.println(ti);
			System.out.println(au);
			
			url = String.format(Api.API_CALLHANGUP_STR, SystemConfig.getString("hostServer"), callbackId, pcid, startTime, endTime, stopReason, ti, au);
		}else if("recordEnd".equals(action)){
			String callbackId = request.getParameter("fyCallId");
			Long ti = Long.parseLong(request.getParameter("ti"));
			String au = request.getParameter("au");
			
			url = String.format(Api.API_RECORDEND_STR, SystemConfig.getString("hostServer"), callbackId, ti, au);
		}
		
		JSONObject res = HttpHelper.httpGet(url);
		
		if(res != null && res.containsKey("errorCode") && res.getInteger("errorCode") == 0){
			resultCode = 0;
			resultMsg = "success";
		}else{
			resultCode = 1;
			resultMsg = "fail";
		}
		
		Map<String, Object> result = new HashMap<String, Object>();
		
		result.put("resultCode", resultCode);
		result.put("resultMsg", resultMsg);
		
		PrintWriter out = response.getWriter();
		
		out.write(JSONObject.toJSONString(result));
		
		out.close();  
        out = null;
	}
	
}

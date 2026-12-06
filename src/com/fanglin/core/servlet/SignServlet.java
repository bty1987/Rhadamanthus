/**
 * @File Name		: SignServlet.java
 * @Package   	: com.fanglin.common.servlet
 * @Version		: 1.0
 * @Date			: 2016-4-26
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.core.servlet;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Date;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.FileUtils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fanglin.common.bean.WArticle;
import com.fanglin.common.bean.WCustomerService;
import com.fanglin.common.bean.WMessage;
import com.fanglin.utils.HttpHelper;
import com.fanglin.utils.SignUtil;
import com.fanglin.utils.XmlUtil;

public class SignServlet extends HttpServlet {

	private static final long serialVersionUID = -6840372695936051592L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		String signature = request.getParameter("signature"); // 微信加密签名
		String timestamp = request.getParameter("timestamp"); // 时间戳
		String nonce = request.getParameter("nonce"); // 随机数
		String echostr = request.getParameter("echostr"); // 随机字符串

		PrintWriter out = response.getWriter();

		// 通过检验signature对请求进行校验，若校验成功则原样返回echostr，表示接入成功，否则接入失败

		if (SignUtil.checkSignature(signature, timestamp, nonce)) {
			out.print(echostr);
		}

		out.close();
		out = null;
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");
		response.setCharacterEncoding("UTF-8");

		String respXml = ""; // xml格式的消息数据

		String respContent = "未知的消息类型!"; // 默认返回的文本消息内容

		StringBuffer sb = new StringBuffer();
		InputStream is = request.getInputStream();
		InputStreamReader isr = new InputStreamReader(is, "UTF-8");
		BufferedReader br = new BufferedReader(isr);
		String s = "";
		while ((s = br.readLine()) != null) {
			sb.append(s);
		}

		String xml = sb.toString(); // 次即为接收到微信端发送过来的xml数据

		try {
			Map<String, String> result = XmlUtil.parseXml(xml);

			String fromUserName = result.get("FromUserName"); // 发送方帐号

			String toUserName = result.get("ToUserName"); // 开发者微信号

			String msgType = result.get("MsgType"); // 消息类型

			if (msgType.equals("text")) {
				respContent = "您发送的是文本消息!";

				// String content = result.get("Content");
				// respXml = packageWMessage(toUserName, "opMiKuMKZb-v0lkGY56MhkNzrePY", content).toXML();

				respXml = packageWCustomerService(fromUserName, toUserName).toXML();

			} else if (msgType.equals("image")) { // 图片消息
				respContent = "您发送的是图片消息!";
			} else if (msgType.equals("voice")) { // 语音消息
				respContent = "您发送的是语音消息!";
			} else if (msgType.equals("video")) { // 视频消息
				respContent = "您发送的是视频消息!";
			} else if (msgType.equals("shortvideo")) { // 视频消息
				respContent = "您发送的是小视频消息!";
			} else if (msgType.equals("location")) { // 地理位置消息
				respContent = "您发送的是地理位置消息!";
			} else if (msgType.equals("link")) { // 链接消息
				respContent = "您发送的是链接消息!";
			} else if (msgType.equals("event")) { // 事件推送

				respContent = "您发送的是事件消息!";

				String eventType = result.get("Event"); // 事件类型

				if (eventType.equals("subscribe")) { // 关注 , 其他类型包括 unsubscribe, scan, LOCATION
					respXml = packageWMessage(fromUserName, toUserName).toXML();

					System.out.println(String.format("https://www.fanglinserver.com/queryUserInfo.do?openId=%s&company=250852521", fromUserName));
					HttpHelper.httpGet(String.format("https://www.fanglinserver.com/queryUserInfo.do?openId=%s&company=250852521", fromUserName));
				} else if (eventType.equals("CLICK")) { // 自定义菜单

					String eventkey = result.get("EventKey");

					if ("help".equals(eventkey)) {
						respXml = packageWMessage(fromUserName, toUserName).toXML();
					}
				}
			}

			System.out.println(respContent);
			System.out.println(msgType);

			// System.out.println(respXml);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}

		PrintWriter out = response.getWriter();

		out.write(respXml);

		out.close();
		out = null;
	}

	private WCustomerService packageWCustomerService(String fromUserName, String toUserName) {
		WCustomerService customerService = new WCustomerService();

		customerService.setFromUserName(toUserName);
		customerService.setToUserName(fromUserName);
		customerService.setCreateTime(new Date().getTime());

		return customerService;
	}

	private WMessage packageWMessage(String fromUserName, String toUserName) throws IOException {

		WMessage wmessage = new WMessage();

		wmessage.setFromUserName(toUserName);
		wmessage.setToUserName(fromUserName);
		wmessage.setCreateTime(new Date().getTime());
		wmessage.setMsgType("news");
		wmessage.setArticleCount(1);
		wmessage.setArticles(new ArrayList<WArticle>());

		String filepath = SignServlet.class.getClassLoader().getResource("subscribe.json").getPath();

		File file = new File(filepath);

		if (file.exists()) {
			String content = FileUtils.readFileToString(file, "UTF-8");
			JSONObject json = JSONObject.parseObject(content);

			JSONArray subscribes = json.getJSONArray("subscribes");

			int count = subscribes.size();

			for (int i = 0; i < count; i++) {
				JSONObject scribe = subscribes.getJSONObject(i);
				wmessage.getArticles().add(new WArticle(scribe.getString("title"), scribe.getString("describe"), scribe.getString("image"), scribe.getString(("url"))));
			}

			wmessage.setArticleCount(count);
		}

		return wmessage;
	}

}

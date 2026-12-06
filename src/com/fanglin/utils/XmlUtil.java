/**
 * @File Name		: XmlUtil.java
 * @Package   	: com.fanglin.utils
 * @Version		: 1.0
 * @Date			: 2016-6-7
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.utils;

import java.io.ByteArrayInputStream;
import java.io.Writer;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.xml.sax.InputSource;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.common.bean.WPayment;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.core.util.QuickWriter;
import com.thoughtworks.xstream.io.HierarchicalStreamWriter;
import com.thoughtworks.xstream.io.xml.PrettyPrintWriter;
import com.thoughtworks.xstream.io.xml.XppDriver;

public class XmlUtil {
	
	private static XStream xstream;
	
	public static String toXml(Object object, Class<?> clazz){
		
		xstream = new XStream(new XppDriver() {
	        public HierarchicalStreamWriter createWriter(Writer out) {
	            return new PrettyPrintWriter(out) {
	                
	                boolean cdata = true; //增加CDATA标记

	                @SuppressWarnings("rawtypes")
	                public void startNode(String name, Class clazz) {
	                    super.startNode(name, clazz);
	                }

	                protected void writeText(QuickWriter writer, String text) {
	                    if (cdata) {
	                        writer.write("<![CDATA[");
	                        writer.write(text);
	                        writer.write("]]>");
	                    } else {
	                        writer.write(text);
	                    }
	                }
	            };
	        }
	    });
		
		xstream.alias("xml", clazz);
		
        return xstream.toXML(object);
	}
	
	@SuppressWarnings("rawtypes")
	public static String toXML(Map<String, String> params) {
        StringBuffer sb = new StringBuffer();
        sb.append("<xml>");
        Set es = params.entrySet();
        Iterator it = es.iterator();
        while (it.hasNext()) {
            Map.Entry entry = (Map.Entry)it.next();
            String k = (String)entry.getKey();
            String v = (String)entry.getValue();
            if (null != v && !"".equals(v) && !"appkey".equals(k)) {
                sb.append("<" + k + ">" + params.get(k) + "</" + k + ">\n");
            }
        }
        sb.append("</xml>");
        return sb.toString();
    }
	
	@SuppressWarnings("unchecked")
	public static Map<String, String> parseXml(String xml) throws FLException {
		
		Document document = null;
        Map<String, String> map = new HashMap<String, String>();

        try {
			document = DocumentHelper.parseText(xml);
			Element root = document.getRootElement();
			List<Element> elementList = root.elements();

			for (Element e: elementList){
			    map.put(e.getName(), e.getText());
			}
		} catch (DocumentException e) {
			throw new FLException(910000, "系统处理问题");
		}
        
        return map;
    }
	
	public static Map<String, String> toMap(byte[] xmlBytes,String charset) throws Exception{
        SAXReader reader = new SAXReader(false);
        InputSource source = new InputSource(new ByteArrayInputStream(xmlBytes));
        source.setEncoding(charset);
        Document doc = reader.read(source);
        Map<String, String> params = XmlUtil.toMap(doc.getRootElement());
        return params;
    }
	
	@SuppressWarnings("unchecked")
	public static Map<String, String> toMap(Element element){
        Map<String, String> rest = new HashMap<String, String>();
        List<Element> els = element.elements();
        for(Element el : els){
            rest.put(el.getName().toLowerCase(), el.getTextTrim());
        }
        return rest;
    }

	public static void main(String[] args) throws Exception {
		WPayment payInfo = new WPayment();
        payInfo.setAppid("111");
        payInfo.setDevice_info("WEB");
        payInfo.setMch_id("111");
        payInfo.setNonce_str("111");
        payInfo.setBody("这里是某某白米饭的body");
        payInfo.setAttach("111");
        payInfo.setOut_trade_no("111");
        payInfo.setTotal_fee(111);
        payInfo.setSpbill_create_ip("111");
        payInfo.setNotify_url("111");
        payInfo.setTrade_type("JSAPI");
        payInfo.setOpenid("111");
        
        System.out.println(XmlUtil.toXml(payInfo, WPayment.class).replace("__", "_"));
        
        System.out.println(XmlUtil.parseXml(XmlUtil.toXml(payInfo, WPayment.class).replace("__", "_")));
        
        Map<String, String> map = new HashMap<String, String>();
        
        map.put("1", "2");
        map.put("3", "4");
        
        System.out.println(XmlUtil.toXml(map, Map.class));
	}
}

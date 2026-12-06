/**
 * @File Name		: WMessage.java
 * @Package   	: com.fanglin.common.bean
 * @Version		: 1.0
 * @Date			: 2017-7-12
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.bean;

import java.io.Serializable;
import java.util.List;

public class WMessage implements Serializable{
	
	private static final long serialVersionUID = -4892567148097964454L;
	
	private String ToUserName;
	
	private String FromUserName;
	
	private Long CreateTime;
	
	private String MsgType;
	
	private String content;
	
	private Integer ArticleCount;
	
	private List<WArticle> Articles;

	public String getToUserName() {
		return ToUserName;
	}

	public void setToUserName(String toUserName) {
		ToUserName = toUserName;
	}

	public String getFromUserName() {
		return FromUserName;
	}

	public void setFromUserName(String fromUserName) {
		FromUserName = fromUserName;
	}

	public Long getCreateTime() {
		return CreateTime;
	}

	public void setCreateTime(Long createTime) {
		CreateTime = createTime;
	}

	public String getMsgType() {
		return MsgType;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public void setMsgType(String msgType) {
		MsgType = msgType;
	}

	public Integer getArticleCount() {
		return ArticleCount;
	}

	public void setArticleCount(Integer articleCount) {
		ArticleCount = articleCount;
	}

	public List<WArticle> getArticles() {
		return Articles;
	}

	public void setArticles(List<WArticle> articles) {
		Articles = articles;
	}
	
	public String toXML() {
        StringBuilder sb = new StringBuilder();
        sb.append("<xml>");
        sb.append(String.format("<ToUserName><![CDATA[%s]]></ToUserName>", ToUserName));
        sb.append(String.format("<FromUserName><![CDATA[%s]]></FromUserName>", FromUserName));
        sb.append("<CreateTime>").append(this.getCreateTime()).append("</CreateTime>");
        sb.append(String.format("<MsgType><![CDATA[%s]]></MsgType>", MsgType));
        
        if("text".equals(MsgType)){
        	sb.append(String.format("<Content>< ![CDATA[%s] ]></Content>", content));
        }else if("news".equals(MsgType)){
        	 sb.append("<ArticleCount>").append(ArticleCount).append("</ArticleCount>");
             sb.append("<Articles>");
             for (WArticle article : Articles) {
                 sb.append("<item>");
                 sb.append(String.format("<Title><![CDATA[%s]]></Title>", article.getTitle()));
                 sb.append(String.format("<Description><![CDATA[%s]]></Description>", article.getDescription()));
                 sb.append(String.format("<PicUrl><![CDATA[%s]]></PicUrl>", article.getPicUrl()));
                 sb.append(String.format("<Url><![CDATA[%s]]></Url>", article.getUrl()));
                 sb.append("</item>");
             }
             sb.append("</Articles>");
        }
       
        sb.append("</xml>");
        
        return sb.toString();
    }
	
}

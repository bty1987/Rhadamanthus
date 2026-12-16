/**
 * @File Name	: BaseListAction.java
 * @Package		：com.fanglin.action 
 * @Version		: 1.0
 * @Date		: 2014-7-7
 * @Copyright	: Copyright Creators 2014
 * @Author		: bty1987
 * @Email		: 
 * Describing	: 基类Action 当返回的是非列表的Action是继承BaseAction类，返回列表时继承BaseListAction类
 */

package com.fanglin.core.action;

import java.util.ArrayList;
import java.util.List;

import org.apache.struts2.json.annotations.JSON;

import com.fanglin.core.vo.Filter;
import com.fanglin.utils.Paging;

public class BaseListAction extends BaseAction {

	private static final long serialVersionUID = 8821805938013339716L;
	
	private Paging paging;
	
	private List<Filter> filters = new ArrayList<Filter>();
	
	private String condition;
	
	public Paging getPaging(){

		// 框架级兜底: paging由Struts参数注入(paging.rows/page), 调用方未携带时为null, 透传到PagingQuery构造NPE;
		// 惰性初始化为第一页20条, 全站分页接口免判空(2026-12-16 pageAddReduce外部调用方缺失paging NPE实证);
		// 显式new Paging(1, 20)而非默认构造: 默认page=0会被分页应用(setFirstResult((page-1)*rows))算出负偏移
		if (paging == null) {
			paging = new Paging(1, Paging.DEFAULT_MAX_RESULTS);
		}

		return paging;
	}

	public void setPaging(Paging paging){
		this.paging = paging;
	}

	@JSON(serialize = false)
	public List<Filter> getFilters(){
		return filters;
	}

	public void setFilters(List<Filter> filters){
		this.filters = filters;
	}

	public String getCondition() {
		return condition;
	}

	public void setCondition(String condition) {
		this.condition = condition;
	}
	
}

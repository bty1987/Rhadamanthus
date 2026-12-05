/**
 * @File Name	: Paging.java
 * @Package		: com.fanglin.utils 
 * @Version		: 1.0
 * @Date		: 2014-7-7
 * @Copyright	: Copyright Creators 2014
 * @Author		: bty1987
 * @Email		: 
 * Describing	: 分页结果的工具类
 */ 

package com.fanglin.utils;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

public class Paging implements Serializable {

	private static final long serialVersionUID = -236455755726836664L;

	public static final int DEFAULT_MAX_RESULTS = 20;

	/** 单页条数上限缺省值(sysconfig paging.maxRows) */
	public static final int DEFAULT_MAX_ROWS = 1000;

	/** 不分页(noPage=1)单次总量上限缺省值(sysconfig paging.noPageMax) */
	public static final int DEFAULT_NO_PAGE_MAX = 5000;
	
	private List<?> data = Collections.EMPTY_LIST; // 查询结果
	
	private Integer page = 0;
	
	private Integer rows = DEFAULT_MAX_RESULTS;
	
	private Integer totalPage = 0;
	
	private Integer totalRecords = 0; // 符合查询条件的总记录数
	
	private Integer noPage = 0;
	
	public Paging(){
		super();
	}

	public Paging(Integer page, Integer rows){
		super();
		this.page = page;
		this.rows = rows;
	}

	public List<?> getData(){
		return data;
	}

	public void setData(List<?> data){
		this.data = data;
	}

	public Integer getPage(){
		return page;
	}

	public void setPage(Integer page){
		this.page = page;
	}

	public Integer getRows(){
		return rows;
	}

	/**
	 * 客户端传参入口(Struts 绑定 paging.rows): 每页条数收敛到 [1, paging.maxRows(默认1000)], 防一页拉全表;
	 * 服务端自建 Paging 走构造器不受影响
	 */
	public void setRows(Integer rows){
		int max = SystemConfig.getInt("paging.maxRows", DEFAULT_MAX_ROWS);
		if (rows == null || rows < 1) {
			this.rows = DEFAULT_MAX_RESULTS;
		} else {
			this.rows = rows > max ? max : rows;
		}
	}

	public Integer getTotalRecords(){
		return totalRecords;
	}

	public void setTotalRecords(Integer totalRecords){
		this.totalRecords = totalRecords;
	}

	public Integer getTotalPage(){
		return totalPage;
	}

	public void setTotalPage(Integer totalPage){
		this.totalPage = totalPage;
	}

	public Integer getNoPage() {
		return noPage;
	}

	public void setNoPage(Integer noPage) {
		this.noPage = noPage;
	}

}

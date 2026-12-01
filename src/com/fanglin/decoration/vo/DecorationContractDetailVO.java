package com.fanglin.decoration.vo;

import java.io.Serializable;

public class DecorationContractDetailVO implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long dcrid;

	private Long dcid;

	// 注入键值对JSON(查询接口已解密并脱敏敏感槽位)
	private String dataContent;

	// 注入表格JSON(原样)
	private String tableContent;

	public DecorationContractDetailVO() {
		super();
	}

	public Long getDcrid() {
		return dcrid;
	}

	public void setDcrid(Long dcrid) {
		this.dcrid = dcrid;
	}

	public Long getDcid() {
		return dcid;
	}

	public void setDcid(Long dcid) {
		this.dcid = dcid;
	}

	public String getDataContent() {
		return dataContent;
	}

	public void setDataContent(String dataContent) {
		this.dataContent = dataContent;
	}

	public String getTableContent() {
		return tableContent;
	}

	public void setTableContent(String tableContent) {
		this.tableContent = tableContent;
	}

}

package com.fanglin.personel.vo;

import com.fanglin.common.vo.KeyValueVO;

/**
 * 人员联想补全项: 在 key/value 之外带出人员类型(0人员 1厂商 4驻店)
 */
public class UserKeyValueVO extends KeyValueVO {

	private Short type;

	public Short getType() {
		return type;
	}

	public void setType(Short type) {
		this.type = type;
	}

}

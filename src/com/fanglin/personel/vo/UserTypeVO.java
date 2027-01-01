package com.fanglin.personel.vo;

import com.fanglin.communion.vo.DepartmentVO;
import com.fanglin.communion.vo.DutyVO;

/**
 * 人员基础信息 + 人员类型(UserPO.type)
 *
 * type 不放在 UserBaseVO: 该类会反向拷贝回 UserPO(vtp), 放入会误改人员类型
 */
public class UserTypeVO extends UserBaseVO {

	private static final long serialVersionUID = 1L;

	private Short type;

	public UserTypeVO(DutyVO duty, DepartmentVO dept) {
		super(duty, dept);
	}

	public Short getType() {
		return type;
	}

	public void setType(Short type) {
		this.type = type;
	}

}

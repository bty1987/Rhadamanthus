package com.fanglin.common.dao;

import java.sql.Timestamp;
import java.util.List;

import com.fanglin.common.po.SmsCodePO;
import com.fanglin.core.dao.Dao;

public interface SmsCodeDao extends Dao<SmsCodePO> {

	public void insertSmsCode(SmsCodePO smsCodePO);

	/**
	 * 校验取码: 该手机号最新一条 未使用 未过期 的验证码记录
	 */
	public SmsCodePO querySmsCodeForVerify(List<String> phoneForms, Timestamp now);

	/**
	 * 60s 频控: 该手机号最新一条记录的生成时间(无记录返回 null)
	 */
	public Timestamp querySmsCodeLastTime(List<String> phoneForms);

}

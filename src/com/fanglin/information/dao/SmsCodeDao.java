package com.fanglin.information.dao;

import java.sql.Timestamp;
import java.util.List;

import com.fanglin.information.po.SmsCodePO;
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

	/**
	 * 日上限: 该手机号 since 之后生成的验证码条数
	 */
	public long countSmsCodeSince(List<String> phoneForms, Timestamp since);

	/**
	 * 校验成功消费: 仅当仍为未使用时置已用(条件更新防并发重复消费), 返回影响行数
	 */
	public int consumeSmsCode(long scid);

	/**
	 * 校验失败计数 +1, 达 maxFail 次同时置作废; 返回影响行数
	 */
	public int failSmsCode(long scid, int maxFail);

}

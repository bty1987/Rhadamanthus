/**
 * @File Name		: PhoneCallbackServiceImpl.java
 * @Package   	: com.fanglin.information.service.impl
 * @Version		: 1.0
 * @Date			: 2026-12-06
 * @Copyright	: Copyright Creators 2014
 * @Author			: baity
 * @Email			: bty1987@163.com
 * @Describing	: 电话回拨回调占位实现(platform合并批f49cf4e5e拷入了接口PhoneCallbackService/PO/Dao但漏拷本实现,
 *                  首次部署注入期NoSuchBeanDefinitionException暴露); hades.phonecallback表实测0行=平台侧从未真实使用,
 *                  与同域DingCallbackServiceImpl占位风格保持一致, 真接外呼平台时再实装(callback/callhangup/recordend落库语义)
 */

package com.fanglin.information.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.information.service.PhoneCallbackService;
import com.fanglin.information.vo.PhoneCallback;

@Service("phoneCallbackService")
@Transactional(readOnly = true)
public class PhoneCallbackServiceImpl implements PhoneCallbackService {

	@Override
	public int callback(PhoneCallback phoneCallback) {
		return 0;
	}

	@Override
	public int callhangup(PhoneCallback phoneCallback) {
		return 0;
	}

	@Override
	public int recordend(PhoneCallback phoneCallback) {
		return 0;
	}

}

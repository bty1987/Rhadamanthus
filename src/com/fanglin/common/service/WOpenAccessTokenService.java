/**
 * @File Name		: WOpenAccessTokenService.java
 * @Package   	: com.fanglin.common.service
 * @Version		: 1.0
 * @Date			: 2016-6-4
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.service;

import com.fanglin.common.vo.WXConfigVO;
import com.fanglin.core.interceptor.FLException;

public interface WOpenAccessTokenService {
	
	public int queryAccessTokenByCode(WXConfigVO wxConfigVO, String company) throws FLException;
	
	public int deleteWOpenAccessTokenByOperateTime();

}

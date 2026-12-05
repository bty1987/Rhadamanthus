/**
 * @File Name		: WXOpenUnionService.java
 * @Package   	: com.fanglin.common.service
 * @Version		: 1.0
 * @Date			: 2017-6-1
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.common.service;

import com.fanglin.common.vo.WXOpenUnionVO;

public interface WXOpenUnionService {
	
	public WXOpenUnionVO queryWxOpenUnionByOpenId(WXOpenUnionVO wxOpenUnionVO);
	
	public WXOpenUnionVO queryWxOpenUnionByUnionIdAType(WXOpenUnionVO wxOpenUnionVO);
	
	public int saveWxOpenUnion(WXOpenUnionVO wxOpenUnionVO);

}

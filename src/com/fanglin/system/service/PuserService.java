/**
 * @File Name		: PuserService.java
 * @Package   	: com.fanglin.system.service
 * @Version		: 1.0
 * @Date			: 2018-5-1
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.system.service;

import com.fanglin.system.vo.PuserVO;

public interface PuserService {
	
	public PuserVO queryPuser(PuserVO puserVO);
	
	public int addPuser(PuserVO puserVO);
	
	public int deletePuser(PuserVO puserVO);

}

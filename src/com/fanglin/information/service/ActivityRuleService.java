/**
 * @File Name		: ActivityRuleService.java
 * @Package   	: com.fanglin.information.service
 * @Version		: 1.0
 * @Date			: 2027-01-01
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 活动奖励规则 Service (一行一档位)
 */

package com.fanglin.information.service;

import java.util.List;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.information.vo.ActivityRuleVO;

public interface ActivityRuleService {

	public List<ActivityRuleVO> queryActivityRuleByAid(ActivityRuleVO activityRuleVO);

	public void addActivityRule(ActivityRuleVO activityRuleVO) throws FLException;

	public void updateActivityRule(ActivityRuleVO activityRuleVO) throws FLException;

	public void deleteActivityRule(ActivityRuleVO activityRuleVO) throws FLException;

	public void enableActivityRule(ActivityRuleVO activityRuleVO) throws FLException;

	public void disableActivityRule(ActivityRuleVO activityRuleVO) throws FLException;

}

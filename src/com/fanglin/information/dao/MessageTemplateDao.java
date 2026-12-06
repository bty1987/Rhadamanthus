/**
 * @File Name		: MessagTemplateDao.java
 * @Package   	: com.fanglin.information.dao
 * @Version		: 1.0
 * @Date			: 2017-7-3
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.information.dao;

import com.fanglin.core.dao.Dao;
import com.fanglin.information.po.MessageTemplatePO;

public interface MessageTemplateDao extends Dao<MessageTemplatePO> {
	
	public MessageTemplatePO queryMessageTemplate(String name, short type);
	
	public MessageTemplatePO queryMessageTemplate(String name, short type, int company);

}

/**
 * @File Name		: MessageTemplateDaoImpl.java
 * @Package   	: com.fanglin.message.dao.impl
 * @Version		: 1.0
 * @Date			: 2017-7-3
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.message.dao.impl;

import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.message.dao.MessageTemplateDao;
import com.fanglin.message.po.MessageTemplatePO;

@Repository("messageTemplateDao")
public class MessageTemplateDaoImpl extends DaoImpl<MessageTemplatePO> implements MessageTemplateDao {
	
	public MessageTemplateDaoImpl(){
		super(MessageTemplatePO.class);
	}
	
	@Override
	public MessageTemplatePO queryMessageTemplate(String name, short type) {
		return (MessageTemplatePO) session().createCriteria(MessageTemplatePO.class).add(Restrictions.eq(MessageTemplatePO.COLUMN_NAME_STR, name)).add(Restrictions.eq(MessageTemplatePO.COLUMN_TYPE_STR, type)).uniqueResult();
	}

	@Override
	public MessageTemplatePO queryMessageTemplate(String name, short type, int company) {
		return (MessageTemplatePO) session().createCriteria(MessageTemplatePO.class).add(Restrictions.eq(MessageTemplatePO.COLUMN_NAME_STR, name)).add(Restrictions.eq(MessageTemplatePO.COLUMN_TYPE_STR, type)).add(Restrictions.eq(MessageTemplatePO.COLUMN_COMPANY_STR, company)).uniqueResult();
	}

}

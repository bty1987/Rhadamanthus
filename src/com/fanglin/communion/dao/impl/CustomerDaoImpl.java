/**
 * Title: CustomerDaoImpl
 * Description:
 * Copyright: Copyright (c) 2013 All rights reserved.
 * Company: BTY
 * @author bty1987
 *
 */

package com.fanglin.communion.dao.impl;

import java.util.Arrays;
import java.util.List;

import org.hibernate.SQLQuery;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.communion.dao.CustomerDao;
import com.fanglin.communion.po.CustomerPO;
import com.fanglin.communion.po.CustomerPhonePO;
import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.core.vo.Filter;
import com.fanglin.core.security.SensitiveDataHelper;
import com.fanglin.utils.Paging;
import com.fanglin.utils.SystemConfig;

@Repository("customerDao")
public class CustomerDaoImpl extends DaoImpl<CustomerPO> implements CustomerDao {

	public CustomerDaoImpl() {
		super(CustomerPO.class);
	}

	@Override
	public List<CustomerPO> pageCustomer(Paging paging, List<Filter> filters, Integer company) {

		PagingQuery<CustomerPO> query = pagingQuery(paging, CustomerPO.class);

		queryFilterExcute(query, filters);

		if (SystemConfig.getInt("multicompany", 0) != 0) {
			query.add(Restrictions.eq("company", company));
		}

		query.asc("cid");

		return query.list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<CustomerPO> queryCustomerByPinyin(String pinyinName, int limit, Integer company) {

		String likestr = String.format("%s%%", pinyinName);

		StringBuffer sql = new StringBuffer();

		sql.append("select c.* ");
		sql.append("from communion.customer c left join communion.customerphone cp on c.cid = cp.cid ");
		sql.append("where (c.pinyinAll like :pinyinAll or c.pinyinAB like :pinyinAB or c.name like :name) or (cp.phone in (:phones) and cp.status = :status) ");

		if (SystemConfig.getInt("multicompany", 0) != 0) {
			sql.append("and c.company =:company ");
		}


		sql.append("group by c.cid ");
		sql.append("limit :limit ");

		SQLQuery query = session().createSQLQuery(sql.toString()).addEntity(CustomerPO.class);
		query.setString("pinyinAll", likestr).setString("pinyinAB", likestr).setString("name", likestr).setShort("status", CustomerPhonePO.STATUS_ENABLE_INT).setInteger("limit", limit);

		// 同时识别 11 位全号与前三后四脱敏号(如 138****5678), 展开双时代形态匹配密文列
		if (pinyinName != null && pinyinName.matches("1[3-9]\\d(\\d{4}|\\*{4})\\d{4}")) {
			query.setParameterList("phones", SensitiveDataHelper.getAllPhoneForms(pinyinName));
		} else {
			query.setParameterList("phones", Arrays.asList(pinyinName));
		}

		if (SystemConfig.getInt("multicompany", 0) != 0) {
			query.setInteger("company", company);
		}

		return query.list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public CustomerPO queryCustomerByToken(String token) {

		List<CustomerPO> customerPOs = session().createCriteria(CustomerPO.class)
			.add(Restrictions.eq("token", token))
			.add(Restrictions.ne("status", CustomerPO.STATUS_INIT_INT))
			.list();

		return customerPOs.isEmpty() ? null : customerPOs.get(0);
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<CustomerPO> queryCustomer(String phone) {
		// phone 列为密文存储, 入参明文自动展开为全号+脱敏全部形态匹配
		return session().createCriteria(CustomerPO.class).add(Restrictions.in("phone", SensitiveDataHelper.getAllPhoneForms(phone))).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<CustomerPO> queryCustomer(List<String> phones) {
		// 契约: 调用方须先经 SensitiveDataHelper.getAllEncryptedForms 展开形态(密文列只支持等值匹配)
		return session().createCriteria(CustomerPO.class).add(Restrictions.in("phone", phones)).list();
	}

	private void queryFilterExcute(PagingQuery<?> query, List<Filter> filters) {

		if (filters == null) return;

		for (Filter filter : filters) {

			String field = filter.getField();
			String data = filter.getData();

			if ("customerName".equals(field)) {
				// customerName条件=按客户名模糊查, 挂CustomerPO实际属性name(历史上误挂customerName不存在属性致pageCustomer必炸)
				query.add(query.getCriterion("name", filter));
			} else if ("relationshipType".equals(field)) {
				query.add(query.getCriterion("relationshipType", filter));
			} else if ("type".equals(field)) {
				query.add(Restrictions.eq("type", Short.valueOf(data)));
			} else if ("phone".equals(field)) {
				query.add(Restrictions.in("phone", SensitiveDataHelper.getAllPhoneForms(data)));
			}
		}
	}
}

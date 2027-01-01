/**
 * @File Name		: InstorerDaoImpl.java
 * @Package   	: com.fanglin.personel.dao.impl
 * @Version		: 1.0
 * @Date			: 2019-10-11
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.personel.dao.impl;

import java.math.BigInteger;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.criterion.Disjunction;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.SensitiveDataHelper;
import com.fanglin.core.vo.Filter;
import com.fanglin.personel.dao.InstorerDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.utils.Paging;
import com.fanglin.utils.SystemConfig;

@Repository("instorerDao")
public class InstorerDaoImpl extends DaoImpl<UserPO> implements InstorerDao {

	public InstorerDaoImpl() {
		super(UserPO.class);
	}

	@Override
	public List<UserPO> pageInstorer(Paging paging, List<Filter> filters, int company) {

		PagingQuery<UserPO> query = pagingQuery(paging, UserPO.class);

		query.add(Restrictions.eq("company", company));
		query.add(Restrictions.eq("type", UserPO.TYPE_INSTORER_INT));

		queryFilterExcute(query, filters);

		return query.list();
	}

	@Override
	public List<UserPO> queryInstorerByPinyin(String pinyin, int company) throws FLException {

		PagingQuery<UserPO> query = pagingQuery(new Paging(0, 10), UserPO.class);

		if (SystemConfig.getInt("multicompany", 0) != 0) {
			query.add(Restrictions.eq("company", company));
		}

		query.add(Restrictions.eq("type", UserPO.TYPE_INSTORER_INT));

		// 选人补全只出在职人员(前端传的 user.status 本 Action 不接收, 过滤固定在此)
		query.add(Restrictions.eq("status", UserPO.STATUS_ONJOB_INT));

		query.alias("role", "role");

		if (StringUtils.isNotEmpty(pinyin)) {

			Disjunction pinyinDisjunction = Restrictions.disjunction();

			pinyinDisjunction.add(Restrictions.like("currentName", pinyin, MatchMode.ANYWHERE));
			pinyinDisjunction.add(Restrictions.like("pinYin", pinyin, MatchMode.ANYWHERE));
			pinyinDisjunction.add(Restrictions.like("userId", pinyin, MatchMode.ANYWHERE));

			query.add(pinyinDisjunction);
		}

		return query.list();
	}

	@Override
	public int countInstorerByCompany(int company) {

		String sql = "select count(*) from communion.user where company = :company and type = :type";
		BigInteger count = (BigInteger) session().createSQLQuery(sql).setInteger("company", company).setShort("type", UserPO.TYPE_INSTORER_INT).uniqueResult();

		return count.intValue();
	}

	private void queryFilterExcute(PagingQuery<?> query, List<Filter> filters) {

		if (filters != null) {

			query.alias("dept", "dept");
			query.alias("role", "role");
			query.alias("duty", "duty");

			for (Filter filter : filters) {

				String field = filter.getField();
				String data = filter.getData();

				if ("userId".equals(field)) {
					query.add(query.getCriterion("userId", filter));
				} else if ("userName".equals(field)) {
					query.add(query.getCriterion("userName", filter));
				} else if ("roleId".equals(field)) {
					query.add(Restrictions.eq("role.rid", Integer.valueOf(data)));
				} else if ("deptId".equals(field)) {
					query.add(query.getCriterion("dept.no", filter));
				} else if ("status".equals(field)) {
					query.add(Restrictions.eq("status", Short.valueOf(data)));
				} else if ("phone".equals(field)) {
					// 库中手机号明文/密文并存: 密文只能按全号匹配, 明文仍支持部分号码
					query.add(Restrictions.or(Restrictions.in("phone", SensitiveDataHelper.getAllEncryptedForms(data)), query.getCriterion("phone", filter)));
				}
			}
		}
	}

}

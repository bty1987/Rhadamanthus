/**
 * @File Name		: DecorationDaoImpl
 * @Package   	: com.fanglin.dao.impl.decoration
 * @Version		: 1.0
 * @Date			: 2014-9-21
 * @Copyright	: Copyright Creators 2014
 * @Author		:  bty1987
 * @Email			: 
 * @Describing	: 
 */

package com.fanglin.decoration.dao.impl;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.fanglin.communion.po.CustomerPO;
import com.fanglin.core.dao.impl.DaoImpl;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.SensitiveDataHelper;
import com.fanglin.core.vo.Filter;
import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.system.service.impl.CompanyServiceImpl;
import com.fanglin.utils.Arith;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.Paging;

@Repository("decoratioDao")
public class DecorationDaoImpl extends DaoImpl<DecorationPO> implements DecorationDao {

	public DecorationDaoImpl() {
		super(DecorationPO.class);
	}

	@Override
	public List<DecorationPO> pageDecoration(Paging paging, List<Filter> filters, Integer company) throws FLException {

		PagingQuery<DecorationPO> query = pagingQuery(paging, DecorationPO.class);

		if (company != null) {
			query.add(query.getCriterion("company", company, "eq"));
		}

		queryFilterExcute(query, filters);

		query.add(query.getCriterion("otherStatus", DecorationPO.STATUS_INIT_INT, "eq")).desc("doid");

		return query.list();
	}

	@Override
	public List<DecorationPO> pageDecoration(Paging paging, List<Filter> filters, List<Integer> designDepartmentIds, List<Short> statuses, Integer company) throws FLException {

		PagingQuery<DecorationPO> query = pagingQuery(paging, DecorationPO.class);

		if (company != null) {
			query.add(query.getCriterion("company", company, "eq"));
		}

		if (designDepartmentIds != null && designDepartmentIds.size() > 0) {
			query.alias("designDept", "designDept").add(Restrictions.in("designDept.did", designDepartmentIds));
		}

		if (statuses != null && statuses.size() > 0) {
			query.add(Restrictions.in("status", statuses));
		}

		queryFilterExcute(query, filters);

		query.add(query.getCriterion("otherStatus", DecorationPO.STATUS_INIT_INT, "eq")).desc("doid");

		return query.list();
	}

	@Override
	public List<DecorationPO> pageDecorationForCompany(Paging paging, List<Filter> filters, Integer company) throws FLException {

		PagingQuery<DecorationPO> query = pagingQuery(paging, DecorationPO.class);

		if (company != null) {
			query.add(query.getCriterion("company", company, "eq"));
		}

		queryFilterExcute(query, filters);

		query.add(query.getCriterion("otherStatus", DecorationPO.STATUS_INIT_INT, "eq")).desc("doid");

		return query.list();
	}

	@Override
	public List<DecorationPO> pageDecorationForGeneral(Paging paging, List<Filter> filters, int company) throws FLException {

		PagingQuery<DecorationPO> query = pagingQuery(paging, DecorationPO.class);

		query.add(query.getCriterion("company", company, "eq"));

		List<Short> nostatus = Arrays.asList(DecorationPO.STATUS_TERMINATION_INT, DecorationPO.STATUS_WASTE_INT);

		query.add(Restrictions.not(Restrictions.in("status", nostatus)));

		queryFilterExcute(query, filters);

		query.add(query.getCriterion("otherStatus", DecorationPO.STATUS_INIT_INT, "eq")).desc("doid");

		return query.list();
	}

	@Override
	public List<DecorationPO> pageDecorationForGrade(Paging paging, List<Filter> filters, int company) throws FLException {

		PagingQuery<DecorationPO> query = pagingQuery(paging, DecorationPO.class);

		query.add(query.getCriterion("company", company, "eq"));
		query.add(query.getCriterion("grade", "A", "eq"));

		queryFilterExcute(query, filters);

		query.add(query.getCriterion("otherStatus", DecorationPO.STATUS_INIT_INT, "eq")).desc("doid");

		return query.list();
	}

	@Override
	public List<DecorationPO> pageDecorationForDesign(Paging paging, List<Filter> filters, int company) throws FLException {

		PagingQuery<DecorationPO> query = pagingQuery(paging, DecorationPO.class);

		query.add(query.getCriterion("company", company, "eq"));

		queryFilterExcute(query, filters);

		query.desc("doid");

		return query.list();
	}

	@Override
	public List<DecorationPO> pageDecorationForDesignDept(Paging paging, List<Filter> filters, List<Integer> dids, int company) throws FLException {

		PagingQuery<DecorationPO> query = pagingQuery(paging, DecorationPO.class);

		query.add(query.getCriterion("company", company, "eq"));

		if (dids != null && dids.size() > 0) {
			query.alias("designer", "designer").alias("designer.dept", "designerDept").add(Restrictions.in("designerDept.did", dids));
		}

		queryFilterExcute(query, filters);

		query.add(query.getCriterion("otherStatus", DecorationPO.STATUS_INIT_INT, "eq")).desc("doid");

		return query.list();
	}

	@Override
	public List<DecorationPO> pageDecorationForDesignerManager(Paging paging, List<Filter> filters, List<Integer> dids, List<Short> statuses, int company) throws FLException {

		PagingQuery<DecorationPO> query = pagingQuery(paging, DecorationPO.class);

		query.add(query.getCriterion("company", company, "eq"));

		if (dids != null && dids.size() > 0) {
			query.alias("designer", "designer").alias("designer.dept", "designerDept").add(Restrictions.in("designerDept.did", dids));
		}

		if (statuses != null && statuses.size() > 0) {
			query.add(Restrictions.in("status", statuses));
		}

		queryFilterExcute(query, filters);

		query.add(query.getCriterion("otherStatus", DecorationPO.STATUS_INIT_INT, "eq")).desc("doid");

		return query.list();
	}

	@Override
	public List<DecorationPO> pageDecorationForSalesman(Paging paging, List<Filter> filters, int company) throws FLException {

		PagingQuery<DecorationPO> query = pagingQuery(paging, DecorationPO.class);

		query.add(query.getCriterion("company", company, "eq"));

		queryFilterExcute(query, filters);

		query.add(query.getCriterion("otherStatus", DecorationPO.STATUS_INIT_INT, "eq")).desc("doid");

		return query.list();
	}

	@Override
	public List<DecorationPO> pageDecorationForSalesDept(Paging paging, List<Filter> filters, List<Integer> dids) throws FLException {

		PagingQuery<DecorationPO> query = pagingQuery(paging, DecorationPO.class);

		if (dids != null && dids.size() > 0) {
			query.alias("salesDept", "salesDept").add(Restrictions.in("salesDept.did", dids));
		}

		queryFilterExcute(query, filters);

		query.add(query.getCriterion("otherStatus", DecorationPO.STATUS_INIT_INT, "eq")).desc("doid");

		return query.list();
	}

	@Override
	public List<DecorationPO> pageDecorationForSalesmanManager(Paging paging, List<Filter> filters, List<Integer> salesmanDepartmentIds, List<Short> statuses) throws FLException {

		PagingQuery<DecorationPO> query = pagingQuery(paging, DecorationPO.class);

		if (salesmanDepartmentIds != null && salesmanDepartmentIds.size() > 0) {
			query.alias("salesman", "salesman").alias("salesman.dept", "salesmanDept").add(Restrictions.in("salesmanDept.did", salesmanDepartmentIds));
		}

		if (statuses != null && statuses.size() > 0) {
			query.add(Restrictions.in("status", statuses));
		}

		queryFilterExcute(query, filters);

		query.add(query.getCriterion("otherStatus", DecorationPO.STATUS_INIT_INT, "eq")).desc("doid");

		return query.list();
	}

	@Override
	public List<DecorationPO> queryDecoration(List<Filter> filters) throws FLException {

		PagingQuery<DecorationPO> query = pagingQuery(new Paging(), DecorationPO.class);

		queryFilterExcute(query, filters);

		query.notPaging();

		return query.list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<DecorationPO> queryDecorationByCustomerId(Long customerId) {
		return session().createCriteria(DecorationPO.class).createAlias("customer", "customer").add(Restrictions.eq("customer.cid", customerId)).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<DecorationPO> queryDecorationByCustomerIds(List<Long> customerIds) {
		return session().createCriteria(DecorationPO.class).createAlias("customer", "customer").add(Restrictions.in("customer.cid", customerIds)).list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<DecorationPO> queryDecorationByCustomer(Long cid, String customerId, List<Integer> companys) {

		List<Short> status = Arrays.asList(new Short[] { DecorationPO.STATUS_WASTE_INT, DecorationPO.STATUS_TERMINATION_INT, DecorationPO.STATUS_FINAL_INT, DecorationPO.STATUS_COMPLETED_INT });
		List<Short> balances = Arrays.asList(DecorationPO.BALANCESTATUS_INIT_INT);

		Criteria criteria = session().createCriteria(DecorationPO.class).add(Restrictions.in("company", companys)).createAlias("customer", "customer").add(Restrictions.and(Restrictions.not(Restrictions.in("status", status)), Restrictions.in("balanceStatus", balances)));

		if (cid != null) {
			criteria.add(Restrictions.eq("customer.cid", cid));
		} else {
			criteria.add(Restrictions.eq("customer.no", customerId));
		}

		return criteria.list();
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<DecorationPO> queryDecorationByHid(long hid) {
		return session().createCriteria(DecorationPO.class).createAlias("house", "house").add(Restrictions.eq("house.hid", hid)).list();
	}

	@Override
	public DecorationPO queryDecorationByHid(long hid, List<Integer> companys) {

		List<Short> statuss = Arrays.asList(DecorationPO.STATUS_WASTE_INT, DecorationPO.STATUS_TERMINATION_INT, DecorationPO.STATUS_FINAL_INT, DecorationPO.STATUS_COMPLETED_INT);
		List<Short> balances = Arrays.asList(DecorationPO.BALANCESTATUS_INIT_INT);

		return (DecorationPO) session().createCriteria(DecorationPO.class).createAlias("house", "house").add(Restrictions.eq("house.hid", hid)).add(Restrictions.and(Restrictions.not(Restrictions.in("status", statuss)), Restrictions.in("balanceStatus", balances))).add(Restrictions.in("company", companys)).setMaxResults(1).uniqueResult();
	}

	/**
	 * 撞单查询: 电话+楼盘楼号+公司同时匹配的装修单
	 *
	 * 公司: 装修单公司在 companys 内(调用方传 本公司+量房规则关联公司)
	 * 房屋: hid 相同(existHouse 已按 楼盘编号+楼号全加密形态 去重)
	 * 电话: cid 相同, 或两侧电话前三后四相同 -- 库中电话为脱敏存储且存在全号/脱敏两代客户档案并存,
	 *       同一电话可能对应多个 cid, 仅比 cid 会漏判
	 *
	 * @param companys 公司范围, 必填
	 * @param valid true: 只取有效单(排除废单/终止/决算/完工, 结算状态初始), 口径同 queryDecorationByHid(hid, companys)
	 *              false: 不过滤状态, 由调用方自行过滤
	 */
	@Override
	@SuppressWarnings("unchecked")
	public List<DecorationPO> queryDecorationByCustomerAndHid(long cid, long hid, List<Integer> companys, boolean valid) {

		Criteria criteria = session().createCriteria(DecorationPO.class).createAlias("house", "house").add(Restrictions.eq("house.hid", hid)).add(Restrictions.in("company", companys));

		if (valid) {

			List<Short> statuss = Arrays.asList(DecorationPO.STATUS_WASTE_INT, DecorationPO.STATUS_TERMINATION_INT, DecorationPO.STATUS_FINAL_INT, DecorationPO.STATUS_COMPLETED_INT);
			List<Short> balances = Arrays.asList(DecorationPO.BALANCESTATUS_INIT_INT);

			criteria.add(Restrictions.and(Restrictions.not(Restrictions.in("status", statuss)), Restrictions.in("balanceStatus", balances)));
		}

		List<DecorationPO> decorationPOs = criteria.list();

		List<DecorationPO> results = new ArrayList<DecorationPO>();

		if (decorationPOs.isEmpty()) {
			return results;
		}

		CustomerPO customerPO = (CustomerPO) session().get(CustomerPO.class, cid);

		String phone = (customerPO != null) ? SensitiveDataHelper.decrypt(customerPO.getPhone()) : null;

		for (DecorationPO decorationPO : decorationPOs) {

			CustomerPO owner = decorationPO.getCustomer();

			if (owner == null) {
				continue;
			}

			if (owner.getCid() == cid || (phone != null && !phone.trim().isEmpty() && SensitiveDataHelper.phoneEquals(phone, owner.getPhone()))) {
				results.add(decorationPO);
			}
		}

		return results;
	}

	@Override
	public DecorationPO queryDecorationByOrderId(String orderId) {
		return (DecorationPO) session().createCriteria(DecorationPO.class).add(Restrictions.eq("orderId", orderId)).setMaxResults(1).uniqueResult();
	}

	@Override
	public DecorationPO queryDecorationByDoid(Long doid) {
		return (DecorationPO) session().get(DecorationPO.class, doid);
	}

	@Override
	public DecorationPO queryDecoration(String orderId, String phone) {
		return (DecorationPO) session().createCriteria(DecorationPO.class).createAlias("customer", "customer").add(Restrictions.eq("orderId", orderId)).add(Restrictions.eq("customer.phone", phone)).setMaxResults(1).uniqueResult();
	}

	@Override
	public DecorationPO queryDecoration(String orderId, List<String> phones) {
		return (DecorationPO) session().createCriteria(DecorationPO.class).createAlias("customer", "customer").add(Restrictions.eq("orderId", orderId)).add(Restrictions.in("customer.phone", phones)).setMaxResults(1).uniqueResult();
	}

	@Override
	public void changeDecorationForOrderId(String newOrderId, String oldOrderId) {

		String sql = "update decoration.decoration set orderId = :newOrderId where orderId = :oldOrderId";

		session().createSQLQuery(sql).setString("newOrderId", newOrderId).setString("oldOrderId", oldOrderId).executeUpdate();
	}

	@Override
	public void updateDesignStatus(String orderId, short designStatus) {
		String sql = "update decoration.decoration set designStatus = :designStatus where orderId = :orderId";
		session().createSQLQuery(sql).setShort("designStatus", designStatus).setString("orderId", orderId).executeUpdate();
	}

	private void queryFilterExcute(PagingQuery<?> query, List<Filter> filters) throws FLException {
		queryFilterExcute(query, filters, "");
	}

	public static void queryFilterExcute(PagingQuery<?> query, List<Filter> filters, String prefix) throws FLException {

		if (filters == null) return;

		if (prefix == null) {
			prefix = "";
		}

		if (!"".equals(prefix)) {

			query.alias(prefix, prefix);
			prefix = String.format("%s.", prefix);
		}

		for (Filter filter : filters) {

			String field = filter.getField();
			String data = filter.getData();
			String op = filter.getOp();

			if (field.contains("house")) {
				query.alias(String.format("%shouse", prefix), "house");
			} else if (field.contains("village")) {
				query.alias(String.format("%shouse", prefix), "house");
				query.alias("house.village", "village");
			} else if (field.contains("customer")) {
				query.alias(String.format("%scustomer", prefix), "customer");
			} else if (field.contains("designer")) {

				query.alias(String.format("%sdesigner", prefix), "designer");

				if (field.contains("department")) {
					query.alias("designDept", "designDept");
				}

				if (field.contains("region")) {
					query.alias("designDept", "designDept");
					query.alias("designDept.fatherDept", "designerRegion");
				}
			} else if ((field.contains("business") || field.contains("salesman"))) {

				query.alias(String.format("%ssalesman", prefix), "salesman");

				if (field.contains("department")) {
					query.alias("salesDept", "salesDept");
				}

				if (field.contains("region")) {
					query.alias("salesDept", "salesDept");
					query.alias("salesDept.fatherDept", "salesmanRegion");
				}
			} else if (field.contains("supervisor")) {

				query.alias(String.format("%ssupervisor", prefix), "supervisor");
			} else if (field.contains("quoter")) {

				query.alias(String.format("%squoter", prefix), "quoter");
			} else if (field.contains("escorter")) {

				query.alias(String.format("%sescorter", prefix), "escorter");
			} else if (field.contains("materialer")) {

				query.alias(String.format("%smaterialer", prefix), "materialer");
			} else if (field.contains("busitype")) {

				query.alias(String.format("%sbusitype", prefix), "busitype");
			} else if (field.contains("addition")) {

				query.alias(String.format("%saddition", prefix), "addition");
			}

			if ("decoration.orderId".equals(field)) {
				query.add(query.getCriterion(String.format("%sorderId", prefix), data, op));
			} else if ("decoration.customer.no".equals(field)) {
				query.add(query.getCriterion("customer.no", data, op));
			} else if ("decoration.customer.cid".equals(field)) {
				query.add(query.getCriterion("customer.cid", Long.valueOf(data), op));
			} else if ("decoration.customer.name".equals(field)) {
				query.add(query.getCriterion("customer.name", data, op));
			} else if ("decoration.house.houseNumber".equals(field)) {
				query.add(Restrictions.in("house.houseNumber", SensitiveDataHelper.getAllEncryptedForms(data)));
			} else if ("decoration.house.hid".equals(field)) {
				query.add(query.getCriterion("house.hid", Long.valueOf(data), op));
			} else if ("decoration.houseClass".equals(field)) {
				query.add(query.getCriterion(String.format("%shouseClass", prefix), data, op));
			} else if ("decoration.houseType".equals(field)) {
				query.add(query.getCriterion(String.format("%shouseType", prefix), data, op));
			} else if ("decoration.grade".equals(field)) {
				query.add(query.getCriterion(String.format("%sgrade", prefix), data, op));
			} else if ("decoration.status".equals(field)) {
				query.add(query.getCriterion(String.format("%sstatus", prefix), Short.valueOf(data), op));
			} else if ("decoration.statuses".equals(field)) {
				query.add(query.getCriterion(String.format("%sstatus", prefix), filter.getShorts(), op));
			} else if ("decoration.projectStatuses".equals(field)) {
				query.add(inLongValues(String.format("%sprojectStatus", prefix), data));
			} else if ("decoration.otherStatus".equals(field)) {
				query.add(query.getCriterion(String.format("%sotherStatus", prefix), data, "and"));
			} else if ("decoration.designer.userId".equals(field)) {
				query.add(query.getCriterion("designer.userId", data, op));
			} else if ("decoration.salesman.userId".equals(field)) {
				query.add(query.getCriterion("salesman.userId", data, op));
			} else if ("decoration.village.no".equals(field)) {
				query.add(query.getCriterion("village.no", data, op));
			} else if ("decoration.designer.department.no".equals(field)) {
				query.add(query.getCriterion("designDept.no", data, op));
			} else if ("decoration.salesman.department.no".equals(field)) {
				query.add(query.getCriterion("salesDept.no", data, op));
			} else if ("decoration.designer.name".equals(field)) {
				query.add(query.getCriterion("designer.currentName", data, op));
			} else if ("decoration.salesman.name".equals(field)) {
				query.add(query.getCriterion("salesman.currentName", data, op));
			} else if ("decoration.supervisor.userId".equals(field)) {
				query.add(query.getCriterion("supervisor.userId", data, op));
			} else if ("decoration.supervisor.name".equals(field)) {
				query.add(query.getCriterion("supervisor.currentName", data, op));
			} else if ("decoration.quoter.userId".equals(field)) {
				query.add(query.getCriterion("quoter.userId", data, op));
			} else if ("decoration.quoter.name".equals(field)) {
				query.add(query.getCriterion("quoter.currentName", data, op));
			} else if ("decoration.escorter.userId".equals(field)) {
				query.add(query.getCriterion("escorter.userId", data, op));
			} else if ("decoration.escorter.name".equals(field)) {
				query.add(query.getCriterion("escorter.currentName", data, op));
			} else if ("decoration.materialer.userId".equals(field)) {
				query.add(query.getCriterion("materialer.userId", data, op));
			} else if ("decoration.materialer.name".equals(field)) {
				query.add(query.getCriterion("materialer.currentName", data, op));
			} else if ("decoration.village.name".equals(field)) {
				query.add(query.getCriterion("village.name", data, op));
			} else if ("decoration.company".equals(field)) {
				query.add(query.getCriterion(String.format("%scompany", prefix), CompanyServiceImpl.decode(filter.getData()), op));
			} else if ("decoration.salesman.department.name".equals(field)) {
				query.add(query.getCriterion("salesDept.name", data, op));
			} else if ("decoration.designer.department.name".equals(field)) {
				query.add(query.getCriterion("designDept.name", data, op));
			} else if ("decoration.designer.region.no".equals(field)) {
				query.add(query.getCriterion("designerRegion.no", data, op));
			} else if ("decoration.salesman.region.no".equals(field)) {
				query.add(query.getCriterion("salesmanRegion.no", data, op));
			} else if ("decoration.orderType".equals(field)) {
				query.add(query.getCriterion(String.format("%stypeness", prefix), Short.valueOf(data), op));
			} else if ("decoration.busitype.no".equals(field)) {
				query.add(query.getCriterion("busitype.no", Integer.valueOf(data), op));
			} else if ("decoration.houseArea".equals(field)) {
				int dataF = Integer.parseInt(data);
				query.add(query.getCriterion("house.buildArea", Arith.mul(dataF, 1000000), op));
			} else if ("decoration.designStatus".equals(field)) {
				query.add(query.getCriterion(String.format("%sdesignStatus", prefix), Short.valueOf(data), op));
			} else if ("decoration.projectStatus".equals(field)) {
				query.add(query.getCriterion(String.format("%sprojectStatus", prefix), Long.valueOf(data), op));
			} else if ("decoration.sourceStatus".equals(field)) {
				query.add(query.getCriterion(String.format("%ssourceStatus", prefix), Short.valueOf(data), op));
			} else if ("decoration.repairStatus".equals(field)) {
				query.add(query.getCriterion(String.format("%srepairStatus", prefix), Short.valueOf(data), op));
			} else if ("decoration.balanceStatus".equals(field)) {
				query.add(query.getCriterion(String.format("%sbalanceStatus", prefix), Short.valueOf(data), op));
			} else if ("decoration.createTime.range".equals(field)) {
				query.timeranges(String.format("%screateTime", prefix), String.format("%screateTime", prefix), data);
			} else if ("decoration.issueTime.range".equals(field)) {
				query.timeranges(String.format("%saddition.issueTime", prefix), String.format("%sissueTime", prefix), data);
			} else if ("decoration.meetTime.range".equals(field)) {
				query.timeranges(String.format("%saddition.meetTime", prefix), String.format("%smeetTime", prefix), data);
			} else if ("decoration.measureTime.range".equals(field)) {
				query.timeranges(String.format("%smeasureTime", prefix), String.format("%smeasureTime", prefix), data);
			} else if ("decoration.belongTime.range".equals(field)) {
				query.timeranges(String.format("%saddition.belongTime", prefix), String.format("%sbelongTime", prefix), data);
			} else if ("decoration.depositTime.range".equals(field)) {
				query.timeranges(String.format("%sdepositTime", prefix), String.format("%sdepositTime", prefix), data);
			} else if ("decoration.precontractTime.range".equals(field)) {
				query.timeranges(String.format("%sprecontractTime", prefix), String.format("%sprecontractTime", prefix), data);
			} else if ("decoration.signTime.range".equals(field)) {
				query.timeranges(String.format("%scontractTime", prefix), String.format("%scontractTime", prefix), data);
			} else if ("decoration.signTime.max".equals(field)) {
				// 签约时间不晚于指定时间才显示, 未签约(contractTime空)视为通过 —— 签约单隐藏(装修单-通用-设计/业务)
				query.add(Restrictions.or(Restrictions.isNull(String.format("%scontractTime", prefix)), Restrictions.le(String.format("%scontractTime", prefix), DateUtil.getDateToTimestamp(DateUtil.parseDate(data, "yyyy-MM-dd HH:mm:ss")))));
			} else if ("decoration.recontractTime.range".equals(field)) {
				query.timeranges(String.format("%srecontractTime", prefix), String.format("%srecontractTime", prefix), data);
			} else if ("decoration.accountTime.range".equals(field)) {
				query.timeranges(String.format("%saccountTime", prefix), String.format("%saccountTime", prefix), data);
			} else if ("decoration.designTime.range".equals(field)) {
				query.timeranges(String.format("%ssdesignTime", prefix), String.format("%sedesignTime", prefix), data);
			} else if ("decoration.sdesignTime.range".equals(field)) {
				query.timeranges(String.format("%ssdesignTime", prefix), String.format("%ssdesignTime", prefix), data);
			} else if ("decoration.edesignTime.range".equals(field)) {
				query.timeranges(String.format("%sedesignTime", prefix), String.format("%sedesignTime", prefix), data);
			} else if ("decoration.balanceTime.range".equals(field)) {
				query.timeranges(String.format("%sbalanceTime", prefix), String.format("%sbalanceTime", prefix), data);
			} else if ("decoration.terminalTime.range".equals(field)) {
				query.timeranges(String.format("%sterminalTime", prefix), String.format("%sterminalTime", prefix), data);
			}
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<DecorationPO> queryDecorationForLottery(int company, Timestamp start, Timestamp end) {

		// 补发遍历源: 已签约单(contractTime在活动截止前) + 未签约但窗口内有主材收款的单 + 预签单(precontractTime在活动截止前, 2026-12-01 预签适配)
		// (未签约单被contractTime条件排除会漏"预存每满"应得, 2610310484实证: 未签约期收款30000, 批量补发跳过致漏发;
		// 纯预签无收款单两分支都不命中会漏"预签签约赠", 预签适配后预签单应得含签约赠1张)
		StringBuffer sql = new StringBuffer("SELECT DISTINCT d.* FROM decoration.decoration d WHERE d.company = :company AND d.status NOT IN (4, 6) AND (").append("(d.contractTime IS NOT NULL AND d.contractTime <= :end) ").append("OR (d.precontractTime IS NOT NULL AND d.precontractTime <= :end) ").append("OR EXISTS (SELECT 1 FROM payment.payment p WHERE p.orderId = d.orderId AND p.paymentType = 2 AND p.status IN (1, 2) ").append("AND p.createTime >= COALESCE(:start, '1970-01-01') AND p.createTime <= :end)) ").append("ORDER BY d.contractTime");

		return session().createSQLQuery(sql.toString()).addEntity(DecorationPO.class).setInteger("company", company).setTimestamp("start", start).setTimestamp("end", end).list();
	}
}

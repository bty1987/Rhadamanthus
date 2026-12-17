/**
 * @File Name		: AprovalDecorationHouseServiceImpl.java
 * @Package   	: com.fanglin.approval.service.impl
 * @Version		: 1.0
 * @Date			: 2015-11-13
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.approval.service.impl;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.approval.dao.ApprovalDao;
import com.fanglin.approval.dao.ApprovalDecorationHouseDao;
import com.fanglin.approval.po.ApprovalDecorationHousePO;
import com.fanglin.approval.po.ApprovalPO;
import com.fanglin.approval.service.ApprovalDecorationHouseService;
import com.fanglin.approval.vo.ApprovalDecorationHouseVO;
import com.fanglin.approval.vo.ApprovalVO;
import com.fanglin.communion.dao.HouseDao;
import com.fanglin.sales.dao.SalesDao;
import com.fanglin.communion.po.HousePO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.decoration.dao.DecorationDao;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.information.po.MessagePO;
import com.fanglin.information.service.MessageService;
import com.fanglin.personel.dao.UserDao;
import com.fanglin.personel.po.UserPO;
import com.fanglin.utils.BeanUtil;

@Service("approvalDecorationHouseService")
@Transactional(readOnly = true)
public class ApprovalDecorationHouseServiceImpl implements ApprovalDecorationHouseService {

	@Autowired
	private ApprovalDao approvalDao;

	@Autowired
	private ApprovalDecorationHouseDao approvalDecorationHouseDao;

	@Autowired
	private DecorationDao decorationDao;

	@Autowired
	private HouseDao houseDao;

	@Autowired
	private SalesDao salesDao;

	@Autowired
	private MessageService messageService;

	@Autowired
	private UserDao userDao;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int submitApprovalDecorationHouse(ApprovalVO approvalVO, ApprovalDecorationHouseVO aprovalDecorationHouseVO, String userId, int company) throws FLException {

		String orderId = aprovalDecorationHouseVO.getOrderId();
		long oldHouseId = aprovalDecorationHouseVO.getShid();
		long newHouseId = aprovalDecorationHouseVO.getThid();

		List<Short> status = Arrays.asList(ApprovalPO.APPROVAL_STATUS_INIT_INT, ApprovalPO.APPROVAL_STATUS_APPROVE_INT, ApprovalPO.APPROVAL_STATUS_CONFIRM_INT, ApprovalPO.APPROVAL_STATUS_CONFIRMED_INT, ApprovalPO.APPROVAL_STATUS_REJECT_INT);

		ApprovalPO approvalPO = approvalDao.queryApprovalByChange(status, ApprovalPO.APPROVAL_TYPE_VILLAGE_INT, aprovalDecorationHouseVO.getOrderId());

		if (approvalPO != null) {
			throw new FLException(240004, "正在审批中,不能提交新审批");
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(orderId);

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		HousePO oldhousePO = houseDao.get(oldHouseId);
		HousePO newhousePO = houseDao.get(newHouseId);

		if (oldhousePO == null && newhousePO == null) {
			throw new FLException(320005, "房源不存在");
		}

		DecorationPO decorationPOs = decorationDao.queryDecorationByHid(newHouseId, Arrays.asList(company));

		if (decorationPOs != null) {
			throw new FLException(320004, "房源已存在");// 130019 房产已存在
		}

		UserPO receiver = userDao.queryUserByUserId(approvalVO.getReceiver().getUserId());
		UserPO sender = userDao.queryUserByUserId(userId);

		String content = String.format("装修单号:%s,楼盘:%s,修改为楼盘:%s", orderId, oldhousePO.getVillage().getName(), newhousePO.getVillage().getName());

		approvalPO = new ApprovalPO().init(sender, receiver, orderId, orderId, ApprovalPO.APPROVAL_TYPE_VILLAGE_INT, content, approvalVO.getComment(), company);

		approvalDao.save(approvalPO);

		ApprovalDecorationHousePO aprovalDecorationHousePO = new ApprovalDecorationHousePO();
		BeanUtil.copyProperties(aprovalDecorationHouseVO, aprovalDecorationHousePO);

		aprovalDecorationHousePO.setAid(approvalPO.getAid());

		approvalDecorationHouseDao.save(aprovalDecorationHousePO);

		messageService.sendMessage(approvalPO.getReceiver().getUserId(), approvalPO.getSender().getUserId(), approvalPO.getContents(), MessagePO.TYPE_SEND_APPROVAL_INT, company);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int approvalDecorationHouse(ApprovalPO approvalPO) throws FLException {

		ApprovalDecorationHousePO aprovalDecorationHousePO = approvalDecorationHouseDao.queryApprovalDecorationHouseByAId(approvalPO.getAid());

		if (aprovalDecorationHousePO == null) {
			throw new FLException(240003, "审批信息不完整");
		}

		DecorationPO decorationPO = decorationDao.queryDecorationByOrderId(aprovalDecorationHousePO.getOrderId());

		if (decorationPO == null) {
			throw new FLException(140013, "装修单不存在");
		}

		long newHouseId = aprovalDecorationHousePO.getThid();

		HousePO newhousePO = houseDao.get(newHouseId);

		if (newhousePO == null) {
			throw new FLException(320005, "房源不存在");
		}

		DecorationPO decorationPOs = decorationDao.queryDecorationByHid(newHouseId, Arrays.asList(approvalPO.getCompany()));

		if (decorationPOs != null) {
			throw new FLException(320004, "房源已存在");// 130019 房产已存在
		}

		decorationPO.setHouse(newhousePO);

		decorationDao.update(decorationPO);

		// 换房审批通过: 同步该订单销售单的楼盘快照(装修单换房后sales与decoration口径一致)
		salesDao.updateSalesHouseForOrderId(aprovalDecorationHousePO.getOrderId(), newhousePO);

		return 0;
	}

}

package com.fanglin.personel.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.SensitiveDataHelper;
import com.fanglin.core.vo.Filter;
import com.fanglin.personel.dao.RecruitmentDao;
import com.fanglin.personel.dao.RecruitmentEducationDao;
import com.fanglin.personel.dao.RecruitmentOperationDao;
import com.fanglin.personel.po.RecruitmentEducationPO;
import com.fanglin.personel.po.RecruitmentOperationPO;
import com.fanglin.personel.po.RecruitmentPO;
import com.fanglin.personel.service.RecruitmentService;
import com.fanglin.personel.vo.RecruitmentEducationVO;
import com.fanglin.personel.vo.RecruitmentOperationVO;
import com.fanglin.personel.vo.RecruitmentVO;
import com.fanglin.utils.BeanUtil;
import com.fanglin.utils.DateUtil;
import com.fanglin.utils.Paging;

@Service("RecruitmentService")
@Transactional(readOnly = true)
public class RecruitmentServiceImpl implements RecruitmentService {

	@Autowired
	private RecruitmentDao recruitmentDao;

	@Autowired
	private RecruitmentEducationDao recruitmentEducationDao;

	@Autowired
	private RecruitmentOperationDao recruitmentOperationDao;

	@Override
	public void pageRecruitment(Paging paging, List<Filter> filters) {

		List<RecruitmentPO> RecruitmentPOs = recruitmentDao.pageRecruitment(paging, filters);
		List<RecruitmentVO> RecruitmentVOs = new ArrayList<RecruitmentVO>();
		for (RecruitmentPO recruitmentPO : RecruitmentPOs) {

			RecruitmentVO recruitmentVO = new RecruitmentVO();

			BeanUtil.copyPropertie(recruitmentPO, recruitmentVO);
			recruitmentVO.setIdentity(SensitiveDataHelper.decrypt(recruitmentVO.getIdentity()));
			recruitmentVO.setPhone(SensitiveDataHelper.decrypt(recruitmentVO.getPhone()));

			RecruitmentVOs.add(recruitmentVO);
		}

		paging.setData(RecruitmentVOs);

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void addRecruitment(RecruitmentVO recruitmentVO, List<RecruitmentEducationVO> recruitmentEducationVOs, List<RecruitmentOperationVO> recruitmentOperationVOs, String userId) throws FLException {

		RecruitmentPO recruitmentPO = new RecruitmentPO();

		// 状态/登记人/登记时间由服务端决定, 不采信客户端传值(状态流转只走 updateRecruitmentForStatus/entryRecruitment/cancelRecruitment)
		BeanUtil.copyPropertie(recruitmentVO, recruitmentPO, "rid", "status", "createTime", "createUser");
		recruitmentPO.setStatus(RecruitmentPO.STATUS_INIT_INT);
		recruitmentPO.setIdentity(SensitiveDataHelper.encrypt(recruitmentPO.getIdentity()));
		recruitmentPO.setPhone(SensitiveDataHelper.encrypt(recruitmentPO.getPhone()));
		recruitmentPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
		recruitmentPO.setCreateUser(userId);

		recruitmentDao.save(recruitmentPO);

		if (recruitmentEducationVOs != null && recruitmentEducationVOs.size() != 0) {
			for (RecruitmentEducationVO recruitmentEducationVO : recruitmentEducationVOs) {

				RecruitmentEducationPO recruitmentEducationPO = new RecruitmentEducationPO();

				BeanUtil.copyPropertie(recruitmentEducationVO, recruitmentEducationPO);
				recruitmentEducationPO.setRid(recruitmentPO.getRid());
				recruitmentEducationPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
				recruitmentEducationDao.save(recruitmentEducationPO);
			}
		}

		if (recruitmentOperationVOs != null && recruitmentOperationVOs.size() != 0) {
			for (RecruitmentOperationVO recruitmentOperationVO : recruitmentOperationVOs) {

				RecruitmentOperationPO recruitmentOperationPO = new RecruitmentOperationPO();

				BeanUtil.copyPropertie(recruitmentOperationVO, recruitmentOperationPO);
				recruitmentOperationPO.setRid(recruitmentPO.getRid());
				recruitmentOperationPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));
				recruitmentOperationDao.save(recruitmentOperationPO);
			}
		}

	}

	@Override
	public RecruitmentVO queryRecruitmentByRid(RecruitmentVO recruitmentVO) throws FLException {

		RecruitmentPO recruitmentPO = recruitmentDao.queryRecruitmentByRid(recruitmentVO.getRid());

		BeanUtil.copyProperties(recruitmentPO, recruitmentVO);
		recruitmentVO.setIdentity(SensitiveDataHelper.decrypt(recruitmentVO.getIdentity()));
		recruitmentVO.setPhone(SensitiveDataHelper.decrypt(recruitmentVO.getPhone()));

		return recruitmentVO;
	}

	@Override
	public RecruitmentVO checkRecruitment(RecruitmentVO recruitmentVO) throws FLException {

		RecruitmentPO recruitmentPO = recruitmentDao.checkRecruitment(recruitmentVO.getIdentity(), recruitmentVO.getPhone());

		if (recruitmentPO == null) {
			throw new FLException(190020, "招聘信息不存在");
		}

		BeanUtil.copyProperties(recruitmentPO, recruitmentVO);
		recruitmentVO.setIdentity(SensitiveDataHelper.decrypt(recruitmentVO.getIdentity()));
		recruitmentVO.setPhone(SensitiveDataHelper.decrypt(recruitmentVO.getPhone()));

		return recruitmentVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateRecruitment(RecruitmentVO recruitmentVO) throws FLException {

		RecruitmentPO recruitmentPO = recruitmentDao.get(recruitmentVO.getRid());

		if (recruitmentPO == null) {
			throw new FLException(190021, "招聘信息不存在");
		}

		// 终态(1入职/2作废/6淘汰)不可编辑, 与前端按钮显隐口径一致(仅活跃态 0/3/4/5 显示编辑/图片)
		if (!isActiveStatus(recruitmentPO.getStatus())) {
			throw new FLException(190022, "招聘信息状态不可操作");
		}

		// 状态/登记人/登记时间不随编辑修改: 状态流转只走 updateRecruitmentForStatus 白名单
		BeanUtil.copyPropertie(recruitmentVO, recruitmentPO, "rid", "status", "createTime", "createUser");
		recruitmentPO.setIdentity(SensitiveDataHelper.encrypt(recruitmentPO.getIdentity()));
		recruitmentPO.setPhone(SensitiveDataHelper.encrypt(recruitmentPO.getPhone()));

		recruitmentDao.update(recruitmentPO);

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateRecruitmentForStatus(RecruitmentVO recruitmentVO, RecruitmentOperationVO recruitmentOperationVO) throws FLException {

		RecruitmentPO recruitmentPO = recruitmentDao.get(recruitmentVO.getRid());

		if (recruitmentPO == null) {
			throw new FLException(190021, "招聘信息不存在");
		}

		short from = recruitmentPO.getStatus();
		short to = recruitmentVO.getStatus() == null ? from : recruitmentVO.getStatus();

		// 流转白名单(终态1入职/2作废/6淘汰不可再流转): 0初始→{3,4,5,1,2,6} / 3待面试→{4,5,1,2,6} / 4待复试→{5,1,2,6} / 5待入职→{1,2,6}
		boolean allowed = from == RecruitmentPO.STATUS_INIT_INT && (to == RecruitmentPO.STATUS_INTERVIEW_INT || to == RecruitmentPO.STATUS_RETAKE_INT || to == RecruitmentPO.STATUS_OFFER_INT || to == RecruitmentPO.STATUS_ENTRY_INT || to == RecruitmentPO.STATUS_CANCEL_INT || to == RecruitmentPO.STATUS_ELIMINATED_INT)
				|| from == RecruitmentPO.STATUS_INTERVIEW_INT && (to == RecruitmentPO.STATUS_RETAKE_INT || to == RecruitmentPO.STATUS_OFFER_INT || to == RecruitmentPO.STATUS_ENTRY_INT || to == RecruitmentPO.STATUS_CANCEL_INT || to == RecruitmentPO.STATUS_ELIMINATED_INT)
				|| from == RecruitmentPO.STATUS_RETAKE_INT && (to == RecruitmentPO.STATUS_OFFER_INT || to == RecruitmentPO.STATUS_ENTRY_INT || to == RecruitmentPO.STATUS_CANCEL_INT || to == RecruitmentPO.STATUS_ELIMINATED_INT)
				|| from == RecruitmentPO.STATUS_OFFER_INT && (to == RecruitmentPO.STATUS_ENTRY_INT || to == RecruitmentPO.STATUS_CANCEL_INT || to == RecruitmentPO.STATUS_ELIMINATED_INT);

		if (!allowed) {
			throw new FLException(190022, "招聘信息状态不可操作");
		}

		String reason = recruitmentOperationVO == null || recruitmentOperationVO.getComment() == null ? "" : recruitmentOperationVO.getComment().trim();

		// 淘汰必须填写原因
		if (to == RecruitmentPO.STATUS_ELIMINATED_INT && reason.isEmpty()) {
			throw new FLException(190042, "淘汰原因不能为空");
		}

		recruitmentPO.setStatus(to);

		// 流转备注与状态变更同一事务落库(recruitmentoperation.type=2), 流转被拒时不留孤立备注
		if (!reason.isEmpty()) {

			RecruitmentOperationPO recruitmentOperationPO = new RecruitmentOperationPO();

			recruitmentOperationPO.setRid(recruitmentPO.getRid());
			recruitmentOperationPO.setType(RecruitmentOperationPO.TYPE_FLOW_INT);
			recruitmentOperationPO.setComment(reason);
			recruitmentOperationPO.setCreateTime(DateUtil.getDateToTimestamp(new Date()));

			recruitmentOperationDao.save(recruitmentOperationPO);
		}

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int entryRecruitment(RecruitmentVO recruitmentVO) throws FLException {

		RecruitmentPO recruitmentPO = recruitmentDao.get(recruitmentVO.getRid());

		if (recruitmentPO == null) {
			throw new FLException(190021, "招聘信息不存在");
		}

		short status = recruitmentPO.getStatus();

		// 入职允许从任意活跃态直达(0初始/3待面试/4待复试/5待入职), 终态(1入职/2作废/6淘汰)拒绝
		if (status != RecruitmentPO.STATUS_INIT_INT && status != RecruitmentPO.STATUS_INTERVIEW_INT && status != RecruitmentPO.STATUS_RETAKE_INT && status != RecruitmentPO.STATUS_OFFER_INT) {
			throw new FLException(190022, "招聘信息状态不可操作");
		}

		recruitmentPO.setStatus(RecruitmentPO.STATUS_ENTRY_INT);

		return 0;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int cancelRecruitment(RecruitmentVO recruitmentVO) throws FLException {

		RecruitmentPO recruitmentPO = recruitmentDao.get(recruitmentVO.getRid());

		if (recruitmentPO == null) {
			throw new FLException(190021, "招聘信息不存在");
		}

		if (recruitmentPO.getStatus() != RecruitmentPO.STATUS_INIT_INT) {
			throw new FLException(190022, "招聘信息状态不可操作");
		}

		recruitmentPO.setStatus(RecruitmentPO.STATUS_CANCEL_INT);

		return 0;
	}

	// 活跃态(0初始/3待面试/4待复试/5待入职)可编辑/流转/入职; 终态(1入职/2作废/6淘汰)不可操作
	private static boolean isActiveStatus(short status) {

		return status == RecruitmentPO.STATUS_INIT_INT || status == RecruitmentPO.STATUS_INTERVIEW_INT || status == RecruitmentPO.STATUS_RETAKE_INT || status == RecruitmentPO.STATUS_OFFER_INT;
	}
}

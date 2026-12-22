package com.fanglin.personel.service;

import java.util.List;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.personel.vo.RecruitmentEducationVO;
import com.fanglin.personel.vo.RecruitmentOperationVO;
import com.fanglin.personel.vo.RecruitmentVO;
import com.fanglin.utils.Paging;

public interface RecruitmentService {

	public void pageRecruitment(Paging paging, List<Filter> filters);

	public void addRecruitment(RecruitmentVO recruitmentVO, List<RecruitmentEducationVO> recruitmentEducationVOs, List<RecruitmentOperationVO> recruitmentOperationVOs, String userId) throws FLException;

	public RecruitmentVO queryRecruitmentByRid(RecruitmentVO recruitmentVO) throws FLException;

	public RecruitmentVO checkRecruitment(RecruitmentVO recruitmentVO) throws FLException;

	public void updateRecruitment(RecruitmentVO recruitmentVO) throws FLException;

	public void updateRecruitmentForStatus(RecruitmentVO recruitmentVO, RecruitmentOperationVO recruitmentOperationVO) throws FLException;

	public int entryRecruitment(RecruitmentVO recruitmentVO) throws FLException;

	public int cancelRecruitment(RecruitmentVO recruitmentVO) throws FLException;

}

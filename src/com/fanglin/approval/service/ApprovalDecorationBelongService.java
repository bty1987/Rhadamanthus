/**
 * @File Name		: ApprovalDecorationBelongService.java
 * @Package   	: com.fanglin.approval.service
 * @Version		: 1.0
 * @Date			: 2015-11-13
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.approval.service;

import java.util.List;

import com.fanglin.approval.po.ApprovalBelongTranItemPO;
import com.fanglin.approval.po.ApprovalPO;
import com.fanglin.approval.vo.ApprovalDecorationBelongItemVO;
import com.fanglin.approval.vo.ApprovalDecorationBelongVO;
import com.fanglin.approval.vo.ApprovalVO;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.personel.po.UserPO;

public interface ApprovalDecorationBelongService {

	public int submitApprovalForDecorationBelong(ApprovalVO approvalVO, ApprovalDecorationBelongVO approvalDecorationBelongVO, List<ApprovalDecorationBelongItemVO> approvalDecorationBelongItemVOs, String userId, int company, String code, String forms) throws FLException;

	/**
	 * 查询归属变更审批的变更前后归属
	 *
	 * 待审批时变更前取装修单当前有效归属; 已处理时归属可能已再次变化, 取提交时写入审批说明的姓名和比例(无部门/分区/默认人)
	 */
	public ApprovalDecorationBelongVO queryApprovalDecorationBelongByAId(long aId) throws FLException;

	public int approveForDecorationBelong(ApprovalPO approvalPO) throws FLException;

	public int confirmForDecorationBelong(ApprovalPO approvalPO) throws FLException;

	public int tranApprovalForDecorationBelong(String orderId, Short type, String userId, int company, String code, String forms) throws FLException;

	public int tranApprovalForDecorationBelong(String orderId, Short type, String userId, int company, String code, String forms, short mergeFlag) throws FLException;

	public int tranDecorationBelongForQuit(String orderId, Short belongType, int quitUid, List<ApprovalBelongTranItemPO> itemPOs, UserPO operater) throws FLException;

}

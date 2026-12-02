/**
 * @File Name		: DecorationPaymentService
 * @Package   	: com.fanglin.service.decoration;
 * @Version		: 1.0
 * @Date			: 2014-9-27
 * @Copyright	: Copyright Creators 2014
 * @Author		: bty1987
 * @Email			: 
 * @Describing	: 
 */

package com.fanglin.payment.service;

import java.sql.Timestamp;
import java.util.List;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.vo.Filter;
import com.fanglin.decoration.po.DecorationPO;
import com.fanglin.payment.po.DecorationPaymentPO;
import com.fanglin.payment.vo.DecorationPaymentVO;
import com.fanglin.payment.vo.DecorationReceiptVO;
import com.fanglin.utils.Paging;

public interface DecorationPaymentService {

	public void pageDecorationPayment(Paging paging, List<Filter> filters, DecorationPaymentVO decorationPaymentVO, Integer company) throws FLException;

	public List<DecorationPaymentVO> queryDecorationPaymentByOrderId(DecorationPaymentVO decorationPaymentVO, List<Filter> filters, Integer company) throws FLException;

	public List<DecorationPaymentVO> queryDecorationPaymentForContractByOrderId(DecorationPaymentVO decorationPaymentVO);

	public List<DecorationPaymentVO> queryDecorationPaymentForNotInitByDrId(DecorationReceiptVO decorationReceiptVO);

	public DecorationPaymentVO queryDecorationPaymentByDpid(DecorationPaymentVO decorationPaymentVO);

	public void sendDecorationPayment(DecorationPaymentVO decorationPayment) throws FLException;

	public void pushDecorationPayment(DecorationPaymentVO decorationPayment) throws FLException;

	public void checkDecorationPayment(DecorationPaymentVO decorationPaymentVO) throws FLException;

	public int addDecorationPayment(DecorationPaymentVO decorationPaymentVO, String userId) throws FLException;

	public int makeDecorationPayment(DecorationPO decorationPO, long money, long cost, long psid, String createUserId) throws FLException;

	public int changeDecorationPaymentForTime(DecorationPaymentVO decorationPaymentVO, Timestamp dateTime, String userId) throws FLException;

	public int collectDecorationPayment(DecorationPaymentVO decorationPaymentVO, List<Long> ptids, String userId, Integer company) throws FLException;

	public int settleDecorationPayment(DecorationPaymentVO decorationPaymentVO, String userId, Integer company) throws FLException;

	public int refundDecorationPayment(DecorationPaymentVO decorationPaymentVO, String userId, Integer company) throws FLException;

	public int withdrawDecorationPayment(DecorationPaymentVO decorationPaymentVO, String userId, Integer company) throws FLException;

	public int refundDecorationPaymentForDesign(DecorationPaymentVO decorationPayment, String userId, int company) throws FLException;

	public int confirmDecorationPayment(List<Long> paymentIds, String userId) throws FLException;

	public int affirmDecorationPayment(DecorationPaymentVO decorationPaymentVO, String securityCode, String verifyCode, String phoneCode, String company) throws FLException;

	public int updateDecorationPayment(DecorationPaymentVO decorationPaymentVO) throws FLException;

	public int deleteDecorationPayment(DecorationPaymentVO decorationPaymentVO, String userId) throws FLException;

	// 装修款事件入队(information.messagequeuing), 供款项被其他模块直接删除等场景复用; 须在款项行删除前调用
	public void queueDecorationPaymentEvent(DecorationPaymentPO decorationPaymentPO, String operation, String event, String userId);

}

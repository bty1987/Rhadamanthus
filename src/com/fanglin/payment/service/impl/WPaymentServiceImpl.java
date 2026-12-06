/**
 * @File Name		: WPaymentServiceImpl.java
 * @Package   	: com.fanglin.payment.service
 * @Version		: 1.0
 * @Date			: 2016-6-7
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.payment.service.impl;

import java.security.MessageDigest;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.common.bean.WPayment;
import com.fanglin.payment.dao.PaymentGovernDao;
import com.fanglin.payment.po.PaymentGovernPO;
import com.fanglin.payment.service.WPaymentService;
import com.fanglin.system.dao.IsvConfigDao;
import com.fanglin.system.po.IsvConfigPO;
import com.fanglin.utils.FormatUtil;
import com.fanglin.utils.HttpHelper;
import com.fanglin.utils.SystemConfig;
import com.fanglin.utils.UUIDUtil;
import com.fanglin.wechat.utils.WXApi;
import com.fanglin.utils.XmlUtil;

@Service("wPaymentService")
@Transactional(readOnly = true)
public class WPaymentServiceImpl implements WPaymentService {

	@Autowired
	private PaymentGovernDao paymentGovernDao;

	@Autowired
	private IsvConfigDao isvConfigDao;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public WPayment makeWPayment(WPayment wPayment, String ip) throws FLException {

		String orderId = wPayment.getOrderId();
		float money = wPayment.getMoney();

		int company = FormatUtil.decodeCompany(wPayment.getCompany());

		IsvConfigPO appid = isvConfigDao.queryIsvConfig("appid", (short) (WPayment.TYPE_PUBLIC_STR.equals(wPayment.getType()) ? 0 : 1), company);
		IsvConfigPO mchid = isvConfigDao.queryIsvConfig("mchid");
		IsvConfigPO key = isvConfigDao.queryIsvConfig("key");

		String content = String.format("订单:%s 金额:%f", orderId, money);

		wPayment = WPayment.createWPayment(appid.getValue(), mchid.getValue(), wPayment.getOpenid(), orderId, wPayment.getAttach(), wPayment.getMoney(), content, wPayment.getWay(), ip);

		String signTemp = String.format("appid=%s&attach=%s&body=%s&device_info=%s&mch_id=%s&nonce_str=%s&notify_url=%s&openid=%s&out_trade_no=%s&spbill_create_ip=%s&total_fee=%s&trade_type=%s&key=%s", wPayment.getAppid(), wPayment.getAttach(), wPayment.getBody(), wPayment.getDevice_info(), mchid.getValue(), wPayment.getNonce_str(), wPayment.getNotify_url(), wPayment.getOpenid(), wPayment.getOut_trade_no(), wPayment.getSpbill_create_ip(), wPayment.getTotal_fee(), wPayment.getTrade_type(), key.getValue());

		String sign = getSign(signTemp, mchid.getValue(), key.getValue());

		wPayment.setSign(sign);

		StringBuffer xmlBuffer = HttpHelper.httpXml(String.format(WXApi.WXAPI_PAYMENT_UNIFIEDORDER_STR, SystemConfig.getString("mchApiHost")), "POST", XmlUtil.toXml(wPayment, WPayment.class).replace("__", "_"));

		System.out.println(xmlBuffer.toString());

		Map<String, String> result = XmlUtil.parseXml(xmlBuffer.toString());

		if ("SUCCESS".equals(result.get("return_code")) && "SUCCESS".equals(result.get("result_code"))) {
			wPayment.setPrepay_id(result.get("prepay_id"));

			getConfig(wPayment, appid.getValue(), key.getValue());

			wPayment.clear();

			paymentGovernDao.save(new PaymentGovernPO(wPayment.getOpenid(), wPayment.getOut_trade_no(), PaymentGovernPO.TYPE_UNIFIEDORDER_INT, PaymentGovernPO.STATUS_INIT_INT));
		}

		return wPayment;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public WPayment payWPayment(WPayment wPayment, String ip) throws FLException {

		float money = wPayment.getMoney();

		int company = FormatUtil.decodeCompany(wPayment.getCompany());

		IsvConfigPO appid = isvConfigDao.queryIsvConfig("appid", (short) (WPayment.TYPE_PUBLIC_STR.equals(wPayment.getType()) ? 0 : 1), company);
		IsvConfigPO mchid = isvConfigDao.queryIsvConfig("mchid");
		IsvConfigPO key = isvConfigDao.queryIsvConfig("key");

		wPayment = WPayment.createWPaymentForPay(appid.getValue(), mchid.getValue(), wPayment.getOpenid(), wPayment.getUsername(), money, wPayment.getDesc(), ip);

		String signTemp = String.format("amount=%s&check_name=%s&desc=%s&mch_appid=%s&mchid=%s&nonce_str=%s&openid=%s&partner_trade_no=%s&re_user_name=%s&spbill_create_ip=%s&key=%s", wPayment.getAmount(), wPayment.getCheck_name(), wPayment.getDesc(), wPayment.getMch_appid(), wPayment.getMchid(), wPayment.getNonce_str(), wPayment.getOpenid(), wPayment.getPartner_trade_no(), wPayment.getRe_user_name(), wPayment.getSpbill_create_ip(), key.getValue());

		String sign = getSign(signTemp, mchid.getValue(), key.getValue());

		wPayment.setSign(sign);

		String certfile = String.format("%s%s", WPaymentServiceImpl.class.getResource("/").getPath(), "cartfile.p12");

		StringBuffer xmlBuffer = HttpHelper.httpsXml(String.format(WXApi.WXAPI_PAYMENT_TRANSFERS_STR, SystemConfig.getString("mchApiHost")), "POST", XmlUtil.toXml(wPayment, WPayment.class).replace("__", "_"), "PKCS12", certfile, mchid.getValue());

		System.out.println(xmlBuffer.toString());

		Map<String, String> result = XmlUtil.parseXml(xmlBuffer.toString());

		if ("SUCCESS".equals(result.get("return_code")) && "SUCCESS".equals(result.get("result_code"))) {
			paymentGovernDao.save(new PaymentGovernPO(wPayment.getOpenid(), wPayment.getPartner_trade_no(), PaymentGovernPO.TYPE_UNIFIEDORDER_INT, PaymentGovernPO.STATUS_FINISH_INT));
		}

		return wPayment;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int finishWPayment(WPayment wPayment) throws FLException {

		String openid = wPayment.getOpenid();
		String tradeno = wPayment.getOut_trade_no();

		PaymentGovernPO paymentGovernPO = paymentGovernDao.queryPaymentGovernByOpenidATradeno(openid, tradeno);

		if (paymentGovernPO == null) {
			throw new FLException(910110, "款项信息不存在");
		}

		paymentGovernPO.setStatus(PaymentGovernPO.STATUS_FINISH_INT);
		paymentGovernDao.update(paymentGovernPO);

		return 0;
	}

	private String getConfig(WPayment wPayment, String appid, String key) throws FLException {

		long timeStamp = System.currentTimeMillis() / 1000;
		String nonceStr = UUIDUtil.getUuid();
		String packages = String.format("prepay_id=%s", wPayment.getPrepay_id());
		String signType = "MD5";
		String paySign = null;

		String signTemp = String.format("appId=%s&nonceStr=%s&package=%s&signType=%s&timeStamp=%s&key=%s", appid, nonceStr, packages, signType, timeStamp, key);

		System.out.println(signTemp);

		MessageDigest md5 = null;

		try {
			md5 = MessageDigest.getInstance("MD5");

			md5.reset();
			md5.update(signTemp.getBytes("UTF-8"));

			paySign = byteToStr(md5.digest()).toUpperCase();

			wPayment.setTimeStamp(timeStamp);
			wPayment.setSign(paySign);
			wPayment.setNonce_str(nonceStr);
		} catch (Exception e) {
			throw new FLException(910000, "系统处理问题");
		}

		return paySign;
	}

	public static String getSign(String signTemp, String mchid, String key) throws FLException {

		System.out.println(signTemp);

		String sign = null;
		MessageDigest md5 = null;

		try {
			md5 = MessageDigest.getInstance("MD5");

			md5.reset();
			md5.update(signTemp.getBytes("UTF-8"));

			sign = byteToStr(md5.digest()).toUpperCase();
		} catch (Exception e) {
			e.printStackTrace();
			throw new FLException(910000, "系统处理问题");
		}

		return sign;
	}

	/**
	 * 将字节数组转换为十六进制字符串
	 * 
	 * @param byteArray
	 * @return
	 */
	public static String byteToStr(byte[] byteArray) {
		String strDigest = "";
		for (int i = 0; i < byteArray.length; i++) {
			strDigest += byteToHexStr(byteArray[i]);
		}
		return strDigest;
	}

	/**
	 * 将字节转换为十六进制字符串
	 * 
	 * @param btyes
	 * @return
	 */
	public static String byteToHexStr(byte bytes) {
		char[] Digit = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };
		char[] tempArr = new char[2];
		tempArr[0] = Digit[(bytes >>> 4) & 0X0F];
		tempArr[1] = Digit[bytes & 0X0F];
		String s = new String(tempArr);
		return s;
	}

}

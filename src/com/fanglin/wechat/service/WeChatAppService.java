/**
 * @File Name		: WeChatAppService.java
 * @Package   	: com.fanglin.wechat.service
 * @Version		: 1.0
 * @Date			: 2017-5-14
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 微信小程序服务接口
 */

package com.fanglin.wechat.service;

import com.fanglin.core.interceptor.FLException;
import com.fanglin.wechat.vo.WeChatGroupInfoVO;
import com.fanglin.wechat.vo.WeChatPhoneInfoVO;
import com.fanglin.wechat.vo.WeChatUserInfoVO;

/**
 * 微信小程序服务 用于处理微信小程序相关功能（登录、解密用户信息、获取手机号等）
 */
public interface WeChatAppService {

	/**
	 * 创建小程序 Session
	 * 
	 * @param code 微信登录 code
	 * @param company 公司标识
	 * @return 微信用户信息（包含 openId 和 unionId）
	 * @throws FLException 业务异常
	 */
	public WeChatUserInfoVO makeSession(String code, String company) throws FLException;

	/**
	 * 获取用户信息（需要重新获取 session_key）
	 * 
	 * @param code 微信登录 code
	 * @param encryptedData 加密数据
	 * @param iv 加密向量
	 * @param company 公司标识
	 * @return 微信用户信息
	 * @throws FLException 业务异常
	 */
	public WeChatUserInfoVO queryUserInfo(String code, String encryptedData, String iv, String company) throws FLException;

	/**
	 * 获取用户信息（使用缓存的 session_key）
	 * 
	 * @param code 微信登录 code（用于查找 session）
	 * @param encryptedData 加密数据
	 * @param iv 加密向量
	 * @return 微信用户信息
	 * @throws FLException 业务异常
	 */
	public WeChatUserInfoVO queryUserInfo(String code, String encryptedData, String iv) throws FLException;

	/**
	 * 获取群组信息
	 * 
	 * @param code 微信登录 code（用于查找 session）
	 * @param encryptedData 加密数据
	 * @param iv 加密向量
	 * @return 群组信息
	 * @throws FLException 业务异常
	 */
	public WeChatGroupInfoVO queryGroupInfo(String code, String encryptedData, String iv) throws FLException;

	/**
	 * 获取手机号信息
	 * 
	 * @param code 微信登录 code
	 * @param encryptedData 加密数据
	 * @param iv 加密向量
	 * @param company 公司标识
	 * @return 手机号信息
	 * @throws FLException 业务异常
	 */
	public WeChatPhoneInfoVO queryPhoneInfo(String code, String company) throws FLException;

	/**
	 * 删除过期的 Session
	 * 
	 * @return 处理结果码
	 */
	public int deleteSession();

	/**
	 * 微信小程序一步免登(2026-12-04 requestAuthCode 平替):
	 * wx.login 一次性 code → makeSession 换 unionId → hades.puser 绑定换 userId → 在职校验 → 服务端签发 T1- 令牌
	 * 替代"queryPuser+requestAuthCode(静态secret)"两步链, 客户端不再持有任何换票密钥
	 *
	 * @param code      wx.login 一次性凭证
	 * @param company   公司标识(加密串)
	 * @param loginIp   客户端IP(审计)
	 * @param userAgent 客户端UA(审计)
	 * @return T1- 令牌原文
	 * @throws FLException 业务异常(910140=微信账号未绑定, 引导首页账号密码登录绑定)
	 */
	/**
	 * 保存小程序 openId/unionId 绑定(平台war合并别名端点 saveWXOpenUnion 的实现, 2026-12-05)
	 */
	public void saveWxOpenUnion(com.fanglin.wechat.po.WeChatOpenUnionPO wxOpenUnion) throws FLException;

	public String loginByCode(String code, String company, String loginIp, String userAgent) throws FLException;

	/**
	 * 生成小程序绑定码图片(2026-12-04 扫码绑定方案):
	 * 为当前登录用户签发一次性 bindToken(5分钟, 一次性) 并调微信 getwxacodeunlimit 生成小程序码,
	 * scene 携带 bindToken — 员工微信扫码 → bindByWeChatCodeToken 完成绑定并免登
	 *
	 * @param userId    已认证工号(登录态解析)
	 * @param companyId 公司ID
	 * @param ip        签发IP(审计)
	 * @return 小程序码图片的 base64(png)
	 */
	public String createBindTokenImage(String userId, int companyId, String ip) throws FLException;

	/**
	 * 扫码绑定+一步登录(2026-12-04):
	 * wx.login code → unionId; bindToken 校验(一次性/5分钟) → 取关联工号
	 * → 在职校验 → 写 hades.puser 绑定(一个工号只保留一个绑定) → 签发小程序 T1-
	 *
	 * @param code      wx.login 一次性凭证
	 * @param bindToken PC 端生成的一次性绑定令牌(scene 携带)
	 * @param company   公司标识(加密串)
	 * @param loginIp   客户端IP(审计)
	 * @param userAgent 客户端UA(审计)
	 * @return T1- 令牌原文
	 */
	public String loginByBindToken(String code, String bindToken, String company, String loginIp, String userAgent) throws FLException;

}

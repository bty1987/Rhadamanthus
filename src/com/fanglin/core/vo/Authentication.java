/**
 * @File Name	: AuthenticationUtil.java
 * @Package		：com.fanglin.utils
 * @Version		: 1.0
 * @Date		: 2014-7-9
 * @Copyright	: Copyright Creators 2014
 * @Author		: bty1987
 * @Email		: 
 * Describing	: cookie认证相关的操作的工具类
 */

package com.fanglin.core.vo;

import java.util.Date;
import java.util.Set;

public class Authentication {
	
	public static final short TIMEOUT_INT = 1;
	
	public static final short ROLLCALL_INT = 2;
	
	private static final int COOKIE_AUTHENTICATION_NUM = 7;
	
	private static final String COOKIE_AUTHENTICATION_USERID = "userId=";
	
	private static final String COOKIE_AUTHENTICATION_ROLEID = "roleId=";
	
	private static final String COOKIE_AUTHENTICATION_USERNAME = "userName=";
	
	private static final String COOKIE_AUTHENTICATION_UPDATETIME = "updateTime=";
	
	private static final String COOKIE_AUTHENTICATION_COMPANY = "company=";
	
	private static final String COOKIE_AUTHENTICATION_TIMEOUT = "timeout=";
	
	private static final String COOKIE_AUTHENTICATION_ROLLCALL = "rollcall=";
	
	private static final String COOKIE_AUTHENTICATION_SPLIT = ",";
	
	private String userId;
	
	private String userName;
	
	private Integer roleId;
	
	private Long updateTime;
	
	private Integer company;
	
	private short timout;
	
	private short rollcall;

	// T1- 令牌受限标记(authtoken.restricted, 仅 resolve 链路回填; 不参与老加密串内容, 灰度期老串恒为 false)
	private boolean restricted;

	// T1- 令牌短信待验标记(authtoken.restricted 位2, 仅 resolve 链路回填): 登录短信二验未完成, 仅放行发码/验码/退出
	private boolean smsPending;

	// 集成方完全放开标记(serviceapp.userScope='ALL', 仅 resolve 链路回填): AccessInterceptor 跳过
	// through=0 的 roleoperation 强校验与 operations 白名单——票权限=uid 本人全部能力, 改回 COMPANY 即恢复验证
	private boolean serviceAll;

	// 集成方服务令牌(authtoken.appId 非空, 仅 resolve 链路回填): 接口白名单 + 来源IP白名单, AccessInterceptor 校验
	private String serviceAppId;

	private Set<String> serviceOperations;

	private Set<String> serviceIps;

	
	public Authentication() {
		super();
	}

	public boolean isRestricted() {
		return restricted;
	}

	public void setRestricted(boolean restricted) {
		this.restricted = restricted;
	}

	public boolean isSmsPending() {
		return smsPending;
	}

	public void setSmsPending(boolean smsPending) {
		this.smsPending = smsPending;
	}

	public boolean isServiceAll() {
		return serviceAll;
	}

	public void setServiceAll(boolean serviceAll) {
		this.serviceAll = serviceAll;
	}

	public String getServiceAppId() {
		return serviceAppId;
	}

	public void setServiceAppId(String serviceAppId) {
		this.serviceAppId = serviceAppId;
	}

	public Set<String> getServiceOperations() {
		return serviceOperations;
	}

	public void setServiceOperations(Set<String> serviceOperations) {
		this.serviceOperations = serviceOperations;
	}

	public Set<String> getServiceIps() {
		return serviceIps;
	}

	public void setServiceIps(Set<String> serviceIps) {
		this.serviceIps = serviceIps;
	}

	public Authentication(String userId, String userName, Integer roleId, long updateTime, boolean isMobile, int company, short freedom) {
		super();
		this.userId = userId;
		this.userName = userName;
		this.roleId = roleId;
		this.updateTime = updateTime;
		this.company = company;
		
		this.timout = (short) ((freedom & TIMEOUT_INT) == TIMEOUT_INT ? 1 : 0);
		this.rollcall = (short) ((freedom & ROLLCALL_INT) == ROLLCALL_INT ? 1 : 0);
	}

	/**
	 * 构造函数
	 * @param cookieAuthenticationStr 非加密的cookie认证串
	 */
	public Authentication(String cookieAuthenticationStr){
		
		String[] authentication = cookieAuthenticationStr.split(COOKIE_AUTHENTICATION_SPLIT);
		
		cleanAuthentication();
		
		if(authentication.length == COOKIE_AUTHENTICATION_NUM){

			if(authentication[0].startsWith(COOKIE_AUTHENTICATION_USERID) && 
					authentication[1].startsWith(COOKIE_AUTHENTICATION_ROLEID) && 
					authentication[2].startsWith(COOKIE_AUTHENTICATION_USERNAME) && 
					authentication[3].startsWith(COOKIE_AUTHENTICATION_UPDATETIME) && 
					authentication[4].startsWith(COOKIE_AUTHENTICATION_COMPANY) && 
					authentication[5].startsWith(COOKIE_AUTHENTICATION_TIMEOUT) && 
					authentication[6].startsWith(COOKIE_AUTHENTICATION_ROLLCALL)
				){
				
				try{
					this.userId = authentication[0].substring(COOKIE_AUTHENTICATION_USERID.length());
					this.roleId = Integer.valueOf(authentication[1].substring(COOKIE_AUTHENTICATION_ROLEID.length()));
					this.userName = authentication[2].substring(COOKIE_AUTHENTICATION_USERNAME.length());
					this.updateTime = Long.parseLong(authentication[3].substring(COOKIE_AUTHENTICATION_UPDATETIME.length()));
					this.company = Integer.valueOf(authentication[4].substring(COOKIE_AUTHENTICATION_COMPANY.length()));
					this.timout = Short.valueOf(authentication[5].substring(COOKIE_AUTHENTICATION_TIMEOUT.length()));
					this.rollcall = Short.valueOf(authentication[6].substring(COOKIE_AUTHENTICATION_ROLLCALL.length()));
				}catch (Exception e){
					cleanAuthentication();
				}
			}
		}
	}
	
	/**
	 * 判断认证是否超时
	 * 
	 * @param overTimeMin 超时衡量的分钟数
	 * @return 超时返回true 否则返回false
	 */
	public boolean isOverTime(int overTimeMin){
		
		boolean result = false;
		long now = (new Date()).getTime();
		long _ = now - this.updateTime;
		
		if(_ > (overTimeMin * 60 * 1000)){
			result = true;
		}
		
		return result;
	}
	
	/**
	 * 返回当前的非加密认证串
	 * 
	 * @return 当前的非加密认证串
	 */
	public String getAuthenticationStr(){
		
		StringBuffer authentication = new StringBuffer();
		authentication.append(COOKIE_AUTHENTICATION_USERID);
		authentication.append(getUserId());
		authentication.append(COOKIE_AUTHENTICATION_SPLIT);
		authentication.append(COOKIE_AUTHENTICATION_ROLEID);
		authentication.append(getRoleId());
		authentication.append(COOKIE_AUTHENTICATION_SPLIT);
		authentication.append(COOKIE_AUTHENTICATION_USERNAME);
		authentication.append(getUserName());
		authentication.append(COOKIE_AUTHENTICATION_SPLIT);
		authentication.append(COOKIE_AUTHENTICATION_UPDATETIME);
		authentication.append(getUpdateTime());
		authentication.append(COOKIE_AUTHENTICATION_SPLIT);
		authentication.append(COOKIE_AUTHENTICATION_COMPANY);
		authentication.append(getCompany());
		authentication.append(COOKIE_AUTHENTICATION_SPLIT);
		authentication.append(COOKIE_AUTHENTICATION_TIMEOUT);
		authentication.append(getTimout());
		authentication.append(COOKIE_AUTHENTICATION_SPLIT);
		authentication.append(COOKIE_AUTHENTICATION_ROLLCALL);
		authentication.append(getRollcall());
		
		return authentication.toString();
	}
	
	private void cleanAuthentication(){
		this.userId = null;
		this.userName = null;
		this.updateTime = -1l;
		this.roleId = null;
		this.company = -1;
		this.timout = -1;
		this.rollcall = -1;
	}
	
	public String getUserId(){
		return userId;
	}

	public void setUserId(String userId){
		this.userId = userId;
	}

	public String getUserName(){
		return userName;
	}

	public void setUserName(String userName){
		this.userName = userName;
	}

	public Integer getRoleId(){
		return roleId;
	}

	public void setRoleId(Integer roleId){
		this.roleId = roleId;
	}

	public long getUpdateTime(){
		return updateTime;
	}

	public void setUpdateTime(long updateTime){
		this.updateTime = updateTime;
	}

	public int getCompany() {
		return company;
	}

	public void setCompany(int company) {
		this.company = company;
	}

	public short getTimout() {
		return timout;
	}

	public void setTimout(short timout) {
		this.timout = timout;
	}

	public short getRollcall() {
		return rollcall;
	}

	public void setRollcall(short rollcall) {
		this.rollcall = rollcall;
	}

}

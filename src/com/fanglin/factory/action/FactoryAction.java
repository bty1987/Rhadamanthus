package com.fanglin.factory.action;

import java.util.Date;
import java.util.List;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseListAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.AESHelper;
import com.fanglin.core.security.IpRateLimiter;
import com.fanglin.factory.service.ServerService;
import com.fanglin.factory.vo.ServerVO;
import com.fanglin.personel.service.MacontrolService;
import com.fanglin.personel.vo.MacontrolVO;
import com.fanglin.personel.vo.UserVO;
import com.fanglin.utils.IPUtil;
import com.fanglin.utils.SystemConfig;

@ParentPackage("base")
@Namespace("/")
@Controller
public class FactoryAction extends BaseListAction {

	private static final long serialVersionUID = -8303737529580504582L;

	@Autowired
	private ServerService serverService;

	@Autowired
	private MacontrolService macontrolService;

	private UserVO user;

	private List<ServerVO> servers;

	private List<MacontrolVO> macontrols;

	/** checkLicense 失败限速: 同 IP 10 分钟 ≤10 次(配合统一错误码, 封堵 CBC 填充预言) */
	private static final IpRateLimiter LICENSE_FAIL_LIMITER = new IpRateLimiter(10, 10 * 60 * 1000L);

	@Action(value = "queryServer", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String queryServer() {

		try {
			// 只返回当前登录用户所在公司的服务器, 不接受参数指定 userId(防枚举员工/探测内部地址)
			String userId = queryUserId();

			if (userId == null) {
				throw new FLException(110005, "登陆超时");
			}

			servers = serverService.queryServer(new UserVO(userId));
		} catch (FLException e) {
			setErrorCode(e.getCode());
			setErrorMsg(e.getErrorMessage());
		} catch (Exception e) {
			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");
		}

		return SUCCESS;
	}

	@Action(value = "checkMacontrol", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String checkMacontrol() throws FLException {

		try {
			// 只校验当前登录用户的设备, 不接受参数指定 userId
			String userId = queryUserId();

			if (userId == null) {
				throw new FLException(110005, "登陆超时");
			}

			macontrolService.checkMacontrol(userId, macontrols == null ? new java.util.ArrayList<MacontrolVO>() : macontrols);
		} catch (FLException e) {
			setErrorCode(e.getCode());
			setErrorMsg(e.getErrorMessage());
		} catch (Exception e) {
			setErrorCode(110000);
			setErrorMsg("系统繁忙,请稍后重试");
		}

		return SUCCESS;
	}

	@Action(value = "checkLicense", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String checkLicense() throws FLException {

		String ip = IPUtil.getIpAddr(request);

		if (LICENSE_FAIL_LIMITER.isLimited(ip)) {
			setErrorCode(110035);
			setErrorMsg("验证信息错误");
			return SUCCESS;
		}

		// 所有失败(解密失败/格式不对/编号不符/过期)统一 110035: 原先解密失败 110008 与格式错 110035 可区分,
		// 构成 AES-CBC 填充预言, 可免登录解密/伪造 encryptKey 域密文
		boolean valid = false;

		try {

			String licenseNO = request.getParameter("licenseNO");
			String licenseSN = request.getParameter("licenseSN");

			String encrypt = AESHelper.decrypt(licenseSN, SystemConfig.getString("encryptKey"), SystemConfig.getString("encryptIv"));

			String[] parts = encrypt == null ? new String[0] : encrypt.split("-");

			if (parts.length == 3 && licenseNO != null && licenseNO.equals(parts[0])) {

				long timestamp = Long.parseLong(parts[1]);
				long timerange = Long.parseLong(parts[2]);

				valid = new Date().getTime() - timestamp <= timerange;
			}
		} catch (Exception e) {
			valid = false;
		}

		if (!valid) {
			LICENSE_FAIL_LIMITER.record(ip);
			setErrorCode(110035);
			setErrorMsg("验证信息错误");
		}

		return SUCCESS;
	}

	public UserVO getUser() {
		return user;
	}

	public void setUser(UserVO user) {
		this.user = user;
	}

	public List<ServerVO> getServers() {
		return servers;
	}

	public void setServers(List<ServerVO> servers) {
		this.servers = servers;
	}

	public List<MacontrolVO> getMacontrols() {
		return macontrols;
	}

	public void setMacontrols(List<MacontrolVO> macontrols) {
		this.macontrols = macontrols;
	}

}

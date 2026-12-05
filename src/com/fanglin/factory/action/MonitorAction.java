/**
 * @File Name		: MonitorAction.java
 * @Package   	: com.fanglin.monitor.action
 * @Version		: 1.0
 * @Date			: 2017-9-18
 * @Copyright	: Copyright Creators 2014
 * @Author		: baity
 * @Email			: bty1987@163.com
 * @Describing	: 
 */

package com.fanglin.factory.action;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.core.action.BaseAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.factory.service.MonitorService;
import com.fanglin.factory.vo.MonitorVO;
import com.fanglin.utils.IPUtil;
import com.fanglin.utils.SystemConfig;

@ParentPackage("base")
@Namespace("/")
@Controller
public class MonitorAction extends BaseAction {

	private static final long serialVersionUID = 4668506974851514698L;
	
	@Autowired
	private MonitorService monitorService;
	
	private List<MonitorVO> monitors;
	
	private MonitorVO monitor;
	
	private static final Logger logger = LoggerFactory.getLogger(MonitorAction.class);

	/** 未配置白名单时的观察日志: 同 IP+接口每小时至多一条 */
	private static final Map<String, Long> AUDIT = new ConcurrentHashMap<String, Long>();

	/**
	 * 监控接口为免检(through=1)且由服务器脚本调用: 来源 IP 须在 sysconfig monitorAllowIps(逗号分隔)内;
	 * 未配置时放行并记观察日志(盘点调用方 IP 后再配置, 配置即生效)
	 */
	private void checkMonitorIp(String action) throws FLException {

		String ip = IPUtil.getIpAddr(request);
		String allow = SystemConfig.getString("monitorAllowIps", null);

		if (allow == null || allow.trim().isEmpty()) {

			String key = ip + "|" + action;
			long now = System.currentTimeMillis();
			Long last = AUDIT.get(key);

			if (last == null || now - last.longValue() > 60 * 60 * 1000L) {

				if (AUDIT.size() > 1000) {
					AUDIT.clear();
				}

				AUDIT.put(key, Long.valueOf(now));
				logger.warn("monitor endpoint called without monitorAllowIps configured action={} ip={}", action, ip);
			}

			return;
		}

		Set<String> ips = new HashSet<String>();

		for (String item : Arrays.asList(allow.split(","))) {
			ips.add(item.trim());
		}

		if (ip == null || !ips.contains(ip)) {
			logger.warn("monitor endpoint denied action={} ip={}", action, ip);
			throw new FLException(-2, "无操作权限");
		}
	}

	@Action(value = "queryMonitor", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String queryMonitor() throws FLException {

		checkMonitorIp("queryMonitor");

		monitors = monitorService.queryMonitor();
		
		return SUCCESS;
	}
	
	@Action(value = "updateMonitor", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String updateMonitor() throws FLException {

		checkMonitorIp("updateMonitor");

		monitorService.updateMonitor(monitor);
		
		return SUCCESS;
	}

	public List<MonitorVO> getMonitors() {
		return monitors;
	}

	public void setMonitors(List<MonitorVO> monitors) {
		this.monitors = monitors;
	}

	public MonitorVO getMonitor() {
		return monitor;
	}

	public void setMonitor(MonitorVO monitor) {
		this.monitor = monitor;
	}

}

/**
 * @File Name	: VerifyCodeAction.java
 * @Package		：com.fanglin.action 
 * @Version		: 1.0
 * @Date		: 2014-7-7
 * @Copyright	: Copyright Creators 2014
 * @Author		: bty1987
 * @Email		: 
 * Describing	: 验证码相关action
 */

package com.fanglin.wechat.action;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.fanglin.wechat.service.QRCodeService;
import com.fanglin.core.action.BaseAction;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.utils.QRCodeUtil;

@ParentPackage("base")
@Namespace("/")
@Controller
public class QRCodeAction extends BaseAction {
	
	private static final long serialVersionUID = -3860548241155319724L;
	
	@Autowired
	private QRCodeService qrcodeService;
	
	private int type;
	
	private String unionId;
	
	private String QRCode;

	// 平台war合并: 原 QRCode.do 与 ERP 免登二维码(LoginInfoAction.QRCode)同名冲突, 改名 wxQRCode.do;
	// 平台调用方(service-erp 域名根路径)由 nginx rewrite /QRCode.do → /wxQRCode.do 兼容, 见 PLATFORM_WAR_MERGE_GUIDE
	@Action(value = "wxQRCode", results = { @Result(name = "success", type = "json", params={"ignoreHierarchy","false"}) }, params = {"contentType", "text/html" })
	public String QRCode() throws FLException{
		
		String content = qrcodeService.qrcode(type, unionId);
		
		QRCode = QRCodeUtil.encode(content, 300, 300);
		
		return SUCCESS;
	}

	public String getQRCode() {
		return QRCode;
	}

	public void setQRCode(String qRCode) {
		QRCode = qRCode;
	}

	public int getType() {
		return type;
	}

	public void setType(int type) {
		this.type = type;
	}

	public String getUnionId() {
		return unionId;
	}

	public void setUnionId(String unionId) {
		this.unionId = unionId;
	}
	
}

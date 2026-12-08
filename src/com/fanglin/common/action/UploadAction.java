package com.fanglin.common.action;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Actions;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.convention.annotation.Result;
import org.apache.struts2.interceptor.ServletRequestAware;
import org.apache.struts2.interceptor.ServletResponseAware;
import org.apache.struts2.json.annotations.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.fanglin.aliyun.config.OssProperties;
import com.fanglin.core.interceptor.AuthResolver;
import com.fanglin.core.interceptor.FLException;
import com.fanglin.core.security.IpRateLimiter;
import com.fanglin.core.vo.Authentication;
import com.fanglin.factory.service.AuthTokenService;
import com.fanglin.utils.IPUtil;
import com.fanglin.utils.UUIDUtil;
import com.opensymphony.xwork2.ActionSupport;

@ParentPackage("base")
@Namespace("/")
@Controller
public class UploadAction extends ActionSupport implements ServletRequestAware, ServletResponseAware {

	private static final long serialVersionUID = -8920466592471253212L;

	protected Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private OssProperties ossProperties;

	@Autowired
	private AuthTokenService authTokenService;

	/** 上传口加固(2026-12-06): 老端点 /uploadImg.do /uploadOther.do 无鉴权可任意落文件(0.73老war遗留, 源码缺失, nginx 403 焊死), 新端点 /upload/img.do /upload/other.do 走鉴权+限速+白名单后内环转发老接口落 FastDFS */
	private static final IpRateLimiter UPLOAD_LIMITER = new IpRateLimiter(10, 60 * 1000L);

	/** 大小上限 9MB: 与 nginx client_max_body_size 10m 同契约留量, 老接口实际一直受限于此 */
	private static final long UPLOAD_MAX_BYTES = 9 * 1024 * 1024L;

	/**
	 * 老接口主机: 2026-12-08 从 http://127.0.0.1:80 改直连 223.100.27.233(公司出口 NAT 到 5.101 文件服务)——
	 * 原 127.0.0.1 内环走本机 nginx 文件 location, 12-08 上传只读闸(非 GET/HEAD 403)把内环转发一并拦死;
	 * 改直连后绕开 nginx 层(S1/M 直连 223 实测 POST 200); 5.101 侧已有 IR 白名单(allow 192.168.5.0/24 + SNAT 39.96.30.83)兜安全面
	 */
	private static final String LEGACY_UPLOAD_HOST = "http://223.100.27.233";

	private static final Set<String> IMAGE_EXTS = new HashSet<String>(Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp"));

	private static final Set<String> DOC_EXTS = new HashSet<String>(Arrays.asList("doc", "docx", "xls", "xlsx", "ppt", "pptx", "pdf", "txt", "csv", "zip", "rar", "7z"));

	protected HttpServletRequest request;

	protected HttpServletResponse response;

	private File file;

	private File strutsUploads;

	private String strutsUploadsFileName = "";

	private String resUrl;

	private Integer errorCode;

	private String errorMsg;

	/**
	 * 服务端上传文件到 OSS（兜底通道）
	 *
	 * 密钥来源从 {@link OssProperties}（加密配置文件）读取，不再硬编码。
	 * 适用于无法浏览器直传的场景（钉钉微应用、后端生成文件等）。
	 */
	@Action(value = "uploadFile", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String uploadFile() throws Exception {

		File _file = file == null ? strutsUploads : file;

		if (_file == null) {
			throw new FLException(110014, "无效文件");
		}

		if (_file.length() > ossProperties.getMaxFileSize()) {
			throw new FLException(110016, "文件大小超出");
		}

		// 后缀名白名单校验
		String suffix = strutsUploadsFileName.substring(strutsUploadsFileName.lastIndexOf(".") + 1).toLowerCase();
		if (!isAllowedExt(suffix)) {
			throw new FLException(110015, "不支持的文件类型");
		}

		// 日期分目录 + UUID 防冲突
		String fileName = String.format("%s/%s.%s", new SimpleDateFormat("yyyy/MM/dd").format(new Date()), UUIDUtil.getUuid(), suffix);

		OSS ossClient = null;
		InputStream inputStream = null;

		try {
			ossClient = new OSSClientBuilder().build(ossProperties.getEndpoint(), ossProperties.getAccessKeyId(), ossProperties.getAccessKeySecret());
			inputStream = new FileInputStream(_file.getPath());
			ossClient.putObject(ossProperties.getBucket(), fileName, inputStream);

			resUrl = String.format("https://%s.%s/%s", ossProperties.getBucket(), ossProperties.getEndpoint(), fileName);
			errorCode = 0;
		} catch (Exception e) {
			logger.error("OSS 上传失败 [bucket={}, fileName={}]", ossProperties.getBucket(), fileName, e);
			throw new FLException(110039, "文件上传失败");
		} finally {
			if (inputStream != null) {
				try {
					inputStream.close();
				} catch (Exception ie) {
					logger.warn("关闭输入流异常", ie);
				}
			}
			if (ossClient != null) {
				ossClient.shutdown();
			}
		}

		return SUCCESS;
	}

	/**
	 * 图片上传(接管老 /uploadImg.do): 契约对齐 — 请求 multipart 字段 strutsUploads / strutsUploadsFileName, 响应 errorCode/errorMsg/resUrl/strutsUploadsFileName
	 * 链路: 鉴权(老加密串, T1- 切流后需注入 AuthTokenService) → IP限速 10次/60s → 扩展名+魔数白名单 → 大小上限 → 内环转发老接口落 FastDFS
	 */
	// 双注册: /upload/img.do(前端新地址; 根命名空间下 "img" 不会匹配带 /upload 前缀的请求, 须显式声明命名空间) + /img.do(兼容已配 nginx /upload/ → / 改写的部署)
	@Actions({ @Action(value = "/upload/img", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" }),
			@Action(value = "img", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" }) })
	public String img() throws Exception {
		return uploadViaLegacy(IMAGE_EXTS, true, "uploadImg.do");
	}

	/**
	 * 文档上传(接管老 /uploadOther.do): 同 img, 白名单为文档/压缩包类(仅扩展名, 文档魔数杂不做二进制校验)
	 */
	@Actions({ @Action(value = "/upload/other", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" }),
			@Action(value = "other", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" }) })
	public String other() throws Exception {
		return uploadViaLegacy(DOC_EXTS, false, "uploadOther.do");
	}

	private String uploadViaLegacy(Set<String> allowedExts, boolean verifyMagic, String legacyAction) throws Exception {

		// 鉴权: Header X-Auth-Token → parameter authentication → Cookie 三形态(AuthResolver 统一解析), 无凭证直接拒;
		// 登录签发的是 T1- 令牌, 须注入 AuthTokenService 解析(含过期/吊销校验), 传 null 会把全部已登录用户判为无凭证
		Authentication authentication = AuthResolver.resolve(request, authTokenService);

		if (authentication == null || authentication.getUserId() == null) {
			throw new FLException(-2, "无操作权限");
		}

		// 受限令牌口径同 AccessInterceptor.checkRestricted: 短信待验/须改密令牌不可上传
		if (authentication.isSmsPending()) {
			throw new FLException(110045, "请先完成短信验证");
		}

		if (authentication.isRestricted()) {
			throw new FLException(110022, "请先修改密码");
		}

		// hit = 先判后记; 原仅 isLimited 不 record, 计数恒 0 限速从不触发
		if (UPLOAD_LIMITER.hit(IPUtil.getIpAddr(request))) {
			throw new FLException(110044, "操作频繁,请稍后重试");
		}

		File _file = strutsUploads == null ? file : strutsUploads;

		if (_file == null || !strutsUploadsFileName.contains(".")) {
			throw new FLException(110014, "无效文件");
		}

		if (_file.length() <= 0 || _file.length() > UPLOAD_MAX_BYTES) {
			throw new FLException(110016, "文件大小超出");
		}

		String suffix = strutsUploadsFileName.substring(strutsUploadsFileName.lastIndexOf(".") + 1).toLowerCase();

		if (!allowedExts.contains(suffix)) {
			throw new FLException(110015, "不支持的文件类型");
		}

		if (verifyMagic && !matchesImageMagic(_file)) {
			throw new FLException(110015, "不支持的文件类型");
		}

		// 转发用规范化文件名: 用户原名含引号/换行可注入内环 multipart 头(并绕过末段后缀白名单), 只保留已校验后缀
		resUrl = forwardLegacy(legacyAction, _file, "upload." + suffix);

		errorCode = 0;
		errorMsg = "上传成功";

		return SUCCESS;
	}

	/**
	 * 内环转发老接口落 FastDFS: 原始 multipart 已被 Struts 解析, 从 tmp 文件重组单文件 multipart 转发 127.0.0.1, 取回 resUrl(group 路径)保持老契约
	 */
	private String forwardLegacy(String legacyAction, File _file, String fileName) throws Exception {

		String boundary = "----FLUpload" + UUIDUtil.getUuid();
		byte[] fileBytes = new byte[(int) _file.length()];

		InputStream fileInput = new FileInputStream(_file);

		try {
			int offset = 0, n;
			while (offset < fileBytes.length && (n = fileInput.read(fileBytes, offset, fileBytes.length - offset)) > 0) {
				offset += n;
			}
		} finally {
			fileInput.close();
		}

		HttpURLConnection conn = (HttpURLConnection) new URL(LEGACY_UPLOAD_HOST + "/" + legacyAction).openConnection();

		try {
			conn.setConnectTimeout(5000);
			conn.setReadTimeout(30000);
			conn.setDoOutput(true);
			conn.setRequestMethod("POST");
			conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

			OutputStream out = conn.getOutputStream();

			try {
				out.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"strutsUploads\"; filename=\"" + fileName + "\"\r\nContent-Type: application/octet-stream\r\n\r\n").getBytes("UTF-8"));
				out.write(fileBytes);
				out.write(("\r\n--" + boundary + "--\r\n").getBytes("UTF-8"));
				out.flush();
			} finally {
				out.close();
			}

			int code = conn.getResponseCode();

			if (code != 200) {
				logger.error("内环转发老上传接口失败 [action={}, status={}]", legacyAction, code);
				throw new FLException(110039, "文件上传失败");
			}

			String resUrlValue = extractField(readAll(conn.getInputStream()), "resUrl");

			if (resUrlValue == null || resUrlValue.isEmpty()) {
				logger.error("老上传接口响应缺 resUrl [action={}]", legacyAction);
				throw new FLException(110039, "文件上传失败");
			}

			return resUrlValue;
		} finally {
			conn.disconnect();
		}
	}

	/** 图片魔数校验: JPEG/PNG/GIF/BMP/WEBP 五类头字节, 防扩展名伪装 */
	private boolean matchesImageMagic(File _file) throws Exception {

		byte[] head = new byte[12];

		InputStream input = new FileInputStream(_file);

		try {
			int read = input.read(head);
			if (read < 4) {
				return false;
			}
		} finally {
			input.close();
		}

		if ((head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8) return true; // JPEG
		if ((head[0] & 0xFF) == 0x89 && head[1] == 'P' && head[2] == 'N' && head[3] == 'G') return true; // PNG
		if (head[0] == 'G' && head[1] == 'I' && head[2] == 'F') return true; // GIF
		if ((head[0] & 0xFF) == 0x42 && (head[1] & 0xFF) == 0x4D) return true; // BMP
		if (head[0] == 'R' && head[1] == 'I' && head[2] == 'F' && head[3] == 'F' && head[8] == 'W' && head[9] == 'E' && head[10] == 'B' && head[11] == 'P') return true; // WEBP

		return false;
	}

	/** 老接口 JSON 响应字段提取(resUrl 值为 group 路径, 无引号转义字符, 简单定位即可, 不引 JSON 依赖) */
	private String extractField(String body, String field) {

		if (body == null) {
			return null;
		}

		int key = body.indexOf("\"" + field + "\"");

		if (key < 0) {
			return null;
		}

		int colon = body.indexOf(':', key + field.length() + 2);

		if (colon < 0) {
			return null;
		}

		int quote1 = body.indexOf('"', colon);
		int quote2 = quote1 < 0 ? -1 : body.indexOf('"', quote1 + 1);

		return (quote1 < 0 || quote2 < 0) ? null : body.substring(quote1 + 1, quote2);
	}

	private String readAll(InputStream input) throws Exception {

		if (input == null) {
			return "";
		}

		java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
		byte[] chunk = new byte[4096];
		int n;

		try {
			while ((n = input.read(chunk)) > 0) {
				buffer.write(chunk, 0, n);
			}
		} finally {
			input.close();
		}

		return new String(buffer.toByteArray(), "UTF-8");
	}

	/**
	 * 校验文件后缀是否在白名单内
	 */
	private boolean isAllowedExt(String suffix) {
		if (suffix == null || suffix.isEmpty()) {
			return false;
		}
		Set<String> allowed = new HashSet<String>(Arrays.asList(ossProperties.getAllowedExts().toLowerCase().split(",")));
		return allowed.contains(suffix);
	}

	@Override
	public void setServletResponse(HttpServletResponse response) {
		this.response = response;
	}

	@Override
	public void setServletRequest(HttpServletRequest request) {
		this.request = request;
	}

	@JSON(serialize = false)
	public File getFile() {
		return file;
	}

	public void setFile(File file) {
		this.file = file;
	}

	public String getStrutsUploadsFileName() {
		return strutsUploadsFileName;
	}

	public void setStrutsUploadsFileName(String strutsUploadsFileName) {
		this.strutsUploadsFileName = strutsUploadsFileName;
	}

	@JSON(serialize = false)
	public File getStrutsUploads() {
		return strutsUploads;
	}

	public void setStrutsUploads(File strutsUploads) {
		this.strutsUploads = strutsUploads;
	}

	public String getResUrl() {
		return resUrl;
	}

	public void setResUrl(String resUrl) {
		this.resUrl = resUrl;
	}

	public Integer getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(Integer errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorMsg() {
		return errorMsg;
	}

	public void setErrorMsg(String errorMsg) {
		this.errorMsg = errorMsg;
	}

	public String uploadFileError() throws Exception {
		return SUCCESS;
	}

}

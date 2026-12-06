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

	/** 上传口加固(2026-12-06): 老端点 /uploadImg.do /uploadOther.do 无鉴权可任意落文件(0.73老war遗留, 源码缺失, nginx 403 焊死), 新端点 /upload/img.do /upload/other.do 走鉴权+限速+白名单后内环转发老接口落 FastDFS */
	private static final IpRateLimiter UPLOAD_LIMITER = new IpRateLimiter(10, 60 * 1000L);

	/** 大小上限 9MB: 与 nginx client_max_body_size 10m 同契约留量, 老接口实际一直受限于此 */
	private static final long UPLOAD_MAX_BYTES = 9 * 1024 * 1024L;

	/** 老接口主机: 仅 0.73 节点可达 FastDFS(5.101), 新端点随 communion war 部署在 0.73, 内环转发零新增网络策略 */
	private static final String LEGACY_UPLOAD_HOST = "http://127.0.0.1:80";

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
	@Action(value = "img", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String img() throws Exception {
		return uploadViaLegacy(IMAGE_EXTS, true, "uploadImg.do");
	}

	/**
	 * 文档上传(接管老 /uploadOther.do): 同 img, 白名单为文档/压缩包类(仅扩展名, 文档魔数杂不做二进制校验)
	 */
	@Action(value = "other", results = { @Result(name = "success", type = "json", params = { "ignoreHierarchy", "false" }) }, params = { "contentType", "text/html" })
	public String other() throws Exception {
		return uploadViaLegacy(DOC_EXTS, false, "uploadOther.do");
	}

	private String uploadViaLegacy(Set<String> allowedExts, boolean verifyMagic, String legacyAction) throws Exception {

		// 鉴权: Header X-Auth-Token → parameter authentication → Cookie 三形态(AuthResolver 统一解析), 无凭证直接拒
		Authentication authentication = AuthResolver.resolve(request, null);

		if (authentication == null) {
			throw new FLException(-2, "无操作权限");
		}

		if (UPLOAD_LIMITER.isLimited(IPUtil.getIpAddr(request))) {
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

		resUrl = forwardLegacy(legacyAction, _file, strutsUploadsFileName);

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

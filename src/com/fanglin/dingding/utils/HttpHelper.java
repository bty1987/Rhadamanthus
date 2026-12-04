package com.fanglin.dingding.utils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.apache.commons.io.FileUtils;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.FileBody;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.client.RedirectLocations;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

public class HttpHelper {

	private static final int SOCKET_TIMEOUT_INT = 2000;

	private static final int CONNECT_TIMEOUT_INT = 2000;

	private static final int RESPONSE_CODE_SUCCESS_INT = 200;

	private static final int RESPONSE_ERRCODE_SUCCESS_INT = 0;

	private static final String RESPONSE_PRINT_ISSUES_STR = "request url failed, http code=%d, url=%s";

	private static final String RESPONSE_PRINT_FAIL_STR = "request url=%s, return value=%s";

	private static final String RESPONSE_PRINT_EXCEPTION_STR = "request url=%s, exception, msg=%s";

	/** 日志脱敏: URL 查询串里的凭证参数(微信 secret/access_token/js_code, 企微 corpsecret 等) */
	private static final Pattern SENSITIVE_QUERY = Pattern.compile("(?i)([?&](?:secret|appsecret|corpsecret|access_token|js_code|code|ticket|signature|sign)=)[^&#]*");

	/** 日志脱敏: 响应 JSON 里的会话/令牌字段 */
	private static final Pattern SENSITIVE_JSON = Pattern.compile("(?i)(\"(?:session_key|access_token|refresh_token|ticket|secret|accessToken|unionid|openid)\"\\s*:\\s*\")[^\"]*");

	static String maskUrl(String url) {
		return url == null ? null : SENSITIVE_QUERY.matcher(url).replaceAll("$1***");
	}

	static String maskBody(String body) {
		return body == null ? null : SENSITIVE_JSON.matcher(body).replaceAll("$1***");
	}

	public static final Logger logger = LoggerFactory.getLogger(HttpHelper.class);

	public static JSONObject httpGet(String url) {
		HttpGet httpGet = new HttpGet(url);
		CloseableHttpResponse response = null;
		CloseableHttpClient httpClient = HttpClients.createDefault();
		RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(SOCKET_TIMEOUT_INT).setConnectTimeout(CONNECT_TIMEOUT_INT).build();
		httpGet.setConfig(requestConfig);

		try {
			response = httpClient.execute(httpGet, new BasicHttpContext());

			if (response.getStatusLine().getStatusCode() != RESPONSE_CODE_SUCCESS_INT) {
				logger.error(String.format(RESPONSE_PRINT_ISSUES_STR, response.getStatusLine().getStatusCode(), maskUrl(url)));
				return null;
			}

			HttpEntity entity = response.getEntity();

			if (entity != null) {
				String resultStr = EntityUtils.toString(entity, "utf-8");

				JSONObject result = JSON.parseObject(resultStr);

				Integer errcode = result.getInteger("errcode");
				Integer errorCode = result.getInteger("errorCode");

				if ((errcode == null || errcode != RESPONSE_ERRCODE_SUCCESS_INT) && (errorCode == null || errorCode != RESPONSE_ERRCODE_SUCCESS_INT)) {
					logger.error(String.format(RESPONSE_PRINT_FAIL_STR, maskUrl(url), maskBody(resultStr)));
				}

				return result;
			}
		} catch (IOException e) {
			logger.error(String.format(RESPONSE_PRINT_EXCEPTION_STR, maskUrl(url), e.getMessage()));
		} finally {
			if (response != null) {
				try {
					response.close();
				} catch (IOException e) {
					logger.error(String.format(RESPONSE_PRINT_EXCEPTION_STR, maskUrl(url), e.getMessage()));
				}
			}
		}

		return null;
	}

	public static JSONObject httpPost(String url, String params) {

		Map<String, String> headers = new HashMap<String, String>();

		headers.put("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");

		return httpPost(url, headers, params);
	}

	public static JSONObject httpPost(String url, Map<String, String> params) {

		String data = JSONObject.toJSONString(params);

		Map<String, String> headers = new HashMap<String, String>();

		headers.put("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");

		return httpPost(url, headers, data.toString());
	}

	public static JSONObject httpPost(String url, JSONObject params) {

		String data = JSONObject.toJSONString(params);

		Map<String, String> headers = new HashMap<String, String>();

		headers.put("Content-Type", "application/json; charset=UTF-8");

		return httpPost(url, headers, data);
	}

	public static JSONObject httpPost(String url, Map<String, String> headers, JSONObject params) {

		String data = JSONObject.toJSONString(params);

		headers.put("Content-Type", "application/json; charset=UTF-8");

		return httpPost(url, headers, data);
	}

	public static JSONObject httpPost(String url, Map<String, String> headers, String data) {

		HttpPost httpPost = new HttpPost(url);

		CloseableHttpResponse response = null;

		CloseableHttpClient httpClient = HttpClients.createDefault();
		RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(SOCKET_TIMEOUT_INT).setConnectTimeout(CONNECT_TIMEOUT_INT).build();

		httpPost.setConfig(requestConfig);

		if (headers != null) {
			for (String key : headers.keySet()) {
				httpPost.addHeader(key, headers.get(key));
			}
		}

		try {
			StringEntity requestEntity = new StringEntity(data, "utf-8");
			httpPost.setEntity(requestEntity);

			response = httpClient.execute(httpPost, new BasicHttpContext());

			if (response.getStatusLine().getStatusCode() != RESPONSE_CODE_SUCCESS_INT) {
				logger.error(String.format(RESPONSE_PRINT_ISSUES_STR, response.getStatusLine().getStatusCode(), maskUrl(url)));
				return null;
			}

			HttpEntity entity = response.getEntity();

			if (entity != null) {
				String resultStr = EntityUtils.toString(entity, "utf-8");

				JSONObject result = JSON.parseObject(resultStr);

				Integer errcode = result.getInteger("errcode");
				Integer errorCode = result.getInteger("errorCode");

				if ((errcode == null || errcode != RESPONSE_ERRCODE_SUCCESS_INT) && (errorCode == null || errorCode != RESPONSE_ERRCODE_SUCCESS_INT)) {
					logger.error(String.format(RESPONSE_PRINT_FAIL_STR, maskUrl(url), maskBody(resultStr)));
				}

				return result;
			}
		} catch (IOException e) {
			logger.error(String.format(RESPONSE_PRINT_EXCEPTION_STR, maskUrl(url), e.getMessage()));
		} finally {
			if (response != null) {
				try {
					response.close();
				} catch (IOException e) {
					logger.error(String.format(RESPONSE_PRINT_EXCEPTION_STR, maskUrl(url), e.getMessage()));
				}
			}
		}

		return null;
	}

	public static JSONObject uploadMedia(String url, File file) {
		HttpPost httpPost = new HttpPost(url);
		CloseableHttpResponse response = null;
		CloseableHttpClient httpClient = HttpClients.createDefault();
		RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(SOCKET_TIMEOUT_INT).setConnectTimeout(CONNECT_TIMEOUT_INT).build();
		httpPost.setConfig(requestConfig);

		HttpEntity requestEntity = MultipartEntityBuilder.create().addPart("media", new FileBody(file, ContentType.APPLICATION_OCTET_STREAM, file.getName())).build();
		httpPost.setEntity(requestEntity);

		try {
			response = httpClient.execute(httpPost, new BasicHttpContext());

			if (response.getStatusLine().getStatusCode() != RESPONSE_CODE_SUCCESS_INT) {
				logger.error(String.format(RESPONSE_PRINT_ISSUES_STR, response.getStatusLine().getStatusCode(), maskUrl(url)));
				return null;
			}
			HttpEntity entity = response.getEntity();
			if (entity != null) {
				String resultStr = EntityUtils.toString(entity, "utf-8");

				JSONObject result = JSON.parseObject(resultStr);
				if (result.getInteger("errcode") == RESPONSE_ERRCODE_SUCCESS_INT) {
					return result;
				} else {
					logger.error(String.format(RESPONSE_PRINT_ISSUES_STR, response.getStatusLine().getStatusCode(), maskUrl(url)));
				}
			}
		} catch (IOException e) {
			logger.error(String.format(RESPONSE_PRINT_EXCEPTION_STR, maskUrl(url), e.getMessage()));
		} finally {
			if (response != null) {
				try {
					response.close();
				} catch (IOException e) {
					logger.error(String.format(RESPONSE_PRINT_EXCEPTION_STR, maskUrl(url), e.getMessage()));
				}
			}
		}

		return null;
	}

	public static JSONObject downloadMedia(String url, String fileDir) {
		HttpGet httpGet = new HttpGet(url);
		CloseableHttpResponse response = null;
		CloseableHttpClient httpClient = HttpClients.createDefault();
		RequestConfig requestConfig = RequestConfig.custom().setSocketTimeout(SOCKET_TIMEOUT_INT).setConnectTimeout(CONNECT_TIMEOUT_INT).build();
		httpGet.setConfig(requestConfig);

		try {
			HttpContext localContext = new BasicHttpContext();

			response = httpClient.execute(httpGet, localContext);

			RedirectLocations locations = (RedirectLocations) localContext.getAttribute(HttpClientContext.REDIRECT_LOCATIONS);
			if (locations != null) {
				URI downloadUrl = locations.getAll().get(0);
				String filename = downloadUrl.toURL().getFile();

				logger.info("downloadUrl=" + maskUrl(String.valueOf(downloadUrl)));

				File downloadFile = new File(fileDir + File.separator + filename);
				FileUtils.writeByteArrayToFile(downloadFile, EntityUtils.toByteArray(response.getEntity()));
				JSONObject obj = new JSONObject();
				obj.put("downloadFilePath", downloadFile.getAbsolutePath());
				obj.put("httpcode", response.getStatusLine().getStatusCode());

				return obj;
			} else {
				if (response.getStatusLine().getStatusCode() != RESPONSE_CODE_SUCCESS_INT) {
					logger.error(String.format(RESPONSE_PRINT_ISSUES_STR, response.getStatusLine().getStatusCode(), maskUrl(url)));
					return null;
				}
				HttpEntity entity = response.getEntity();
				if (entity != null) {
					String resultStr = EntityUtils.toString(entity, "utf-8");

					JSONObject result = JSON.parseObject(resultStr);
					if (result.getInteger("errcode") == RESPONSE_ERRCODE_SUCCESS_INT) {
						return result;
					} else {
						logger.error(String.format(RESPONSE_PRINT_ISSUES_STR, response.getStatusLine().getStatusCode(), maskUrl(url)));
					}
				}
			}
		} catch (IOException e) {
			logger.error(String.format(RESPONSE_PRINT_EXCEPTION_STR, maskUrl(url), e.getMessage()));
		} finally {
			if (response != null) {
				try {
					response.close();
				} catch (IOException e) {
					logger.error(String.format(RESPONSE_PRINT_EXCEPTION_STR, maskUrl(url), e.getMessage()));
				}
			}
		}

		return null;
	}

	public static void download(String urlString, String filename, String savePath) {

		URL url = null;
		URLConnection urlConnection = null;

		InputStream inputStream = null;
		OutputStream outputStream = null;

		try {
			url = new URL(urlString);

			urlConnection = url.openConnection();
			urlConnection.setConnectTimeout(5 * 1000); // 设置请求超时为5s

			inputStream = urlConnection.getInputStream(); // 输入流

			int len; // 读取到的数据长度
			byte[] bs = new byte[1024]; // 1K的数据缓冲
			File sf = new File(savePath); // 输出的文件流

			if (!sf.exists()) {
				sf.mkdirs();
			}

			outputStream = new FileOutputStream(sf.getPath() + "\\" + filename);

			while ((len = inputStream.read(bs)) != -1) { // 开始读取
				outputStream.write(bs, 0, len);
			}
		} catch (Exception e) {
			logger.error("文件下载失败", e);
		} finally {
			try {
				outputStream.close();
				inputStream.close();
			} catch (Exception e) {
				logger.error(String.format("%s - %s - %s", "HH", "E", e.getMessage()));
			}
		}
	}

	public static void main(String[] args) {
		HttpHelper.download("http://static.dingtalk.com/media/lADOHx5W480FAM0C0A_720_1280.jpg", "test.jpg", "d:\\");
	}
}

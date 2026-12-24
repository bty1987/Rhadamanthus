package com.fanglin.core.interceptor;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.apache.struts2.dispatcher.HttpParameters;
import org.apache.struts2.dispatcher.Parameter;

/**
 * JS序列化产物参数清洗(2026-12-24): 调用方无法即时发版时(小程序/H5漏传枚举参数等), JS的
 * undefined/NaN 会被序列化成 paytran.type=undefined 这类字面量, XWork数值绑定失败路由input
 * 抛"No result defined ... input"(queryPaytran/queryQuotationRtem 生产实录)。
 *
 * 在 Action 绑定前从已打包参数中剔除值恰为产物字面量的参数键: VO字段保持null由DAO空过滤容忍
 * (queryPaytran等退化按pid/orderId查空列表), 其余任何值不触碰——真脏数据照常走转换失败链路
 * 留给global input兜底, 不做静默吞错。
 *
 * 扩展方式: 字面量清单 ARTIFACT_VALUES 增删即可(ERP无数值/文本字段合法接收这些字面量的场景)。
 */
public final class ParamSanitizer {

	/** JS序列化产物字面量清单 */
	private static final Set<String> ARTIFACT_VALUES = new HashSet<String>(Arrays.asList("undefined", "NaN"));

	private ParamSanitizer() {
	}

	/**
	 * 剔除参数值恰为产物字面量的参数键。
	 *
	 * @param parameters Struts已打包参数(ActionContext.getParameters()), 可为null
	 * @return 被剔除的参数名; 未剔除任何参数返回null(调用方免日志)
	 */
	public static Set<String> dropArtifactParams(HttpParameters parameters) {

		if (parameters == null) return null;

		Set<String> dropped = null;

		for (Map.Entry<String, Parameter> entry : parameters.entrySet()) {

			for (String value : entry.getValue().getMultipleValues()) {

				if (ARTIFACT_VALUES.contains(value)) {

					if (dropped == null) dropped = new HashSet<String>();

					dropped.add(entry.getKey());
					break;
				}
			}
		}

		if (dropped != null) parameters.remove(dropped);

		return dropped;
	}

}

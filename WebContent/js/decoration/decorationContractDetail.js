jQuery(function($) {

    var detail = {
        dcid: params.data.decorationContract != null ? params.data.decorationContract.dcid : null,
    };

    // 键→中文名映射(来源=Temp1-4模板form-group内label提取固化 + 封面/签名区/派生键手工补), 未命中显示原键
    var keyMap = {
        "con-customer-name": "甲方",
        "con-customer-phone": "联系电话",
        "con-customer-ident": "身份证号",
        "con-customer-email": "邮箱",
        "con-customer-wechat": "微信",
        "con-company-name": "乙方",
        "con-company-phone": "公司电话",
        "con-province-name": "施工地址(省)",
        "con-city-name": "施工地址(市)",
        "con-proper-name": "施工地址(区)",
        "con-village-name": "楼盘名称",
        "con-housenumber": "门牌号",
        "con-buildarea": "面积",
        "con-housetype": "房屋类型",
        "con-work-type": "承揽形式",
        "con-work-model": "承揽模式",
        "con-contract-total": "合同总额",
        "con-contract-stotal": "基础工程应付额",
        "con-contract-rtotal": "基础工程实付额",
        "con-activity-name": "优惠活动",
        "con-design-money": "设计费",
        "con-design-money-comment": "设计费备注",
        "con-payment-first": "首付款",
        "con-payment-first-comment": "首付款备注",
        "con-payment-second": "首付二期款",
        "con-payment-third": "二期款",
        "con-payment-third-comment": "二期款备注",
        "con-payment-final": "尾款",
        "con-payment-final-comment": "尾款备注",
        "con-work-number": "工期(天)",
        "con-work-year": "开工时间(年)",
        "con-work-month": "开工时间(月)",
        "con-work-day": "开工时间(日)",
        "con-bank-man": "收款姓名",
        "con-bank-no": "收款卡号",
        "con-bank-name": "开户行",
        "con-bank-phone": "收款电话",
        "con-agent-name": "甲方代理人",
        "con-agent-phone": "代理人电话",
        "con-agent-ident": "代理人身份证号",
        "con-design-rmoney": "实收设计费",
        "con-designer-name": "设计师",
        "con-designer-phone": "设计师电话",
        "con-markup-one": "说明(一)",
        "con-markup-two": "说明(二)",
        "con-markup-thr": "说明(三)",
        "con-material-total": "代理装饰材料金额",
        "con-quotation-total": "预算报价金额",
        "con-quotation-total-undis": "工程直接费",
        "con-manage-total": "工程管理费",
        "con-service-total": "服务费",
        "con-sign-year": "签署年",
        "con-sign-month": "签署月",
        "con-sign-day": "签署日",
        "con-design-money1": "设计费(数值)",
        "con-activity-name1": "优惠活动(备用)",
        "con-contract-total-cn": "合同总额(大写)",
        "con-contract-stotal-cn": "基础工程应付额(大写)",
        "con-contract-rtotal-cn": "基础工程实付额(大写)",
        "con-design-money-cn": "设计费(大写)",
        "cov-orderId": "装修单号(封面)",
        "cov-customer-name": "客户姓名(封面)",
        "cov-customer-phone": "联系电话(封面)",
        "cov-buildarea": "建筑面积(封面)",
        "cov-address": "楼盘地址(封面)",
        "cov-designer-name": "设计师(封面)",
        "cov-designer-phone": "设计师电话(封面)",
        "cov-sign-year": "签署年(封面)",
        "cov-sign-month": "签署月(封面)",
        "cov-sign-day": "签署日(封面)",
        "sin-customer-name": "甲方(签名区)",
        "sin-customer-phone": "联系电话(签名区)",
        "sin-customer-ident": "身份证号(签名区)"
    };

    detail.backBtn = com.focusPage("#detailBackBtn").on("click", function() {
        com.closePopup();
    });

    com.post(api.decoration.queryDecorationContractDetailByDcid, {
        "decorationContract.dcid": detail.dcid
    }, function(res) {

        var contractDetail = res.decorationContractDetail;

        // 存量合同(留档上线前生成)无记录
        if (!contractDetail || contractDetail.dcid == null) {
            com.focusPage("#detailDataList").html("<div style='color: #999; padding: 20px;'>该合同生成于留档功能上线前, 暂无注入数据</div>");
            com.focusPage("#detailTableBox").hide();
            return false;
        }

        var metaText = "生成时间: " + (contractDetail.createTime || "无");

        // ---------- 键值区(按键名排序, 中文映射未命中显示原键) ----------

        var $dataWrap = com.focusPage("#detailDataList").html(null);

        if (contractDetail.dataContent) {

            var dataContent = {};
            try {
                dataContent = JSON.parse(contractDetail.dataContent);
            } catch (e) {
                dataContent = {};
            }

            var keys = Object.keys(dataContent).sort();

            var $row = $('<div></div>').addClass("row");

            $.each(keys, function(i, key) {

                var value = dataContent[key];

                var $item = $('<div></div>').addClass("col-md-6").css({ "padding": "4px 12px", "border-bottom": "1px dashed #e5e5e5" }).appendTo($row);
                $('<label></label>').css({ "color": "#333", "font-weight": "bold", "margin": "0" }).text((keyMap[key] || key) + ": ").appendTo($item);
                $('<span></span>').css({ "color": "#666", "white-space": "pre-wrap", "word-break": "break-all" }).text(value == null || value === "" ? "-" : String(value)).appendTo($item);
            });

            $row.appendTo($dataWrap);
        } else {
            $('<div></div>').css({ "color": "#999", "padding": "8px 0" }).text("无键值数据").appendTo($dataWrap);
        }

        // ---------- 表格区(家装项目列表快照, 一次全渲染) ----------

        var $tableWrap = com.focusPage("#detailTableWrap").html(null);

        if (contractDetail.tableContent) {

            var tableContent = {};
            try {
                tableContent = JSON.parse(contractDetail.tableContent);
            } catch (e) {
                tableContent = {};
            }

            var headers = tableContent.headers || [];
            var datas = tableContent.datas || [];

            if (headers.length == 0) {
                com.focusPage("#detailTableBox").hide();
            } else {

                com.focusPage("#detailTableTitle").text(tableContent.keyword || "项目列表" + (datas.length ? " (" + datas.length + "行)" : ""));

                var $table = $('<table></table>').addClass("table table-striped table-bordered table-hover").css({ "margin": "0", "font-size": "12px" });
                var $thead = $('<thead></thead>').appendTo($table);
                var $headTr = $('<tr></tr>').appendTo($thead);

                $.each(headers, function(i, h) {
                    $('<th></th>').text(h).appendTo($headTr);
                });

                var $tbody = $('<tbody></tbody>').appendTo($table);

                $.each(datas, function(i, row) {

                    var $tr = $('<tr></tr>').appendTo($tbody);

                    $.each(headers, function(j, h) {
                        var cell = row[j] == null ? "" : row[j];
                        var $td = $('<td></td>').text(String(cell)).appendTo($tr);
                        // 工艺说明等长文本列左对齐换行, 其余居中
                        if (j != 0) $td.css("text-align", String(cell).length > 12 ? "left" : "center");
                        else $td.css("text-align", "center");
                    });
                });

                $table.appendTo($tableWrap);
            }
        } else {
            com.focusPage("#detailTableBox").hide();
        }

        com.focusPage("#detailMetaInfo").text(metaText);

    }, null, false);
});

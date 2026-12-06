/**
 * 定额拆单视图: 右侧按功能区分区(参照selectionPart左右对应布局), 每行左=报价项/拓展项/增减项, 右=该项对应的定额工费/材料/工时, 支持行内修改数量.
 * 对应关系: 定额明细 type(0报价/1拓展/2增减) + quoteld(qfaiId/eiid/ariId) 对应左侧来源行; areald=功能区qfaId;
 *           type=3(定额附加)或找不到来源行的明细, 归入所在功能区末尾"定额附加"行; 功能区外(areald=0等)归"附加项"区.
 * 数据链: queryQuotationFunctionAreaByQuotationId(区骨架+报价项) + queryExtensionByOrderId/queryExtensionItemByEid(拓展项)
 *         + queryAddReduceByOrderId/queryAddReduceItemByAddReduceId(增减项) + queryNormxxxItem(明细, 已滤禁用行)
 * 写链: updateNormriceItemForNum / updateNormoodItemForNum / updateNormtimeItemForNum (数量千倍换算走 tranargs)
 * 拆单锁: 进入本页即调 splitNormtion 置 normtion.split=1, 之后 makeNormtion 不再覆盖已有定额行(整单重算拒绝, 已有来源跳过, 新拓展/增减照常生成);
 *         回退拆单(unsplitNormtion, 强权限)后才可重新按基础数据生成.
 *       工费项(type=3)已确认行改数量后端自动回退待确认重走确认流.
 */
var NormtionSplit = (function () {

    var split = {
        quotationId: null,
        orderid: null,
        historyPage: null,

        areas: [],          // 功能区骨架(含报价项 quotationFunctionAreaItems)
        sources: [],        // 左侧来源行: {key, areaId, src, name, unit, num, workType}
        riceItems: [],      // 工费明细(INIT全型 + type=3已确认)
        oodItems: [],       // 材料明细(INIT全型)
        timeItems: [],      // 工时明细(INIT全型)
    };

    // 来源标签: 报价/拓展(增)/拓展(减)/增项/减项
    var SRC = {
        quotation: { text: "报价", clazz: "" },
        extAdd: { text: "拓展+", clazz: "ext" },
        extMinus: { text: "拓展-", clazz: "ext" },
        arAdd: { text: "增项", clazz: "ar" },
        arMinus: { text: "减项", clazz: "ar" },
        quota: { text: "定额附加", clazz: "quota" }
    };

    // 来源类型文案: normoodItem/normriceItem 走后端常量字典, normtimeItem 字典无此clazz用裸映射
    function riceTypeNames() {
        var c = constant.quotation().normriceItem;
        return { normtype: { 1: "附加" }, type: c.type.keys };
    }

    function oodTypeNames() {
        var c = constant.quotation().normoodItem;
        return { normtype: c.normtype.keys, type: c.type.keys };
    }

    function timeTypeNames() {
        return { normtype: { 1: "附加" }, type: { 0: "报价", 1: "拓展", 2: "增减", 3: "定额" } };
    }

    // atttype!=0 为扣减行, 数值前加负号提示
    function signed(v, text) {
        return v.atttype == "0" ? text : '<span class="ns-minus">-' + text + '</span>';
    }

    var painter = {

        // 区容器: widget-box(支持展开/收起), 表头一行: 左来源项 | 右定额项
        createAreaDomain: function (area) {

            var $domain = $('<div></div>').addClass('widget-box transparent').css({ "margin-bottom": "16px" });

            var $dhead = $('<div></div>').addClass('widget-header');
            var $dname = $('<h5></h5>').append($('<em></em>').text(area.em || '')).append('  ').append($('<strong></strong>').text(area.title || ''));
            var $dtoolbar = $('<div></div>').addClass('widget-toolbar no-border');
            var $btnFold = $('<a></a>').attr({ "href": "javascript:void(0)", "data-action": "collapse" }).css({ "padding-left": "5px" }).append('<i class="bigger-125 icon-chevron-up"></i>');
            $dtoolbar.append($btnFold);
            $dhead.append($dname).append($dtoolbar);

            var $dbody = $('<div></div>').addClass('widget-body');
            var $main = $('<div></div>').addClass('widget-body-inner');

            var $cols = $('<div></div>').addClass('ns-cols');
            $('<div></div>').addClass('ns-left').text('报价项 / 拓展项 / 增减项').appendTo($cols);
            $('<div></div>').addClass('ns-right').text('定额工费 / 材料 / 工时').appendTo($cols);
            $main.append($cols);

            $dbody.append($main);
            $domain.append($dhead).append($dbody);

            return { $domain: $domain, $body: $main };
        },

        // 一行: 左来源项, 右对应定额明细
        createRow: function (source, norms) {

            var $row = $('<div></div>').addClass('ns-row').attr('data-key', source.key);

            var $left = $('<div></div>').addClass('ns-left').appendTo($row);
            var src = SRC[source.src];

            $('<div></div>').append($('<span></span>').addClass('ns-src ' + src.clazz).text(src.text)).append($('<span></span>').addClass('ns-name').text(source.name || '')).appendTo($left);

            if (source.src != 'quota') {
                var $sub = $('<div></div>').addClass('ns-sub').appendTo($left);
                $('<span></span>').text('数量: ' + (source.num == null ? '-' : source.num) + ' ' + (source.unit || '')).appendTo($sub);
                if (source.workType) $('<span></span>').text(source.workType).appendTo($sub);
            }

            var $right = $('<div></div>').addClass('ns-right').appendTo($row);

            if (!norms.rice.length && !norms.ood.length && !norms.time.length) {
                $('<div></div>').addClass('ns-line ns-muted').text('无定额').appendTo($right);
            }

            $.each(norms.rice, function (i, v) { $right.append(painter.riceLine(v)); });
            $.each(norms.ood, function (i, v) { $right.append(painter.oodLine(v)); });
            $.each(norms.time, function (i, v) { $right.append(painter.timeLine(v)); });

            return $row;
        },

        // 工费: 节点(名称) 单位 单价 × 数量(可改) = 金额 来源 (确认状态暂不显示)
        riceLine: function (v) {

            var num = parseFloat(v.trannum == '0' ? 1 : v.num);
            var trannum = parseFloat(v.trannum == '0' ? 1 : v.trannum);
            var salary = parseFloat(v.salary);

            var names = riceTypeNames();
            var _typeName = v.normtype == 1 ? names.normtype[1] : (names.type[v.type] || "-");

            var _title = v.constructionNode ? v.constructionNode.name : "";
            if (v.name && v.name != _title) _title = _title + " (" + v.name + ")";

            var $line = $('<div></div>').addClass('ns-line').attr({ "data-npiid": v.npiid });

            $line.append('<span><i class="ns-kind rice">工费</i></span>');
            $('<span></span>').addClass('ns-lname').text(_title).appendTo($line);
            $('<span></span>').text('单价 ' + salary + (v.unit ? '/' + v.unit : '')).appendTo($line);
            $line.append(painter.numInput(v.num, { api: api.quotation.updateNormriceItemForNum, idKey: "npiid", id: v.npiid, paramKey: "normriceItem", quota: v.type == 3 && v.status == 2 }));
            $('<span></span>').html('金额 ' + signed(v, utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, num), salary)))).appendTo($line);
            $('<span></span>').addClass('ns-muted').text(_typeName).appendTo($line);

            return $line;
        },

        // 材料: 定材 定额数量(可改)+定额单位 库房数量(可改)+库房单位 来源
        oodLine: function (v) {

            var names = oodTypeNames();
            var _typeName = v.normtype == 1 ? names.normtype[1] : (names.type[v.type] || "-");

            var $line = $('<div></div>').addClass('ns-line').attr({ "data-ngiid": v.ngiid });

            $line.append('<span><i class="ns-kind ood">材料</i></span>');
            $('<span></span>').addClass('ns-lname').html($('<span></span>').text(v.noods ? v.noods.name : '').html() + (v.atttype == "0" ? '' : ' <span class="ns-minus">(扣减)</span>')).appendTo($line);
            $('<span></span>').text('定额').appendTo($line);
            $line.append(painter.oodNumInput(v.normnum, v, "normnum"));
            $('<span></span>').text(v.normunit || '').appendTo($line);
            $('<span></span>').text('库房').appendTo($line);
            $line.append(painter.oodNumInput(v.storenum, v, "storenum"));
            $('<span></span>').text(v.storeunit || '').appendTo($line);
            $('<span></span>').addClass('ns-muted').text(_typeName).appendTo($line);

            return $line;
        },

        // 工时: 节点 工时天数 × 数量(可改) = 总额 来源
        timeLine: function (v) {

            var num = parseFloat(v.trannum == '0' ? 1 : v.num);
            var trannum = parseFloat(v.trannum == '0' ? 1 : v.trannum);
            var workdays = parseFloat(v.workdays);

            var names = timeTypeNames();
            var _typeName = v.normtype == 1 ? names.normtype[1] : (names.type[v.type] || "-");

            var $line = $('<div></div>').addClass('ns-line').attr({ "data-ntiid": v.ntiid });

            $line.append('<span><i class="ns-kind time">工时</i></span>');
            $('<span></span>').addClass('ns-lname').text(v.constructionNode ? v.constructionNode.name : "").appendTo($line);
            $('<span></span>').text(workdays + ' 天' + (v.unit ? '/' + v.unit : '')).appendTo($line);
            $line.append(painter.numInput(v.num, { api: api.quotation.updateNormtimeItemForNum, idKey: "ntiid", id: v.ntiid, paramKey: "normtimeItem" }));
            $('<span></span>').html('总额 ' + signed(v, utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, num), workdays)))).appendTo($line);
            $('<span></span>').addClass('ns-muted').text(_typeName).appendTo($line);

            return $line;
        },

        // 输入框通用: 失焦/回车提交, 非数字还原, 未变化不提交
        bindCommit: function ($input, value, submit) {

            $input.on('blur', function () {

                var val = $input.val();

                if (val === "" || isNaN(val)) {
                    $input.val(value);
                    return;
                }

                if (parseFloat(val) == parseFloat(value)) {
                    return;
                }

                submit(val);

            }).on('keydown', function (e) {
                if (e.keyCode == 13) { $input.blur(); }
            });
        },

        // 材料数量: normnum/storenum 双输入成对提交(各自独立修改, 提交携带另一格当前值)
        oodNumInput: function (value, v, field) {

            var $span = $('<span></span>');
            var $input = $('<input type="text">').addClass('v_float').attr("data-field", field).val(value).appendTo($span);

            painter.bindCommit($input, value, function (val) {

                var otherField = field == "normnum" ? "storenum" : "normnum";
                var $other = $input.parents('.ns-line').find('input[data-field="' + otherField + '"]');

                com.post(api.quotation.updateNormoodItemForNum, {
                    "normoodItem.ngiid": v.ngiid,
                    "normoodItem.normnum": field == "normnum" ? val : $other.val(),
                    "normoodItem.storenum": field == "storenum" ? val : $other.val()
                }, function (res) {
                    com.showAlert(com.info, "数量已更新");
                    reload();
                });
            });

            return $span;
        },

        // 工费/工时数量
        numInput: function (value, opt) {

            var $span = $('<span></span>').append('× ');
            var $input = $('<input type="text">').addClass('v_float').val(value).appendTo($span);

            painter.bindCommit($input, value, function (val) {

                var _param = {};
                _param[opt.paramKey + "." + opt.idKey] = opt.id;
                _param[opt.paramKey + ".num"] = val;

                com.post(opt.api, _param, function (res) {

                    com.showAlert(com.info, "数量已更新");

                    if (opt.quota) {
                        com.showAlert(com.warning, "已确认附加项数量变更, 状态已回退待确认");
                    }

                    reload();
                });
            });

            return $span;
        }
    };

    // 工费项全集 = INIT全型 + type=3的INIT/CONFIRMED(queryNormriceItemByType), 按npiid去重
    function mergeRiceItems(initItems, quotaItems) {

        var merged = [];
        var exists = {};

        $.each(initItems, function (i, v) {
            if (!exists[v.npiid]) { exists[v.npiid] = true; merged.push(v); }
        });

        $.each(quotaItems, function (i, v) {
            if (!exists[v.npiid]) { exists[v.npiid] = true; merged.push(v); }
        });

        return merged;
    }

    // 左侧来源行: 报价项 + 拓展项 + 增减项(只取计价行 subtype 0工程/1主材, 口径同 selectionPart), key=定额type-来源行id
    function loadSources() {

        var sources = [];
        // 跳过非计价行: 原写成 subtype==0||1 即跳过, 恰好把全部计价行滤掉, 左侧无项目、定额全落"未对应报价项"
        var skip = function (v) { return v.subtype != 0 && v.subtype != 1; };

        $.each(split.areas, function (i, area) {
            $.each(area.quotationFunctionAreaItems || [], function (j, v) {
                if (skip(v)) return true;
                sources.push({ key: "0-" + v.qfaiId, areaId: area.qfaId, src: "quotation", name: v.itemName, unit: v.measurementUnit, num: v.num, workType: v.workType });
            });
        });

        com.post(api.quotation.queryExtensionByOrderId, { 'extension.orderId': split.orderid }, function (res) {

            $.each(res.extensions || [], function (i, ext) {

                var src = ext.type == constant.quotation().extension.TYPE_ADD_INT ? "extAdd" : "extMinus";

                com.post(api.quotation.queryExtensionItemByEid, { 'extensionItem.eid': ext.eid }, function (res2) {
                    $.each(res2.extensionItems || [], function (j, v) {
                        if (skip(v)) return true;
                        sources.push({ key: "1-" + v.eiid, areaId: v.quotationFunctionAreaId, src: src, name: v.itemName, unit: v.measurementUnit, num: v.num, workType: v.workType });
                    });
                }, null, false);
            });
        }, null, false);

        com.post(api.quotation.queryAddReduceByOrderId, { 'addReduce.orderId': split.orderid }, function (res) {

            $.each(res.addReduces || [], function (i, ar) {

                var src = ar.type == constant.quotation().addreduce.TYPE_ADD_INT ? "arAdd" : "arMinus";

                com.post(api.quotation.queryAddReduceItemByAddReduceId, { 'addReduce.arId': ar.arId }, function (res2) {
                    $.each(res2.addReduceItems || [], function (j, v) {
                        if (skip(v)) return true;
                        sources.push({ key: "2-" + v.ariId, areaId: v.quotationFunctionAreaId, src: src, name: v.itemName, unit: v.measurementUnit, num: v.num, workType: v.workType });
                    });
                }, null, false);
            });
        }, null, false);

        split.sources = sources;
    }

    function render() {

        var areaIds = {};
        $.each(split.areas, function (i, a) { areaIds[a.qfaId] = true; });

        var EXTRA = "extra";
        var areaOf = function (id) { return areaIds[id] ? id : EXTRA; };

        // 来源行按区归集; key → 来源行
        var rowsByArea = {};
        var sourceByKey = {};

        $.each(split.sources, function (i, s) {
            s.norms = { rice: [], ood: [], time: [] };
            sourceByKey[s.key] = s;
            (rowsByArea[areaOf(s.areaId)] = rowsByArea[areaOf(s.areaId)] || []).push(s);
        });

        // 明细挂到来源行; 找不到来源行(含type=3)的挂到所在区的"定额附加"行
        var quotaByArea = {};

        var attach = function (items, kind) {
            $.each(items, function (i, v) {

                var s = v.type != 3 ? sourceByKey[v.type + "-" + v.quoteld] : null;

                if (!s) {
                    var aid = areaOf(v.areald);
                    s = quotaByArea[aid] = quotaByArea[aid] || { key: "quota-" + aid, src: "quota", name: "未对应报价项的定额", norms: { rice: [], ood: [], time: [] } };
                }

                s.norms[kind].push(v);
            });
        };

        attach(split.riceItems, "rice");
        attach(split.oodItems, "ood");
        attach(split.timeItems, "time");

        var $box = com.focusPage('#normSplitBox').html('');

        var paintArea = function (title, em, aid) {

            var rows = (rowsByArea[aid] || []).slice();
            if (quotaByArea[aid]) rows.push(quotaByArea[aid]);
            if (!rows.length) return;

            var domain = painter.createAreaDomain({ title: title, em: em });

            $.each(rows, function (i, s) {
                domain.$body.append(painter.createRow(s, s.norms));
            });

            $box.append(domain.$domain);
        };

        $.each(split.areas, function (i, area) {
            paintArea(area.functionAreaName, area.functionAreaOrder, area.qfaId);
        });

        // 附加/未分区块 (areald=0或区外: 页面新增的自定义/字典行, 及区外的拓展/增减项)
        paintArea("附加项", "", EXTRA);

        refreshSummary();
    }

    function refreshSummary() {

        var normnumtotal = 0, storenumtotal = 0, ricetotal = 0, timetotal = 0;
        var rulenodes = {};

        $.each(split.oodItems, function (i, v) {
            normnumtotal = utils.changeThrDecimal(utils.accAdd(normnumtotal, utils.accMul(v.normnum, v.atttype == "0" ? 1 : -1)));
            storenumtotal = utils.changeThrDecimal(utils.accAdd(storenumtotal, utils.accMul(v.storenum, v.atttype == "0" ? 1 : -1)));
        });

        $.each(split.riceItems, function (i, v) {

            var num = parseFloat(v.trannum == '0' ? 1 : v.num);
            var trannum = parseFloat(v.trannum == '0' ? 1 : v.trannum);
            var salary = parseFloat(v.salary);

            var _total = utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, num), salary));

            ricetotal = utils.changeThrDecimal(utils.accAdd(ricetotal, utils.accMul(_total, v.atttype == "0" ? 1 : -1)));

            if (v.constructionNode) {
                var _sort = v.constructionNode.sort;
                rulenodes["#rsn_" + _sort] = utils.changeThrDecimal(utils.accAdd(rulenodes["#rsn_" + _sort] || 0, utils.accMul(_total, v.atttype == "0" ? 1 : -1)));
            }
        });

        $.each(split.timeItems, function (i, v) {

            var num = parseFloat(v.trannum == '0' ? 1 : v.num);
            var trannum = parseFloat(v.trannum == '0' ? 1 : v.trannum);
            var workdays = parseFloat(v.workdays);

            var _total = utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, num), workdays));

            timetotal = utils.changeThrDecimal(utils.accAdd(timetotal, utils.accMul(_total, v.atttype == "0" ? 1 : -1)));
        });

        com.focusPage('#splitNormnumTotal').text(normnumtotal);
        com.focusPage('#splitStorenumTotal').text(storenumtotal);
        com.focusPage('#splitRiceTotal').text(ricetotal);
        com.focusPage('#splitTimeTotal').text(timetotal);

        com.focusPage("#splitRiceNodeList").find(".rsn").each(function (i, e) {
            $(e).text(0);
        });

        $.each(rulenodes, function (k, v) {
            var $node = com.focusPage(k);
            if ($node) $node.text(v);
        });
    }

    function reload() {

        com.post(api.quotation.queryNormriceItem, { "normriceItem.qid": split.quotationId }, function (res) {

            var initItems = res.normriceItems || [];

            com.post(api.quotation.queryNormriceItemByType, { "normriceItem.qid": split.quotationId, "normriceItem.type": 3 }, function (res2) {

                split.riceItems = mergeRiceItems(initItems, res2.normriceItems || []);

                com.post(api.quotation.queryNormoodItem, { "normoodItem.qid": split.quotationId }, function (res3) {

                    split.oodItems = res3.normoodItems || [];

                    com.post(api.quotation.queryNormtimeItem, { "normtimeItem.qid": split.quotationId }, function (res4) {

                        split.timeItems = res4.normtimeItems || [];
                        render();

                    }, null, false);
                }, null, false);
            }, null, false);
        }, null, false);
    }

    return {
        init: function () {

            split.historyPage = params.historyPage;
            split.orderid = params.quotation.orderId;

            split.quotationId = params.quotation.quotation ? params.quotation.quotation.qid : null;

            if (!params.quotation.editFlg || !split.quotationId) {
                com.post(api.quotation.queryQuotationForDefaultByOrderId, {
                    'quotation.orderId': split.orderid
                }, function (res) {
                    split.quotationId = res.quotation.qid;
                }, null, false);
            }

            if (!split.quotationId) {
                com.showAlert(com.warning, "默认报价不存在");
                com.switchPage(split.historyPage);
                return false;
            }

            // 进入拆单页即锁定: 之后不再按基础数据覆盖已有定额行(新拓展/增减单照常生成)
            com.post(api.quotation.splitNormtion, {
                "normtion.qid": split.quotationId
            }, null, null, false);

            com.post(api.decoration.queryDecorationForCommonByOrderId, {
                "decoration.orderId": split.orderid
            }, function (res) {
                com.focusPage('#splitOrderId').text(res.decoration.orderId);
                com.focusPage('#splitAddress').text(res.decoration.house.village.name + " " + res.decoration.house.houseNumber);
                com.focusPage('#splitVersion').text(res.decoration.version.name);
            }, null, false);

            // 工费节点汇总行
            com.post(api.data.queryConstructionNode, {}, function (res) {

                var $nodeList = com.focusPage("#splitRiceNodeList");

                $.each(res.constructionNodes || [], function (i, v) {
                    var $group = $('<div class="form-group"></div>').appendTo($nodeList);
                    $('<label class=" col-md-6 no-padding-right"></label>').text(v.name + "总额").appendTo($group);
                    $('<label class=" col-md-6 no-padding-left rsn"></label>').attr("id", "rsn_" + v.sort).text(0).appendTo($group);
                });

            }, null, false);

            // 区骨架(带报价项 quotationFunctionAreaItems, 供报价项参照区渲染)
            com.post(api.quotation.queryQuotationFunctionAreaByQuotationId, {
                "quotation.qid": split.quotationId
            }, function (res) {

                split.areas = (res.quotationFunctionAreas || []).sort(function (a, b) {
                    return (a.functionAreaOrder || 0) - (b.functionAreaOrder || 0);
                });

                loadSources();

                reload();

            }, null, false);

            com.focusPage('#splitBackBtn').on('click', function () {
                com.showConfirm("当前页面存在重要数据,是否进行当前操作", function () {
                    com.switchPage(split.historyPage);
                    com.closePopover();
                });
            });

            com.focusPage('#splitOpenAreasBtn').on('click', function () {
                com.focusPage('.icon-chevron-down').parent().trigger('click');
            });

            com.focusPage('#splitCloseAreasBtn').on('click', function () {
                com.focusPage('.icon-chevron-up').parents('[data-action="collapse"]').trigger('click');
            });
        }
    };

})();

$(function () {
    NormtionSplit.init();
});

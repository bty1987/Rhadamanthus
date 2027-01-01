/**
 * 定额拆单视图: 右侧按功能区分区(参照selectionPart左右对应布局), 每行左=报价项/拓展项/增减项, 右=该项对应的定额工费/材料/工时, 支持行内修改数量.
 * 对应关系: 定额明细 type(0报价/1拓展/2增减) + quoteld(qfaiId/eiid/ariId) 对应左侧来源行; areald=功能区qfaId;
 *           type=3(定额附加)或找不到来源行的明细, 归入所在功能区末尾"定额附加"行; 功能区外(areald=0等)归"附加项"区.
 * 数据链: queryQuotationFunctionAreaByQuotationId(区骨架+报价项) + queryExtensionByOrderId/queryExtensionItemByEid(拓展项)
 *         + queryAddReduceByOrderId/queryAddReduceItemByAddReduceId(增减项) + queryNormxxxItem(明细, 已滤禁用行)
 * 写链: updateNormriceItemForNum / updateNormoodItemForNum / updateNormtimeItemForNum (数量千倍换算走 tranargs)
 * 拆单锁: 进入本页即调 splitNormtion 置 normtion.split=1, 之后手动更新(makeNormtion 及工费/材料/工时三个单项接口)只刷新非工程量内容, 保留数量与确认状态;
 *         放线/付款等自动入口仍跳过已有来源, 新拓展/增减照常生成; 回退拆单(unsplitNormtion, 强权限)后才会按基础数据重算数量.
 *       工费项(type=3)已确认行改数量后端自动回退待确认重走确认流.
 */
var NormtionSplit = (function () {

    // 行内"添加定额"预锁归属(rowAddOwn 非空时提交优先于下拉): 行按钮置值, 附加区入口清空
    var rowAddOwn = null;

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

    // 附加项(type=3)确认状态: 0待确认/2已确认/3已驳回(与 normriceItem 页字典一致)
    var QUOTA_STATUS = {
        0: { name: "待确认", clazz: "ns-wait" },
        1: { name: "已禁用", clazz: "ns-locked" },
        2: { name: "已确认", clazz: "ns-ok" },
        3: { name: "已驳回", clazz: "ns-reject" }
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
        var c = constant.quotation().normtimeItem;
        return { normtype: c.normtype.keys, type: c.type.keys };
    }

    // atttype!=0 为扣减行, 数值前加负号提示
    function signed(v, text) {
        return v.atttype == "0" ? text : '<span class="ns-minus">-' + text + '</span>';
    }

    // 受定额单锁定管控的明细: 报价(0)/拓展(1); 增减与定额附加项锁定后仍可操作
    function lockClazz(v) {
        return v.type == 0 || v.type == 1 ? 'ns-line ns-lockable' : 'ns-line';
    }

    var painter = {

        // 区容器: widget-box(支持展开/收起), 表头一行: 左来源项 | 右定额项
        createAreaDomain: function (area) {

            var $domain = $('<div></div>').addClass('widget-box transparent').css({ "margin-bottom": "16px" });

            var $dhead = $('<div></div>').addClass('widget-header');
            var $dname = $('<h5></h5>').append($('<em></em>').text(area.em || '')).append('  ').append($('<strong></strong>').text(area.title || ''));
            var $dtoolbar = $('<div></div>').addClass('widget-toolbar no-border');

            // 功能区确认(仅真实功能区, 附加项区不提供): 区内全部来源项目定额明细批量确认
            if (area.aid != 'extra') {
                $('<button type="button"></button>').addClass('btn btn-minier btn-primary btn-confirm-area').text('功能区确认').attr({ 'data-areaId': area.aid, 'data-areaName': area.title || '' }).css({ "margin-right": "4px" }).appendTo($dtoolbar);
            } else {
                // 附加项区: 自定义附加材料/自定义工费添加(不关联报价项目, type=3 待确认)
                $('<button type="button"></button>').addClass('btn btn-minier btn-yellow btn-add-quota-rice').text('添加工费').css({ "margin-right": "4px" }).appendTo($dtoolbar);
                $('<button type="button"></button>').addClass('btn btn-minier btn-yellow btn-add-quota-ood').text('添加材料').css({ "margin-right": "4px" }).appendTo($dtoolbar);
                $('<button type="button"></button>').addClass('btn btn-minier btn-yellow btn-add-quota-time').text('添加工时').css({ "margin-right": "4px" }).appendTo($dtoolbar);
            }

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

            var $title = $('<div></div>').append($('<span></span>').addClass('ns-src ' + src.clazz).text(src.text)).append($('<span></span>').addClass('ns-name').text(source.name || '')).appendTo($left);

            if (source.src != 'quota') {

                var $sub = $('<div></div>').addClass('ns-sub').appendTo($left);
                $('<span></span>').text('数量: ' + (source.num == null ? '-' : source.num) + ' ' + (source.unit || '')).appendTo($sub);
                if (source.workType) $('<span></span>').text(source.workType).appendTo($sub);

                // 项目确认: 有定额明细的来源行显示确认状态/按钮(全组 CONFIRMED=已确认锁定, 有 INIT=待确认)
                var hasNorm = norms.rice.length + norms.ood.length + norms.time.length > 0;
                var hasInit = norms.rice.concat(norms.ood, norms.time).some(function (v) { return v.status == 0; });

                if (hasNorm) {
                    // 来源行仅聚合展示确认状态(行级确认按钮已移至定额明细行)
                    var $act = $('<div></div>').addClass('ns-confirm').appendTo($left);
                    $('<span></span>').addClass(hasInit ? 'ns-badge ns-wait' : 'ns-badge ns-ok').text(hasInit ? '待确认' : '已确认').appendTo($act);
                }

                // 添加按钮组(2026-12-22 截图反馈): 独立一行放确认状态下方, 归属预锁本行
                var _ownVal = sourceOwnVal(source);

                var $addLine = $('<div></div>').addClass('ns-addbtns').appendTo($left);

                $('<button type="button"></button>').addClass('btn btn-minier btn-yellow btn-row-add').text('+材料').attr({ 'data-own': _ownVal, 'data-kind': 'ood' }).appendTo($addLine);
                $('<button type="button"></button>').addClass('btn btn-minier btn-yellow btn-row-add').text('+工费').attr({ 'data-own': _ownVal, 'data-kind': 'rice' }).appendTo($addLine);
                $('<button type="button"></button>').addClass('btn btn-minier btn-yellow btn-row-add').text('+工时').attr({ 'data-own': _ownVal, 'data-kind': 'time' }).appendTo($addLine);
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

        // 行级确认徽标: INIT=待确认+确认按钮, CONFIRMED=已确认; type=3 附加工费/材料走专属确认/驳回流返回null, 附加工时没有专属流, 同样走行级确认
        confirmBadge: function (kind, id, v) {

            if (v.type == 3 && kind != 'time') return null;

            var $wrap = $('<span></span>').addClass('ns-confirm-item');

            if (v.status == 0) {
                $('<span></span>').addClass('ns-badge ns-wait').text('待确认').appendTo($wrap);
                $('<button type="button"></button>').addClass('btn btn-minier btn-primary btn-confirm-norm').text('确认').attr({ 'data-kind': kind, 'data-id': id }).appendTo($wrap);
            } else if (v.status == 2) {
                $('<span></span>').addClass('ns-badge ns-ok').text('已确认').appendTo($wrap);
            }

            return $wrap;
        },

        // 工费: 节点(名称) 单位 单价 × 数量(可改) = 金额 来源; type=3 附加项带确认状态/确认人/确认驳回操作
        riceLine: function (v) {

            var num = parseFloat(v.trannum == '0' ? 1 : v.num);
            var trannum = parseFloat(v.trannum == '0' ? 1 : v.trannum);
            var salary = parseFloat(v.salary);

            var names = riceTypeNames();
            var _typeName = v.normtype == 1 ? names.normtype[1] : (names.type[v.type] || "-");

            var _title = v.constructionNode ? v.constructionNode.name : "";
            if (v.name && v.name != _title) _title = _title + " (" + v.name + ")";

            var $line = $('<div></div>').addClass(lockClazz(v)).attr({ "data-npiid": v.npiid });

            $line.append('<span><i class="ns-kind rice">工费</i></span>');
            $('<span></span>').addClass('ns-lname').text(_title).appendTo($line);
            $('<span></span>').text('单价 ' + salary + (v.unit ? '/' + v.unit : '')).appendTo($line);
            $line.append(painter.numInput(v.num, { api: api.quotation.updateNormriceItemForNum, idKey: "npiid", id: v.npiid, paramKey: "normriceItem", quota: v.type == 3 && v.status == 2 }));
            $('<span></span>').html('金额 ' + signed(v, utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, num), salary)))).appendTo($line);
            $('<span></span>').addClass('ns-muted').text(_typeName).appendTo($line);

            var $cb = painter.confirmBadge('rice', v.npiid, v);
            if ($cb) $line.append($cb);

            // type=3 定额附加: 确认状态 + 确认人 + 确认/驳回操作(INIT/REJECTED 可确认, CONFIRMED 可驳回)
            if (v.type == 3) {

                var _st = QUOTA_STATUS[v.status] || QUOTA_STATUS[0];
                $('<span></span>').addClass('ns-badge ' + _st.clazz).text(_st.name).appendTo($line);

                if (v.confirmer) $('<span></span>').addClass('ns-muted').text(v.confirmer).appendTo($line);

                var $act = $('<span></span>').addClass('ns-act').appendTo($line);

                if (v.status != 2) {
                    $('<button type="button"></button>').addClass('btn btn-minier btn-primary btn-confirm-quota').text('确认').attr('data-npiid', v.npiid).appendTo($act);
                }

                if (v.status == 2 || v.status == 0) {
                    $('<button type="button"></button>').addClass('btn btn-minier btn-danger btn-reject-quota').text('驳回').attr('data-npiid', v.npiid).appendTo($act);
                }

                // 仅待确认可删除(后端 200063 兜底)
                if (v.status == 0) {
                    $('<button type="button"></button>').addClass('btn btn-minier btn-danger btn-del-quota-rice').text('删除').attr('data-npiid', v.npiid).appendTo($act);
                }
            }

            return $line;
        },

        // 材料: 定材 定额数量(可改)+定额单位 库房数量(可改)+库房单位 来源
        oodLine: function (v) {

            var names = oodTypeNames();
            var _typeName = v.normtype == 1 ? names.normtype[1] : (names.type[v.type] || "-");

            var $line = $('<div></div>').addClass(lockClazz(v)).attr({ "data-ngiid": v.ngiid });

            $line.append('<span><i class="ns-kind ood">材料</i></span>');
            $('<span></span>').addClass('ns-lname').html($('<span></span>').text(v.noods ? v.noods.name : '').html() + (v.atttype == "0" ? '' : ' <span class="ns-minus">(扣减)</span>')).appendTo($line);
            $('<span></span>').text('定额').appendTo($line);
            $line.append(painter.oodNumInput(v.normnum, v, "normnum"));
            $('<span></span>').text(v.normunit || '').appendTo($line);
            $('<span></span>').text('库房').appendTo($line);
            $line.append(painter.oodNumInput(v.storenum, v, "storenum"));
            $('<span></span>').text(v.storeunit || '').appendTo($line);
            $('<span></span>').addClass('ns-muted').text(_typeName).appendTo($line);

            var $cb = painter.confirmBadge('ood', v.ngiid, v);
            if ($cb) $line.append($cb);

            // type=3 附加材料: 确认状态 + 确认人 + 确认/驳回/删除操作(确认后计入辅料量, 删除须不低于已申请量)
            if (v.type == 3) {

                var _st = QUOTA_STATUS[v.status] || QUOTA_STATUS[0];
                $('<span></span>').addClass('ns-badge ' + _st.clazz).text(_st.name).appendTo($line);

                if (v.confirmer) $('<span></span>').addClass('ns-muted').text(v.confirmer).appendTo($line);

                var $act = $('<span></span>').addClass('ns-act').appendTo($line);

                if (v.status != 2) {
                    $('<button type="button"></button>').addClass('btn btn-minier btn-primary btn-confirm-quota-ood').text('确认').attr('data-ngiid', v.ngiid).appendTo($act);
                }

                if (v.status == 2 || v.status == 0) {
                    $('<button type="button"></button>').addClass('btn btn-minier btn-danger btn-reject-quota-ood').text('驳回').attr('data-ngiid', v.ngiid).appendTo($act);
                }

                if (v.status == 0 || v.status == 3) {
                    $('<button type="button"></button>').addClass('btn btn-minier btn-danger btn-del-quota-ood').text('删除').attr('data-ngiid', v.ngiid).appendTo($act);
                }
            }

            return $line;
        },

        // 工时: 节点 工时天数 × 数量(可改) = 总额 来源
        timeLine: function (v) {

            var num = parseFloat(v.trannum == '0' ? 1 : v.num);
            var trannum = parseFloat(v.trannum == '0' ? 1 : v.trannum);
            var workdays = parseFloat(v.workdays);

            var names = timeTypeNames();
            var _typeName = v.normtype == 1 ? names.normtype[1] : (names.type[v.type] || "-");

            var $line = $('<div></div>').addClass(lockClazz(v)).attr({ "data-ntiid": v.ntiid });

            $line.append('<span><i class="ns-kind time">工时</i></span>');
            $('<span></span>').addClass('ns-lname').text(v.constructionNode ? v.constructionNode.name : "").appendTo($line);
            $('<span></span>').text(workdays + ' 天' + (v.unit ? '/' + v.unit : '')).appendTo($line);
            $line.append(painter.numInput(v.num, { api: api.quotation.updateNormtimeItemForNum, idKey: "ntiid", id: v.ntiid, paramKey: "normtimeItem" }));
            $('<span></span>').html('总额 ' + signed(v, utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, num), workdays)))).appendTo($line);
            $('<span></span>').addClass('ns-muted').text(_typeName).appendTo($line);

            var $cb = painter.confirmBadge('time', v.ntiid, v);
            if ($cb) $line.append($cb);

            // type=3 附加工时: 仅待确认可删除(后端 200063 兜底)
            if (v.type == 3 && v.status == 0) {
                $('<button type="button"></button>').addClass('btn btn-minier btn-danger btn-del-quota-time').text('删除').attr('data-ntiid', v.ntiid).appendTo($('<span></span>').addClass('ns-act').appendTo($line));
            }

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

                // 定额单已锁定: 报价/拓展明细还原原值, 不提交
                if (com.focusPage('#normSplitBox').hasClass('norm-locked') && $input.parents('.ns-lockable').length) {
                    $input.val(value);
                    com.showAlert(com.warning, "定额单已锁定, 报价/拓展项目不可操作");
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

    // 工费/材料全集 = 待确认/已确认明细 + type=3全状态(含已驳回, queryNorm*ItemByType), 按主键去重
    function mergeItems(initItems, quotaItems, idKey) {

        var merged = [];
        var exists = {};

        $.each(initItems, function (i, v) {
            if (!exists[v[idKey]]) { exists[v[idKey]] = true; merged.push(v); }
        });

        $.each(quotaItems, function (i, v) {
            if (!exists[v[idKey]]) { exists[v[idKey]] = true; merged.push(v); }
        });

        return merged;
    }

    // 左侧来源行: 报价项 + 拓展项 + 增减项(全部显示, 不按 subtype 过滤计价行);
    // 与右侧定额明细的对应关系 = 明细.type(0报价/1拓展/2增减) + 明细.quoteld(来源行id: qfaiId/eiid/ariId) + 明细.areald(功能区qfaId)
    function loadSources() {

        var sources = [];

        $.each(split.areas, function (i, area) {
            $.each(area.quotationFunctionAreaItems || [], function (j, v) {
                sources.push({ key: "0-" + v.qfaiId, areaId: area.qfaId, src: "quotation", name: v.itemName, unit: v.measurementUnit, num: v.num, workType: v.workType });
            });
        });

        com.post(api.quotation.queryExtensionByOrderId, { 'extension.orderId': split.orderid }, function (res) {

            $.each(res.extensions || [], function (i, ext) {

                var src = ext.type == constant.quotation().extension.TYPE_ADD_INT ? "extAdd" : "extMinus";

                com.post(api.quotation.queryExtensionItemByEid, { 'extensionItem.eid': ext.eid }, function (res2) {
                    $.each(res2.extensionItems || [], function (j, v) {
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
                        sources.push({ key: "2-" + v.ariId, areaId: v.quotationFunctionAreaId, src: src, name: v.itemName, unit: v.measurementUnit, num: v.num, workType: v.workType });
                    });
                }, null, false);
            });
        }, null, false);

        split.sources = sources;
    }

    // type=3自定义行归属的来源行: 明细不存来源类型, 报价/扩展/增减行id可能重号, 用功能区一起判断;
    // 没有areald的优先匹配同样没有功能区的来源行, 再按扩展/增减顺序匹配(历史行只存了quoteld)
    function findQuotaSource(sourceByKey, v) {

        if (!(v.quoteld > 0)) return null;

        var candidates = [sourceByKey["0-" + v.quoteld], sourceByKey["1-" + v.quoteld], sourceByKey["2-" + v.quoteld]];

        for (var i = 0; i < candidates.length; i++) {
            if (candidates[i] && (candidates[i].areaId || 0) == (v.areald || 0)) return candidates[i];
        }

        return candidates[1] || candidates[2] || null;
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

                // type=3自定义行带quoteld归属: 按来源行id+功能区匹配挂组, 匹配不到落所在区附加行
                var s = v.type != 3 ? sourceByKey[v.type + "-" + v.quoteld] : findQuotaSource(sourceByKey, v);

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

        var paintArea = function (title, em, aid, force) {

            var rows = (rowsByArea[aid] || []).slice();
            if (quotaByArea[aid]) rows.push(quotaByArea[aid]);

            // force: 附加项区恒渲染(空区也要显示, "添加材料"入口挂在其toolbar上, 否则首个附加材料永远无入口)
            if (!rows.length && !force) return;

            var domain = painter.createAreaDomain({ title: title, em: em, aid: aid });

            $.each(rows, function (i, s) {
                domain.$body.append(painter.createRow(s, s.norms));
            });

            $box.append(domain.$domain);
        };

        $.each(split.areas, function (i, area) {
            paintArea(area.functionAreaName, area.functionAreaOrder, area.qfaId);
        });

        // 附加/未分区块 (areald=0或区外: 页面新增的自定义/字典行, 及区外的拓展/增减项); 恒渲染=添加材料入口
        paintArea("附加项", "", EXTRA, true);

        buildOwnOptions();

        refreshSummary();
    }

    // 归属下拉选项: 功能区(areald=qfaId)/扩展单(quoteld=eiid)/增减单(quoteld=ariId), render后按当前单据数据刷新
    function buildOwnOptions() {

        var optOwns = ["quotaOodOwnType", "quotaRiceOwnType", "quotaTimeOwnType"];

        $.each(optOwns, function (i, ownId) {

            var $sel = com.focusPage("#" + ownId);

            $sel.find('optgroup[data-own] option').remove();

            $.each(split.areas, function (j, a) {
                $('<option></option>').val("A_" + a.qfaId).text(a.functionAreaName || a.qfaId).appendTo($sel.find('optgroup[data-own="area"]'));
            });

            $.each(split.sources, function (j, s) {

                if (s.src == "extAdd" || s.src == "extMinus") {
                    $('<option></option>').val(sourceOwnVal(s)).text("(扩展) " + (s.name || s.key)).appendTo($sel.find('optgroup[data-own="ext"]'));
                } else if (s.src == "arAdd" || s.src == "arMinus") {
                    $('<option></option>').val(sourceOwnVal(s)).text("(增减) " + (s.name || s.key)).appendTo($sel.find('optgroup[data-own="ar"]'));
                }
            });
        });
    }

    // 来源行归属值: "S_来源行key_功能区id", key=0-qfaiId(报价)/1-eiid(扩展)/2-ariId(增减)
    function sourceOwnVal(source) {
        return "S_" + source.key + "_" + (source.areaId || '');
    }

    // 归属值解析: "A_qfaId"=仅功能区 / "S_key_qfaId"=来源行(quoteld=来源行id, areald=所在功能区), 空=附加项区
    function parseOwn(val) {

        if (!val) return {};

        var p = val.split('_');

        return p[0] == "A" ? { areald: p[1] } : { key: p[1], quoteld: p[1].split('-')[1], areald: p[2] };
    }

    // 添加后的局部更新(2026-12-22): 不整页 reload, 新行追加到对应来源行/附加行末尾+内存数组同步+仅刷新汇总
    // kind: rice/ood/time; v: 后端回传的行VO(含主键/status=0); own: parseOwn结果
    function appendNormLine(kind, v, own) {

        // 1. 内存数组同步(reload/汇总共用数据源)
        if (kind == 'rice') split.riceItems.push(v);
        else if (kind == 'ood') split.oodItems.push(v);
        else split.timeItems.push(v);

        // 2. 归属来源行: 重画该行(左侧确认状态与右侧定额区一起更新)
        var source = own.key ? split.sources.filter(function (s) { return s.key == own.key; })[0] : null;
        var $targetRow = com.focusPage('.ns-row[data-key="' + (source ? source.key : "quota-" + (own.areald || "extra")) + '"]');

        // 目标行不存在(所在区还没有"定额附加"行): 兜底整页重建
        if ($targetRow.length == 0) {
            render();
            return;
        }

        if (source) {
            source.norms[kind].push(v);
            $targetRow.replaceWith(painter.createRow(source, source.norms));
        } else {
            // 3. "定额附加"行: 追加到定额区末尾
            $targetRow.children('.ns-right').append(kind == 'rice' ? painter.riceLine(v) : (kind == 'ood' ? painter.oodLine(v) : painter.timeLine(v)));
        }

        // 4. 仅刷新汇总(不重建页面)
        refreshSummary();
    }

    // 删除后的局部更新: 不整页 reload, 只移除被删明细所在行内容+内存数组同步+刷新汇总
    // kind: rice/ood/time; id: 明细主键
    function removeNormLine(kind, id) {

        var idKey = { rice: "npiid", ood: "ngiid", time: "ntiid" }[kind];
        var remain = function (v) { return v[idKey] != id; };

        // 1. 内存数组同步
        if (kind == 'rice') split.riceItems = split.riceItems.filter(remain);
        else if (kind == 'ood') split.oodItems = split.oodItems.filter(remain);
        else split.timeItems = split.timeItems.filter(remain);

        var $line = com.focusPage('#normSplitBox').find('.ns-line[data-' + idKey + '="' + id + '"]');
        var $row = $line.closest('.ns-row');

        var source = split.sources.filter(function (s) { return s.key == $row.attr('data-key'); })[0];

        if (source) {
            // 2. 来源行: 重画该行(左侧确认状态与右侧定额区一起更新)
            source.norms[kind] = source.norms[kind].filter(remain);
            $row.replaceWith(painter.createRow(source, source.norms));
        } else {

            // 3. "定额附加"行: 移除明细, 删空后移除该行; 功能区因此没有内容时一并移除(附加项区保留添加入口)
            $line.remove();

            if ($row.find('.ns-line').length == 0) {

                var $domain = $row.closest('.widget-box');

                $row.remove();

                if ($domain.find('.ns-row').length == 0 && $domain.find('.btn-confirm-area').length > 0) $domain.remove();
            }
        }

        // 4. 仅刷新汇总(不重建页面)
        refreshSummary();
    }

    function refreshSummary() {

        // 汇总口径(2026-12-22 拍板): 仅已确认(status=2)计入主数, 待确认(status=0)括号内附注; 已驳回(3)不计
        var normnumtotal = 0, normnumwait = 0, storenumtotal = 0, storenumwait = 0;
        var ricetotal = 0, ricewait = 0, timetotal = 0, timewait = 0;
        var rulenodes = {};
        var rulenodesWait = {};

        // 附加项汇总(type=3)与定材聚合(2026-12-22): 定材行按 nid 聚合定额量, 确认/待确认分桶
        var quotaOodNorm = 0, quotaOodNormWait = 0, quotaRice = 0, quotaRiceWait = 0, quotaTime = 0, quotaTimeWait = 0;
        var noodsMap = {};

        var _dir = function (v) { return v.atttype == "0" ? 1 : -1; };

        $.each(split.oodItems, function (i, v) {

            if (v.status == 3) return; // 已驳回不计入

            var bucket = v.status == 2 ? 'main' : 'wait';

            // 附加材料(type=3)单独计入附加项汇总
            if (v.type == 3) {
                if (bucket == 'main') {
                    quotaOodNorm = utils.changeThrDecimal(utils.accAdd(quotaOodNorm, utils.accMul(v.normnum, _dir(v))));
                } else {
                    quotaOodNormWait = utils.changeThrDecimal(utils.accAdd(quotaOodNormWait, utils.accMul(v.normnum, _dir(v))));
                }
            }

            // 定材角度聚合(全部材料行, 按 nid): 定额量确认/待确认分桶
            var nid = v.noods ? v.noods.nid : null;
            if (nid) {
                var n = noodsMap[nid] = noodsMap[nid] || { name: v.noods.name, unit: v.normunit || '', ok: 0, wait: 0 };
                n[bucket == 'main' ? 'ok' : 'wait'] = utils.changeThrDecimal(utils.accAdd(n[bucket == 'main' ? 'ok' : 'wait'], utils.accMul(v.normnum, _dir(v))));
            }

            if (bucket == 'main') {
                normnumtotal = utils.changeThrDecimal(utils.accAdd(normnumtotal, utils.accMul(v.normnum, _dir(v))));
                storenumtotal = utils.changeThrDecimal(utils.accAdd(storenumtotal, utils.accMul(v.storenum, _dir(v))));
            } else {
                normnumwait = utils.changeThrDecimal(utils.accAdd(normnumwait, utils.accMul(v.normnum, _dir(v))));
                storenumwait = utils.changeThrDecimal(utils.accAdd(storenumwait, utils.accMul(v.storenum, _dir(v))));
            }
        });

        $.each(split.riceItems, function (i, v) {

            if (v.status == 3) return; // 已驳回不计入

            var num = parseFloat(v.trannum == '0' ? 1 : v.num);
            var trannum = parseFloat(v.trannum == '0' ? 1 : v.trannum);
            var salary = parseFloat(v.salary);

            var _total = utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, num), salary));

            // 附加工费(type=3)单独计入附加项汇总
            if (v.type == 3) {
                if (v.status == 2) {
                    quotaRice = utils.changeThrDecimal(utils.accAdd(quotaRice, utils.accMul(_total, _dir(v))));
                } else {
                    quotaRiceWait = utils.changeThrDecimal(utils.accAdd(quotaRiceWait, utils.accMul(_total, _dir(v))));
                }
            }

            if (v.status == 2) {
                ricetotal = utils.changeThrDecimal(utils.accAdd(ricetotal, utils.accMul(_total, _dir(v))));

                if (v.constructionNode) {
                    var _sort = v.constructionNode.sort;
                    rulenodes["#rsn_" + _sort] = utils.changeThrDecimal(utils.accAdd(rulenodes["#rsn_" + _sort] || 0, utils.accMul(_total, _dir(v))));
                }
            } else {
                ricewait = utils.changeThrDecimal(utils.accAdd(ricewait, utils.accMul(_total, _dir(v))));

                if (v.constructionNode) {
                    var _sort = v.constructionNode.sort;
                    rulenodesWait["#rsn_" + _sort] = utils.changeThrDecimal(utils.accAdd(rulenodesWait["#rsn_" + _sort] || 0, utils.accMul(_total, _dir(v))));
                }
            }
        });

        $.each(split.timeItems, function (i, v) {

            if (v.status == 3) return; // 已驳回不计入

            var num = parseFloat(v.trannum == '0' ? 1 : v.num);
            var trannum = parseFloat(v.trannum == '0' ? 1 : v.trannum);
            var workdays = parseFloat(v.workdays);

            var _total = utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, num), workdays));

            // 附加工时(type=3)单独计入附加项汇总
            if (v.type == 3) {
                if (v.status == 2) {
                    quotaTime = utils.changeThrDecimal(utils.accAdd(quotaTime, utils.accMul(_total, _dir(v))));
                } else {
                    quotaTimeWait = utils.changeThrDecimal(utils.accAdd(quotaTimeWait, utils.accMul(_total, _dir(v))));
                }
            }

            if (v.status == 2) {
                timetotal = utils.changeThrDecimal(utils.accAdd(timetotal, utils.accMul(_total, _dir(v))));
            } else {
                timewait = utils.changeThrDecimal(utils.accAdd(timewait, utils.accMul(_total, _dir(v))));
            }
        });

        // 展示口径(拍板): 外面=已确认, 里面括号=待确认; 待确认=0时只显示已确认数
        var _dual = function (ok, wait) { return wait == 0 ? utils.changeThrDecimal(ok) : utils.changeThrDecimal(ok) + '(' + utils.changeThrDecimal(wait) + ')'; };

        com.focusPage('#splitNormnumTotal').text(_dual(normnumtotal, normnumwait));
        com.focusPage('#splitStorenumTotal').text(_dual(storenumtotal, storenumwait));
        com.focusPage('#splitRiceTotal').text(_dual(ricetotal, ricewait));
        com.focusPage('#splitTimeTotal').text(_dual(timetotal, timewait));

        // 附加项三行(确认主数+待确认括号)
        com.focusPage('#splitQuotaOodTotal').text(_dual(quotaOodNorm, quotaOodNormWait));
        com.focusPage('#splitQuotaRiceTotal').text(_dual(quotaRice, quotaRiceWait));
        com.focusPage('#splitQuotaTimeTotal').text(_dual(quotaTime, quotaTimeWait));

        // 定材汇总列表: 按nid聚合行(确认+待确认括号), 无待确认只显主数
        var $noods = com.focusPage("#splitNoodsList").html("");
        var noodsKeys = Object.keys(noodsMap).sort(function (a, b) { return (noodsMap[b].ok + noodsMap[b].wait) - (noodsMap[a].ok + noodsMap[a].wait); });

        $.each(noodsKeys, function (i, nid) {

            var n = noodsMap[nid];

            var $group = $('<div class="form-group"></div>').appendTo($noods);
            $('<label class=" col-md-6 no-padding-right"></label>').attr('title', n.name).css({ "overflow": "hidden", "text-overflow": "ellipsis", "white-space": "nowrap" }).text(n.name).appendTo($group);
            $('<label class=" col-md-6 no-padding-left"></label>').text(n.wait == 0 ? n.ok : n.ok + '(' + n.wait + ')').appendTo($group);
        });

        if (noodsKeys.length == 0) {
            $('<div class="form-group"></div>').append($('<label class="col-md-12 no-padding-left ns-muted"></label>').text("无定材数据")).appendTo($noods);
        }

        com.focusPage("#splitRiceNodeList").find(".rsn").each(function (i, e) {
            $(e).text(0);
        });

        $.each(rulenodes, function (k, v) {
            var $node = com.focusPage(k);
            if ($node) $node.text(rulenodesWait[k] ? v + '(' + rulenodesWait[k] + ')' : v);
        });
    }

    function reload() {

        com.post(api.quotation.queryNormriceItem, { "normriceItem.qid": split.quotationId }, function (res) {

            var initItems = res.normriceItems || [];

            com.post(api.quotation.queryNormriceItemByType, { "normriceItem.qid": split.quotationId, "normriceItem.type": 3 }, function (res2) {

                split.riceItems = mergeItems(initItems, res2.normriceItems || [], "npiid");

                com.post(api.quotation.queryNormoodItem, { "normoodItem.qid": split.quotationId }, function (res3) {

                    var oodItems = res3.normoodItems || [];

                    com.post(api.quotation.queryNormoodItemByType, { "normoodItem.qid": split.quotationId, "normoodItem.type": 3 }, function (res5) {

                        split.oodItems = mergeItems(oodItems, res5.normoodItems || [], "ngiid");

                        com.post(api.quotation.queryNormtimeItem, { "normtimeItem.qid": split.quotationId }, function (res4) {

                            split.timeItems = res4.normtimeItems || [];
                            render();

                        }, null, false);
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

            // 定额单锁定状态: 进入页面即刷新; 锁定后报价/拓展明细的写操作由后端 200185 拦截
            com.post(api.quotation.queryNormtionLockStatus, {
                "normtion.qid": split.quotationId
            }, function (res) {
                renderLockStatus(res.lockStatus);
            }, null, false);

            com.focusPage('#lockNormtionBtn').on('click', function () {

                var locked = com.focusPage('#lockNormtionBtn').data('locked') == 1;

                if (locked) {
                    com.showConfirm("确认解锁定额单？解锁后报价/拓展项目恢复编辑", function () {
                        com.post(api.quotation.unlockNormtion, { "normtion.qid": split.quotationId }, function () {
                            com.showAlert(com.info, "解锁定额单成功");
                            renderLockStatus(0);
                        });
                    });
                } else {
                    com.showConfirm("确认锁定额单？锁定后报价/拓展项目不可修改和确认, 增减/附加项不受影响", function () {
                        com.post(api.quotation.lockNormtion, { "normtion.qid": split.quotationId }, function () {
                            com.showAlert(com.info, "锁定额单成功");
                            renderLockStatus(1);
                        });
                    });
                }
            });

            function renderLockStatus(lockStatus) {

                var locked = lockStatus == 1;

                com.focusPage('#lockNormtionBtn').data('locked', locked ? 1 : 0);
                com.focusPage('#lockNormtionBtn span').text(locked ? '解锁定额单' : '锁定定额单');
                com.focusPage('#lockNormtionBtn i').toggleClass('icon-lock', !locked).toggleClass('icon-unlock', locked);
                com.focusPage('#lockNormtionBtn').toggleClass('btn-danger', !locked).toggleClass('btn-success', locked);
                com.focusPage('#splitLockStatus').text(constant.quotation().normtion.lockStatus.keys[locked ? 1 : 0]);
                com.focusPage('#normSplitBox').toggleClass('norm-locked', locked);
            }

            // 添加材料弹窗: 公司下定材联想
            com.initTypeahead('quotaOodNoods', api.data.queryNoodsByName, "noods.name", {}, "noodes", "nid", "name", null);

            // 工费节点汇总行
            com.post(api.data.queryConstructionNode, {}, function (res) {

                // 添加工费/工时弹窗: 施工节点下拉
                com.focusPage('#quotaRiceNode').bindData(res.constructionNodes || [], "cnid", "name", " ");
                com.focusPage('#quotaTimeNode').bindData(res.constructionNodes || [], "cnid", "name", " ");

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

            // 行级确认: 单条定额明细(工费/材料/工时)确认, 确认后才计入工费/辅料
            com.focusPage('#normSplitBox').on('click', '.btn-confirm-norm', function () {

                var $btn = $(this);
                var _kind = $btn.attr('data-kind');
                var _id = $btn.attr('data-id');

                com.showConfirm("确认后该定额行将作为工费/辅料依据, 是否确认", function () {

                    com.post(api.quotation.confirmNormtionItem, {
                        "normtion.qid": split.quotationId,
                        "itemType": _kind,
                        "itemId": _id
                    }, function (res) {
                        com.showAlert(com.info, "已确认");
                        reload();
                    });
                });
            });

            // 附加项(type=3)确认: 走既有单条确认流(confirmNormriceItem), 确认后才计入工费
            com.focusPage('#normSplitBox').on('click', '.btn-confirm-quota', function () {

                var npiid = $(this).attr('data-npiid');

                com.showConfirm("确认后该附加项将计入工费, 是否确认", function () {
                    com.post(api.quotation.confirmNormriceItem, {
                        "normriceItem.npiid": npiid
                    }, function (res) {
                        com.showAlert(com.info, "操作成功");
                        reload();
                    });
                });
            });

            // 附加项(type=3)驳回: 回退不计入工费
            com.focusPage('#normSplitBox').on('click', '.btn-reject-quota', function () {

                var npiid = $(this).attr('data-npiid');

                com.showConfirm("驳回后该附加项不计入工费, 是否驳回", function () {
                    com.post(api.quotation.rejectNormriceItem, {
                        "normriceItem.npiid": npiid
                    }, function (res) {
                        com.showAlert(com.info, "操作成功");
                        reload();
                    });
                });
            });

            // 功能区确认: 区内全部来源项目定额明细批量确认(不可回退)
            com.focusPage('#normSplitBox').on('click', '.btn-confirm-area', function () {

                var $btn = $(this);
                var _areaId = $btn.attr('data-areaId');
                var _areaName = $btn.attr('data-areaName') || '';

                com.showConfirm("确认后【" + _areaName + "】功能区内全部来源项目定额将作为工费/辅料依据, 可在不低于实际用量的范围内调整, 是否确认", function () {

                    com.post(api.quotation.confirmNormtionArea, {
                        "normtion.qid": split.quotationId,
                        "areaId": _areaId
                    }, function (res) {
                        com.showAlert(com.info, "功能区已确认");
                        reload();
                    });
                });
            });

            // 附加材料(type=3)确认: 确认后计入辅料量
            com.focusPage('#normSplitBox').on('click', '.btn-confirm-quota-ood', function () {

                var ngiid = $(this).attr('data-ngiid');

                com.showConfirm("确认后该附加材料将计入辅料量, 是否确认", function () {
                    com.post(api.quotation.confirmNormoodItem, {
                        "normoodItem.qid": split.quotationId,
                        "normoodItem.ngiid": ngiid
                    }, function (res) {
                        com.showAlert(com.info, "操作成功");
                        reload();
                    });
                });
            });

            // 附加材料(type=3)驳回: 不计入辅料量
            com.focusPage('#normSplitBox').on('click', '.btn-reject-quota-ood', function () {

                var ngiid = $(this).attr('data-ngiid');

                com.showConfirm("驳回后该附加材料不计入辅料量, 是否驳回", function () {
                    com.post(api.quotation.rejectNormoodItem, {
                        "normoodItem.qid": split.quotationId,
                        "normoodItem.ngiid": ngiid
                    }, function (res) {
                        com.showAlert(com.info, "操作成功");
                        reload();
                    });
                });
            });

            // 附加材料(type=3)删除: 仅待确认/已驳回, 已确认删除须同族余量不低于已申请
            com.focusPage('#normSplitBox').on('click', '.btn-del-quota-ood', function () {

                var ngiid = $(this).attr('data-ngiid');

                com.showConfirm("是否删除该附加材料", function () {
                    com.post(api.quotation.deleteNormoodItem, {
                        "normoodItem.qid": split.quotationId,
                        "normoodItem.ngiid": ngiid
                    }, function (res) {
                        com.showAlert(com.info, "操作成功");
                        removeNormLine('ood', ngiid);
                    });
                });
            });

            // 附加工费(type=3)删除: 仅待确认
            com.focusPage('#normSplitBox').on('click', '.btn-del-quota-rice', function () {

                var npiid = $(this).attr('data-npiid');

                com.showConfirm("是否删除该附加工费", function () {
                    com.post(api.quotation.deleteNormriceItem, {
                        "normriceItem.npiid": npiid
                    }, function (res) {
                        com.showAlert(com.info, "操作成功");
                        removeNormLine('rice', npiid);
                    });
                });
            });

            // 附加工时(type=3)删除: 仅待确认, 已确认不可删除
            com.focusPage('#normSplitBox').on('click', '.btn-del-quota-time', function () {

                var ntiid = $(this).attr('data-ntiid');

                com.showConfirm("是否删除该附加工时", function () {
                    com.post(api.quotation.deleteNormtimeItem, {
                        "normtimeItem.ntiid": ntiid
                    }, function (res) {
                        com.showAlert(com.info, "操作成功");
                        removeNormLine('time', ntiid);
                    });
                });
            });

            // 来源行"+材料/工费/工时"入口: data-own 归属预锁, data-kind 决定目标弹窗(归属下拉隐藏, 提交直接用锁定值)
            com.focusPage('#normSplitBox').on('click', '.btn-row-add', function () {

                var $btn = $(this);
                var kind = $btn.attr('data-kind');

                rowAddOwn = parseOwn($btn.attr('data-own'));

                if (kind == 'rice') {

                    com.focusPage('#quotaRiceOwnType').closest('.form-group').addClass('hide');
                    com.cleanItems([com.focusPage('#quotaRiceName'), com.focusPage('#quotaRiceNode'), com.focusPage('#quotaRiceSalary'), com.focusPage('#quotaRiceNum'), com.focusPage('#quotaRiceOwnType')]);
                    com.focusPage('#quotaRiceOwnType').val('');
                    com.focusPage('#addQuotaRiceModal').modal("show");

                } else if (kind == 'time') {

                    com.focusPage('#quotaTimeOwnType').closest('.form-group').addClass('hide');
                    com.cleanItems([com.focusPage('#quotaTimeNode'), com.focusPage('#quotaTimeWorkdays'), com.focusPage('#quotaTimeNum'), com.focusPage('#quotaTimeOwnType')]);
                    com.focusPage('#quotaTimeOwnType').val('');
                    com.focusPage('#addQuotaTimeModal').modal("show");

                } else {

                com.focusPage('#quotaOodOwnType').closest('.form-group').addClass('hide');
                com.cleanItems([com.focusPage('#quotaOodNoods'), com.focusPage('#quotaOodNormnum'), com.focusPage('#quotaOodStorenum'), com.focusPage('#quotaOodUnit'), com.focusPage('#quotaOodOwnType')]);
                    com.focusPage('#quotaOodOwnType').val('');
                    com.focusPage('#addQuotaOodModal').modal("show");
                }
            });

            // 附加项区入口: 归属下拉恢复可见(手选归属), 清 rowAddOwn 防残留
            com.focusPage('#normSplitBox').on('click', '.btn-add-quota-ood', function () {

                rowAddOwn = null;

                com.focusPage('#quotaOodOwnType').closest('.form-group').removeClass('hide');
                com.cleanItems([com.focusPage('#quotaOodNoods'), com.focusPage('#quotaOodNormnum'), com.focusPage('#quotaOodStorenum'), com.focusPage('#quotaOodUnit'), com.focusPage('#quotaOodOwnType')]);
                com.focusPage('#addQuotaOodModal').modal("show");
            });

            // 添加材料提交: 不传 sid = 自定义附加材料(type=3, 不关联报价项目)
            com.focusPage('#saveQuotaOodBtn').on('click', function () {

                if (com.validate('addQuotaOodModal'))
                    return false;

                var _nid = com.typeahead('quotaOodNoods');

                if (!_nid) {
                    com.showAlert(com.warning, "请选择定材");
                    return false;
                }

                var _own = rowAddOwn || parseOwn(com.focusPage('#quotaOodOwnType').val());

                var _oodOpt = {
                    "quotation.qid": split.quotationId,
                    "normoodItems[0].noods.nid": _nid,
                    "normoodItems[0].normunit": com.focusPage('#quotaOodUnit').val(),
                    "normoodItems[0].normnum": com.focusPage('#quotaOodNormnum').val(),
                    "normoodItems[0].storeunit": com.focusPage('#quotaOodUnit').val(),
                    "normoodItems[0].storenum": com.focusPage('#quotaOodStorenum').val()
                };

                if (_own.areald) _oodOpt["normoodItems[0].areald"] = _own.areald;
                if (_own.quoteld) _oodOpt["normoodItems[0].quoteld"] = _own.quoteld;

                com.post(api.quotation.addNormoodItem, _oodOpt, function (res) {

                    com.showAlert(com.info, "添加成功, 待确认");
                    com.focusPage('#addQuotaOodModal').modal("hide");

                    // 局部更新: 回传行VO逐条追加(通常1条), 不整页reload
                    var rows = res.normoodItems || [];
                    if (rows.length == 0) { reload(); return; }

                    $.each(rows, function (i, v) {
                        appendNormLine('ood', v, _own);
                    });
                });
            });

            // 添加工费弹窗打开(附加区入口, 归属手选)
            com.focusPage('#normSplitBox').on('click', '.btn-add-quota-rice', function () {

                rowAddOwn = null;

                com.focusPage('#quotaRiceOwnType').closest('.form-group').removeClass('hide');
                com.cleanItems([com.focusPage('#quotaRiceName'), com.focusPage('#quotaRiceNode'), com.focusPage('#quotaRiceSalary'), com.focusPage('#quotaRiceNum'), com.focusPage('#quotaRiceOwnType')]);
                com.focusPage('#addQuotaRiceModal').modal("show");
            });

            // 添加工费提交: type=3工费附加(名称/节点/单价/数量, 节点必填=工费按节点计入)
            com.focusPage('#saveQuotaRiceBtn').on('click', function () {

                if (com.validate('addQuotaRiceModal'))
                    return false;

                var _cnid = com.focusPage('#quotaRiceNode').val();

                if (!_cnid) {
                    com.showAlert(com.warning, "请选择施工节点");
                    return false;
                }

                var _own = rowAddOwn || parseOwn(com.focusPage('#quotaRiceOwnType').val());

                var _riceOpt = {
                    "normtion.qid": split.quotationId,
                    "normriceItem.name": com.focusPage('#quotaRiceName').val(),
                    "normriceItem.constructionNode.cnid": _cnid,
                    "normriceItem.unit": "", // 弹窗无单位, 列不允许为空
                    "normriceItem.salary": com.focusPage('#quotaRiceSalary').val(),
                    "normriceItem.num": com.focusPage('#quotaRiceNum').val(),
                    "normriceItem.trannum": 1 // 0=总额行约定(不乘数量), 此处按 单价×数量 计
                };

                if (_own.areald) _riceOpt["normriceItem.areald"] = _own.areald;
                if (_own.quoteld) _riceOpt["normriceItem.quoteld"] = _own.quoteld;

                com.post(api.quotation.addNormriceItem, _riceOpt, function (res) {

                    com.showAlert(com.info, "添加成功, 待确认");
                    com.focusPage('#addQuotaRiceModal').modal("hide");

                    // 局部更新: addNormriceItem 回传经 VO 原对象填充(BeanUtil 回写含主键), 无回传时兜底 reload
                    if (!res.normriceItem || !res.normriceItem.npiid) { reload(); return; }

                    appendNormLine('rice', res.normriceItem, _own);
                });
            });

            // 添加工时弹窗打开(附加区入口, 归属手选)
            com.focusPage('#normSplitBox').on('click', '.btn-add-quota-time', function () {

                rowAddOwn = null;

                com.focusPage('#quotaTimeOwnType').closest('.form-group').removeClass('hide');
                com.cleanItems([com.focusPage('#quotaTimeNode'), com.focusPage('#quotaTimeWorkdays'), com.focusPage('#quotaTimeNum'), com.focusPage('#quotaTimeOwnType')]);
                com.focusPage('#addQuotaTimeModal').modal("show");
            });

            // 添加工时提交: type=3工时附加(节点/工时天数/数量, 节点必填=工时按节点计入)
            com.focusPage('#saveQuotaTimeBtn').on('click', function () {

                if (com.validate('addQuotaTimeModal'))
                    return false;

                var _cnid = com.focusPage('#quotaTimeNode').val();

                if (!_cnid) {
                    com.showAlert(com.warning, "请选择施工节点");
                    return false;
                }

                var _own = rowAddOwn || parseOwn(com.focusPage('#quotaTimeOwnType').val());

                var _timeOpt = {
                    "normtion.qid": split.quotationId,
                    "normtimeItem.constructionNode.cnid": _cnid,
                    "normtimeItem.name": com.focusPage('#quotaTimeNode').find('option:selected').text(), // 弹窗无名称, 取施工节点名称
                    "normtimeItem.unit": "",
                    "normtimeItem.workdays": com.focusPage('#quotaTimeWorkdays').val(),
                    "normtimeItem.num": com.focusPage('#quotaTimeNum').val(),
                    "normtimeItem.trannum": 1 // 0=总额行约定(不乘数量), 此处按 工时天数×数量 计
                };

                if (_own.areald) _timeOpt["normtimeItem.areald"] = _own.areald;
                if (_own.quoteld) _timeOpt["normtimeItem.quoteld"] = _own.quoteld;

                com.post(api.quotation.addNormtimeItem, _timeOpt, function (res) {

                    com.showAlert(com.info, "添加成功, 待确认");
                    com.focusPage('#addQuotaTimeModal').modal("hide");

                    // 局部更新: addNormtimeItem 回传经 VO 原对象填充, 无回传时兜底 reload
                    if (!res.normtimeItem || !res.normtimeItem.ntiid) { reload(); return; }

                    appendNormLine('time', res.normtimeItem, _own);
                });
            });
        }
    };

})();

$(function () {
    NormtionSplit.init();
});

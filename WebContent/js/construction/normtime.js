/**
 * 定额工时查看页(normlabor 拆分): 报价定额(报价/拓展/增减/附加项)的工时, 按施工节点汇总 + 项目明细
 * 数据源与口径沿用打印页 normtimeOutput; 附加工时取全部 normtimeItem
 * 打印: 照supervision原流程(节点/内容/监理打印/工人打印) → normtimeOutput.html
 */
$(function() {

    var labor = {
        orderId: params.quotation.orderId,
        pageType: params.quotation.pageType,

        nodeRows: com.focusPage('#nodeRows'),
        itemRows: com.focusPage('#itemRows'),

        src: "all",
        cnid: null, // 节点筛选
    };

    var SRC_TEXT = { 1: "报价", 2: "拓展", 3: "增减", 4: "附加" };

    // ---------- 工具 ----------

    function num(v) {
        var f = parseFloat(v);
        return isNaN(f) ? 0 : f;
    }

    function thousands(s) {
        var parts = s.split('.');
        return parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, ',') + (parts.length > 1 ? '.' + parts[1] : '');
    }

    function qty(v) {
        return thousands(String(parseFloat(num(v).toFixed(3))));
    }

    function cell(text, cls) {
        return $('<td></td>').addClass(cls || '').text(text == null ? '' : text);
    }

    function emptyCell(cls) {
        return $('<td></td>').addClass(cls || '').append($('<span class="nt-empty">—</span>'));
    }

    function unitCell(value, unit, cls) {

        var $td = $('<td></td>').addClass('nt-num ' + (cls || '')).text(value);

        if (unit) {
            $td.append($('<span class="nt-unit"></span>').text(unit));
        }

        return $td;
    }

    // ---------- 数据模型 ----------

    var nodeMap = {}; // cnid -> { cnid, name, time:{cnt,total} }
    var items = [];

    var nodeRank = {};

    $.each((constant.data().construction.node || {}).datas || [], function(i, v) {
        nodeRank[v.key] = i;
    });

    function nodeOf(constructionNode) {

        var cnid = constructionNode && constructionNode.cnid != null ? String(constructionNode.cnid) : "0";

        if (!nodeMap[cnid]) {
            nodeMap[cnid] = {
                cnid: cnid,
                name: constructionNode && constructionNode.name ? constructionNode.name : '未指定节点',
                time: { cnt: 0, total: 0 }
            };
        }

        return nodeMap[cnid];
    }

    /**
     * src: 1 报价 / 2 拓展 / 3 增减 / 4 附加
     * norm: normtime(含 trannum, unit, constructionNode, workdays)
     */
    function pushItem(src, area, name, measurementUnit, initNum, norm, price) {

        if (!norm)
            return;

        var fixed = num(norm.trannum) == 0;
        var amount = utils.accMul(fixed ? 1 : num(initNum), fixed ? 1 : num(norm.trannum));
        var total = utils.accMul(amount, num(price));

        var node = nodeOf(norm.constructionNode);

        node.time.cnt++;
        node.time.total = utils.accAdd(node.time.total, total);

        items.push({
            src: src,
            cnid: node.cnid,
            area: area || '',
            name: name || '',
            initNum: num(initNum),
            measurementUnit: measurementUnit || '',
            amount: amount,
            unit: norm.unit || '',
            price: num(price),
            total: total
        });
    }

    // ---------- 加载 ----------

    var quotation = null;

    com.post(api.quotation.queryQuotationForDefaultByOrderId, {
        "quotation.orderId": labor.orderId
    }, function(res) {

        quotation = res.quotation;
    }, null, false);

    if (quotation && quotation.qid) {

        if (quotation.status != 1) {
            com.focusPage('#lockWarn').show();
        }

        loadTime(quotation.qid);
    }

    function addReduceOptions() {

        var options = {
            "addReduce.orderId": labor.orderId
        };

        if (labor.pageType != null) {
            options["addReduce.status"] = 0;
        }

        return options;
    }

    function loadTime(qid) {

        com.post(api.quotation.queryQuotationNormtime, {
            "quotation.qid": qid
        }, function(res) {

            $.each(res.quotationFunctionAreas || [], function(i, v) {
                $.each(v.quotationFunctionAreaItems || [], function(j, qv) {
                    pushItem(1, v.functionAreaName, qv.itemName, qv.measurementUnit, qv.initNum, qv.normtime, qv.normtime && qv.normtime.workdays);
                });
            });
        }, null, false);

        com.post(api.quotation.queryExtensionNormtime, {
            "extension.orderId": labor.orderId
        }, function(res) {

            $.each(res.extensions || [], function(i, v) {
                $.each(v.extensionItems || [], function(j, qv) {
                    var n = [0, 1, 5].indexOf(qv.type) != -1 ? qv.initnum : -qv.initnum;
                    pushItem(2, qv.quotationFunctionAreaName, qv.itemName, qv.measurementUnit, n, qv.normtime, qv.normtime && qv.normtime.workdays);
                });
            });
        }, null, false);

        com.post(api.quotation.queryAddReduceNormtime, addReduceOptions(), function(res) {

            $.each(res.addReduces || [], function(i, v) {
                $.each(v.addReduceItems || [], function(j, qv) {
                    var n = [0, 1, 2].indexOf(qv.type) != -1 ? qv.initnum : -qv.initnum;
                    pushItem(3, qv.quotationFunctionAreaName, qv.itemName, qv.measurementUnit, n, qv.normtime, qv.normtime && qv.normtime.workdays);
                });
            });
        }, null, false);

        com.post(api.quotation.queryNormtimeItem, {
            "normtimeItem.qid": qid
        }, function(res) {

            $.each(res.normtimeItems || [], function(i, v) {
                pushItem(4, '附加', v.name, v.unit, v.num, v, v.workdays);
            });
        }, null, false);
    }

    function orderedNodes() {

        var list = $.map(nodeMap, function(v) {
            return v;
        });

        list.sort(function(a, b) {

            var ra = nodeRank[a.cnid] != null ? nodeRank[a.cnid] : 9999;
            var rb = nodeRank[b.cnid] != null ? nodeRank[b.cnid] : 9999;

            return ra != rb ? ra - rb : num(a.cnid) - num(b.cnid);
        });

        return list;
    }

    // ---------- 渲染: 节点汇总 + 卡片 ----------

    function renderNodes() {

        var $tbody = labor.nodeRows.empty();
        var nodes = orderedNodes();

        var sum = { timeCnt: 0, time: 0 };

        $.each(nodes, function(i, node) {

            sum.timeCnt += node.time.cnt;
            sum.time = utils.accAdd(sum.time, node.time.total);

            var $tr = $('<tr></tr>').attr("data-cnid", node.cnid);

            $tr.append(cell(i + 1, 'nt-idx'));
            $tr.append(cell(node.name, 'nt-name'));
            $tr.append(cell(node.time.cnt, 'nt-num nt-sep'));
            $tr.append(cell(qty(node.time.total), 'nt-num').addClass(node.time.total < 0 ? 'nt-neg' : ''));

            $tbody.append($tr);
        });

        if (nodes.length == 0) {
            $tbody.append($('<tr></tr>').append($('<td colspan="4" class="nt-nodata"></td>').text(quotation ? '暂无定额工时' : '未找到该装修单的默认报价')));
        }

        com.focusPage('#footTimeCnt').text(sum.timeCnt);
        com.focusPage('#footTime').text(qty(sum.time));

        com.focusPage('#sumTime').text(qty(sum.time));
        com.focusPage('#noteTime').text('共 ' + sum.timeCnt + ' 项');
        com.focusPage('#cntNode').text(nodes.length);
    }

    // ---------- 渲染: 工时明细 ----------

    function renderItems() {

        var $tbody = labor.itemRows.empty();

        // 来源计数(受节点筛选影响, 不受来源筛选影响)
        var counts = { all: 0, 1: 0, 2: 0, 3: 0, 4: 0 };

        $.each(items, function(i, it) {

            if (labor.cnid != null && it.cnid != labor.cnid)
                return true;

            counts.all++;
            counts[it.src]++;
        });

        com.focusPage('#srcFilter [data-cnt]').each(function() {
            $(this).text(counts[$(this).attr('data-cnt')]);
        });

        var total = 0;
        var index = 0;

        $.each(orderedNodes(), function(i, node) {

            if (labor.cnid != null && node.cnid != labor.cnid)
                return true;

            var rows = $.grep(items, function(it) {
                return it.cnid == node.cnid && (labor.src == "all" || String(it.src) == labor.src);
            });

            if (rows.length == 0)
                return true;

            var subtotal = 0;

            $.each(rows, function(j, it) {
                subtotal = utils.accAdd(subtotal, it.total);
            });

            total = utils.accAdd(total, subtotal);

            // 节点分组行: 名称 + 项数 + 小计
            var $head = $('<tr class="nt-node"></tr>');

            $head.append($('<td colspan="7"></td>').text(node.name + '（' + rows.length + ' 项）'));
            $head.append(cell(qty(subtotal), 'nt-num'));
            $tbody.append($head);

            $.each(rows, function(j, it) {

                var $tr = $('<tr></tr>').addClass(it.total < 0 ? 'nt-neg-row' : '');

                index++;

                $tr.append(cell(index, 'nt-idx'));
                $tr.append($('<td class="nt-center"></td>').append($('<span class="nt-tag"></span>').addClass('src' + it.src).text(SRC_TEXT[it.src])));
                $tr.append(it.area ? cell(it.area, 'nt-center') : emptyCell('nt-center'));
                $tr.append(cell(it.name, 'nt-name'));
                $tr.append(unitCell(qty(it.initNum), it.measurementUnit, 'nt-sep'));
                $tr.append(unitCell(qty(it.amount), it.unit));
                $tr.append(cell(qty(it.price), 'nt-num nt-muted'));
                $tr.append(cell(qty(it.total), 'nt-num'));

                $tbody.append($tr);
            });
        });

        if (index == 0) {
            $tbody.append($('<tr></tr>').append($('<td colspan="8" class="nt-nodata"></td>').text('没有符合条件的工时项目')));
        }

        com.focusPage('#footItem').text(qty(total));
    }

    // ---------- 交互 ----------

    function setNode(cnid) {

        labor.cnid = cnid;

        labor.nodeRows.find('tr').removeClass('active');

        var $chip = com.focusPage('#nodeChip');

        if (cnid == null) {
            $chip.hide();
        } else {
            labor.nodeRows.find('tr[data-cnid="' + cnid + '"]').addClass('active');
            com.focusPage('#nodeChipText').text('节点：' + nodeMap[cnid].name);
            $chip.css('display', 'inline-block');
        }

        renderItems();
    }

    labor.nodeRows.on('click', 'tr[data-cnid]', function() {

        var cnid = $(this).attr('data-cnid');

        setNode(labor.cnid == cnid ? null : cnid);
    });

    com.focusPage('#nodeChip').on('click', function() {
        setNode(null);
    });

    com.focusPage('#srcFilter').on('click', '.btn', function() {

        $(this).addClass('active').siblings().removeClass('active');

        labor.src = $(this).attr('data-src');

        renderItems();
    });

    // ---------- 打印(照supervision原流程) ----------

    com.focusPage('#timeNodeSelect').bindData((constant.data().construction.node || {}).datas || [], "key", "value", false);

    com.focusPage('#printTimeBtn').on('click', function() {

        if (!quotation || !quotation.qid) {
            com.showAlert(com.warning, "未找到该装修单的默认报价");
            return false;
        }

        com.focusPage('#printTimeModal').modal("show");
    });

    function printTime(type) {

        params.quotation.quotationId = quotation.qid;
        params.quotation.type = type;
        params.quotation.subtype = 0;
        params.quotation.workType = com.focusPage('#timeNodeSelect').val();
        params.quotation.showType = {
            itemtype: 5
        };

        var $subtypes = com.focusPage('input[name="timeType"]:checked');

        $.each($subtypes, function(i, v) {

            params.quotation.subtype = parseInt(params.quotation.subtype) + parseInt($(v).attr('value'));
        });

        com.popup("打印定额工时", "/views/quotation/normtimeOutput.html", null, null, true);

        com.focusPage('#printTimeModal').modal("hide");
    }

    com.focusPage('#printTimeSBtn').on('click', function() {
        printTime(1);
    });

    com.focusPage('#printTimeWBtn').on('click', function() {
        printTime(2);
    });

    renderNodes();
    renderItems();
});

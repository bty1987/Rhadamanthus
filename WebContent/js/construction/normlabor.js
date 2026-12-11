$(function() {

    /**
     * 定额工费工时: 报价定额(报价/拓展/增减/附加项)的工费与工时, 按施工节点汇总 + 项目明细
     * 数据源与口径沿用打印页 normriceOutput / normtimeOutput:
     *   定额量 = (trannum == 0 ? 1 : 工程量) × (trannum == 0 ? 1 : trannum); 小计 = 定额量 × salary(工费) / workdays(工时)
     *   拓展项 type ∉ [0,1,5]、增减项 type ∉ [0,1,2] 为减项, 工程量取负
     *   附加工费只计已确认(status = 2)的 normriceItem(type = 3); 附加工时取全部 normtimeItem
     *   结算工费 = max(节点定额工费, 节点保底 salaryFloor)
     */
    var NORMRICE_ITEM_STATUS_CONFIRMED_INT = 2;

    var SRC_TEXT = { 1: "报价", 2: "拓展", 3: "增减", 4: "附加" };

    var labor = {
        orderId: params.quotation.orderId,
        pageType: params.quotation.pageType,

        nodeRows: com.focusPage('#nodeRows'),
        itemRows: com.focusPage('#itemRows'),

        kind: "rice", // rice 工费 / time 工时
        src: "all",
        cnid: null, // 节点筛选
    };

    // ---------- 工具 ----------

    function num(v) {
        var f = parseFloat(v);
        return isNaN(f) ? 0 : f;
    }

    function thousands(s) {
        var parts = s.split('.');
        return parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, ',') + (parts.length > 1 ? '.' + parts[1] : '');
    }

    // 金额: 两位小数 + 千分位
    function money(v) {
        return thousands((Math.round(num(v) * 100) / 100).toFixed(2));
    }

    // 数量/工时: 最多三位小数, 去尾零
    function qty(v) {
        return thousands(String(parseFloat(num(v).toFixed(3))));
    }

    function fmt(kind, v) {
        return kind == "rice" ? money(v) : qty(v);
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

    var nodeMap = {}; // cnid -> { cnid, name, floor, rice:{cnt,total}, time:{cnt,total} }
    var items = { rice: [], time: [] };

    // 节点顺序: 按系统施工节点字典顺序, 字典外的排在后面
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
                floor: 0,
                rice: { cnt: 0, total: 0 },
                time: { cnt: 0, total: 0 }
            };
        }

        return nodeMap[cnid];
    }

    /**
     * 统一一条定额明细
     * kind: rice/time; src: 1 报价 / 2 拓展 / 3 增减 / 4 附加
     * norm: normrice / normtime(含 trannum, unit, constructionNode, salary/workdays)
     */
    function pushItem(kind, src, area, name, measurementUnit, initNum, norm, price) {

        if (!norm)
            return;

        var fixed = num(norm.trannum) == 0;
        var amount = utils.accMul(fixed ? 1 : num(initNum), fixed ? 1 : num(norm.trannum));
        var total = utils.accMul(amount, num(price));

        var node = nodeOf(norm.constructionNode);

        node[kind].cnt++;
        node[kind].total = utils.accAdd(node[kind].total, total);

        items[kind].push({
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

        loadRice(quotation.qid);
        loadTime(quotation.qid);
        loadFloor();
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

    function loadRice(qid) {

        com.post(api.quotation.queryQuotationNormrice, {
            "quotation.qid": qid
        }, function(res) {

            $.each(res.quotationFunctionAreas || [], function(i, v) {
                $.each(v.quotationFunctionAreaItems || [], function(j, qv) {
                    pushItem("rice", 1, v.functionAreaName, qv.itemName, qv.measurementUnit, qv.initNum, qv.normrice, qv.normrice && qv.normrice.salary);
                });
            });
        }, null, false);

        com.post(api.quotation.queryExtensionNormrice, {
            "extension.orderId": labor.orderId
        }, function(res) {

            $.each(res.extensions || [], function(i, v) {
                $.each(v.extensionItems || [], function(j, qv) {
                    var n = [0, 1, 5].indexOf(qv.type) != -1 ? qv.initnum : -qv.initnum;
                    pushItem("rice", 2, qv.quotationFunctionAreaName, qv.itemName, qv.measurementUnit, n, qv.normrice, qv.normrice && qv.normrice.salary);
                });
            });
        }, null, false);

        com.post(api.quotation.queryAddReduceNormrice, addReduceOptions(), function(res) {

            var aq = constant.quotation().addreduce;

            $.each(res.addReduces || [], function(i, v) {

                // 与工费打印一致: 需付款增项须 已付款/已确认 或 工费已开(isSalary=1) 才计入
                if (labor.pageType != null && v.type == aq.TYPE_ADD_INT && v.paytype == aq.PAYTYPE_PAY_INT && v.status != aq.STATUS_PAYED_INT && v.status != aq.STATUS_CONFIRMED_INT && v.isSalary != 1)
                    return true;

                $.each(v.addReduceItems || [], function(j, qv) {
                    var n = [0, 1, 2].indexOf(qv.type) != -1 ? qv.initnum : -qv.initnum;
                    pushItem("rice", 3, qv.quotationFunctionAreaName, qv.itemName, qv.measurementUnit, n, qv.normrice, qv.normrice && qv.normrice.salary);
                });
            });
        }, null, false);

        com.post(api.quotation.queryNormriceItemByType, {
            "normriceItem.qid": qid,
            "normriceItem.type": 3
        }, function(res) {

            $.each(res.normriceItems || [], function(i, v) {

                if (v.status != NORMRICE_ITEM_STATUS_CONFIRMED_INT)
                    return true;

                pushItem("rice", 4, '附加', v.name, v.unit, v.num, v, v.salary);
            });
        }, null, false);
    }

    function loadTime(qid) {

        com.post(api.quotation.queryQuotationNormtime, {
            "quotation.qid": qid
        }, function(res) {

            $.each(res.quotationFunctionAreas || [], function(i, v) {
                $.each(v.quotationFunctionAreaItems || [], function(j, qv) {
                    pushItem("time", 1, v.functionAreaName, qv.itemName, qv.measurementUnit, qv.initNum, qv.normtime, qv.normtime && qv.normtime.workdays);
                });
            });
        }, null, false);

        com.post(api.quotation.queryExtensionNormtime, {
            "extension.orderId": labor.orderId
        }, function(res) {

            $.each(res.extensions || [], function(i, v) {
                $.each(v.extensionItems || [], function(j, qv) {
                    var n = [0, 1, 5].indexOf(qv.type) != -1 ? qv.initnum : -qv.initnum;
                    pushItem("time", 2, qv.quotationFunctionAreaName, qv.itemName, qv.measurementUnit, n, qv.normtime, qv.normtime && qv.normtime.workdays);
                });
            });
        }, null, false);

        com.post(api.quotation.queryAddReduceNormtime, addReduceOptions(), function(res) {

            $.each(res.addReduces || [], function(i, v) {
                $.each(v.addReduceItems || [], function(j, qv) {
                    var n = [0, 1, 2].indexOf(qv.type) != -1 ? qv.initnum : -qv.initnum;
                    pushItem("time", 3, qv.quotationFunctionAreaName, qv.itemName, qv.measurementUnit, n, qv.normtime, qv.normtime && qv.normtime.workdays);
                });
            });
        }, null, false);

        com.post(api.quotation.queryNormtimeItem, {
            "normtimeItem.qid": qid
        }, function(res) {

            $.each(res.normtimeItems || [], function(i, v) {
                pushItem("time", 4, '附加', v.name, v.unit, v.num, v, v.workdays);
            });
        }, null, false);
    }

    // 节点工费保底(只查有工费的节点)
    function loadFloor() {

        $.each(nodeMap, function(cnid, node) {

            if (cnid == "0" || node.rice.cnt == 0)
                return true;

            com.post(api.data.queryConstructionNodeByCnid, {
                "constructionNode.cnid": cnid
            }, function(res) {

                node.floor = res.constructionNode ? num(res.constructionNode.salaryFloor) : 0;
            }, null, false);
        });
    }

    function settleOf(node) {
        return node.floor > 0 && node.floor > node.rice.total ? node.floor : node.rice.total;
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

        var sum = { riceCnt: 0, rice: 0, settle: 0, timeCnt: 0, time: 0, floorCnt: 0 };

        $.each(nodes, function(i, node) {

            var settle = settleOf(node);
            var byFloor = settle != node.rice.total;

            sum.riceCnt += node.rice.cnt;
            sum.rice = utils.accAdd(sum.rice, node.rice.total);
            sum.settle = utils.accAdd(sum.settle, settle);
            sum.timeCnt += node.time.cnt;
            sum.time = utils.accAdd(sum.time, node.time.total);

            if (byFloor)
                sum.floorCnt++;

            var $tr = $('<tr></tr>').attr("data-cnid", node.cnid);

            $tr.append(cell(i + 1, 'nt-idx'));
            $tr.append(cell(node.name, 'nt-name'));

            if (node.rice.cnt > 0) {
                $tr.append(cell(node.rice.cnt, 'nt-num nt-sep'));
                $tr.append(cell(money(node.rice.total), 'nt-num').addClass(node.rice.total < 0 ? 'nt-neg' : ''));
                $tr.append(node.floor > 0 ? cell(money(node.floor), 'nt-num nt-muted') : emptyCell('nt-num'));

                var $settle = cell(money(settle), 'nt-num');

                if (byFloor)
                    $settle.prepend(' ').prepend($('<span class="nt-tag floor">保底</span>'));

                $tr.append($settle);
            } else {
                $tr.append(emptyCell('nt-num nt-sep')).append(emptyCell('nt-num')).append(emptyCell('nt-num')).append(emptyCell('nt-num'));
            }

            if (node.time.cnt > 0) {
                $tr.append(cell(node.time.cnt, 'nt-num nt-sep'));
                $tr.append(cell(qty(node.time.total), 'nt-num').addClass(node.time.total < 0 ? 'nt-neg' : ''));
            } else {
                $tr.append(emptyCell('nt-num nt-sep')).append(emptyCell('nt-num'));
            }

            $tbody.append($tr);
        });

        if (nodes.length == 0) {
            $tbody.append($('<tr></tr>').append($('<td colspan="8" class="nt-nodata"></td>').text(quotation ? '暂无定额工费与工时' : '未找到该装修单的默认报价')));
        }

        com.focusPage('#footRiceCnt').text(sum.riceCnt);
        com.focusPage('#footRice').text(money(sum.rice));
        com.focusPage('#footSettle').text(money(sum.settle));
        com.focusPage('#footTimeCnt').text(sum.timeCnt);
        com.focusPage('#footTime').text(qty(sum.time));

        com.focusPage('#sumRice').text(money(sum.rice));
        com.focusPage('#noteRice').text('共 ' + sum.riceCnt + ' 项');
        com.focusPage('#sumSettle').text(money(sum.settle));
        com.focusPage('#noteSettle').text(sum.floorCnt > 0 ? sum.floorCnt + ' 个节点按保底托底' : '无节点触发保底');
        com.focusPage('#sumTime').text(qty(sum.time));
        com.focusPage('#noteTime').text('共 ' + sum.timeCnt + ' 项');
        com.focusPage('#cntNode').text(nodes.length);
    }

    // ---------- 渲染: 项目明细 ----------

    function renderItems() {

        var kind = labor.kind;
        var list = items[kind];
        var $tbody = labor.itemRows.empty();

        com.focusPage('#priceHead').text(kind == "rice" ? '工费单价' : '工时单价（天）');
        com.focusPage('#subHead').text(kind == "rice" ? '定额工费' : '定额工时（天）');

        // 来源计数(受节点筛选影响, 不受来源筛选影响)
        var counts = { all: 0, 1: 0, 2: 0, 3: 0, 4: 0 };

        $.each(list, function(i, it) {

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

            var rows = $.grep(list, function(it) {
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
            $head.append(cell(fmt(kind, subtotal), 'nt-num'));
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
                $tr.append(cell(fmt(kind, it.price), 'nt-num nt-muted'));
                $tr.append(cell(fmt(kind, it.total), 'nt-num'));

                $tbody.append($tr);
            });
        });

        if (index == 0) {
            $tbody.append($('<tr></tr>').append($('<td colspan="8" class="nt-nodata"></td>').text('没有符合条件的' + (kind == "rice" ? '工费' : '工时') + '项目')));
        }

        com.focusPage('#footItemLabel').text('合计' + (kind == "rice" ? '（元）' : '（天）'));
        com.focusPage('#footItem').text(fmt(kind, total));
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

    com.focusPage('#kindTabs').on('click', '.btn', function() {

        $(this).addClass('active').siblings().removeClass('active');

        labor.kind = $(this).attr('data-kind');

        renderItems();
    });

    com.focusPage('#srcFilter').on('click', '.btn', function() {

        $(this).addClass('active').siblings().removeClass('active');

        labor.src = $(this).attr('data-src');

        renderItems();
    });

    renderNodes();
    renderItems();
});

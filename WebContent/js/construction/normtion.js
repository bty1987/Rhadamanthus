$(function() {

    /**
     * 定额材料对照: 报价定额(报价/扩展/增减/定制项) vs 库房辅料领取
     * 数据源与金额口径沿用原页面: 定额总额 = price × normnum; 领取总额 = normnum × num; 节点材料费 = stuff × num;
     * 改造点: 先按商品(nid)/施工节点(cnid)聚合成模型, 再统一渲染 —— 定额与领取同一行对照, 无定额的领取不再丢失
     */
    var normood = {
        orderId: params.quotation.orderId,

        normoods: com.focusPage('#normoods'),
        accessories: com.focusPage('#accessories'),

        btns: {
            printBtn: com.focusPage('#printBtn'),
            printNormoodBtn: com.focusPage('#printNormoodBtn'),
        },

        modals: {
            printNormoodModal: com.focusPage("#printNormoodModal"),
        },

        aids: [],
    };

    normood.btns.printBtn.click(function() {

        normood.modals.printNormoodModal.modal("show");
    });

    normood.btns.printNormoodBtn.click(printNormood);

    // ---------- 工具 ----------

    function num(v) {
        var f = parseFloat(v);
        return isNaN(f) ? 0 : f;
    }

    // 金额: 固定两位小数 + 千分位, 右对齐时小数点对齐
    function money(v) {

        var parts = (Math.round(num(v) * 100) / 100).toFixed(2).split('.');

        return parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, ',') + '.' + parts[1];
    }

    function percent(part, whole) {
        return whole > 0 ? Math.round(part / whole * 100) : null;
    }

    function qty(v) {
        // 数量去掉浮点尾差(接口千分换算后可能出现 0.30000000000000004)
        return parseFloat(num(v).toFixed(3));
    }

    // ---------- 聚合模型 ----------

    var goodsMap = {}; // nid -> 商品对照行
    var goodsOrder = []; // 出现顺序: 定额行在前, 无定额的领取行在后

    var nodeMap = {}; // cnid -> 节点对照行
    var nodeOrder = [];

    var quotaTotal = 0.0;
    var takenTotal = 0.0;

    function goodsRow(nid) {

        if (!goodsMap[nid]) {
            goodsMap[nid] = {
                nid: nid,
                name: '',
                hasQuota: false,
                hasTaken: false,
                normnum: 0, normunit: '', storenum: 0, storeunit: '', quotaTotal: 0, arnnum: 0, arsnum: 0,
                takenNum: 0, takenUnit: '', takenTotal: 0
            };
            goodsOrder.push(nid);
        }

        return goodsMap[nid];
    }

    function nodeRow(cnid) {

        if (!nodeMap[cnid]) {
            nodeMap[cnid] = { cnid: cnid, name: '', taken: 0, quota: 0, hasTaken: false, hasQuota: false };
            nodeOrder.push(cnid);
        }

        return nodeMap[cnid];
    }

    // 定额(右): 报价/扩展/增减/定制项, 按商品累加; 增减单另记变化量
    function handleRight(data, isAddReduce) {

        $.each(data || [], function(i, v) {

            if (!v.noods) {
                return true;
            }

            var row = goodsRow(v.noods.nid);
            var total = utils.accMul(num(v.price), num(v.normnum));

            row.hasQuota = true;
            row.name = row.name || v.noods.name;
            row.normunit = row.normunit || v.normunit || '';
            row.storeunit = row.storeunit || v.storeunit || '';
            row.normnum = utils.accAdd(row.normnum, num(v.normnum));
            row.storenum = utils.accAdd(row.storenum, num(v.storenum));
            row.quotaTotal = utils.accAdd(row.quotaTotal, total);

            if (isAddReduce) {
                row.arnnum = utils.accAdd(row.arnnum, num(v.normnum));
                row.arsnum = utils.accAdd(row.arsnum, num(v.storenum));
            }

            quotaTotal = utils.accAdd(quotaTotal, total);
        });
    }

    // 领取(左): 有效辅料单(status 0/1/2/6/7)的明细, 按商品累加
    function handleLeft(data) {

        $.each(data || [], function(i, v) {

            if (normood.aids.indexOf(v.aid) == -1) {
                return true;
            }

            var row = goodsRow(v.nid);
            var total = utils.accMul(num(v.normnum), num(v.num));

            row.hasTaken = true;
            row.name = row.name || (v.goods ? v.goods.name : '');
            row.takenUnit = row.takenUnit || v.storeunit || '';
            row.takenNum = utils.accAdd(row.takenNum, num(v.num));
            row.takenTotal = utils.accAdd(row.takenTotal, total);

            takenTotal = utils.accAdd(takenTotal, total);
        });
    }

    // 节点辅料总额(已领)
    function lowLeft(v) {

        var row = nodeRow(v.cnid);

        row.hasTaken = true;
        row.taken = utils.accAdd(row.taken, v.total == null ? 0 : num(v.total));
    }

    // 节点定额材料费
    function lowRight(data) {

        $.each(data || [], function(i, v) {

            if (!v.constructionNode) {
                return true;
            }

            var row = nodeRow(v.constructionNode.cnid);

            row.hasQuota = true;
            row.name = row.name || v.constructionNode.name;
            row.quota = utils.accAdd(row.quota, utils.accMul(num(v.stuff), num(v.num)));
        });
    }

    // ---------- 取数(同步, 口径同原页面) ----------

    var quotation = null;

    com.post(api.quotation.queryQuotationForDefaultByOrderId, {
        "quotation.orderId": normood.orderId,
        "quotation.type": 1
    }, function(res) {

        quotation = res.quotation;
    }, null, false);

    if (quotation && quotation.qid != null) {

        com.post(api.quotation.amountQuotationNormood, {
            "quotation.qid": quotation.qid
        }, function(res) {

            handleRight(res.normoods);
        }, null, false);

        com.post(api.quotation.amountExtensionNormood, {
            "extension.orderId": quotation.orderId
        }, function(res) {

            handleRight(res.normoods);
        }, null, false);

        com.post(api.quotation.amountAddReduceNormood, {
            "addReduce.orderId": quotation.orderId
        }, function(res) {

            handleRight(res.normoods, true);
        }, null, false);

        com.post(api.quotation.queryQuotationNormoodItem, {
            "quotationNormoodItem.qid": quotation.qid
        }, function(res) {

            handleRight(res.quotationNormoodItems);
        }, null, false);

        com.post(api.quotation.amountQuotationNormrice, {
            "quotation.qid": quotation.qid
        }, function(res) {

            lowRight(res.normrices);
        }, null, false);

        com.post(api.quotation.amountExtensionNormrice, {
            "extension.orderId": quotation.orderId
        }, function(res) {

            lowRight(res.normrices);
        }, null, false);

        com.post(api.quotation.amountAddReduceNormrice, {
            "addReduce.orderId": quotation.orderId
        }, function(res) {

            lowRight(res.normrices);
        }, null, false);
    }

    com.post(api.inventory.queryAccessoriesByOrderId, {
        "accessories.orderId": normood.orderId
    }, function(res) {

        $.each(res.accessoriess || [], function(i, v) {

            if ([0, 1, 2, 6, 7].indexOf(v.status) == -1)
                return true;

            normood.aids.push(v.aid);

            lowLeft(v);
        });
    }, null, false);

    com.post(api.inventory.queryAccessoriesItemByOrderId, {
        "accessories.orderId": normood.orderId
    }, function(res) {

        handleLeft(res.accessoriesItems);
    }, null, false);

    // 节点名(辅料单只有 cnid, 名称取施工节点字典)
    com.post(api.data.queryConstructionNode, {}, function(res) {

        $.each(res.constructionNodes || [], function(i, v) {

            if (nodeMap[v.cnid] && !nodeMap[v.cnid].name) {
                nodeMap[v.cnid].name = v.name;
            }
        });
    }, null, false);

    // ---------- 渲染 ----------

    function cell(text, cls) {
        return $('<td></td>').addClass(cls || '').text(text == null ? '' : text);
    }

    function emptyCell(cls) {
        return $('<td></td>').addClass(cls || '').append($('<span class="nt-empty">—</span>'));
    }

    // 数量 + 单位 + 增减变化量, 如 150.5 公斤 (+25)
    function qtyCell(value, unit, delta, cls) {

        var $td = $('<td></td>').addClass('nt-num ' + (cls || '')).text(qty(value));

        if (unit) {
            $td.append($('<span class="nt-unit"></span>').text(unit));
        }

        if (delta) {
            $td.append($('<span class="nt-delta"></span>').text('(' + (delta > 0 ? '+' : '') + qty(delta) + ')'));
        }

        return $td;
    }

    // 领用进度条: pct 为 null 时显示占位
    function barCell(pct, key, cls) {

        var $td = $('<td></td>').addClass('nt-center ' + (cls || ''));

        if (pct == null) {
            return $td.append($('<span class="nt-empty">—</span>'));
        }

        var level = pct > 100 ? 'over' : (pct == 100 ? 'done' : '');

        $td.append($('<span class="nt-bar"></span>').addClass(key || level).append($('<i></i>').css('width', Math.min(pct, 100) + '%')));
        $td.append($('<span class="nt-pct"></span>').addClass(level).text(pct + '%'));

        return $td;
    }

    // 对照状态: over 超领 / nonorm 无定额 / untaken 未领 / done 已领完 / ok 正常
    function goodsStatus(row) {

        if (!row.hasQuota) {
            return { key: 'nonorm', text: '无定额', remain: null, pct: null };
        }

        var sameUnit = !(row.takenUnit && row.storeunit && row.takenUnit != row.storeunit);

        if (!row.hasTaken) {
            return { key: 'untaken', text: '未领', remain: qty(row.storenum), pct: 0 };
        }

        // 单位不一致不做数量相减, 只按金额判断是否超出
        if (!sameUnit) {
            return row.takenTotal > row.quotaTotal ? { key: 'over', text: '超领', remain: null, pct: null } : { key: 'ok', text: '正常', remain: null, pct: null };
        }

        var remain = qty(utils.accSub(row.storenum, row.takenNum));
        var pct = percent(row.takenNum, row.storenum);

        if (remain < 0) {
            return { key: 'over', text: '超领', remain: remain, pct: pct };
        }

        return remain == 0 ? { key: 'done', text: '已领完', remain: remain, pct: pct } : { key: 'ok', text: '正常', remain: remain, pct: pct };
    }

    function renderGoods() {

        var $tbody = normood.normoods.empty();
        var counts = { all: 0, over: 0, nonorm: 0, untaken: 0 };

        // 定额行在前, 无定额的领取行在后
        var ordered = [];

        $.each(goodsOrder, function(i, nid) {
            if (goodsMap[nid].hasQuota) ordered.push(goodsMap[nid]);
        });

        $.each(goodsOrder, function(i, nid) {
            if (!goodsMap[nid].hasQuota) ordered.push(goodsMap[nid]);
        });

        $.each(ordered, function(i, row) {

            var status = goodsStatus(row);

            counts.all++;

            if (counts[status.key] != null) {
                counts[status.key]++;
            }

            var $tr = $('<tr></tr>').attr({ "id": "nid" + row.nid, "data-status": status.key }).addClass('row-' + status.key);

            $tr.append(cell(i + 1, 'nt-idx'));
            $tr.append(cell(row.name, 'nt-name'));

            if (row.hasQuota) {
                $tr.append(qtyCell(row.normnum, row.normunit, row.arnnum, 'nt-sep'));
                $tr.append(qtyCell(row.storenum, row.storeunit, row.arsnum));
                $tr.append(cell(money(row.quotaTotal), 'nt-num'));
            } else {
                $tr.append(emptyCell('nt-num nt-sep')).append(emptyCell('nt-num')).append(emptyCell('nt-num'));
            }

            if (row.hasTaken) {
                $tr.append(qtyCell(row.takenNum, row.takenUnit, 0, 'nt-sep'));
                $tr.append(cell(money(row.takenTotal), 'nt-num'));
            } else {
                $tr.append(emptyCell('nt-num nt-sep')).append(emptyCell('nt-num'));
            }

            $tr.append(barCell(status.pct, null, 'nt-sep'));

            if (status.remain == null) {
                $tr.append(emptyCell('nt-num'));
            } else {
                $tr.append(qtyCell(status.remain, row.storeunit, 0, status.remain < 0 ? 'nt-neg' : ''));
            }

            $tr.append($('<td class="nt-center"></td>').append($('<span class="nt-tag"></span>').addClass(status.key).text(status.text)));

            $tbody.append($tr);
        });

        if (ordered.length == 0) {
            $tbody.append($('<tr></tr>').append($('<td colspan="10" class="nt-nodata"></td>').text('暂无定额材料与领取记录')));
        }

        var balance = utils.accSub(quotaTotal, takenTotal);
        var takenPct = percent(takenTotal, quotaTotal);

        com.focusPage('#footQuota').text(money(quotaTotal));
        com.focusPage('#footTaken').text(money(takenTotal));
        com.focusPage('#footDiff').empty().append('结余 ').append($('<span></span>').addClass(balance < 0 ? 'nt-neg' : 'nt-pos').text(money(balance)));

        com.focusPage('#sumQuota').text(money(quotaTotal));
        com.focusPage('#noteQuota').text('共 ' + (counts.all - counts.nonorm) + ' 项定额商品');
        com.focusPage('#sumTaken').text(money(takenTotal));
        com.focusPage('#noteTaken').text(takenPct == null ? '' : '占定额 ' + takenPct + '%');
        com.focusPage('#sumBalance').text(money(balance)).removeClass('nt-neg nt-pos').addClass(balance < 0 ? 'nt-neg' : 'nt-pos');
        com.focusPage('#cntOver').text(counts.over);
        com.focusPage('#cntNonorm').text(counts.nonorm);

        com.focusPage('#fAll').text(counts.all);
        com.focusPage('#fOver').text(counts.over);
        com.focusPage('#fNonorm').text(counts.nonorm);
        com.focusPage('#fUntaken').text(counts.untaken);
    }

    function renderNodes() {

        var $tbody = normood.accessories.empty();
        var sumTaken = 0.0;
        var sumQuota = 0.0;

        $.each(nodeOrder, function(i, cnid) {

            var row = nodeMap[cnid];
            var diff = utils.accSub(row.quota, row.taken);

            sumTaken = utils.accAdd(sumTaken, row.taken);
            sumQuota = utils.accAdd(sumQuota, row.quota);

            var $tr = $('<tr></tr>').attr("id", "cnid" + cnid);

            $tr.append(cell(i + 1, 'nt-idx'));
            $tr.append(cell(row.name || ('节点 ' + cnid), 'nt-name'));
            $tr.append(row.hasQuota ? cell(money(row.quota), 'nt-num nt-sep') : emptyCell('nt-num nt-sep'));
            $tr.append(row.hasTaken ? cell(money(row.taken), 'nt-num nt-sep') : emptyCell('nt-num nt-sep'));
            $tr.append(barCell(row.hasQuota ? percent(row.taken, row.quota) : null, row.hasQuota ? null : 'over', 'nt-sep'));
            $tr.append(cell(money(diff), 'nt-num').addClass(diff < 0 ? 'nt-neg' : 'nt-pos'));

            $tbody.append($tr);
        });

        if (nodeOrder.length == 0) {
            $tbody.append($('<tr></tr>').append($('<td colspan="6" class="nt-nodata"></td>').text('暂无施工节点数据')));
        }

        var sumDiff = utils.accSub(sumQuota, sumTaken);

        com.focusPage('#footNodeQuota').text(money(sumQuota));
        com.focusPage('#footNodeTaken').text(money(sumTaken));
        com.focusPage('#footNodeBar').replaceWith(barCell(percent(sumTaken, sumQuota), null, 'nt-sep').attr('id', 'footNodeBar'));
        com.focusPage('#footNodeDiff').text(money(sumDiff)).removeClass('nt-neg nt-pos').addClass(sumDiff < 0 ? 'nt-neg' : 'nt-pos');
    }

    renderGoods();
    renderNodes();

    // 状态筛选(全部/超领/无定额/未领)
    com.focusPage('#goodsFilter').on('click', 'button', function() {

        var filter = $(this).attr('data-filter');

        $(this).addClass('active').siblings().removeClass('active');

        normood.normoods.find('tr[data-status]').each(function() {
            $(this).toggle(filter == 'all' || $(this).attr('data-status') == filter);
        });
    });

    function printNormood() {

        params.quotation.quotationId = quotation ? quotation.qid : null;
        params.quotation.orderId = normood.orderId;
        params.quotation.subtype = 0;

        var $subtypes = com.focusPage('input[name="type"]:checked', '#printNormoodModal #subtype');

        $.each($subtypes, function(i, v) {

            params.quotation.subtype = parseInt(params.quotation.subtype) + parseInt($(v).attr('value'));
        });

        com.popup("打印定额", "/views/quotation/normoodOutput.html", null, null, true);

        normood.modals.printNormoodModal.modal("hide");
    }

});

var QuotationDetail = (function() {

    var quo = {
        protationId: null, // 预签ID
        versionId: null, // 预签版本
        normtionId: null,
        basicParams: null,

        normnumtotal: 0,
        storenumtotal: 0,
        normnumtotals: 0,
        storenumtotals: 0,
        normricetotal: 0,
        normricetotals: 0,
        normtimetotal: 0,
        normtimetotals: 0,
        trannum: 0,
        sayary: 0,

        quoModals: {},
        settingBtns: {},
        quoteCalculation: {},
        machingType: {},
        typeness: {},

        items: {
            noodsName: com.focusPage('#noodsName'),
            unit: com.focusPage('#unit'),
            normoNum: com.focusPage('#normoNum'),
            constructionNode: com.focusPage('#constructionNode'),
            normrName: com.focusPage('#normrName'),
            salary: com.focusPage('#salary'),
            normtimeConstructionNode: com.focusPage('#normtimeConstructionNode'),
            normtName: com.focusPage('#normtName'),
            workdays: com.focusPage('#workdays')
        },

        // 定义左下角按钮重新定义和弹窗提示
        initSettingBtns: function() {

            var that = this;

            that.settingBtns = {
                // 返回
                $btnBack: com.focusPage('#detailBckBtn').on('click', function() {

                    com.showConfirm("当前页面存在重要数据,是否进行当前操作", function() {

                        com.switchPage(quo.historyPage);
                        com.closePopover();
                    });
                }),
                // 打包项
                $btnNormpack: com.focusPage('#packageitem').on('click', function() {

                    that.quoModals.$domainTempletModal.modal("show");
                }),
                // 材料项
                $btnNormoodItempack: com.focusPage('#normooditem').on('click', function() {

                    that.quoModals.$domainNormoodItemModal.modal("show");
                }),
                // 附加项
                $btnAddtionitem: com.focusPage('#addtionitem').on('click', function() {

                    that.quoModals.$domainNormriceModal.modal("show");
                }),
                // 工费项
                $btnNormriceItempack: com.focusPage('#normriceitem').on('click', function() {

                    that.quoModals.$domainNormriceItemModal.modal("show");
                }),
                // 工时项
                $btnNormtimeItempack: com.focusPage('#normtimeitem').on('click', function() {

                    that.quoModals.$domainNormtimeItemModal.modal("show");
                }),
                // 展开
                $btnSpread: com.focusPage('#openFunctionAreasBtn').click(function() {

                    com.focusPage('.icon-chevron-down').parent().trigger('click');
                }),
                // 收起
                $btnCollapse: com.focusPage('#closeFunctionAreasBtn').click(function() {

                    com.focusPage('.icon-chevron-up').parents('[data-action="collapse"]').trigger('click');
                }),
            };
            return that;
        },
        initQuoModals: function() {

            var that = this;

            that.quoModals = {

                $domainTempletModal: com.focusPage("#normoodItemModal").on("show.bs.modal", function(a) {

                    com.focusPage('input[name="quoteparam"]').val('');
                    com.focusPage('input[name="quotempl"]:checked').removeAttr('checked');
                }),

                $domainNormoodItemModal: com.focusPage("#normoodModal").on("show.bs.modal", function(a) {

                    com.cleanItems(quo.items);
                }),

                $domainNormriceModal: com.focusPage("#normriceItemModal").on("show.bs.modal", function(a) {

                    com.focusPage('input[name="num"]').val('');
                }),
                $domainNormriceItemModal: com.focusPage("#normriceModal").on("show.bs.modal", function(a) {

                    com.cleanItems(quo.items);
                }),

                $domainNormtimeItemModal: com.focusPage("#normtimeModal").on("show.bs.modal", function(a) {

                    com.cleanItems(quo.items);
                })
            },
            // 初始化功能区添加
            com.post(api.data.queryNormpack, {}, function(data) {

                data.normpacks.length && $.each(data.normpacks, function(i, v) {

                    if (v.type != constant.quotation().normoodItem.TYPE_OFFER_INT) {
                        var $dtempl = painter.createDomainTemplete(v);
                        that.quoModals.$domainTempletModal.find('.modal-body').append($dtempl);
                    }
                });
            });

            com.post(api.data.queryNormadd, {
                "normadd.constructionNode.cnid": 0
            }, function(data) {

                var $dtempl = painter.createNormriceTemplete(data.normadds);
                that.quoModals.$domainNormriceModal.find('.modal-body').append($dtempl);
            });
        },
        calculateQuoFees: function(func) {

            var normnumtotal = 0, storenumtotal = 0;
            var $domains = com.focusPage('#normoodItem0 .np-item');

            if (!$domains.length) {
                return false;
            }

            $domains.each(function(i, v) {

                var that = $(this);

                var _storenumtotal = parseFloat(that.attr('data-storenum'));
                var _normnumtotal = parseFloat(that.attr('data-normnum'));
                var atttype = that.attr('data-atttype');

                normnumtotal = utils.changeThrDecimal(utils.accAdd(normnumtotal, utils.accMul(_normnumtotal, atttype == "0" ? 1 : -1)));
                storenumtotal = utils.changeThrDecimal(utils.accAdd(storenumtotal, utils.accMul(_storenumtotal, atttype == "0" ? 1 : -1)));
            });

            com.focusPage('#normnumtotal').text(normnumtotal);
            com.focusPage('#storenumtotal').text(storenumtotal);
        },

        normriceQuoFees: function(func) {

            var normricetotal = 0;
            var normnodes = {};

            var $domains = [];

            $.each(com.focusPage('#normriceItem1 .np-item'), function(i, v) {

                $domains.push(v);
            });

            $.each(com.focusPage('#normriceItem3 .np-item'), function(i, v) {

                $domains.push(v);
            });

            if (!$domains.length) {
                return false;
            }

            $.each($domains, function(i, v) {

                var that = $(this);

                var _datasalary = parseFloat(that.attr('data-salary'));
                var _datanum = parseFloat(that.attr('data-num'));
                var _datatrannum = parseFloat(that.attr('data-trannum'));
                
                var num = parseFloat(_datatrannum == '0' ? 1 : _datanum);
                var trannum = parseFloat(_datatrannum == '0' ? 1 : _datatrannum);
                var salary = parseFloat(_datasalary);
                var atttype = that.attr('data-atttype');
                
                var _normricetotal = utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, utils.accMul(num, salary)), atttype == "0" ? 1 : -1));

                normricetotal = utils.changeThrDecimal(utils.accAdd(normricetotal, _normricetotal));

                var _schedule = that.attr('data-name');

                if (normnodes["#cn_" + _schedule]) {
                    normnodes["#cn_" + _schedule] = utils.accAdd(normnodes["#cn_" + _schedule], _normricetotal);
                } else {
                    normnodes["#cn_" + _schedule] = utils.accAdd(0, _normricetotal);
                }
            });

            com.focusPage('#normricetotal').text(normricetotal);

            com.focusPage("#normriceSumList").find(".normnodesum").each(function(i, e) {

                $(e).text(0).attr("data-total", 0);
            });

            $.each(normnodes, function(k, v) {

                var nodesum = com.focusPage(k);

                if (!nodesum)
                    return true;

                nodesum.text(v).attr("data-total", v);
            });

        },

        normtimeQuoFees: function(func) {

            var normtimetotal = 0;
            var normtimenodes = {};

            var $domains = [];

            $.each(com.focusPage('#normtimeItem1 .np-item'), function(i, v) {

                $domains.push(v);
            });

            $.each(com.focusPage('#normtimeItem3 .np-item'), function(i, v) {

                $domains.push(v);
            });

            if (!$domains.length) {
                return false;
            }

            $.each($domains, function(i, v) {

                var that = $(this);

                var _dataworkdays = parseFloat(that.attr('data-workdays'));
                var _datanum = parseFloat(that.attr('data-num'));
                var _datatrannum = parseFloat(that.attr('data-trannum'));

                var num = parseFloat(_datatrannum == '0' ? 1 : _datanum);
                var trannum = parseFloat(_datatrannum == '0' ? 1 : _datatrannum);
                var workdays = parseFloat(_dataworkdays);
                var atttype = that.attr('data-atttype');

                var _normtimetotal = utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, utils.accMul(num, workdays)), atttype == "0" ? 1 : -1));

                normtimetotal = utils.changeThrDecimal(utils.accAdd(normtimetotal, _normtimetotal));

                var _schedule = that.attr('data-name');

                if (normtimenodes["#cnt_" + _schedule]) {
                    normtimenodes["#cnt_" + _schedule] = utils.accAdd(normtimenodes["#cnt_" + _schedule], _normtimetotal);
                } else {
                    normtimenodes["#cnt_" + _schedule] = utils.accAdd(0, _normtimetotal);
                }
            });

            com.focusPage('#normtimetotal').text(normtimetotal);

            com.focusPage("#normtimeSumList").find(".normtimenodesum").each(function(i, e) {

                $(e).text(0).attr("data-total", 0);
            });

            $.each(normtimenodes, function(k, v) {

                var nodesum = com.focusPage(k);

                if (!nodesum)
                    return true;

                nodesum.text(v).attr("data-total", v);
            });

        },
        init: function() {

            this.initQuoModals();
            this.initSettingBtns();
        }
    };

    var painter = {

        // 材料区
        createdomain: function(dv) {

            return painter.createSection(dv, {
                kind: "ood",
                label: "材料",
                btnId: "normooditem",
                listId: "normoodItem" + dv.type,
                cols: [["np-num", "定额数量"], ["np-num", "库房数量"]],
                items: dv.quotationFunctionAreaItems,
                paint: painter.createQuote
            });
        },

        // 工费区/工时区
        nomricedomain: function(dv) {

            var isTime = dv.name === "工时";

            return painter.createSection(dv, {
                kind: isTime ? "time" : "rice",
                label: isTime ? "工时" : "工费",
                btnId: isTime ? "normtimeitem" : "normriceitem",
                listId: (isTime ? "normtimeItem" : "normriceItem") + dv.type,
                cols: [["np-num", isTime ? "工时(天)" : "单价"], ["np-num", "数量"], ["np-num", "总额"]],
                items: dv.quotationFunctionAreaItems1,
                paint: isTime ? painter.normtimeQuote : painter.normriceQuote
            });
        },

        // 区容器(版式对齐normtionSplit): 标题栏=类型标签+名称+添加按钮+折叠, 表头一行, 明细列表
        createSection: function(dv, opt) {

            var $domain = $('<div></div>').addClass('widget-box transparent').css({
                "margin-bottom": "16px"
            });

            var $dhead = $('<div></div>').addClass('widget-header').appendTo($domain);

            $('<h5></h5>').append($('<i></i>').addClass('ns-kind ' + opt.kind).text(opt.label)).append(' ').append($('<strong></strong>').text(dv.name + '明细')).appendTo($dhead);

            var $dtoolbar = $('<div></div>').addClass('widget-toolbar no-border').appendTo($dhead);

            $('<button type="button"></button>').addClass('btn btn-minier btn-yellow').attr("id", opt.btnId).text('添加' + opt.label).appendTo($dtoolbar);

            $('<a></a>').attr({
                "href": "javascript:void(0)",
                "data-action": "collapse"
            }).css({
                "padding-left": "5px"
            }).append('<i class="bigger-125 icon-chevron-up"></i>').appendTo($dtoolbar).mouseenter(function() {

                com.showTip(this, "折叠", "top");
            });

            var $inner = $('<div></div>').addClass('widget-body-inner').appendTo($('<div></div>').addClass('widget-body').appendTo($domain));

            var $cols = $('<div></div>').addClass('ns-cols').appendTo($inner);

            $.each([["np-idx", "序号"], ["ns-lname", opt.kind == "ood" ? "名称" : "施工节点"]].concat(opt.cols, [["np-type", "类型"], ["np-act", "操作"]]), function(i, v) {

                $('<span></span>').addClass(v[0]).text(v[1]).appendTo($cols);
            });

            var $list = $('<ul></ul>').addClass('np-list').attr("id", opt.listId).appendTo($inner);

            $.each(opt.items, function(i, v) {

                $list.append(opt.paint($list, i + 1, v));
            });

            painter.mergeList($list);

            return $domain;
        },

        // 按 data-merge 合并明细: 材料=nid+单位, 工费/工时=cnid; 多条时生成合并行, 原明细收在其下可展开(增删后重复调用即可)
        mergeList: function($list) {

            var opened = {}, groups = {}, keys = [];

            $list.children('.np-group.np-open').each(function() {

                opened[$(this).attr('data-merge')] = true;
            });

            $list.children('.np-group').remove();

            $list.children('.np-item[data-merge]').each(function() {

                var key = $(this).attr('data-merge');

                if (!groups[key]) {
                    groups[key] = [];
                    keys.push(key);
                }

                groups[key].push($(this));
            });

            $.each(keys, function(i, key) {

                var $rows = groups[key];
                var isMerged = $rows.length > 1;
                var isOpen = isMerged && !!opened[key];

                if (isMerged)
                    painter.createGroup(key, i + 1, $rows, isOpen).appendTo($list);

                $.each($rows, function(j, $row) {

                    $row.toggleClass('np-child', isMerged).toggleClass('hide', isMerged && !isOpen).appendTo($list);
                    $row.children('.np-idx').text(isMerged ? (i + 1) + '.' + (j + 1) : i + 1);
                });
            });
        },

        // 合并行: 数量/总额按增减方向求和; 单价或单位不一致时无法合并的列显示"-"
        createGroup: function(key, index, $rows, isOpen) {

            var items = $.map($rows, function($row) {

                return $row.data('item');
            });
            var first = items[0];

            var sum = function(func) {

                var total = 0;

                $.each(items, function(i, v) {

                    total = utils.changeThrDecimal(utils.accAdd(total, utils.accMul(func(v), v.atttype == "0" ? 1 : -1)));
                });

                return total;
            };

            var isSame = function(func) {

                return $.grep(items, function(v) {

                    return func(v) != func(first);
                }).length == 0;
            };

            var cell = function(total, unit) {

                return ["np-num", Math.abs(total) + (unit ? ' ' + unit : ''), total < 0];
            };

            var name, cells;

            if (first.noods) {

                name = first.noods.name;
                cells = [
                    cell(sum(function(v) { return v.normnum || 0; }), first.normunit),
                    cell(sum(function(v) { return v.storenum || 0; }), first.storeunit)
                ];
            } else {

                var sameUnit = isSame(function(v) { return v.unit || ''; });
                var samePrice = isSame(painter.itemPrice);

                name = first.constructionNode.name;
                cells = [
                    ["np-num", samePrice ? painter.itemPrice(first) : "-"],
                    sameUnit ? cell(sum(painter.itemNum)) : ["np-num", "-"],
                    cell(sum(painter.itemTotal))
                ];
            }

            var $group = $('<li></li>').addClass('np-group ns-line').toggleClass('np-open', isOpen).attr("data-merge", key);

            $('<span></span>').addClass('np-idx ns-muted').text(index).appendTo($group);

            $.each([["ns-lname", name]].concat(cells), function(i, v) {

                $('<span></span>').addClass(v[0]).toggleClass('ns-minus', !!v[2]).text(v[2] ? '-' + v[1] : v[1]).appendTo($group);
            });

            $('<span></span>').addClass('np-type').append($('<i></i>').addClass('ns-src quota').text('合并' + items.length + '项')).appendTo($group);

            var $btn = $('<button type="button"></button>').addClass('btn btn-minier').text(isOpen ? '收起' : '展开').click(function() {

                var open = !$group.hasClass('np-open');

                $group.toggleClass('np-open', open);
                $btn.text(open ? '收起' : '展开');

                $.each($rows, function(i, $row) {

                    $row.toggleClass('hide', !open);
                });

                return false;
            });

            $('<span></span>').addClass('np-act').append($btn).appendTo($group);

            return $group;
        },

        // 工费/工时的单价、数量、总额(不含增减方向), 换算数量为0时按1计
        itemPrice: function(v) {

            return v.workdays != null ? v.workdays : v.salary;
        },

        itemNum: function(v) {

            return parseFloat(v.trannum == '0' ? 1 : v.num);
        },

        itemTotal: function(v) {

            var trannum = parseFloat(v.trannum == '0' ? 1 : v.trannum);

            return utils.changeThrDecimal(utils.accMul(trannum, utils.accMul(painter.itemNum(v), parseFloat(painter.itemPrice(v)))));
        },

        // 明细行: cells=[[class, 文本, 是否扣减]], 可删除时提供删除按钮
        createLine: function($item, list, qv, cells, typeName, onDelete) {

            $('<span></span>').addClass('np-idx ns-muted').text(list.find("li").length + 1).appendTo($item);

            $.each(cells, function(i, v) {

                $('<span></span>').addClass(v[0]).toggleClass('ns-minus', !!v[2]).text(v[2] ? '-' + v[1] : v[1]).appendTo($item);
            });

            $('<span></span>').addClass('np-type').append($('<i></i>').addClass('ns-src ' + (qv.normtype == 1 ? 'quota' : ({ 1: 'ext', 2: 'ar', 3: 'quota' }[qv.type] || ''))).text(typeName)).appendTo($item);

            var $act = $('<span></span>').addClass('np-act').appendTo($item);

            if (onDelete) {

                $('<button type="button"></button>').addClass('btn btn-minier btn-danger').text('删除').click(function() {

                    onDelete();

                    return false;
                }).appendTo($act);
            }

            return $item;
        },

        // 节点名称, 自定义项附带自定义名称
        nodeTitle: function(qv) {

            var _title = qv.constructionNode.name;

            return qv.name && qv.name != _title ? _title + " (" + qv.name + ")" : _title;
        },

        // 创建添加功能区--打包项
        createDomainTemplete: function(v) {

            var $div = $('<div></div>').addClass('col-xs-12');
            var $label = $('<label></label>').addClass('col-xs-12').appendTo($div);
            var $radio = $('<input>').addClass('ace').attr({
                "name": "quotempl",
                "type": "checkbox"
            }).val(v.npid).appendTo($label);
            var $span = $('<span></span>').addClass('lbl').text(v.name).appendTo($label);
            return $div;
        },

        // 创建添加功能区--附加项
        createNormriceTemplete: function(v) {

            var $form = $("<form></form>").addClass("form-horizontal");

            var $group = $("<div></div>").addClass("form-group").appendTo($form);
            var $label = $("<label></label>").addClass("col-sm-3 control-label no-padding-right").text("附加项").appendTo($group);
            var $div = $("<div></div>").addClass("col-sm-9").appendTo($group);
            var $select = $('<select></select>').attr({
                "name": "quotempla"
            }).addClass('col-xs-10 col-sm-5 v_float v_required').appendTo($div);

            var $group = $("<div></div>").addClass("form-group").appendTo($form);
            var $label = $("<label></label>").addClass("col-sm-3 control-label no-padding-right").text("数量").appendTo($group);
            var $div = $("<div></div>").addClass("col-sm-9").appendTo($group);
            var $num = $('<input>').addClass('col-xs-10 col-sm-5 v_float v_required').attr({
                "type": "text",
                "name": "num"
            }).appendTo($div);

            $.each(v, function(i, j) {

                $select.append("<option value='" + j.naid + "'>" + j.name + "</option>");
            });

            return $form;
        },

        // 材料行
        createQuote: function(list, linenum, qv) {

            var c = constant.quotation().normoodItem;
            var isSub = qv.atttype != "0";
            var deletable = qv.normtype == c.NORMTYPE_PACK_INT || qv.type == c.TYPE_QUOTA_INT;

            var $item = $('<li></li>').addClass('np-item ns-line').prop('title', qv.content || '').attr({
                "data-normnum": qv.normnum,
                "data-storenum": qv.storenum,
                "data-nid": qv.noods.nid,
                "data-merge": [qv.noods.nid, qv.normunit || '', qv.storeunit || ''].join('|'),
                "data-normtype": qv.normtype,
                "data-atttype": qv.atttype
            }).data('item', qv);

            var _typeName = qv.normtype == c.NORMTYPE_PACK_INT ? c.normtype.keys[qv.normtype] : (c.type.keys[qv.type] || "-");

            return painter.createLine($item, list, qv, [
                ["ns-lname", qv.noods.name],
                ["np-num", (qv.normnum || "0") + ' ' + (qv.normunit || ''), isSub],
                ["np-num", (qv.storenum || "0") + ' ' + (qv.storeunit || ''), isSub]
            ], _typeName, deletable ? function() {

                quote.deleteQuote($item, qv.ngiid);
            } : null);
        },

        // 工费行
        normriceQuote: function(list, linenum, qv) {

            var c = constant.quotation().normriceItem;
            var deletable = qv.normtype == c.NORMTYPE_ADD_INT || qv.type == c.TYPE_QUOTA_INT;

            var $item = $('<li></li>').addClass('np-item ns-line').prop('title', qv.npiid).attr({
                "data-salary": qv.salary,
                "data-num": qv.num,
                "data-trannum": qv.trannum,
                "data-name": qv.constructionNode.sort,
                "data-merge": qv.constructionNode.cnid,
                "data-normtype": qv.normtype,
                "data-atttype": qv.atttype
            }).data('item', qv);

            var _typeName = qv.normtype == c.NORMTYPE_ADD_INT ? c.normtype.keys[qv.normtype] : (c.type.keys[qv.type] || "-");

            return painter.createLine($item, list, qv, [
                ["ns-lname", painter.nodeTitle(qv)],
                ["np-num", qv.salary],
                ["np-num", painter.itemNum(qv)],
                ["np-num", painter.itemTotal(qv), qv.atttype != "0"]
            ], _typeName, deletable ? function() {

                quote.deleteNormriceQuote($item, qv.npiid);
            } : null);
        },

        // 工时行
        normtimeQuote: function(list, linenum, qv) {

            var deletable = qv.normtype == 1 || qv.type == 3;

            var $item = $('<li></li>').addClass('np-item ns-line').prop('title', qv.ntiid).attr({
                "data-workdays": qv.workdays,
                "data-num": qv.num,
                "data-trannum": qv.trannum,
                "data-name": qv.constructionNode.sort,
                "data-merge": qv.constructionNode.cnid,
                "data-normtype": qv.normtype,
                "data-atttype": qv.atttype
            }).data('item', qv);

            var _typeName = qv.normtype == 1 ? "附加" : ({ 0: "报价项", 1: "增项", 2: "增减项", 3: "定额" }[qv.type] || "-");

            return painter.createLine($item, list, qv, [
                ["ns-lname", painter.nodeTitle(qv)],
                ["np-num", qv.workdays],
                ["np-num", painter.itemNum(qv)],
                ["np-num", painter.itemTotal(qv), qv.atttype != "0"]
            ], _typeName, deletable ? function() {

                quote.deleteNormtimeQuote($item, qv.ntiid);
            } : null);
        }
    };

    var domain = {
        noewEditDomain: null,

        saveNormoodToDomain: function() {

            var that = this;

            com.focusPage('#addNormoodItem').click(function() {

                if (com.validate("normoodItemModal"))
                    return false;

                quote.addquotationNormood();
                quo.quoModals.$domainTempletModal.modal("hide");
            });
        },
        saveNormoodItemDomain: function() {

            var that = this;

            com.focusPage('#addNormood').click(function() {

                if (com.validate("normoodModal"))
                    return false;

                var _param = {
                    "quotation.qid": quo.quotationId,
                    "normoodItems[0].noods.nid": com.typeahead(quo.items.noodsName),
                    "normoodItems[0].normunit": quo.items.unit.val(),
                    "normoodItems[0].normnum": quo.items.normoNum.val(),
                    "normoodItems[0].storeunit": quo.items.unit.val(),
                    "normoodItems[0].storenum": quo.items.normoNum.val()
                };

                com.post(api.quotation.addNormoodItem, _param, function(res) {

                    var _list = com.focusPage("#normoodItem1");

                    $.each(res.normoodItems, function(i, v) {

                        _list.append(painter.createQuote(_list, _list.find("li").length + 1, v));
                    });

                    painter.mergeList(_list);

                    quo.calculateQuoFees();

                    quo.quoModals.$domainNormoodItemModal.modal("hide");

                }, null, false);

            });
        },
        saveNormriceDoamin: function() {

            var that = this;

            com.focusPage('#addNormriceItem').click(function() {

                if (com.validate("normriceItemModal"))
                    return false;

                quote.addQuotationNormrice();

                quo.quoModals.$domainNormriceModal.modal("hide");
            });
        },
        saveNormriceItemDomain: function() {

            com.focusPage('#addNormrice').click(function() {

                if (com.validate("normriceModal"))
                    return false;

                var options = {
                    "normtion.qid": quo.quotationId,
                    "normriceItem.constructionNode.cnid": quo.items.constructionNode.val(),
                    "normriceItem.name": quo.items.normrName.val(),
                    "normriceItem.num": 1,
                    "normriceItem.trannum": 1,
                    "normriceItem.salary": quo.items.salary.val()
                };

                com.post(api.quotation.addNormriceItem, options, function(res) {

                    var _list = com.focusPage("#normriceItem1");

                    _list.append(painter.normriceQuote(_list, _list.find("li").length + 1, res.normriceItem));

                    painter.mergeList(_list);

                    quo.normriceQuoFees();

                    quo.quoModals.$domainNormriceItemModal.modal("hide");

                }, null, false);

            });
        },
        saveNormtimeItemDomain: function() {

            com.focusPage('#addNormtime').click(function() {

                if (com.validate("normtimeModal"))
                    return false;

                var options = {
                    "normtion.qid": quo.quotationId,
                    "normtimeItem.constructionNode.cnid": quo.items.normtimeConstructionNode.val(),
                    "normtimeItem.name": quo.items.normtName.val(),
                    "normtimeItem.num": 1,
                    "normtimeItem.trannum": 1,
                    "normtimeItem.workdays": quo.items.workdays.val()
                };

                com.post(api.quotation.addNormtimeItem, options, function(res) {

                    var _list = com.focusPage("#normtimeItem1");

                    _list.append(painter.normtimeQuote(_list, _list.find("li").length + 1, res.normtimeItem));

                    painter.mergeList(_list);

                    quo.normtimeQuoFees();

                    quo.quoModals.$domainNormtimeItemModal.modal("hide");

                }, null, false);

            });
        },
        makeNormtionForQuotation: function() {

            // 已拆单也可更新: 后端保留已有明细的数量与确认状态, 只刷新单价/系数/节点/材料等内容
            function make(makeApi) {

                var params = {
                    "normtion.qid": quo.quotationId,
                    "normtion.orderId": quo.orderid,
                    "normtion.moodPrintNum": 0,
                    "normtion.moodTotal": 0,
                    "normtion.mricePriceNum": 0,
                    "normtion.mriceTotal": 0
                };

                com.post(makeApi, params, function() {

                    com.focusPage("#normoodItem1").html('');
                    com.focusPage("#normriceItem1").html('');
                    com.focusPage("#normtimeItem1").html('');

                    quote.makeNormtion();

                    com.showAlert(com.info, "定额更新成功");
                });
            }

            com.focusPage('#makeQuotation').click(function() {

                make(api.quotation.makeNormtion);
            });

            // 只更新其中一类, 另外两类明细不动
            $.each([["#makeNormrice", "工费", api.quotation.makeNormtionForNormrice], ["#makeNormood", "材料", api.quotation.makeNormtionForNormood], ["#makeNormtime", "工时", api.quotation.makeNormtionForNormtime]], function(i, v) {

                com.focusPage(v[0]).click(function() {

                    com.showConfirm("确认按基础数据更新" + v[1] + "定额？未拆单的定额单会重算" + v[1] + "数量, 已拆单的保留数量", function() {

                        make(v[2]);
                    });
                });
            });
        },

        init: function() {

            this.saveNormoodToDomain();
            this.saveNormoodItemDomain();
            this.saveNormriceDoamin();
            this.saveNormriceItemDomain();
            this.saveNormtimeItemDomain();
            this.makeNormtionForQuotation();
        }
    };

    var quote = {

        quoteRecord: [],
        // 增加方法--打包项
        addquotationNormood: function() {

            var npids = com.focusPage("[name='quotempl']:checked");

            var _param = $.extend({
                "quotation.qid": quo.quotationId
            }, quo.basicParams);

            if (!npids.length) {
                return;
            }

            $.each(npids, function(i, v) {

                _param['normoodItems[' + i + '].sid'] = $(v).val();
            });

            com.post(api.quotation.addNormoodItem, _param, function(data) {

                var _items = data.normoodItems;
                var _list = com.focusPage("#normoodItem0");

                $.each(_items, function(i, v) {

                    _list.append(painter.createQuote(_list, _list.find("li").length + 1, v))
                });
            }, null, false);
            quo.calculateQuoFees();
        },

        // 增加方法--附加项
        addQuotationNormrice: function() {

            var npid = com.focusPage("[name='quotempla']").val();
            var num = com.focusPage("[name='num']").val();

            var options = {
                "normtion.qid": quo.quotationId,
                "normriceItem.sid": npid,
                "normriceItem.num": num
            };

            com.post(api.quotation.addNormriceItem, options, function(data) {

                var _list = com.focusPage("#normriceItem3");

                _list.append(painter.normriceQuote(_list, _list.find("li").length + 1, data.normriceItem));

            }, null, false);
            quo.normriceQuoFees();
        },

        makeNormtion: function() {

            quo.normnumtotals = 0;
            quo.storenumtotals = 0;
            quo.normricetotals = 0;
            quo.normtimetotals = 0;

            com.post(api.quotation.queryNormoodItem, {
                "normoodItem.qid": quo.quotationId
            }, function(res) {

                $.each(res.normoodItems, function(i, v) {

                    if (v.normtype == 0) {

                        var _list = com.focusPage("#normoodItem1");

                        quo.normnumtotals = utils.accAdd(quo.normnumtotals, utils.accMul(v.normnum, v.atttype == "0" ? 1 : -1));
                        quo.storenumtotals = utils.accAdd(quo.storenumtotals, utils.accMul(v.storenum, v.atttype == "0" ? 1 : -1));

                        _list.append(painter.createQuote(_list, _list.find("li").length + 1, v));
                    }

                });

            }, null, false);

            com.post(api.quotation.queryNormriceItem, {
                "normriceItem.qid": quo.quotationId
            }, function(res) {

                $.each(res.normriceItems, function(i, v) {

                    if (v.normtype == 0) {

                        var _list = com.focusPage("#normriceItem1");

                        var num = parseFloat(v.trannum == '0' ? 1 : v.num);
                        var trannum = parseFloat(v.trannum == '0' ? 1 : v.trannum);
                        var salary = parseFloat(v.salary);
                        var _total = utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, utils.accMul(num, salary)), v.atttype == "0" ? 1 : -1));

                        quo.normricetotals = utils.changeThrDecimal(utils.accAdd(quo.normricetotals, _total));

                        _list.append(painter.normriceQuote(_list, _list.find("li").length + 1, v));
                    }

                });

            }, null, false);

            com.post(api.quotation.queryNormtimeItem, {
                "normtimeItem.qid": quo.quotationId
            }, function(res) {

                $.each(res.normtimeItems, function(i, v) {

                    if (v.normtype == 0) {

                        var _list = com.focusPage("#normtimeItem1");

                        var num = parseFloat(v.trannum == '0' ? 1 : v.num);
                        var trannum = parseFloat(v.trannum == '0' ? 1 : v.trannum);
                        var workdays = parseFloat(v.workdays);
                        var _total = utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, utils.accMul(num, workdays)), v.atttype == "0" ? 1 : -1));

                        quo.normtimetotals = utils.accAdd(quo.normtimetotals, _total);

                        _list.append(painter.normtimeQuote(_list, _list.find("li").length + 1, v));
                    }

                });

            }, null, false);

            painter.mergeList(com.focusPage("#normoodItem1"));
            painter.mergeList(com.focusPage("#normriceItem1"));
            painter.mergeList(com.focusPage("#normtimeItem1"));

            com.focusPage('#normnumtotals').text(quo.normnumtotals);
            com.focusPage('#storenumtotals').text(quo.storenumtotals);
            com.focusPage('#normricetotals').text(quo.normricetotals);
            com.focusPage('#normtimetotals').text(quo.normtimetotals);

            quo.calculateQuoFees();
            quo.normriceQuoFees();
            quo.normtimeQuoFees();
        },
        deleteQuote: function($quote, _ngiid) {

            var that = this;
            var _params = {};
            var $list = $quote.parent();

            if (!_ngiid) {
                $quote.remove();
            } else {
                $quote.remove();
                _params = $.extend({
                    "normoodItem.ngiid": _ngiid
                }, quo.basicParams);
                com.post(api.quotation.deleteNormoodItem, _params, function(res) {

                }, null, false);
                quo.calculateQuoFees();
            }

            painter.mergeList($list);
        },
        deleteNormriceQuote: function($quote, _npiid) {

            var that = this;
            var _params = {};
            var $list = $quote.parent();

            if (!_npiid) {
                $quote.remove();
            } else {

                $quote.remove();

                _params = $.extend({
                    "normriceItem.npiid": _npiid
                }, quo.basicParams);

                com.post(api.quotation.deleteNormriceItem, _params);

                quo.normriceQuoFees();
            }

            painter.mergeList($list);
        },
        deleteNormtimeQuote: function($quote, _ntiid) {

            var that = this;
            var _params = {};
            var $list = $quote.parent();

            if (!_ntiid) {
                $quote.remove();
            } else {

                $quote.remove();

                _params = $.extend({
                    "normtimeItem.ntiid": _ntiid
                }, quo.basicParams);

                com.post(api.quotation.deleteNormtimeItem, _params);

                quo.normtimeQuoFees();
            }

            painter.mergeList($list);
        },
        init: function() {

        }
    };

    return {
        init: function() {

            quo.historyPage = params.historyPage;

            quo.quotationId = params.quotation.quotation ? params.quotation.quotation.qid : null;
            quo.orderid = params.quotation.orderId;

            var orderId = params.quotation.orderId;
            var editFlg = params.quotation.editFlg;

            editFlg ? quotationId = quo.quotationId : com.post(api.quotation.queryQuotationForDefaultByOrderId, {
                'quotation.orderId': orderId
            }, function(res) {

                quo.quotationId = res.quotation.qid;
            }, null, false);

            if (!quo.quotationId) {

                com.showAlert(com.warning, "默认报价不存在");

                com.switchPage(quo.historyPage);
                return false;
            }

            var quotationFunctionAreas = [{
                "pfaid": 1,
                "name": "打包",
                "functionAreaOrder": 1,
                "functionAreaType": 0,
                "type": 0,
                "total": 0,
                "index": 1,
                "quotationFunctionAreaItems": [],
            }, {
                "pfaid": 2,
                "name": "材料",
                "functionAreaOrder": 2,
                "functionAreaType": 0,
                "type": 1,
                "total": 0,
                "index": 2,
                "quotationFunctionAreaItems": [],
            }];
            var quotationFunctionAreasa = [{
                "pfaid": 3,
                "name": "附加",
                "functionAreaOrder": 3,
                "functionAreaType": 1,
                "type": 3,
                "total": 0,
                "index": 3,
                "quotationFunctionAreaItems1": [],
            }, {
                "pfaid": 4,
                "name": "工费",
                "functionAreaOrder": 4,
                "functionAreaType": 1,
                "type": 1,
                "total": 0,
                "index": 4,
                "quotationFunctionAreaItems1": [],
            }, {
                "pfaid": 5,
                "name": "工时",
                "functionAreaOrder": 5,
                "functionAreaType": 1,
                "type": 1,
                "total": 0,
                "index": 5,
                "quotationFunctionAreaItems1": [],
            }];

            com.post(api.decoration.queryDecorationForCommonByOrderId, {
                "decoration.orderId": quo.orderid
            }, function(res) {

                com.focusPage('#orderId').text(res.decoration.orderId)
                com.focusPage('#address').text(res.decoration.house.village.name + " " + res.decoration.house.houseNumber);
                com.focusPage('#version').text(res.decoration.version.name);
            });

            com.post(api.data.queryConstructionNode, {}, function(res) {

                var sumlist = com.focusPage("#normriceSumList");

                $.each(res.constructionNodes, function(i, v) {

                    var group = $('<div class="form-group"></div>').appendTo(sumlist);

                    $('<label class=" col-md-6 no-padding-right"></label>').text(v.name + "总额").appendTo(group);
                    $('<label class=" col-md-6 no-padding-left normnodesum"></label>').attr("id", "cn_" + v.sort).attr("data-total", 0).text(0).appendTo(group);
                });

                // 创建工时汇总节点
                var normtimesumlist = com.focusPage("#normtimeSumList");

                $.each(res.constructionNodes, function(i, v) {

                    var group = $('<div class="form-group"></div>').appendTo(normtimesumlist);

                    $('<label class=" col-md-6 no-padding-right"></label>').text(v.name + "总额").appendTo(group);
                    $('<label class=" col-md-6 no-padding-left normtimenodesum"></label>').attr("id", "cnt_" + v.sort).attr("data-total", 0).text(0).appendTo(group);
                });

            }, null, false);

            com.initTypeahead('noodsName', api.data.queryNoodsByName, "noods.name", {}, "noodes", "nid", "name", null);

            com.post(api.common.queryMeasurementUnit, {}, function(res) {

                quo.items.unit.bindData(res.measurementUnits, "name", "name");
            }, null, false);

            com.post(api.data.queryConstructionNodeByOrderId, {
                "orderId": quo.orderid
            }, function(res) {

                quo.items.constructionNode.bindData(res.constructionNodes, 'cnid', 'name');
                quo.items.normtimeConstructionNode.bindData(res.constructionNodes, 'cnid', 'name');
            }, null, false);

            com.post(api.quotation.queryNormoodItem, {
                "normoodItem.qid": quo.quotationId
            }, function(res) {

                $.each(res.normoodItems, function(i, v) {

                    if (v.normtype == 0) {
                        quo.normnumtotals = utils.accAdd(quo.normnumtotals, utils.accMul(v.normnum, v.atttype == "0" ? 1 : -1));
                        quo.storenumtotals = utils.accAdd(quo.storenumtotals, utils.accMul(v.storenum, v.atttype == "0" ? 1 : -1));
                        quotationFunctionAreas[1].quotationFunctionAreaItems.push(v);
                    } else {
                        quo.normnumtotal = utils.accAdd(quo.normnumtotal, utils.accMul(v.normnum, v.atttype == "0" ? 1 : -1));
                        quo.storenumtotal = utils.accAdd(quo.storenumtotal, utils.accMul(v.storenum, v.atttype == "0" ? 1 : -1));
                        quotationFunctionAreas[0].quotationFunctionAreaItems.push(v);
                    }
                });
            }, null, false);

            com.post(api.quotation.queryNormriceItem, {
                "normriceItem.qid": quo.quotationId
            }, function(res) {

                $.each(res.normriceItems, function(i, v) {
                    
                    var num = parseFloat(v.trannum == '0' ? 1 : v.num);
                    var trannum = parseFloat(v.trannum == '0' ? 1 : v.trannum);
                    var salary = parseFloat(v.salary);
                    
                    if (v.normtype == 0) {
                        var _total = utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, utils.accMul(num, salary)), v.atttype == "0" ? 1 : -1));
                        quo.normricetotals = utils.changeThrDecimal(utils.accAdd(quo.normricetotals, _total));
                        quotationFunctionAreasa[1].quotationFunctionAreaItems1.push(v);
                    } else {
                        var _total = utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, utils.accMul(num, salary)), v.atttype == "0" ? 1 : -1));
                        quo.normricetotal = utils.changeThrDecimal(utils.accAdd(quo.normricetotal, _total));
                        quotationFunctionAreasa[0].quotationFunctionAreaItems1.push(v);
                    }

                });
            }, null, false);

            com.post(api.quotation.queryNormtimeItem, {
                "normtimeItem.qid": quo.quotationId
            }, function(res) {

                $.each(res.normtimeItems, function(i, v) {

                    var num = parseFloat(v.trannum == '0' ? 1 : v.num);
                    var trannum = parseFloat(v.trannum == '0' ? 1 : v.trannum);
                    var workdays = parseFloat(v.workdays);

                    if (v.normtype == 0) {
                        var _total = utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, utils.accMul(num, workdays)), v.atttype == "0" ? 1 : -1));
                        quo.normtimetotals = utils.changeThrDecimal(utils.accAdd(quo.normtimetotals, _total));
                        quotationFunctionAreasa[2].quotationFunctionAreaItems1.push(v);
                    } else {
                        var _total = utils.changeThrDecimal(utils.accMul(utils.accMul(trannum, utils.accMul(num, workdays)), v.atttype == "0" ? 1 : -1));
                        quo.normtimetotal = utils.changeThrDecimal(utils.accAdd(quo.normtimetotal, _total));
                        quotationFunctionAreasa[2].quotationFunctionAreaItems1.push(v);
                    }

                });
            }, null, false);

            $.each(quotationFunctionAreas, function(i, v) {

                if (v.type == 1)
                    $domain = painter.createdomain(v).appendTo(com.focusPage('#normPartBox'));
            });
            $.each(quotationFunctionAreasa, function(i, v) {

                if (v.type == 1)
                    $domain = painter.nomricedomain(v).appendTo(com.focusPage('#normPartBox'));
            });

            com.focusPage('#normnumtotal').text(quo.normnumtotal);
            com.focusPage('#storenumtotal').text(quo.storenumtotal);

            com.focusPage('#normricetotal').text(quo.normricetotal);

            com.focusPage('#normnumtotals').text(quo.normnumtotals);
            com.focusPage('#storenumtotals').text(quo.storenumtotals);

            com.focusPage('#normricetotals').text(quo.normricetotals);

            com.focusPage('#normtimetotals').text(quo.normtimetotals);

            quo.calculateQuoFees();
            quo.normriceQuoFees();
            quo.normtimeQuoFees();

            quo.init();
            domain.init();
            quote.init();
        }
    };

})();

$(function() {

    QuotationDetail.init();
});
jQuery(function($) {

    // 双模式: 弹窗模式(项目库页"规格"按钮打开, params.data.quotationCtem 必带, 定位单项目) / 独立模式(规格库菜单, 全量分页)
    // 按所在容器判断: params.data 全局共享, 打开过弹窗后会残留项目, 只判参数会使菜单进入误入弹窗模式
    var popupMode = com.focusPage('#quotationFormatContent', '#quotationCtemPopUp').length > 0 && params.data.quotationCtem != null;

    var quotationFormat = {
        qcid: popupMode ? params.data.quotationCtem.qcid : null,
        qfid: null,
        quotationTypes: {},
        // 业务字典(与报价项页同源), 取所属项目的 type; 规格自身 type 为类型ID
        types: constant.data().quotationItem.type.keys,
        items: {
            quotationCtemName: com.focusPage('#quotationCtemName', "#addQuotationFormatModal"),
            format: com.focusPage('#format', "#addQuotationFormatModal"),
            alias: com.focusPage('#alias', "#addQuotationFormatModal"),
            quotationType: com.focusPage('#quotationType', "#addQuotationFormatModal"),
            workType: com.focusPage('#workType', "#addQuotationFormatModal"),
            measurementUnit: com.focusPage('#measurementUnit', "#addQuotationFormatModal"),
            price: com.focusPage('#price', "#addQuotationFormatModal"),
            addPrice: com.focusPage('#addPrice', "#addQuotationFormatModal"),
            subPrice: com.focusPage('#subPrice', "#addQuotationFormatModal"),
            achePrice: com.focusPage('#achePrice', "#addQuotationFormatModal"),
            formula: com.focusPage('#formula', "#addQuotationFormatModal"),
            comment: com.focusPage('#comment', "#addQuotationFormatModal"),
        },
        modals: {
            addQuotationFormatModal: com.focusPage('#addQuotationFormatModal'),
            quotationCormriceModal: com.focusPage('#quotationCormriceModal'),
            quotationCormtimeModal: com.focusPage('#quotationCormtimeModal'),
            quotationCormoodModal: com.focusPage('#quotationCormoodModal'),
        },
        btns: {
            addQuotationFormatBtn: com.focusPage('#addQuotationFormatBtn'),
            quotationFormatBackBtn: com.focusPage('#quotationFormatBackBtn'),
            quotationFormatBtn: com.focusPage('#quotationFormatBtn'),
        },

    };

    var searcher = new Searcher();

    var linebtns = [{
        name: "编辑",
        clazz: "btn-yellow",
        handle: function(v) {

            quotationFormat.qfid = v.qfid;

            // 编辑不支持改所属项目(update服务不处理qcid), 字段恒隐藏避免困惑
            quotationFormat.items.quotationCtemName.parents(".form-group").addClass("hide");

            quotationFormat.items.format.val(v.format);
            quotationFormat.items.alias.val(v.alias);
            quotationFormat.items.quotationType.val(v.type);
            quotationFormat.items.workType.val(v.workType != null ? v.workType.id : "");
            quotationFormat.items.measurementUnit.val(v.unit != null ? v.unit.id : "");
            quotationFormat.items.price.val(v.price);
            quotationFormat.items.addPrice.val(v.addPrice);
            quotationFormat.items.subPrice.val(v.subPrice);
            quotationFormat.items.achePrice.val(v.achePrice);
            quotationFormat.items.formula.val(v.formula != null ? paramToFormula(v.formula) : "");
            quotationFormat.items.comment.val(v.comment);

            quotationFormat.modals.addQuotationFormatModal.modal("show");
        }
    }, {
        name: "定额工费",
        clazz: "btn-inverse",
        handle: function(v) {

            initCormrice(v.qfid);

            quotationFormat.modals.quotationCormriceModal.modal("show");

            return false;
        }
    }, {
        name: "定额工时",
        clazz: "btn-inverse",
        handle: function(v) {

            initCormtime(v.qfid);

            quotationFormat.modals.quotationCormtimeModal.modal("show");

            return false;
        }
    }, {
        name: "定额材料",
        clazz: "btn-inverse",
        handle: function(v) {

            initCormood(v.qfid);

            quotationFormat.modals.quotationCormoodModal.modal("show");

            return false;
        }
    }, {
        name: "删除",
        clazz: "btn-danger",
        handle: function(v) {

            com.post(api.quotation.deleteQuotationFormat, {
                "quotationFormat.qfid": v.qfid
            }, function(e) {

                com.showAlert(com.info, "操作成功");
                searcher.doSearch();
            });
        }
    }, {
        name: "状态",
        type: "switch",
        clazz: "status-lbl",
        handle: function(v, check) {

            com.post(api.quotation.updateQuotationFormatForStatus, {
                "quotationFormat.qfid": v.qfid,
                "quotationFormat.status": check ? 0 : 1
            });

            return false;
        },
        init: function(v) {

            return !v.status;
        }
    }];

    // 条件键: data.js 规则库已注册(quotation-format-*), 提交字段与 pageQuotationFormat/queryQuotationFormatByQcid 白名单对齐
    var conditions = ["data-quotation-format-name", "data-quotation-format-format", "data-quotation-format-workType", "data-quotation-format-type", "data-quotation-format-status", "data-quotation-format-classification", "data-quotation-format-bigcategory", "data-quotation-format-smallcategory"];

    // 条件历史按入口区分: 项目库弹窗 / 规格库菜单各自保留, 互不回填
    var historyName = popupMode ? "quotationCtemFormatPostData" : "quotationFormatPostData";

    if (popupMode) {

        // 弹窗历史仅限同一项目, 换项目打开时清空, 避免带入上个项目的条件
        if (params[historyName] && params[historyName]["quotationFormat.quotationCtem.qcid"] != quotationFormat.qcid) {
            delete params[historyName];
        }

        searcher.set("quotationFormatCondList", "quotationFormatPagenation", "quotationFormatResultList", api.quotation.queryQuotationFormatByQcid, {
            "quotationFormat.quotationCtem.qcid": quotationFormat.qcid
        }, conditions, historyName, "quotationFormats", true);

    } else {

        // 独立模式: 走 pageQuotationFormat 分页接口(base 模式 isPage 缺省=分页路径, 照quotationCtem家法)
        searcher.base("quotationFormatCondList", "quotationFormatPagenation", "quotationFormatResultList", api.quotation.pageQuotationFormat).condition(conditions);

        // 独立模式无弹窗来源, 返回按钮无意义隐藏
        quotationFormat.btns.quotationFormatBackBtn.hide();

        // 导出跟随当前查询条件; 条件历史供导出复用
        searcher.history(historyName);
        searcher.button([{
            id: "addQuotationFormatPage",
            name: "添加",
            clazz: "btn-primary",
            icon: "icon-plus"
        }, {
            id: "exportQuotationFormatPage",
            name: "导出",
            clazz: "btn-success",
            icon: "icon-download-alt"
        }]);
    }

    var lineprops = [];

    if (!popupMode) {

        lineprops.push({
            field: "quotationCtem",
            name: "项目",
            prop: "quotationCtem.name",
            clazz: "grey"
        });
    }

    lineprops.push({
        field: "format",
        name: "规格",
        prop: "format",
        clazz: "grey"
    }, {
        field: "name",
        name: "名称",
        prop: "name",
        clazz: "grey"
    }, {
        field: "alias",
        name: "别名",
        prop: "alias",
        clazz: "grey"
    }, {
        field: "busi",
        name: "业务",
        prop: "quotationCtem.type",
        dataset: quotationFormat.types,
        clazz: "red"
    }, {
        field: "type",
        name: "类型",
        prop: "type",
        dataset: quotationFormat.quotationTypes,
        clazz: "red"
    }, {
        field: "classification",
        name: "分类",
        prop: "quotationCtem.classification.name",
        clazz: "red"
    }, {
        field: "bigCategory",
        name: "大类",
        prop: "quotationCtem.bigCategory.name",
        clazz: "red"
    }, {
        field: "smallCategory",
        name: "小类",
        prop: "quotationCtem.smallCategory.name",
        clazz: "red"
    }, {
        field: "workType",
        name: "工种",
        prop: "workType.name",
        clazz: "grey"
    }, {
        field: "unit",
        name: "单位",
        prop: "unit.name",
        clazz: "grey"
    }, {
        field: "price",
        name: "单价",
        prop: "price",
        clazz: "blue"
    }, {
        field: "addPrice",
        name: "增补价",
        prop: "addPrice",
        clazz: "blue"
    }, {
        field: "subPrice",
        name: "退减价",
        prop: "subPrice",
        clazz: "blue"
    }, {
        field: "achePrice",
        name: "业绩额",
        prop: "achePrice",
        clazz: "blue"
    }, {
        field: "formula",
        name: "公式",
        prop: function(v) {

            return v.formula != null ? paramToFormula(v.formula) : "";
        },
        clazz: "grey"
    }, {
        field: "comment",
        name: "信息",
        prop: "comment",
        clazz: "grey"
    });

    searcher.line("format", lineprops, linebtns).render();

    // 添加(仅独立模式渲染): 与导出并列在分页栏
    com.focusPage('#addQuotationFormatPage', '#quotationFormatPagenation').on("click", openAddQuotationFormat);

    // 导出(仅独立模式, 弹窗模式按钮不渲染绑定空集合无害): 跟随当前查询条件 noPage 全量拉取
    // type 字典复用页面已加载的 quotationFormat.quotationTypes, 金额走 pageQuotationFormat tranargs 已折算
    com.focusPage('#exportQuotationFormatPage', '#quotationFormatPagenation').on("click", function() {

        // 后端不分页查询无筛选条件时返回空(防整表导出, 保留该安全口径): 未带查询条件不导出, 避免静默导出空文件
        var _hasFilter = false;
        $.each(params[historyName] || {}, function(k, v) {
            if (k.indexOf("filters[") == 0 && /\.field$/.test(k) && v) _hasFilter = true;
        });

        if (!_hasFilter || com.focusPage('span[name="totalRecords"]').text() == 0) {
            com.showAlert(com.warning, "请通过条件进行查询");
            return false;
        }

        if (com.focusPage('span[name="totalRecords"]').text() > 2000) {
            com.showAlert(com.warning, "查询结果大于阀值 , 不能完成导出动作");
            return false;
        }

        com.post(api.quotation.pageQuotationFormat, $.extend({}, params[historyName], {
            "paging.noPage": 1
        }), function(res) {

            $.exceler({
                column: [['规格ID', 'qfid'], ['项目ID', 'qcid'], ['项目', 'quotationCtem.name'], ['规格', 'format'], ['名称', 'name'], ['别名', 'alias'], ['业务', 'quotationCtem.type'], ['类型', 'type'], ['分类', 'quotationCtem.classification.name'], ['大类', 'quotationCtem.bigCategory.name'], ['小类', 'quotationCtem.smallCategory.name'], ['工种', 'workType.name'], ['单位', 'unit.name'], ['单价', 'price'], ['增补价', 'addPrice'], ['退减价', 'subPrice'], ['业绩额', 'achePrice'], ['公式', 'formula'], ['信息', 'comment']],
                list: res.paging.data
            }, function(v) {

                v.type = quotationFormat.quotationTypes[v.type];
                v.formula = v.formula != null ? paramToFormula(v.formula) : "";

                if (v.quotationCtem != null) {
                    v.quotationCtem.type = quotationFormat.types[v.quotationCtem.type];
                }
            });
        });
    });

    quotationFormat.btns.quotationFormatBackBtn.click(function() {

        com.closePopup();
    });

    // 打开添加弹窗(独立模式searcher按钮与弹窗模式HTML按钮共用入口)
    function openAddQuotationFormat() {

        quotationFormat.qfid = null;

        // 独立模式需先选所属项目(弹窗模式项目上下文已定, 字段隐藏)
        quotationFormat.items.quotationCtemName.parents(".form-group").toggleClass("hide", popupMode);

        if (!popupMode) {
            quotationFormat.items.quotationCtemName.val("");
            quotationFormat.qcid = null;
        }

        quotationFormat.items.format.val("");
        quotationFormat.items.alias.val("");
        quotationFormat.items.quotationType.val("");
        quotationFormat.items.workType.val("");
        quotationFormat.items.measurementUnit.val("");
        quotationFormat.items.price.val("");
        quotationFormat.items.addPrice.val("");
        quotationFormat.items.subPrice.val("");
        quotationFormat.items.achePrice.val("");
        quotationFormat.items.comment.val("");

        quotationFormat.modals.addQuotationFormatModal.modal("show");
    }

    quotationFormat.btns.addQuotationFormatBtn.click(openAddQuotationFormat);

    // 独立模式: 添加走searcher按钮, HTML静态按钮隐藏(避免双入口); 弹窗模式保留HTML按钮为唯一入口
    if (!popupMode) {
        quotationFormat.btns.addQuotationFormatBtn.addClass("hide");
    }

    quotationFormat.btns.quotationFormatBtn.click(function() {

        if (com.validate('addQuotationFormatModal')) {
            return false;
        }

        // 公式校验(与报价项公式同口径): 关键字白名单外字符=无效参数; 参数化试算失败=运算结果失败
        var formula = quotationFormat.items.formula.val();
        formula = formula == null ? "" : formula;

        if (formula != "" && formula.replace(/(取整|周长|反计价面积|计价面积|面积|举架|洞面|参数|窗面|变量|梁长|梁高)|车运费|税金|管理费|不打折总额|打折总额|楼层|电梯/g, "").replace(/[\+\-\*\/\(\)\|\!\~]/g, "").replace(/[0-9]/g, "") != "") {
            com.showAlert(com.warning, "公式存在无效参数");
            return false;
        }

        if (formula != "" && evals(formulaToParam(formula))) {
            com.showAlert(com.warning, "公式运算结果失败");
            return false;
        }

        // 独立模式下所属项目取 typeahead 选中项(qcid), 未选拦截; 编辑路径不受影响(qfid 更新无需项目)
        if (!popupMode && quotationFormat.qfid == null) {

            var selectQcid = com.typeahead(quotationFormat.items.quotationCtemName);

            if (!selectQcid) {
                com.showAlert(com.warning, "请选择所属项目");
                return false;
            }

            quotationFormat.qcid = selectQcid;
        }

        var url = api.quotation.addQuotationFormat;

        var option = {
            "quotationFormat.format": quotationFormat.items.format.val(),
            "quotationFormat.alias": quotationFormat.items.alias.val(),
            "quotationFormat.type": quotationFormat.items.quotationType.val(),
            "quotationFormat.workType.id": quotationFormat.items.workType.val(),
            "quotationFormat.unit.id": quotationFormat.items.measurementUnit.val(),
            "quotationFormat.price": quotationFormat.items.price.val(),
            "quotationFormat.addPrice": quotationFormat.items.addPrice.val(),
            "quotationFormat.subPrice": quotationFormat.items.subPrice.val(),
            "quotationFormat.achePrice": quotationFormat.items.achePrice.val(),
            "quotationFormat.formula": formulaToParam(formula),
            "quotationFormat.comment": quotationFormat.items.comment.val(),
        };

        if (quotationFormat.qfid != null) {
            url = api.quotation.updateQuotationFormat;
            option["quotationFormat.qfid"] = quotationFormat.qfid;
        } else {
            // 添加路径必带项目: 弹窗模式=上下文qcid, 独立模式=typeahead已校验非空
            option["quotationFormat.quotationCtem.qcid"] = quotationFormat.qcid;
        }

        com.post(url, option, function(e) {

            com.showAlert(com.info, "操作成功");
            searcher.doSearch();

            quotationFormat.modals.addQuotationFormatModal.modal("hide");
        });
    });

    quotationFormat.modals.addQuotationFormatModal.on("hide.bs.modal", function(e) {

        com.clearValidator();
        com.cleanItems(quotationFormat.items);
    });

    // ---------- 基础数据 ----------

    // 独立模式: 添加规格需选所属项目, typeahead 按项目名搜索(queryQuotationCtem 分页0/10, 与项目库页搜索同源)
    if (!popupMode) {

        com.initTypeahead(quotationFormat.items.quotationCtemName, api.quotation.queryQuotationCtem, "quotationCtem.name", {}, "quotationCtems", "qcid", "name", null);
    }

    com.post(api.quotation.queryQuotationType, {}, function(res) {

        quotationFormat.items.quotationType.bindData(res.quotationTypes, "id", "name");

        $.each(res.quotationTypes, function(i, v) {

            quotationFormat.quotationTypes[v.id] = v.name;
        });
    }, null, false);

    com.post(api.common.queryWorkType, {}, function(res) {

        quotationFormat.items.workType.bindData(res.workTypes, "id", "name");
    });

    com.post(api.common.queryMeasurementUnit, {}, function(res) {

        quotationFormat.items.measurementUnit.bindData(res.measurementUnits, "id", "name");
    });

    com.post(api.data.queryMeasurementUnit, {}, function(res) {

        cormrice.items.unit.bindData(res.measurementUnits, "name", "name");
        cormtime.items.unit.bindData(res.measurementUnits, "name", "name");
        cormood.items.normunit.bindData(res.measurementUnits, "name", "name");
        cormood.items.storeunit.bindData(res.measurementUnits, "name", "name");
    });

    com.post(api.data.queryConstructionNode, {}, function(res) {

        cormrice.items.node.bindData(res.constructionNodes, "cnid", "name");
        cormtime.items.node.bindData(res.constructionNodes, "cnid", "name");
    });

    // ---------- 定额行渲染(工费/工时/材料共用) ----------

    function drawNormLine($ul, title, propertyArr, delApi, delOption) {

        var $liLine = $('<li></li>').addClass('item-orange clearfix');
        var $h3 = $('<h3></h3>').addClass('oid').append($('<small></small>').addClass('blue').html(title));
        var $ulProperty = $('<ul></ul>').addClass('list-unstyled fl-inline-list clearfix');
        var $divBtnWrap = $('<div></div>').addClass('pull-right action-buttons');
        var $btnDel = $('<a></a>').addClass('btn btn-minier btn-danger').html('删除');

        $.each(propertyArr, function(index, value) {

            var $liProperty = $('<li></li>');
            $('<strong></strong>').html(value[0]).appendTo($liProperty);
            $('<b></b>').html(value[1]).addClass(value[2]).appendTo($liProperty);
            $liProperty.appendTo($ulProperty);
        });

        $divBtnWrap.append($btnDel).appendTo($h3);

        $liLine.append($h3).append($ulProperty).appendTo($ul);

        $btnDel.click(function() {

            com.post(delApi, delOption, function(e) {

                com.showAlert(com.info, "操作成功");
                $liLine.remove();
            });
        });
    }

    // ---------- 定额工费 ----------

    var cormrice = {
        qfid: null,
        items: {
            node: com.focusPage('#crNode', "#quotationCormriceModal"),
            unit: com.focusPage('#crUnit', "#quotationCormriceModal"),
            trannum: com.focusPage('#crTrannum', "#quotationCormriceModal"),
            salary: com.focusPage('#crSalary', "#quotationCormriceModal")
        },
        btns: {
            saveBtn: com.focusPage('#quotationCormriceSaveBtn', "#quotationCormriceModal")
        }
    };

    function initCormrice(qfid) {

        cormrice.qfid = qfid;

        com.post(api.data.queryCormriceByQfid, {
            "cormrice.qfid": qfid
        }, function(res) {

            var $ul = com.focusPage('#quotationCormriceList').html(null);

            $.each(res.cormrices, function(i, v) {

                drawNormLine($ul, v.constructionNode.name, [["定额单位: ", v.unit, "gray"], ["转换量: ", v.trannum, "blue"], ["工费: ", v.salary, "blue"]], api.data.deleteCormrice, {
                    "cormrice.cpid": v.cpid
                });
            });
        });
    }

    function saveCormrice() {

        if (com.validate('quotationCormriceModal')) {
            return false;
        }

        com.post(api.data.addCormrice, {
            "cormrice.constructionNode.cnid": cormrice.items.node.val(),
            "cormrice.unit": cormrice.items.unit.val(),
            "cormrice.trannum": cormrice.items.trannum.val(),
            "cormrice.salary": cormrice.items.salary.val(),
            "cormrice.qfid": cormrice.qfid
        }, function(e) {

            com.showAlert(com.info, "操作成功");
            initCormrice(cormrice.qfid);
        });
    }

    cormrice.btns.saveBtn.bindClick(saveCormrice);

    quotationFormat.modals.quotationCormriceModal.on("hide.bs.modal", function(e) {

        com.clearValidator();
        com.cleanItems(cormrice.items);
    });

    // ---------- 定额工时 ----------

    var cormtime = {
        qfid: null,
        items: {
            node: com.focusPage('#ctNode', "#quotationCormtimeModal"),
            unit: com.focusPage('#ctUnit', "#quotationCormtimeModal"),
            trannum: com.focusPage('#ctTrannum', "#quotationCormtimeModal"),
            workdays: com.focusPage('#ctWorkdays', "#quotationCormtimeModal")
        },
        btns: {
            saveBtn: com.focusPage('#quotationCormtimeSaveBtn', "#quotationCormtimeModal")
        }
    };

    function initCormtime(qfid) {

        cormtime.qfid = qfid;

        com.post(api.data.queryCormtimeByQfid, {
            "cormtime.qfid": qfid
        }, function(res) {

            var $ul = com.focusPage('#quotationCormtimeList').html(null);

            $.each(res.cormtimes, function(i, v) {

                drawNormLine($ul, v.constructionNode.name, [["定额单位: ", v.unit, "gray"], ["转换量: ", v.trannum, "blue"], ["工时(天): ", v.workdays, "blue"]], api.data.deleteCormtime, {
                    "cormtime.ctid": v.ctid
                });
            });
        });
    }

    function saveCormtime() {

        if (com.validate('quotationCormtimeModal')) {
            return false;
        }

        com.post(api.data.addCormtime, {
            "cormtime.constructionNode.cnid": cormtime.items.node.val(),
            "cormtime.unit": cormtime.items.unit.val(),
            "cormtime.trannum": cormtime.items.trannum.val(),
            "cormtime.workdays": cormtime.items.workdays.val(),
            "cormtime.qfid": cormtime.qfid
        }, function(e) {

            com.showAlert(com.info, "操作成功");
            initCormtime(cormtime.qfid);
        });
    }

    cormtime.btns.saveBtn.bindClick(saveCormtime);

    quotationFormat.modals.quotationCormtimeModal.on("hide.bs.modal", function(e) {

        com.clearValidator();
        com.cleanItems(cormtime.items);
    });

    // ---------- 定额材料 ----------

    var cormood = {
        qfid: null,
        items: {
            noodsName: com.focusPage('#cmNoodsName', "#quotationCormoodModal"),
            normunit: com.focusPage('#cmNormunit', "#quotationCormoodModal"),
            normnum: com.focusPage('#cmNormnum', "#quotationCormoodModal"),
            storeunit: com.focusPage('#cmStoreunit', "#quotationCormoodModal"),
            storenum: com.focusPage('#cmStorenum', "#quotationCormoodModal"),
            price: com.focusPage('#cmPrice', "#quotationCormoodModal")
        },
        btns: {
            saveBtn: com.focusPage('#quotationCormoodSaveBtn', "#quotationCormoodModal")
        }
    };

    com.initTypeahead(cormood.items.noodsName, api.data.queryNoodsByName, "noods.name", {}, "noodes", "nid", "name", null);

    function initCormood(qfid) {

        cormood.qfid = qfid;

        com.post(api.data.queryCormoodByQfid, {
            "cormood.qfid": qfid
        }, function(res) {

            var $ul = com.focusPage('#quotationCormoodList').html(null);

            $.each(res.cormoods, function(i, v) {

                drawNormLine($ul, v.name, [["定额单位: ", v.normunit, "gray"], ["定额数量: ", v.normnum, "blue"], ["库房单位: ", v.storeunit, "gray"], ["库房数量: ", v.storenum, "blue"], ["价格: ", v.price, "blue"]], api.data.deleteCormood, {
                    "cormood.cgid": v.cgid
                });
            });
        });
    }

    function saveCormood() {

        if (com.validate('quotationCormoodModal')) {
            return false;
        }

        com.post(api.data.addCormood, {
            "cormood.noods.nid": com.typeahead(cormood.items.noodsName),
            "cormood.name": cormood.items.noodsName.val(),
            "cormood.normunit": cormood.items.normunit.val(),
            "cormood.normnum": cormood.items.normnum.val(),
            "cormood.storeunit": cormood.items.storeunit.val(),
            "cormood.storenum": cormood.items.storenum.val(),
            "cormood.price": cormood.items.price.val(),
            "cormood.qfid": cormood.qfid
        }, function(e) {

            com.showAlert(com.info, "操作成功");
            initCormood(cormood.qfid);
        });
    }

    cormood.btns.saveBtn.bindClick(saveCormood);

    quotationFormat.modals.quotationCormoodModal.on("hide.bs.modal", function(e) {

        com.clearValidator();
        com.cleanTypeahead("cmNoodsName");
        com.cleanItems(cormood.items);
    });

    // ---------- 公式转换(与报价项公式同口径, 照quotationItem.js) ----------

    function formulaToParam(formula) {

        return formula.replace(/取整/g, "!").replace(/周长/g, "{a}").replace(/反计价面积/g, "{j}").replace(/计价面积/g, "{k}").replace(/面积/g, "{b}").replace(/举架/g, "{c}").replace(/洞面/g, "{d}").replace(/窗面/g, "{f}").replace(/梁长/g, "{h}").replace(/梁高/g, "{i}").replace(/参数/g, "{e}").replace(/变量/g, "{g}").replace(/楼层/g, "{o}").replace(/电梯/g, "{of}").replace(/税金/g, "{u}").replace(/管理费/g, "{v}").replace(/不打折总额/g, "{x}").replace(/打折总额/g, "{y}").replace(/车运费/g, "{z}");
    }

    function paramToFormula(param) {

        return param.replace(/\!/g, "取整").replace(/\{a\}/g, "周长").replace(/{j}/g, "反计价面积").replace(/{k\}/g, "计价面积").replace(/\{b\}/g, "面积").replace(/\{c\}/g, "举架").replace(/\{d\}/g, "洞面").replace(/\{f\}/g, "窗面").replace(/\{h\}/g, "梁长").replace(/\{i\}/g, "梁高").replace(/\{e\}/g, "参数").replace(/\{g\}/g, "变量").replace(/{o\}/g, "楼层").replace(/{of\}/g, "电梯").replace(/{u\}/g, "税金").replace(/{v\}/g, "管理费").replace(/{x\}/g, "不打折总额").replace(/{y\}/g, "打折总额").replace(/{z\}/g, "车运费");
    }

    function evals(formula) {

        formula = formula.replace(/\!\s*\(/g, "Math.ceil(");

        formula = com.format(formula, {
            "a": 1,
            "j": 1,
            "k": 1,
            "b": 1,
            "c": 1,
            "d": 1,
            "e": 1,
            "f": 1,
            "g": 1,
            "h": 1,
            "i": 1,
            "o": 1,
            "of": 1,
            "u": 1,
            "v": 1,
            "x": 1,
            "y": 1,
            "z": 1,
        });

        var res = new Function("return function(){return " + formula + "}")()();

        return isNaN(res) || !Number.isFinite(res);
    }
});

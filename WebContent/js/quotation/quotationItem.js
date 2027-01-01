$(function() {

    var quotationItem = {

        saveBtn: com.focusPage("#saveBtn"),
        cancelBtn: com.focusPage("#cancelBtn"),
        updateBtn: com.focusPage("#btnUpdate"),
        updateCostBtn: com.focusPage("#updateCostBtn"),

        modals: {
            quotationItemModal: com.focusPage("#quotationItemModal"),
            selectItemModal: com.focusPage("#selectItemModal"),
            updateModal: com.focusPage("#updateModal"),
            updateCostModal: com.focusPage("#updateCostModal"),
            updateQfidModal: com.focusPage("#updateQfidModal"),
        },

        items: {
            qiid: com.focusPage("#qiid"),
            no: com.focusPage("#no").prop("placeholder", "格式: (QI_00001)"),
            name: com.focusPage("#name"),
            alias: com.focusPage("#alias"),
            version: com.focusPage("#version"),
            type: com.focusPage("#type", "#quotationItemModal"),
            quotationType: com.focusPage("#quotationType"),
            quotationClassification: com.focusPage("#quotationClassification"),
            quotationBigCategory: com.focusPage("#quotationBigCategory"),
            quotationSmallCategory: com.focusPage("#quotationSmallCategory"),
            measurementUnit: com.focusPage("#measurementUnit"),
            workType: com.focusPage("#workType"),
            comment: com.focusPage("#comment"),
            unitPrice: com.focusPage("#unitPrice"),
            addPrice: com.focusPage("#addPrice"),
            subPrice: com.focusPage("#subPrice"),
            cost: com.focusPage("#cost"),
            achePrice: com.focusPage("#achePrice"),
            achePrices: com.focusPage("#achePrices"),
            formula: com.focusPage("#formula"),
            qfidItemName: com.focusPage("#qfidItemName"),
            qfidItemOld: com.focusPage("#qfidItemOld"),
        },

        editFlag: false,
        repeatFlg: false,

        args: {
            qiid: null,
            qfid: null, // 绑定规格: 目标qfid(typeahead选中带出)
        },

        qcid: null,

        versions: [],

        types: [],

        validator: {
            region: {
                type: "v_quotation_no",
                regex: /^QI_\d{5}$/,
                errorMsg: "请以QI_作为前缀 , 之后以五个位数字组成(如QI_00001)."
            }
        }
    };

    var quotation = {
        pageType: params.urlLoadParams.type
    };

    quotationItem.updateBtn.on("click", update);

    $.extend(com.validator, quotationItem.validator);

    quotationItem.types = constant.data().quotationItem.type.keys;

    quotationItem.items.type.bindData(constant.data().quotationItem.type.datas.slice(0, 6), "key", "value");

    com.post(api.quotation.queryQuotationType, {}, function(a) {

        quotationItem.items.quotationType.bindData(a.quotationTypes, "id", "name");
        quotationItem.items.quotationType.prepend("<option value='0' selected='selected'>请选择</option>");
    }, null, false);

    com.post(api.quotation.queryQuotationClassification, {}, function(a) {

        quotationItem.items.quotationClassification.bindData(a.quotationClassifications, "id", "name");
    });

    com.post(api.common.queryMeasurementUnit, {}, function(a) {

        quotationItem.items.measurementUnit.bindData(a.measurementUnits, "id", "name");
    });

    com.post(api.common.queryWorkType, {}, function(a) {

        quotationItem.items.workType.bindData(a.workTypes, "id", "name");
    });

    com.post(api.quotation.queryQuotationVersion, {}, function(a) {

        quotationItem.versions = a.quotationVersions;

        quotationItem.items.version.bindData(a.quotationVersions, "no", "name");
    });

    // 绑定规格: 名称选择带出目标qfid(与编辑弹窗同源接口, 独立实例)
    com.initTypeahead('qfidItemName', api.quotation.queryQuotationFormat, "quotationFormat.pinyin", {}, "quotationFormats", "qfid", "name", function(i, key, value) {

        quotationItem.args.qfid = key;

        return value;
    }, null, false);

    com.initTypeahead('name', api.quotation.queryQuotationFormat, "quotationFormat.pinyin", {}, "quotationFormats", "qfid", "name", function(i, key, value) {

        var _quotationFormat = $.grep(i, function(d) {
            return d.qfid == key;
        })[0];

        // 编辑不可更改关联(未绑定项走绑定规格), 仅未关联项可改名称文本
        if (quotationItem.editFlg)
            return value;

        quotationItem.qfid = key;
        quotationItem.qcid = _quotationFormat != null ? _quotationFormat.qcid : null;

        // 关联format自动填充: 类型联动加载大小类选项后, 别名/单位/工种/四价/说明随format带入(价格tranargs已换算为元)
        if (_quotationFormat != null) {

            quotationItem.items.quotationType.val(_quotationFormat.type);
            queryQuotationBigCategory(_quotationFormat.type);
            queryQuotationSmallCategory(_quotationFormat.type);

            quotationItem.items.alias.val(_quotationFormat.alias || value); // 别名默认取名称, 可修改
            quotationItem.items.workType.val(_quotationFormat.workType != null ? _quotationFormat.workType.id : "");
            quotationItem.items.measurementUnit.val(_quotationFormat.unit != null ? _quotationFormat.unit.id : "");
            quotationItem.items.addPrice.val(_quotationFormat.addPrice);
            quotationItem.items.unitPrice.val(_quotationFormat.price);
            quotationItem.items.subPrice.val(_quotationFormat.subPrice);
            quotationItem.items.achePrices.val(_quotationFormat.achePrice);
            quotationItem.items.formula.val(com.checkNull(paramToFormula(_quotationFormat.formula), ""));
            quotationItem.items.comment.val(com.checkNull(_quotationFormat.comment, ""));
        }

        return value;
    }, null, false);

    // 绑定规格: 选中后再改动名称须重新选择, 防止提交旧规格
    quotationItem.items.qfidItemName.on("input", function() {

        quotationItem.args.qfid = null;
    });

    // 关联项名称须与规格一致: 选中规格后再改动名称即取消关联, 需重新选择(flselect赋值只触发change, 不触发input)
    quotationItem.items.name.on("input", function() {

        if (quotationItem.editFlg)
            return;

        quotationItem.qfid = null;
        quotationItem.qcid = null;
    });

    quotationItem.items.no.on("blur", function() {

        checkItemName();
    });

    quotationItem.items.version.on("change", function() {

        checkItemName();
    });

    quotationItem.items.quotationType.change(function() {

        var quotationType = $(this).val();

        if (quotationType != 2) {
            quotationItem.items.unitPrice.removeAttr('readonly').val('');
        }

        if (quotationType == false) {
            openModal();
            return false;
        } else {
            queryQuotationBigCategory(quotationType);
            queryQuotationSmallCategory(quotationType);
        }

    });

    quotationItem.modals.quotationItemModal.on('hide.bs.modal', function() {

        com.clearValidator();
        com.clearValidator("no", true);
        com.cleanItems(quotationItem.items);
        quotationItem.qcid = null;
        quotationItem.qfid = null;
    });

    quotationItem.modals.updateQfidModal.on('hide.bs.modal', function() {

        com.clearValidator();
        com.cleanItems({ qfidItemName: quotationItem.items.qfidItemName });
        quotationItem.args.qfid = null;
    });

    quotationItem.saveBtn.bindClick(saveData);

    /**
     * 回调函数必须提供 init(tableId, result.list)方法 tableId ,用来显示的div的id result.list 列表的json数组
     */
    var displayFunc = (function() {

        var renderList = function(tableId, listData) {

            var $tableWrap = com.focusPage('#' + tableId);
            var $ul = $('<ul></ul>').addClass('item-list fl-table-list ui-sortable');

            if (listData && listData.length) {
                $.each(listData, function(i, v) {

                    var $liLine = creatLine(v);

                    $liLine.appendTo($ul);
                });

                $ul.appendTo($tableWrap);
            }
        };

        var creatLine = function(v) {

            var $liLine = $('<li></li>').addClass('item-orange clearfix');
            var $h3 = $('<h3></h3>').addClass('oid').append($('<small></small>').addClass('blue').html(' ' + v.name));
            var $ulProperty = $('<ul></ul>').addClass('list-unstyled fl-inline-list clearfix');
            var $ulAccess = $('<ul></ul>').addClass('list-unstyled fl-inline-list clearfix');
            var $divBtnWrap = $('<div></div>').addClass('pull-right action-buttons');

            var $btnEdit = $('<a></a>').addClass('btn btn-minier btn-yellow').html('编辑');
            var $btnCopySoods = $('<a></a>').addClass('btn btn-minier btn-pink').html('选材复制');
            var $btnSelection = $('<a></a>').addClass('btn btn-minier btn-success').html('选材');
            var $btnNormood = $('<a></a>').addClass('btn btn-minier btn-warning').html('定额材料');
            var $btnNormrice = $('<a></a>').addClass('btn btn-minier btn-inverse').html('定额工费');
            var $btnNormtime = $('<a></a>').addClass('btn btn-minier btn-info').html('定额工时');
            var $btnRtem = $('<a></a>').addClass('btn btn-minier btn-success').html('关联');
            var $btnPrice = $('<a></a>').addClass('btn btn-minier btn-purple').html('价格');
            var $btnFormula = $('<a></a>').addClass('btn btn-minier btn-pink').html('公式');
            var $btnCost = $('<a></a>').addClass('btn btn-minier btn-purple').html('成本');
            var $btnUpdateQfid = $('<a></a>').addClass('btn btn-minier btn-yellow').html('绑定规格').toggleClass('hide', v.qfid > 0); // 仅未绑定项可绑定, 绑定后不可更改

            // 启用禁用
            var $btnStatus = $('<div></div>').addClass('pull-right');
            var $statusSwitch = $('<input/>').addClass('ace ace-switch ace-switch-5').prop({
                "type": "checkbox"
            });
            var $span = $('<span></span>').addClass('lbl status-lbl');

            // 是否打折
            var $btnDiscount = $('<div></div>').addClass('pull-right');
            var $discountSwitch = $('<input/>').addClass('ace ace-switch ace-switch-5').prop({
                "type": "checkbox"
            });
            var $dspan = $('<span></span>').addClass('lbl discount-lbl');

            // 重要标记
            var $btnImportant = $('<div></div>').addClass('pull-right');
            var $importantSwitch = $('<input/>').addClass('ace ace-switch ace-switch-5').prop({
                "type": "checkbox"
            });
            var $ispan = $('<span></span>').addClass('lbl important-lbl');

            var no = v.version.offset == 0 ? "-" : "QI_" + (Array(5).join('0') + (v.qiid - v.version.offset)).slice(-5);

            var $text = $('<text>' + v.version.name + '</text>').click(function() {

                tools.quotation.version($(this), v.version.no);
            });

            v.formula = v.formula != null ? v.formula : "";

            var propertyArr = [["编号: ", no, "grey"], ["别名: ", v.alias, "grey"], ["规格: ", v.format ? (v.format.name && v.format.format ? v.format.name + "-" + v.format.format : (v.format.name || v.format.format || "-")) : "-", "grey"], ["版本: ", $text, "grey"], ["业务: ", quotationItem.types[v.type], "red"], ["类型: ", v.category.name, "red"], ["分类: ", v.classification.name, "red"], ["大类: ", v.bigCategory.name, "red"], ["小类: ", v.smallCategory.name, "red"], ["单位: ", v.unit.name, "red"], ["工种: ", v.workType.name, "red"], ["状态: ", constant.data().common.status.keys[v.status], "red"], ["说明: ", v.comment, "grey"], ];
            var accessArr = [];

            switch (quotation.pageType) {
                case "selection":

                    $divBtnWrap.append($btnSelection).append($btnCopySoods).appendTo($h3);
                    break;
                case "norm":

                    $divBtnWrap.append($btnNormtime).append($btnNormrice).append($btnNormood).appendTo($h3);
                    break;
                case "finance":

                    accessArr = [["增补价 :", v.addPrice, "blue"], ["单价: ", v.unitPrice, "blue"], ["退减价: ", v.subPrice, "blue"], ["成本:", v.cost, "blue"], ["业绩额:", v.achePrice, "blue"]];
                    $divBtnWrap.append($btnCost).appendTo($h3);
                    break;
                default:

                    accessArr = [["增补价 :", v.addPrice, "blue"], ["单价: ", v.unitPrice, "blue"], ["退减价: ", v.subPrice, "blue"], ["业绩额:", v.achePrice, "blue"], ["公式:", paramToFormula(v.formula), "grey"]];

                    // 对于定额类型(type==3)的报价项，显示定额工时按钮
                    if (v.type == 3) {
                        $divBtnWrap.append($btnNormtime).append($btnRtem).append($btnPrice).append($btnFormula).append($btnUpdateQfid).append($btnEdit).append($btnDiscount).append($btnImportant).append($btnStatus).appendTo($h3);
                    } else {
                        $divBtnWrap.append($btnRtem).append($btnPrice).append($btnFormula).append($btnUpdateQfid).append($btnEdit).append($btnDiscount).append($btnImportant).append($btnStatus).appendTo($h3);
                    }
            }

            $.each(propertyArr, function(index, value) {

                var $liProperty = $('<li></li>');
                $('<strong></strong>').html(value[0]).appendTo($liProperty);
                $('<b></b>').html(value[1]).addClass(value[2]).appendTo($liProperty);
                $liProperty.appendTo($ulProperty);
            });

            $.each(accessArr, function(index, value) {

                var $liProperty = $('<li></li>');
                $('<strong></strong>').html(value[0]).appendTo($liProperty);
                $('<b></b>').html(value[1]).addClass(value[2]).appendTo($liProperty);
                $liProperty.appendTo($ulAccess);
            });

            $btnStatus.append($('<span></span>').addClass('switch-lbl-name').text('状态')).append($statusSwitch).append($span);
            $btnDiscount.append($('<span></span>').addClass('switch-lbl-name').text('折扣')).append($discountSwitch).append($dspan);
            $btnImportant.append($('<span></span>').addClass('switch-lbl-name').text('重要标记')).append($importantSwitch).append($ispan);

            $liLine.append($h3).append($ulProperty).append($ulAccess);

            $btnEdit.click(function() {

                queryQuotationBigCategory(v.qtid);
                queryQuotationSmallCategory(v.qtid);
                edit(v);
            });

            $btnCopySoods.click(function() {

                quotationItem.modals.selectItemModal.modal("show");
                initQuotationItemList(v.version.no);

                quotationItem.args.qiid = v.qiid;
            });

            $btnSelection.click(function() {

                params.data.quotationItem = v;

                com.popup4page("#createSoodsPopUp", "/views/data/soods2create.html", "添加选材");
            });

            $btnNormood.click(function() {

                params.data.quotationItem = v;

                params.urlLoadParams.pageType = "query";

                com.popup4page("#normoodPopUp", "/views/data/normood.html", "定额材料");
            });

            $btnNormrice.click(function() {

                params.data.quotationItem = v;

                params.urlLoadParams.pageType = "query";

                com.popup4page("#normricePopUp", "/views/data/normrice.html", "定额工费");
            });

            $btnNormtime.click(function() {

                params.data.quotationItem = v;

                params.urlLoadParams.pageType = "query";

                com.popup4page("#normtimePopUp", "/views/data/normtime.html", "定额工时");
            });

            $btnRtem.click(function() {

                params.data.quotationItem = v;

                params.urlLoadParams.pageType = "query";

                com.popup4page("#quotationRtemPopUp", "/views/quotation/quotationRtem.html", "关联报价项");

            });

            $btnPrice.click(function() {

                params.data.quotationItem = v;

                params.urlLoadParams.pageType = "query";

                com.popup4page("#quotationPricePopUp", "/views/quotation/quotationPrice.html", "价格");
            });

            $btnFormula.click(function() {

                quotationItem.args.qiid = v.qiid;

                quotationItem.items.formula.val(paramToFormula(v.formula));

                quotationItem.modals.updateModal.modal("show");
            });

            $btnCost.click(function() {

                quotationItem.args.qiid = v.qiid;

                updateCost(v);
            });

            // 绑定规格: 仅未绑定项, 名称与所属项目随规格, 不级联定额(后端记normchanerecord type=8)
            $btnUpdateQfid.click(function() {

                quotationItem.args.qiid = v.qiid;
                quotationItem.args.qfid = null;

                quotationItem.items.qfidItemOld.text(v.name);

                quotationItem.modals.updateQfidModal.modal("show");
            });

            !v.status && $statusSwitch.prop("checked", true);
            $statusSwitch.switchBtn("status-lbl").on("click", function() {

                $statusSwitch.prop("checked") ? (updateStatus(v.qiid, 0, function() {

                    $statusSwitch.removeAttr("checked");
                })) : (updateStatus(v.qiid, 1, function() {

                    $statusSwitch.prop("checked");
                }));
            });

            v.discount && $discountSwitch.prop("checked", true);
            $discountSwitch.switchBtn("discount-lbl").on("click", function() {

                $discountSwitch.prop("checked") ? (updateDiscount(v.qiid, 1, function() {

                    $discountSwitch.removeAttr("checked");
                })) : (updateDiscount(v.qiid, 0, function() {

                    $discountSwitch.prop("checked");
                }));
            });

            v.isImportant == 1 && $importantSwitch.prop("checked", true);
            $importantSwitch.switchBtn("important-lbl").on("click", function() {

                $importantSwitch.prop("checked") ? updateImportant(v.qiid, 1) : updateImportant(v.qiid, 0);
            });

            return $liLine;
        };

        return {
            init: function(tableId, listData) {

                com.focusPage('#' + tableId).html(null);
                renderList(tableId, listData);
            },
            drawLine: function(v) {

                return creatLine(v);
            }
        };
    })();

    var _condArr = ['data-quotation-item-name', 'data-quotation-item-type', 'data-quotation-item-classification', 'data-quotation-item-bigcategory', 'data-quotation-item-smallcategory', 'data-quotation-item-busi', 'data-quotation-version', 'data-quotation-item-status'];
    var quotationItemSeacher = new Searcher();
    quotationItemSeacher.init(_condArr, "condList", api.quotation.pageQuotationItem, function(data) {

        displayFunc.init('resultList', data);
    }, "pagenation", "quotationItemPostData", null, false, null, function() {

        if (quotation.pageType == "selection")
            return false;

        var $adda = $('<a></a>').addClass('btn btn-minier btn-yellow pull-left').attr('name', 'add').css("margin", "0px 3px");
        var $addi = $('<i></i>').addClass('icon-plus bigger-110').appendTo($adda);
        var $addspan = $('<span></span>').text('添加').appendTo($adda);

        var $impa = $('<a></a>').addClass('btn btn-minier btn-success pull-left').attr('name', 'import').css("margin", "0px 3px");
        var $impi = $('<i></i>').addClass('icon-upload bigger-110').appendTo($impa);
        var $impspan = $('<span></span>').text('导入').appendTo($impa);

        var $expa = $('<a></a>').addClass('btn btn-minier btn-warning pull-left').attr('name', 'export').css("margin", "0px 3px");
        var $expi = $('<i></i>').addClass('icon-download-alt bigger-110').appendTo($expa);
        var $expspan = $('<span></span>').text('导出').appendTo($expa);

        if (!quotation.pageType)
            return [$adda, $impa, $expa];

        if (quotation.pageType == "finance")
            return [$adda, $impa, $expa];

    });

    // 添加按钮
    com.focusPage('a[name="add"]', '#pagenation').click(function() {

        quotationItem.editFlg = false;

        quotationItem.items.no.prop("disabled", false);
        quotationItem.items.version.prop("disabled", false);
        quotationItem.items.name.prop("disabled", false);

        quotationItem.modals.quotationItemModal.modal("show");
    });

    // 导入按钮
    com.focusPage('a[name="import"]').on("click", function() {

        com.focusPage('#importModal').modal("show");
    });

    com.uploadify("#import", "上传文件", api.quotation.importQuotationItem, 'btn btn-success col-sm-12', "*.xls;*.xlsx;", {
        'uploadType': 4
    }, 1, function(data) {

        quotationItemSeacher.doSearch();
    });

    // 导出功能
    com.focusPage('a[name="export"]', '#pagenation').click(function() {

        if (com.focusPage('span[name="totalRecords"]').text() == 0) {
            com.showAlert(com.warning, "请通过条件进行查询");
            return false;
        }

        if (com.focusPage('span[name="totalRecords"]').text() > 2000) {
            com.showAlert(com.warning, "查询结果大于阀值 , 不能完成导出动作");
            return false;
        }
        var quotationItemPostData = params.quotationItemPostData;
        com.post(api.quotation.pageQuotationItem, $.extend({}, quotationItemPostData, {
            "paging.noPage": 1
        }), function(res) {

            $.exceler({
                column: [['ID', 'qiid'], ['编号', 'no'], ['名称', 'name'], ['版本', 'version.name'], ['类型', 'category.name'], ['分类', 'classification.name'], ['大类', 'bigCategory.name'], ['小类', 'smallCategory.name'], ['单位', 'unit.name'], ['工种', 'workType.name'], ['增补价', 'addPrice'], ['单价', 'unitPrice'], ['退减价', 'subPrice'], ['是否打折', 'discount'], ['启用/禁用', 'status'], ['说明', 'comment'], ],
                list: res.paging.data,
            }, function(v) {

                v.discount = v.discount == 0 ? '不打折' : '打折';
                v.status = constant.data().common.status.keys[v.status];
            });
        });
    });

    // 编辑按钮
    function edit(b) {

        quotationItem.editFlg = true;
        quotationItem.qfid = b.qfid;

        quotationItem.items.qiid.val(b.qiid);
        quotationItem.items.no.val(b.no);
        quotationItem.items.name.val(b.name);
        quotationItem.items.alias.val(b.alias);

        quotationItem.items.version.val(b.version.no);
        quotationItem.items.type.val(b.type);
        quotationItem.items.quotationType.val(b.category.id);
        quotationItem.items.quotationClassification.val(b.classification.id);
        quotationItem.items.quotationBigCategory.val(b.bigCategory.id);
        quotationItem.items.quotationSmallCategory.val(b.smallCategory.id);
        quotationItem.items.workType.val(b.workType.id);
        quotationItem.items.measurementUnit.val(b.unit.id);

        quotationItem.items.unitPrice.val(b.unitPrice);
        quotationItem.items.addPrice.val(b.addPrice);
        quotationItem.items.subPrice.val(b.subPrice);
        quotationItem.items.achePrices.val(b.achePrice);
        quotationItem.items.no.prop("disabled", true);
        quotationItem.items.version.prop("disabled", true);
        // 已关联规格或强制关联版本: 名称不可修改, 通过别名区分
        quotationItem.items.name.prop("disabled", b.qfid > 0 || b.version.relateFlag == 1);
        quotationItem.items.comment.val(b.comment);

        quotationItem.modals.quotationItemModal.modal("show");
    }

    // 保存
    function saveData() {

        var _quotationType = quotationItem.items.quotationType.val() == false;
        var _quotationBigCategory = quotationItem.items.quotationBigCategory.val() == false;
        var _quotationSmallCategory = quotationItem.items.quotationSmallCategory.val() == false;

        // 版本关联标识约束: relateFlag=1的版本要求名称必须通过选择关联(规格/名称模板); 不强制版本允许手动输入, 无需ctem关联
        var _versionNo = quotationItem.items.version.val();
        var _relateVersion = $.grep(quotationItem.versions, function(d) {
            return d.no == _versionNo;
        })[0];

        if (_relateVersion != null && _relateVersion.relateFlag == 1 && (quotationItem.qfid == null || quotationItem.qfid == 0)) {
            com.showAlert(com.warning, quotationItem.editFlg ? "当前报价版本要求关联项目(规格), 请先绑定规格" : "当前报价版本要求关联项目(规格), 请通过名称选择关联规格");
            return false;
        }

        if (_quotationType || _quotationBigCategory || _quotationSmallCategory) {
            com.showAlert(com.warning, "请选择类型以及大类小类");
            return;
        }

        if (!com.validate("quotationItemModal") && !quotationItem.repeatFlg) {

            var unitPrice = quotationItem.items.unitPrice.val();

            if (unitPrice.indexOf(".") != -1) {
                if (unitPrice.substring(0, unitPrice.indexOf(".")).length > 7) {
                    com.showAlert(com.warning, "输入金额过长");
                    return false;
                }
            } else {
                if (unitPrice.length > 7) {
                    com.showAlert(com.warning, "输入金额过长");
                    return false;
                }
            }

            var url, option = {
                "quotationItem.name": quotationItem.items.name.val(),
                "quotationItem.alias": quotationItem.items.alias.val(),

                "quotationItem.version.no": quotationItem.items.version.val(),

                "quotationItem.type": quotationItem.items.type.val(),

                "quotationItem.category.id": quotationItem.items.quotationType.val(),
                "quotationItem.classification.id": quotationItem.items.quotationClassification.val(),
                "quotationItem.bigCategory.id": quotationItem.items.quotationBigCategory.val(),
                "quotationItem.smallCategory.id": quotationItem.items.quotationSmallCategory.val(),
                "quotationItem.unit.id": quotationItem.items.measurementUnit.val(),
                "quotationItem.workType.id": quotationItem.items.workType.val(),
                "quotationItem.qfid": quotationItem.qfid != null ? quotationItem.qfid : 0,


                "quotationItem.unitPrice": quotationItem.items.unitPrice.val(),
                "quotationItem.addPrice": quotationItem.items.addPrice.val(),
                "quotationItem.subPrice": quotationItem.items.subPrice.val(),
                "quotationItem.achePrice": quotationItem.items.achePrices.val(),

                "quotationItem.comment": quotationItem.items.comment.val(),

            };

            // 手动输入名称(不强制关联版本)时qcid为空, 不传名称模板参数避免OGNL空绑定
            if (quotationItem.qcid != null) {
                option["quotationItem.quotationCtem.qcid"] = quotationItem.qcid;
            }

            if (quotationItem.editFlg) {
                url = api.quotation.updateQuotationItem;
                option["quotationItem.qiid"] = quotationItem.items.qiid.val();
            } else {
                url = api.quotation.addQuotationItem;
            }

            com.post(url, option, function(res) {

                com.showAlert(com.info, "保存成功");
                quotationItemSeacher.doSearch();
                quotationItem.modals.quotationItemModal.modal("hide");
            }, null, false);
        }
    }
    ;
    // 启用禁用功能
    function updateStatus(id, status, failcallBack) {

        com.post(api.quotation.updateQuotationItemForStatus, {
            "quotationItem.qiid": id,
            "quotationItem.status": status
        });
    }
    ;

    // 是否打折设置
    function updateDiscount(id, discount, failcallBack) {

        com.post(api.quotation.updateQuotationItemForDiscount, {
            "quotationItem.qiid": id,
            "quotationItem.discount": discount
        });
    }
    ;

    // 重要标记设置
    function updateImportant(id, isImportant) {

        com.post(api.quotation.updateQuotationItemForImportant, {
            "quotationItem.qiid": id,
            "quotationItem.isImportant": isImportant
        });
    }
    ;

    function queryQuotationBigCategory(quotationType) {

        com.post(api.quotation.queryQuotationBigCategory, {
            "quotationBigCategory.qtid": quotationType
        }, function(a) {

            quotationItem.items.quotationBigCategory.bindData(a.quotationBigCategorys, "id", "name");
            quotationItem.items.quotationBigCategory.prepend("<option value='0' selected='selected'>请选择类型</option>");
        }, null, false);
    }
    ;

    function queryQuotationSmallCategory(quotationType) {

        com.post(api.quotation.queryQuotationSmallCategory, {
            "quotationSmallCategory.qtid": quotationType
        }, function(a) {

            quotationItem.items.quotationSmallCategory.bindData(a.quotationSmallCategorys, "id", "name");
            quotationItem.items.quotationSmallCategory.prepend("<option value='0' selected='selected'>请选择类型</option>");
        }, null, false);
    }
    ;

    function openModal() {

        quotationItem.items.quotationBigCategory.html('');
        quotationItem.items.quotationSmallCategory.html('');
        quotationItem.items.quotationBigCategory.prepend("<option value='0' selected='selected'>请选择类型</option>");
        quotationItem.items.quotationSmallCategory.prepend("<option value='0' selected='selected'>请选择类型</option>");
        quotationItem.items.unitPrice.removeAttr('readonly').val('');
    }
    ;

    function checkItemName() {

        var no = quotationItem.items.no.val();
        var version = quotationItem.items.version.val();

        if (no != "") {
            var option = {
                "quotationItem.no": no,
                "quotationItem.version.id": version,
            };
            com.post(api.quotation.queryQuotationItemByItemIdAVersionId, option, function(res) {

                if (res.quotationItem && res.quotationItem.qiid) {
                    com.showTips(quotationItem.items.no, "该版本的项目编号已存在", true);
                    quotationItem.repeatFlg = true;
                } else {
                    com.clearValidator("#no", true);
                    quotationItem.repeatFlg = false;
                }
            });
        }
    }
    ;

    function initQuotationItemList(versionId) {

        var quoDisplayFunc = (function() {

            var renderList = function(tableId, listData) {

                var $tableWrap = com.focusPage('#' + tableId);
                var $ul = $('<ul></ul>').addClass('item-list fl-table-list ui-sortable');

                if (listData && listData.length) {
                    $.each(listData, function(i, v) {

                        creatLine(v).appendTo($ul);
                    });

                    $ul.appendTo($tableWrap);
                }
            };

            var creatLine = function(v) {

                var $liLine = $('<li></li>').addClass('item-blue clearfix');
                var $h3 = $('<h3></h3>').addClass('oid').css({
                    "margin-bottom": 0
                });

                var $label = $('<label></label>');
                var $span = $('<span></span>').addClass('lbl blue bigger-150').text(v.name);

                var $ulProperty = $('<ul></ul>').addClass('list-unstyled fl-inline-list clearfix');
                var $divBtnWrap = $('<div></div>').addClass('pull-right action-buttons');

                var $btnCopy = $('<a></a>').addClass('btn btn-minier btn-yellow').html('复制');

                var propertyArr = [["类型: ", v.category.name, "red"], ["分类: ", v.classification.name, "red"], ["大类: ", v.bigCategory.name, "red"], ["小类: ", v.smallCategory.name, "red"], ["单位: ", v.unit.name, "red"], ["工种: ", v.workType.name, "red"], ["规格: ", v.format ? (v.format.name && v.format.format ? v.format.name + "-" + v.format.format : (v.format.name || v.format.format || "-")) : "-", "grey"], ["单价: ", v.unitPrice, "blue"], ["版本: ", v.version.name, "grey"], ];

                $.each(propertyArr, function(index, value) {

                    var $liProperty = $('<li></li>');
                    $('<strong></strong>').html(value[0]).appendTo($liProperty);
                    $('<b></b>').html(value[1]).addClass(value[2]).appendTo($liProperty);
                    $liProperty.appendTo($ulProperty);
                });

                $divBtnWrap.append($btnCopy).appendTo($h3);

                $label.append($span).appendTo($h3);
                $liLine.append($h3).append($ulProperty);

                $btnCopy.click(function() {

                    var options = {
                        "soods.quotationItem.qiid": quotationItem.args.qiid,
                        "soods.qiid": v.qiid
                    }

                    com.post(api.data.copySoods, options, function(res) {

                        quotationItem.modals.selectItemModal.modal("hide");
                    });
                });

                return $liLine;
            };

            return {
                init: function(tableId, listData) {

                    com.focusPage('#' + tableId).html(null);
                    renderList(tableId, listData);
                },
                drawLine: function(v) {

                    return creatLine(v);
                }
            };
        })();

        var condArr = ['data-quotation-version', 'data-quotation-item-name', 'data-quotation-item-bigcategory', 'data-quotation-item-smallcategory', 'quotation-worktype'];

        var quotationSeacher = new Searcher();

        var extraParams = {
            "quotationItem.version.no": versionId
        };

        quotationSeacher.init(condArr, "quoCondList", api.quotation.pageQuotationItem, function(data) {

            quoDisplayFunc.init('quoResultList', data);
        }, "quoPagenation", "quotationFuncAreaPostData", extraParams);

        quotationSeacher.base("quoCondList", "quoPagenation", "quoResultList", api.quotation.pageQuotationItem)
    }

    function update() {

        if (com.validate("updateModal"))
            return false;

        var formula = quotationItem.items.formula.val();

        formula = formula == null ? "" : formula;

        if (formula != "" && formula.replace(/(\u53d6\u6574|\u5468\u957f|\u53cd\u8ba1\u4ef7\u9762\u79ef|\u8ba1\u4ef7\u9762\u79ef|\u9762\u79ef|\u4e3e\u67b6|\u6d1e\u9762|\u53c2\u6570|\u7a97\u9762|\u53d8\u91cf|\u6881\u957f|\u6881\u9ad8)|\u8f66\u8fd0\u8d39|\u7a0e\u91d1|\u7ba1\u7406\u8d39|\u4e0d\u6253\u6298\u603b\u989d|\u6253\u6298\u603b\u989d|\u697c\u5c42|\u7535\u68af/g, "").replace(/[\+\-\*\/\(\)\|\!\~]/g, "").replace(/[0-9]/g, "") != "") {

            com.showAlert(com.warning, "公式存在无效参数");

            return false;
        }

        if (formula != "" && evals(formulaToParam(formula))) {

            com.showAlert(com.warning, "公式运算结果失败");

            return false;
        }

        var options = {
            "quotationItem.qiid": quotationItem.args.qiid,
            "quotationItem.formula": formulaToParam(formula)
        };

        com.post(api.quotation.updateQuotationItemForFormula, options, function(res) {

            com.showAlert(com.info, "操作成功");

            quotationItemSeacher.doSearch();

            quotationItem.modals.updateModal.modal("hide");
        });

    }

    function formulaToParam(formula) {

        return formula.replace(/\u53d6\u6574/g, "!").replace(/\u5468\u957f/g, "{a}").replace(/\u53cd\u8ba1\u4ef7\u9762\u79ef/g, "{j}").replace(/\u8ba1\u4ef7\u9762\u79ef/g, "{k}").replace(/\u9762\u79ef/g, "{b}").replace(/\u4e3e\u67b6/g, "{c}").replace(/\u6d1e\u9762/g, "{d}").replace(/\u7a97\u9762/g, "{f}").replace(/\u6881\u957f/g, "{h}").replace(/\u6881\u9ad8/g, "{i}").replace(/\u53c2\u6570/g, "{e}").replace(/\u53d8\u91cf/g, "{g}").replace(/\u697c\u5c42/g, "{o}").replace(/\u7535\u68af/g, "{of}").replace(/\u7a0e\u91d1/g, "{u}").replace(/\u7ba1\u7406\u8d39/g, "{v}").replace(/\u4e0d\u6253\u6298\u603b\u989d/g, "{x}").replace(/\u6253\u6298\u603b\u989d/g, "{y}").replace(/\u8f66\u8fd0\u8d39/g, "{z}");
    }

    function paramToFormula(param) {

        if (param == null)
            return "";

        return param.replace(/\!/g, "\u53d6\u6574").replace(/\{a\}/g, "\u5468\u957f").replace(/{j}/g, "\u53cd\u8ba1\u4ef7\u9762\u79ef").replace(/{k\}/g, "\u8ba1\u4ef7\u9762\u79ef").replace(/\{b\}/g, "\u9762\u79ef").replace(/\{c\}/g, "\u4e3e\u67b6").replace(/\{d\}/g, "\u6d1e\u9762").replace(/\{f\}/g, "\u7a97\u9762").replace(/\{h\}/g, "\u6881\u957f").replace(/\{i\}/g, "\u6881\u9ad8").replace(/\{e\}/g, "\u53c2\u6570").replace(/\{g\}/g, "\u53d8\u91cf").replace(/{o\}/g, "\u697c\u5c42").replace(/{of\}/g, "\u7535\u68af").replace(/{u\}/g, "\u7a0e\u91d1").replace(/{v\}/g, "\u7ba1\u7406\u8d39").replace(/{x\}/g, "\u4e0d\u6253\u6298\u603b\u989d").replace(/{y\}/g, "\u6253\u6298\u603b\u989d").replace(/{z\}/g, "\u8f66\u8fd0\u8d39");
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

    function updateCost(c) {

        quotationItem.items.cost.val(c.cost);

        quotationItem.items.achePrice.val(c.achePrice);

        quotationItem.modals.updateCostModal.modal("show");

    }

    quotationItem.updateCostBtn.on("click", function() {

        var option = {
            "quotationItem.qiid": quotationItem.args.qiid,
            "quotationItem.cost": quotationItem.items.cost.val(),
            "quotationItem.achePrice": quotationItem.items.achePrice.val()
        };

        com.post(api.quotation.updateQuotationItemForCost, option, function(res) {

            com.showAlert(com.info, "操作成功");

            quotationItemSeacher.doSearch();

            quotationItem.modals.updateCostModal.modal("hide");
        });

    });

    // 绑定规格保存: 目标qfid必选, 已绑定其他规格由后端拒绝
    com.focusPage("#btnUpdateQfid").on("click", function() {

        if (com.validate("updateQfidModal"))
            return false;

        if (!quotationItem.args.qfid) {
            com.showAlert(com.warning, "请通过名称选择关联规格");
            return false;
        }

        com.post(api.quotation.updateQuotationItemForQfid, {
            "quotationItem.qiid": quotationItem.args.qiid,
            "quotationItem.qfid": quotationItem.args.qfid
        }, function(res) {

            com.showAlert(com.info, "操作成功");

            quotationItemSeacher.doSearch();

            quotationItem.modals.updateQfidModal.modal("hide");
        });
    });
});

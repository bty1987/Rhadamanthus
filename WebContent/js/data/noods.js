$(function() {

    var pageType = params['urlLoadParams'].type; // group=集团版(完整表单自建),缺省/company=公司版(选择集团定材创建,仅浮动量可编辑)

    var noods = {

        nid: null,

        pnid: null,

        calc: null,

        bindMode: false,

        items: {
            noodSel: com.focusPage("#noodSel"),
            name: com.focusPage("#name"),
            selling: com.focusPage("#selling"),
            balance: com.focusPage("#balance"),
            surplus: com.focusPage("#surplus"),
        },
        modals: {
            updateNoodsModal: com.focusPage("#updateNoodsModal"),
        },
        btns: {
            saveBtn: com.focusPage("#saveBtn"),
        },
    };

    // 引用集团定材(公司版创建入口):选中后名称/售价/结算价只读回填(集团快照),仅浮动量可编辑
    com.initTypeahead('noodSel', api.data.queryNoodsForGroup, "noods.name", {}, "noodes", "nid", "name", function(list, key, value) {

        $.each(list, function(i, v) {

            if (v.nid == key) {

                noods.pnid = v.nid;

                noods.items.name.val(v.name).prop("readonly", true);
                noods.items.selling.val(v.selling).prop("readonly", true);
                noods.items.balance.val(v.balance).prop("readonly", true);

                noods.calc = v.calc;
            }
        });

        return value;
    });

    var searcher = new Searcher();

    searcher.base("condList", "pagenation", "resultList", api.data.pageNoods);
    searcher.condition(["data-noods-no", "data-noods-name", "data-noods-calc", "data-noods-status"]);
    searcher.history("noodsPostData");

    searcher.button([{
        id: "addNoods",
        name: "添加",
        clazz: "btn-yellow",
        icon: "icon-plus"
    }, {
        id: "exNoods",
        name: "导出",
        clazz: "btn-warning",
        icon: "icon-download-alt"
    }]);

    var linebtns = [{
        name: "编辑",
        clazz: "btn-yellow",
        handle: function(v) {

            noods.nid = v.nid;
            noods.pnid = v.pnid;
            noods.bindMode = false;

            noods.items.name.val(v.name);
            noods.items.selling.val(v.selling);
            noods.items.balance.val(v.balance);
            noods.items.surplus.val(v.surplus);

            // 引用行(pnid>0)名称/售价/结算价为集团快照,仅浮动量可编辑;自建行全字段可编辑
            var readonly = v.pnid != null && v.pnid > 0;

            noods.items.name.prop("readonly", readonly);
            noods.items.selling.prop("readonly", readonly);
            noods.items.balance.prop("readonly", readonly);

            com.focusPage("#noodSel").closest(".form-group").hide();

            noods.modals.updateNoodsModal.modal("show");

            return false;
        }
    }, {
        name: "绑定",
        clazz: "btn-yellow",
        show: function(v) {

            return pageType != 'group' && (v.pnid == null || v.pnid == 0);
        },
        handle: function(v) {

            bindParent(v, "绑定集团定材");
        }
    }, {
        name: "换绑",
        clazz: "btn-yellow",
        show: function(v) {

            return pageType != 'group' && v.pnid != null && v.pnid > 0;
        },
        handle: function(v) {

            bindParent(v, "换绑集团定材");
        }
    }, {
        name: "状态",
        type: "switch",
        clazz: "status-lbl",
        label: "状态",
        handle: function(v, check) {

            com.post(api.data.updateNoodsForStatus, {
                "noods.nid": v.nid,
                "noods.status": check ? 0 : 1
            });

            return false;
        },
        init: function(v) {

            return !v.status;
        }
    }, {
        name: "计算标识",
        type: "switch",
        clazz: "calc-lbl",
        label: "计算标识",
        handle: function(v, check) {

            com.post(api.data.updateNoodsForCalc, {
                "noods.nid": v.nid,
                "noods.calc": check ? 0 : 1
            }, function(res) {

                searcher.doSearch();
            });

            return false;
        },
        init: function(v) {

            return !v.calc;
        }
    }];

    var noodsprops = [{
        field: "no",
        name: "编码",
        prop: "no",
        clazz: "blue"
    }, {
        field: "name",
        name: "名称",
        prop: "name",
        clazz: "grey"
    }, {
        field: "parentNo",
        name: "来源编码",
        prop: "parentNo",
        clazz: "grey"
    }, {
        field: "parentName",
        name: "上级定材",
        prop: "parentName",
        clazz: "grey"
    }, {
        field: "selling",
        name: "售价",
        prop: "selling",
        clazz: "grey"
    }, {
        field: "balance",
        name: "结算价",
        prop: "balance",
        clazz: "grey"
    }, {
        field: "surplus",
        name: "浮动量",
        prop: "surplus",
        clazz: "grey"
    }, {
        field: "calc",
        name: "计算标识",
        prop: "calc",
        clazz: "red",
        dataset: constant.data().noods.calc.keys
    }];

    searcher.line("name", noodsprops, linebtns).render();

    noods.btns.saveBtn.on("click", saveData);

    com.focusPage('#addNoods').on("click", function() {

        noods.nid = null;
        noods.pnid = null;
        noods.calc = null;

        // group=完整表单自建;company=选择集团定材创建,名称/售价/结算价初始只读待选择回填
        var isCompany = pageType != 'group';

        com.focusPage("#noodSel").closest(".form-group").toggle(isCompany);

        noods.items.name.prop("readonly", isCompany);
        noods.items.selling.prop("readonly", isCompany);
        noods.items.balance.prop("readonly", isCompany);

        noods.modals.updateNoodsModal.modal("show");
    });

    noods.modals.updateNoodsModal.on("hide.bs.modal", function(e) {

        com.clearValidator();
        com.cleanItems(noods.items);

        noods.pnid = null;
        noods.calc = null;
        noods.bindMode = false;

        com.focusPage("#noodsDialog").text("编辑定材");

        noods.items.name.prop("readonly", false);
        noods.items.selling.prop("readonly", false);
        noods.items.balance.prop("readonly", false);
    });

    com.focusPage('#exNoods').on("click", function() {

        // 后端不分页查询无筛选条件时返回空(防整表导出, 保留该安全口径): 未带查询条件不导出, 避免静默导出空文件
        var _hasFilter = false;
        $.each(params.noodsPostData || {}, function(k, v) {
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

        com.post(api.data.pageNoods, $.extend({}, params.noodsPostData, {
            "paging.noPage": 1
        }), function(res) {

            $.exceler({
                column: [['ID', 'nid'], ['编码', 'no'], ['名称', 'name'], ['来源编码', 'parentNo'], ['上级定材', 'parentName'], ['售价', 'selling'], ['结算价', 'balance'], ['浮动量', 'surplus'], ['计算标识', 'calc']],
                list: res.paging.data,
            }, function(v) {

                v.calc = constant.data().noods.calc.keys[v.calc];
            });
        });
    });

    // 绑定/换绑集团定材(公司版): 弹编辑弹窗变形, 仅noodSel可选, 名称/售价/结算价显示现状(提交后由集团快照覆盖), 浮动量保留
    function bindParent(v, title) {

        noods.nid = v.nid;
        noods.pnid = null;
        noods.bindMode = true;

        com.focusPage("#noodsDialog").text(title);

        noods.items.name.val(v.name).prop("readonly", true);
        noods.items.selling.val(v.selling).prop("readonly", true);
        noods.items.balance.val(v.balance).prop("readonly", true);
        noods.items.surplus.val(v.surplus).prop("readonly", true);

        com.focusPage("#noodSel").closest(".form-group").show();
        com.focusPage("#noodSel").val("");

        noods.modals.updateNoodsModal.modal("show");
    }

    function saveData() {

        if (noods.bindMode) {

            if (noods.pnid == null) {
                com.showAlert(com.error, "请选择集团定材");
                return false;
            }

            com.post(api.data.updateNoodsForParent, {
                "noods.nid": noods.nid,
                "noods.pnid": noods.pnid
            }, function(res) {

                com.showAlert(com.info, "绑定成功");

                noods.modals.updateNoodsModal.modal("hide");

                searcher.doSearch();
            });

            return false;
        }


        if (com.validate('updateNoodsModal'))
            return false;

        var url = api.data.addNoods;

        var options = {
            "noods.name": noods.items.name.val(),
            "noods.selling": noods.items.selling.val(),
            "noods.balance": noods.items.balance.val(),
            "noods.surplus": noods.items.surplus.val(),
        };

        // 公司版创建必须引用集团定材(pnid+calc快照随提交);集团版/group为完整表单自建
        if (noods.nid == null && pageType != 'group') {

            if (noods.pnid == null) {
                com.showAlert(com.error, "请选择集团定材");
                return false;
            }

            options["noods.pnid"] = noods.pnid;
            options["noods.calc"] = noods.calc;
        }

        if (noods.nid != null) {
            url = api.data.updateNoods;
            options['noods.nid'] = noods.nid;
            options['noods.pnid'] = noods.pnid != null ? noods.pnid : 0;
        }

        com.post(url, options, function(res) {

            com.showAlert(com.info, "操作成功");
            searcher.doSearch();
        });

        noods.modals.updateNoodsModal.modal("hide");
    }

});
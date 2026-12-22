$(function() {

    var quotationCtem = {
        qcid: null,

        btns: {
            saveBtn: com.focusPage("#saveQuotationCtemBtn").on("click", saveData)

        },
        modals: {
            updateQuotationCtemModal: com.focusPage("#updateQuotationCtemModal")
        },
        items: {
            name: com.focusPage("#name", "#updateQuotationCtemModal"),
        },

        status: {},
        types: []
    };

    quotationCtem.modals.updateQuotationCtemModal.on('hide.bs.modal', function() {

        com.cleanItems(quotationCtem.items);
    });

    var searcher = new Searcher();

    com.focusPage("#quotationCtemPageContent").removeClass("page-content");

    searcher.base("condList", "pagenation", "resultList", api.quotation.pageQuotationCtem);
    searcher.condition(["data-quotation-ctem-name"]);

    searcher.button([{
        id: "addQuotationCtem",
        name: "添加",
        clazz: "btn-yellow",
        icon: "icon-plus"
    }, {
        id: "exportQuotationFormat",
        name: "导出规格",
        clazz: "btn-success",
        icon: "icon-download-alt"
    }]);

    searcher.history("quotationCtemPostData");

    var ctemprops = [{
        field: "name",
        name: "名称",
        prop: "name",
        clazz: "grey"
    }];

    var linebtns = [{
        name: "规格",
        clazz: "btn-warning",
        handle: function(v) {

            params.data.quotationCtem = v;

            com.popup4page("#quotationCtemPopUp", "/views/quotation/quotationFormat.html", "规格");

            return false;
        }
    }, {
        name: "编辑",
        clazz: "btn-yellow",
        handle: function(v) {

            quotationCtem.qcid = v.qcid;

            quotationCtem.items.name.val(v.name);

            quotationCtem.modals.updateQuotationCtemModal.modal("show");

            return false;
        }
    }, {
        name: "状态",
        type: "switch",
        clazz: "status-lbl",
        handle: function(v, check) {

            com.post(api.quotation.updateQuotationCtemForStatus, {
                "quotationCtem.qcid": v.qcid,
                "quotationCtem.status": check ? 0 : 1
            });

            return false;
        },
        init: function(v) {

            return !v.status;
        }
    }];

    searcher.line("name", ctemprops, linebtns).render();

    com.focusPage('#addQuotationCtem', '#pagenation').on("click", function() {

        quotationCtem.qcid = null;

        quotationCtem.modals.updateQuotationCtemModal.modal("show");
    });

    // 导出规格(quotationformat)数据: 量级小直接全量拉取; type字典现场加载, 金额走pageQuotationFormat tranargs已折算
    com.focusPage('#exportQuotationFormat', '#pagenation').on("click", function() {

        com.post(api.quotation.queryQuotationType, {}, function(res) {

            var quotationTypes = {};

            $.each(res.quotationTypes, function(i, v) {

                quotationTypes[v.id] = v.name;
            });

            com.post(api.quotation.pageQuotationFormat, {
                "paging.noPage": 1
            }, function(res) {

                $.exceler({
                    column: [['项目', 'quotationCtem.name'], ['规格', 'format'], ['名称', 'name'], ['别名', 'alias'], ['类型', 'type'], ['工种', 'workType.name'], ['单位', 'unit.name'], ['单价', 'price'], ['增补价', 'addPrice'], ['退减价', 'subPrice'], ['业绩额', 'achePrice'], ['信息', 'comment']],
                    list: res.paging.data
                }, function(v) {

                    v.type = quotationTypes[v.type];
                });
            });
        });
    });

    function saveData() {

        if (com.validate('updateQuotationCtemModal'))
            return false;

        var url = api.quotation.addQuotationCtem;

        var options = {
            "quotationCtem.name": quotationCtem.items.name.val(),
        };

        if (quotationCtem.qcid) {
            url = api.quotation.updateQuotationCtem;
            options['quotationCtem.qcid'] = quotationCtem.qcid;
        }

        com.post(url, options, function(res) {

            com.showAlert(com.info, "操作成功");
            searcher.doSearch();
        });

        quotationCtem.modals.updateQuotationCtemModal.modal("hide");
    }

});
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

    // 导出规格: 后端不分页查询无筛选条件时返回空(防整表导出, 保留该安全口径), 本页无规格查询条件, 引导到规格库页面按条件导出
    com.focusPage('#exportQuotationFormat', '#pagenation').on("click", function() {

        com.showAlert(com.warning, "请到规格库页面通过条件查询后导出");
        return false;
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
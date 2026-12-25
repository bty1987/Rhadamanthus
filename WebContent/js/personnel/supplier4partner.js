$(function() {

    var supplier4partner = {

        modals: {
            addSupplierPartnerModal: com.focusPage("#addSupplierPartnerModal"),
            addSupplierPartner4UserModal: com.focusPage("#addSupplierPartner4UserModal")
        },

        items: {
            instorer: com.focusPage("#instorer", "#addSupplierPartnerModal"),
            user: com.focusPage("#user", "#addSupplierPartner4UserModal")
        },

        btns: {
            saveSupplierPartnerBtn: com.focusPage("#saveSupplierPartnerBtn", "#addSupplierPartnerModal"),
            saveSupplierPartner4UserBtn: com.focusPage("#saveSupplierPartner4UserBtn", "#addSupplierPartner4UserModal")
        },
    };

    supplier4partner.modals.addSupplierPartnerModal.on("show.bs.modal", function(a) {

        com.cleanItems(supplier4partner.items);
        com.cleanTypeahead('instorer');
    });

    supplier4partner.modals.addSupplierPartner4UserModal.on("show.bs.modal", function(a) {

        com.cleanItems(supplier4partner.items);
        com.cleanTypeahead('user');
    });

    com.initTypeahead(supplier4partner.items.instorer, api.personel.queryInstorerByPinyin, "instorer.pinYin", {
        "user.status": 0
    }, "instorers", "userId", "userName", null);

    // 全量人员联想(不限驻店): 驻店表没有的人员从这里选
    com.initTypeahead(supplier4partner.items.user, api.personel.queryUserByPinyin, "pinyinName", {
        "user.status": 0
    }, "autoFillKeyValue", "key", "value", null);

    var searcher = new Searcher();

    searcher.set("partnerCondList", "partnerPagenation", "partnerResultList", api.personel.queryUserPartner, {
        "userPartner.uid": params.personel.uid,
        "userPartner.type": 5 // UserPartnerPO.TYPE_SUPPLIER_INT 厂商关联用户
    }, null, null, "userPartners", true);

    searcher.button([{
        id: "createSupplierPartner4Instorer",
        name: "添加驻店人员",
        clazz: "btn-yellow",
        icon: "icon-plus"
    }, {
        id: "createSupplierPartner4User",
        name: "绑定人员",
        clazz: "btn-yellow",
        icon: "icon-plus"
    }]);

    var btns = [{
        name: "删除",
        clazz: "btn-danger",
        handle: function(v) {

            com.post(api.personel.deleteUserPartner, {
                "userPartner.upid": v.upid
            }, function(res) {

                searcher.doSearch();
            });
        }
    }];

    var props = [{
        field: "partner.userId",
        name: "编号",
        prop: "partner.userId",
        clazz: "blue"
    }, {
        field: "partner.currentName",
        name: "名称",
        prop: "partner.currentName",
        clazz: "grey"
    }, {
        field: "partner.phone",
        name: "电话",
        prop: "partner.phone",
        clazz: "grey"
    }, {
        field: "status",
        name: "状态",
        prop: "status",
        clazz: "red",
        dataset: constant.personel().userPartner.status.keys
    }];

    searcher.line("partner.currentName", props, btns).render();

    // 添加关联用户(驻店)
    com.focusPage("#createSupplierPartner4Instorer").click(function() {

        supplier4partner.modals.addSupplierPartnerModal.modal("show");
    });

    // 绑定人员(全量)
    com.focusPage("#createSupplierPartner4User").click(function() {

        supplier4partner.modals.addSupplierPartner4UserModal.modal("show");
    });

    // 提交共用: 取 typeahead 选中的 userId 落 userPartner(type=5 厂商关联用户), 刷新列表关弹窗
    function addPartner(_userId, $modal) {

        var options = {
            "userPartner.uid": params.personel.uid,
            "userPartner.partner.userId": _userId,
            "userPartner.type": 5
        };

        com.post(api.personel.addUserPartner, options, function(res) {

            searcher.doSearch();
            $modal.modal("hide");
        });
    }

    supplier4partner.btns.saveSupplierPartnerBtn.click(function() {

        var _userId = com.typeahead(supplier4partner.items.instorer);

        if (!_userId) {
            com.showAlert(com.warning, "输入名称不匹配");
            return;
        }

        addPartner(_userId, supplier4partner.modals.addSupplierPartnerModal);
    });

    supplier4partner.btns.saveSupplierPartner4UserBtn.click(function() {

        var _userId = com.typeahead(supplier4partner.items.user);

        if (!_userId) {
            com.showAlert(com.warning, "输入名称不匹配");
            return;
        }

        addPartner(_userId, supplier4partner.modals.addSupplierPartner4UserModal);
    });
});

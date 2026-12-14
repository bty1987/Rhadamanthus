$(function() {

    var supplier4partner = {

        modals: {
            addSupplierPartnerModal: com.focusPage("#addSupplierPartnerModal")
        },

        items: {
            instorer: com.focusPage("#instorer", "#addSupplierPartnerModal"),
            user: com.focusPage("#user", "#addSupplierPartnerModal")
        },

        btns: {
            saveUserPartnerBtn: com.focusPage("#saveSupplierPartnerBtn", "#addSupplierPartnerModal")
        },
    };

    supplier4partner.modals.addSupplierPartnerModal.on("show.bs.modal", function(a) {

        com.cleanItems(supplier4partner.items);
        com.cleanTypeahead('instorer');
        com.cleanTypeahead('user');
    });

    com.initTypeahead(supplier4partner.items.instorer, api.personel.queryInstorerByPinyin, "instorer.pinYin", {
        "user.status": 0
    }, "instorers", "userId", "userName", null);

    // 全量人员联想(不限驻店): 驻店表没有的人员从这里选, 二选一提交
    com.initTypeahead(supplier4partner.items.user, api.personel.queryUserByPinyin, "pinyinName", {
        "user.status": 0
    }, "autoFillKeyValue", "key", "value", null);

    var searcher = new Searcher();

    searcher.set("partnerCondList", "partnerPagenation", "partnerResultList", api.personel.queryUserPartner, {
        "userPartner.uid": params.personel.uid,
        "userPartner.type": 5 // UserPartnerPO.TYPE_SUPPLIER_INT 厂商关联用户
    }, null, null, "userPartners", true);

    searcher.button([{
        id: "createSupplierPartner",
        name: "添加",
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
        clazz: "grey"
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

    com.focusPage("#createSupplierPartner").click(function() {

        supplier4partner.modals.addSupplierPartnerModal.modal("show");
    });

    supplier4partner.btns.saveUserPartnerBtn.click(function() {

        if (com.validate('addSupplierPartnerModal')) {
            return false;
        }

        // 二选一: 驻店联想优先, 全量人员联想兜底(两框取值相同=userId)
        var _userId = com.typeahead(supplier4partner.items.instorer) || com.typeahead(supplier4partner.items.user);

        if (!_userId) {
            com.showAlert(com.warning, "输入名称不匹配");
            return;
        }

        var options = {
            "userPartner.uid": params.personel.uid,
            "userPartner.partner.userId": _userId,
            "userPartner.type": 5
        };

        com.post(api.personel.addUserPartner, options, function(res) {

            searcher.doSearch();
            supplier4partner.modals.addSupplierPartnerModal.modal("hide");
        });
    });
});
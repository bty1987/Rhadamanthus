jQuery(function($) {

    var activityItem = {

        awardStock: null,

        saveBtn: com.focusPage("#saveActivityItemBtn"),
        cancelBtn: com.focusPage("#cancelBtn"),

        modals: {
            activityItemModal: com.focusPage("#activityItemModal")
        },

        items: {
            activityName: com.focusPage("#activityName", "#activityItem"),
            activityItems: com.focusPage("#activityItems", "#activityItem"),

            name: com.focusPage("#name", "#activityItemModal"),
            money: com.focusPage("#money", "#activityItemModal"),
            integral: com.focusPage("#integral", "#activityItemModal"),
            startTime: com.focusPage("#startTime", "#activityItemModal"),
            endTime: com.focusPage("#endTime", "#activityItemModal"),
            orderLimit: com.focusPage("#orderLimit", "#activityItemModal"),
            price: com.focusPage("#price", "#activityItemModal"),
            freight: com.focusPage("#freight", "#activityItemModal"),
            brand: com.focusPage("#brand", "#activityItemModal")
        },

        activityItemPostData: {
            aid: params.infomation.aid,
            activityName: params.infomation.activityName
        },

        type: {},
        storeroom: {}
    };

    com.datetime(com.focusPage(".date-picker-date", "#activityItemModal"));

    activityItem.saveBtn.bindClick(saveData);

    activityItem.modals.activityItemModal.on("hide.bs.modal", function() {

        activityItem.awardStock = null;

        com.clearValidator();
        com.cleanItems(activityItem.items);

        com.cleanTypeahead(activityItem.items.name);
        com.cleanTypeahead(activityItem.items.brand);
        com.focusPage("#brandGroup", "#activityItemModal").hide();
        com.closeTip();
    });

    activityItem.items.activityName.text(params.infomation.activityName);

    com.initTypeahead(activityItem.items.name, api.information.queryAwardStockByName, "awardStock.name", {}, "awardStocks", "asId", function(v) {

        return v.name + "-" + constant.information().activityItem.type.keys[v.type] + "-" + constant.information().activityItem.storeroom.keys[v.storeroom];
    }, function(list, k, v) {

        $.each(list, function(i, e) {

            if (e.asId != k)
                return true;

            activityItem.awardStock = e;

            // 关联品牌仅限量券(type=30)支持
            com.focusPage("#brandGroup", "#activityItemModal").toggle(e.type == 30);

            return false;
        })

        return v;
    });

    com.initTypeahead(activityItem.items.brand, api.data.queryBrandByPinyin, "brand.pinyin", {}, "brands", "bid", "name", null);

    function loadActivityItems() {

        activityItem.items.activityItems.empty();

        com.post(api.information.queryActivityItemByAid, {
            "activity.aid": params.infomation.aid
        }, function(res) {

            var activityItems = res.activityItems;

            $.each(activityItems, function(i, v) {

                addActivityItemForDiv(activityItem.items.activityItems, v);
            });
        });
    }

    loadActivityItems();

    function addActivityItemForDiv(_activityItems, _activityItem) {

        var pricingSpan = $("<div></div>").addClass("pricing-span").css("margin-right", "10px").attr("id", "pricing_" + _activityItem.aiid).prependTo(_activityItems);
        var widgetBox = $("<div></div>").addClass("widget-box pricing-box-small").appendTo(pricingSpan);

        var widgetHeader = $("<div></div>").addClass("widget-header").appendTo(widgetBox);
        var widgetHeaderH5 = $("<h5></h5>").addClass("bigger lighter").appendTo(widgetHeader);

        if (_activityItem.type == constant.information().activityItem.TYPE_COUPON_INT) {
            widgetHeader.addClass("header-color-blue");
            widgetHeaderH5.text("券");
        } else if (_activityItem.type == constant.information().activityItem.TYPE_THING_INT) {
            widgetHeader.addClass("header-color-green");
            widgetHeaderH5.text("物品");
        } else if (_activityItem.type == constant.information().activityItem.TYPE_REDPACKAGE_INT) {
            widgetHeader.addClass("header-color-red");
            widgetHeaderH5.text("红包");
        } else if (_activityItem.type == constant.information().activityItem.TYPE_COST_COUPON_INT) {
            widgetHeader.addClass("header-color-purple");
            widgetHeaderH5.text("额度券");
        } else if (_activityItem.type == constant.information().activityItem.TYPE_COST_THING_INT) {
            widgetHeader.addClass("header-color-grey");
            widgetHeaderH5.text("优惠额度物品");
        } else if (_activityItem.type == constant.information().activityItem.TYPE_COST_REDPACKAGE_INT) {
            widgetHeader.addClass("header-color-dark");
            widgetHeaderH5.text("优惠额度红包");
        } else if (_activityItem.type == constant.information().activityItem.TYPE_LADDER_LOTTERY_INT) {
            widgetHeader.addClass("header-color-orange");
            widgetHeaderH5.text("限量奖品");
        }

        var widgetBody = $("<div></div>").addClass("widget-body").appendTo(widgetBox);
        var widgetMain = $("<div></div>").addClass("widget-main no-padding").appendTo(widgetBody);
        var ul = $("<ul></ul>").addClass("list-unstyled list-striped pricing-table").appendTo(widgetMain);

        var nameLi = $("<li></li>").appendTo(ul);
        var nameSpan = $("<span></span>").attr("id", "activityItemName_" + _activityItem.aiid).text(_activityItem.name).appendTo(nameLi);

        var moneyLi = $("<li></li>").text("金额:").appendTo(ul);
        var moneySpan = $("<span></span>").attr("id", "money_" + _activityItem.aiid).text(_activityItem.money).appendTo(moneyLi);

        var integralLi = $("<li></li>").text("积分:").appendTo(ul);
        var integralSpan = $("<span></span>").attr("id", "integral_" + _activityItem.aiid).text(_activityItem.integral).appendTo(integralLi);

        var priceLi = $("<li></li>").text("价格:").appendTo(ul);
        $("<span></span>").attr("id", "price_" + _activityItem.aiid).text(_activityItem.price || 0).appendTo(priceLi);

        var freightLi = $("<li></li>").text("运费:").appendTo(ul);
        $("<span></span>").attr("id", "freight_" + _activityItem.aiid).text(_activityItem.freight || 0).appendTo(freightLi);

        var validLi = $("<li></li>").text("有效期:").appendTo(ul);
        var validSpan = $("<span></span>").attr("id", "valid_" + _activityItem.aiid).text(_activityItem.startTime || _activityItem.endTime ? (_activityItem.startTime || "").substring(0, 10) + " ~ " + (_activityItem.endTime || "").substring(0, 10) : "不限").appendTo(validLi);

        // 启用状态: 管理侧全量可见, 禁用物品使用侧(选品/申领/抽奖)不可见不可用
        var statusLi = $("<li></li>").text("状态:").appendTo(ul);
        $("<span></span>").attr("id", "status_" + _activityItem.aiid).text(_activityItem.status == 1 ? "已禁用" : "启用").css("color", _activityItem.status == 1 ? "red" : "green").appendTo(statusLi);

        // 限量奖品(type=30限量券/31限量物品)展示每单上限
        if (_activityItem.type == 30 || _activityItem.type == 31) {
            var orderLimitLi = $("<li></li>").text("每单上限:").appendTo(ul);
            $("<span></span>").attr("id", "orderLimit_" + _activityItem.aiid).text((_activityItem.orderLimit || 1) + (_activityItem.type == 30 ? "张" : "件")).appendTo(orderLimitLi);
        }

        // 限量券(type=30)展示关联品牌
        if (_activityItem.type == 30) {
            var brandLi = $("<li></li>").text("关联品牌:").appendTo(ul);
            $("<span></span>").attr("id", "brand_" + _activityItem.aiid).text(_activityItem.brandName || "不限").appendTo(brandLi);
        }

        var uiPgDiv = $("<div></div>").addClass("ui-pg-div").appendTo(widgetBody);
        var deleteBtn = $("<span></span>").addClass("ui-icon ui-icon-trash").attr("id", "delete_" + _activityItem.aiid).appendTo(uiPgDiv);

        deleteBtn.on("click", function() {

            deleteActivityItem(_activityItem.aiid, _activityItem.name);
        });

        var statusBtn = $("<button></button>").addClass("btn btn-minier").attr("id", "statusBtn_" + _activityItem.aiid).text(_activityItem.status == 1 ? "启用" : "禁用").addClass(_activityItem.status == 1 ? "btn-primary" : "btn-danger").css("margin-right", "4px").appendTo(uiPgDiv);

        statusBtn.on("click", function() {

            var disable = _activityItem.status != 1;

            com.post(disable ? api.information.disableActivityItem : api.information.enableActivityItem, {
                "activityItem.aiid": _activityItem.aiid
            }, function(res) {

                com.showAlert(com.info, disable ? "已禁用" : "已启用");

                loadActivityItems();
            });
        });
    }

    com.focusPage("#addBtn").on("click", function() {

        activityItem.modals.activityItemModal.modal("show");
    });

    function saveData() {

        if (com.validate('activityItemModal')) {
            return false;
        }

        // 有效期起止校验(均可空=随活动窗口)
        if (activityItem.items.startTime.val() && activityItem.items.endTime.val() && activityItem.items.startTime.val() > activityItem.items.endTime.val()) {
            com.showAlert(com.warning, "有效期起不能晚于有效期止");
            return false;
        }

        var options = {
            "activity.aid": params.infomation.aid,
            "activityItem.asid": com.typeahead(activityItem.items.name),
            "activityItem.money": activityItem.items.money.val(),
            "activityItem.integral": activityItem.items.integral.val(),
            "activityItem.type": activityItem.awardStock.type,
            "activityItem.activity": params.infomation.activityName,
            "activityItem.startTime": activityItem.items.startTime.val(),
            "activityItem.endTime": activityItem.items.endTime.val()
        };

        // 每单上限(件, 限量物品type=31用): 有值才传(空串转 Integer 会触发参数转换失败), 空则服务端按1
        if (activityItem.items.orderLimit.val()) {
            options["activityItem.orderLimit"] = activityItem.items.orderLimit.val();
        }

        // 价格/运费(元, tranargs ×1000): 维护展示用, 有值才传, 空则按0
        if (activityItem.items.price.val()) {
            options["activityItem.price"] = activityItem.items.price.val();
        }

        if (activityItem.items.freight.val()) {
            options["activityItem.freight"] = activityItem.items.freight.val();
        }

        // 关联品牌(限量券type=30): 填写后须从下拉选中, 防止未选中而变成不限品牌
        if (activityItem.awardStock.type == 30 && activityItem.items.brand.val()) {

            var bid = com.typeahead(activityItem.items.brand);

            if (!bid) {
                com.showAlert(com.warning, "请从下拉列表中选择关联品牌");
                return false;
            }

            options["activityItem.bid"] = bid;
        }

        com.post(api.information.addActivityItem, options, function(res) {

            com.showAlert(com.info, "操作成功");

            addActivityItemForDiv(activityItem.items.activityItems, res.activityItem);

        });

        activityItem.modals.activityItemModal.modal("hide");
    }

    function deleteActivityItem(aiId, activityItemName) {

        com.showConfirm("是否需要删除" + activityItemName + "活动物品?", function(result) {

            com.post(api.information.deleteActivityItem, {
                "activityItem.aiid": aiId
            }, function(res) {

                com.showAlert(com.info, "操作成功");

                com.focusPage("#pricing_" + aiId).remove();
            });
        });
    }

});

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
            summary: com.focusPage("#itemSummary", "#activityItem"),
            groups: com.focusPage("#itemGroups", "#activityItem"),
            keyword: com.focusPage("#itemKeyword", "#activityItem"),
            hideDisabled: com.focusPage("#itemHideDisabled", "#activityItem"),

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

        // 活动物品列表及当前筛选的分组
        list: [],
        group: "all"
    };

    var itemConstant = constant.information().activityItem;

    // 筛选分组, 未归入物品/红包的类型都归为券
    var groups = [{
        key: "all",
        name: "全部"
    }, {
        key: "coupon",
        name: "券"
    }, {
        key: "thing",
        name: "物品"
    }, {
        key: "redpackage",
        name: "红包"
    }];

    function groupOf(type) {

        if ($.inArray(type, [itemConstant.TYPE_THING_INT, itemConstant.TYPE_COST_THING_INT, itemConstant.TYPE_LIMIT_THING_INT]) != -1)
            return "thing";

        if ($.inArray(type, [itemConstant.TYPE_REDPACKAGE_INT, itemConstant.TYPE_COST_REDPACKAGE_INT]) != -1)
            return "redpackage";

        return "coupon";
    }

    // 限量券
    function isLimitCoupon(type) {
        return type == itemConstant.TYPE_LADDER_LOTTERY_INT;
    }

    // 限量券/限量物品
    function isLimit(type) {
        return isLimitCoupon(type) || type == itemConstant.TYPE_LIMIT_THING_INT;
    }

    com.datetime(com.focusPage(".date-picker-date", "#activityItemModal"));

    activityItem.saveBtn.bindClick(saveData);

    activityItem.modals.activityItemModal.on("hide.bs.modal", function() {

        activityItem.awardStock = null;

        com.clearValidator();
        cleanForm(["name", "money", "integral", "price", "freight"]);
        toggleLimit(null);
        com.closeTip();
    });

    function cleanForm(names) {

        $.each(names, function(i, name) {
            com.cleanTypeahead(activityItem.items[name]);
        });
    }

    // 限量设置仅限量券/限量物品显示, 关联品牌仅限量券显示; 切换物品时清空, 避免带入上一个物品的内容
    function toggleLimit(type) {

        cleanForm(["orderLimit", "brand", "startTime", "endTime"]);

        com.focusPage("#limitGroup", "#activityItemModal").toggle(isLimit(type));
        com.focusPage("#brandGroup", "#activityItemModal").toggle(isLimitCoupon(type));
        com.focusPage("#orderLimitUnit", "#activityItemModal").text(isLimitCoupon(type) ? "张" : "件");
    }

    activityItem.items.activityName.text(params.infomation.activityName);

    com.initTypeahead(activityItem.items.name, api.information.queryAwardStockByName, "awardStock.name", {}, "awardStocks", "asId", function(v) {

        return v.name + "-" + constant.information().activityItem.type.keys[v.type] + "-" + constant.information().activityItem.storeroom.keys[v.storeroom];
    }, function(list, k, v) {

        $.each(list, function(i, e) {

            if (e.asId != k)
                return true;

            activityItem.awardStock = e;

            toggleLimit(e.type);

            return false;
        })

        return v;
    });

    com.initTypeahead(activityItem.items.brand, api.data.queryBrandByPinyin, "brand.pinyin", {}, "brands", "bid", "name", null);

    function loadActivityItems() {

        com.post(api.information.queryActivityItemByAid, {
            "activity.aid": params.infomation.aid
        }, function(res) {

            activityItem.list = res.activityItems || [];

            // 限量类在前, 已禁用在后, 其余新添加的在前
            activityItem.list.sort(function(a, b) {
                return (a.status == 1) - (b.status == 1) || isLimit(b.type) - isLimit(a.type) || b.aiid - a.aiid;
            });

            renderGroups();
            renderActivityItems();
        });
    }

    activityItem.items.keyword.on("input", renderActivityItems);
    activityItem.items.hideDisabled.on("change", renderActivityItems);

    loadActivityItems();

    function renderGroups() {

        var disabled = $.grep(activityItem.list, function(v) {
            return v.status == 1;
        }).length;

        activityItem.items.summary.text("共 " + activityItem.list.length + " 项，启用 " + (activityItem.list.length - disabled) + "，已禁用 " + disabled);
        activityItem.items.groups.empty();

        $.each(groups, function(i, group) {

            var count = $.grep(activityItem.list, function(v) {
                return group.key == "all" || groupOf(v.type) == group.key;
            }).length;

            $("<button type='button'></button>").addClass("btn btn-sm " + (activityItem.group == group.key ? "btn-primary" : "btn-default")).text(group.name + " " + count).appendTo(activityItem.items.groups).on("click", function() {

                activityItem.group = group.key;

                renderGroups();
                renderActivityItems();
            });
        });
    }

    function renderActivityItems() {

        var keyword = $.trim(activityItem.items.keyword.val()).toLowerCase();
        var hideDisabled = activityItem.items.hideDisabled.prop("checked");

        var items = $.grep(activityItem.list, function(v) {

            return (activityItem.group == "all" || groupOf(v.type) == activityItem.group) && (!keyword || (v.name || "").toLowerCase().indexOf(keyword) != -1) && !(hideDisabled && v.status == 1);
        });

        activityItem.items.activityItems.empty();

        if (items.length == 0) {
            $("<td colspan='12'></td>").addClass("center grey").text(activityItem.list.length ? "没有符合条件的物品" : "暂无活动物品").appendTo($("<tr></tr>").appendTo(activityItem.items.activityItems));
            return;
        }

        $.each(items, function(i, v) {
            addActivityItemRow(v);
        });
    }

    function addActivityItemRow(v) {

        var disabled = v.status == 1;
        var $tr = $("<tr></tr>").attr("id", "activityItem_" + v.aiid).toggleClass("item-disabled", disabled).appendTo(activityItem.items.activityItems);

        function addText(text, color) {
            return $("<td></td>").addClass(text === null ? "item-empty" : color).text(text === null ? "-" : text).appendTo($tr);
        }

        function addNumber(value) {
            addText(value || 0, value ? "blue" : "item-empty").addClass("align-right");
        }

        addText(v.name, "item-name");
        addText(itemConstant.type.keys[v.type] || "未知类型", "red");

        addNumber(v.money);
        addNumber(v.integral);
        addNumber(v.price);
        addNumber(v.freight);
        addNumber(v.stockNum);

        addText(isLimit(v.type) ? (v.orderLimit || 1) + (isLimitCoupon(v.type) ? "张" : "件") : null, "blue");
        addText(isLimitCoupon(v.type) ? v.brandName || "不限" : null, "");

        // 起止可只填一边, 未填的一边随活动时间
        if (v.startTime || v.endTime)
            addText((v.startTime || "随活动").substring(0, 10) + " ~ " + (v.endTime || "随活动").substring(0, 10), "green");
        else
            addText(isLimit(v.type) ? "随活动" : null, "green");

        // 启用状态: 管理侧全量可见, 禁用物品使用侧(选品/申领/抽奖)不可见不可用
        addText(disabled ? "已禁用" : "启用", "red");

        var $operate = $("<td></td>").addClass("item-operate").appendTo($tr);

        $("<button type='button'></button>").addClass("btn btn-minier " + (disabled ? "btn-primary" : "btn-default")).text(disabled ? "启用" : "禁用").appendTo($operate).on("click", function() {

            com.post(disabled ? api.information.enableActivityItem : api.information.disableActivityItem, {
                "activityItem.aiid": v.aiid
            }, function(res) {

                com.showAlert(com.info, disabled ? "已启用" : "已禁用");

                loadActivityItems();
            });
        });

        $("<button type='button'></button>").addClass("btn btn-minier btn-danger").text("删除").appendTo($operate).on("click", function() {

            deleteActivityItem(v.aiid, v.name);
        });
    }

    com.focusPage("#addBtn").on("click", function() {

        activityItem.modals.activityItemModal.modal("show");
    });

    function saveData() {

        if (com.validate('activityItemModal')) {
            return false;
        }

        if (!activityItem.awardStock) {
            com.showAlert(com.warning, "请从下拉列表中选择物品");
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
        if (isLimitCoupon(activityItem.awardStock.type) && activityItem.items.brand.val()) {

            var bid = com.typeahead(activityItem.items.brand);

            if (!bid) {
                com.showAlert(com.warning, "请从下拉列表中选择关联品牌");
                return false;
            }

            options["activityItem.bid"] = bid;
        }

        com.post(api.information.addActivityItem, options, function(res) {

            com.showAlert(com.info, "操作成功");

            activityItem.modals.activityItemModal.modal("hide");

            loadActivityItems();
        });
    }

    function deleteActivityItem(aiId, activityItemName) {

        com.showConfirm("是否需要删除" + activityItemName + "活动物品?", function(result) {

            com.post(api.information.deleteActivityItem, {
                "activityItem.aiid": aiId
            }, function(res) {

                com.showAlert(com.info, "操作成功");

                loadActivityItems();
            });
        });
    }

});

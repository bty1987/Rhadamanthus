jQuery(function($) {

    var decorationBelong = {

        // 归属类型: 0设计 1业务
        type: params.decoration.orderBelongType,

        orderId: params.decoration.orderId,

        // 原归属及调整后的归属: {userId, currentName, did, department, brid, region, rate, defaultFlag}, rate 为输入的文本
        originals: [],
        belongs: [],

        // 添加栏当前选中的人员
        user: null,

        items: {
            changeReason: com.focusPage("#changeReason"),
            dingApprove: com.focusPage("#dingApprove", "#approveModal")
        },
        add: {
            belongUserId: com.focusPage("#belongUserId"),
            deptId: com.focusPage("#deptId"),
            regionId: com.focusPage("#regionId"),
            belongRate: com.focusPage("#belongRate")
        },
        modals: {
            approveModal: com.focusPage("#approveModal")
        },
        btns: {
            appendUserBtn: com.focusPage("#appendUserBtn"),
            resetBelongBtn: com.focusPage("#resetBelongBtn"),
            applyApprovalBtn: com.focusPage("#applyApprovalBtn"),
            submitApproveBtn: com.focusPage("#submitApproveBtn")
        },

        resultList: com.focusPage("#belongResultList"),
        tip: com.focusPage("#belongTip")
    };

    com.focusPage("#belongTitle", "#decorationBelongApply").text(decorationBelong.type == 0 ? "设计归属变更" : "业务归属变更");
    com.focusPage("#belongOrderId", "#decorationBelongApply").text(decorationBelong.orderId);

    decorationBelong.modals.approveModal.on('hide.bs.modal', function(e) {

        com.cleanItems(decorationBelong.items);
        com.closeTip();
    });

    com.initTypeahead('belongUserId', api.personel.queryUserByPinyin, "pinyinName", {
        "user.status": 0,
        "departmentType.name": ""
    }, 'autoFillKeyValue', 'key', 'value', function(list, key, value) {

        if (value == null || value == "") {
            return false;
        }

        decorationBelong.user = null;

        com.post(api.personel.queryUserByUserId, {
            "user.userId": key
        }, function(res) {

            var dept = res.user.dept || {};
            var region = dept.fatherDept || {};

            decorationBelong.user = res.user;

            com.updateTypeahead("deptId", dept.did, dept.name);
            com.updateTypeahead("regionId", region.did, region.name);
        });

        return value;
    });

    com.initTypeahead('deptId', api.communion.queryDepartmentByName, "dept.name", {
        "dept.type.dtid": decorationBelong.type != 0 ? 0 : 2
    }, 'deptList', 'did', 'name', null);

    com.initTypeahead('regionId', api.communion.queryDepartmentByName, "dept.name", {
        "dept.type.dtid": decorationBelong.type != 0 ? 3 : 1
    }, 'deptList', 'did', 'name', null);

    decorationBelong.btns.appendUserBtn.on("click", appendUser);
    decorationBelong.btns.submitApproveBtn.on("click", submitApprove);

    decorationBelong.btns.resetBelongBtn.on("click", function() {

        decorationBelong.belongs = copyBelongs(decorationBelong.originals);

        renderBelongs();
    });

    decorationBelong.btns.applyApprovalBtn.on("click", function() {

        if (checkBelongs()) {
            return false;
        }

        renderCompare(com.focusPage("#belongBefore"), decorationBelong.originals);
        renderCompare(com.focusPage("#belongAfter"), decorationBelong.belongs);

        approvalUtils.initqueryApprovalUser("approveManSel", 3);

        decorationBelong.modals.approveModal.modal("show");
    });

    com.post(api.decoration.queryDecorationBelong, {
        "decorationBelong.orderId": decorationBelong.orderId,
        "decorationBelong.type": decorationBelong.type,
        "decorationBelong.status": 0

    }, function(res) {

        decorationBelong.originals = $.map(res.decorationBelongs || [], function(v) {

            var department = v.department || {};
            var region = v.region || {};

            return {
                userId: v.belonger.userId,
                currentName: v.belonger.currentName,
                did: department.did,
                department: department.name,
                brid: region.did,
                region: region.name,
                rate: String(v.rate),
                defaultFlag: v.defaultFlag == 1 ? 1 : 0
            };
        });

        decorationBelong.belongs = copyBelongs(decorationBelong.originals);

        renderBelongs();
    });

    function copyBelongs(belongs) {

        return $.map(belongs, function(v) {
            return $.extend({}, v);
        });
    }

    // 比例转为千分整数, 避免小数累加误差; 格式不正确返回 NaN
    function parseRate(rate) {

        return /^(0(\.\d{1,3})?|1(\.0{1,3})?)$/.test(rate) ? Math.round(rate * 1000) : NaN;
    }

    // 校验调整后的归属, 返回不能提交的原因, 可提交返回空串
    function checkBelongs() {

        var total = 0;
        var defaultCount = 0;

        $.each(decorationBelong.belongs, function(i, v) {

            total += parseRate(v.rate);
            defaultCount += v.defaultFlag;
        });

        if (isNaN(total)) {
            return "分配比例须为0到1之间，最多三位小数";
        }

        if (total != 1000) {
            return "比例合计 " + total / 1000 + "，" + (total < 1000 ? "还差 " + (1000 - total) / 1000 : "超出 " + (total - 1000) / 1000);
        }

        if (defaultCount != 1) {
            return "请选择一名默认归属人";
        }

        if (belongKey(decorationBelong.belongs) == belongKey(decorationBelong.originals)) {
            return "归属未变更";
        }

        return "";
    }

    // 归属内容标识, 用于比较是否有变更(与顺序无关)
    function belongKey(belongs) {

        return $.map(belongs, function(v) {
            return [v.userId, v.did, v.brid, parseRate(v.rate), v.defaultFlag].join();
        }).sort().join(";");
    }

    function renderTip() {

        var message = checkBelongs();

        decorationBelong.tip.text(message || "比例合计 1，可以提交").toggleClass("red", message != "" && message != "归属未变更").toggleClass("green", message == "").toggleClass("grey", message == "归属未变更");
        decorationBelong.btns.applyApprovalBtn.prop("disabled", message != "");
    }

    function renderBelongs() {

        decorationBelong.resultList.empty();

        $.each(decorationBelong.belongs, function(i, v) {
            addBelongRow(v);
        });

        if (!decorationBelong.belongs.length) {
            $("<td colspan='6'></td>").addClass("center grey").text("暂无归属人员").appendTo($("<tr></tr>").appendTo(decorationBelong.resultList));
        }

        renderTip();
    }

    function addBelongRow(v) {

        var $tr = $("<tr></tr>").appendTo(decorationBelong.resultList);

        $("<td></td>").text(v.currentName).append($("<span></span>").addClass("blue belong-no").text(v.userId)).appendTo($tr);
        $("<td></td>").text(v.department || "-").appendTo($tr);
        $("<td></td>").text(v.region || "-").appendTo($tr);

        $("<input type='text' maxlength='5' />").addClass("belong-rate").val(v.rate).appendTo($("<td></td>").addClass("align-right").appendTo($tr)).on("input", function() {

            v.rate = $.trim($(this).val());

            $(this).toggleClass("belong-error", isNaN(parseRate(v.rate)));

            renderTip();
        });

        $("<input type='radio' name='belongDefault' />").prop("checked", v.defaultFlag == 1).appendTo($("<td></td>").appendTo($tr)).on("change", function() {

            $.each(decorationBelong.belongs, function(i, belong) {
                belong.defaultFlag = belong === v ? 1 : 0;
            });

            renderTip();
        });

        $("<button type='button'></button>").addClass("btn btn-minier btn-danger").text("移除").appendTo($("<td></td>").appendTo($tr)).on("click", function() {

            decorationBelong.belongs.splice($.inArray(v, decorationBelong.belongs), 1);

            renderBelongs();
        });
    }

    function appendUser() {

        if (com.validate("addUserModal")) {
            return false;
        }

        var userId = com.typeahead(decorationBelong.add.belongUserId);
        var rate = $.trim(decorationBelong.add.belongRate.val());

        if (!decorationBelong.user || decorationBelong.user.userId != userId) {
            com.showAlert(com.warning, "人员信息未加载完成, 请重新选择人员");
            return false;
        }

        if (isNaN(parseRate(rate))) {
            com.showTip(decorationBelong.add.belongRate, "分配比例输入错误 , 为0到1之间的小数", "top");
            return false;
        }

        var exists = $.grep(decorationBelong.belongs, function(v) {
            return v.userId == userId;
        });

        if (exists.length) {
            com.showAlert(com.warning, "员工编号(" + userId + ")已存在不能重复添加");
            return false;
        }

        decorationBelong.belongs.push({
            userId: userId,
            currentName: decorationBelong.user.currentName,
            did: com.typeahead(decorationBelong.add.deptId),
            department: decorationBelong.add.deptId.val(),
            brid: com.typeahead(decorationBelong.add.regionId),
            region: decorationBelong.add.regionId.val(),
            rate: rate,
            defaultFlag: 0
        });

        decorationBelong.user = null;

        $.each(decorationBelong.add, function(k, $v) {
            com.cleanTypeahead($v);
        });

        renderBelongs();
    }

    function renderCompare($container, belongs) {

        $container.empty();

        $.each(belongs, function(i, v) {
            $("<div></div>").text(v.currentName + " " + v.rate + (v.defaultFlag == 1 ? "（默认）" : "")).appendTo($container);
        });

        if (!belongs.length) {
            $container.text("无");
        }
    }

    // 归属说明, 用于钉钉审批表单
    function belongText(belongs) {

        return $.map(belongs, function(v) {
            return "编号:" + v.userId + ", 姓名: " + v.currentName + ", 部门: " + v.department + ", 分区:" + v.region + ", 比例:" + v.rate + "\n";
        }).join("");
    }

    function submitApprove() {

        if (com.validate("approveModal")) {
            return false;
        }

        var receiverId = com.focusPage("#approveManSel").find('input:checked').attr('userid');

        if (receiverId == null || receiverId == "") {
            com.showAlert(com.error, "请选择审批人!");
            return false;
        }

        var message = checkBelongs();

        if (message) {
            com.showAlert(com.warning, message);
            return false;
        }

        var comment = decorationBelong.items.changeReason.val();

        var options = {
            "approvalDecorationBelong.orderId": decorationBelong.orderId,
            "approvalDecorationBelong.belongType": decorationBelong.type,
            "approval.receiver.userId": receiverId,
            "approval.comment": comment
        };

        $.each(decorationBelong.belongs, function(i, v) {

            var prefix = "approvalDecorationBelongItems[" + i + "].";

            options[prefix + "orderId"] = decorationBelong.orderId;
            options[prefix + "userId"] = v.userId;
            options[prefix + "bdid"] = v.did;
            options[prefix + "brid"] = v.brid;
            options[prefix + "rate"] = parseRate(v.rate) / 1000;
            options[prefix + "defaultFlag"] = v.defaultFlag;
        });

        var decoration = null;

        com.post(api.decoration.queryDecorationForCommonByOrderId, {
            "decoration.orderId": decorationBelong.orderId
        }, function(res) {

            decoration = res.decoration;
        }, null, false);

        if (!decoration) {
            com.showAlert(com.error, "装修单不存在");
            return false;
        }

        var args = [{
            "name": "装修单",
            "value": decoration.orderId
        }, {
            "name": "原归属",
            "value": belongText(decorationBelong.originals)
        }, {
            "name": "现归属",
            "value": belongText(decorationBelong.belongs)
        }, {
            "name": "备注",
            "value": comment
        }];

        if (com.focusPage("#dingApprove", "#approveModal").prop("checked")) {
            options["code"] = "PROC-AA84B687-1572-4203-85D9-5ADE611042A0"; // test
            options["code"] = "PROC-12D5DBE9-1974-4B95-89C9-0BB85DA00CEB"; // product
            options["forms"] = JSON.stringify(args);
        }

        com.post(api.approval.submitApprovalForDecorationBelong, options, function(res) {

            com.showAlert(com.info, "操作成功");

            decorationBelong.modals.approveModal.modal("hide");
        });
    }

});

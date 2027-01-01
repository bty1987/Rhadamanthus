jQuery(function($) {

    var decorationContract = {

        showtype: params.urlLoadParams.showtype,

        items: {
            download: com.focusPage("#download"),
            viewpdf: com.focusPage("#viewpdf"),
            signet: com.focusPage("#signet"),
            identity: com.focusPage("#identity", "#customerModal"),
            passport: com.focusPage("#passport", "#customerModal"),
            passhkm: com.focusPage("#passhkm", "#customerModal"),
            qrcode: null,
            qrcodeCustomer: com.focusPage("#qrcodeCustomer"),

            approveContract: com.focusPage("#approveContract", "#approvalModal"),
            approveComment: com.focusPage("#approveComment", "#approvalModal"),

            // 合同记录弹窗相关元素
            recordCommitTime: com.focusPage("#recordCommitTime", "#contractRecordModal"),
            recordStartTime: com.focusPage("#recordStartTime", "#contractRecordModal"),
            recordEndTime: com.focusPage("#recordEndTime", "#contractRecordModal"),
            recordComment: com.focusPage("#recordComment", "#contractRecordModal"),
        },
        btns: {
            saveBtn: com.focusPage('#saveBtn'),
            approvalBtn: com.focusPage('#approvalBtn'),
            register: com.focusPage("#register"),
            authentication: com.focusPage("#authentication"),
            sendAuth: com.focusPage("#sendAuth"),
            confirm: com.focusPage("#confirm"),
            reset: com.focusPage("#reset"),
            signBtn: com.focusPage("#signBtn", "#decorationContractModal"),
            backBtn: com.focusPage("#backBtn"),
            identityBtn: com.focusPage("#identityBtn", "#customerModal"),
            passportBtn: com.focusPage("#passportBtn", "#customerModal"),
            passhkmBtn: com.focusPage("#passhkmBtn", "#customerModal"),
            
            approvalSubmitBtn: com.focusPage("#approvalSubmitBtn", "#approvalModal").on("click", approval),
            saveRecordBtn: com.focusPage("#saveRecordBtn", "#contractRecordModal"),
        },
        modals: {
            qrcodeModal: null,
            decorationContractModal: com.focusPage("#decorationContractModal"),
            customerModal: com.focusPage("#customerModal"),
            approvalModal: com.focusPage("#approvalModal"),
            contractRecordModal: com.focusPage("#contractRecordModal"),
        },

        decorationInfo: com.focusPage("#decorationInfo"),
        customerInfo: com.focusPage("#customerInfo"),
        contractRecordInfo: com.focusPage("#contractRecordInfo"),

        decoration: null,

        dcid: null,
        identity: null,
        passport: null,
        passhkm: null,

        authFlag: false,

        status: {},

        pageType: params.urlLoadParams.depage,
    };

    com.focusPage('#fl-statement').statement("装修单", "合同");
    com.focusPage('#fl-statement2').statement("合同", "列表");

    if (decorationContract.showtype == "design") {
        decorationContract.btns.saveBtn.addClass("hide");
        decorationContract.btns.approvalBtn.addClass("hide");
    }

    decorationContract.modals.qrcodeModal = com.initForm("qrcodeModal", "二维码", [{
        "id": "qrcode",
        "type": "div",
        "clazz": "qrcode"
    }], []);
    decorationContract.items.qrcode = com.focusPage("#qrcode");

    com.post(api.decoration.queryDecorationByOrderId, {
        "decorationOrderId": params.decoration.orderId
    }, function(res) {

        var decoration = res.decoration;
        
        decorationContract.authFlag = [1, 2].indexOf(decoration.customer.status) != -1;
        decorationContract.identity = decoration.customer.identity;
        decorationContract.passport = decoration.customer.passport;
        decorationContract.passhkm = decoration.customer.passhkm;
        
        params.customer.cid = decoration.customer.cid;

        decorationContract.decoration = decoration;
    }, null, false);

    // 客户电子签认证状态横幅(elecsignauth: 0注册未实名/1已实名/2已签署, 无记录=未注册)
    com.post(api.decoration.queryElecsignAuthByCid, {
        "customer.cid": params.customer.cid
    }, function(res) {

        var labels = {};
        $.each(res.elecsignAuths || [], function(i, a) {
            var name = a.provider == 2 ? "e签宝" : "法大大";
            if (a.status === null || a.status === undefined) labels[name] = "未注册";
            else if (a.status == 0) labels[name] = "注册未实名";
            else if (a.status == 1) labels[name] = "已实名";
            else labels[name] = "已签署";
        });

        var html = "e签宝 <b style='color:" + (labels["e签宝"] == "已实名" ? "green" : "#d9534f") + ";'>" + (labels["e签宝"] || "未注册") + "</b> ｜ 法大大 <b style='color:" + (labels["法大大"] == "已实名" ? "green" : "#d9534f") + ";'>" + (labels["法大大"] || "未注册") + "</b>";

        // 认证状态进客户信息卡片(顶部横幅不再使用)
        com.focusPage("#customerAuthPlatform").html(html);
    }, null, false);
    
    com.post(api.data.confirmCustomer, {
        "customer.cid": params.customer.cid
    }, function(res) {

        decorationContract.authFlag = true;

        // design(合同设计)入口创建合同按钮恒隐藏: 初始化的design隐藏分支会被本异步回调覆盖, 此处按入口类型回补(2026-12-16 拍板)
        if (decorationContract.showtype != "design") {
            decorationContract.btns.saveBtn.removeClass("hide");
            decorationContract.btns.approvalBtn.removeClass("hide");
            decorationContract.btns.authentication.addClass("hide");
        }
    }, function(res){
        console.log(res);
    }, null, false);
    
    com.post(api.data.queryContract, {"contract.atttype": constant.data().contract.ATTTYPE_DECORATION_INT}, function(res) {
        decorationContract.items.approveContract.bindData(res.contracts, "cid", "name", " ");
    });
    
    // design(合同设计)入口恒隐藏创建合同按钮(与初始化design分支同口径)
    if(decorationContract.authFlag && decorationContract.showtype != "design") {
        decorationContract.btns.saveBtn.removeClass("hide");
        decorationContract.btns.approvalBtn.removeClass("hide");
        decorationContract.btns.authentication.addClass("hide");
    }
    
    customerItems(decorationContract.decoration);
    contractRecordItems();

    // 初始化合同记录弹窗中的日期时间控件
    com.datetime(decorationContract.items.recordCommitTime);
    com.datetime(decorationContract.items.recordStartTime);
    com.datetime(decorationContract.items.recordEndTime);

    decorationContract.status = constant.decoration().decorationContract.status.keys;

    com.post(api.data.querySignet, {}, function(res) {

        // 印章按厂商标注(1法大大/2e签宝), 供公司签时与合同厂商对齐防串号
        decorationContract.signets = res.signets || [];

        decorationContract.items.signet.bindData($.map(decorationContract.signets, function(s) {
            return $.extend({}, s, { name: s.name + "(" + constant.data().signet.provider.keys[s.provider == 2 ? 2 : 1] + ")" });
        }), "sid", "name", false);
    });

    if (decorationContract.pageType == "finance") {

        decorationContract.decorationInfo.hide();
        decorationContract.customerInfo.hide();
        decorationContract.contractRecordInfo.hide();
    }

    // 合同记录信息对象
    decorationContract.contractRecord = null;

    function customerItems(decoration) {

        var $widget = $('<div></div>').addClass("").prependTo(decorationContract.customerInfo);
        var $box = $('<div></div>').addClass("widget-box").appendTo($widget);
        var $header = $('<div></div>').addClass("widget-header header-color-green").appendTo($box);

        var name = $('<h4></h4>').attr('id', 'h4name_').text("客户").appendTo($header);
        var $body = $('<div></div>').addClass("widget-body").appendTo($box);
        var $main = $('<div></div>').addClass("widget-main").appendTo($body);
        var $info = $('<div></div>').css("padding", "5px").appendTo($main);

        $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('姓名: ' + decoration.customer.name)).appendTo($info);
        $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('地址: ' + (decoration.customer.address == "" ? "暂无" : decoration.customer.address))).appendTo($info);
        $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('客户关系: ' + decoration.customer.relationshipType));
        $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('身份证: ' + (decoration.customer.identity == "" || decoration.customer.identity == null ? "暂无" : decoration.customer.identity.replace(/(.{6}).*(.{4})/, '$1********$2')))).appendTo($info);
        $('<div></div>').append($('<label></label>').attr('for', 'form-field').addClass("red").text('认证: ' + (decorationContract.authFlag ? "已认证" : "未认证"))).appendTo($info);
        $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('电子签认证: ').append($('<span></span>').attr('id', 'customerAuthPlatform').text('加载中...'))).appendTo($info);

        var $widget2 = $('<div></div>').addClass("").prependTo(decorationContract.decorationInfo);
        var $box2 = $('<div></div>').addClass("widget-box").appendTo($widget2);
        var $header2 = $('<div></div>').addClass("widget-header header-color-orange").appendTo($box2);

        var name2 = $('<h4></h4>').attr('id', 'h4name_').text("装修单").appendTo($header2);

        var $body2 = $('<div></div>').addClass("widget-body").appendTo($box2);
        var $main2 = $('<div></div>').addClass("widget-main").appendTo($body2);
        var $info2 = $('<div></div>').css("padding", "5px").appendTo($main2);

        $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('装修单号: ' + decoration.orderId)).appendTo($info2);
        $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('楼盘地址: ' + decoration.house.village.name + " " + decoration.house.houseNumber)).appendTo($info2);
        $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('报价版本: ' + decoration.version.name)).appendTo($info2);
        $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('设计师: ' + decoration.designer.currentName)).appendTo($info2);
        $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('业务员: ' + decoration.salesman.currentName)).appendTo($info2);

    }

    function contractRecordItems() {

        var $widget = $('<div></div>').addClass("").prependTo(decorationContract.contractRecordInfo);
        var $box = $('<div></div>').addClass("widget-box").appendTo($widget);
        var $header = $('<div></div>').addClass("widget-header header-color-blue").appendTo($box);

        var name = $('<h4></h4>').attr('id', 'h4name_record').text("合同记录").appendTo($header);

        // 添加完成按钮（仅当结束时间为空时显示）
        var $completeBtn = $('<a></a>')
            .addClass('btn btn-xs btn-success pull-right')
            .css('margin', '8px')
            .html('<i class="icon-ok"></i> 完成')
            .attr('id', 'completeContractRecordBtn')
            .hide()
            .on('click', function() {
                completeContractRecord();
            })
            .appendTo($header);

        // 添加编辑按钮
        var $editBtn = $('<a></a>')
            .addClass('btn btn-xs btn-info pull-right')
            .css('margin', '8px')
            .html('<i class="icon-edit"></i> 编辑')
            .on('click', function() {
                showContractRecordModal();
            })
            .appendTo($header);

        var $body = $('<div></div>').addClass("widget-body").appendTo($box);
        var $main = $('<div></div>').addClass("widget-main").appendTo($body);
        var $info = $('<div></div>').css("padding", "5px").appendTo($main);

        // 查询合同记录
        com.post(api.decoration.queryDecorationContractRecord, {
            "decorationContractRecord.orderId": params.decoration.orderId
        }, function(res) {
            var records = res.decorationContractRecords || [];
            if (records.length > 0) {
                decorationContract.contractRecord = records[0];

                var record = records[0];
                var commitTime = record.commitTime || "暂无";
                var startTime = record.startTime || "暂无";
                var endTime = record.endTime || "暂无";
                var comment = record.comment || "暂无";

                $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('提交时间: ' + commitTime)).appendTo($info);
                $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('开始时间: ' + startTime)).appendTo($info);
                $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('结束时间: ' + endTime)).appendTo($info);
                $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('备注: ' + comment)).appendTo($info);

                // 如果结束时间为空，显示完成按钮
                if (!record.endTime) {
                    $('#completeContractRecordBtn').show();
                }
            } else {
                $('<div></div>').append($('<label></label>').attr('for', 'form-field').text('暂无合同记录')).appendTo($info);
            }
        });
    }

    function showContractRecordModal() {

        var record = decorationContract.contractRecord;

        if (record) {
            decorationContract.items.recordCommitTime.val(record.commitTime || "");
            decorationContract.items.recordStartTime.val(record.startTime || "");
            decorationContract.items.recordEndTime.val(record.endTime || "");
            decorationContract.items.recordComment.val(record.comment || "");
        } else {
            decorationContract.items.recordCommitTime.val("");
            decorationContract.items.recordStartTime.val("");
            decorationContract.items.recordEndTime.val("");
            decorationContract.items.recordComment.val("");
        }

        // 显示模态框
        decorationContract.modals.contractRecordModal.modal("show");
    }

    var searcher = new Searcher();

    searcher.set("pageltList", "pageltList", "contracts", api.decoration.queryDecorationContractByOrderId, {
        "decorationContract.orderId": params.decoration.orderId
    }, null, null, "decorationContracts", true);

    var lineprops = [{
        fieId: "orderId",
        name: "装修单号",
        prop: "orderId",
        clazz: "blue",
    }, {
        fieId: "provider",
        name: "签约厂商",
        prop: "provider",
        clazz: "red",
        dataset: constant.data().signet.provider.keys,
        show: function(v) {

            return v.provider = v.provider == 2 ? 2 : 1;
        }
    }, {
        fieId: "name",
        name: "状态",
        prop: "status",
        clazz: "red",
        dataset: decorationContract.status
    }, {
        fieId: "ishow",
        name: "是否显示",
        prop: "ishow",
        clazz: "red",
        dataset: {
            0: "显示",
            1: "隐藏"
        }
    }, {
        fieId: "creater.currentName",
        name: "创建人",
        prop: "creater.currentName",
        clazz: "grey",
    }, {
        fieId: "signner.currentName",
        name: "签署人",
        prop: "signner.currentName",
        clazz: "grey",
        show: function(v) {

            return v.signner.currentName = v.signner.currentName ? v.signner.currentName : "无";
        }
    }, {
        fieId: "filinner.currentName",
        name: "归档人",
        prop: "filinner.currentName",
        clazz: "grey",
        show: function(v) {

            return v.filinner.currentName = v.filinner.currentName ? v.filinner.currentName : "无";
        }
    }, {
        fieId: "createTime",
        name: "创建时间",
        prop: "createTime",
        clazz: "green ",
    }, {
        fieId: "cussignTime",
        name: "公司签时间",
        prop: "comsignTime",
        clazz: "green ",
        show: function(v) {

            return v.comsignTime = v.comsignTime ? v.comsignTime : "无";
        }
    }, {
        fieId: "brand",
        name: "客户签时间",
        prop: "cussignTime",
        clazz: "green ",
        show: function(v) {

            return v.cussignTime = v.cussignTime ? v.cussignTime : "无";
        }
    }, {
        fieId: "filingTime",
        name: "归档时间",
        prop: "filingTime",
        clazz: "green ",
        show: function(v) {

            return v.filingTime = v.filingTime ? v.filingTime : "无";
        }
    }, ];

    var cardbtns = [{
        name: "查看",
        clazz: "btn-yellow",
        handle: function(v) {

            viewContract(v.dcid);
        },
    }, {
        name: "数据",
        clazz: "btn-yellow",
        handle: function(v) {

            params.data.decorationContract = v;

            com.popup4page("#layerPopUp", "/views/decoration/decorationContractDetail.html", "合同注入数据");
        },
    }, {
        name: "生成",
        clazz: "btn-yellow",
        handle: function(v) {
            
            console.log(v);

            makeContract(v);
        },
        show: function(v) {

            return v.status == 5;
        }
    }, {
        name: "归档",
        clazz: "btn-success",
        handle: function(v) {

            filingContract(v.dcid);
        },
        show: function(v) {

            return v.status == constant.decoration().decorationContract.STATUS_SIGN_INT;
        }
    }, {
        name: "下载",
        clazz: "btn-warning",
        handle: function(v) {

            downloadContract(v);
        },
        show: function(v) {

            return [constant.decoration().decorationContract.STATUS_FILE_INT, constant.decoration().decorationContract.STATUS_FILELOCAL_INT].indexOf(v.status) != -1 && (decorationContract.showtype != "design" && decorationContract.showtype != "plan");
        }
    }, {
        name: "隐藏",
        clazz: "btn-danger",
        handle: function(v) {

            showContract(v.dcid, 1);
        },
        show: function(v) {

            return v.ishow == 0 && (decorationContract.showtype != "design" && decorationContract.showtype != "plan");
        }
    }, {
        name: "显示",
        clazz: "btn-inverse",
        handle: function(v) {

            showContract(v.dcid, 0);
        },
        show: function(v) {

            return v.ishow == 1;
        }
    }, {
        name: "已签",
        clazz: "btn-success",
        handle: function(v) {

            signContract(v.dcid);
        },
        show: function(v) {

            return v.status == constant.decoration().decorationContract.STATUS_VALID_INT && decorationContract.showtype != "design";
        }
    }, {
        name: "失效",
        clazz: "btn-danger",
        handle: function(v) {

            expireContract(v.dcid);
        },
        show: function(v) {

            return v.status == constant.decoration().decorationContract.STATUS_VALID_INT;
        }
    }, {
        type: "newline"
    }, {
        name: "公司签",
        clazz: "btn-purple",
        handle: function(v) {

            companySign(v);
        },
        show: function(v) {

            return v.status == constant.decoration().decorationContract.STATUS_VALID_INT && decorationContract.showtype != "design";
        }
    }, {
        name: "客户签",
        clazz: "btn-purple",
        handle: function(v) {

            customerSign(v);
        },
        show: function(v) {

            return v.status == constant.decoration().decorationContract.STATUS_VALID_INT;
        }
    }, {
        name: "二维签名",
        clazz: "btn-info",
        handle: function(v) {

            showQRCode(decorationContract.items.qrcode, "http://service-erp.fanglin.vip/platform/" + "/views/contract/redirect1.html?dcid=" + v.dcid + "&type=1");
        },
        show: function(v) {

            return v.status == constant.decoration().decorationContract.STATUS_VALID_INT;
        }
    }, {
        name: "二维客签",
        clazz: "btn-info",
        handle: function(v) {

            showQRCode(decorationContract.items.qrcode, "http://service-erp.fanglin.vip/platform/" + "/views/contract/redirect1.html?dcid=" + v.dcid + "&type=2");
        },
        show: function(v) {

            return v.status == constant.decoration().decorationContract.STATUS_VALID_INT;
        }
    }, {
        type: "newline"
    }, {
        name: "签名通知",
        clazz: "btn-success",
        handle: function(v) {

            sendNotice("是否发送签章通知", v.dcid, 1);
        },
        show: function(v) {

            return v.status == constant.decoration().decorationContract.STATUS_VALID_INT;
        }
    }, {
        name: "客签通知",
        clazz: "btn-success",
        handle: function(v) {

            sendNotice("是否发送签订通知", v.dcid, 2);
        },
        show: function(v) {

            return v.status == constant.decoration().decorationContract.STATUS_VALID_INT;
        }
    }, {
        name: "查看通知",
        clazz: "btn-yellow",
        handle: function(v) {

            showContract(v.dcid, 1);
        },
        show: function() {

            return false;
        }
    }, {
        name: "下载通知",
        clazz: "btn-yellow",
        handle: function(v) {

            sendNotice("是否发送下载通知", v.dcid, 4);
        },
        show: function() {

            return false;
        }
    }, {
        name: "二维查看",
        clazz: "btn-info",
        handle: function(v) {

            showQRCode(decorationContract.items.qrcode, "http://service-erp.fanglin.vip/platform/" + "/views/contract/redirect1.html?dcid=" + v.dcid + "&type=1");
        },
        show: function() {

            return false;
        }
    }, ];

    searcher.card("name", lineprops, cardbtns).render();

    decorationContract.btns.backBtn.on("click", function() {

        com.switchPage(params.historyPage);
    });

    // 跳转创建合同弹窗
    decorationContract.btns.saveBtn.on("click", function() {

        if (!decorationContract.authFlag) {
            com.showAlert(com.warning, "客户未认证");
            return false;
        }
        
        params.decoration.contract = null;

        com.popup4page("#layerPopUp", "/views/decoration/decorationContract2create.html", "创建合同", null, function() {

            searcher.doSearch();
        });
    });
    
    decorationContract.btns.approvalBtn.on("click", function() {

        if (!decorationContract.authFlag) {
            com.showAlert(com.warning, "客户未认证");
            return false;
        }
        
        approvalUtils.initqueryApprovalUser('approveMan', 24);

        decorationContract.modals.approvalModal.modal("show");
    });

    // 注册按钮
    decorationContract.btns.register.on("click", function() {

        com.showConfirm("确定要注册吗?", function() {

            com.post(api.data.registCustomer, {
                "customer.cid": params.decoration.cid
            }, function(res) {

                com.showAlert(com.info, "注册成功");
            });
        });
    });

    // 认证按钮
    decorationContract.btns.authentication.on("click", function() {

        decorationContract.items.qrcodeCustomer.html("");

        decorationContract.items.identity.val(decorationContract.identity == "" || decorationContract.identity == null ? "暂无" : decorationContract.identity);
        decorationContract.items.passport.val(decorationContract.passport == "" || decorationContract.passport == null ? "暂无" : decorationContract.passport);
        decorationContract.items.passhkm.val(decorationContract.passhkm == "" || decorationContract.passhkm == null ? "暂无" : decorationContract.passhkm);

        decorationContract.modals.customerModal.modal("show");
    });

    // 认证-身份证二维码
    decorationContract.btns.identityBtn.on("click", function() {

        decorationContract.items.qrcodeCustomer.html("");

        // contractProvider=目标合同厂商(客户签/公司签时缓存): 传provider按该厂商实名(跨厂商自动定向重实名, 不覆盖其他厂商认证信息)
        var authParams = {
            "customer.cid": params.decoration.cid,
            "customer.identity": decorationContract.identity,
            "customer.provider": $("input[name='authProvider']:checked", "#customerModal").val()
        };

        com.post(api.data.authCustomer, authParams, function(res) {

            showQRCode(decorationContract.items.qrcodeCustomer, res.redirect);
            com.showAlert(com.info, "二维码已生成");
        });
    });

    // 认证-护照二维码
    decorationContract.btns.passportBtn.on("click", function() {

        decorationContract.items.qrcodeCustomer.html("");

        var authParams = {
            "customer.cid": params.decoration.cid,
            "customer.passport": decorationContract.passport,
            "customer.provider": $("input[name='authProvider']:checked", "#customerModal").val()
        };

        com.post(api.data.authCustomer, authParams, function(res) {

            showQRCode(decorationContract.items.qrcodeCustomer, res.redirect);
            com.showAlert(com.info, "二维码已生成");
        });
    });

    // 认证-港澳通行证二维码
    decorationContract.btns.passhkmBtn.on("click", function() {

        decorationContract.items.qrcodeCustomer.html("");

        var authParams = {
            "customer.cid": params.decoration.cid,
            "customer.passhkm": decorationContract.passhkm,
            "customer.provider": $("input[name='authProvider']:checked", "#customerModal").val()
        };

        com.post(api.data.authCustomer, authParams, function(res) {

            showQRCode(decorationContract.items.qrcodeCustomer, res.redirect);
            com.showAlert(com.info, "二维码已生成");
        });
    });

    // 认证通知
    decorationContract.btns.sendAuth.on("click", function() {

        com.post(api.decoration.sendDecorationContractForAuth, {
            "decorationContract.orderId": params.decoration.orderId
        }, function(res) {

            com.popup4frame("认证", res.redirect);
        });
    });

    // 确认按钮
    decorationContract.btns.confirm.on("click", function() {

        com.post(api.data.confirmCustomer, {
            "customer.cid": params.decoration.cid
        }, function(res) {

            searcher.doSearch();
        });
    });

    decorationContract.btns.signBtn.on('click', function() {

        // 章厂商与合同厂商防呆(双方provider齐备才拦, 历史null数据保持旧行为)
        var sid = decorationContract.items.signet.val();
        var signet = null;
        $.each(decorationContract.signets || [], function(i, s) {
            if (s.sid == sid) { signet = s; return false; }
        });

        if (signet && signet.provider != null && decorationContract.contractProvider != null && signet.provider != decorationContract.contractProvider) {
            com.showAlert(com.warning, "所选印章为" + constant.data().signet.provider.keys[signet.provider == 2 ? 2 : 1] + "印章, 与该合同签约厂商不一致, 请选择同厂商印章");
            return;
        }

        // 章等级与装修单等级防呆(与下拉过滤同口径: 限等级章仅同等级单可用, 装修单等级未设置亦拦, 服务端130194兜底)
        var dgrade = decorationContract.decoration ? decorationContract.decoration.grade : null;
        if (signet && signet.grade && signet.grade != dgrade) {
            com.showAlert(com.warning, "所选印章限" + signet.grade + "等级装修单使用, 当前装修单等级" + (dgrade ? "为" + dgrade : "未设置") + ", 请更换印章");
            return;
        }

        com.post(api.decoration.signDecorationContractForCompany, {
            "decorationContract.dcid": decorationContract.dcid,
            "signet.sid": decorationContract.items.signet.val()
        });

        decorationContract.modals.decorationContractModal.modal("hide");
    });

    decorationContract.btns.reset.on('click', function() {

        com.showConfirm("是否重置客户认证", function() {

            com.post(api.data.resetCustomer, {
                "customer.cid": params.decoration.cid
            });
        });
    });

    // 保存合同记录
    decorationContract.btns.saveRecordBtn.on('click', function() {

        var recordData = {
            "decorationContractRecord.orderId": params.decoration.orderId,
            "decorationContractRecord.commitTime": decorationContract.items.recordCommitTime.val(),
            "decorationContractRecord.startTime": decorationContract.items.recordStartTime.val(),
            "decorationContractRecord.endTime": decorationContract.items.recordEndTime.val(),
            "decorationContractRecord.comment": decorationContract.items.recordComment.val()
        };

        com.post(api.decoration.updateDecorationContract, recordData, function(res) {

            com.showAlert(com.info, "保存成功");
            decorationContract.modals.contractRecordModal.modal("hide");

            // 刷新合同记录显示
            decorationContract.contractRecordInfo.html("");
            contractRecordItems();
        }, function(err) {
            com.showAlert(com.error, err.errorMsg || "保存失败");
        });
    });

    // 完成合同记录 - 更新结束时间为当前时间
    function completeContractRecord() {

        com.showConfirm("确认完成合同？结束时间将更新为当前时间", function() {

            // 获取当前时间并格式化
            var currentTime = com.dateFormat(new Date(), 'yyyy-MM-dd HH:mm:ss');

            var recordData = {
                "decorationContractRecord.orderId": params.decoration.orderId,
                "decorationContractRecord.endTime": currentTime
            };

            // 如果有合同记录，也需要传递其他字段
            if (decorationContract.contractRecord) {
                recordData["decorationContractRecord.commitTime"] = decorationContract.contractRecord.commitTime || "";
                recordData["decorationContractRecord.startTime"] = decorationContract.contractRecord.startTime || "";
                recordData["decorationContractRecord.comment"] = decorationContract.contractRecord.comment || "";
            }

            com.post(api.decoration.updateDecorationContract, recordData, function(res) {

                com.showAlert(com.info, "合同已完成");

                // 刷新合同记录显示
                decorationContract.contractRecordInfo.html("");
                contractRecordItems();
            }, function(err) {
                com.showAlert(com.error, err.errorMsg || "操作失败");
            });
        });
    }

    function sendNotice(title, dcid, type) {

        com.showConfirm(title, function() {

            com.post(api.decoration.sendDecorationContract, {
                "decorationContract.dcid": dcid,
                "decorationContract.type": type
            });
        });
    }

    function showQRCode(qrcode, url) {

        qrcode.html("").qrcode({
            render: "canvas",
            width: 150,
            height: 150,
            text: url
        });
        if (qrcode == decorationContract.items.qrcode) {

            decorationContract.modals.qrcodeModal.modal('show');
        }
    }

    // 公司签按钮
    function companySign(v) {

        decorationContract.dcid = v.dcid;
        decorationContract.contractProvider = v.provider;

        // 印章下拉按合同厂商+等级过滤(双并行防呆: 厂商一致, 等级=不限制章或与装修单等级一致), 无匹配章给明确提示
        var provider = v.provider == 2 ? 2 : 1;
        var dgrade = decorationContract.decoration ? decorationContract.decoration.grade : null;
        var matched = $.map(decorationContract.signets || [], function(s) {
            var providerOk = (s.provider == null ? 1 : s.provider) == provider;
            var gradeOk = !s.grade || s.grade == dgrade;
            return providerOk && gradeOk ? s : null;
        });

        decorationContract.items.signet.bindData($.map(matched, function(s) {
            return $.extend({}, s, { name: s.name + "(" + constant.data().signet.provider.keys[s.provider == 2 ? 2 : 1] + ")" + (s.grade ? "[" + s.grade + "级]" : "") });
        }), "sid", "name", false);

        if (matched.length == 0) {
            com.showAlert(com.warning, "该公司暂无可用印章(需与合同厂商一致, 且等级为不限制或与装修单等级匹配), 请先在印章维护中补全并完成认证授权");
        }

        decorationContract.modals.decorationContractModal.modal("show");
    }

    // 客户签按钮
    function customerSign(v) {

        decorationContract.contractProvider = v.provider;

        com.post(api.decoration.signDecorationContractForCustomer, {
            "decorationContract.dcid": v.dcid,
            "customer.cid": params.decoration.cid
        }, function(res) {

            com.popup4frame("客户签", res.redirect);
        }, function(res) {

            // 130189=按合同厂商无认证账号: 引导定向重实名(行式认证, 不覆盖其他厂商的认证信息)
            if (res.errorCode == 130189) {
                com.showConfirm("客户未按该合同的签约厂商完成实名认证, 是否按合同厂商重新发起实名认证? 认证完成后请重新签署", function() {
                    decorationContract.modals.customerModal.modal("show");
                });
            }
        });
    }
    
    function makeContract(v) {

        params.decoration.contract = v;

        com.popup4page("#layerPopUp", "/views/decoration/decorationContract2create.html", "创建合同", null, function() {

            searcher.doSearch();

            // 查询合同记录并更新卡片信息
            com.post(api.decoration.queryDecorationContractRecord, {
                "decorationContractRecord.orderId": params.decoration.orderId
            }, function(res) {
                var records = res.decorationContractRecords || [];
                if (records.length > 0) {
                    decorationContract.contractRecord = records[0];
                }

                // 刷新合同记录显示
                decorationContract.contractRecordInfo.html("");
                contractRecordItems();
            });
        });
    }

    // 合同查看按钮
    function viewContract(dcid) {

        com.post(api.decoration.viewDecorationContract, {
            "decorationContract.dcid": dcid
        }, function(res) {

            // 签署中/未生成的合同redirect为空, 空地址开弹窗会崩溃(layui null[1])
            if (!res.redirect) {
                com.showAlert(com.warning, "合同暂无可预览文件(签署中或文件未生成)");
                return;
            }

            com.popup4frame("合同查看", res.redirect);
        });
    }
    // 合同已签按钮
    function signContract(dcid) {

        com.showConfirm("是否已签合同?", function() {

            com.post(api.decoration.affixDecorationContract, {
                "decorationContract.dcid": dcid
            }, function() {

                searcher.doSearch();
            });
        });
    }

    // 合同失效按钮
    function expireContract(dcid) {

        com.showConfirm("是否失效合同?", function() {

            com.post(api.decoration.expireDecorationContract, {
                "decorationContract.dcid": dcid
            }, function() {

                searcher.doSearch();
            });
        });
    }

    // 合同归档按钮
    function filingContract(dcid) {

        com.showConfirm("是否归档?", function() {

            com.post(api.decoration.filingDecorationContract, {
                "decorationContract.dcid": dcid
            }, function() {

                searcher.doSearch();
            });
        });
    }

    function downloadContract(v) {

        if (v.status == constant.decoration().decorationContract.STATUS_FILE_INT)
            window.open(v.download);
        else
            com.popup("装修单: " + v.orderId + " 合同", config.media + v.path);
    }

    function showContract(dcid, ishow) {

        com.post(api.decoration.showDecorationContract, {
            "decorationContract.dcid": dcid,
            "decorationContract.ishow": ishow
        }, function() {

            searcher.doSearch();
        });
    }
    
    function approval() {

        if (com.validate("approvalModal")) {
            return false;
        }

        var approver = com.focusPage("#approveMan").find('input:checked').attr('userid');

        if (approver == null || approver == "") {
            com.showAlert(com.error, "请选择审批人");
            return false;
        }
        
        var contract = null;
        
        com.post(api.data.queryContractByCid, {"contract.cid": decorationContract.items.approveContract.val()}, function(res){
            
            contract = res.contract;
        }, null, false);
        
        if(!contract){
            com.showAlert(com.error, "合同模板不存在");
            return false;
        }
        
        var contractargs = com.splitUrl(contract.page);
        
        if (contractargs.company == "1" && decorationContract.decoration.customer.type == 0) {
            com.showAlert(com.warning, "客户类型为个人");
            return false;
        }

        com.showConfirm("是否确认提交审批", function() {

            var options = {
                "approval.receiver.userId": approver,
                "approval.comment": decorationContract.items.approveComment.val(),
                
                "approvalDecorationContract.cid": decorationContract.items.approveContract.val(),
                "approvalDecorationContract.orderId": decorationContract.decoration.orderId,
            };
            
            com.post(api.approval.submitApprovalForDecorationContract, options, function(res) {

                com.showAlert(com.info, "操作成功");

                com.clearValidator();
                searcher.doSearch();

                decorationContract.modals.approvalModal.modal("hide");
            });
        });
    }
});
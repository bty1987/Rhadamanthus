$(function() {

    var instorer = {
        $nowLine: null,
        saveBtn: com.focusPage("#saveBtn").on("click", saveData),
        cancelBtn: com.focusPage("#cancelBtn"),
        saveUserBtn: com.focusPage("#saveUserBtn").on("click", saveUser),
        instorerRightModal: com.focusPage("#instorerRightModal").on("show.bs.modal", function(a) {

        }).on("hide.bs.modal", function(a) {

        }),
        modal: com.focusPage("#instorerModal").on("show.bs.modal", function(a) {

            com.clearValidator();
        }).on("hide.bs.modal", function(a) {

            instorer.editFlg = false;
            instorer.repeatFlg = false;
            com.focusPage("#password").removeAttr('disabled');
            com.focusPage("#loginId").removeAttr('disabled')
        }),
        instorerModelItems: {
            instorerName: com.focusPage("#instorerName"),
            loginId: com.focusPage("#loginId"),
            password: com.focusPage("#password"),
        },
        data: {
            materialTypeData: {},
            materialBrandData: {},
            measurementUnitData: {}
        },
        editFlg: !1,
        repeatFlg: !1,
    };
    var tag_input = com.focusPage("#user");

    tag_input.tag({
        placeholder: tag_input.attr('placeholder'),
        isStaticResource: false,
        flsource: {
            url: api.personel.queryUserByPinyin,
            postData: {
                "departmentType.name": '主材部',
                "user.status": 0
            },
            resultList: "autoFillKeyValue",
            keyPath: "key",
            valuePath: "value",
            isResultTypeMap: true, // 是否是key - value 形式的列表
        },
    });

    var lineprops = (function() {

        return [{
            field: "userId",
            name: "驻店ID",
            prop: "userId",
            clazz: "blue"
        }, {
            field: "loginId",
            name: "登陆名",
            prop: "loginId",
            clazz: "grey"
        }, {
            field: "phone",
            name: "联系方式",
            prop: function(v) { return com.checkNull(v.phone, "无"); },
            clazz: "grey"
        }, {
            field: "isLogin",
            name: "登陆状态",
            prop: function(v) { return v.isLogin == 0 ? "禁用" : "启用"; },
            clazz: "red"
        }];
    })();

    // 启用开关的后端接口已不存在, 添加缺少必填的部门/职位, 均不展示; 统一在人事模块维护
    var linebtns = (function() {

        return {
            edit: {
                name: "编辑",
                clazz: "btn-success",
                handle: function(v) {
                    instorer.$nowLine = v;
                    editInstorer(v);
                }
            }
        };
    })();

    var buttons = [];

    var _condArr = ['personel-userId', 'personel-userName', 'personel-userstatus', 'personel-phone'];

    var searcher = new Searcher();

    searcher.set("condList", "pagenation", "resultList", api.data.pageInstorer, null, _condArr, "materialModelPostData", null, false, buttons);
    searcher.line("currentName", lineprops, linebtns).render();

    $('a[name="add"]', com.focusPage('#pagenation')).click(function() {

        instorer.editFlg = !1;
        com.cleanItems(instorer.instorerModelItems);
        instorer.modal.modal("show");
    });

    function saveData() {

        if (!com.validate('instorerModal') && !instorer.repeatFlg) {

            var _name = instorer.instorerModelItems.instorerName.val();

            // 登陆名后端不支持修改; 手机号/旧工号为整体更新, 原值须带回否则会被清空
            var _params = instorer.editFlg ? {
                "instorer.uid": instorer.$nowLine.uid,
                "instorer.userName": _name,
                "instorer.currentName": _name,
                "instorer.phone": instorer.$nowLine.phone,
                "instorer.oldUserId": instorer.$nowLine.oldUserId
            } : {
                "instorer.name": _name,
                "instorer.loginId": instorer.instorerModelItems.loginId.val(),
                "instorer.password": instorer.instorerModelItems.password.val()
            };

            com.post(instorer.editFlg ? api.data.updateInstorer : api.data.addInstorer, _params, function(a) {

                instorer.modal.modal("hide");
                searcher.doSearch();
            });
        }
    }

    function deleteMaterial(mmid) {

        var options = {};

        options["ids[0]"] = mmid;

        com.post(api.material.deleteMaterialModelByIds, options, function() {

            searcher.doSearch();
        });
    }

    function editInstorer(c) {

        instorer.editFlg = !0;

        instorer.instorerModelItems.instorerName.val(c.userName);
        instorer.instorerModelItems.loginId.val(c.loginId).attr('disabled', true);
        instorer.instorerModelItems.password.val(null).attr('disabled', true);

        instorer.modal.modal("show");
    }

    function updateStatus(id, isLogin, failcallBack) {

        com.post(api.data.updateInstorerForLogin, {
            "instorer.sid": id,
            "instorer.isLogin": isLogin,
        }, function() {

        }, function() {

            failcallBack && failcallBack();
        });
    }

    function saveUser() {

        var options = {
            "instorerUserRight.sid": instorer.sid,
        };

        var users = $("#user").val();

        if (users) {
            users = users.split(', ');
            if (users.length) {
                $.each(users, function(i, v) {

                    options['userIds[' + i + ']'] = v;
                });
            }
        }

        com.post(api.data.updateInstorerUserRight, options, function() {

            instorer.instorerRightModal.modal("hide");
        });
    }
});

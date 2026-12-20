jQuery(function($) {

    var recruitment = {

        rid: null,
        deptType: [],
        deptList: {},
        dutyTypeMap: {},
        loginFlag: true,
        photoPath: "",
        identityPathF: "",
        identityPathB: "",

        btns: {
            saveBtn: com.focusPage("#saveBtn").on("click", AddsaveData),
            cancelBtn: com.focusPage("#cancelBtn"),
            save: com.focusPage("#save").on("click", save),
            cancel: com.focusPage("#cancel"),
            saveBtns: com.focusPage("#saveBtns").on("click", saveBtns),
        },

        modals: {
            recruitmentModal: com.focusPage("#recruitmentModal"),
            enterModal: com.focusPage("#enterModal"),
            pictureModal: com.focusPage("#pictureModal"),
            flowModal: com.focusPage("#flowModal"),
        },

        items: {
            name: com.focusPage("#name", "#recruitmentModal"),
            identity: com.focusPage("#identity", "#recruitmentModal"),
            place: com.focusPage("#place", "#recruitmentModal"),
            phone: com.focusPage("#phone", "#recruitmentModal"),
            employWay: com.focusPage("#employWay", "#recruitmentModal"),
            education: com.focusPage("#education", "#recruitmentModal"),
            companyId: com.focusPage("#companyId", "#recruitmentModal"),
            recDuty: com.focusPage("#recDuty", "#recruitmentModal"),

            photoPath: com.focusPage("#photoPath", "#pictureModal"),
            identityPathF: com.focusPage("#identityPathF", "#pictureModal"),
            identityPathB: com.focusPage("#identityPathB", "#pictureModal"),

            userName: com.focusPage("#userName", "#enterModal"),
            deptType: com.focusPage("#deptType", "#enterModal"),
            dept: com.focusPage("#dept", "#enterModal"),
            duty: com.focusPage("#duty", "#enterModal"),

            flowStatus: com.focusPage("#flowStatus", "#flowModal"),
            flowReason: com.focusPage("#flowReason", "#flowModal"),
        },

    };

    function initUser(v) {

        com.focusPage("#picture").val(v.photoPath);
        com.focusPage("#photoPath").attr("href", com.showImg(com.focusPage("#showImg"), v.photoPath, 150, 150, '', null));
        com.focusPage("#picture1").val(v.identityPathF);
        com.focusPage("#identityPathF").attr("href", com.showImg(com.focusPage("#showImg1"), v.identityPathF, 360, 260, '', null));
        com.focusPage("#picture2").val(v.identityPathB);
        com.focusPage("#identityPathB").attr("href", com.showImg(com.focusPage("#showImg2"), v.identityPathB, 360, 260, '', null));
    }

    com.focusPage("#employWay").bindData(constant.personel().recruitment.employWay.datas, "key", "value");
    com.focusPage("#education").bindData(constant.personel().recruitment.education.datas, "key", "value");

    // 应聘公司下拉与列表映射
    var companyMap = {};

    com.post(api.system.queryCompany, {}, function(res) {

        $.each(res.companys, function(i, v) {

            companyMap[v.cid] = v.name;
        });

        recruitment.items.companyId.bindData(res.companys, "cid", "name");
    }, null, false);

    // 状态机: 0待处理/1已入职/2已作废/3待面试/4待复试/5待入职/6已淘汰; 活跃态可编辑/流转/入职
    var ACTIVE_STATUS = [0, 3, 4, 5];

    var FLOW_STATUS = {
        0: [{v: 3, n: '待面试'}, {v: 4, n: '待复试'}, {v: 5, n: '待入职'}, {v: 1, n: '已入职'}, {v: 6, n: '已淘汰'}, {v: 2, n: '已作废'}],
        3: [{v: 4, n: '待复试'}, {v: 5, n: '待入职'}, {v: 1, n: '已入职'}, {v: 6, n: '已淘汰'}, {v: 2, n: '已作废'}],
        4: [{v: 5, n: '待入职'}, {v: 1, n: '已入职'}, {v: 6, n: '已淘汰'}, {v: 2, n: '已作废'}],
        5: [{v: 1, n: '已入职'}, {v: 6, n: '已淘汰'}, {v: 2, n: '已作废'}]
    };

    function inActiveStatus(v) {

        return ACTIVE_STATUS.indexOf(v.status) > -1;
    }

    com.post(api.communion.queryDepartmentType, {}, function(res) {

        recruitment.deptType = res.departmentTypes;
    }, null, false);

    recruitment.items.deptType.bindData(recruitment.deptType, "dtid", "name");

    recruitment.modals.recruitmentModal.on('show.bs.modal', function(e) {

        com.cleanItems(recruitment.items);
        com.clearValidator();
    });

    recruitment.modals.enterModal.on('show.bs.modal', function(e) {

        com.cleanItems(recruitment.items);
        com.clearValidator();
    });

    recruitment.modals.pictureModal.on('show.bs.modal', function(e) {

        com.cleanItems(recruitment.items);
        com.clearValidator();
    });

    recruitment.items.userName = com.focusPage("#userName");
    recruitment.items.deptType = com.focusPage("#deptType");
    recruitment.items.dept = com.focusPage("#dept");
    recruitment.items.duty = com.focusPage("#duty");

    recruitment.items.deptType.on("change", function(b, d) {

        com.post(api.communion.queryDepartmentByDtid, {
            "dept.type.dtid": $(this).val()
        }, function(res) {

            recruitment.items.dept.bindData(res.deptList, "did", "name");
            d && d();
        });

        com.post(api.system.queryDutyByDtid, {
            "duty.departmentType.dtid": $(this).val()
        }, function(res) {

            recruitment.dutyTypeMap = res.dutys;
            recruitment.items.duty.bindData(recruitment.dutyTypeMap, "did", "name");
        });

    }).trigger("change");

    // 流转弹窗: 目标为已淘汰(6)时必填原因, 原因留痕至流转备注(recruitmentoperation.type=2)
    recruitment.items.flowStatus.on("change", function() {

        com.focusPage("#flowReasonGroup").toggle(Number(this.value) == 6);
    });

    function flowSave() {

        var status = Number(recruitment.items.flowStatus.val() || -1);
        var reason = recruitment.items.flowReason.val().trim();

        if (status < 0) {
            return false;
        }

        var doFlow = function() {

            com.post(api.personel.updateRecruitmentForStatus, {
                "recruitment.rid": recruitment.rid,
                "recruitment.status": status
            }, function(res) {

                com.showAlert(com.info, "流转成功");
                recruitment.modals.flowModal.modal("hide");
                searcher.doSearch();
            });
        };

        if ("" != reason) {

            com.post(api.personel.addRecruitmentOperation, {
                "recruitmentOperation.rid": recruitment.rid,
                "recruitmentOperation.type": 2,
                "recruitmentOperation.comment": reason
            }, function(res) {

                doFlow();
            });

        } else {
            doFlow();
        }
    }

    com.focusPage("#flowSaveBtn").on("click", flowSave);

    recruitment.items.userName.on("blur", function() {

        if ("" == recruitment.items.userName.val().trim()) {
            com.showTip(com.focusPage("#userName", "#enterModal"), "用户名不能为空", "right");
            recruitment.loginFlag = false;
        } else {
            com.post(api.personel.queryUserByLoginId, {
                "user.loginId": recruitment.items.userName.val()
            }, function(res) {

                recruitment.loginFlag = false;
                com.showTip(com.focusPage("#userName", "#enterModal"), "用户名已存在", "right");
            }, function(res) {

                recruitment.loginFlag = true;
            });
        }
    });

    var searcher = new Searcher();

    searcher.base("condList", "pagenation", "resultList", api.personel.pageRecruitment);

    searcher.condition(["personel-name", "personel-identity", "personel-phone", "personel-recruitment-status", "personel-recruitment-employway"]);

    searcher.button([{
        id: "addRecruitment",
        name: "添加",
        clazz: "btn-primary",
        icon: "icon-plus"
    }]);

    var lineprops = [{
        field: "photoPath",
        type: "img",
        name: "头像",
        prop: "photoPath",
        clazz: "grey"
    }, {
        field: "name",
        name: "姓名",
        prop: "name",
        clazz: "grey"
    }, {
        field: "identity",
        name: "身份证号",
        prop: "identity",
        clazz: "grey"
    }, {
        field: "place",
        name: "地址",
        prop: "place",
        clazz: "grey"
    }, {
        field: "companyId",
        name: "应聘公司",
        prop: "companyId",
        clazz: "grey",
        dataset: companyMap
    }, {
        field: "duty",
        name: "应聘岗位",
        prop: "duty",
        clazz: "grey"
    }, {
        field: "createTime",
        name: "登记时间",
        prop: "createTime",
        clazz: "grey"
    }, {
        field: "employWay",
        name: "应聘方式",
        prop: "employWay",
        clazz: "red",
        dataset: constant.personel().recruitment.employWay.keys
    }, {
        field: "education",
        name: "学历",
        prop: "education",
        clazz: "red",
        dataset: constant.personel().recruitment.education.keys
    }, {
        field: "status",
        name: "状态",
        prop: "status",
        clazz: "red",
        dataset: constant.personel().recruitment.status.keys
    }, ];

    // 字段上的功能按钮(状态口径: 0待处理/3待面试/4待复试/5待入职为活跃态, 1入职/2作废/6淘汰为终态)
    var linebtns = [{
        name: "查看",
        clazz: "btn-blue",
        handle: function(v) {

            params['rid'] = v.rid;
            com.popup4page("#layerPopUp", api.index.selectRecruitment.url, "查看 ");
            return false;
        },
        show: function(v) {

            return (v.status != 2);
        }
    }, {
        name: "流转",
        clazz: "btn-blue",
        handle: function(v) {

            recruitment.rid = v.rid;
            recruitment.items.flowStatus.bindData(FLOW_STATUS[v.status] || [], "v", "n");
            recruitment.items.flowReason.val("");
            com.focusPage("#flowReasonGroup").hide();
            recruitment.modals.flowModal.modal("show");
            return false;
        },
        show: function(v) {

            return inActiveStatus(v);
        }
    }, {
        name: "入职",
        clazz: "btn-yellow",
        handle: function(v) {

            recruitment.modals.enterModal.modal("show");
            recruitment.rid = v.rid;
            return false;
        },
        show: function(v) {

            return inActiveStatus(v);
        }
    }, {
        name: "编辑",
        clazz: "btn-success",
        handle: function(v) {

            params['rid'] = v.rid;
            com.popup4page("#layerPopUp", api.index.updateRecruitment.url, "编辑", null, function() {

                searcher.doSearch();
            });
            return false;
        },
        show: function(v) {

            return inActiveStatus(v);
        }
    }, {
        name: "教育信息",
        clazz: "btn-yellow",
        handle: function(v) {

            params['rid'] = v.rid;
            com.popup4page("#layerPopUp", api.index.recruitmentEducation.url, "教育信息");
            return false;
        },
        show: function(v) {

            return inActiveStatus(v);
        }
    }, {
        name: "工作信息",
        clazz: "btn-pink",
        handle: function(v) {

            params['rid'] = v.rid;
            com.popup4page("#layerPopUp", api.index.recruitmentOperation.url, "工作信息");
            return false;
        },
        show: function(v) {

            return inActiveStatus(v);
        }
    }, {
        name: "作废",
        clazz: "btn-inverse",
        handle: function(v) {

            com.post(api.personel.cancelRecruitment, {
                "recruitment.rid": v.rid
            }, function(v) {

                com.showAlert(com.info, "作废成功");
                searcher.doSearch();
            });
            return false;
        },
        show: function(v) {

            return (v.status == 0);
        }
    }, {
        name: "图片",
        clazz: "btn-purple",
        handle: function(v) {

            recruitment.modals.pictureModal.modal("show");
            recruitment.rid = v.rid;
            initUser(v);
            return false;
        },
        show: function(v) {

            return inActiveStatus(v);
        }
    }, ];

    searcher.line("name", lineprops, linebtns).render();

    com.focusPage('#addRecruitment', '#pagenation').on("click", function() {

        recruitment.rid = null;

        recruitment.modals.recruitmentModal.modal("show");

    });

    // 添加
    function AddsaveData() {

        if (com.validate('addRecruitment'))
            return false;

        var url = api.personel.addRecruitment;

        var options = {
            "recruitment.name": recruitment.items.name.val(),
            "recruitment.identity": recruitment.items.identity.val(),
            "recruitment.place": recruitment.items.place.val(),
            "recruitment.phone": recruitment.items.phone.val(),
            "recruitment.employWay": recruitment.items.employWay.val(),
            "recruitment.education": recruitment.items.education.val(),
            "recruitment.companyId": recruitment.items.companyId.val(),
            "recruitment.duty": recruitment.items.recDuty.val(),
        };

        com.post(url, options, function() {

            searcher.doSearch();
            recruitment.modals.recruitmentModal.modal("hide");
        });
    }

    // 弹窗
    function save() {

        com.post(api.personel.queryRecruitmentByRid, {
            "recruitment.rid": recruitment.rid
        }, function(v) {

            saveData(v);
        });

    }

    // 入职
    function saveData(v) {

        if (com.validate("enterModal") || !recruitment.loginFlag) {
            return false;
        }

        var options = {

            "userInfo.salary": '0',
            "userInfo.gender": 1,
            "userInfo.level": 0,
            "userInfo.user.loginId": recruitment.items.userName.val().trim(),
            "userInfo.fangliner.userId": "",

            "userInfo.user.currentName": v.recruitment.name,
            "userInfo.user.userName": v.recruitment.name,
            "userInfo.user.dept.type.dtid": recruitment.items.deptType.val(),
            "userInfo.user.dept.did": recruitment.items.dept.val(),
            "userInfo.user.duty.did": recruitment.items.duty.val(),

            "userInfo.user.phone": v.recruitment.phone,
            "userInfo.user.identity": v.recruitment.identity,
            "userInfo.height": v.recruitment.height,
            "userInfo.weight": v.recruitment.weight,
            "userInfo.nation": v.recruitment.nation,
            "userInfo.phone": v.recruitment.phone,
            "userInfo.hometownPlace": v.recruitment.hometownPlace,
            "userInfo.qq": v.recruitment.qq,
            "userInfo.wechat": v.recruitment.wechat,
            "userInfo.email": v.recruitment.email,
            "userInfo.employWay": v.recruitment.employWay,
            "userInfo.political": v.recruitment.political,
            "userInfo.householdType": v.recruitment.householdType,
            "userInfo.education": v.recruitment.education,
            "userInfo.address": v.recruitment.address,
            "userInfo.hometownAddress": v.recruitment.place,
            "userInfo.specialty": v.recruitment.specialty,
            "userInfo.emergencyMan": v.recruitment.emergencyMan,
            "userInfo.emergencyPhone": v.recruitment.emergencyPhone,
            "userInfo.isMarried": v.recruitment.isMarried,
            "userInfo.isBirth": v.recruitment.isBirth,
            "userInfo.isCarLoan": v.recruitment.isCar,
            "userInfo.isHouseLoan": v.recruitment.isHouseLoan,
            "userInfo.isCarID": v.recruitment.isCarID,
            "userInfo.isPassID": v.recruitment.isPassID,
            "userInfo.isHMID": v.recruitment.isHMID,
            "userInfo.isTWID": v.recruitment.isTWID,

        };

        com.post(api.personel.queryRecruitmentEducation, {
            "recruitmentEducation.rid": recruitment.rid
        }, function(v) {

            $.each(v.recruitmentEducations, function(i, v) {

                options['userEducations[' + i + '].organ'] = v.organ;
                options['userEducations[' + i + '].certificate'] = v.certificate;
                options['userEducations[' + i + '].beginTime'] = v.beginTime;
                options['userEducations[' + i + '].endTime'] = v.endTime;
                options['userEducations[' + i + '].createTime'] = v.createTime;
                options['userEducations[' + i + '].specialty'] = v.specialty;
                options['userEducations[' + i + '].content'] = v.content;
            });
        }, null, false);

        com.post(api.personel.queryRecruitmentOperation, {
            "recruitmentOperation.rid": recruitment.rid
        }, function(v) {

            $.each(v.recruitmentOperations, function(i, v) {

                options['userOperations[' + i + '].company'] = v.company;
                options['userOperations[' + i + '].trade'] = v.trade;
                options['userOperations[' + i + '].duty'] = v.duty;
                options['userOperations[' + i + '].beginTime'] = v.beginTime;
                options['userOperations[' + i + '].endTime'] = v.endTime;
                options['userOperations[' + i + '].createTime'] = v.createTime;
                options['userOperations[' + i + '].specialty'] = v.specialty;
                options['userOperations[' + i + '].salary'] = v.salary;
                options['userOperations[' + i + '].comment'] = v.comment;
            });
        }, null, false);

        com.post(api.personel.addUser, options, function(res) {

            com.showAlert(com.info, "入职成功");

            com.post(api.personel.entryRecruitment, {
                "recruitment.rid": v.recruitment.rid
            }, function(res) {

                recruitment.modals.enterModal.modal("hide");
                searcher.doSearch();
            });
        });
    }

    function saveBtns() {

        parm = {
            "recruitment.rid": recruitment.rid,
            "recruitment.photoPath": com.focusPage("#picture").val(),
            "recruitment.identityPathF": com.focusPage("#picture1").val(),
            "recruitment.identityPathB": com.focusPage("#picture2").val()
        };

        com.post(api.personel.updateRecruitment, parm, function(res) {

            recruitment.photoPath = com.focusPage("#picture").val();
            recruitment.identityPathF = com.focusPage("#picture1").val();
            recruitment.identityPathB = com.focusPage("#picture2").val();
            com.showAlert(com.info, "操作成功");
            recruitment.modals.pictureModal.modal("hide");
            searcher.doSearch();
        });
    }
    ;

    function removePicture() {

        com.focusPage("#showImg").attr("src", "#");
        com.focusPage("#picture").val("");
        com.focusPage("#photoPath").attr("href", "javascript:void(0)");
    }

    com.uploadify("#pictureUpload", "上传图片", api.common.uploadImg, 'btn btn-success blue col-md-12', '*.jpg;*.jpge;*.gif;*.png', {
        'uploadType': 0
    }, 1, function(data) {

        com.focusPage("#picture").val(data.resUrl);
        com.focusPage("#photoPath").attr("href", com.showImg(com.focusPage("#showImg"), data.resUrl, 150, 150, ''));
    });

    function removePicture1() {

        com.focusPage("#showImg1").attr("src", "#");
        com.focusPage("#picture1").val("");
        com.focusPage("#identityPathF").attr("href", "javascript:void(0)");
    }

    com.uploadify("#pictureUpload1", "上传图片", api.common.uploadImg, 'btn btn-success blue col-md-12', '*.jpg;*.jpge;*.gif;*.png', {
        'uploadType': 0
    }, 1, function(data) {

        com.focusPage("#picture1").val(data.resUrl);
        com.focusPage("#identityPathF").attr("href", com.showImg(com.focusPage("#showImg1"), data.resUrl, 360, 260, ''));
    });

    function removePicture2() {

        com.focusPage("#showImg2").attr("src", "#");
        com.focusPage("#picture2").val("");
        com.focusPage("#identityPathB").attr("href", "javascript:void(0)");
    }

    com.uploadify("#pictureUpload2", "上传图片", api.common.uploadImg, 'btn btn-success blue col-md-12', '*.jpg;*.jpge;*.gif;*.png', {
        'uploadType': 0
    }, 1, function(data) {

        com.focusPage("#picture2").val(data.resUrl);
        com.focusPage("#identityPathB").attr("href", com.showImg(com.focusPage("#showImg2"), data.resUrl, 360, 260, ''));
    });

});

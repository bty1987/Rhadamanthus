jQuery(function($) {

    var constructionPace = {

        cpid: null,

        btns: {
            saveBtn: com.focusPage("#saveBtn").bindClick(saveData),
        },

        modals: {
            updatePaceModal: com.focusPage("#updatePaceModal"),
        },

        items: {

            name: com.focusPage("#name"),
            typeness: com.focusPage("#typeness"),
            type: com.focusPage("#type"),
            upperArea: com.focusPage("#upperArea"),
            lowerArea: com.focusPage("#lowerArea"),
            period: com.focusPage("#period"),
            designPeriod: com.focusPage("#designPeriod"),
        },

    };

    constructionPace.items.typeness.bindData(constant.decoration().decoration.typeness.datas, "key", "value").prop("-1", false);

    // 签单类型: 通用(-1)兜底 + decoration.type字典(0半包/1整装/2满减), 数据缺失时||兜底空组仅剩通用
    constructionPace.items.type.bindData([{ "key": -1, "value": "通用" }].concat(constant.decoration().decoration.type.datas || []), "key", "value");

    constructionPace.modals.updatePaceModal.on("hide.bs.modal", function() {

        com.cleanItems(constructionPace.items);
        com.clearValidator();
        com.closeTip();
    });

    var lineprops = (function() {

        return [{
            field: "name",
            name: "工程名称",
            prop: "name",
            clazz: "grey"
        }, {
            field: "typeness",
            name: "业务类型",
            prop: function(v) { return v.typeness == null || v.typeness == -1 ? "通用" : (constant.decoration().decoration.typeness.keys[v.typeness] || ("未知(" + v.typeness + ")")); },
            clazz: "red"
        }, {
            field: "type",
            name: "签单类型",
            prop: function(v) { return v.type == null || v.type == -1 ? "通用" : (constant.decoration().decoration.type.keys[v.type] || ("未知(" + v.type + ")")); },
            clazz: "red"
        }, {
            field: "upperArea",
            name: "上面积",
            prop: "upperArea",
            clazz: "blue"
        }, {
            field: "lowerArea",
            name: "下面积",
            prop: "lowerArea",
            clazz: "blue"
        }, {
            field: "period",
            name: "工期",
            prop: "period",
            clazz: "blue"
        }, {
            field: "designPeriod",
            name: "设计工期",
            prop: "designPeriod",
            clazz: "blue"
        }];
    })();

    var linebtns = (function() {

        return {
            edit: {
                name: "编辑",
                clazz: "btn-yellow",
                handle: function(v) {
                    constructionPace.cpid = v.cpid;
                    constructionPace.items.name.val(v.name);
                    constructionPace.items.typeness.val(v.typeness);
                    constructionPace.items.type.val(v.type);
                    constructionPace.items.upperArea.val(v.upperArea);
                    constructionPace.items.lowerArea.val(v.lowerArea);
                    constructionPace.items.period.val(v.period);
                    constructionPace.items.designPeriod.val(v.designPeriod);
                    constructionPace.modals.updatePaceModal.modal("show");
                }
            },
            node: {
                name: "节点",
                clazz: "btn-yellow",
                handle: function(v) {
                    params.data.constructionPace = v;
                    com.popup4page("#pacePopUp", "/views/data/constructionPaceNode.html", "工程节点工期 ");
                }
            }
        };
    })();

    var buttons = (function() {

        var $adda = $('<a></a>').addClass('btn btn-minier btn-yellow pull-left').attr('id', 'addConstructionPace').css("margin", "0px 3px");
        $('<i></i>').addClass('icon-plus bigger-110').appendTo($adda);
        $('<span></span>').text('添加').appendTo($adda);

        return [$adda];
    })();

    var searcher = new Searcher();

    searcher.set("paceCondList", "pacePagenation", "paceResultList", api.data.pageConstructionPace, null, ["data-constructionPace-name", "data-construction-typeness"], "constructionPacePostData", null, false, buttons);
    searcher.line(function(v) { return ' ' + v.name; }, lineprops, linebtns).render();

    com.focusPage('#addConstructionPace').click(function() {

        constructionPace.cpid = null;

        constructionPace.modals.updatePaceModal.modal("show");
    });

    function saveData() {

        if (com.validate('updatePaceModal')) {
            return false;
        }

        var url = api.data.addConstructionPace;

        var options = {
            'constructionPace.name': constructionPace.items.name.val(),
            "constructionPace.typeness": constructionPace.items.typeness.val(),
            "constructionPace.type": constructionPace.items.type.val(),
            "constructionPace.upperArea": constructionPace.items.upperArea.val(),
            "constructionPace.lowerArea": constructionPace.items.lowerArea.val(),
            "constructionPace.period": constructionPace.items.period.val(),
            "constructionPace.designPeriod": constructionPace.items.designPeriod.val(),
        };

        if (constructionPace.cpid) {
            url = api.data.updateConstructionPace;
            options["constructionPace.cpid"] = constructionPace.cpid;
        }

        com.post(url, options, function(res) {

            com.closePopup();
            com.showAlert(com.info, "操作成功");
            searcher.doSearch();

            constructionPace.modals.updatePaceModal.modal("hide");
        });
    }

});
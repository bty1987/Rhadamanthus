jQuery(function($) {

    var decorationBelongInfo = {

        orderId: params.decoration.orderId,

        // 归属记录, 按状态存放: 0有效 1失效
        belongs: {
            0: [],
            1: []
        },

        groups: [{
            type: 0,
            name: "设计归属"
        }, {
            type: 1,
            name: "业务归属"
        }],

        items: {
            belongInfos: com.focusPage("#belongInfos", "#decorationBelongInfo"),
            showLose: com.focusPage("#showLose", "#decorationBelongInfo")
        }
    };

    com.focusPage("#belongOrderId", "#decorationBelongInfo").text(decorationBelongInfo.orderId);

    decorationBelongInfo.items.showLose.on("change", render);

    $.each([0, 1], function(i, status) {

        com.post(api.decoration.queryDecorationBelong, {
            "decorationBelong.orderId": decorationBelongInfo.orderId,
            "decorationBelong.status": status
        }, function(res) {

            decorationBelongInfo.belongs[status] = res.decorationBelongs || [];

            render();
        });
    });

    render();

    function render() {

        var showLose = decorationBelongInfo.items.showLose.prop("checked");

        decorationBelongInfo.items.belongInfos.empty();

        $.each(decorationBelongInfo.groups, function(i, group) {

            var actives = filterByType(0, group.type);
            var loses = filterByType(1, group.type);

            $("<div></div>").addClass("belong-title").text(group.name).append($("<small></small>").addClass("grey").text("当前 " + actives.length + " 人，已失效 " + loses.length + " 人")).appendTo(decorationBelongInfo.items.belongInfos);

            var $table = $("<table></table>").addClass("table table-hover belong-table").appendTo($("<div></div>").addClass("belong-wrap").appendTo(decorationBelongInfo.items.belongInfos));
            var $tr = $("<tr></tr>").appendTo($("<thead></thead>").appendTo($table));
            var $tbody = $("<tbody></tbody>").appendTo($table);

            $.each([["人员", "17%"], ["部门", "15%"], ["分区", "14%"], ["分配比例", "10%"], ["默认", "8%"], ["状态", "9%"], ["操作人", "11%"], ["操作时间", "16%"]], function(j, v) {
                $("<th></th>").css("width", v[1]).toggleClass("align-right", j == 3).text(v[0]).appendTo($tr);
            });

            $.each(actives, function(j, v) {
                addRow($tbody, v, false);
            });

            if (showLose) {
                $.each(loses, function(j, v) {
                    addRow($tbody, v, true);
                });
            }

            if (!$tbody.children().length) {
                $("<td colspan='8'></td>").addClass("center grey").text("暂无归属信息").appendTo($("<tr></tr>").appendTo($tbody));
            }
        });
    }

    function filterByType(status, type) {

        return $.grep(decorationBelongInfo.belongs[status], function(v) {
            return v.type == type;
        });
    }

    function addRow($tbody, v, lose) {

        var belonger = v.belonger || {};
        var $tr = $("<tr></tr>").toggleClass("belong-lose", lose).appendTo($tbody);

        function addText(text, clazz) {
            return $("<td></td>").addClass(clazz).text(text === null || text === undefined || text === "" ? "-" : text).appendTo($tr);
        }

        addText(belonger.currentName).append($("<span></span>").addClass("blue belong-no").text(belonger.userId || ""));
        addText((v.department || {}).name);
        addText((v.region || {}).name);
        addText(v.rate, "blue align-right");
        addText(v.defaultFlag == 1 ? "是" : "否", "red");
        addText(lose ? "已失效" : "有效", "red");
        addText((v.operater || {}).currentName);
        addText((v.operateTime || "").substring(0, 16), "green");
    }
});

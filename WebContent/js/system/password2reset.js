
jQuery(function($) {

    var lineprops = (function() {

        return [{
            field: "userId",
            name: "编号",
            prop: "userId",
            clazz: "grey"
        }, {
            field: "loginId",
            name: "用户名",
            prop: "loginId",
            clazz: "grey"
        }, {
            field: "dept.name",
            name: "部门",
            prop: "dept.name",
            clazz: "grey"
        }, {
            field: "duty.name",
            name: "职位",
            prop: "duty.name",
            clazz: "grey"
        }, {
            field: "role.name",
            name: "角色",
            prop: "role.name",
            clazz: "grey"
        }, {
            field: "phone",
            name: "电话",
            prop: "phone",
            clazz: "grey"
        }];
    })();

    var linebtns = (function() {

        return {
            reset: {
                name: "重置密码",
                clazz: "btn-yellow",
                handle: function(v) {
                    resetPassword(v.userId, v.userName);
                }
            }
        };
    })();

    var buttons = (function() {

        var $adda = $('<a></a>').addClass('btn btn-minier btn-primary pull-left').attr('name', 'addAction').css("margin", "0px 3px");
        var $addi = $('<i></i>').addClass('icon-plus bigger-110').appendTo($adda);
        var $addspan = $('<span></span>').text('添加').appendTo($adda);

        return [$adda];
    })();

    var searcher = new Searcher();

    searcher.set("condList", "pagenation", "resultList", api.personel.pageUser, null, ["userId", "userName"], "resetPwdPostData", null, false, buttons);
    searcher.line("userName", lineprops, linebtns).render();

    function resetPassword(userId, userName){
        com.showConfirm("是否确定重置(" + userName + ")的密码", function(){
            // 密码加固§3.7: 临时密码只经本次响应交给操作管理员(不落库/不发消息), 用确认框常驻展示便于抄录转告
            com.post(api.personel.resetPassword, {
                'user.userId': userId
            }, function(res) {
                com.showConfirm("(" + userName + ")的临时密码: " + res.tempPassword + " , 24小时内有效, 首次登录须修改密码, 请转告本人.", function() {});
            });
        });
    }

});


/**
 * app/js/customer/customer-common.js —— customer（客服域）模块公共工具（43 个页面共用）
 *
 * 提供：
 *   - customerCommon.ENUM：客服域枚举（对齐生产库 communion.constant module='customer'，
 *     旧页面经 constant.customer() 同步加载，新页面经 app.dict 取自字典；字典没有的仍写在本文件）
 *   - customerCommon.SURVEY：客户问卷题型常量（module='customer' clazz='survey'，画像页用）
 *   - customerCommon.badge(map, key, colorFn)：状态徽章（'<\/span>' 转义写法）
 *   - customerCommon.buildFilters($form)：构造 filters[N].{field,data,op}
 *   - customerCommon.dateRange(elem)：laydate 范围选择（值 "YYYY-MM-DD-YYYY-MM-DD"）
 *   - customerCommon.getPageConfig(name)：读客服功能权限配置（旧 customerPage.getConfig，
 *     api.right.queryCustomerFunctionRight，同步请求）
 *   - customerCommon.userPicker / deptPicker：人员、部门选择弹窗（跨模块 api.personel）
 *   - customerCommon.ensureApiStubs()：跨模块 api stub 补齐
 *
 * 客服域状态机：
 *   customerOrigin.status：0初始→1初审→2提交→3确认→4审批→5绑定→6驳回
 *   customerSource.status：0初始→1失效→2审批→3确认→5转换
 *   customerChance.status：0初始→1失效→2已审→3确认→4完成
 *   customerAfterSales.status：0初始→1接收→2分派→3处理→4确认→5完结→6关闭→7取消→8挂起
 *   aepair/repair.status：0初始→1维修→2完工→3关闭；complaint.status：0初始→1处理→2完结→3关闭
 */
window.customerCommon = (function () {
    'use strict';

    // ==================== 枚举（值来自生产库 communion.constant, module='customer'，按 clazz+type 分组） ====================
    var ENUM = {
        // 维修工单 aepair（status 工单状态 / aepairStatus 客户评价 / oneState..fivState 各工序状态）
        aepairStatus: app.dict('customer.aepair.status'),
        aepairGrade: app.dict('customer.aepair.aepairStatus'),
        aepairNode: app.dict('customer.aepair.oneState'),
        // 维修款项 aepairPay
        aepairPayStatus: app.dict('customer.aepairPay.status'),
        aepairPayType: app.dict('customer.aepairPay.type'),
        // 投诉（complain/complaint 两套）
        complainGrade: app.dict('customer.complain.complainStatus'),
        complainStatus: app.dict('customer.complain.status'),
        complainType: app.dict('customer.complain.complainType'),
        complaintStatus: app.dict('customer.complaint.status'),
        complaintType: app.dict('customer.complaint.type'),
        // 积分 cppoint（type 积分类型 / cppointType 操作类型）
        cppointType: app.dict('customer.cppoint.type'),
        cppointOperateType: app.dict('customer.cppoint.cppointType'),
        // 客户 customer
        customerStatus: app.dict('customer.customer.status'),
        customerAuthStatus: app.dict('customer.customer.customerStatus'),
        customerType: app.dict('customer.customer.customerType'),
        customerGradeType: { 0: '普通客户' },
        // 售后 customerAfterSales
        afterSalesStatus: app.dict('customer.customerAfterSales.status'),
        // 商机 customerChance
        chanceStatus: app.dict('customer.customerChance.status'),
        chanceType: app.dict('customer.customerChance.type'),
        chanceIsRead: app.dict('customer.customerChance.isRead'),
        chanceIsFine: app.dict('customer.customerChance.isFine'),
        chanceIsCheck: app.dict('customer.customerChance.isCheck'),
        chanceConfig: app.dict('customer.customerChance.config'),
        // 公司规则 customerCompanyRule
        companyRuleType: app.dict('customer.customerCompanyRule.type'),
        // 部门规则 customerDeptRule
        deptRuleAtttype: app.dict('customer.customerDeptRule.atttype'),
        deptRuleFocus: app.dict('customer.customerDeptRule.focus'),
        deptRuleType: app.dict('customer.customerDeptRule.type'),
        // 客源 customerOrigine
        originStatus: app.dict('customer.customerOrigine.status'),
        // 保护期规则 customerProtectRule
        protectRuleStatus: app.dict('customer.customerProtectRule.status'),
        protectRuleType: app.dict('customer.customerProtectRule.type'),
        // 客户来源 customerSource
        sourceStatus: app.dict('customer.customerSource.status'),
        sourceCustomerType: app.dict('customer.customerSource.customerType'),
        sourceDemand: app.dict('customer.customerSource.demand'),
        sourceHouseAttr: app.dict('customer.customerSource.houseAttr'),
        // 人员规则 customerUserRule
        userRuleStatus: app.dict('customer.customerUserRule.status'),
        // 人员规则项 customerUserRuleItem
        userRuleItemStatus: app.dict('customer.customerUserRuleItem.status'),
        userRuleItemType: app.dict('customer.customerUserRuleItem.type'),
        userRuleItemPriority: { 0: '1', 1: '2', 2: '3', 3: '4', 4: '5', 5: '6', 6: '7', 7: '8', 8: '9' },
        userRuleItemIsDelete: app.dict('customer.customerUserRuleItem.isDelete'),
        userRuleItemIsSurplus: app.dict('customer.customerUserRuleItem.isSurplus'),
        // 客户群组 droup（dType 群平台 / droupType 业务类型 / droupTypes 消息类型）
        droupStatus: app.dict('customer.droup.status'),
        droupType: app.dict('customer.droup.type'),
        droupBizType: app.dict('customer.droup.droupType'),
        droupDType: app.dict('customer.droup.dType'),
        droupMsgType: app.dict('customer.droup.droupTypes'),
        // 反馈 feedback（status 来源 / feedbackStatus 处理状态）
        feedbackStatus: app.dict('customer.feedback.feedbackStatus'),
        feedbackSourceType: app.dict('customer.feedback.status'),
        // 反馈回访 feedbackBackVisit
        backVisitPleased: app.dict('customer.feedbackBackVisit.pleased'),
        backVisitResult: app.dict('customer.feedbackBackVisit.result'),
        backVisitResultFlag: { 0: '是', 1: '否' },
        backVisitPraiseType: app.dict('customer.feedbackBackVisit.praiseType'),
        backVisitPerforFlag: app.dict('customer.feedbackBackVisit.perforFlag'),
        backVisitOpenWords: app.dict('customer.feedbackBackVisit.openWords'),
        backVisitContactFlag: app.dict('customer.feedbackBackVisit.contactFlag'),
        backVisitContactSoonFlag: app.dict('customer.feedbackBackVisit.contactSoonFlag'),
        // 反馈投诉 feedbackComplaint
        complaintUrgency: app.dict('customer.feedbackComplaint.urgency'),
        complaintUpgrade: app.dict('customer.feedbackComplaint.upgrade'),
        complaintSource: app.dict('customer.feedbackComplaint.source'),
        complaintResults: app.dict('customer.feedbackComplaint.results'),
        complaintDeptType: app.dict('customer.feedbackComplaint.deptType'),
        // 反馈投诉问题分类 feedbackComplaintDept
        complaintProblemFirstLevel: app.dict('customer.feedbackComplaintDept.firstLevel'),
        complaintProblemType: app.dict('customer.feedbackComplaintDept.problemType'),
        complaintProblemSecondary: app.dict('customer.feedbackComplaintDept.secondary'),
        // 质保 feedbackGuarantee
        guaranteeSource: app.dict('customer.feedbackGuarantee.source'),
        guaranteeUpgradeSource: app.dict('customer.feedbackGuarantee.upgradeSource'),
        guaranteeCustomerType: app.dict('customer.feedbackGuarantee.cutomerType'),
        guaranteeDeptType: app.dict('customer.feedbackGuarantee.deptType'),
        guaranteeWorkType: app.dict('customer.feedbackGuarantee.workType'),
        guaranteeSvUserStatus: app.dict('customer.feedbackGuarantee.svUserStatus'),
        guaranteeRepairResult: app.dict('customer.feedbackGuarantee.repairResult'),
        guaranteePlumberType: app.dict('customer.feedbackGuarantee.plumberType'),
        guaranteeElectricianType: app.dict('customer.feedbackGuarantee.electricianType'),
        guaranteeTilerType: app.dict('customer.feedbackGuarantee.tilerType'),
        guaranteeCarpenterType: app.dict('customer.feedbackGuarantee.carpenterType'),
        guaranteePainterType: app.dict('customer.feedbackGuarantee.painterType'),
        // 返修 repair
        repairStatus: app.dict('customer.repair.status'),
        repairType: app.dict('customer.repair.type'),
        // 回访 revisit
        revisitStatus: app.dict('customer.revisit.status'),
        revisitType: app.dict('customer.revisit.type'),
        // 调研 survey
        surveyStatus: app.dict('customer.survey.status'),
        surveyType: app.dict('customer.survey.surveyType'),
        surveyOptionChecked: app.dict('customer.surveyOption.checked'),
        // 会员积分 vscoreRecord
        vscoreRecordType: app.dict('customer.vscoreRecord.type'),
        vscoreRecordStatus: app.dict('customer.vscoreRecord.status'),
        // 装修客户 vustomer（含 advance/shared）
        vustomerStatus: app.dict('customer.vustomer.status')
    };

    // ==================== 问卷题型（module='customer' clazz='survey'，画像/调研动态表单用） ====================
    var SURVEY = { TYPE_TEXT_INT: 0, TYPE_INPUT_INT: 1, TYPE_SINGLE_INT: 2, TYPE_MULTIPLE_INT: 3, TYPE_DATE_INT: 4 };

    /** 状态徽章颜色（按业务含义：0初始蓝/进行中青/完结绿/关闭灰） */
    function statusColor(key) {
        key = parseInt(key, 10);
        if (isNaN(key)) return 'layui-bg-gray';
        if (key === 0) return 'layui-bg-blue';
        if (key === 5 || key === 6 || key === 7) return 'layui-bg-gray';
        if (key === 4 || key === 2) return 'layui-bg-green';
        return 'layui-bg-cyan';
    }

    /**
     * 状态徽章。用法：customerCommon.badge(ENUM.originStatus, v.status)
     */
    function badge(map, key, colorFn) {
        var text = map[key] != null ? map[key] : (key != null && key !== '' ? key : '-');
        var cls = colorFn ? colorFn(key) : statusColor(key);
        return '<span class="layui-badge ' + cls + '">' + text + '<\/span>';
    }

    /**
     * 构造后端 filters[N].* 参数（与各页 bF() 等价，集中实现）。
     * 表单字段规则：name=filter.field，data-op=操作符（缺省 cn）。
     */
    function buildFilters($form) {
        var $ = layui.jquery;
        var params = {};
        var count = 0;
        $form.find('[name]').each(function () {
            var $el = $(this);
            var val = $.trim($el.val());
            if (val === '' || val == null) return;
            params['filters[' + count + '].field'] = $el.attr('name');
            params['filters[' + count + '].data'] = val;
            params['filters[' + count + '].op'] = $el.attr('data-op') || 'cn';
            count++;
        });
        return params;
    }

    /** laydate 范围选择器（值 "YYYY-MM-DD-YYYY-MM-DD"，配合 ge/le 拆分或 between） */
    function dateRange(elem) {
        layui.laydate.render({ elem: elem, range: '-', type: 'date', format: 'yyyy-MM-dd' });
    }

    /**
     * 读取跨页上下文（app.params handoff）。
     * 页面可能以三种形态打开：本窗口 / 弹窗 iframe（parent=开窗页）/ 主框架 tab iframe（parent=index）。
     * 依次尝试 本窗口 → parent → top，返回非空对象；都无返回 {}。
     * @param {String} key 如 'customer'、'urlLoadParams'
     */
    function ctx(key) {
        var tries = [window];
        if (window.parent && window.parent !== window) tries.push(window.parent);
        if (window.top && window.top !== window && window.top !== window.parent) tries.push(window.top);
        for (var i = 0; i < tries.length; i++) {
            try {
                var w = tries[i];
                if (w.app && w.app.params && w.app.params[key]) {
                    var v = w.app.params[key];
                    if (v) return v;
                }
            } catch (e) { /* 跨域保护 */ }
        }
        return {};
    }

    /**
     * 读客服功能权限配置（对齐旧 customerPage.getConfig，同步请求）。
     * 返回 { apiPage, pageBtn:[], condArr:[], propertyArr:[] }
     */
    function getPageConfig(page) {
        var cfg = { apiPage: null, pageBtn: [], condArr: [], propertyArr: [] };
        if (!page) return cfg;

        function packageConfig(o, props, value, subtype) {
            var prop = props.shift();
            if (props.length != 0) {
                if (!o[prop]) o[prop] = {};
                packageConfig(o[prop], props, value, subtype);
                return;
            }
            if (subtype == 0) {
                o[prop] = value;
            } else if (subtype == 1 && !o[prop]) {
                o[prop] = [value];
            } else if (subtype == 1 && o[prop]) {
                o[prop].push(value);
            }
        }

        function getApi(o, props) {
            var prop = props.shift();
            if (props.length == 0) return o[prop];
            if (o[prop]) return getApi(o[prop], props);
            return '';
        }

        var $ = layui.jquery;
        $.ajax({
            url: app.config.server + 'queryCustomerFunctionRight.do',
            type: 'POST',
            data: { 'customerFunctionRight.name': page, authentication: app.cookie.get('authentication') },
            async: false,
            dataType: 'json',
            success: function (res) {
                if (res.errorCode != 0) return;
                var rights = (res.customerFunctionRights || []).sort(function (a, b) {
                    return (a.customerFunction.sort || 0) - (b.customerFunction.sort || 0);
                });
                $.each(rights, function (i, v) {
                    var data = v.customerFunction;
                    if (data.type == 1) data.value = getApi({ api: window.api || {} }, (data.value || '').split('.'));
                    packageConfig(cfg, (data.key || '').split('.'), data.value, data.subtype);
                });
            }
        });
        return cfg;
    }

    /**
     * 人员选择弹窗（对齐旧 condition autofill：api.personel.queryUserByPinyin）。
     * @param {Function} cb 选中回调 cb({userId, currentName, dept:{deptId, deptName}})
     */
    function userPicker(cb) {
        var $ = layui.jquery;
        var layer = layui.layer;
        var html = '<div style="padding:15px;">'
            + '<div style="margin-bottom:10px;"><input id="ucPickerInput" placeholder="输入拼音/姓名/编号检索" class="layui-input" style="width:100%;"></div>'
            + '<div id="ucPickerList" style="max-height:300px;overflow:auto;"></div></div>';
        var idx = layer.open({
            type: 1, title: '选择人员', content: html, area: ['420px', 'auto'],
            success: function () {
                $('#ucPickerInput').on('input', function () {
                    var kw = $.trim($(this).val());
                    if (!kw) return;
                    app.post(api.personel.queryUserByPinyin, { pinyinName: kw, 'user.status': 0, 'user.department.type': 0 }, function (res) {
                        var list = res.userBases || [];
                        var $list = $('#ucPickerList').empty();
                        $.each(list, function (i, v) {
                            $('<div class="uc-picker-item" style="padding:6px 10px;cursor:pointer;border-bottom:1px solid #eee;">')
                                .html(v.currentName + '（' + (v.dept ? v.dept.deptName : '') + '）')
                                .data('user', v)
                                .appendTo($list);
                        });
                    });
                });
                $('#ucPickerList').on('click', '.uc-picker-item', function () {
                    var u = $(this).data('user');
                    layer.close(idx);
                    if (cb) cb(u);
                });
            }
        });
    }

    /**
     * 部门选择弹窗（api.communion.queryDepartment，客户端按名称过滤）。
     * @param {Function} cb 选中回调 cb({deptId, deptName, type})
     */
    function deptPicker(cb) {
        var $ = layui.jquery;
        var layer = layui.layer;
        var all = [];
        function render(kw) {
            var $list = $('#dcPickerList').empty();
            $.each(all, function (i, v) {
                if (kw && (v.name || '').indexOf(kw) === -1) return;
                $('<div class="dc-picker-item" style="padding:6px 10px;cursor:pointer;border-bottom:1px solid #eee;">')
                    .html(v.name || '')
                    .data('dept', v)
                    .appendTo($list);
            });
        }
        var html = '<div style="padding:15px;">'
            + '<div style="margin-bottom:10px;"><input id="dcPickerInput" placeholder="输入部门名称过滤" class="layui-input" style="width:100%;"></div>'
            + '<div id="dcPickerList" style="max-height:300px;overflow:auto;"></div></div>';
        var idx = layer.open({
            type: 1, title: '选择部门', content: html, area: ['420px', 'auto'],
            success: function () {
                app.post(api.communion.queryDepartment, { 'dept.type': 0 }, function (res) {
                    all = res.departments || [];
                    render('');
                });
                $('#dcPickerInput').on('input', function () {
                    render($.trim($(this).val()));
                });
                $('#dcPickerList').on('click', '.dc-picker-item', function () {
                    var d = $(this).data('dept');
                    layer.close(idx);
                    if (cb) cb(d);
                });
            }
        });
    }

    /**
     * 拼接楼号（对齐旧 houseUtils.creatHouseNumber）。
     * @param {Array} arr [built, builtrule, unit, unitrule, floor, floorrule, door, doorrule]
     * 规则：值为 0 的数据段与其后一段分隔符跳过，其余顺序拼接；
     * 分隔符段的占位项（"选择"，key 为 0/1）不拼接也不吞下一个数据段。
     */
    function buildHouseNumber(arr) {
        var str = '';
        var erri;
        for (var i = 0; i < arr.length; i++) {
            var val = arr[i];
            if (i % 2 === 1 && (val === '0' || val === '1')) continue; // 分隔符占位项
            if (val != 0 || val === '') {
                if (i != erri + 1) str = str + val;
            } else {
                erri = i;
            }
        }
        return str;
    }

    // ==================== 跨模块 api stub 补齐 ====================
    // ★ 必须在 app.ready 回调内（bootstrap 加载完 api 定义后）调用 ensureApiStubs()。
    //   浅合并且只补缺（_extend 只填 null/undefined），幂等可重复调用。
    function _extend(target, src) {
        for (var k in src) { if (src.hasOwnProperty(k) && target[k] == null) target[k] = src[k]; }
        return target;
    }
    function ensureApiStubs() {
        window.api = window.api || {};
        // api.right（客服功能权限，customerFunction.html / getPageConfig 用）
        api.right = api.right || {};
        _extend(api.right, {
            queryCustomerFunctionRight: { url: 'queryCustomerFunctionRight.do' },
            updateCustomerFunctionRight: { url: 'updateCustomerFunctionRight.do' },
            syncCustomerFunctionRight: { url: 'syncCustomerFunctionRight.do' }
        });
    }

    return {
        ENUM: ENUM,
        SURVEY: SURVEY,
        badge: badge,
        statusColor: statusColor,
        buildFilters: buildFilters,
        dateRange: dateRange,
        ctx: ctx,
        buildHouseNumber: buildHouseNumber,
        getPageConfig: getPageConfig,
        userPicker: userPicker,
        deptPicker: deptPicker,
        ensureApiStubs: ensureApiStubs
    };
})();

/**
 * app/js/construction/construction-common.js —— construction 模块公共工具（34 个页面共用）
 *
 * 提供：
 *   - constructionCommon.ENUM：施工域枚举（对齐生产库 communion.constant module='construction'，
 *     旧页面经 constant.construction() 同步加载，新页面经 app.dict 取自字典；字典没有的仍写在本文件）
 *   - constructionCommon.SURVEY：客户问卷题型常量（画像页用，module='customer' clazz='survey'）
 *   - constructionCommon.badge(map, key, colorFn)：状态徽章（'<\/span>' 转义写法）
 *   - constructionCommon.buildFilters($form)：构造 filters[N].{field,data,op}
 *   - constructionCommon.dateRange(elem)：laydate 范围选择（值 "YYYY-MM-DD-YYYY-MM-DD"）
 *   - constructionCommon.getPageConfig(name)：读施工功能权限配置（旧 constructionPage.getConfig，
 *     api.right.queryConstructionFunctionRightByName，同步请求）
 *   - constructionCommon.projectStatusName(cnid)：工程状态名（0初始/1开工/2完工 + 动态节点）
 *   - constructionCommon.stateBadge：进度状态机徽章（status/workStatus/checkout）
 *   - constructionCommon.ensureApiStubs()：跨模块 api stub 补齐
 *
 * 施工域状态机（site-workflow）：
 *   constructionSchedule.status：0初始→1开工→3工费(未完工已开放工费)→2完工（显示名随节点动态映射）
 *   workStatus：0初始→1进场→2离场；checkout：0验证→1通过
 *   drawLine.status：0排队→1申请放线→2成功放线/3失败放线
 */
window.constructionCommon = (function () {
    'use strict';

    // ==================== 枚举（值来自生产库 communion.constant, module='construction'） ====================
    var ENUM = {
        // 工程单结算状态 construction.balance
        balance: app.dict('construction.construction.balance'),
        // 辅料控制 construction.isAccessory
        isAccessory: app.dict('construction.construction.isAccessory'),
        // 分配状态 construction.isIssue / constructionInfo.isIssue
        isIssue: app.dict('construction.construction.isIssue'),
        // 施工状态 construction.process
        process: app.dict('construction.construction.process'),
        // 终止状态 construction.terminalStatus
        terminalStatus: app.dict('construction.construction.terminalStatus'),
        // 验证标识 accessory.isCheckup / constructionAccessory.isCheckup
        isCheckup: app.dict('construction.constructionAccessory.isCheckup'),
        // 施工日志 constructionDiary.atttype / isUpload
        diaryAtttype: app.dict('construction.constructionDiary.atttype'),
        diaryIsUpload: { 0: '否', 1: '是' },
        // 工程信息 constructionInfo.handoverStatus / isCeremony / isCheck / isHovel / isKey / isIssue
        handoverStatus: app.dict('construction.constructionInfo.handoverStatus'),
        isCeremony: { 0: '有', 1: '无' },
        isCheck: app.dict('construction.constructionInfo.isCheck'),
        isHovel: app.dict('construction.constructionInfo.isHovel'),
        isKey: app.dict('construction.constructionInfo.isKey'),
        // 施工进度 constructionSchedule.status / planStatus / additemStatus
        scheduleStatus: app.dict('construction.constructionSchedule.status'),
        planStatus: app.dict('construction.constructionSchedule.planStatus'),
        additemStatus: app.dict('construction.constructionSchedule.additemStatus'),
        // 主材计划 materialPlan.type / action / anchor / status / autoStatus
        materialPlanType: app.dict('construction.materialPlan.type'),
        materialPlanAction: app.dict('construction.materialPlan.action'),
        materialPlanAnchor: app.dict('construction.materialPlan.anchor'),
        materialPlanStatus: app.dict('construction.materialPlan.status'),
        materialPlanAutoStatus: app.dict('construction.materialPlan.autoStatus'),
        // 进离场状态（constructionSchedule.workStatus）
        workStatus: { 0: '初始', 1: '进场', 2: '离场' },
        // 款项验证（constructionSchedule.checkout）
        checkout: app.dict('construction.constructionAccessory.isCheckup'),
        // 投诉 customerServiceComplaint.levelDict / status / typeDict
        complaintLevel: app.dict('construction.customerServiceComplaint.levelDict'),
        complaintStatus: app.dict('construction.customerServiceComplaint.status'),
        complaintType: app.dict('construction.customerServiceComplaint.typeDict'),
        // 回访 customerServiceBackVisit.backVisitTypeData
        backVisitType: app.dict('construction.customerServiceBackVisit.backVisitTypeData'),
        // 放线 drawLine.status
        drawLineStatus: app.dict('construction.drawLine.status'),
        // 画像类型 constructionProfile.type / drawlineProfile.type
        profileType: app.dict('construction.constructionProfile.type'),
        // 质检 qualiter.status
        qualiterStatus: { 0: '初始' },
        // 装修单侧常用枚举（展示用，同 decorationCommon）
        decorationStatus: app.dict('decoration.decoration.status'),
        typeness: app.dict('decoration.decoration.typeness'),
        designStatus: app.dict('decoration.decoration.designStatus'),
        houseType: { '期房': '期房', '现房': '现房' }
    };

    // ==================== 问卷题型（module='customer' clazz='survey'，画像动态表单用） ====================
    var SURVEY = { TYPE_TEXT_INT: 0, TYPE_INPUT_INT: 1, TYPE_SINGLE_INT: 2, TYPE_MULTIPLE_INT: 3, TYPE_DATE_INT: 4 };

    // 状态徽章颜色（按业务含义）
    function statusColor(key) {
        key = parseInt(key, 10);
        if (key === 0) return 'layui-bg-blue';
        if (key === 3 || key === 5 || key === 6) return 'layui-bg-gray';
        if (key === 1 || key === 2) return 'layui-bg-green';
        return 'layui-bg-cyan';
    }

    /**
     * 状态徽章。用法：constructionCommon.badge(ENUM.scheduleStatus, v.status)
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

    /** laydate 范围选择器（值 "YYYY-MM-DD-YYYY-MM-DD"，配合 data-op="between"） */
    function dateRange(elem) {
        layui.laydate.render({ elem: elem, range: '-', type: 'date', format: 'yyyy-MM-dd' });
    }

    /**
     * 读施工功能权限配置（对齐旧 constructionPage.getConfig，同步请求）。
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
            url: app.config.server + 'queryConstructionFunctionRightByName.do',
            type: 'POST',
            data: { 'constructionFunctionRight.name': page, authentication: app.cookie.get('authentication') },
            async: false,
            dataType: 'json',
            success: function (res) {
                if (res.errorCode != 0) return;
                var rights = (res.constructionFunctionRights || []).sort(function (a, b) {
                    return (a.constructionFunction.sort || 0) - (b.constructionFunction.sort || 0);
                });
                $.each(rights, function (i, v) {
                    var data = v.constructionFunction;
                    if (data.type == 1) data.value = getApi({ api: window.api || {} }, (data.value || '').split('.'));
                    packageConfig(cfg, (data.key || '').split('.'), data.value, data.subtype);
                });
            }
        });
        return cfg;
    }

    /**
     * 工程状态名：0初始/1开工/2完工 为固定值，其余为动态施工节点（cnid→名称）。
     * @param {Object} nodeMap cnid→name 映射（页面加载时由 queryConstructionNode 构建）
     */
    function projectStatusName(nodeMap, cnid) {
        var key = parseInt(cnid, 10);
        if (key === 0) return '初始';
        if (key === 1) return '开工';
        if (key === 2) return '完工';
        return (nodeMap && nodeMap[cnid]) != null ? nodeMap[cnid] : '';
    }

    /** 进度状态机徽章（status/workStatus/checkout 共用，按 labels 长度定上界；第4态=工费） */
    function stateBadge(status, labels) {
        var idx = parseInt(status, 10);
        if (idx < 0 || idx >= labels.length || isNaN(idx)) return '<span class="layui-badge layui-bg-gray">-<\/span>';
        var cls = ['layui-bg-blue', 'layui-bg-cyan', 'layui-bg-green', 'layui-bg-orange'][idx];
        return '<span class="layui-badge ' + cls + '">' + labels[idx] + '<\/span>';
    }

    /** 加载施工节点映射（cnid→name），返回映射对象（同步） */
    function loadNodeMap() {
        var $ = layui.jquery;
        var nodeMap = {};
        $.ajax({
            url: app.config.server + 'queryConstructionNode.do',
            type: 'POST',
            data: { authentication: app.cookie.get('authentication') },
            async: false,
            dataType: 'json',
            success: function (res) {
                if (res.errorCode != 0) return;
                $.each(res.constructionNodes || [], function (i, v) { nodeMap[v.cnid] = v.name; });
            }
        });
        return nodeMap;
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
        // api.right（施工功能权限，constructionFunction.html / getPageConfig 用）
        api.right = api.right || {};
        _extend(api.right, {
            queryConstructionFunctionRightByName: { url: 'queryConstructionFunctionRightByName.do' },
            updateConstructionFunctionRight: { url: 'updateConstructionFunctionRight.do' },
            syncConstructionFunctionRight: { url: 'syncConstructionFunctionRight.do' }
        });
        // api.common（图片上传/显示，走 media 服务）
        api.common = api.common || {};
        _extend(api.common, {
            uploadImg: { url: 'uploadImg.do', server: 'media' },
            uploadOther: { url: 'uploadOther.do', server: 'media' },
            showImg: { url: 'showImg.do', server: 'media' }
        });
        // api.quotation（报价模块 api 未迁时 normtion/supervision 打印需要）
        if (!window.api.quotation) api.quotation = {};
        _extend(api.quotation, {
            queryQuotationForDefaultByOrderId: { url: 'queryQuotationForDefaultByOrderId.do', type: 'query', tranargs: [{ result: 'quotation', args: ['totalPrice', 'decrease', 'trafficPrice', 'managePrice', 'taxPrice', 'basePrice', 'discount'] }] },
            amountQuotationNormood: { url: 'amountQuotationNormood.do' },
            amountExtensionNormood: { url: 'amountExtensionNormood.do' },
            amountAddReduceNormood: { url: 'amountAddReduceNormood.do' },
            queryQuotationNormoodItem: { url: 'queryQuotationNormoodItem.do' },
            amountQuotationNormrice: { url: 'amountQuotationNormrice.do' },
            amountExtensionNormrice: { url: 'amountExtensionNormrice.do' },
            amountAddReduceNormrice: { url: 'amountAddReduceNormrice.do' }
        });
        // api.inventory（库存模块 api 未迁时 normtion 需要）
        if (!window.api.inventory) api.inventory = {};
        _extend(api.inventory, {
            queryAccessoriesByOrderId: { url: 'queryAccessoriesByOrderId.do' },
            queryAccessoriesItemByOrderId: { url: 'queryAccessoriesItemByOrderId.do' }
        });
    }

    return {
        ENUM: ENUM,
        SURVEY: SURVEY,
        badge: badge,
        buildFilters: buildFilters,
        dateRange: dateRange,
        getPageConfig: getPageConfig,
        projectStatusName: projectStatusName,
        stateBadge: stateBadge,
        loadNodeMap: loadNodeMap,
        ensureApiStubs: ensureApiStubs
    };
})();

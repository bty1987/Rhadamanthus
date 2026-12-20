/** app/js/quotation/quotationAssignUserRuleItem.js —— 规则明细
 *  列表：queryQuotationAssignUserRuleItem（qaurid）；
 *  新增 addQuotationAssignUserRuleItem / 编辑 updateQuotationAssignUserRuleItem（公司/部门/装修类型）；删除 deleteQuotationAssignUserRuleItem。
 *  上下文：app.params.quotation.assignUserRule。 */
app.ready(function () {
layui.use(['table', 'form', 'layer', 'jquery'], function () {
    var table = layui.table, form = layui.form, layer = layui.layer, $ = layui.jquery;
    quotationCommon.ensureApiStubs();
    var qc = quotationCommon;
    var E = quotationCommon.ENUM;
    var qctx = qc.ctx('quotation') || {};
    var rule = qctx.assignUserRule || {};
    var qaurid = rule.qaurid;

    $('#ruleLabel').text('规则明细 - ' + (rule.user ? rule.user.currentName : qaurid || '-'));

    var DEPT_TYPE_DESIGN_INT = 2;   // 设计部
    var curItem = null;

    app.post(api.system.queryCompany, {}, function (res) {
        app.bindData($('#companySel'), res.companys || [], 'cid', 'name', false);
        form.render('select');
    }, null, false);

    // 部门随公司联动（DepartmentAction 参数为 company + dept.type.dtid）
    function loadDepartment(cid, did) {
        $('#departmentSel').empty().append('<option value="">所有部门</option>');
        if (!cid) { form.render('select'); return; }
        app.post(api.communion.queryDepartment, { 'company': cid, 'dept.type.dtid': DEPT_TYPE_DESIGN_INT }, function (res) {
            $.each(res.deptList || [], function (i, d) { $('#departmentSel').append($('<option>').val(d.did).text(d.name)); });
            if (did) $('#departmentSel').val(did);
            form.render('select');
        }, null, false);
    }
    form.on('select(companySel)', function (data) { loadDepartment(data.value); });

    table.render({ elem: '#resultTable', data: [], page: false, limit: 1000, even: true,
        cols: [[ { type: 'numbers', title: '#', width: 50 },
            { field: 'company', title: '公司', width: 150, templet: function (d) { return d.company ? d.company.name : ''; } },
            { field: 'department', title: '部门', width: 150, templet: function (d) { return d.department && d.department.did ? d.department.name : '所有部门'; } },
            { field: 'supportedType', title: '装修类型', width: 100, templet: function (d) { return E.assignSupportedType[d.supportedType] != null ? E.assignSupportedType[d.supportedType] : (d.supportedType != null ? d.supportedType : ''); } },
            { title: '操作', width: 130, toolbar: '#rowToolbar' } ]] });

    function query() {
        if (!qaurid) return;
        app.post(api.quotation.queryQuotationAssignUserRuleItem, { 'quotationAssignUserRuleItem.qaurid': qaurid }, function (res) {
            table.reload('resultTable', { data: res.quotationAssignUserRuleItems || [] });
        });
    }
    query();

    function openEdit(v) {
        curItem = v || null;
        $('#editBox form')[0].reset();
        $('#companySel').val(v && v.company ? v.company.cid : '');
        $('#supportedType').val(v && v.supportedType != null ? v.supportedType : -1);
        loadDepartment($('#companySel').val(), v && v.department ? v.department.did : null);
        layer.open({ type: 1, title: curItem ? '编辑明细' : '新增明细', content: $('#editBox'), area: ['480px', 'auto'],
            btn: ['保存', '取消'], yes: function (idx) {
                if (!$('#companySel').val()) { app.showAlert(app.warning, '请选择公司'); return; }
                var options = {
                    'quotationAssignUserRuleItem.company.cid': $('#companySel').val(),
                    'quotationAssignUserRuleItem.supportedType': $('#supportedType').val()
                };
                if ($('#departmentSel').val()) options['quotationAssignUserRuleItem.department.did'] = $('#departmentSel').val();
                if (curItem) {
                    options['quotationAssignUserRuleItem.qauriid'] = curItem.qauriid;
                    app.post(api.quotation.updateQuotationAssignUserRuleItem, options, function () {
                        app.showAlert(app.success, '更新成功'); layer.close(idx); query();
                    });
                } else {
                    options['quotationAssignUserRuleItem.userRule.qaurid'] = qaurid;
                    app.post(api.quotation.addQuotationAssignUserRuleItem, options, function () {
                        app.showAlert(app.success, '新增成功'); layer.close(idx); query();
                    });
                }
            } });
    }

    table.on('tool(resultTable)', function (obj) {
        if (obj.event === 'edit') openEdit(obj.data);
        else if (obj.event === 'del') {
            app.showConfirm('确定删除该明细?', function () {
                app.post(api.quotation.deleteQuotationAssignUserRuleItem, { 'quotationAssignUserRuleItem.qauriid': obj.data.qauriid }, function () {
                    app.showAlert(app.info, '删除成功'); query();
                });
            });
        }
    });

    $('#btnAdd').on('click', function () { openEdit(null); });
    $('#btnBack').on('click', function () { app.closePopup(); });
});
}); // end app.ready

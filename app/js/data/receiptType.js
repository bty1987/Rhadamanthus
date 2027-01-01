/** app/js/data/receiptType.js —— 收款类型（CRUD + 状态）*/
app.ready(function () {
layui.use(['table', 'laypage', 'form', 'layer', 'jquery'], function () {
    var table = layui.table, laypage = layui.laypage, form = layui.form, layer = layui.layer, $ = layui.jquery;
    var state = { page: 1, rows: 10, total: 0, editIndex: null, editId: null };
    var F = ['rtId','name','type','fund','atttype','grade','kino','kiname','kibalance','bankno','assistant','value'];
    var STATUS_DISABLE = 0, STATUS_ENABLE = 1; // 收款类型与通用状态相反: 0 失效, 1 有效
    function stB(d) { var c = d.status == 1 ? 'layui-bg-green' : 'layui-bg-gray'; return '<span class="layui-badge ' + c + '">' + (app.dict('data.receiptType.status')[d.status] || '---') + '<\/span>'; }
    initTable(); query(1);
    function initTable() {
        table.render({ elem: '#resultTable', data: [], page: false, limit: 1000, even: true,
            cols: [[ { type: 'numbers', title: '#', width: 60 }, { field: 'no', title: '键值', width: 90 }, { field: 'name', title: '名称', minWidth: 160 }, { field: 'type', title: '类型', width: 80 }, { field: 'fund', title: '资金类型', width: 100 }, { field: 'atttype', title: '业务类型', width: 90 }, { field: 'kino', title: '金蝶编号', width: 100 }, { field: 'status', title: '状态', width: 80, templet: stB }, { title: '操作', width: 220, toolbar: '#rowToolbar' } ]] });
        table.on('tool(resultTable)', function (obj) { if (obj.event === 'edit') openEdit(obj.data); else if (obj.event === 'enable') updSt(obj.data.rtId, STATUS_ENABLE); else if (obj.event === 'disable') updSt(obj.data.rtId, STATUS_DISABLE); });
    }
    function bF() { var p = {}, c = 0; $('#searchForm [name]').each(function () { var v = $.trim($(this).val()); if (!v) return; p['filters[' + c + '].field'] = $(this).attr('name'); p['filters[' + c + '].data'] = v; p['filters[' + c + '].op'] = $(this).attr('data-op') || 'cn'; c++; }); return p; }
    function query(pg) { state.page = pg || 1; app.post(api.data.pageReceiptType, $.extend({}, bF(), { 'paging.page': state.page, 'paging.rows': state.rows }), function (res) { var p = res.paging || {}; table.reload('resultTable', { data: p.data || [] }); state.total = p.totalRecords || 0; rpg(); }); }
    function rpg() { laypage.render({ elem: 'pagenation', count: state.total, curr: state.page, limit: state.rows, limits: [10, 30], layout: ['count', 'prev', 'page', 'next', 'limit', 'skip'], jump: function (o, f) { state.rows = o.limit; if (!f) query(o.curr); } }); }
    function openEdit(d) { app.clearValidator(); $('#editForm')[0].reset(); state.editId = null; if (d) { state.editId = d.rtId; F.forEach(function (k) { $('#editForm [name="' + k + '"]').val(d[k] != null ? d[k] : ''); }); } state.editIndex = layer.open({ type: 1, title: d ? '编辑收款类型' : '添加收款类型', content: $('#editBox'), area: ['560px', 'auto'] }); }
    function doSave() { if (app.validate('editForm')) return; var o = {}; F.forEach(function (k) { o['receiptType.' + k] = $('#editForm [name="' + k + '"]').val(); }); var ad; if (state.editId) { o['receiptType.rtId'] = state.editId; ad = api.data.updateReceiptType; } else { delete o['receiptType.rtId']; ad = api.data.addReceiptType; } app.post(ad, o, function () { app.showAlert(app.success, '保存成功'); layer.close(state.editIndex); state.editIndex = null; query(state.page); }); }
    function updSt(id, s) { app.post(api.data.updateReceiptTypeForStatus, { 'receiptType.rtId': id, 'receiptType.status': s }, function () { app.showAlert(app.success, s == STATUS_ENABLE ? '已启用' : '已禁用'); query(state.page); }); }
    $('#btnSearch').on('click', function () { query(1); });
    $('#btnReset').on('click', function () { $('#searchForm')[0].reset(); query(1); });
    $('#btnAdd').on('click', function () { openEdit(null); });
    $('#btnSave').on('click', doSave);
    $('#btnCancel').on('click', function () { layer.close(state.editIndex); state.editIndex = null; });
});
}); // end app.ready

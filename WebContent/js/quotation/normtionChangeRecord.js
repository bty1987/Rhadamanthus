jQuery(function($) {

    // 变更记录查询条件: 定额单入口传参 qid, 只读时间线
    var query = params.quotation.normChangeRecord || {};

    var typeText = constant.quotation().normChangeRecord.type.keys;

    var changeTypeText = constant.quotation().normChangeRecord.changeType.keys;

    var searcher = new Searcher();

    searcher.base("normChangeRecordCondList", "normChangeRecordPagenation", "normChangeRecordResultList", api.quotation.pageNormChangeRecord);

    var _param = {};

    if (query.qid) _param["normChangeRecord.qid"] = query.qid;

    searcher.param(_param);

    var lineprops = [{
        "field": "operateTime",
        "name": "时间",
        prop: "operateTime",
        width: 200,
        style: "color: green;"
    }, {
        "field": "type",
        "name": "类型",
        prop: "type",
        dataset: typeText
    }, {
        "field": "changeType",
        "name": "动作",
        prop: "changeType",
        dataset: changeTypeText
    }, {
        "field": "refNo",
        "name": "标识",
        prop: "refNo",
        width: 200
    }, {
        "field": "beforeValue",
        "name": "变更前",
        prop: "beforeValue",
        width: 300
    }, {
        "field": "afterValue",
        "name": "变更后",
        prop: "afterValue",
        width: 300
    }, {
        "field": "operater",
        "name": "操作人",
        prop: "operater"
    }];

    searcher.table(lineprops, {})

    searcher.render();

});

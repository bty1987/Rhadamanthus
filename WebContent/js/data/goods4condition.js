$(function() {

    var searcher = new Searcher();

    searcher.base("cond4condList", "cond4pagenation", "cond4resultList", api.data.pageGoodsForAdvance);

    // 固定只显启用商品(status=0服务端过滤), 状态查询条件不再提供
    searcher.param({
        "goods.status": 0
    });

    searcher.condition(['data-goods-no', 'data-goods-name', 'data-goods-name-one', 'data-goods-category', 'data-goods-brand-name']);

    var lineprops = [{
        field: "no",
        name: "编号",
        prop: "no",
        clazz: "blue"
    }, {
        field: "alias",
        name: "别名",
        prop: "alias",
        clazz: "grey"
    }, {
        field: "category",
        name: "品类",
        prop: "category",
        clazz: "grey"
    }, {
        field: "brand",
        name: "品牌",
        prop: "brand",
        clazz: "grey"
    }, {
        field: "measurementUnit",
        name: "单位",
        prop: "measurementUnit",
        clazz: "grey"
    }, {
        field: "selling",
        name: "售价",
        prop: "selling",
        clazz: "blue"
    }, {
        field: "format",
        name: "规格",
        prop: "format",
        clazz: "grey"
    }, {
        field: "model",
        name: "型号",
        prop: "model",
        clazz: "grey"
    }, ];

    var linebtns = [{
        name: "选择",
        clazz: "btn-warning",
        handle: function(v) {

            params.data.goods = v;

            com.closePopup();

            return false;
        }
    }];

    searcher.line("name", lineprops, linebtns);

    searcher.render();
});

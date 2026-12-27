/**
 * 财务收款报表（echarts 版）。
 *
 * ② 趋势折线：收款 / 退款 / 净收款 三条线（按月）
 * ② 饼图：款项结构（预付款/装修款/主材款/其他）
 */
$(function() {

    // echarts 按需加载
    window.echarts || com.loadLib("echarts");

    var paymentReport = {
        options: {}
    };

    $('input[name=date-range-picker]').daterangepicker(com.dateramgepickerdefault).prev().on(ace.click_event, function() {
        $(this).next().focus();
    });
    com.focusPage("#dateRangeSearch").attr("readonly", "readonly");

    com.focusPage("#fl_btn_searchDiv").on("click", function() {

        var dateRange = com.focusPage("#dateRangeSearch").val();

        var options = {};
        options["company"] = params.company.cid;

        if (dateRange != "") {
            var startTime = dateRange.split("-")[0].replace(/\//g, "-");
            var endTime = dateRange.split("-")[1].replace(/\//g, "-");

            options["filters[0].field"] = "startTime";
            options["filters[0].data"] = startTime;
            options["filters[0].op"] = "eq";
            options["filters[1].field"] = "endTime";
            options["filters[1].data"] = endTime;
            options["filters[1].op"] = "eq";
        }

        paymentReport.options = options;
        renderAll();
    });

    com.focusPage("#fl_btn_searchDiv").trigger("click");

    com.focusPage("#fl_btn_refresh").on("click", function() {
        com.post(api.report.refreshPaymentMetric, {}, function() {
            com.showAlert(com.info, "数据刷新成功");
            renderAll();
        });
    });

    // 导出Excel：收退款月度宽表
    com.focusPage("#fl_btn_export").on("click", function() {

        if (!paymentReport.collectTrend || paymentReport.collectTrend.length == 0) {
            com.showAlert(com.warning, "请先查询数据");
            return false;
        }

        var list = [];
        $.each(paymentReport.collectTrend, function(i, v) {
            list.push({
                date: v.date,
                collect: v.amount / 100,
                refund: paymentReport.refundTrend[i] ? paymentReport.refundTrend[i].amount / 100 : 0,
                net: paymentReport.netTrend[i] ? paymentReport.netTrend[i].amount / 100 : 0
            });
        });

        $.exceler({
            column: [["月份", "date"], ["收款(元)", "collect"], ["退款(元)", "refund"], ["净收款(元)", "net"]],
            list: list
        });
    });

    function renderAll() {

        var options = paymentReport.options;

        com.post(api.report.queryPaymentTrend, options, function(res) {
            paymentReport.collectTrend = res.collectTrend;
            paymentReport.refundTrend = res.refundTrend;
            paymentReport.netTrend = res.netTrend;
            renderTrend(res.collectTrend, res.refundTrend, res.netTrend);
        });

        com.post(api.report.queryPaymentTypeDist, options, function(res) {
            renderPie(res.paymentTypeDist);
        });
    }

    // 趋势折线（三线：收款/退款/净收款）
    function renderTrend(collectTrend, refundTrend, netTrend) {

        var dates = [];
        var collectData = [];
        var refundData = [];
        var netData = [];

        $.each(collectTrend, function(i, v) {
            dates.push(v.date);
            collectData.push(v.amount / 100);
        });

        $.each(refundTrend, function(i, v) {
            refundData.push(v.amount / 100);
        });

        $.each(netTrend, function(i, v) {
            netData.push(v.amount / 100);
        });

        var chart = echarts.init(com.focusPage('#trendChart')[0]);
        chart.setOption({
            title: { text: '收退款月度趋势', left: 'center' },
            tooltip: { trigger: 'axis', valueFormatter: function(v) { return v + ' 元'; } },
            legend: { data: ['收款', '退款', '净收款'], top: 30 },
            xAxis: { type: 'category', data: dates },
            yAxis: { type: 'value', name: '金额(元)' },
            series: [
                { name: '收款', type: 'line', data: collectData, smooth: true },
                { name: '退款', type: 'line', data: refundData, smooth: true },
                { name: '净收款', type: 'line', data: netData, smooth: true }
            ]
        });
    }

    // 款项结构饼图
    function renderPie(paymentTypeDist) {

        var data = [];
        $.each(paymentTypeDist, function(i, v) {
            data.push({ name: v.name, value: v.value / 100 });
        });

        var chart = echarts.init(com.focusPage('#typePie')[0]);
        chart.setOption({
            title: { text: '收款款项结构', left: 'center' },
            tooltip: { trigger: 'item', formatter: '{b}: {c} 元 ({d}%)' },
            legend: { orient: 'vertical', left: 'left', top: 'middle' },
            series: [{
                type: 'pie',
                radius: '60%',
                center: ['55%', '55%'],
                label: { formatter: '{b}: {d}%' },
                data: data
            }]
        });
    }

});

var api = {
    index: {},
    ds: {}
};

var Api = function(){

    // 源文件清单(顺序即加载顺序), 合并脚本 scripts/build_js_bundle.py 同样取自这里
    var files = [
        'approval.js',
        'balance.js',
        'common.js',
        'construction.js',
        'data.js',
        'decoration.js',
        'dingding.js',
        'information.js',
        'inventory.js',
        'log.js',
        'material.js',
        'payment.js',
        'personel.js',
        'quotation.js',
        'report.js',
        'right.js',
        'salary.js',
        'system.js',
        'production.js',
        'ds.js',
        'building.js',
        'communion.js',
        'customer.js',
        'store.js',
        'market.js',
        'sales.js'
    ];

    var fillApi = function(url) {
        if (parent.window.isPC && parent.window.isEncryption) {
            url = url.substring(0, url.lastIndexOf('.')) + '.bin';
            require('nw.gui').Window.get().evalNWBin(null, url);
        } else {
            $.ajax({
                url: url,
                cache: false,
                type: 'get',
                dataType: 'script',
                async: false
            });
        }
    };

    // 加载合并文件, 返回是否成功; 地址带 ?debug=1 时跳过, 便于定位到源文件
    var fillBundle = function(url) {

        if ((parent.window.isPC && parent.window.isEncryption) || /[?&]debug=1(&|$)/.test(window.location.search))
            return false;

        var loaded = false;

        $.ajax({
            url: url,
            cache: false,
            type: 'get',
            dataType: 'script',
            async: false,
            success: function() {
                loaded = true;
            },
            error: function(xhr, status, e) {
                window.console && console.error && console.error('合并文件加载失败, 改为逐个加载:', url, status, e);
            }
        });

        return loaded;
    };

    return {
        init: function(path){

            window.console && window.console.log && console.log("%cAPI Config Ready API配置就绪", "color:#0a0; font-size:1em");

            var dtd = $.Deferred();

            if (!fillBundle(path.replace(/api\/$/, 'dist/api.bundle.js'))) {
                $.each(files, function(i, file) {
                    fillApi(path + file);
                });
            }
			
            return dtd.promise();
        }
    }
};

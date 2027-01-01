/**
 * app/js/app/bootstrap.js —— 核心模块引导加载
 *
 * 问题：post.js / api.js / core.js / validate.js 是 layui.define 模块，
 *       普通 <script> 加载不会执行，必须经 layui.use() 触发。
 *       业务页（如 operation.js）依赖 app.post / app.validate 等，需在业务代码前就绪。
 *
 * 用法（业务页 HTML 末尾）：
 *   <script src="../../js/app/bootstrap.js"></script>
 *   bootstrap 之后会自动加载本页同名 JS（由 data-page 指定）。
 *
 *   或在业务 JS 内部第一行：app.ready(function(){ ...layui.use... });
 */
window.app = window.app || {};

/**
 * 加载核心运行时（post/api/core/validate），完成后回调。
 * config/server/utils 是普通脚本（已通过 <script> 加载），无需 use。
 * @param {Function} cb 核心就绪后回调
 */
app.ready = function (cb) {
    // 已就绪则直接回调
    if (app._coreReady) { cb(); return; }
    app._readyQueue = app._readyQueue || [];
    app._readyQueue.push(cb);
    if (app._booting) return;
    app._booting = true;

    // post/apiLoader/core/validate 是核心必选模块。
    // upload 是可选组件（仅图片上传页需要）——不放在这里 use，
    // 否则未引入 upload.js 的页面会因找不到模块而阻塞 bootstrap，导致页面空白。
    // 需要上传的页面：在 bootstrap.js 之前 <script src> 引入 upload.js，
    // 然后在 app.ready 回调内直接用 app.uploadImage / app.upload 即可（upload.js 的 layui.define 会自动注册）。
    layui.use(['post', 'apiLoader', 'core', 'validate'], function () {
        // post/apiLoader/core/validate 已执行，window.app.* 已就位

        // ★ 关键：确保 api 定义文件（system.js 等）在 (1, eval) 执行时，
        //   全局作用域有 $（jQuery）和 api（全局对象）可用。
        //   layui 的内置 jQuery 不自动挂 window.$，需手动暴露。
        var $ = layui.jquery;
        window.$ = window.$ || $;
        window.jQuery = window.jQuery || $;
        window.api = window.api || { index: {}, ds: {} };
        app.api = window.api;

        // 加载业务 API 定义
        // ★ 路径修正：业务页在 views/<module>/ 下（2层深），相对路径 js/api/ 会解析错误。
        //   用绝对路径 /js/api/ 确保从 web 根加载（与页面所在目录无关）。
        if (!app._apiLoaded) {
            app.initApi('/js/api/');
            app._apiLoaded = true;
        }
        app._coreReady = true;
        var q = app._readyQueue;
        app._readyQueue = null;
        for (var i = 0; i < q.length; i++) q[i]();
    });
};

/**
 * 字典（communion.constant）—— 页面文案统一从字典取, 不再写死
 *
 *   app.dict('customer.aepair.status')                 -> { 0: '初始', 1: '维修', ... }
 *   app.dictList('personel.user.status')               -> [{ key: 0, value: '在职' }, ...]
 *   app.dictList('personel.user.status', 'id', 'name') -> [{ id: 0, name: '在职' }, ...]
 *   <select data-dict="customer.aepair.status">        -> 在已有选项之后按字典追加选项
 *   <select data-dict="..." data-keys="1,2">           -> 只取指定键, 并按此顺序
 *
 * 加载: 首次同步拉取全量并存 localStorage; 之后每 10 分钟用版本号核对一次, 版本变了才重拉;
 *       核对失败(网络异常、未登录)沿用本地缓存。字典缺失时返回空对象, 页面显示原值, 不报错。
 * 注意: 本段在业务脚本之前同步执行, 供 *-common.js 在加载时直接取值, 因此不依赖 layui。
 */
(function () {
    "use strict";

    var STORAGE_KEY = 'fl_app_constant_v1';
    var CHECK_INTERVAL = 10 * 60 * 1000;
    var tree = null;
    var warned = {};

    function request(name, body) {
        try {
            var xhr = new XMLHttpRequest();
            xhr.open('POST', (app.config.server || '/') + name, false);
            xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded; charset=UTF-8');
            xhr.send(body + '&authentication=' + encodeURIComponent(app.cookie.get('authentication')));
            var res = JSON.parse(xhr.responseText);
            return res && res.errorCode == 0 ? res : null;
        } catch (e) {
            return null;
        }
    }

    function read() {
        try {
            var cache = JSON.parse(window.localStorage.getItem(STORAGE_KEY));
            return cache && cache.rows && cache.rows.length ? cache : null;
        } catch (e) {
            return null;
        }
    }

    function save(cache) {
        cache.savedAt = Date.now();
        try {
            window.localStorage.setItem(STORAGE_KEY, JSON.stringify(cache));
        } catch (e) {
            // 存储不可用时每页重新拉取
        }
    }

    function loadRows() {
        var cache = read();
        var age = cache ? Date.now() - cache.savedAt : -1;
        if (cache && age >= 0 && age < CHECK_INTERVAL) return cache.rows;

        var ver = request('queryConstantVersion.do', '');
        var version = ver ? ver.constantVersion : null;
        if (cache && (version === null || cache.version === version)) {
            save(cache);
            return cache.rows;
        }

        var res = request('queryConstant.do', 'constant.status=0');
        if (!res || !res.constants || !res.constants.length) return cache ? cache.rows : [];

        var rows = [];
        for (var i = 0; i < res.constants.length; i++) {
            var v = res.constants[i];
            rows.push([v.module + '.' + v.clazz + '.' + v.type, v.key, v.value]);
        }
        save({ version: version, rows: rows });
        return rows;
    }

    function build() {
        tree = {};
        var rows = loadRows();
        for (var i = 0; i < rows.length; i++) {
            (tree[rows[i][0]] = tree[rows[i][0]] || {})[rows[i][1]] = rows[i][2];
        }
    }

    app.dict = function (path) {
        if (!tree) build();
        if (!tree[path]) {
            if (!warned[path] && window.console) console.warn('字典不存在: ' + path);
            warned[path] = true;
            return {};
        }
        return tree[path];
    };

    app.dictList = function (path, keyName, valueName) {
        var map = app.dict(path), list = [];
        var keys = Object.keys(map).sort(function (a, b) { return a - b || 0; });
        for (var i = 0; i < keys.length; i++) {
            var item = {};
            item[keyName || 'key'] = /^-?(0|[1-9]\d*)$/.test(keys[i]) ? parseInt(keys[i], 10) : keys[i];
            item[valueName || 'value'] = map[keys[i]];
            list.push(item);
        }
        return list;
    };

    function fillSelects() {
        var selects = document.querySelectorAll('select[data-dict]');
        for (var i = 0; i < selects.length; i++) {
            var path = selects[i].getAttribute('data-dict');
            var only = selects[i].getAttribute('data-keys');
            var map = app.dict(path);
            var list = only ? only.split(',') : app.dictList(path).map(function (v) { return v.key; });
            for (var j = 0; j < list.length; j++) {
                if (map[list[j]] === undefined) continue;
                var option = document.createElement('option');
                option.value = list[j];
                option.text = map[list[j]];
                selects[i].appendChild(option);
            }
        }
    }

    // bootstrap.js 位于 body 末尾, 此时页面静态下拉已就位, 且早于 layui 表单渲染
    fillSelects();
})();

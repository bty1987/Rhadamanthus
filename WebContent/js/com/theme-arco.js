/**
 * 新版视觉(css/arco-theme.css，对齐 view-decoration-pc / Arco)开关 —— index.html、login.html 在 <head> 中同步加载
 *
 * 判定顺序：
 *   ① URL 参数 ?theme=arco / ?theme=ace —— 写入 localStorage 后生效(用于临时切换、发链接给他人)
 *   ② localStorage.fl_theme_arco —— 用户自己选过('1' 开 / '0' 关，用户菜单"新版样式"切换也写这里)，以用户选择为准
 *   ③ 都没有时按环境默认：访问地址命中 DEFAULT_ARCO_HOSTS 则默认开启，否则默认关闭
 *
 * 配置某环境默认新样式：把该环境的访问地址加入 DEFAULT_ARCO_HOSTS
 *   - 写主机名(域名或 IP)：匹配该主机的所有端口，如 'erp-test.example.com'、'192.168.5.30'
 *   - 写 主机名:端口：只匹配该端口，如 '192.168.5.21:8080'
 * 改完递增 index.html / login.html 引用处的 ?v= 版本号，避免浏览器缓存旧文件。
 */
(function () {

    var DEFAULT_ARCO_HOSTS = [
        // '192.168.5.30',
        // 'erp-test.example.com',
    ];

    try {
        var m = /[?&]theme=(arco|ace)\b/.exec(location.search);
        if (m) window.localStorage.setItem('fl_theme_arco', m[1] == 'arco' ? '1' : '0');

        var saved = window.localStorage.getItem('fl_theme_arco');
        var on;
        if (saved == '1' || saved == '0') {
            on = saved == '1';
        } else {
            on = false;
            for (var i = 0; i < DEFAULT_ARCO_HOSTS.length; i++) {
                if (DEFAULT_ARCO_HOSTS[i] == location.hostname || DEFAULT_ARCO_HOSTS[i] == location.host) {
                    on = true;
                    break;
                }
            }
        }
        if (on) document.documentElement.className += ' theme-arco';
    } catch (e) {
    }
})();

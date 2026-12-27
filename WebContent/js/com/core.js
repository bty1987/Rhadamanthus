// 审计指纹(2026-12-22): 登录token的SHA-256前16位, 供nginx request_body日志归因(可对communion.authtoken.tokenHash前缀反查uid, 审计级不可伪造)
// 惰性计算+token变更重算: 集中覆盖全部token更新点(登录/redirect/换发); token刚到手的首个请求指纹未算完不带, 后续请求即带
// Web Crypto不可用场景(非https/老内核)不产出指纹, 由auditUserId兜底
var auditTokenHashSrc = null;
var auditTokenHashVal = null;

function ensureAuditTokenHash() {

    if (!params || !params.authentication) {
        return null;
    }

    if (params.authentication !== auditTokenHashSrc) {
        auditTokenHashSrc = params.authentication;
        auditTokenHashVal = null;

        if (window.crypto && window.crypto.subtle && window.crypto.subtle.digest) {
            var bytes = new Uint8Array(params.authentication.length);
            for (var i = 0; i < params.authentication.length; i++) {
                bytes[i] = params.authentication.charCodeAt(i) & 0xFF;
            }

            window.crypto.subtle.digest("SHA-256", bytes).then(function(buf) {
                var arr = new Uint8Array(buf);
                var hex = "";
                for (var j = 0; j < arr.length; j++) {
                    hex += ("0" + arr[j].toString(16)).slice(-2);
                }
                auditTokenHashVal = hex.substring(0, 16);
            }).catch(function() {
                auditTokenHashVal = null;
            });
        }
    }

    return auditTokenHashVal;
}

var com = {
    /**
     * 提醒信息弹窗等级
     */
    info: {
        typeclass: "layer-alert-info",
        outtime: 1000
    },
    warning: {
        typeclass: "layer-alert-warning",
        outtime: 3000
    },
    error: {
        typeclass: "layer-alert-error",
        outtime: 5000
    },
    /**
     * 错误码映射表(errorCode -> 展示文案)
     * 由 error-cn.json 加载,core.js else 分支查表优先,
     * 查不到 fallback 后端返回的 errorMsg。
     * 国际化时平行加 error-{lang}.json,初始化按语言选文件。
     */
    errorMap: {},
    /**
     * checkbox/switch内容对应信息
     */
    genderType: {
        "女": true,
        "男": false,
        "true": "女",
        "false": "男"
    },
    isOrNotType: {
        "是": true,
        "否": false,
        "true": "是",
        "false": "否"
    },
    /**
     * 时间控件初始化默认配置
     */
    timepickerdefault: {
        minuteStep: 1,
        showSeconds: false,
        showMeridian: false
    },
    /**
     * 时间控件初始化默认配置
     */
    datepickerdefault: {
        language: "zh",
        format: 'yyyy-mm-dd',
        clearBtn: true,
        todayHighlight: true
    },
    /**
     * 时间控件初始化中文默认配置
     */
    dateramgepickerdefault: {
        format: 'YYYY/MM/DD',
        separator: '-',
        locale: {
            applyLabel: '确定',
            cancelLabel: '取消',
            fromLabel: '从',
            toLabel: '到',
            daysOfWeek: ['日', '一', '二', '三', '四', '五', '六'],
            monthNames: ['一月', '二月', '三月', '四月', '五月', '六月', '七月', '八月', '九月', '十月', '十一月', '十二月']
        }
    },
    /**
     * 日历初始化中文默认配置
     */
    calendardefault: {
        buttonText: {
            today: '今天',
            month: '月',
            week: '周',
            day: '日',
            prev: '上一月',
            next: '下一月'
        },
        header: {
            left: 'prev,next',
            center: 'title',
            right: 'month'
        },
        monthNames: ["一月", "二月", "三月", "四月", "五月", "六月", "七月", "八月", "九月", "十月", "十一月", "十二月"],
        monthNamesShort: ["1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月"],
        dayNames: ["周日", "周一", "周二", "周三", "周四", "周五", "周六"],
        dayNamesShort: ["日", "一", "二", "三", "四", "五", "六"],
        today: ["今天"],
        titleFormat: {
            month: "yyyy年 MM月",
            week: " yyyy年",
            day: "yyyy年MM日dd "
        },
    },
    /**
     * 图表默认配置 , Echarts
     */
    chartdefault: {
        toolbox: {
            show: true,
            feature: {
            // saveAsImage : {show: true}
            }
        }
    },
    /**
     * 接口请求方法 , 主要使用post方式 , 根据api对应的接口对象信息完成请求动作
     * 
     * @param api 接口对象
     * @param options 请求参数
     * @param callback 成功回调方法
     * @param failCallback 失败回调方法
     * @param asyncFlag 异步标识
     */
    post: function(api, options, callback, failCallback, asyncFlag) {

        if (api == null) {
            return false;
        }

        var method = api.url;
        var target = method.substring(0, method.indexOf('.'));
        var reg = new RegExp(/query*|page*|report*|count*|[a-z]*\/[a-z]*/);
        var timestamp = new Date().getTime();

        if (!reg.test(target)) {
            if (!api.intercept) { // 该接口不拦截)
                if (params.apiHistory.hasOwnProperty(target)) { // 存在请求方法
                    if (utils.accSub(timestamp, params.apiHistory[target]) <= config.spacing * 1000) {
                        // 指定秒数之内重复请求
                        return;
                    } else {
                        params.apiHistory[target] = timestamp;
                    }
                } else {
                    params.apiHistory[target] = timestamp;
                }
            }
        }

        if (window.notOperate) {
            com.showAlert(com.warning, "已锁屏不能进行操作");
            return false;
        }

        var opts = $.extend({}, options || {});

        // 审计留痕(2026-12-22): 请求体统一携带登录人标识, 供 nginx request_body 日志直接归因
        // 客户端自报值(可伪造), 定责取证以服务端登录态/后端留痕为准; 未登录或无 userId 时不注入
        if (params.user && params.user.userId && opts["auditUserId"] === undefined) {
            opts["auditUserId"] = params.user.userId;
        }

        // token指纹(2026-12-22): 与auditUserId并列的审计级归因, 排查时对authtoken.tokenHash做前缀匹配反查uid
        var auditTokenHash = ensureAuditTokenHash();
        if (auditTokenHash && opts["auditTokenHash"] === undefined) {
            opts["auditTokenHash"] = auditTokenHash;
        }

        if (api.validate) {

            var $validate = true;

            $.each(api.validate, function(k, v) {

                var _value = opts[k];

                // required: 参数未传/空串拦截(0为合法值放行)
                if (v.required && (_value === undefined || _value === null || _value === '')) {
                    $validate = false;
                    console.warn("[com.post] 必要参数缺失, 请求已拦截: " + api.url + " → " + k);
                    return false;
                }

                // pattern: 格式校验, 仅对非空值生效(可选参数空值不拦); 支持正则字面量或字符串
                if (v.pattern && _value !== undefined && _value !== null && _value !== '') {
                    var _reg = v.pattern instanceof RegExp ? v.pattern : new RegExp(v.pattern);
                    if (!_reg.test(_value)) {
                        $validate = false;
                        console.warn("[com.post] 参数格式不正确, 请求已拦截: " + api.url + " → " + k + " = " + _value);
                        return false;
                    }
                }
            });

            if (!$validate)
                return false;
        }

        var optAsync = true;
        if (asyncFlag == undefined || asyncFlag == true) {
            optAsync = true;
        } else {
            optAsync = false;
        }

        var $ct = new Date();
        var timeout = config.timeout;
        if (!params.loginTime || (params.loginTime + timeout * 60 * 1000) < $ct.getTime()) {
            // 超时锁屏(设计行为): 120 分钟无操作, 本次请求不再执行, 锁屏重登后再操作
            // 🔴 此前缺 return——锁屏弹出的同时请求继续发出, 操作在锁屏期间照样生效(2026-11-20 解锁报价场景反馈)
            $("#userLock").click();
            return false;
        } else {
            params.loginTime = $ct.getTime();
        }

        if (api.cache && params[api.cache]) {
            var res = params[api.cache]
            if (callback) {
                return callback(res);
            } else {
                return res;
            }
        }

        var server = "";
        if (api.server && config[api.server]) {
            server = config[api.server];
        } else {
            server = config.server;
        }

        if (config.demo) {
            if (!api.demo) {
                com.showAlert(com.warning, "Demo状态不能完成此操作");
                return false;
            }

            url = 'result/' + api.url.split('.')[0] + '.json';
        } else {
            url = server + api.url;
            // 凭证不再进请求参数(2026-12-06 认证收口): 统一改 X-Auth-Token 请求头(见下方 beforeSend), 后端 resolveRaw Header 优先
        }

        if (api.type == 'update' && api.tranargs) {
            $.each(opts, function(k, v) {

                if (api.tranargs.args.indexOf(k.replace(/\[\d+\]/g, '')) != -1) {
                    utils.accExtend(opts, k);
                }
            });
        }

        var loader = null;
        if (api.loading) {
            loader = layer.msg(api.loading.content ? api.loading.content : "加载中", {
                shade: api.loading.shade ? api.loading.shade : 0.2,
                time: (api.loading.time ? api.loading.time : 5) * 1000,
            });
        }

        $.ajax({
            url: url,
            data: opts,
            type: url.indexOf('.json') != -1 ? "get" : "post",
            dataType: "json",
            async: optAsync, // 设为false就是同步请求
            beforeSend: function(xhr) {
                // 认证收口(2026-12-06): 凭证统一走 X-Auth-Token 请求头(resolveRaw 第一优先取值), 不再经 URL/POST 参数
                if (params.authentication) {
                    xhr.setRequestHeader("X-Auth-Token", params.authentication);
                }
            },
            success: function(res) {

                if (res == null) {
                    return false;
                }

                // 无 errorCode 字段的响应(如空对象{}: 拦截器短路/异常出口/传参格式错误时后端返回的非常规结构):
                // 无业务语义, 与 res==null 同策略静默返回, 不走 else 失败提示(避免页面弹"请求失败")
                if (res.errorCode === undefined) {
                    if (loader) {
                        layer.close(loader);
                    }
                    return false;
                }

                if (res.errorCode == 0) {

                    if ((api.type == 'query' && api.tranargs) || (api.type == "update" && api.tranargs && api.tranargs.query)) {

                        var tranargs = api.tranargs.query ? api.tranargs.query : api.tranargs;

                        $.each(tranargs, function(i, v) {

                            com.getProp(res, v.result, '-', function(o) {

                                if ($.isArray(o)) {
                                    $.each(o, function(i, vv) {

                                        utils.accReduce(vv, v.args);
                                    });
                                } else if ($.isPlainObject(o)) {
                                    utils.accReduce(o, v.args);
                                }
                            });
                        });
                    }

                    if (api.cache) {
                        params[api.cache] = res;
                    }

                    if (callback) {
                        callback(res);
                    } else {
                        com.showAlert(com.info, "操作成功");
                        return res;
                    }
                } else if (res.errorCode == 110000) {

                    params.errorCount += 1;

                    var currentTime = new Date().getTime();

                    if (params.errorCount >= 10 && (currentTime - params.errorTime) <= 60000) {
                        if (parent.window.isPC) {
                            document.getElementById('myiframe').contentWindow.document.getElementById("userLock").click();
                        } else {
                            window.location.href = '/';
                        }
                    }

                    params.errorTime = currentTime;

                    if (params.errorCount >= 5) {
                        var reloginMsg = (window.i18n) ? i18n.t('msg.relogin') : "请重新登录或联系管理员";
                        com.showAlert(com.error, res.errorMsg + "<br>" + reloginMsg);
                        return res;
                    }

                    com.showAlert(com.error, com.errorMap[res.errorCode] || res.errorMsg);

                } else if (res.errorCode == 110005) {

                    if (parent.window.isPC) {
                        document.getElementById('myiframe').contentWindow.document.getElementById("userLock").click();
                    } else {
                        $("#userLock").click();
                    }
                } else if (res.errorCode == 110022) {

                    // 密码加固§3.4(2026-12-08): 受限令牌(默认/弱/临时密码账号)业务接口一律 110022。
                    // 此前落通用 else: ①每个并行 init 请求各弹一条"请先修改密码"红 toast 叠满屏;
                    // ②checkLicense 等 failCallback 把 110022 误报成"设备无使用权限"。
                    // 现全局只弹一次引导弹窗(白名单已放行改密链, 改密成功服务端全踢令牌, 重登即解除受限), 后续命中静默吞掉
                    if (!params.pwdGateShown) {

                        params.pwdGateShown = true;

                        if (loader) {
                            layer.close(loader);
                        }

                        var gateMsg = (window.i18n) ? i18n.tAuto("当前账号使用默认密码或临时密码, 请先修改密码后再继续操作") : "当前账号使用默认密码或临时密码, 请先修改密码后再继续操作";

                        layer.confirm(gateMsg, {
                            title: "请先修改密码",
                            btn: ["立即修改", "退出登录"],
                            closeBtn: 0,
                            resize: false,
                            shade: 0.4
                        }, function(index) {

                            layer.close(index);

                            // 跳独立改密页(2026-12-08): 受限账号下主框架半残(菜单不渲染/业务接口全拦),
                            // tab 内改密依赖 communion war 凭证链易失败; 独立页自包含+凭证双通道, 改密成功自动回登录页
                            // 相对路径: PC 客户端(NW.js 本地入口/非根部署)上下文下绝对路径 "/xxx" 解析到错误位置
                            window.top.location.href = "password-change.html?timestamp=" + new Date().getTime();
                        }, function(index) {

                            layer.close(index);

                            // 复用主框架"退出"入口(index.js 绑定: 服务端 logout 吊销令牌 + 清 Cookie + 回登录页)
                            var $logout = $("#logout");

                            if ($logout.length) {
                                $logout.trigger("click");
                            } else {
                                window.location.href = '/';
                            }
                        });
                    }

                    return res;
                } else if (res.errorCode == 110045) {

                    // 短信待验令牌: 同样全局去重, 只提示一次, 避免并行请求叠 toast(验码通过换发新令牌后自然解除)
                    if (!params.smsGateShown) {

                        params.smsGateShown = true;

                        if (loader) {
                            layer.close(loader);
                        }

                        com.showAlert(com.warning, (window.i18n) ? i18n.tAuto("请先完成短信验证") : "请先完成短信验证");
                    }

                    return res;
                } else {
                    if (failCallback) {
                        failCallback(res);
                    } else {
                        com.showAlert(com.error, com.errorMap[res.errorCode] || res.errorMsg);
                        return res;
                    }
                }

                if (loader) {
                    layer.close(loader);
                }
            },
            error: function(msg) {

                console.error(msg);

                // i18n:网络异常兜底文案
                var netErr = (window.i18n) ? i18n.t('msg.networkError') : "功能问题,请稍后再试";
                com.showAlert(com.error, netErr);

                if (failCallback) {
                    failCallback(msg);
                }

                if (loader) {
                    layer.close(loader);
                }
            }
        });
    },
    /**
     * 简化版POST请求 , 主要用于library相关服务请求
     * 
     * @param url 请求地址
     * @param data 请求参数
     * @param callback 成功回调方法
     * @param failcallback 失败回调方法
     * @param async 异步标识
     */
    _post_: function(url, data, callback, failcallback, async) {

        var server = "";
        if (url.server) {
            server = config[url.server];
        } else {
            server = config["server"];
        }

        if (async == undefined || async == true) {
            async = true;
        } else {
            async = false;
        }

        $.ajax({
            url: server + url.url,
            data: data,
            type: "post",
            dataType: "json",
            async: async, // 设为false就是同步请求
            success: function(res) {

                if (callback) {
                    callback(res);
                } else {
                    return res;
                }
            },
            error: function(res) {

                if (failcallback) {
                    failcallback(res);
                } else {
                    console.log(res);
                }
            }
        });
    },
    /**
     * 清空元素/标签/空间内容
     * 
     * @param items 元素列表
     */
    cleanItems: function(items) {

        for ( var i in items) {

            var item = items[i]

            if (!item || !item[0])
                continue;
            if (typeof item != 'object' && typeof item[0] != 'object')
                continue;

            if (item[0].type == 'checkbox') {
                item.prop("checked", false).trigger("change");
            } else if (item[0].type == 'select-one') {
                if (item[0].options[0] != undefined)
                    item[0].options[0].selected = true;
            } else {
                item.val("").removeAttr('data-typeahead-key');
            }
        }
    },
    validator: {},
    /**
     * 验证 , 利用validator中class过滤需要验证内容的标签/元素
     * 
     * @param scopeID 页面标签/元素ID
     * @param placement 提醒显示方向
     */
    validate: function(container, placement) {

        if (container && typeof (container) == "object" && container.length)
            container = container;
        else if (container && typeof (container) == "object")
            container = [container];
        else if (container && typeof (container) == "string")
            container = com.focusPage(!/\W+/.test(container) ? '#' + container : container);
        else
            return true;

        var _placement = placement == "" || placement == null || placement == undefined ? 'right' : placement;

        var _count = 0;

        $.each(com.validator, function(k, value) {

            com.focusPage(" ." + value.type + ":visible", container).each(function(i, v) {

                var $this = $(v);

                if (!$this.prop("disabled")) {

                    if (value.func) {
                        if (value.func($this)) {
                            com.showPopover($this, value, _placement);
                            _count++;
                        } else {
                            $this.css('border-color', "#b5b5b5");
                            $this.popover('destroy')
                        }
                        return true;
                    } else {
                        var _regex = value.regex;

                        if (!_regex.test($this.val())) {
                            com.showPopover($this, value, _placement);
                            _count++;
                        }
                    }
                }
            });
        });

        return _count == 0 ? false : true;
    },
    /**
     * 清空验证提示
     * 
     * @param id 页面标签/元素ID
     * @param _isTip 是否为Tip样式显示
     */
    clearValidator: function(id, _isTip) {

        isTip = _isTip || false;

        if (id != undefined && id != "") {
            id = id.indexOf("#") == 0 ? id : "#" + id;
        } else {
            id = "";
        }

        var popover = isTip == true ? "[data-rel='popover']" : " [data-rel='popover']";

        $.each(com.focusPage(id + popover), function(k, v) {

            if ($(this).data("tip") && !isTip) {
                return true;
            }
            if ($(this).data("addBorderWidth")) {
                $(this).css("border-width", "0px");
            }
            if ($(this).data("addBorderStyle")) {
                $(this).css("border-style", "none");
            }

            $(this).css("border", "1px solid #d5d5d5").popover("destroy");
        });

        layer.closeAll("tips");
    },
    /**
     * 提示
     * 
     * @param type 类型 , 可以使用com.info, com.warning, com.error
     * @param contents 显示内容
     */
    showTip: function(obj, msg, direc) {

        direc = direc ? ["", "top", "right", "bottom", "left"].indexOf(direc) : 1
        layer.tips(msg, obj, {
            tips: [direc, '#3595CC']
        });
    },
    showTips: function($obj, msg, isTip) {

        $obj = com.focusPage($obj);
        if ($obj.css("border-width") == "0px") {
            $obj.css("border-width", "1px");
            $obj.data("addBorderWidth", true);
        }

        if ($obj.css("border-style") == "none") {
            $obj.css("border-style", "solid");
            $obj.data("addBorderStyle", true);
        }

        $obj.css("border-color", "red");
        $obj.attr({
            "data-rel": "popover"
        }).popover('destroy').popover({
            content: msg
        }).popover('show');

        if (isTip) {
            $obj.data("tip", isTip);
        }
    },
    /**
     * 提示窗口
     * 
     * @param type 类型 , 可以使用com.info, com.warning, com.error
     * @param contents 显示内容
     */
    showAlert: function(type, contents) {

        if (!type)
            type = com.info;
        // i18n 透明拦截:命中 messageMap 的中文短语自动翻译,无需逐处改写
        if (window.i18n) contents = i18n.tAuto(contents);
        layer.msg(contents, {
            skin: type.typeclass,
            time: type.outtime
        });
    },
    /**
     * 确认窗口
     *
     * @param content 确认提示内容
     * @param success 确认按钮回调方法
     * @param cancel 取消按钮回调方法
     */
    showConfirm: function(content, success, cancel) {

        // i18n 透明拦截
        if (window.i18n) content = i18n.tAuto(content);
        layer.confirm(content, {
            title: false,
            resize: false,
            closeBtn: false
        }, function(index) {

            layer.close(layer.index);
            success && success();
        }, function(index) {

            cancel && cancel();
        });
    },

    /**
     * 显示加载提示
     *
     * @param content 加载提示内容，默认为"加载中..."
     * @param options 可选配置，包含 shade（遮罩透明度）、time（自动关闭时间）等
     * @return 返回加载索引，可用于关闭
     */
    showLoading: function(content, options) {
        options = options || {};
        // i18n:默认"加载中..."走翻译(未传 content 时)
        var defaultLoading = (window.i18n) ? i18n.t('msg.loading') : '加载中...';
        var loadIndex = layer.msg(content || defaultLoading, {
            shade: options.shade || 0.3,
            time: options.time || 0, // 默认不自动关闭
            icon: options.icon || 16
        });
        return loadIndex;
    },

    /**
     * 隐藏加载提示
     *
     * @param loadIndex 加载索引，如果为空则关闭所有加载提示
     */
    hideLoading: function(loadIndex) {
        if (loadIndex) {
            layer.close(loadIndex);
        } else {
            layer.closeAll('loading');
        }
    },

     /**
     * 确认窗口是否
     * 
     * @param content 确认提示内容
     * @param yes 是按钮回调方法
     * @param no 否按钮回调方法
     */
    showWhether: function(content, yes, no){
        // i18n 透明拦截:内容 + 按钮文本(是/否)
        if (window.i18n) content = i18n.tAuto(content);
        var btnYes = (window.i18n) ? i18n.t('msg.yes') : '是';
        var btnNo = (window.i18n) ? i18n.t('msg.no') : '否';
        layer.alert(content, {
          btn: [btnYes, btnNo],
          btnAlign: 'c',
          btn1: function(){
            yes && yes();
          },
          btn2: function(){
            no && no();
          }
        });
      },

    /**
     * 选择窗口
     * 
     * @param content 确认提示内容
     * @param events 时间列表 , 格式为[{"事件名": 处理方法}]
     */
    showSelection: function(content, events) {

        if (!events)
            return false;

        var index = 1;
        var btns = [];
        var options = {
            title: false,
            resize: false,
            closeBtn: false,
            btn: btns
        };

        $.each(events, function(k, v) {

            btns.push(k);
            options["btn" + index++] = v;
        });

        layer.confirm(content, options);
    },
    /**
     * 提示信息
     * 
     * @param title 表头信息
     * @param contents 提示内容
     */
    showInfo: function(title, contents) {

        layer.alert(contents, {
            skin: 'layui-layer-lan',
            title: title,
            btn: [],
            move: false
        });
    },
    /**
     * 贴示 , 吸附元素对象
     * 
     * @param $obj 元素ID或者元素对象
     * @param msg 提示信息
     * @param placement 显示方向 , 默认为右侧
     */
    showPopover: function($obj, msg, placement) {

        $obj = com.focusPage($obj);
        $obj.focus().select();

        var _ = ["", "top", "right", "bottom", "left"].indexOf(placement);

        layer.tips(msg.errorMsg, $obj, {
            tips: [_ == -1 ? 2 : _, '#fd6b6b'],
            tipsMore: true,
            time: 5000
        });
    },
    /**
     * 关闭提示
     */
    closePopover: function() {

        layer.closeAll('tips');
    },
    /**
     * 关闭提示
     */
    closeTip: function() {

        layer.closeAll("tips");
    },
    /**
     * 加载页面 , 切换页面功能
     * 
     * @param url 页面地址
     * @param notTab 页面不在flpage.active中显示
     * @param data 页面携带参数
     * @param callback 成功回调
     */
    switchPage: function(url, notTab, data, callback) {

        var container = $(".flpage.tab-pane.active").attr("id");
        if (notTab) {
            container = "fl-container";
        }

        // 拼接时间戳避免 ajax 加载页面时命中浏览器缓存,导致部署更新后仍显示旧页面
        var cacheUrl = url + (url.indexOf('?') > -1 ? '&' : '?') + '_=' + new Date().getTime();

        $("#" + container).load(cacheUrl, data, function(response, status, xhr) {

            callback && callback(response, status, xhr);
        });
        layer.closeAll("tips");
    },
    /**
     * 载入页面
     * 
     * @param page 页面 不可为空 如api.index.homeIndex
     * @param features 显示内容
     */
    loadPage: function(page, $features) {

        if (!page)
            return false;
        if ($('.flpage.nav-tab').length > config.pageTabLimit) {
            com.showAlert(com.warning, "页面标签加载过多!");
            return false;
        }

        var menuId = $features.attr("mid");

        var breadcrumb = function(tabPane) {

            var temp = [];
            if (tabPane.attr('parentText'))
                temp.push(tabPane.attr('parentText'));
            if (tabPane.attr('text'))
                temp.push(tabPane.attr('text'));
            $.breadcrumb(tabPane.attr('icon'), temp);
            $.showHelp('.breadcrumb', tabPane.attr('helpKey'));
        };

        if ($("#homeNav .flpage.nav-tab a#tab_" + menuId + "").length > 0) {

            var _tab = $("#tab_" + menuId + "");
            var _tabPane = $("#" + menuId + "");

            _tab.parent().siblings().removeClass("active");
            _tab.parent().addClass("active");
            _tabPane.siblings().removeClass("active");
            _tabPane.addClass("active");

            breadcrumb(_tabPane);

            return false;
        }

        var opearteTab = $("#homeNav > #operateTab");
        var tabDel = $('<div class="removePage"><i class="icon-remove"></i></div>');
        var tabLi = $('<li class="flpage nav-tab active" data-page="' + page + '"></li>');
        var taba = $('<a data-toggle="tab" href="#' + menuId + '" id="tab_' + menuId + '">' + $features.attr("menuText") + '</a>').append(tabDel);
        var tabPane = $('<div id="' + menuId + '" class="flpage tab-pane in active"></div>').attr({
            'icon': $features.attr('icon'),
            'helpKey': $features.attr('helpKey'),
            'text': $features.attr("menuText"),
            'parentText': $($features.parents('li').find('a:first')).attr("menuText")
        });

        $(".flpage.nav-tab").removeClass("active");
        $(".flpage.tab-pane").removeClass("active");

        opearteTab.before(tabLi.append(taba));
        $(".flpage.tab-content").append(tabPane);

        tabPane.load(page);

        tabDel.on("click", function() {

            var _btn = $(this);
            var _tab = _btn.parents('li.flpage');

            var _pageId = _btn.parent("a").attr("href");
            var _page = $(_pageId);

            if (_tab.hasClass("active")) {
                params['urlLoadParams'] = com.splitUrl(_tab.prev().attr('data-page'));

                _tab.prev('li.flpage').addClass('active');
                _page.prev('div.flpage').addClass('active');
            }

            _tab.remove();
            _page.remove();
        });

        taba.on("click", function() {

            params['urlLoadParams'] = com.splitUrl(page);
            breadcrumb(tabPane);

            layer.closeAll("tips");
        });

        breadcrumb(tabPane);
    },
    /**
     * 获取当前使用标签页面对应选择器内容的页面元素
     * 
     * @param selecter 选择器
     * @param contianer 指定元素内
     * @return 元素对象
     */
    focusPage: function(selecter, contianer) {

        if (!contianer) {
            return $('.flpage.tab-pane.active').find(selecter);
        } else {
            return $('.flpage.tab-pane.active').find(contianer).find(selecter);
        }
    },
    /**
     * 获取自动补全key值
     * 
     * @param id 页面标签/元素ID
     * @param defaults 请求地址
     * @param isKey 是否获取key , 否则为val的信息
     * @return 自动补全的key/value
     */
    typeahead: function(container, defaults, isKey) {

        if (container && typeof (container) == "object" && container.length)
            container = container;
        else if (container && typeof (container) == "object")
            container = [container];
        else if (container && typeof (container) == "string")
            container = com.focusPage(!/\W+/.test(container) ? '#' + container : container);
        else
            return false;

        var _ = container.attr('data-typeahead-key');
        if (isKey)
            _ = container.attr('data-typeahead-value');
        if (!defaults)
            defaults = '';
        return _ ? _ : defaults;
    },
    /**
     * 初始化自动补全 , 利用接口完成基础数据获取
     * 
     * @param id 页面标签/元素ID/样式class
     * @param url 请求地址
     * @param args 请求参数
     * @param result 返回结果名称
     * @param key 补全元素key值
     * @param value 补全元素value值
     * @param callback 回调方法 , 选中元素之后执行
     */
    initTypeahead: function(container, url, name, args, result, key, value, callback) {

        if (container && typeof (container) == "object" && container.length)
            container = container;
        else if (container && typeof (container) == "object")
            container = [container];
        else if (container && typeof (container) == "string")
            container = com.focusPage(!/\W+/.test(container) ? '#' + container : container);
        else
            return false;

        var $ele = container.typeahead({
            url: url,
            list: [],
            postData: args,
            source: function(query, process) {

                if (query.length < 2)
                    return false;
                var options = {};
                options[name] = query;
                com.post(this.options.url, $.extend(options, this.options.postData), $.proxy(this.options.callback, this));
            },
            matcher: function(item) {

                return true;
            },
            callback: function(data) {

                this.options.list = data[result];
                this.flprocess(this.options.list, key, value);
            },
            isResultTypeMap: true,
            flupdater: function(k, v) {

                if (callback)
                    return callback(this.options.list, k, v);
                else
                    return v;
            }
        });
    },
    /**
     * 初始化自动补全 , 提供基础数据 , 无需发生请求
     * 
     * @param id 页面标签/元素ID/样式class
     * @param data 基础数据
     * @param key 补全元素key值
     * @param value 补全元素value值
     * @param callback 回调方法 , 选中元素之后执行
     */
    selectTypeahead: function(container, data, key, value, callback) {

        if (container && typeof (container) == "object" && container.length)
            container = container;
        else if (container && typeof (container) == "object")
            container = [container];
        else if (container && typeof (container) == "string")
            container = com.focusPage(!/\W+/.test(container) ? '#' + container : container);
        else
            return false;

        var $ele = container.typeahead({
            list: data,
            source: function(query, process) {

                var res = [];
                var data = this.options.list;

                if (query.length < 2) {
                    res = data.slice(0, 5);
                } else {
                    $.each(data, function(i, v) {

                        if (v[value].indexOf(query) != -1)
                            res.push(v);
                    });
                }
                $.proxy(this.options.callback, this)(res)
            },
            matcher: function(item) {

                return true;
            },
            callback: function(list) {

                this.flprocess(list, key, value);
            },
            isResultTypeMap: true,
            flupdater: function(k, v) {

                if (callback)
                    return callback(this.options.list, k, v);
                else
                    return v;
            }
        });
    },
    /**
     * 初始化自动补全 , 利用接口完成基础数据获取
     * 
     * @param id 页面标签/元素ID/样式class
     * @param url 请求地址
     * @param args 请求参数
     * @param result 返回结果名称
     * @param key 补全元素key值
     * @param value 补全元素value值
     * @param callback 回调方法 , 选中元素之后执行
     */
    autoTypeahead: function(container, url, name, args, result, key, value, callback) {

        com.initTypeahead(container, url, name, args, result, key, value, callback);
    },
    /**
     * 更新自动补全 , 显示内容 , 对应key值
     * 
     * @param id 页面标签/元素ID
     * @param key 补全元素key值
     * @param value 补全元素value值
     */
    updateTypeahead: function(container, key, value) {

        if (container && typeof (container) == "object" && container.length)
            container = container;
        else if (container && typeof (container) == "object")
            container = [container];
        else if (container && typeof (container) == "string")
            container = com.focusPage(!/\W+/.test(container) ? '#' + container : container);
        else
            return false;

        container.val(value).attr('data-typeahead-key', key).attr("data-typeahead-value", value);
    },
    /**
     * 重置自动补全数据源
     * 
     * @param id 页面标签/元素ID
     * @param data 数据源
     * @param args 请求参数
     */
    resetTypeahead: function(container, data, args) {

        if (container && typeof (container) == "object" && container.length)
            container = container;
        else if (container && typeof (container) == "object")
            container = [container];
        else if (container && typeof (container) == "string")
            container = com.focusPage(!/\W+/.test(container) ? '#' + container : container);
        else
            return false;

        if (data)
            container.typeahead("list", data);
        if (args)
            container.typeahead("args", args);
    },
    /**
     * 获取自动补全对应key值
     * 
     * @param id 页面标签/元素ID
     */
    cleanTypeahead: function(container) {

        if (container && typeof (container) == "object" && container.length)
            container = container;
        else if (container && typeof (container) == "object")
            container = [container];
        else if (container && typeof (container) == "string")
            container = com.focusPage(!/\W+/.test(container) ? '#' + container : container);
        else
            return false;

        container.val("").removeAttr('data-typeahead-key');
    },
    /**
     * 显示图片 , 图片标签赋值地址 , 返回显示图片地址
     * 
     * @param $e 图片元素对象
     * @param url 图片路径
     * @param width 宽度
     * @param height 高度
     * @param alt alt信息
     * @param defaultUrl 默认地址
     * @param type 类型 , 0: 本地 , 1: 钉钉
     */
    /**
     * 显示图片，支持多种存储方式
     *
     * @param {Object} $e - 图片元素对象
     * @param {String} url - 图片路径
     * @param {Number} width - 目标宽度
     * @param {Number} height - 目标高度
     * @param {String} alt - alt 信息
     * @param {String} defaultUrl - 默认地址
     * @param {Number} type - 类型：0=本地, 1=钉钉, 2=华为云OBS, 3=阿里云OSS
     * @param {Object} args - 额外参数（已废弃，type=3 时使用 config.ossConfig）
     * @return {String} 图片源地址
     */
    showImg: function($e, url, width, height, alt, defaultUrl, type, args) {

        var $media = '', imgUrl = '', sourceUrl = '';

        if (url && url.indexOf('aliyuncs.com/') > -1) {
            // OSS直传对象:走预签名显示(私有桶OSS原生方式),不经showImg.do文件服务器
            // 单次请求同时取原图(url)与缩略图(thumbUrl),结果按key缓存复用,避免图片墙批量请求
            var ossKey = url.slice(url.indexOf('aliyuncs.com/') + 'aliyuncs.com/'.length);

            var applyPresign = function(presigned) {

                if (width && height && presigned.thumbUrl) {
                    $e.attr('src', presigned.thumbUrl);
                } else if (presigned.url) {
                    $e.attr('src', presigned.url);
                }
                if (presigned.url) {
                    $e.attr('layer-src', presigned.url).attr('alt', alt || '');
                }
                // 对象缺失(404)时隐藏,对齐旧版存在性检查的视觉行为
                $e.off('error.oss').on('error.oss', function() {
                    $(this).hide();
                });
            };

            var cached = com._ossPresignCache && com._ossPresignCache[ossKey + '_' + (width || 0) + 'x' + (height || 0)];
            if (cached) {
                applyPresign(cached);
                return url;
            }

            com.post(api.upgrade.getProgressiveImage, { 'ossConfig.key': ossKey, 'ossConfig.width': width, 'ossConfig.height': height }, function(data) {

                if (data.ossConfig && data.ossConfig.url) {
                    com._ossPresignCache = com._ossPresignCache || {};
                    com._ossPresignCache[ossKey + '_' + (width || 0) + 'x' + (height || 0)] = data.ossConfig;
                    applyPresign(data.ossConfig);
                }
            });
            return url; // 同步返回原始URL保持调用方兼容,预签名地址异步回填
        }

        if (/^group\d+\//.test(url || '') && config.ossRead) {
            // FDFS格式读层双通道(框架级,替代DB改写): config.ossRead=true时走OSS预签名直连,
            // false(默认)走下方原有showImg.do分支——两种方式框架都支持,由开关选择,迁移期零行为变化;
            // 全量迁移完成后置ossRead=true即全OSS读,文件服务器可下线,全程不碰DB
            com.post(api.upgrade.getProgressiveImage, { 'ossConfig.key': url, 'ossConfig.width': width, 'ossConfig.height': height }, function(data) {

                if (data.ossConfig && data.ossConfig.url) {
                    $e.attr('src', data.ossConfig.thumbUrl || data.ossConfig.url)
                      .attr('layer-src', data.ossConfig.url).attr('alt', alt)
                      .off('error.ossfb').on('error.ossfb', function() {
                          $(this).hide(); // 未迁移对象404兜底,对齐showImg.error既有语义
                      });
                }
            });
            return url; // 返回原始路径保持调用方兼容
        }

        if (type == 1) {
            // 钉钉图片处理
            $media = config.dmedia;
            imgUrl = url ? $media + url + '_' + alt + '.jpg' : defaultUrl;
            sourceUrl = $media + url;

        } else if (type == 2) {
            // 华为云 OBS 图片处理（直接拼接 URL）
            sourceUrl = com.showObs($e, url, width, height, alt, defaultUrl, type);

        } else if (type == 3 && url != "") {
            // ==================== 阿里云 OSS 图片处理（直接拼接 URL）====================
            // 使用全局配置 config.ossConfig
            var ossConfig = config.ossConfig || {};

            // 构建 OSS Host
            var ossHost = ossConfig.host ||
                ('https://' + ossConfig.bucket + '.' + ossConfig.endpoint);

            // 构建完整 URL
            var fullUrl = ossHost + '/' + (ossConfig.dir || '') + url;

            // 添加图片处理参数（缩放裁剪）
            if (width && height) {
                imgUrl = fullUrl + '?x-oss-process=image/resize,m_fill,w_' + width + ',h_' + height;
            } else {
                imgUrl = fullUrl;
            }

            sourceUrl = fullUrl;

        } else {
            // 本地图片处理
            $media = config.media;
            imgUrl = url ? $media + api.common.showImg.url + '?imgBasePath=' + url + '&divFlag=1&width=' + width + '&height=' + height + '&timestamp=' + new Date().getTime() : defaultUrl;
            // 原图直接取文件地址: showImg.do不带宽高会跳转到_0_0缩略图, 该文件多数不存在(404)
            sourceUrl = /^group\d+\//.test(url || '') ? $media + url : $media + api.common.showImg.url + '?imgBasePath=' + url;
        }

        // 设置图片属性
        $e.attr("src", imgUrl).attr("layer-src", sourceUrl).attr("alt", alt).error(function() {
            $(this).hide();
        });

        return sourceUrl;
    },
    /**
     * 清空图片 , 图片标签地址等信息
     * 
     * @param $e 图片元素对象
     */
    clearImg: function($e) {

        return $e.removeAttr("src").removeAttr("layer-src").removeAttr("alt");
    },
    showOss: function($e, url, width, height, alt, defaultUrl, type) {

        var imgUrl = url + '?x-oss-process=image/resize,m_fill,h_' + height + ',w_' + width;

        $e.attr("src", imgUrl).attr("alt", alt).error(function() {

            $(this).hide();
        });

        return url;
    },
    showObs: function($e, url, width, height, alt, defaultUrl, type) {

        var imgUrl = url + '?x-image-process=image/resize,m_fill,h_' + height + ',w_' + width;

        $e.attr("src", imgUrl).attr("alt", alt).error(function() {

            $(this).hide();
        });

        return url;
    },
    downloadFile: function($e, url, name) {

        if (/^group\d+\//.test(url || '') && config.ossRead) {
            // FDFS格式下载双通道(与showImg同由config.ossRead分流): OSS预签名带attachment下载头
            com.post(api.upgrade.getProgressiveImage, { 'ossConfig.key': url, 'ossConfig.download': true }, function(data) {

                if (data.ossConfig && data.ossConfig.url) {
                    $e.attr('href', data.ossConfig.url).attr('target', '_blank');
                }
            });
            return;
        }

        if (url && url.indexOf('aliyuncs.com/') > -1) {
            // OSS直传对象: 预签名(带attachment下载头)直下,不经文件服务器downloadFile.do
            var ossKey = url.slice(url.indexOf('aliyuncs.com/') + 'aliyuncs.com/'.length);
            com.post(api.upgrade.getProgressiveImage, { 'ossConfig.key': ossKey, 'ossConfig.download': true }, function(data) {

                if (data.ossConfig && data.ossConfig.url) {
                    $e.attr('href', data.ossConfig.url).attr('target', '_blank');
                }
            });
            return;
        }

        $e.attr('href', config.media + api.common.downloadFile.url + "?downloadFilePath=" + url + "&fileName=" + name).attr('target', '_blank');
    },
    /**
     * 蒙板 , 显示指定范围蒙板
     * 
     * @param popup 弹窗对象
     * @param target 目标对象 , 通常为控制大小
     * @returns 蒙板对象 , 可以用作删除动作
     */
    mask: function(popup, target) {

        var mask = $("<div></div>").addClass("tab-mask").appendTo(popup);
        var maskh1 = $("<h1></h1>").css({
            "position": "absolute",
            "top": "30%",
            "left": "45%"
        }).appendTo(mask);
        var maskicon = $("<i></i>").addClass("icon-spinner icon-spin bigger-450").appendTo(maskh1);

        mask.css("top", target.height() - mask.height() + 30);
        popup.css("overflow", "hidden");

        return mask;
    },
    /**
     * 关闭蒙板
     * 
     * @param mask 蒙板对象
     * @param popup 目标对象 , 主要恢复目标对象的滚动条
     */
    closeMask: function(mask, popup) {

        mask.remove();
        popup.css("overflow", "");
    },
    /**
     * 弹窗 , 显示指定url地址内容
     * 
     * @param title 标题
     * @param url 地址
     * @param success 成功回调方法
     * @param cancel 取消回调方法
     * @param isPrint 是否显示打印按钮
     * @returns 弹窗索引
     */
    popup: function(title, url, success, cancel, isPrint) {

        var _width = $(window).width();
        var _height = $(window).height();

        var _area = [_width + "px", _height + "px"];

        var _id = "popup-printer";

        var options = {
            id: _id,
            type: 2,
            skin: 'layui-layer-lan',
            area: _area,
            title: title,
            content: url,
            zIndex: 2500,
            maxmin: false,
            move: false,
            resize: false,
            success: function() {

                if (success != null && typeof (success) == 'function')
                    success();
            },
            cancel: function() {

                if (cancel != null && typeof (cancel) == 'function')
                    cancel();
            },
            end: function() {

                if (cancel != null && typeof (cancel) == 'function')
                    cancel();
            },
        };

        if (isPrint) {

            var printConf = {
                skin: "layui-layer-hong",
                success: function(layero, index) {

                    var $title = $(layero).find('.layui-layer-title').text("");

                    var divM = $("<div></div>").appendTo($title);
                    var div1 = $("<div></div>").attr("id", "FL-titleDiv").css({
                        "float": "left",
                        "width": "33%",
                        "padding": "0px"
                    }).text(title).appendTo(divM);

                    var btns = $('<div class="layui-layer-btn layui-layer-btn-" style="float: right; width: 65%; padding: 0px;"></div>').appendTo(divM);
                    var btn1 = $('<a class="layui-layer-btn0">标准打印</a>').appendTo(btns);
                    var btn2 = $('<a class="layui-layer-btn0">热敏打印</a>').appendTo(btns);

                    btn1.click(function() {

                        var body = layer.getChildFrame('body', index);
                        var iframeWin = window[layero.find('iframe')[0]['name']];
                        if (typeof (isPrint) === "function")
                            isPrint(layero);
                        iframeWin.print();
                        return false;
                    });

                    btn2.click(function() {

                        printer.handle();
                        if (typeof (isPrint) === "function")
                            isPrint(layero);
                        return false;
                    });

                    if (success != null && typeof (success) == 'function') {
                        success();
                    }
                }
            }

            $.extend(options, printConf);
        }

        return setTimeout(function() {

            // Bootstrap modal 焦点陷阱解除: iframe 弹层承载于 modal 之上时, enforceFocus 会抢焦点致 iframe 内容无法操作
            // (modal 下次 show 时 BS3 自动重绑, 动态平衡无需恢复)
            $(document).off('focusin.bs.modal');

            layer.open(options)
        }, 200);
    },
    /**
     * 弹窗容器留白(popup4mini / popup4model / popup4page 共用)
     *
     * @param $box 弹窗容器(jQuery 对象)
     */
    popupPadding: function($box) {

        // 多彩模板(ace): 弹窗容器统一补 page-content 留白(各页容器写法不一, 未加者内容贴边); 嵌套 page-content 由 main.css 清零防叠加
        // 仅限 ace: 新版(arco)为右侧抽屉由 arco.css 负责; clear/metro/dark 的 page-content 各有自定义(边框/负边距等)且部分不载 main.css, 不处理
        if (window.templateStyle != 'ace')
            return;
        if ($box && $box.length && !$box.hasClass('page-content'))
            $box.addClass('page-content');
    },
    /**
     * 弹窗 , 密你页类型
     *
     * @param container 页面容器
     * @param holder 页面容器
     * @param title 标题
     * @param success 成功回调
     * @param cancel 取消回调
     * @param prepare 前置回调
     * @returns 弹窗索引
     */
    popup4mini: function(container, holder, title, success, cancel, prepare) {

        if (prepare && typeof (prepare) == 'function')
            prepare();

        var _holder = com.focusPage(holder).clone(true).show();
        var _container = com.focusPage(container).html("").append($(_holder));

        com.popupPadding(_container);

        var _width = (_holder.width() > 521 ? _holder.width() + 50 : 521);
        var _height = _container.outerHeight() > $(window).height() * 0.8 ? $(window).height() * 0.8 : _container.outerHeight() + 50;

        var _id = "popup-mini";

        var options = {
            id: _id,
            type: 1,
            skin: 'layui-layer-lan',
            title: title,
            content: _container,
            area: ["512px", _height + "px"],
            maxmin: false,
            move: false,
            resize: false,
            zIndex: 3500,
            success: function(layer, index) {

                if (success && typeof (success) == 'function')
                    success();
            },
            cancel: function() {

                if (cancel && typeof (cancel) == 'function')
                    cancel();
            },
            end: function() {

                layer.closeAll("tips");
                if (cancel && typeof (cancel) == 'function')
                    cancel();
                _container.empty();
            }
        }

        return setTimeout(function() {

            layer.open(options)
        }, 200);
    },
    /**
     * 弹窗 , 编辑页类型
     * 
     * @param holder 页面容器
     * @param title 标题
     * @param success 成功回调
     * @param cancel 取消回调
     * @param prepare 前置回调
     * @returns 弹窗索引
     */
    popup4model: function(holder, title, success, cancel, prepare) {

        if (prepare && typeof (prepare) == 'function')
            prepare();

        if (holder && typeof (holder) == "object" && holder.length)
            holder = holder;
        else if (holder && typeof (holder) == "object")
            holder = [holder];
        else if (holder && typeof (holder) == "string")
            holder = com.focusPage(!/\W+/.test(holder) ? '#' + holder : holder);
        else
            return false;

        com.popupPadding($(holder));

        var _width = ($(holder).outerWidth() > 521 ? $(holder).outerWidth() + 50 : 521);
        var _height = $(holder).outerHeight() > $(window).height() * 0.8 ? $(window).height() * 0.8 : $(holder).outerHeight() + 50;

        // 新版视觉(html.theme-arco，页面模板 arco)下改为右侧抽屉：宽度不变，贴右、满高，样式见 css/arco.css .fl-layer-drawer
        var _drawer = document.documentElement.className.indexOf('theme-arco') > -1;
        if (_drawer)
            _height = $(window).height();

        var _id = "popup-model";

        var options = {
            id: _id,
            type: 1,
            skin: 'layui-layer-lan' + (_drawer ? ' fl-layer-drawer' : ''),
            offset: _drawer ? 'rt' : 'auto',
            title: title,
            content: holder,
            area: [_width + "px", _height + "px"],
            maxmin: false,
            move: false,
            resize: false,
            zIndex: 3000,
            success: function(layer, index) {

                if (success && typeof (success) == 'function')
                    success();
            },
            cancel: function() {

                if (cancel && typeof (cancel) == 'function')
                    cancel();
            },
            end: function() {

                layer.closeAll("tips");
                if (cancel && typeof (cancel) == 'function')
                    cancel();
            }
        }

        return setTimeout(function() {

            layer.open(options)
        }, 200);
    },
    /**
     * 弹窗 , 内嵌页类型
     * 
     * @param holder 页面容器
     * @param url 地址
     * @param title 标题
     * @param success 成功回调
     * @param cancel 取消回调
     * @param prepare 前置回调
     * @returns 弹窗索引
     */
    popup4page: function(holder, url, title, success, cancel, prepare) {

        if (prepare && typeof (prepare) == 'function')
            prepare();

        var _holder = com.focusPage(holder);

        com.popupPadding(_holder);

        var _rate = 0.8;

        if (utils.isMobile())
            _rate = 1;

        var _width = $(window).width() * _rate;
        var _height = $(window).height() * _rate;

        var _area = [_width + "px", _height + "px"]

        // 新版视觉(html.theme-arco，页面模板 arco)下改为右侧抽屉：宽度不变，贴右、满高，样式见 css/arco.css .fl-layer-drawer
        var _drawer = document.documentElement.className.indexOf('theme-arco') > -1;
        if (_drawer)
            _area = [_width + "px", $(window).height() + "px"];

        var _id = "popup-page";

        var options = {
            id: _id,
            type: 1,
            skin: 'layui-layer-lan' + (_drawer ? ' fl-layer-drawer' : ''),
            offset: _drawer ? 'rt' : 'auto',
            title: title,
            content: _holder,
            area: _area,
            maxmin: false,
            move: false,
            resize: false,
            zIndex: 2500,
            success: function(layer, index) {

                _holder.load(url);
                if (success && typeof (success) == 'function')
                    success();
            },
            cancel: function() {

                if (cancel && typeof (cancel) == 'function')
                    cancel();
            },
            end: function() {

                layer.closeAll("tips");
                if (cancel && typeof (cancel) == 'function')
                    cancel();
                _holder.empty();
            }
        }

        return setTimeout(function() {

            layer.open(options)
        }, 200);
    },
    /**
     * 弹窗 , 单页类型 , 支持打印
     * 
     * @param title 标题
     * @param url 地址
     * @param success 成功回调方法
     * @param cancel 取消回调方法
     * @param isPrint 是否显示打印按钮
     * @returns 弹窗索引
     */
    popup4frame: function(title, url, success, cancel, isPrint) {

        com.popup(title, url, success, cancel, isPrint);
    },
    /**
     * 弹窗 , 图片类型 , 点击容器内图片在页面内查看大图
     *
     * 图片列表在点击时实时读取 , 绑定后新增/删除的图片 , 以及异步回填的OSS预签名地址均有效 ; 可重复调用
     *
     * @param holder 页面容器
     */
    popup4photos: function(holder) {

        var $holder = com.focusPage(holder);

        // 弹窗内容可能被移出当前页签 , 找不到时按全局查找
        if (!$holder.length)
            $holder = $(holder);

        $holder.off("click.photos").on("click.photos", "img", function(e) {

            // 阻止外层锚点跳转 , 同时标记已处理 , 避免全局大图委托重复打开
            e.preventDefault();

            com.viewPhotos($(e.delegateTarget).find("img"), this);
        });
    },
    /**
     * 页面内查看大图 , 优先原图(layer-src) , 多张支持前后切换
     *
     * @param $imgs 图片集合
     * @param current 当前点击的图片元素
     */
    viewPhotos: function($imgs, current) {

        var datas = [], start = 0;

        $imgs.each(function() {

            var $img = $(this);
            var src = $img.attr("layer-src") || $img.attr("src");

            // 加载失败的图片已被showImg隐藏 , 不参与切换
            if (!src || (this !== current && this.style.display == "none"))
                return true;

            if (this === current)
                start = datas.length;

            datas.push({
                "alt": $img.attr("alt") || "",
                "src": src,
                "thumb": $img.attr("src")
            });
        });

        datas.length && layer.photos({
            "photos": {
                "start": start,
                "data": datas
            },
            move: false
        });
    },
    /**
     * 弹窗 , 侧面抽屉类型(右侧滑出)
     *
     * 内容形态与 popup4page 同为内嵌页 , 差异在呈现方式:面板从右侧滑出 ,
     * 保留列表/页面上下文 , 适合详情查看、向导式编辑等场景。
     * 单实例:重复打开自动关闭前一个;ESC / 点蒙板 / 点关闭钮均可关闭。
     *
     * @param url 地址
     * @param title 标题
     * @param success 成功回调(内容加载完成后触发)
     * @param cancel 取消回调(关闭时触发,含手动关闭)
     * @param prepare 前置回调
     * @param width 抽屉宽度 , 数值(px)或 'full'(留 60px 露出列表) , 默认 450
     * @returns 抽屉面板对象 , 可传入 com.closeDrawer 关闭
     */
    popup4drawer: function(url, title, success, cancel, prepare, width) {

        if (prepare && typeof (prepare) == 'function')
            prepare();

        com.closeDrawer();

        if ($("#com-drawer-style").length == 0) {

            $("<style></style>").attr("id", "com-drawer-style").text(
                ".com-drawer-mask{position:fixed;top:0;left:0;right:0;bottom:0;background:rgba(0,0,0,0.3);opacity:0;transition:opacity 0.25s;z-index:4000;}" +
                ".com-drawer-mask.open{opacity:1;}" +
                ".com-drawer-panel{position:fixed;top:0;right:0;bottom:0;background:#fff;box-shadow:-8px 0 24px rgba(0,0,0,0.15);display:flex;flex-direction:column;z-index:4001;transform:translateX(100%);transition:transform 0.25s ease;}" +
                ".com-drawer-panel.open{transform:translateX(0);}" +
                ".com-drawer-header{flex:none;display:flex;align-items:center;justify-content:space-between;padding:14px 16px;border-bottom:1px solid #e8e8e8;}" +
                ".com-drawer-title{font-size:16px;font-weight:500;color:#333;}" +
                ".com-drawer-close{width:24px;height:24px;line-height:22px;text-align:center;border-radius:50%;color:#999;font-size:14px;cursor:pointer;user-select:none;}" +
                ".com-drawer-close:hover{background:rgba(0,0,0,0.06);color:#333;}" +
                ".com-drawer-body{flex:1;overflow-y:auto;padding:12px 16px;}"
            ).appendTo($("head"));
        }

        if (utils.isMobile())
            width = 'full';

        var _maxWidth = $(window).width() - 60;
        var _width = width == 'full' ? _maxWidth : Math.min(parseInt(width) || 450, _maxWidth);

        var _mask = $("<div></div>").addClass("com-drawer-mask").appendTo($("body"));
        var _panel = $("<div></div>").addClass("com-drawer-panel").css("width", _width + "px").appendTo($("body"));
        var _header = $("<div></div>").addClass("com-drawer-header").appendTo(_panel);
        $("<span></span>").addClass("com-drawer-title").text(title || "").appendTo(_header);
        var _close = $("<span></span>").addClass("com-drawer-close").html("&times;").appendTo(_header);
        var _body = $("<div></div>").addClass("com-drawer-body").appendTo(_panel);

        var _closed = false;

        var close = function() {

            if (_closed)
                return;
            _closed = true;

            _mask.removeClass("open");
            _panel.removeClass("open");

            $(document).unbind("keyup.comDrawer");
            $("body").css("overflow", "");

            setTimeout(function() {

                _mask.remove();
                _panel.remove();

                if (cancel && typeof (cancel) == 'function')
                    cancel();
            }, 250);
        };

        _close.click(close);
        _mask.click(close);
        $(document).bind("keyup.comDrawer", function(e) {
            if (e.keyCode == 27) close();
        });

        $("body").css("overflow", "hidden");

        _body.load(url, function(response, status) {

            if (status == "error")
                _body.html('<div class="alert alert-warning">内容加载失败, 请稍后重试</div>');

            if (success && typeof (success) == 'function')
                success();
        });

        setTimeout(function() {

            _mask.addClass("open");
            _panel.addClass("open");
        }, 10);

        return _panel;
    },
    /**
     * 关闭弹窗
     * 
     * @param type 类型为字符串(tips/page) , 类型为对象 , 关闭对象所属的弹窗
     */
    closePopup: function(index) {

        if (index && typeof (index) == "object") {
            layer.close(index.parents(".layui-layer").attr("times"));
        } else if (index && typeof (index) == "string") {
            layer.closeAll(index);
        } else {
            layer.closeAll()
        }
    },
    /**
     * 关闭抽屉弹窗(popup4drawer 创建)
     *
     * @param panel 抽屉面板对象(可传 popup4drawer 的返回值;不传则关闭当前抽屉)
     */
    closeDrawer: function(panel) {

        var _target = (panel && panel.hasClass && panel.hasClass("com-drawer-panel")) ? panel : $(".com-drawer-panel").last();

        if (_target.length == 0)
            return;

        _target.find(".com-drawer-close").trigger("click");
    },
    /**
     * 日志打印信息
     * 
     * @param content 内容
     */
    debug: function(content) {

        (config.logflag && config.logflag > 1) && console.info(content);
    },
    /**
     * 日志打印信息
     * 
     * @param content 内容
     */
    wrong: function(content) {

        (config.logflag && config.logflag > 0) && console.error(content);
    },
    /**
     * 拆分url参数
     * 
     * @param url 地址信息
     */
    splitUrl: function(url) {

        var _url = url == "" || url == undefined || url == null ? location.href : url;

        var result = {};
        var reg = new RegExp('([\?|&])(.+?)=([^&?]*)', 'ig');
        var arr = reg.exec(_url);

        while (arr) {
            result[arr[2]] = arr[3];

            arr = reg.exec(_url);
        }

        return result;
    },
    /**
     * 验证对象是否为null
     * 
     * @param obj 验证对象
     * @param rep 替换对象
     */
    checkNull: function(obj, rep) {

        return obj == null || obj == undefined || obj == "" ? rep : obj;
    },
    /**
     * 获取cookie值
     * 
     * @param name 名称
     * @return cookie值
     */
    getCookie: function(name) {

        var arr, reg = new RegExp("(^| )" + name + "=([^;]*)(;|$)");
        if (arr = document.cookie.match(reg)) {
            return unescape(arr[2]);
        } else {
            return null;
        }
    },
    /**
     * 设置cookie值
     * 
     * @param name 名称
     * @param value 值
     * @param minutes 有效时间 , 分钟为单位
     */
    setCookie: function(name, value, minutes) {

        var expires = "";
        if (minutes) {
            var d = new Date();
            d.setTime(d.getTime() + (minutes * 60 * 1000));
            expires = "expires=" + d.toUTCString();
        }
        document.cookie = name + "=" + value + "; " + expires;
    },
    /**
     * 删除cookie值
     * 
     * @param name 名称
     */
    deleteCookie: function(name) {

        var exp = new Date();
        exp.setTime(exp.getTime() - 1);
        var cval = com.getCookie(name);
        if (cval != null) {
            document.cookie = name + "=" + cval + ";expires=" + exp.toGMTString();
        }
    },
    /**
     * 格式化日期信息 , 格式为yyyy-MM-dd hh:mm:ss
     * 
     * @param name 名称
     */
    dateFormat: function(datetime, format) {

        if (!datetime)
            datetime = new Date();
        if (!format)
            format = "yyyy-MM-dd hh:mm:ss";

        var yyyy = datetime.getFullYear();
        var MM = datetime.getMonth() + 1 < 10 ? "0" + (datetime.getMonth() + 1) : datetime.getMonth() + 1;
        var dd = datetime.getDate() < 10 ? "0" + datetime.getDate() : datetime.getDate();
        var hh = datetime.getHours() < 10 ? "0" + datetime.getHours() : datetime.getHours();
        var mm = datetime.getMinutes() < 10 ? "0" + datetime.getMinutes() : datetime.getMinutes();
        var ss = datetime.getSeconds() < 10 ? "0" + datetime.getSeconds() : datetime.getSeconds();

        format = format.replace("yyyy", yyyy).replace("MM", MM).replace("dd", dd).replace("hh", hh).replace("mm", mm).replace("ss", ss);

        return format;
    },
    /**
     * 当前时间 , 格式为yyyy-MM-dd hh:mm:ss
     * 
     * @param name 名称
     */
    currentTime: function() {

        return com.dateFormat();
    },
    /**
     * 按需加载体积较大的第三方库 , 页面已引入或已加载过则直接使用
     * 
     * 不传 callback 为同步加载 , 返回后即可使用 ; 传 callback 为异步加载 , 完成后回调(是否可用)
     * 
     * @param name 库名称 , 支持: echarts , OSS , html2canvas
     * @param callback 完成回调方法 , 可空
     * @return 当前是否可用
     */
    loadLib: function(name, callback) {

        var libs = {
            "echarts": "assets/altogether/js/echarts.min.js",
            "OSS": "assets/altogether/js/aliyun-oss-sdk.min.js",
            "html2canvas": "assets/altogether/js/html2canvas.js"
        };

        if (!window[name] && libs[name]) {

            $.ajax({
                url: libs[name],
                type: "get",
                dataType: "text",
                cache: true,
                async: !!callback,
                success: function(text) {

                    // 并发加载时只执行一次 ; 屏蔽模块变量 , 保证库注册到 window
                    if (!window[name]) {
                        $.globalEval("(function(define, exports, module) {" + text + "\n}).call(window);");
                    }
                },
                complete: function() {

                    if (!window[name])
                        window.console && console.error && console.error("第三方库加载失败:", name, libs[name]);

                    callback && callback(!!window[name]);
                }
            });

            return !!window[name];
        }

        callback && callback(!!window[name]);

        return !!window[name];
    },
    /**
     * 图标工具方法
     * 
     * echarts 未加载时 , 待接口返回且确为图表类型才加载(数字/表格/排行不需要) , 此时返回 null
     * 
     * @param parentId 图表容器ID
     * @param elementId 图标元素ID
     * @param args 请求参数
     * @param styles 图标元素样式
     */
    charts: function(parentId, elementId, url, args, clazz, styles, theme, excuter) {

        var $parent = com.focusPage("#" + parentId);

        if (!$parent)
            return false;

        styles = styles ? styles : {};
        theme = theme ? theme : "light";

        var $element = $("<div></div>").attr("id", elementId).addClass(clazz).css(styles).appendTo($parent);

        if ($element.length == 0)
            return false;

        var $options = $.extend({}, com.chartdefault);
        var $chart = null;

        // 记录当前尺寸 , 按需加载完成时页签可能已切走(隐藏元素取不到宽高)
        var size = {
            "width": $element.width(),
            "height": $element.height()
        };

        if (window.echarts) {
            $chart = echarts.init($element[0], theme);
            $chart.showLoading();
        }

        com.post(url, args, function(res) {

            $chart && $chart.hideLoading();
            if (excuter && typeof (excuter) == 'function')
                excuter(res, $element);

            if (res.type == "number" || res.type == "table" || res.type == "top")
                return false;

            if ($chart) {
                $chart.setOption($.extend($options, res.option));
                return false;
            }

            com.loadLib("echarts", function(loaded) {

                // 加载失败 , 或等待期间页面已关闭
                if (!loaded || !$.contains(document.documentElement, $element[0]))
                    return false;

                $chart = echarts.init($element[0], theme, $element[0].clientWidth ? {} : size);
                $chart.setOption($.extend($options, res.option));
            });
        }, function(res){
            console.log(res);
        });

        return $chart;
    },
    /**
     * 日期/时间初始化方法
     * 
     * @param container 容器ID
     * @param type 类型 , 支持: year , month , date , time
     * @param range 是否为范围
     */
    datetime: function(container, type, range) {

        if (container && typeof (container) == "object" && container.length)
            container = container;
        else if (container && typeof (container) == "object")
            container = [container];
        else if (container && typeof (container) == "string")
            container = com.focusPage(container);
        else
            return false;

        // 空集合防雷: 空 jQuery/空数组经下方 each 会把 jQuery 对象本身作为 elem 传给 laydate,
        // layui 内部包装对 object 一律按 [obj] 处理, elem[0] 即该对象(无 tagName),
        // 异步 init 的 isInput 抛 "toLocaleLowerCase" TypeError 导致整页脚本中断(2026-11-20 decoration4account 实证)
        if (!container.length)
            return false;

        $(container).attr("readonly", "readonly");

        type = type && typeof (type) == "string" ? ["year", "month", "day", "date", "time"].indexOf(type) != -1 ? type : "date" : "date";
        range = range ? true : false;

        var format = range ? "yyyy/MM/dd" : "yyyy-MM-dd";

        if (type == "year")
            format = "yyyy";
        else if (type == "month")
            format = "MM";
        else if (type == "day") {
            format = "dd";
            type = "date"
        } else if (type == "time")
            format = "HH:mm:ss";

        $.each(container, function(i, e) {

            if (!e || !e.tagName)
                return; // 非元素项(空jQuery包裹项/文本节点等)跳过, 防止 laydate 内部 isInput 崩溃

            laydate.render({
                elem: e,
                type: type,
                range: range,
                format: format,
                zIndex: 4500,
                trigger: "click",
                btns: ["clear", "now", "confirm"]
            });
        });
    },
    /**
     * 上传文件/图片（兼容 OSS 和本地上传）
     *
     * @param {String|Object} container - 上传容器（ID、选择器或jQuery对象）
     * @param {String} title - 按钮标题文本
     * @param {Object} uapi - 自定义上传API对象（可选）
     * @param {String} clazz - 按钮样式类名（可选，默认'btn btn-success'）
     * @param {String} exts - 支持的文件格式（可选，默认'*.jpg;*.jpeg;*.gif;*.png'）
     * @param {Object} args - 请求参数（本地上传的formData或OSS配置参数）
     * @param {Number} limit - 文件数量限制（可选，默认1）
     * @param {Function} success - 成功回调函数(result, file)
     * @param {Function} fail - 失败回调函数(error)
     * @param {Function} complete - 完成回调函数（可选）
     *
     * @example
     * // 本地上传示例
     * com.uploadify('#uploadBtn', '上传图片', null, null, '*.jpg;*.png', {}, 1,
     *     function(result, file) {
     *         console.log('上传成功:', result.uploadPath);
     *     }
     * );
     *
     * // OSS上传示例（需要在config中设置 isAliOss: true）
     * com.uploadify('#uploadBtn', '上传图片', null, null, '*.jpg;*.png', {
     *     accessKeyId: 'xxx',
     *     endpoint: 'oss-cn-hangzhou.aliyuncs.com',
     *     bucket: 'my-bucket',
     *     dir: 'uploads/'
     * }, 1, function(file) {
     *     console.log('上传成功:', file.name);
     * });
     */
    uploadify: function(container, title, uapi, clazz, exts, args, limit, success, fail, complete) {

        // 1. 容器参数处理
        if (container && typeof (container) == "object" && container.length)
            container = container;
        else if (container && typeof (container) == "string")
            container = com.focusPage(container);
        else
            return false;

        // 2. 提取公共配置参数
        var commonConfig = {
            multi: limit && limit > 1 ? true : false,          // 是否批量上传
            queueSizeLimit: limit ? limit : 1,                 // 上传队列限制
            fileTypeExts: exts ? exts : '*.jpg;*.jpeg;*.gif;*.png', // 文件格式限制
            buttonClass: clazz ? clazz : 'btn btn-success',    // 按钮样式
            buttonText: title || '选择文件',                    // 按钮文本
            fileSizeLimit: '5MB',                              // 文件大小限制
            height: '45',                                      // 按钮高度
            fileTypeDesc: '支持的格式:'                         // 文件类型描述
        };

        // 3. 判断上传模式并执行
        if (config.isAliOss) {
            // ==================== OSS 上传模式 ====================
            if (config.uploadMode === 'sts') {
                // STS 临时凭证直传（推荐，凭证隔离、安全）
                com._uploadifySts(container, commonConfig, args, success, fail, complete);
            } else {
                // 旧 Policy 签名直传（并行灰度兼容）
                com._uploadifyOss(container, commonConfig, args, success, fail, complete);
            }
        } else {
            // ==================== 本地上传模式 ====================
            com._uploadifyLocal(container, commonConfig, uapi, exts, args, success, fail, complete);
        }
    },

    /**
     * OSS STS 上传实现（私有方法，推荐）
     *
     * 流程：申请 STS 临时凭证 → 用 ali-oss SDK 浏览器直传（分片+断点续传）。
     * 凭证默认 15 分钟有效，按用户目录隔离（dir 由后端按 userId 生成）。
     *
     * 依赖：assets/altogether/js/aliyun-oss-sdk.min.js（提供全局 OSS 对象，首次初始化时由 loadLib 同步加载）
     * 降级：若 ali-oss SDK 加载失败，自动回退到后端 uploadFile.do 代理上传。
     *
     * @param {Object} container - 上传容器
     * @param {Object} commonConfig - 公共配置
     * @param {Object} ossArgs - 业务级 OSS 参数（可选 dir 覆盖等）
     * @param {Function} success - 成功回调
     * @param {Function} fail - 失败回调
     * @param {Function} complete - 完成回调
     */
    _uploadifySts: function(container, commonConfig, ossArgs, success, fail, complete) {

        // ali-oss SDK 按需加载，加载失败则降级到后端代理上传
        if (!com.loadLib("OSS")) {
            com._uploadifyLocal(container, commonConfig, api.common.uploadOther, commonConfig.fileTypeExts, ossArgs, success, fail, complete);
            return;
        }

        container.html("").Huploadify({
            'auto': true,
            'fileTypeDesc': commonConfig.fileTypeDesc,
            'fileTypeExts': commonConfig.fileTypeExts,
            'fileSizeLimit': commonConfig.fileSizeLimit,
            'height': commonConfig.height,
            'buttonClass': commonConfig.buttonClass,
            'buttonText': commonConfig.buttonText,
            'uploader': "", // 直传模式:置空并配合huploadify的_sendBlob守卫,跳过控件自身POST(huploadify已配对修改)

            // 上传开始：先申请 STS 凭证再直传
            'onUploadStart': function(file) {

                // 定位本文件的队列行(STS直传绕过huploadify自身XHR收尾,进度与行清理需自行接管)
                var $item = container.find('.uploadify-queue-item').filter(function() {
                    return $('.up_filename', this).text() === file.name;
                });

                com.post(api.upgrade.getOssStsToken, {}, function(data) {

                    var sts = data.stsToken;

                    // 用 STS 三元组构建 OSS 客户端
                    var client = new (OSS.Wrapper || OSS)({ // Wrapper为v5写法,v6浏览器包直接用OSS构造器
                        region: sts.region.indexOf('oss-') === 0 ? sts.region : 'oss-' + sts.region, // ali-oss要求带oss-前缀
                        accessKeyId: sts.accessKeyId,
                        accessKeySecret: sts.accessKeySecret,
                        stsToken: sts.securityToken,
                        bucket: sts.bucket
                    });

                    // 对象名：会话目录/日期/uuid.后缀，防冲突
                    var suffix = file.name.substring(file.name.lastIndexOf('.') + 1);
                    var dateStr = new Date().toISOString().slice(0, 10);
                    var uuidStr = 'xxxxxxxxxxxx4xxxyxxxxxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
                        var r = Math.random() * 16 | 0;
                        return (c == 'x' ? r : (r & 0x3 | 0x8)).toString(16);
                    });
                    var objectKey = sts.dir + dateStr + '/' + uuidStr + '.' + suffix;

                    // 分片上传（自动支持大文件与断点续传，单片 5MB）
                    client.multipartUpload(objectKey, file, {
                        partSize: 5 * 1024 * 1024,
                        progress: function(p) {
                            // p 为 0~1,回填huploadify队列行进度条
                            if ($item.length) {
                                $item.find('.uploadify-progress-bar').css('width', (p * 100).toFixed(2) + '%');
                            }
                        }
                    }).then(function(result) {

                        // 行收尾对齐huploadify原生成功流:进度拉满,延迟后整行淡出(含上传/删除按钮)
                        if ($item.length) {
                            $item.find('.uploadify-progress-bar').css('width', '100%');
                            setTimeout(function() {
                                $item.fadeOut();
                            }, 1000); // 对齐huploadify默认removeTimeout
                            container.find('.selectbtn').val(''); // 清空文件选择框,同名文件可重选
                        }

                        // 统一成功响应格式(字段对齐后端uploadImg/uploadOther的resUrl形状,业务回调普遍读data.resUrl;strutsUploadsFileName为老上传响应字段,存量业务仍在消费)
                        var result2 = {
                            errorCode: 0,
                            errorMsg: '上传成功',
                            resUrl: sts.host + '/' + objectKey,
                            uploadPath: sts.host + '/' + objectKey,
                            strutsUploadsFileName: file.name,
                            fileName: file.name,
                            fileSize: file.size,
                            filesize: file.size,
                            fileType: file.type
                        };

                        if (typeof success === 'function')
                            success(result2, file);

                    }).catch(function(err) {

                        com.showAlert(com.error, 'OSS上传失败: ' + (err.message || err.name));

                        if (typeof fail === 'function')
                            fail({
                                errorCode: -1,
                                errorMsg: err.message || err.name || 'OSS上传失败'
                            });
                    });

                }, function(res) {

                    com.showAlert(com.error, '获取STS凭证失败: ' + res.errorMsg);

                    if (typeof fail === 'function')
                        fail(res);
                });
            },

            // 文件选择/校验错误
            'onUploadError': function(file, errorCode) {

                com.showAlert(com.error, '文件选择或验证失败');

                if (typeof fail === 'function')
                    fail({
                        errorCode: errorCode,
                        errorMsg: '文件选择或验证失败',
                        file: file
                    });

                if (typeof complete === 'function')
                    complete();
            }
        });
    },

    /**
     * OSS 上传实现（私有方法）
     *
     * @param {Object} container - 上传容器
     * @param {Object} commonConfig - 公共配置
     * @param {Object} ossArgs - OSS配置参数（accessKeyId, endpoint, bucket, dir）
     * @param {Function} success - 成功回调
     * @param {Function} fail - 失败回调
     * @param {Function} complete - 完成回调
     */
    _uploadifyOss: function(container, commonConfig, ossArgs, success, fail, complete) {

        container.html("").Huploadify({
            'auto': true,
            'fileTypeDesc': commonConfig.fileTypeDesc,
            'fileTypeExts': commonConfig.fileTypeExts,
            'fileSizeLimit': commonConfig.fileSizeLimit,
            'uploader': "", // OSS直传不需要uploader
            'height': commonConfig.height,
            'buttonClass': commonConfig.buttonClass,
            'buttonText': commonConfig.buttonText,

            // OSS上传开始事件
            'onUploadStart': function(file) {

                // 定位本文件的队列行(直传绕过huploadify自身XHR收尾,成功后需自行清理)
                var $item = container.find('.uploadify-queue-item').filter(function() {
                    return $('.up_filename', this).text() === file.name;
                });

                // 步骤1: 获取OSS上传签名
                com.post(api.upgrade.generatePostSignature, {
                    "ossConfig.accessKeyId": ossArgs.accessKeyId,
                    "ossConfig.endpoint": ossArgs.endpoint,
                    "ossConfig.bucket": ossArgs.bucket,
                    "ossConfig.dir": ossArgs.dir
                }, function(data) {

                    var ossConfig = data.ossConfig;

                    // 步骤2: 构建OSS上传表单数据
                    var formData = new FormData();
                    formData.append('policy', ossConfig.policy);
                    formData.append('OSSAccessKeyId', ossConfig.accessKeyId);
                    formData.append('signature', ossConfig.signature);
                    formData.append('key', ossArgs.dir ? ossArgs.dir + file.name : file.name);
                    formData.append('file', file);

                    // 步骤3: 直接上传到OSS
                    $.ajax({
                        url: ossConfig.host,
                        type: 'POST',
                        data: formData,
                        processData: false,
                        contentType: false,
                        timeout: config.uploadTimeout * 1000,
                        success: function(response) {

                            // 行收尾对齐huploadify原生成功流
                            if ($item.length) {
                                $item.find('.uploadify-progress-bar').css('width', '100%');
                                setTimeout(function() {
                                    $item.fadeOut();
                                }, 1000);
                                container.find('.selectbtn').val('');
                            }

                            // 构建成功响应对象（统一格式,字段对齐后端resUrl形状;strutsUploadsFileName为老上传响应字段,存量业务仍在消费）
                            var result = {
                                errorCode: 0,
                                errorMsg: '上传成功',
                                resUrl: ossConfig.host + '/' + (ossArgs.dir ? ossArgs.dir + file.name : file.name),
                                uploadPath: ossConfig.host + '/' + (ossArgs.dir ? ossArgs.dir + file.name : file.name),
                                strutsUploadsFileName: file.name,
                                fileName: file.name,
                                fileSize: file.size,
                                filesize: file.size,
                                fileType: file.type
                            };

                            if (typeof success === 'function')
                                success(result, file);
                        },
                        error: function(xhr, status, errorThrown) {

                            com.showAlert(com.error, "OSS上传失败: " + (errorThrown || status));

                            if (typeof (fail) == "function")
                                fail({
                                    errorCode: xhr.status || -1,
                                    errorMsg: errorThrown || status || 'OSS上传失败',
                                    xhr: xhr
                                });
                        }
                    });
                }, function(res) {
                    // 获取签名失败
                    com.showAlert(com.error, "获取OSS签名失败: " + res.errorMsg);
                    if (typeof (fail) == "function")
                        fail(res);
                });
            },

            // OSS上传错误事件
            'onUploadError': function(file, errorCode) {

                com.showAlert(com.error, "文件选择或验证失败");

                if (typeof (fail) == "function")
                    fail({
                        errorCode: errorCode,
                        errorMsg: '文件选择或验证失败',
                        file: file
                    });

                if (typeof (complete) == "function")
                    complete();
            }
        });
    },

    /**
     * 本地上传实现（私有方法）
     *
     * @param {Object} container - 上传容器
     * @param {Object} commonConfig - 公共配置
     * @param {Object} uapi - 自定义上传API
     * @param {String} exts - 文件扩展名
     * @param {Object} formData - 表单附加数据
     * @param {Function} success - 成功回调
     * @param {Function} fail - 失败回调
     * @param {Function} complete - 完成回调
     */
    _uploadifyLocal: function(container, commonConfig, uapi, exts, formData, success, fail, complete) {

        // 构建上传URL
        var uploadUrl = config.media + (uapi ? uapi.url :
            (exts && exts.indexOf('jpg') == -1 ? api.common.uploadOther.url : api.common.uploadImg.url));

        container.html("").Huploadify({
            'debug': false,                              // 关闭调试模式
            'auto': true,                                // 自动上传
            'successTimeout': config.uploadTimeout,      // 超时时间（秒）
            'formData': $.extend({}, formData, { 'authentication': params.authentication }), // 附带的表单数据(含认证: 上传域与media域跨域, cookie 不可达, 2026-12-06 上传口加固)
            'multi': commonConfig.multi,                 // 是否批量上传
            'buttonClass': commonConfig.buttonClass,     // 按钮样式
            'buttonText': commonConfig.buttonText,       // 按钮文本
            'overrideEvents': ['onDialogClose'],         // 不执行默认的onSelect事件
            'fileObjName': 'strutsUploads',              // 服务器端文件对象名称
            'uploader': uploadUrl,                       // 上传处理URL
            'height': commonConfig.height,               // 按钮高度
            'fileTypeDesc': commonConfig.fileTypeDesc,   // 文件类型描述
            'fileTypeExts': commonConfig.fileTypeExts,   // 允许的文件后缀
            'fileSizeLimit': commonConfig.fileSizeLimit, // 文件大小限制
            'queueSizeLimit': commonConfig.queueSizeLimit, // 上传队列限制

            // 本地上传成功事件
            'onUploadSuccess': function(file, data) {

                var result = JSON.parse(data);

                if (result.errorCode == 0) {
                    // 上传成功
                    if (typeof (success) == "function")
                        success(result, file);
                } else {
                    // 上传失败（服务器返回错误）
                    com.showAlert(com.error, "上传失败: " + result.errorMsg);

                    if (typeof (fail) == "function")
                        fail(result);
                }
            },

            // 上传队列完成事件
            'onQueueComplete': function() {

                if (typeof (complete) == "function")
                    complete();
            },

            // 上传错误事件
            'onUploadError': function(file, errorCode, errorMsg) {

                com.showAlert(com.error, "上传出错: " + (errorMsg || errorCode));

                if (typeof (fail) == "function")
                    fail({
                        errorCode: errorCode,
                        errorMsg: errorMsg || '上传失败',
                        file: file
                    });
            }
        });
    },
    /**
     * 上传文件/图片
     * 
     * @param content 文件内容
     * @param name 名称
     * @param fileargs 文件请求参数名
     * @param args 请求参数
     * @param success 成功回调
     * @param fail 失败回调
     * @param complete 完成回调
     */
    upload: function(content, name, fileargs, args, success, fail, complete) {

        var url = config.media + (uapi ? uapi.url : exts.indexOf('jpg') == -1 ? api.common.uploadOther.url : api.common.uploadImg.url);

        var arr = content.split(','), mime = arr[0].match(/:(.*?);/)[1], bstr = atob(arr[1]), n = bstr.length, u8arr = new Uint8Array(n);
        while (n--) {
            u8arr[n] = bstr.charCodeAt(n);
        }
        var file = new File([u8arr], name, {
            type: mime
        });

        var formData = new FormData();
        formData.append(fileargs, file);

        $.ajax({
            url: url,
            type: "POST",
            data: formData,
            processData: false,
            contentType: false,
        }).success(function(result) {

            if (success && typeof success == 'function')
                success(result);
        }).error(function(error) {

            if (fail && typeof fail == 'function')
                fail(error);
        }).complete(function(info) {

            if (complete && typeof complete == 'function')
                complete(info);
        });
    },
    /**
     * 
     * @param url
     * @param name
     */
    download: function(url, name) {

        var xhr = new XMLHttpRequest();
        xhr.open('GET', url, true);
        xhr.responseType = "blob";
        xhr.onload = function() {

            if (xhr.status === 200) {

                var blob = xhr.response;
                var link = document.createElement('a');
                var body = document.querySelector('body');

                link.href = window.URL.createObjectURL(blob);
                link.download = name;
                link.style.display = 'none';

                body.appendChild(link);
                link.click();
                body.removeChild(link);
            }

            xhr = null;
        }
        xhr.send();

    },
    /**
     * 获取对象中属性
     * 
     * @param o 对象
     * @param props 属性 , 可以为字符串或数组
     * @param flag 拆分属性分隔标识
     * @param callback 回调方法
     */
    getProp: function(o, props, flag, callback) {

        if (!props)
            callback(o);

        if (typeof props == 'string')
            props = props.split(flag);

        var prop = props.shift();

        if (props.length == 0) {
            callback(o[prop]);
        } else if ($.isArray(o[prop])) {
            $.each(o[prop], function(i, v) {

                com.getProp(v, $.extend([], props), flag, callback);
            });
        } else {
            com.getProp(o[prop], props, flag, callback);
        }
    },

    /**
     * 字符串格式化
     * 
     * @param content
     * @param args
     * @returns
     */
    format: function(content, args) {

        var result = content;

        for ( var key in args) {
            var value = args[key];
            if (undefined != value) {
                result = result.replace(new RegExp("{" + key + "}", "g"), value);
            }
        }

        return result;
    },

    initForm: function(container, title, forms, btns, prop, show, post, hide) {

        if (container && typeof (container) == "object" && container.length)
            container = container;
        else if (container && typeof (container) == "object")
            container = [container];
        else if (container && typeof (container) == "string")
            container = com.focusPage(!/\W+/.test(container) ? '#' + container : container);
        else
            return false;

        if (prop && typeof (prop) === 'function')
            prop();

        container.addClass("modal fade");

        var dialog = $("<div>").addClass("modal-dialog").appendTo(container);
        var content = $("<div>").addClass("modal-content").appendTo(dialog);
        var header = $("<div>").addClass("modal-header").appendTo(content);

        $("<span>").addClass("close").html("×").attr("data-dismiss", "modal").appendTo(header);
        $("<h4>").addClass("modal-title").html(title).appendTo(header);

        var body = $("<div>").addClass("modal-body").appendTo(content);
        var hform = $("<form>").addClass("form-horizontal").appendTo(body);

        $.each(forms, function(i, v) {

            var group = $("<div>").addClass("form-group").appendTo(hform);

            if (v.type == "div") {
                $("<div>").addClass(v.clazz).attr("id", v.id).appendTo(group);
            } else {

                var $input = null;

                if (v.type == "select")
                    $input = $("<select>");
                else if (v.type == "switch")
                    $input = $("<input>").attr("type", "checkbox").addClass("ace ace-switch ace-switch-5");
                else
                    $input = $("<input>").attr("type", v.type);

                $("<label>").addClass("col-md-3 control-label no-padding-right " + (v.validator.indexOf("v_require") != -1 ? "orange" : "")).text(v.name).appendTo(group);

                var inputCont = $("<div>").addClass("col-md-9").appendTo(group);
                $input.addClass("col-md-7").addClass(v.validator).addClass(v.clazz).attr("id", v.id).appendTo(inputCont);

                if (v.type == "switch")
                    inputCont.append($("<div>").addClass("lbl " + v.clazz));
            }

        });

        var footer = $("<div>").addClass("modal-footer").appendTo(content);

        $.each(btns, function(i, v) {

            $("<button>").addClass("btn btn-default").addClass(v.clazz).attr("id", v.id).text(v.name).appendTo(footer);
        });

        $("<button>").attr("data-dismiss", "modal").addClass("btn btn-default").text("取消").appendTo(footer);

        if (prop && typeof (prop) === 'function')
            prop();

        return container;
    }

};

(function($) {

    /**
     * 判断数组中是否包含某元素
     * 
     * @param value 判断元素
     * @param defaults 默认值
     * @return 如果存在返回判断元素 , 否则返回默认值
     */
    Array.prototype.contains = function(value, defaults) {

        return $.inArray(value, this) != -1 ? value : defaults;
    };
    /**
     * 拆分数组 , 数组元素为规律对象 , 利用元素中key和value值返回对象结构
     * 
     * @param key 数组元素key值
     * @param value 数组元素value值
     * @returns 对象结构
     */
    Array.prototype.split = function(key, value) {

        var _pack = {};
        $.each(this, function(i, v) {

            _pack[v[key]] = v[value];
        });
        return _pack;
    };
    /**
     * 字符串格式化
     * 
     * @param args 格式化参数值
     * @returns 字符串
     */
    String.prototype.format = function(args) {

        var result = this;

        if (arguments.length < 1) {
            return result;
        }

        var data = arguments; // 如果模板参数是数组

        if (arguments.length == 1 && typeof (args) == "object") {
            // 如果模板参数是对象
            data = args;
        }

        for ( var key in data) {
            var value = data[key];
            if (undefined != value) {
                result = result.replace("{" + key + "}", value);
            }
        }
        return result;
    }
    /**
     * 面包屑显示
     * 
     * @param icon 图标 , 开始位置显示
     * @param items 面包屑元素列表
     */
    $.breadcrumb = function(icon, items) {

        $('.breadcrumb').empty();

        if (!$.isArray(items))
            return false;

        $.each(items, function(k, o) {

            $('.breadcrumb').append($('<li class="nav' + (k + 1) + '"></li>').append(k == 0 ? '<i class="fa fa-fw ' + icon + '"></i>&nbsp;&nbsp;&nbsp;' + o : o, '&nbsp;&nbsp;'));
        });
    }
    /**
     * 显示帮助文档
     * 
     * @param container 显示帮助按钮的块级元素 (必须传入标识符, 例如: (".breadcrumb")符号不可省略)
     * @param key 显示帮助文档的内容关键词 , 与help.json中key值至少相同一个 例: $.showHelp(".breadcrumb", "decoration-create") 执行: 从help.json中获取key为"decoration-create"的数据, 将在标识为".breadcrumb"的元素之后显示帮助按钮并在点击帮助按钮后显示帮助信息
     */
    $.showHelp = function(container, key) {

        var addHelpBtn = function(v) {

            $(container).append($('<span class="badge badge-purple">帮助</span>').on("click", function() {

                layer.open({
                    type: 1,
                    title: v.title,
                    area: ["40%", ($(window).height() * 0.84 < 750 ? $(window).height() * 0.84 : 750) + "px"],
                    maxmin: false,
                    move: false,
                    zIndex: 5000,
                    content: '<div class="help-content">' + showHelpInfo(v.content) + '</div>'
                });
            }).css({
                "cursor": "pointer",
                "line-height": "18px"
            }));
            var showHelpInfo = function(content) {

                var container = $('<div></div>');
                if ($.isArray(content)) {
                    $.each(content, function(i, o) {

                        if ($.isPlainObject(o)) {
                            $.each(o, function(k, e) {

                                if (k == 'title')
                                    container.append($('<h3>' + e + '</h3>'));
                                if (k == 'content')
                                    container.append($('<div>' + e + '</div>'));
                                if (k == 'img')
                                    container.append($('<image src="' + e + '"></image>'));
                                if (k == 'p') {
                                    if ($.isArray(e)) {
                                        $.each(e, function(pi, p) {

                                            container.append($('<p>' + p + '</p>'));
                                        });
                                    } else {
                                        container.append($('<p>' + e + '</p>'));
                                    }
                                }
                            })
                        } else {
                            container.append($('<div>' + o + '</div>'))
                        }
                    })
                } else {
                    container.append($('<div>' + content + '</div>'))
                }
                return container.html();
            }
        };

        var getHelpInfo = function(res) {

            var _help = res[key];

            if (!_help)
                return false;

            if (!_help.hasOwnProperty("title")) {
                getHelpInfo(_help)
            } else {
                addHelpBtn(_help)
            }
        };

        com.post(api.ds.help, {}, function(res) {

            getHelpInfo(res);
        });
    }

    /**
     * 页面表头信息
     * 
     * @param title 标题
     * @parma detail 详细信息
     */
    $.fn.statement = function(title, detail) {

        return $(this).prepend("<div class='page-header'><h1>" + title + "<small><i class='icon-double-angle-right'></i> " + detail + "</small></h1></div>");
    }

    /**
     * select标签绑定数据
     *
     * @param data 绑定数据
     * @param key 数据项key值
     * @param value 数据项value值
     * @param all 全部选项标识
     * @param callback 回调方法 ,
     * @param other 其他属性
     * @return select标签对象
     */
    $.fn.bindData = function(data, key, value, all, callback, other) {

        var $this = this;

        if ($this[0] == undefined || $this[0].nodeName.toLowerCase() != "select" || data == undefined) {
            console.log("该控件无法绑定列表数据");
            return $this;
        }

        $this.empty();

        var optionHTML = "";

        if (all) {
            $("<option value=''>" + (typeof all == "string" ? all : "全部") + "</option>").appendTo($this);
        }

        for ( var i = 0; i < data.length; i++) {

            var item = data[i];

            if (typeof item == 'object') {
                var _o = other ? "other='" + item[other] + "'" : "";
                $("<option value='" + item[key] + "'" + _o + ">" + item[value] + "</option>").appendTo($this);
            } else {
                $("<option value='" + item + "' multikey='multikey'>" + item + "</option>").appendTo($this);
            }
        }

        if (callback)
            callback();

        return $this;
    }
    /**
     * 开关switch样式初始化
     * 
     * @param clazz 样式 , 显示内容 , 需要提前定义
     */
    $.fn.switchBtn = function(clazz) {

        var $this = $(this);

        if ($this.attr("type") != "checkbox")
            return false;

        $this.addClass('ace ace-switch ace-switch-5').after("<span class='lbl " + clazz || "" + "'></span>");

        return $this;
    };

    /**
     * 绑定点击事件 , 按钮增加加载效果
     * 
     * @param callback 点击事件执行内容
     * @param delayTime 延迟事件
     */
    $.fn.bindClick = function(callback, delayTime) {

        var dfd = $.Deferred();

        var that = this;

        that.click(function() {

            that.button('loading');

            callback();

            setTimeout(function() {

                that.button('reset')
            }, typeof (delayTime) == "number" ? delayTime : 1000);
        });

        return dfd.promise();
    };

    // 加载错误码映射表(i18n/error-{lang}.json),供 post 的 else 分支查表展示
    // 同步加载,确保 com.post 调用前就绪;加载失败不影响功能(fallback 后端 errorMsg)
    // 国际化:按 config.lang 选文件(cn/en/zh-TW...),默认 cn
    try {
        var _lang = (config.lang || 'cn').replace('-', '_');
        $.ajax({
            url: 'js/i18n/error-' + _lang + '.json',
            dataType: 'json',
            async: false,
            cache: true,
            success: function(data) {
                com.errorMap = data || {};
            }
        });
    } catch (e) {
        com.errorMap = {};
    }

})(jQuery);

// 大图查看统一接管(框架级): 图片锚点内嵌img时, 点击在当前页面内弹层查看原图(layer-src), 不跳转、不开新标签页
// 覆盖未调用com.popup4photos的页面; 已由popup4photos处理的点击(isDefaultPrevented)不重复打开
// 无内嵌img的锚点(如删除按钮)直接放行,不影响原有逻辑
$(document).on("click", "a.cboxElement, a[data-rel='colorbox']", function(e) {

    if (e.isDefaultPrevented()) return;

    var $img = $(this).find("img").first();

    if (!$img.length) return;

    e.preventDefault();

    // 同一图片墙(ul)内的图片可前后切换, 否则只看当前图片
    var $imgs = $(this).closest("ul").find("a.cboxElement img, a[data-rel='colorbox'] img");

    com.viewPhotos($imgs.index($img) != -1 ? $imgs : $img, $img[0]);
});

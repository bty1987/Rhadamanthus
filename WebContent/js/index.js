$(function() {

    Api().init('js/api/');
    Validator().init();
    Printer().init();

    var interval = null;

    params.authentication = window.authentication;
    params.loginTime = window.loginTime;

    if (!config.intranet)
        config.communion = window.communion;

    function initUserPrefer(userPrefers) {

        params.user = params.user || {};
        params.user.prefer = params.user.prefer || {};

        $.each(userPrefers || [], function(i, v) {

            params.user.prefer[v.module] = params.user.prefer[v.module] || {};
            params.user.prefer[v.module][v.page] = params.user.prefer[v.module][v.page] || {};
            params.user.prefer[v.module][v.page][v.pkey] = v.pvalue;
        });
    }

    function loadUserPrefers() {

        params.user = params.user || (params.userInfo && params.userInfo.user ? params.userInfo.user : {});
        params.user.prefer = {};

        if (!api.personel || !api.personel.queryUserPrefers)
            return false;

        com.post(api.personel.queryUserPrefers, {
            "userPrefer.module": "searcher"
        }, function(res) {

            initUserPrefer(res.userPrefers);
        }, null, false);

        // i18n:拉取 module=index 的偏好(含 lang / templateStyle),与 searcher 偏好并存
        // lang 优先级:localStorage(运行时切换同步写入) > userprefer(跨设备同步)
        // 注意:userprefer 落库是异步的,刚切换后可能滞后,所以 localStorage 优先
        com.post(api.personel.queryUserPrefers, {
            "userPrefer.module": "index"
        }, function(res) {

            initUserPrefer(res.userPrefers);

            if (window.i18n) {
                // ① localStorage 的 lang(运行时切换同步写入,最权威)
                var localLang = null;
                try { localLang = localStorage.getItem('rhada.lang'); } catch (e) {}
                // ② userprefer 的 lang(跨设备同步源)
                var serverLang = (params.user.prefer.index
                    && params.user.prefer.index.global
                    && params.user.prefer.index.global.lang) ? params.user.prefer.index.global.lang : null;

                // 优先用 localStorage,其次 userprefer
                var finalLang = localLang || serverLang;
                if (finalLang && finalLang !== i18n.lang) {
                    i18n.setLang(finalLang, {
                        silent: true,        // 不回写 localStorage(避免循环)
                        persist: false,      // 不再回写 userprefer
                        applyRoot: $('body') // 全局 apply
                    });
                }
            }
        }, null, false);
    }

    /**
     * i18n 主框架初始化:apply 当前语言到全局顶栏/导航静态文本
     * 语言切换 UI 已移至个人资料页(userProfile),此处仅负责应用偏好语言
     * 由 queryUserForSelfByUserId 回调中(用户偏好拉完后)调用一次
     */
    function initI18n() {

        if (!window.i18n) return;

        // 应用当前语言到全局(顶栏/导航/页面静态文本)
        i18n.apply($('body'));
    }

    com.post(api.personel.queryUserForSelfByUserId, {}, function(res) {

        params.userInfo = res.userInfo;
        params.user = res.userInfo.user;
        params.user.prefer = {};

        loadUserPrefers();

        // i18n:用户偏好(含 lang)拉完后,apply 全局
        initI18n();

        if (parent.window.isPC && (res.userInfo.user.extranet & 16) != 16) {
            alert(i18n.t('msg.noPermission'));
            nwRestart();
        }

        if (!parent.window.isPC && (res.userInfo.user.extranet & 8) != 8) {
            alert(i18n.t('msg.noPermission'));
            window.location.href = '/';
        }

        if (!config.intranet) {
            com.post(api.system.queryServer, {
                "user.userId": res.userInfo.user.userId
            }, function(res) {

                $.each(res.servers, function(i, v) {

                    config[v.name] = v.host;
                });
            }, null, false);
        }

        Constant().init();

        Condition = Condition(api);
        Condition.init('js/condition/');

        // 单点登录:平台状态校验(强制升级/停用等)
        com._post_(api.home.library, {
            "api": "system.login.upgrade",
            "userId": params.userInfo.user.userId,
        }, function(res) {

            if (res.code != 0) {
                alert(res.msg);

                window.onbeforeunload = null;
                serverLogout();
                com.deleteCookie("authentication");

                if (parent.window.isPC) {
                    nwRestart();
                } else {
                    window.location.href = '/';
                }
            }
        }, null, false);

        // 单点登录:登记当前会话loginTime
        com._post_(api.home.library, {
            "userId": params.userInfo.user.userId,
            "loginTime": window.loginTime,
            "redis": 0,
            "api": "system.login.login"
        });

        // 单点登录:心跳轮询,loginTime被刷新(别处登录)则强制下线
        interval = setInterval(function() {

            com._post_(api.home.library, {
                "userId": params.userInfo.user.userId,
                "redis": 0,
                "api": "system.login.index",
                "loginTime": window.loginTime
            }, function(res) {

                if (res.code != 0) {
                    alert('登录超时,请重新登录.');

                    window.onbeforeunload = null;
                    serverLogout();
                    com.deleteCookie("authentication");

                    if (parent.window.isPC) {
                        nwRestart();
                    } else {
                        window.location.href = '/';
                    }
                }
            })
        }, config.singlePointTime);

        $(".user-info-dropmenu .user-name").text(res.userInfo.user.currentName);
        $(".user-info-dropmenu #userId").text(res.userInfo.user.currentName);
        $(".user-name").text(res.userInfo.user.currentName);

        $("#userInfoId").text(res.userInfo.user.currentName);
        $("#userLeftId").text(res.userInfo.user.currentName);

        window.userLockName = res.userInfo.user.currentName;
        window.userLockPhoto = res.userInfo.user.userPhoto;

        com.showImg($("#userImg"), res.userInfo.user.userPhoto, 30, 30, '');
        com.showImg($("#userImgleft"), res.userInfo.user.userPhoto, 30, 30, '');
        com.showImg($("#userImgtop"), res.userInfo.user.userPhoto, 60, 60, '');

        setWatermark(res.userInfo.user.currentName, res.userInfo.user.userId);

        com.post(api.system.queryCompanyByCid, {
            "company.cid": res.userInfo.user.companys
        }, function(data) {

            params.company = data.company;
            $(".companyinfo .companyName").text(data.company.name);
        });

    }, function(res) {

        if (parent.window.isPC) {
            nwRestart();
        } else {
            window.location.href = '/';
        }
    }, false);

    com.post(api.system.queryModuleForLogin, {
        "module.system": 1
    }, createMenu);

    $(".nav-search .nav-search-input").keyup(function() {

        com.focusPage(".marksearch").removeClass("marksearch");

        var data = $(this).val();

        if (data != "") {
            var elements = com.focusPage(":contains('" + data + "')");
            $.each(elements, function(i, e) {

                var _e = $(e);
                if (_e.children().length == 0) {
                    console.log(_e)
                    _e.addClass('marksearch');
                }
            });
        }
    }).keypress(function(event) {

        if (event.keyCode == 13)
            return false;
    });

    $("#versionName").text(parent.window.isPC ? "(PC)" : "(WEB)");
    $("#versionCode").text(config.versionCode);

    $(".userProfile").attr("href", api.index.userProfile.url + "?timestamp=" + new Date().getTime());
    $(".userProfile").data("level", 1);

    $(".changePassword").attr("href", api.index.changePasswordIndex.url + "?timestamp=" + new Date().getTime());
    $(".changePassword").data("level", 1);

    $(".messageList").attr("href", api.index.messageIndex.url + "?timestamp=" + new Date().getTime());
    $(".messageList").data("level", 1);

    function getTemplateUrl(template) {

        var templates = config.templates || {};
        var target = templates[template] || templates[config.defaultTemplate || "ace"];

        return target ? target.url : "index.html";
    }

    function getTemplateLocal() {

        var template = null;

        try {
            template = window.localStorage && window.localStorage.getItem("fl_template");
        } catch (e) {
        }

        if (!template) {
            var cookies = document.cookie.split(";");

            for (var i = 0; i < cookies.length; i++) {
                var cookie = cookies[i].replace(/^\s+|\s+$/g, "");

                if (cookie.indexOf("templateStyle=") == 0) {
                    template = cookie.substring("templateStyle=".length);
                    break;
                }
            }
        }

        return config.templates && config.templates[template] ? template : null;
    }

    function saveTemplateLocal(template) {

        try {
            window.localStorage && window.localStorage.setItem("fl_template", template);
        } catch (e) {
        }

        com.setCookie("templateStyle", template, config.timeout);
    }

    function getHomeUrl() {

        return window.templateStyle == "dark" ? "home-dark.html" : "home-antv.html";
    }

    function loadIndexPrefer() {

        if (!api.personel || !api.personel.queryUserPrefers) {
            return false;
        }

        var localTemplate = getTemplateLocal();
        var remoteTemplate = null;

        com.post(api.personel.queryUserPrefers, {
            "userPrefer.module": "index"
        }, function(res) {

            initUserPrefer(res.userPrefers);

            $.each(res.userPrefers || [], function(i, v) {

                if (v.page == "global" && v.pkey == "templateStyle" && config.templates && config.templates[v.pvalue]) {
                    remoteTemplate = v.pvalue;
                    params.templateStyle = remoteTemplate;
                    return false;
                }
            });
        }, null, false);

        if (!localTemplate && remoteTemplate && remoteTemplate != window.templateStyle) {
            saveTemplateLocal(remoteTemplate);

            isF5 = true;
            window.location.href = getTemplateUrl(remoteTemplate) + "?timestamp=" + new Date().getTime();

            return true;
        }

        return false;
    }

    if (loadIndexPrefer()) {
        return false;
    }

    if (utils.isMobile()) {
        $("#faqInfo").parent().hide();
        $("#versionInfo").parent().hide();
    }

    params.userCompany = window.userCompany;

    com.post(api.personel.queryUserCompany, {
        "user.uid": params.userInfo.user.uid
    }, function(res) {

        var companysel = $('#companysel').html("");
        var moreCompany = $("#moreCompanyList").html("");

        var companyGroup = null;
        var companys = [];
        var index = 5; // 下拉默认显示五项 , 公司数量超过五个时第五项显示更多公司
        var companyIndex = res.userCompanys.length > index ? index - 1 : index;

        $.each(res.userCompanys, function(i, v) {

            if (i % 3 == 0)
                companyGroup = $("<div></div>").addClass("form-group").appendTo(moreCompany);

            var $btn = $("<button></button>").addClass("btn btn-link col-md-4").text(v.company.name).appendTo(companyGroup);

            $btn.click(function() {

                return changeCompany(v.company);
            });

            if (i < companyIndex) {

                var $li = $('<li></li>').appendTo(companysel);
                var $a = $('<a></a>').attr('data-cid', v.company.cid).text(v.company.name).appendTo($li);

                $a.click(function(e) {

                    return changeCompany(v.company);
                });
            }

            companys.push(v.company);
        });

        if (res.userCompanys.length > index) {

            var $di = $('<li class="divider"></li>').appendTo(companysel);
            var $li = $('<li></li>').appendTo(companysel);
            var $a = $('<a></a>').text("更多公司").appendTo($li);

            $a.click(function(e) {

                com.popup4model($('#layerCompany'), '切换公司');
            });
        }

        com.selectTypeahead($('#typeaheadCompany'), companys, "cid", "name", function(list, k, v) {

            changeCompany({
                "cid": k
            });
        });
    }, null, false);

    function changeCompany(company) {

        var companysel = $('#companysel');

        params.selectCaching = {};

        com.post(api.common.changeAuthCode, {
            "company": company.cid
        }, function(res) {

            for ( var key in params) {
                if (key.indexOf("PostData") != -1) {
                    params[key] = null;
                }
            }
            params.authentication = res.authentication;
            window.authentication = res.authentication;

            loadUserPrefers();

            com.post(api.system.queryCompanyByCid, {
                "company.cid": company.cid
            }, function(res) {

                params.company = res.company;
                $(".companyinfo .companyName").text(res.company.name)
            }, null, false);

            com.switchPage(api.index.homeIndex.url, true);

            // 切换公司后 目录所有菜单收起
            foldMenu();

            companysel.parent().removeClass("open");

            com.closePopup();

            Constant().init();

        }, null, false);

        return false;
    }

    $.breadcrumb('icon-home', ['首页']);
    
    function getCookie(name) {
        const nameEncoded = encodeURIComponent(name);
        const cookieString = `; ${document.cookie}`;
        const parts = cookieString.split(`; ${nameEncoded}=`);
        
        if (parts.length === 2) {
            return decodeURIComponent(parts.pop().split(';').shift());
        }
        
        return null;
    }

    // 服务端退出: 吊销当前 T1- 令牌 + 服务端删除 HttpOnly 会话 Cookie(前端 JS 删不掉 HttpOnly Cookie)
    // 同步请求, 确保跳转/重启前完成; 失败不阻断退出流程
    function serverLogout() {
        try {
            $.ajax({
                url: config.server + api.common.logout.url,
                data: {"authentication": params.authentication},
                type: "post",
                dataType: "json",
                async: false
            });
        } catch (e) {
        }
    }

    $("#logout").on("click", function(e) {

        serverLogout();

        if(config.oss){
            $.ajax({
                url: config.server + '/logoutAuthCode.do',
                data: {"userId": params.userInfo.user.userId, "osstoken": getCookie('osstoken'), "domain": config.server},
                type: "post",
                dataType: "json",
                async: false,
                success: function (res) {
                    clearCookiesByDomain(config.server);
                    clearCookiesByDomain("fanglin.vip");
                }
            });
        }

        if (parent.window.isPC) {
            // PC 退出必须清残留凭证 Cookie(2026-12-08 实锤): webview 残留受限令牌 → 登录页 QRCode.do
            // 等接口被拦截器 110022 拦截 → 钉钉/微信二维码不显示; web 路径走 com.deleteCookie, PC 此前遗漏
            com.deleteCookie("authentication");
            com.deleteCookie("loginTime");
            nwRestart();
        } else {
            com.deleteCookie("authentication");
            window.location.href = '/';
        }
    });
    
    function clearCookiesByDomain(domain) {
        var cookies = document.cookie.split("; ");
        for (var i = 0; i < cookies.length; i++) {
            var cookie = cookies[i];
            var domainIndex = cookie.indexOf("domain=");
            if (domainIndex > -1 && cookie.substr(domainIndex + 7).indexOf(domain) === 0) {
                document.cookie = cookie.split("=")[0] + "=; expires=Thu, 01 Jan 1970 00:00:00 UTC; path=/;domain=" + domain;
            }
        }
    }

    $("a.userProfile").attr({
        "mid": "userProfileTab",
        "menuText": "个人资料",
        "icon": "icon-user"
    }).on("click", function(e) {

        var $this = $(this);

        foldMenu();
        navControl($this);

        com.loadPage($this.attr("href"), $this);

        $.breadcrumb('icon-user', ['个人资料']);

        return false;
    });

    $("a.changePassword").attr({
        "mid": "changePasswordTab",
        "menuText": "修改密码",
        "icon": "icon-cog"
    }).on("click", function(e) {

        var $this = $(this);

        foldMenu();
        navControl($this);

        com.loadPage($this.attr("href"), $this);

        $.breadcrumb('icon-cog', ['修改密码']);

        return false;
    });

    $("#indexBtn").attr({
        "mid": "homePage",
        "menuText": "首页"
    }).on("click", function(e) {

        foldMenu();

        com.loadPage(getHomeUrl(), $(this));

        $.breadcrumb('icon-home', ['首页']);

        return false;
    });

    $(".messageList").attr({
        "mid": "messageListTab",
        "menuText": "消息查看",
        "icon": "icon-envelope"
    }).on("click", function(e) {

        var $this = $(this);

        foldMenu();
        navControl($this);

        com.loadPage($this.attr("href"), $this);

        $.breadcrumb('icon-envelope', ['消息查看']);

        return false;
    });

    $("#versionInfo").attr({
        "mid": "versionInfoTab",
        "menuText": "版本",
        "icon": "icon-bookmark"
    }).on("click", function(e) {

        var $this = $(this);

        foldMenu();

        com.loadPage(api.index.versionIndex.url, $(this));

        $.breadcrumb('icon-bookmark', ['版本']);

        return false;
    });

    $("#faqInfo").attr({
        "mid": "faqInfoTab",
        "menuText": "帮助",
        "icon": "icon-key"
    }).on("click", function(e) {

        foldMenu();

        com.loadPage(api.index.faqIndex.url, $(this));

        $.breadcrumb('icon-bookmark', ['帮助']);

        return false;
    });

    $("#userLock").on("click", function(i) {

        doLocking();
    });

    $("button.userProfile").attr({
        "mid": "userProfileTab",
        "menuText": "个人资料",
        "icon": "icon-cogs"
    }).on("click", function(e) {

        var $this = $(this);

        foldMenu();
        navControl($this);

        com.loadPage($this.attr("href"), $this);

        $.breadcrumb('icon-user', ['个人资料']);

        return false;
    });

    $("button.changePassword").attr({
        "mid": "changePasswordTab",
        "menuText": "修改密码",
        "icon": "icon-user"
    }).on("click", function(e) {

        var $this = $(this);

        foldMenu();
        navControl($this);

        com.loadPage($this.attr("href"), $this);

        $.breadcrumb('icon-cog', ['修改密码']);

        return false;
    });

    $("#btn-scroll-fame").attr({
        "mid": "famewall",
        "menuText": "功勋墙",
        "icon": "icon-trophy"
    }).on("click", function(e) {

        var $this = $(this);

        foldMenu();
        navControl($this);

        com.loadPage(api.index.famewall.url, $this);

        $.breadcrumb('icon-trophy', ['功勋墙']);

        return false;
    });

    $("#btn-scroll-license").attr({
        "mid": "license",
        "menuText": "License",
        "icon": "icon-copyright"
    }).on("click", function(e) {

        var $this = $(this);

        foldMenu();
        navControl($this);

        com.loadPage(api.index.license.url, $this);

        $.breadcrumb('icon-copyright', ['License']);

        return false;
    });

    params.homeLoader = false;

    var loadHomePage = function() {

        if (config && !params.homeLoader) {
            $('#navbar').fadeIn();
            $('#main-container').fadeIn();
            com.switchPage(getHomeUrl(), true);
            params.homeLoader = true;
        }

        $(".navbar-logo").fadeIn();
        $("#navbar").fadeIn();
    };

    if (typeof Pace !== 'undefined') {
        Pace.on('hide', loadHomePage);
        if (!Pace.running) {
            loadHomePage();
        }
        setTimeout(function() {
            if (!params.homeLoader) {
                loadHomePage();
            }
        }, 5000);
    } else {
        loadHomePage();
    }

    // $(".main-content").slimscroll({
    // height: '95vh',
    // size: '5px',
    // opacity: 0.2,
    // position: 'right',
    // });
    
    function setWatermark(userName, userId) {

        // 用 canvas 画水印再 toDataURL('image/png'),替代 SVG Data URI。
        // PNG Data URI 浏览器兼容性远好于 SVG(IE9+/所有 win7 浏览器),
        // 且字体回退由 canvas 原生处理,规避 SVG <text> 在 win7 上中文乱码/不渲染的问题。
        var text = userName;
        if (userId) {
            text += ' ' + userId;
        }

        var now = new Date();
        var pad = function(n) { return n < 10 ? '0' + n : n; };
        var stamp = now.getFullYear() + '-' + pad(now.getMonth() + 1) + '-' + pad(now.getDate())
                  + ' ' + pad(now.getHours()) + ':' + pad(now.getMinutes()) + ':' + pad(now.getSeconds());

        var style = window.templateStyle || 'ace';
        var dark = (style === 'dark' || style === 'metro');

        var canvas = document.createElement('canvas');
        canvas.width = 240;
        canvas.height = 140;
        var ctx = canvas.getContext('2d');

        // win7 上 Microsoft Yahei 不一定可用,回退到 SimSun(宋体),与后端 WMCodeUtil 保持一致。
        ctx.font = '16px "Microsoft Yahei", "Microsoft YaHei", SimSun, sans-serif';
        ctx.textAlign = 'center';
        ctx.translate(120, 70);
        ctx.rotate(-25 * Math.PI / 180);

        // rgba 半透明颜色:亮色模板用黑,深色模板用白,平铺不叠加变深。
        ctx.fillStyle = dark ? 'rgba(255,255,255,0.08)' : 'rgba(0,0,0,0.06)';
        ctx.fillText(text, 0, -10);
        ctx.font = '12px "Microsoft Yahei", "Microsoft YaHei", SimSun, sans-serif';
        ctx.fillText(stamp, 0, 15);

        var dataUri;
        try {
            dataUri = canvas.toDataURL('image/png');
        } catch (e) {
            // toDataURL 失败(被污染/不支持)时,直接不画水印,不阻塞主流程。
            return;
        }

        var applyWatermark = function() {
            $('.watermark-overlay').remove();
            $('<div class="watermark-overlay"></div>').css({
                'position': 'fixed',
                'top': 0,
                'left': 0,
                'width': '100%',
                'height': '100%',
                'pointer-events': 'none',
                'z-index': 9999,
                'background-image': 'url(' + dataUri + ')',
                'background-repeat': 'repeat'
            }).appendTo('body');
        };

        applyWatermark();

        // 防删除:用户在控制台 .remove() 掉水印后立即重建。
        if (window.MutationObserver) {
            var mo = new MutationObserver(function(records) {
                var removed = false;
                for (var i = 0; i < records.length; i++) {
                    for (var j = 0; j < records[i].removedNodes.length; j++) {
                        if (records[i].removedNodes[j] &&
                            records[i].removedNodes[j].className === 'watermark-overlay') {
                            removed = true;
                        }
                    }
                }
                if (removed && $('.watermark-overlay').length === 0) {
                    applyWatermark();
                }
            });
            mo.observe(document.body, { childList: true });
        }
    };

    function createMenu(data) {

        var menuArr = {
            level1: [],
            level2: [],
            level3: []
        };

        var menuObj = {
            level1: {},
            level2: {}
        };
        var treeData = data.modules;
        var $tree = $("ul.nav-list");
        var $main = $('<li class="active"><a href="#"><i class="icon-home"></i><span class="menu-text">首页</span><b class="selected"></b></a></li>').appendTo($tree);
        var arr;

        $tree.slimscroll({
            height: utils.isMobile() ? '100vh' : '88vh',
            size: '5px',
            opacity: 0.2,
            position: 'left',
        });

        $main.click(function() {

            $('li', $tree).removeClass('open').removeClass('active');
            $main.addClass('active');
            $(this).attr({
                "mid": "homePage",
                "menuText": "首页"
            });
            com.loadPage(getHomeUrl(), $(this));
            $.breadcrumb('icon-home', ['首页']);
            return false;
        });

        if (params.userInfo.user.password == "resetPassword") {

            // 密码加固§3.4: 默认/弱密码账号服务端强制改密(受限令牌仅放行改密等白名单接口)。
            // 2026-12-08 改跳独立改密页: 受限账号主框架菜单不渲染/业务接口全拦, tab 内改密依赖 communion
            // war 凭证链易失败; login.js 已有同款探测, 此处为兜底(探测失败仍进 index 的场景)
            // 相对路径: PC 客户端(NW.js 本地入口/非根部署)上下文下绝对路径 "/xxx" 解析到错误位置
            window.top.location.href = "password-change.html?timestamp=" + new Date().getTime();

            return false;
        }

        if (!treeData || !treeData.length) {
            return;
        }

        $.each(treeData, function(i, v) {

            arr = menuArr['level' + v.level];
            arr[arr.length] = v;
        });

        $.each(menuArr, function(key, val) {

            menuArr[key] = val.sort(function(a, b) {

                return a.order - b.order
            });
        });

        // i18n:菜单名翻译。
        // ⚠️ 注意:不用 mid 做 key! mid 在不同环境(生产/测试)或不同公司间可能映射到不同菜单,
        //    用 mid 会导致翻译串项(如 mid=164 在生产是"销售款"在测试是"公司")。
        // 翻译策略(安全,基于后端返回的真实 v.name):
        //   ① 一级菜单按英文 code 查(menu.code.approval 等),code 跨环境稳定
        //   ② 所有菜单按 v.name 走 tAuto 反查(message/page/field 包)
        //   ③ 反查不到用原 v.name(保持中文兜底)
        // cn 模式直接返回原 name,确保中文环境与改造前 100% 一致
        var translateMenuName = function(v) {
            if (!v || v.name == null) return '';
            if (!window.i18n) return v.name;
            if (i18n.lang === 'cn') return v.name;   // cn 模式保持原文
            try {
                // ① 一级菜单按英文 code 查(code 跨环境稳定)
                if (v.module) {
                    var codeKey = 'menu.code.' + v.module;
                    var tc = i18n.t(codeKey);
                    if (tc && tc !== codeKey) return tc;
                }
                // ② 按 v.name 走 tAuto 反查(基于后端真实 name,不会串)
                var auto = i18n.tAuto(v.name);
                return auto || v.name;
            } catch (e) {
                return v.name;   // 任何异常都返回原 name,保证菜单可用
            }
        };

        if (menuArr.level1.length) {
            $.each(menuArr.level1, function(i, v) {

                var $li = $('<li></li>');
                var $a = $('<a href="#"></a>').attr({
                    'menuText': v.name,
                    'module': v.module,
                });
                var $i = $('<i></i>').addClass(v.icon);
                var $span = $('<span></span>').addClass('menu-text').text(translateMenuName(v));

                $a.append($i).append($span).appendTo($li);
                menuObj.level1[v.mid] = $li;
                $li.appendTo($tree);
            });
        }

        if (menuArr.level2.length) {
            $.each(menuArr.level2, function(i, v) {

                var $li = $('<li></li>');
                var $a = $('<a></a>').attr({
                    'href': '#',
                    'mid': v.mid,
                    'menuText': v.name,
                    'module': v.module,
                    'helpKey': v.helpKey
                });
                var $i = $('<i></i>').addClass(v.icon);
                var $span = $('<span></span>').addClass('menu-text').text(translateMenuName(v));
                $a.append($i).append($span).appendTo($li);
                menuObj.level2[v.mid] = $li;

                var $parent = menuObj.level1[v.fatherModule.mid];
                $parent.children('a').children('b').length || $('<b></b>').addClass('arrow icon-angle-down').appendTo($parent.children('a'));
                var $pul = $parent.children('ul').length ? $parent.children('ul') : $('<ul></ul>').addClass('submenu').appendTo($parent);
                $li.appendTo($pul);
            });
        }

        if (menuArr.level3.length) {
            $.each(menuArr.level3, function(i, v) {

                if (v.access == 1) {
                    return true;
                }

                var $li = $('<li></li>');
                var $a = $('<a></a>').attr({
                    'href': '#',
                    'mid': v.mid,
                    'menuText': v.name,
                    'module': v.module,
                    'helpKey': v.helpKey
                });
                var $i = $('<i></i>').addClass(v.icon);
                var $span = $('<span></span>').addClass('menu-text').text(translateMenuName(v));

                $a.append($i).append($span).appendTo($li);

                var $parent = menuObj.level2[v.fatherModule.mid];
                $parent.children('a').children('b').length || $('<b></b>').addClass('arrow icon-angle-down').appendTo($parent.children('a'));
                var $pul = $parent.children('ul').length ? $parent.children('ul') : $('<ul></ul>').addClass('submenu').appendTo($parent);
                $li.appendTo($pul);
            });
        }

        $("a", $tree).on("click", function(e) {

            $this = $(this);

            var mid = $this.attr("mid");
            var module = $this.attr("module");

            // 菜单点击时异步预取该模块常量，不阻塞 UI。
            // 业务页面真正访问 constant.<module>() 时大概率已命中 load=true 的同步缓存分支。
            // 标志位须与 constant.js 一致使用 "load"（旧代码误写成 "update" 永远不命中）。
            if (module && (!constant[module] || !constant[module]["load"])) {
                Constant().module(module, { async: true });
            }

            if ($this.siblings('ul').length) {
                if (!$this.parent('li').hasClass('active')) {
                    $this.parent('li').toggleClass('open');
                    $this.parent('li').siblings('li').not('.active').removeClass('open');
                }
            } else {
                // href 仅作占位,真实地址由 mid 经 checkModule 接口实时获取并鉴权,避免在 DOM 中暴露页面路径
                if (mid && mid != "null" && mid != undefined) {

                    var _list = $this.parents('li.open');
                    $(_list.get(0)).siblings('li').removeClass('active');
                    $this.parent().siblings('li').removeClass('active').removeClass('open');
                    $.each($this.parent().siblings('li'), function(i, v) {

                        $(v).find('li.active').removeClass('active');
                    });
                    $this.parent('li').addClass('active');
                    $this.next("ul").toggle().closest("li").siblings("li").children("ul").hide();
                    $this.attr('icon', $this.parents('li').find('a:first i').attr('class'));

                    com.post(api.system.checkModule, {
                        "module.mid": mid
                    }, function(res) {

                        var module = res.module

                        if (module) {

                            params.urlLoadParams = com.splitUrl(module.url);

                            $("#menu-toggler").removeClass("display");
                            $("#sidebar").removeClass("display");

                            if (params.urlLoadParams.open && params.urlLoadParams.open == "popup") {

                                com.popup4frame(module.name, module.url);

                                return false;
                            }

                            if (params.urlLoadParams.open && params.urlLoadParams.open == "window") {

                                window.open(module.url);

                                return false;
                            }

                            com.loadPage(module.url, $this);
                        } else {
                            com.showAlert(com.warning, "无操作权限")
                        }
                    });
                }
            }

            com.closePopup();

            e.preventDefault();
        });
    }

    $("#sidebar-collapse").click(function() {

        var sidebar = $("#sidebar");
        var scorll = $(".slimScrollDiv");
        var nav = $(".nav.nav-list");
        var main = $(".main-content");

        if (sidebar.hasClass("menu-min")) {
            scorll.css("overflow", "visible");
            nav.css("overflow", "visible");

            main.css("margin-left", "43px");
        } else {
            scorll.css("overflow", "hidden");
            nav.css("overflow", "hidden");

            main.css("margin-left", "190px");
        }
    });

    function navControl($this) {

        if ($this.data('level') == 1) {
            $('.level1').removeClass('level1');
            $this.addClass('level1');
            if ($this.attr('href') != '#') {
                $.breadcrumb($('i', $this).attr('class'), [$this.text()]);
            }
        } else if ($this.data('level') == 2) {
            $('.level2').removeClass('level2');
            $this.addClass('level2');
            if ($this.attr('href') != '#') {
                $.breadcrumb($('.nav-list .level1 i').attr('class'), [$('.nav-list .level1').text()]);

                $a = $('<a href=' + $this.attr("href") + '>' + $this.text() + '</a>');
                $a.on('click', function(e) {

                    e.preventDefault();
                    com.switchPage(e.target.href);
                });
            }
        } else if ($this.data('level') == 3) {
            $('.level3').removeClass('level3');
            $this.addClass('level3');
            if ($this.attr('href') != '#') {
                $.breadcrumb($('.nav-list .level1 i').attr('class'), [$('.nav-list .level1').text()]);

                $a = $('<a href=' + $this.attr("href") + '>' + $this.text() + '</a>');
                $a.on('click', function(e) {

                    e.preventDefault();
                    com.switchPage(e.target.href);
                });
            }
        }
    }

    function doLocking() {

        $("#userNameLock").text(window.userLockName);

        com.showImg($("#personalPicLock"), window.userLockPhoto, 180, 180, '');

        // 复位输入框/按钮: 上次锁屏输错被置为只读 + "去登录"时, 再次锁屏须恢复可输入
        $("#lockPassword").val('').removeClass('lock-error-input').removeAttr('readonly');
        $("#lockSubmit").text("登录");
        clearLockError();
        errorLockCount = 0;

        $("#outLockingContent").show("slow");

        // 不能正常请求
        window.notOperate = true;

        // 禁止右键刷新
        document.oncontextmenu = function() {

            return false
        };
        // 禁止F5刷新
        document.onkeydown = function(e) {

            var ev = window.event || e;
            var code = ev.keyCode || ev.which;
            if (code == 116) {
                ev.keyCode ? ev.keyCode = 0 : ev.which = 0;
                cancelBubble = true;
                return false;
            }
            // 按下回车键锁屏登录
            if (code == 13) {
                lockSubmit();
                return false;
            }
        };

        // 🔴 先 off 再 on: 此前每次锁屏叠加绑定一次, 锁 N 次后点一次发 N 个解锁请求,
        // 输错一次 errorLockCount 直接累加到 ≥2 被踢下线
        $("#lockSubmit").off("click").on("click", function() {

            lockSubmit();
        });
    }

    function clearLockError() {

        $(".block.input-icon.input-icon-right").find('i.red.icon-remove-sign').remove();
        $(".block.input-icon.input-icon-right").find('span.red.errorText').remove();
    }

    function showLockError(text) {

        clearLockError();
        $("#lockPassword").parent().append("<i class='red icon-remove-sign'></i><span class='red errorText'>" + text + "</span>");
    }

    // 锁屏无法解锁时引导重新登录: 输入框只读 + 按钮改"去登录", 点击/回车复用顶栏退出(吊销令牌 + 清 Cookie, PC 端 nwRestart, web 端回登录页)
    function showLockRelogin(text) {

        showLockError(text);

        $("#lockPassword").addClass('lock-error-input').attr('readonly', 'readonly');

        $("#lockSubmit").text("去登录").off("click").on("click", function() {

            $("#logout").click();
        });

        document.onkeydown = function(e) {

            var _e = e || event;
            if (_e.keyCode == 13) {
                $("#logout").click();
                return false;
            }
        };
    }

    function clearLocking() {

        $("#outLockingContent").hide("slow");

        window.notOperate = false; // 可以正常请求
        document.oncontextmenu = function() {

            return true;
        };
        document.onkeydown = function(e) {

            var ev = window.event || e;
            var code = ev.keyCode || ev.which;
            if (code == 116) {
                isF5 = true;
            }
        };
    }

    // 锁屏登录
    var errorLockCount = 0;
    var lockSubmitting = false; // 解锁请求在途: 防回车连按/连点重复提交
    function lockSubmit() {

        if (lockSubmitting) return;

        // 输错已达上限(输入框只读/已移除)时不再提交
        if ($("#lockPassword").length == 0 || $("#lockPassword").attr('readonly')) return;

        lockSubmitting = true;

        $.ajax({
            type: "POST",
            dataType: "json",
            timeout: 15000,
            url: config.communion + api.common.updateAuthCode.url,
            data: {
                "authentication": params.authentication,
                "user.password": $("#lockPassword").val()
            },
            complete: function() {

                lockSubmitting = false;
            },
            error: function() {

                // 网络异常/超时/服务端 5xx: 此前无 error 回调界面无任何反馈; 不计入密码错误次数
                showLockError("网络异常,请稍后重试");
            },
            success: function(res) {

                if (res.errorCode == 0) {
                    // 重置cookie
                    com.setCookie("authentication", res.authentication, config.timeout);
                    com.setCookie("loginTime", new Date().getTime(), config.timeout);
                    com.setCookie("versionCode", config.versionCode, config.timeout);
                    // 重置params
                    params.authentication = res.authentication;
                    params.loginTime = new Date().getTime();
                    // 重置window
                    window.authentication = params.authentication;
                    window.loginTime = params.loginTime;
                    window.versionCode = config.versionCode;
                    clearInterval(interval);
                    com._post_(api.home.library, {
                        "userId": params.userInfo.user.userId,
                        "loginTime": window.loginTime,
                        "redis": 0,
                        "api": "system.login.login"
                    });

                    interval = setInterval(function() {

                        com._post_(api.home.library, {
                            "userId": params.userInfo.user.userId,
                            "redis": 0,
                            "api": "system.login.index",
                            "loginTime": window.loginTime
                        }, function(res) {

                            if (res.code != 0) {
                                alert('登录超时,请重新登录.');

                                window.onbeforeunload = null;
                                serverLogout();
                                com.deleteCookie("authentication");

                                if (parent.window.isPC) {
                                    nwRestart();
                                } else {
                                    window.location.href = '/';
                                }
                            }
                        })
                    }, config.singlePointTime);

                    clearLocking();

                    clearLockError();

                    errorLockCount = 0;

                } else if (res.errorCode == 110005 || res.errorCode == 110008 || res.errorCode == 110004 || res.errorCode == 110003) {

                    // 会话失效/被踢(110005)、凭证无效(110008)、账号不可登录(110004)、解锁尝试过多(110003):
                    // 不是本次密码错误, 此前一律报"密码错误"并计数, 用户误以为记错密码; 直接引导重新登录
                    showLockRelogin(res.errorCode == 110003 ? "尝试次数过多,请重新登录" : "登录已失效,请重新登录");

                } else {

                    showLockError("密码错误");
                    errorLockCount++;

                    if (errorLockCount == 2) {

                        if (parent.window.isPC) {
                            
                            $(".block").parent().empty();
                            $('#lockSubmit').remove();
                            
                            var $container = $("<div style='font-family: 幼圆;font-size: 20px;'></div>");
                            var $promptText = $("<i class='red icon-remove-sign' style='margin-right: 10px;position: relative!important;'></i><span class='red' style='margin-right: 6px;'>密码错误，请</span>");
                            var $lockSubmit = $("<span class='green' style='cursor: pointer;'>重新登录</span>");

                            // 🔴 此前"重新登录"未绑定事件且输入框/按钮已移除, PC 端只能强杀进程;
                            // 复用顶栏退出: 吊销令牌 + 清残留凭证 Cookie + nwRestart 回登录页
                            $lockSubmit.on("click", function() {

                                $("#logout").click();
                            });

                            document.onkeydown = function(e) {

                                var _e = e || event;
                                if (_e.keyCode == 13) {
                                    $("#logout").click();
                                    return false;
                                }
                            };

                            $("#outLockingContent .login-form-sub .form-group").append($container.append($promptText).append($lockSubmit));
                        } else {
                            
                            serverLogout();

                            if(config.oss){
                                $.ajax({
                                    url: config.server + '/logoutAuthCode.do',
                                    data: {"userId": params.userInfo.user.userId, "osstoken": getCookie('osstoken'), "domain": config.server},
                                    type: "post",
                                    dataType: "json",
                                    async: false,
                                    success: function (res) {
                                        clearCookiesByDomain(config.server);
                                        clearCookiesByDomain("fanglin.vip");
                                        
                                        com.deleteCookie("authentication");
                                        
                                        isF5 = true;
                                        window.location.href = "/";
                                    }
                                });
                            }

                            $("#lockPassword").addClass('lock-error-input').attr({
                                'readonly': 'readonly'
                            });
                            $("#lockSubmit").text("去登录");

                            errorLockCount = 0;

                            // off 掉解锁提交, 否则点"去登录"仍会先发一次解锁请求
                            $("#lockSubmit").off("click").on("click", function(e) {

                                isF5 = true;
                                window.location.href = "/";
                            });

                            document.onkeydown = function(e) {

                                var _e = e || event;
                                if (_e.keyCode == 13) {
                                    $("#lockSubmit").click();
                                    return false;
                                }
                            }
                        }
                    }
                }
            }
        });
    }

    // 收起全部菜单
    function foldMenu() {

        $('li', 'ul.nav-list').removeClass('open').removeClass('active');
        $('ul.nav-list li').first().addClass('active');
    }
    // 扫码绑定微信小程序: 服务端按当前登录态签发一次性绑定码(5分钟), 返回以其为 scene 的小程序码;
    // 员工用自己的微信扫码 → 小程序完成 unionId↔工号 绑定并免登。码等同授权凭证, 不要截图转发
    var BIND_TTL_SECONDS = 300;
    var bindTimer = null;

    function openBindWxApp() {

        com.post(api.common.createBindToken, {}, function(res) {

            if (!res.imageBase64) return;

            if (bindTimer) {
                clearInterval(bindTimer);
                bindTimer = null;
            }

            var remain = BIND_TTL_SECONDS;

            var content = '<div style="padding:16px 24px;text-align:center;">'
                + '<img id="bindWxAppImg" style="width:220px;height:220px;" src="data:image/png;base64,' + res.imageBase64 + '">'
                + '<div style="margin-top:10px;">请用<b>本人微信</b>扫码完成绑定，<span id="bindWxAppRemain">' + remain + '</span> 秒后失效</div>'
                + '<div style="margin-top:6px;color:#d15b47;">绑定码仅限本人使用，请勿截图或转发；重新绑定会替换该工号原有的微信</div>'
                + '</div>';

            var index = layer.open({
                type: 1,
                title: '绑定微信小程序',
                area: ['360px', 'auto'],
                content: content,
                btn: ['刷新', '关闭'],
                yes: function(i) {
                    layer.close(i);
                    openBindWxApp();
                },
                end: function() {
                    if (bindTimer) {
                        clearInterval(bindTimer);
                        bindTimer = null;
                    }
                }
            });

            bindTimer = setInterval(function() {

                remain--;

                if (remain <= 0) {
                    clearInterval(bindTimer);
                    bindTimer = null;
                    $('#bindWxAppImg').css('opacity', 0.15);
                    $('#bindWxAppRemain').closest('div').html('绑定码已失效，请点击“刷新”重新生成');
                    return;
                }

                $('#bindWxAppRemain').text(remain);
            }, 1000);
        });
    }

    $("#bindWxApp").on("click", function(e) {

        openBindWxApp();

        return false;
    });

    // 生成二维码
    $('#qrcode').qrcode({
        render: "canvas", // 也可以替换为table
        width: 100,
        height: 100,
        text: "fanglinserver:" + params.userInfo.user.userId
    });

    // 2026-12-04 扫码绑定: 身份码下方加"绑定小程序"入口 —
    // 点击生成一次性绑定小程序码(PC 登录态签发, 30分钟一次性), 微信扫码直达小程序完成 unionId↔工号 绑定并免登
    (function () {

        $('<div id="bindMiniArea" style="padding:4px 8px;text-align:center;">'
            + '<a id="bindMiniBtn" href="javascript:void(0);" style="font-size:12px;">绑定小程序</a>'
            + '<div id="bindMiniImg" style="display:none;margin-top:4px;"></div>'
            + '</div>').insertAfter($('#qrcode').closest('li'));

        $('#bindMiniBtn').on('click', function () {

            var $btn = $(this).prop('disabled', true).text('生成中...');

            $.ajax({
                type: 'POST',
                dataType: 'json',
                url: config.communion + 'createBindToken.do?timestamp=' + new Date().getTime(),
                data: {},
                success: function (res) {

                    if (res && res.errorCode === 0 && res.imageBase64) {

                        $btn.hide();

                        $('#bindMiniImg').show().html(
                            '<img src="data:image/png;base64,' + res.imageBase64 + '" width="120" height="120"/>'
                            + '<p style="font-size:11px;color:#999;margin:2px 0;">微信扫一扫，绑定并登录小程序</p>');

                    } else {

                        $btn.prop('disabled', false).text('绑定小程序(重试)');

                        $('#bindMiniImg').show().html('<p style="font-size:11px;color:#c00;margin:2px 0;">'
                            + ((res && res.errorMsg) || '生成失败') + '</p>');
                    }
                },
                error: function () {
                    $btn.prop('disabled', false).text('绑定小程序(重试)');
                }
            });
        });

    })();


// 系统运行时长:起点为系统上线日(生产 communion.version 最早发版记录 2015-01-01 00:00:00),纯前端折算无请求
// 展示在顶栏查询输入框左侧(#nav-search 内),所有页面常驻
var SYSTEM_START_YEAR = 2015;

function renderSystemUptime() {

    var now = new Date();

    var years = now.getFullYear() - SYSTEM_START_YEAR;

    var anniversary = new Date(SYSTEM_START_YEAR + years, 0, 1, 0, 0, 0);

    if (anniversary > now) {
        years -= 1;
        anniversary = new Date(SYSTEM_START_YEAR + years, 0, 1, 0, 0, 0);
    }

    var rest = now - anniversary;

    var days = Math.floor(rest / 86400000);
    var hours = Math.floor(rest % 86400000 / 3600000);
    var minutes = Math.floor(rest % 3600000 / 60000);
    var seconds = Math.floor(rest % 60000 / 1000);

    var pad = function(n) {
        return n < 10 ? '0' + n : '' + n;
    };

    $("#systemUptime").text('系统已稳定运行 ' + years + ' 年 ' + days + ' 天 ' + pad(hours) + ' 时 ' + pad(minutes) + ' 分 ' + pad(seconds) + ' 秒');
}

renderSystemUptime();
setInterval(renderSystemUptime, 1000);

// ---- end system uptime ----

});

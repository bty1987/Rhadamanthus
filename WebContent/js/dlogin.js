jQuery(function (a) {

    if (!parent.window.isPC) {
        $('body').css('display', 'block')
    }

    var count = 0;

    var QRCode = '/QRCode.do';
    var queryVode = '/queryVode.do';
    var params = {};

    function getTemplateIndexUrl() {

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

        var urls = {
            ace: "index.html",
            metro: "index-metro.html",
            clear: "index-clear.html"
        };

        return urls[template] || "index.html";
    }

    $('#icon').attr('src', config.iconImg);
    $('#name').text(config.name);
    $('#ename').text(config.ename);

    var setCookie = function (cname, cvalue, minutes) {
        var d = new Date();
        d.setTime(d.getTime() + (minutes * 60 * 1000));
        var expires = "expires=" + d.toUTCString();
        document.cookie = cname + "=" + cvalue + "; " + expires;
    };

    function getUrlParams() {
        var paramsObj = {};
        var paramsString = window.location.search.substring(1);
        if (paramsString) {
            var pairs = paramsString.split('&');
            for (var i = 0; i < pairs.length; i++) {
                var pair = pairs[i].split('=');
                var key = decodeURIComponent(pair[0]);
                var value = decodeURIComponent(pair[1] || '');
                paramsObj[key] = value;
            }
        }
        return paramsObj;
    }
    
    if(config.sso){
        $.ajax({
            url: config.server + '/registAuthCode.do',
            data: {"osstoken": config.server},
            type: "post",
            dataType: "json",
            async: false,
            success: function (res) {
                window.location.replace(res.osstoken);
            }
        });
    }else{
        $(".main-container").removeClass("hide");
        $(".slide").removeClass("hide");
    }

    var osstoken = getUrlParams()['ssoToken'];

    if(osstoken){

        var _token = osstoken;

        $.ajax({
            url: config.server + '/exchangeAuthCode.do',
            data: {"osstoken": osstoken},
            type: "post",
            dataType: "json",
            async: false,
            success: function (res) {
                // 认证收口(2026-12-06): 签发点直接写 Cookie, redirect.html 无参从 Cookie 承接——URL 永不携带凭证
                setCookie("authentication", res.osstoken.replace(/[\r\n]/g, ""), config.timeout);
                setCookie("osstoken", _token, config.timeout);
                setCookie("loginTime", new Date().getTime(), config.timeout);
                window.location.replace(config.server + "/redirect.html");
            }
        });
    }

    if (!config.intranet) {
        $.ajax({
            url: 'https://service-erp.fanglin.vip/communion.do',
            data: {},
            type: "post",
            dataType: "json",
            async: false,
            success: function (res) {
                config.communion = res.communion;
                setCookie('communion', res.communion, config.timeout)
            }
        });
    }

    if (parent.window.isPC) {
        pcBody();
    }

    config.demo && (config.server = 'result/', config.communion = 'result/', config.media = 'result/', QRCode = '/QRCode.json', queryVode = '/queryVode.json');

    verifyCode();

    var initQRCode = function () {
        $.ajax(config.communion + QRCode + "?timestamp=" + new Date().getTime() + "&prefix=" + config.prefix).done(function (data) {
            if (!data.QRCode) {
                // 业务错误(如残留受限令牌被 110022 拦): 提示+保留 img 可刷新恢复, 原 remove 自毁式写法导致刷新也无法恢复
                $('#qrcode img').addClass("hide");
                $('.login_qrcode_refresh').html('<span>' + (data.errorMsg || "获取二维码失败") + '<br>请点击刷新</span>').removeClass('hide');
                return;
            }
            $('#qrcode img').prop('src', data.QRCode).removeClass("hide");
        }).fail(function () {
            $('#qrcode img').addClass("hide");
            $('.login_qrcode_refresh').html('<span>获取二维码失败<br>请点击刷新</span>').removeClass('hide');
        }).done(function (data) {
            var _flag = data.loginInfo && data.loginInfo.loginFlag;

            !config.demo && _flag && checkQRLogin(_flag);
        });
    };
    var initWXCode = function () {
        $.ajax(config.communion + QRCode + "?timestamp=" + new Date().getTime() + "&prefix=" + config.prefix + "&type=1").done(function (data) {
            if (!data.QRCode) {
                $('#wxcode img').addClass("hide");
                $('.login_wxcode_refresh').html('<span>' + (data.errorMsg || "获取二维码失败") + '<br>请点击刷新</span>').removeClass('hide');
                return;
            }
            $('#wxcode img').prop('src', data.QRCode).removeClass("hide");
        }).fail(function () {
            $('#wxcode img').addClass("hide");
            $('.login_wxcode_refresh').html('<span>获取二维码失败<br>请点击刷新</span>').removeClass('hide');
        }).done(function (data) {
            var _flag = data.loginInfo && data.loginInfo.loginFlag;

            !config.demo && _flag && checkWXLogin(_flag);
        });
    };

    var checkQRLogin = function (flag) {
        count == 30 ? $('.login_qrcode_refresh').html("您的钉钉二维码已失效, <br>请点击下方刷新按钮").removeClass('hide') : $.post(config.communion + "/queryLoginInfoByLoginFlag.do", {"loginInfo.loginFlag": flag}).done(function (data) {
            count++;
            var statusCode = data.loginInfo.code;

            if (statusCode == -1) {
                setTimeout(function () {
                    checkQRLogin(flag)
                }, 4000)
            } else if (0 == statusCode) {
                var _auth = data.loginInfo.authentication.replace(/[\r\n]/g,"");
                setCookie("authentication", _auth, config.timeout);
                setCookie("loginTime", new Date().getTime(), config.timeout);
                checkRestrictedThenRedirect(_auth, function () {
                    if (!parent.window.isPC) {
                        window.location.href = getTemplateIndexUrl() + "?timestamp=" + new Date().getTime();
                    } else {
                        openChildWindow();
                    }
                });
            } else {
                $('.login_qrcode_refresh').html(data.loginInfo.message).removeClass('hide')
            }
        });
    };
    var checkWXLogin = function (flag) {
        count == 30 ? $('.login_wxcode_refresh').html("您的微信二维码已失效, <br>请点击下方刷新按钮").removeClass('hide') : $.post(config.communion + "/queryLoginInfoByLoginFlag.do", {"loginInfo.loginFlag": flag}).done(function (data) {
            count++;
            var statusCode = data.loginInfo.code;

            if (statusCode == -1) {
                setTimeout(function () {
                    checkWXLogin(flag)
                }, 4000)
            } else if (0 == statusCode) {
                var _auth = data.loginInfo.authentication.replace(/[\r\n]/g,"");
                setCookie("authentication", _auth, config.timeout);
                setCookie("loginTime", new Date().getTime(), config.timeout);
                checkRestrictedThenRedirect(_auth, function () {
                    if (!parent.window.isPC) {
                        window.location.href = getTemplateIndexUrl() + "?timestamp=" + new Date().getTime();
                    } else {
                        openChildWindow();
                    }
                });
            } else {
                $('.login_wxcode_refresh').html(data.loginInfo.message).removeClass('hide')
            }
        });
    };

    $('.login_qrcode_text span').click(function () {
        !$('.login_qrcode_refresh').hasClass('hide') && ($('.login_qrcode_refresh').addClass('hide'), count = 0, initQRCode());
    });
    $('.login_wxcode_text span').click(function () {
        !$('.login_wxcode_refresh').hasClass('hide') && ($('.login_wxcode_refresh').addClass('hide'), count = 0, initWXCode());
    });

    initQRCode();
    initWXCode();

    $('#QRToForm').click(function () {
        $('#QRLogin').addClass('hide');
        $('#unamePwdContainer').removeClass('hide');
    });
    $('#WXToForm').click(function () {
        $('#WXLogin').addClass('hide');
        $('#unamePwdContainer').removeClass('hide');
    });
    $('#WWToForm').click(function () {
        $('#WWLogin').addClass('hide');
        $('#unamePwdContainer').removeClass('hide');
    });
    $('#FormToQR').click(function () {
        $('#unamePwdContainer').addClass('hide');
        $('#QRLogin').removeClass('hide');
    });
    $('#FormToWX').click(function () {
        $('#unamePwdContainer').addClass('hide');
        $('#WXLogin').removeClass('hide');
    });
    $('#FormToWW').click(function () {
        $('#unamePwdContainer').addClass('hide');
        $('#WWLogin').removeClass('hide');
    });
    $('#QRToWX').click(function () {
        $('#QRLogin').addClass('hide');
        $('#WXLogin').removeClass('hide');
    });
    $('#QRToWW').click(function () {
        $('#QRLogin').addClass('hide');
        $('#WWLogin').removeClass('hide');
    });
    $('#WXToQR').click(function () {
        $('#WXLogin').addClass('hide');
        $('#QRLogin').removeClass('hide');
    });
    $('#WXToWW').click(function () {
        $('#WXLogin').addClass('hide');
        $('#WWLogin').removeClass('hide');
    });
    $('#WWToQR').click(function () {
        $('#WWLogin').addClass('hide');
        $('#QRLogin').removeClass('hide');
    });
    $('#WWToWX').click(function () {
        $('#WWLogin').addClass('hide');
        $('#WXLogin').removeClass('hide');
    });

    $("#Verify").click(function () {
        verifyCode();
    });

    // 企微登录按钮点击事件
    $("#wwLoginBtn").on('click', function () {
        // 判断是否为 PC 端
        if (parent.window.isPC) {
            console.log("ispc");

            // 显示加载状态
            $('.login_wwcode_refresh').removeClass('hide').html(
                '<i class="icon-spinner icon-spin"></i> <span style="color: #38adff;">正在获取企业微信登录信息...</span>'
            );

            // 调用 socialAuthCode.do 接口
            $.ajax({
                url: config.communion + 'socialAuthCode.do',
                method: 'GET',
                timeout: 15000,
                data: {
                    "domain": "https://platform-erp.fanglin.vip/xlogin.html",
                },
                success: function(response) {
                    console.log('获取企业微信登录URL响应:', response);

                     if (response.errorCode === 0 && response.domain) {
                        // 成功获取企业微信登录URL
                        var wechatUrl = response.domain;
                        console.log('成功获取的 response.domain:', wechatUrl);


                        // 后续可以实现跳转或打开新窗口
                        // window.open(wechatUrl, '_blank');

                        var subwin = null;
                        var docWindowOptions = {
                            "show": true,
                            "title": "方林信息平台",
                            "icon": "fanglinHD.png",
                            "frame": false,
                            "resizable": true,
                            "position": "center",
                            "min_width": 480,
                            "min_height": 700,
                            "show_in_taskbar": true,
                        };

                        nw.Window.open(wechatUrl, docWindowOptions, function(new_win){subwin = new_win;});

                        setInterval(function(){
                            console.log(subwin.window.authentication);

                            if(!subwin.window.authentication) return false;

                            var _auth = subwin.window.authentication.replace(/[\r\n]/g,"");
                            setCookie("authentication", _auth, config.timeout);
                            setCookie("loginTime", new Date().getTime(), config.timeout);

                            checkRestrictedThenRedirect(_auth, function () {
                                if (!parent.window.isPC) {
                                    window.location.href = getTemplateIndexUrl() + "?timestamp=" + new Date().getTime();
                                } else {
                                    subwin.close();
                                    openChildWindow();
                                }
                            })
                        }, 1000);

                    } else {
                        var errorMsg = response.msg || response.errorMsg || '获取企业微信登录URL失败';
                        console.error('接口返回错误:', errorMsg);
                        $('.login_wwcode_refresh').html('<span style="color: #ff6600;">' + errorMsg + '</span>');
                    }
                },
                error: function(xhr, status, error) {
                    console.error('获取企业微信登录URL失败:', {
                        status: status,
                        error: error,
                        responseText: xhr.responseText,
                        statusCode: xhr.status
                    });

                    var errorMsg = '网络错误，请检查连接';
                    if (xhr.status === 0) {
                        errorMsg = '网络连接失败，请检查网络';
                    } else if (xhr.status === 404) {
                        errorMsg = '登录接口不存在，请联系管理员';
                    } else if (xhr.status === 500) {
                        errorMsg = '服务器内部错误，请稍后重试';
                    }

                    $('.login_wwcode_refresh').html('<span style="color: #ff6600;">' + errorMsg + '</span>');
                }
            });

        } else {
            // 非 PC 端，隐藏提示
            console.log('非PC端，企微登录功能不可用');
        }
        return false;
    });

    $('[data-rel=popover]').popover({container: 'body'});

    $("#loginBtn").on('click', function () {
        login();
        return false;
    });

    initPage();

    // 原3D物理动画背景(CAV/shaking.js)逐帧渲染开销大, 替换为静态蓝色渐变(仿images/background.jpg: 深蓝底+左上柔光), 零渲染开销
    $("#container").css("background", "radial-gradient(ellipse 130% 120% at 38% 40%, #66a3d9 0%, #3d80b5 42%, #1f5d94 72%, #164a7c 100%)");

    // $("#backgroundImage > img").attr('src', config.backgroundImg);
    // $("#backgroundImage").fullscreenBackground();
    // $("#backgroundImage").css("position", "");

    function verifyCode() {

        if (config.demo) {
            $("#Verify").attr("src", 'images/verifyCode.jpg');
            return false;
        }

        $.ajax({
            url: config.communion + queryVode,
            type: "POST",
            dataType: "json",
            success: function (data) {
                params.securityCode = data.securityCode.replace(/[\r\n]/g,"");
                $("#Verify").attr("src", config.communion + "/verifyCode.do?timestamp=" + new Date().getTime() + "&securityCode=" + data.securityCode.replace(/[\r\n]/g,"").replace(/\+/g, "%2B"));
            }
        });
    }

    /**
     * 登录函数（新版 - 挑战-响应认证）
     */
    function login() {

        if (config.demo) {
            setCookie("loginTime", new Date().getTime(), config.timeout);
            window.location.href = getTemplateIndexUrl() + "?timestamp=" + new Date().getTime();
            return false;
        }

        var userId = $("#userId").val();
        var password = $("#password").val();
        var nowCode = $("#nowCode").val();

        // 登录提交(挑战-响应死代码已删, 密码加固方案§3.8): 前端继续提交 MD5(密码)
        var passwordMD5 = getMD5(password);

        $.ajax({
            type: "POST",
            dataType: "json",
            url: config.communion + "doLogin.do",
            data: {
                userId: userId,
                password: passwordMD5,
                verifyCode: nowCode,
                company: config.company,
                securityCode: params.securityCode,
            },
            success: function (data) {
                initPage();

                if (data.errorCode == 1) {
                    $("#newCodeIcon").attr("class", "icon-remove red");
                    $("#newCodeIcon").attr("data-content", data.errorMsg);
                    $("#errorMsg").html(data.errorMsg);
                    verifyCode();
                } else if (data.errorCode == 0) {
                    var _auth = data.authentication.replace(/[\r\n]/g, "");
                    setCookie("authentication", _auth, config.timeout);
                    setCookie("loginTime", new Date().getTime(), config.timeout);
                    setCookie("versionCode", config.versionCode, config.timeout);
                    checkRestrictedThenRedirect(_auth, function () {
                        if (!parent.window.isPC) {
                            document.location.href = getTemplateIndexUrl() + "?timestamp=" + new Date().getTime();
                        } else {
                            openChildWindow();
                        }
                    });
                } else {
                    $("#passwordIcon").attr("class", "icon-remove red");
                    $("#passwordIcon").attr("data-content", data.errorMsg);
                    $("#errorMsg").html(data.errorMsg);
                    verifyCode();
                }
            },
            error: function () {
                $("#errorMsg").html("网络错误, 请重试");
            }
        });
    }

    /**
     * 获取MD5函数
     * 兼容多种MD5实现方式
     */
    function getMD5(str) {
        // 方式1：使用 hex_md5 函数（如果已加载 utils.js）
        if (typeof flcry !== 'undefined') {
            return flcry(str).toLocaleUpperCase();
        }
        // 方式2：使用 CryptoJS.MD5（如果已加载 crypto.min.js）
        else if (typeof CryptoJS !== 'undefined' && CryptoJS.MD5) {
            return CryptoJS.MD5(str).toString();
        }
        // 方式3：如果都不可用, 抛出错误
        else {
            alert('MD5函数不可用, 请确保加载了必要的加密库');
            throw new Error('MD5 function not available');
        }
    }

    function initPage() {
        $("#newCodeIcon").attr("class", "icon-edit");
        $("#passwordIcon").attr("class", "icon-lock");
        $("#userIdIcon").attr("class", "icon-user");

        $("#newCodeIcon").attr("data-content", "请输入验证码");
        $("#userIdIcon").attr("data-content", "请输入登陆ID");
        $("#passwordIcon").attr("data-content", "请输入密码");
    }

    /**
     * 受限令牌探测(密码加固§3.4, 2026-12-08): 登录成功后用新令牌调 queryUserForSelfByUserId
     * (受限白名单内), 服务端对默认/弱/临时密码账号回传 user.password="resetPassword"
     * → 当前窗口跳独立改密页 password-change.html(PC=登录窗口尚未关闭, web=同窗口), 不进主框架;
     * 非 restricted / 探测失败(网络/服务端版本)兜底走 proceed(原成功路径, PC=openChildWindow)
     * 凭证双通道(header+参数)兼容新旧拦截器
     */
    var checkRestrictedThenRedirect = function (authentication, proceed) {

        $.ajax({
            url: config.communion + "queryUserForSelfByUserId.do",
            type: "post",
            dataType: "json",
            data: { "authentication": authentication },
            beforeSend: function (xhr) {
                xhr.setRequestHeader("X-Auth-Token", authentication);
            },
            success: function (res) {
                if (res && res.errorCode == 0 && res.userInfo && res.userInfo.user && res.userInfo.user.password == "resetPassword") {
                    // server 参数(非凭证, 可进URL): PC 客户端本地包上下文(file://)下, 改密页的裸相对路径
                    // 请求会解析到本地而非服务器(404), 必须把服务器地址显式传递给独立改密页
                    document.location.href = "password-change.html?server=" + encodeURIComponent(config.communion || "") + "&timestamp=" + new Date().getTime();
                } else {
                    proceed();
                }
            },
            error: function () {
                proceed();
            }
        });
    };

    function openChildWindow() {
        var url = "index-iframe.html?isPC=" + parent.window.isPC + "&isEncryption=" + parent.window.isEncryption;

        var docWindowOptions = {
            "show": true,
            "title": "方林信息平台",
            "icon": "fanglinHD.png",
            "frame": false,
            "resizable": true,
            "position": "center",
            "min_width": 1366,
            "min_height": 768,
            "show_in_taskbar": true,
        };
        require('nw.gui').Window.open(url, docWindowOptions);
        require('nw.gui').Window.get().close();
    }

    
    function pcBody() {
        var span = $('<img class="" src="" id="Verify" alt="看不清,换一张"/>').css({'float': 'right', 'height': '34px'});
        $('#winTop').css('display', "");
        $("div.main-container > div:first-child").remove();
        $("div.main-content").css('padding', '0xp 30px');
        $("div.main-content > div:first-child").removeClass('row');
        $("div.main-content > div:first-child > div:first-child").removeClass('col-sm-12').removeAttr('style');
        $('#login-box').css('overflow', 'hidden');
        $("#loginFrom > div:first-child").css('padding', '10px');
        $('div.input-icon.input-icon-right.no-padding-right').css({"padding": "0px", "margin-top": "30px", "width": "100%"});
        $('#nowCode').css({'width': '70%', 'float': 'left'});
        $('#Verify').parent().remove();
        $('#newCodeIcon').remove();
        $('#nowCode').after(span);
        $('#loginBtn').parent().removeClass('col-md-2');
        $('.btn-toolbar button').css({'float': 'left','width': '32%'});
        $('#changetoqrcode').css({'float': 'left', 'padding': '3px', 'width': '48%'});
        $('#icon').remove();
        $('#name').parent().remove();
        $('#ename').parent().remove();
        $("#unamePwdContainer").css('margin-top', '14%');
        $("#unamePwdContainer > div:first-child").removeClass('clearfix').removeAttr("style");
        $("#unamePwdContainer > div:first-child > div:first-child").css({'padding': '0px', 'margin-top': '30px'});
        $("#unamePwdContainer").find(".col-xs-8").removeClass('col-xs-8');
        $('#dloginContainer').removeClass('clearfix').css({'margin': '', 'text-align': 'center'});
        $('#dloginContainer div:first-child').removeClass('login_content');
        $('.slide').css('display', 'none');
        $('body').css('display', 'block');
        $('.login-layout').css('background-color', 'white');
        $('.main-content #login-box .login_content').css({'width': '100%', 'border': '0px'});
        $('.main-content #login-box .clearfix').css('overflow', 'hidden');

    }

    document.onkeydown = function (e) {
        var _e = e || event;
        if (_e.keyCode == 13) {
            login();
            return false;
        }
    };
});
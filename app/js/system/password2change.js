/** app/js/system/password2change.js —— 修改密码
 * 规则对齐 WebContent/password-change.html 模式一（我知道旧密码，密码加固§3.5）：
 *   password    = 旧密码 MD5（AppMD5.hex，与旧 flcry 一致：大写十六进制）
 *   newPassword = 新密码明文（服务端强度校验后 PBKDF2 落库；只传哈希 rePassword 的老请求会被拒）
 * 新密码五项：≥8位 + 大写 + 小写 + 数字 + 特殊字符(!@#$%^&*)，最终以服务端 PasswordHasher.checkStrength 为准
 * 模式二（短信免旧密 changePasswordForRestricted）仅受限令牌可用，已登录的正常会话会被拒(110050)，故此页不提供 */
app.ready(function () {
layui.use(['layer', 'jquery'], function () {
    var layer = layui.layer, $ = layui.jquery;

    var RULES = [
        { id: '#req-length',    test: function (p) { return p.length >= 8; } },
        { id: '#req-lowercase', test: function (p) { return /[a-z]/.test(p); } },
        { id: '#req-uppercase', test: function (p) { return /[A-Z]/.test(p); } },
        { id: '#req-number',    test: function (p) { return /\d/.test(p); } },
        { id: '#req-special',   test: function (p) { return /[!@#$%^&*]/.test(p); } }
    ];

    // 逐项检查并刷新要求列表的状态，全部满足返回 true
    function validatePassword(pwd) {
        var ok = true;
        $.each(RULES, function (i, r) {
            var met = r.test(pwd);
            $(r.id).toggleClass('met', met);
            if (!met) ok = false;
        });
        return ok;
    }

    $('#password').on('input', function () { validatePassword($(this).val()); });

    $('#btnSave').on('click', function () {
        if (app.validate('changePasswordForm')) return;

        var oldPwd = $('#oldPassword').val();
        var newPwd = $('#password').val();
        var rePwd = $('#rePassword').val();

        // 校验顺序与文案对齐 WebContent/password-change.html（模式一：我知道旧密码）
        if (!oldPwd) { app.showAlert(app.warning, '请填写旧密码'); return; }
        if (!newPwd || !rePwd) { app.showAlert(app.warning, '请填写完整'); return; }
        if (!validatePassword(newPwd)) { app.showAlert(app.error, '新密码强度不足: 需至少8位, 且包含大小写字母/数字/特殊字符(!@#$%^&*)'); return; }
        if (newPwd !== rePwd) { app.showAlert(app.warning, '两次输入的新密码不一致'); return; }

        var params = {
            'password': AppMD5.hex(oldPwd),
            'newPassword': newPwd
        };

        // 改密成功后服务端会踢掉全部会话（revokeUser），需重新登录
        app.post({ url: 'changePassword.do', server: 'communion' }, params, function (res) {
            app.showAlert(app.success, '密码修改成功，请重新登录');
            setTimeout(function () { app.logout(); }, 2000);
        });
    });

    $('#btnReset').on('click', function () {
        $('#password').val('');
        $('#rePassword').val('');
        validatePassword('');
    });
});
}); // end app.ready

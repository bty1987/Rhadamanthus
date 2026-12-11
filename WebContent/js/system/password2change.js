jQuery(function($) {

    var password = {
        password: "",
        rePassword: "",
        sameFalg: true,
    };

    $("#rePassword").on("blur", function() {

        $this = $(this);
        if ($("#password").val() == $this.val()) {
            com.clearValidator("#rePassword", true);
            password.sameFalg = true;
        } else {
            com.showTips($this, "两次输入的新密码不一致", true);
            password.sameFalg = false;
        }
    });

    $("#saveBtn").on("click", function(e) {
        
        if (com.validate("changePasswordContent")) {
            return false;
        }

        // 校验顺序与文案对齐 WebContent/password-change.html(模式一: 我知道旧密码)
        if (!$("#oldPassword").val()) {
            com.showAlert(com.error, "请填写旧密码");
            return false;
        }
        if (!$("#password").val() || !$("#rePassword").val()) {
            com.showAlert(com.error, "请填写完整");
            return false;
        }
        if (!validatePassword($("#password").val())) {
            com.showAlert(com.error, "新密码强度不足: 需至少8位, 且包含大小写字母/数字/特殊字符(!@#$%^&*)");
            return false;
        }
        if ($("#password").val() != $("#rePassword").val()) {
            com.showAlert(com.error, "两次输入的新密码不一致");
            return false;
        }
        
        // 密码加固§3.5: 旧密码仍提交哈希(flcry=MD5), 新密码必须明文提交(服务端强度校验后 PBKDF2 落库, 仅传哈希的老请求被拒)
        var param = {
            "password": flcry($("#oldPassword").val()),
            "newPassword": $("#password").val()
        };


        com.post(api.personel.changePassword, param, function(res) {

            if (parent.window.isPC) {
                nwRestart();
            } else {
                window.location.href = '/';
            }
        });
    });

    // 新密码逐项提示(对齐 password-change.html: 满足的项变绿)
    $("#password").on("input", function() {

        var v = $(this).val();
        var checks = {
            "#req-length": v.length >= 8,
            "#req-lowercase": /[a-z]/.test(v),
            "#req-uppercase": /[A-Z]/.test(v),
            "#req-number": /\d/.test(v),
            "#req-special": /[!@#$%^&*]/.test(v)
        };

        $.each(checks, function(id, ok) {
            $(id).css("color", ok ? "#82af6f" : "");
        });
    });

    $("#reset").on("click", function(e) {

        $("#password").val("").trigger("input");
        $("#rePassword").val("");
    });

    function validatePassword(password) {

        // 检查各项要求
        var hasMinLength = password.length >= 8;
        var hasLowercase = /[a-z]/.test(password);
        var hasUppercase = /[A-Z]/.test(password);
        var hasNumber = /\d/.test(password);
        var hasSpecial = /[!@#$%^&*]/.test(password);

        // 计算密码强度
        var strength = 0;
        if (hasMinLength)
            strength++;
        if (hasLowercase)
            strength++;
        if (hasUppercase)
            strength++;
        if (hasNumber)
            strength++;
        if (hasSpecial)
            strength++;

        return strength == 5;
    }

});
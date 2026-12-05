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
            com.showTips($this, "两次密码不匹配", true);
            password.sameFalg = false;
        }
    });

    $("#saveBtn").on("click", function(e) {
        
        if (com.validate("changePasswordContent") || !password.sameFalg) {
            return false;
        }
        
        // 密码加固§3.5: 旧密码仍提交哈希(flcry=MD5), 新密码必须明文提交(服务端强度校验后 PBKDF2 落库, 仅传哈希的老请求被拒)
        var param = {
            "password": flcry($("#oldPassword").val()),
            "newPassword": $("#password").val()
        };
        
        if(!validatePassword($("#password").val())){
            com.showAlert(com.error, "新密码强度不足");
            return false;
        }

        com.post(api.personel.changePassword, param, function(res) {

            if (parent.window.isPC) {
                nwRestart();
            } else {
                window.location.href = '/';
            }
        });
    });

    $("#reset").on("click", function(e) {

        $("#password").val("");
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
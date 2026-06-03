package com.crazyworldcup.server.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Schema(description = "普通用户找回密码参数")
public class ForgotPasswordDTO {

    @Schema(description = "用户昵称")
    @NotBlank(message = "用户昵称不能为空")
    @Size(max = 64, message = "用户昵称长度不能超过 64 位")
    private String nickname;

    @Schema(description = "已绑定手机号，可选")
    @Size(max = 32, message = "手机号长度不能超过 32 位")
    private String phone;

    @Schema(description = "已绑定邮箱，可选")
    @Size(max = 128, message = "邮箱长度不能超过 128 位")
    private String email;

    @Schema(description = "新密码")
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 64, message = "新密码长度需要在 6 到 64 位之间")
    private String newPassword;

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}

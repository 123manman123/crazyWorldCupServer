package com.crazyworldcup.server.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Schema(description = "普通用户注册参数")
public class UserRegisterDTO {

    @Schema(description = "用户昵称")
    @NotBlank(message = "用户昵称不能为空")
    @Size(max = 64, message = "用户昵称长度不能超过 64 位")
    private String nickname;

    @Schema(description = "登录密码")
    @NotBlank(message = "登录密码不能为空")
    @Size(min = 6, max = 64, message = "登录密码长度需要在 6 到 64 位之间")
    private String password;

    @Schema(description = "手机号，可选但建议填写，用于找回密码")
    @Size(max = 32, message = "手机号长度不能超过 32 位")
    private String phone;

    @Schema(description = "邮箱，可选但建议填写，用于找回密码")
    @Size(max = 128, message = "邮箱长度不能超过 128 位")
    private String email;

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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
}

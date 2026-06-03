package com.crazyworldcup.server.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Schema(description = "管理员登录参数")
public class AdminLoginDTO {

    @Schema(description = "管理员账号")
    @NotBlank(message = "管理员账号不能为空")
    @Size(max = 64, message = "管理员账号长度不能超过 64 位")
    private String username;

    @Schema(description = "管理员密码")
    @NotBlank(message = "管理员密码不能为空")
    @Size(max = 64, message = "管理员密码长度不能超过 64 位")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

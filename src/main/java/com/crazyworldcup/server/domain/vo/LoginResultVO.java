package com.crazyworldcup.server.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "登录结果")
public class LoginResultVO extends CurrentUserVO {

    @Schema(description = "访问令牌")
    private String accessToken;

    @Schema(description = "令牌过期秒数")
    private Long expiresIn;

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }
}

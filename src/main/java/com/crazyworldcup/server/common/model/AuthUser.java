package com.crazyworldcup.server.common.model;

public class AuthUser {

    private Long userId;
    private Integer role;
    private Integer status;
    private String accessToken;

    public AuthUser() {
    }

    public AuthUser(Long userId, Integer role, Integer status) {
        this.userId = userId;
        this.role = role;
        this.status = status;
    }

    public AuthUser(Long userId, Integer role, Integer status, String accessToken) {
        this.userId = userId;
        this.role = role;
        this.status = status;
        this.accessToken = accessToken;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getRole() {
        return role;
    }

    public void setRole(Integer role) {
        this.role = role;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
}

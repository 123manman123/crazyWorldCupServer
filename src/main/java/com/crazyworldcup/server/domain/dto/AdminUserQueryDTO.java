package com.crazyworldcup.server.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
@Schema(description = "后台用户列表查询参数")
public class AdminUserQueryDTO {

    @Schema(description = "管理员用户 ID，可选，默认使用当前登录用户")
    private Long operatorUserId;

    @Schema(description = "当前页码")
    @Min(value = 1, message = "当前页码不能小于 1")
    private long current = 1;

    @Schema(description = "每页条数")
    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 100, message = "每页条数不能大于 100")
    private long size = 10;

    @Schema(description = "关键词，支持昵称和手机号模糊搜索")
    private String keyword;

    @Schema(description = "用户状态，0-禁用，1-正常")
    private Integer status;

    @Schema(description = "用户类型，0-游客，1-管理员，默认查游客")
    private Integer userType = 0;

    public Long getOperatorUserId() {
        return operatorUserId;
    }

    public void setOperatorUserId(Long operatorUserId) {
        this.operatorUserId = operatorUserId;
    }

    public long getCurrent() {
        return current;
    }

    public void setCurrent(long current) {
        this.current = current;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getUserType() {
        return userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }
}

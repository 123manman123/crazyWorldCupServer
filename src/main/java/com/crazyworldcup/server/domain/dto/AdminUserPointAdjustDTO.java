package com.crazyworldcup.server.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Schema(description = "后台调整用户积分参数")
public class AdminUserPointAdjustDTO {

    @Schema(description = "管理员用户 ID，可选，默认使用当前登录用户")
    private Long operatorUserId;

    @Schema(description = "积分变动值，正数表示增加，负数表示扣减")
    @NotNull(message = "积分变动值不能为空")
    @Min(value = -100000, message = "积分变动值不能小于 -100000")
    @Max(value = 100000, message = "积分变动值不能大于 100000")
    private Integer changePoints;

    @Schema(description = "积分调整备注")
    private String remark;

    public Long getOperatorUserId() {
        return operatorUserId;
    }

    public void setOperatorUserId(Long operatorUserId) {
        this.operatorUserId = operatorUserId;
    }

    public Integer getChangePoints() {
        return changePoints;
    }

    public void setChangePoints(Integer changePoints) {
        this.changePoints = changePoints;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}

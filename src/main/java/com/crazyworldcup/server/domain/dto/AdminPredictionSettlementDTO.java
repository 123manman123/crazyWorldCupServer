package com.crazyworldcup.server.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "管理员竞猜结算参数")
public class AdminPredictionSettlementDTO {

    @Schema(description = "管理员用户 ID，可选，默认使用当前登录管理员")
    private Long operatorUserId;

    @Schema(description = "是否强制重算，true 时会按当前比赛结果重算所有竞猜")
    private Boolean forceResettle = false;

    public Long getOperatorUserId() {
        return operatorUserId;
    }

    public void setOperatorUserId(Long operatorUserId) {
        this.operatorUserId = operatorUserId;
    }

    public Boolean getForceResettle() {
        return forceResettle;
    }

    public void setForceResettle(Boolean forceResettle) {
        this.forceResettle = forceResettle;
    }
}

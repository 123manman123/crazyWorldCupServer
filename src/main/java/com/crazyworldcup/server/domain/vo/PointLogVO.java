package com.crazyworldcup.server.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "积分流水")
public class PointLogVO {

    @Schema(description = "流水 ID")
    private Long id;

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "变更类型，1-增加")
    private Integer changeType;

    @Schema(description = "本次变更积分")
    private Integer changePoints;

    @Schema(description = "变更后积分余额")
    private Integer balanceAfter;

    @Schema(description = "来源类型，例如 PREDICTION")
    private String sourceType;

    @Schema(description = "来源业务 ID")
    private Long sourceId;

    @Schema(description = "备注说明")
    private String remark;

    @Schema(description = "创建时间")
    private Long createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getChangeType() {
        return changeType;
    }

    public void setChangeType(Integer changeType) {
        this.changeType = changeType;
    }

    public Integer getChangePoints() {
        return changePoints;
    }

    public void setChangePoints(Integer changePoints) {
        this.changePoints = changePoints;
    }

    public Integer getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(Integer balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public Long getSourceId() {
        return sourceId;
    }

    public void setSourceId(Long sourceId) {
        this.sourceId = sourceId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }
}

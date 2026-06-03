package com.crazyworldcup.server.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "管理员查看竞猜结算明细")
public class AdminPredictionSettlementRecordVO {

    @Schema(description = "竞猜记录 ID")
    private Long id;

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "竞猜类型")
    private Integer predictType;

    @Schema(description = "预测主队比分")
    private Integer predictHomeScore;

    @Schema(description = "预测客队比分")
    private Integer predictAwayScore;

    @Schema(description = "预测赛果")
    private String predictOutcome;

    @Schema(description = "结算状态")
    private Integer settleStatus;

    @Schema(description = "奖励积分")
    private Integer rewardPoints;

    @Schema(description = "实际主队比分")
    private Integer actualHomeScore;

    @Schema(description = "实际客队比分")
    private Integer actualAwayScore;

    @Schema(description = "结算说明")
    private String settleRemark;

    @Schema(description = "提交时间")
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

    public Integer getPredictType() {
        return predictType;
    }

    public void setPredictType(Integer predictType) {
        this.predictType = predictType;
    }

    public Integer getPredictHomeScore() {
        return predictHomeScore;
    }

    public void setPredictHomeScore(Integer predictHomeScore) {
        this.predictHomeScore = predictHomeScore;
    }

    public Integer getPredictAwayScore() {
        return predictAwayScore;
    }

    public void setPredictAwayScore(Integer predictAwayScore) {
        this.predictAwayScore = predictAwayScore;
    }

    public String getPredictOutcome() {
        return predictOutcome;
    }

    public void setPredictOutcome(String predictOutcome) {
        this.predictOutcome = predictOutcome;
    }

    public Integer getSettleStatus() {
        return settleStatus;
    }

    public void setSettleStatus(Integer settleStatus) {
        this.settleStatus = settleStatus;
    }

    public Integer getRewardPoints() {
        return rewardPoints;
    }

    public void setRewardPoints(Integer rewardPoints) {
        this.rewardPoints = rewardPoints;
    }

    public Integer getActualHomeScore() {
        return actualHomeScore;
    }

    public void setActualHomeScore(Integer actualHomeScore) {
        this.actualHomeScore = actualHomeScore;
    }

    public Integer getActualAwayScore() {
        return actualAwayScore;
    }

    public void setActualAwayScore(Integer actualAwayScore) {
        this.actualAwayScore = actualAwayScore;
    }

    public String getSettleRemark() {
        return settleRemark;
    }

    public void setSettleRemark(String settleRemark) {
        this.settleRemark = settleRemark;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }
}

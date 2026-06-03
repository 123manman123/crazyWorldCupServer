package com.crazyworldcup.server.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "竞猜结算结果")
public class PredictionSettlementResultVO {

    @Schema(description = "比赛 ID")
    private Long matchId;

    @Schema(description = "比赛编号")
    private String matchNo;

    @Schema(description = "是否强制重算")
    private Boolean forceResettle;

    @Schema(description = "比赛竞猜总数")
    private Integer totalPredictionCount;

    @Schema(description = "本次处理的竞猜数")
    private Integer processedPredictionCount;

    @Schema(description = "本次命中的竞猜数")
    private Integer rewardedPredictionCount;

    @Schema(description = "本次积分净变动")
    private Integer totalRewardPoints;

    public Long getMatchId() {
        return matchId;
    }

    public void setMatchId(Long matchId) {
        this.matchId = matchId;
    }

    public String getMatchNo() {
        return matchNo;
    }

    public void setMatchNo(String matchNo) {
        this.matchNo = matchNo;
    }

    public Boolean getForceResettle() {
        return forceResettle;
    }

    public void setForceResettle(Boolean forceResettle) {
        this.forceResettle = forceResettle;
    }

    public Integer getTotalPredictionCount() {
        return totalPredictionCount;
    }

    public void setTotalPredictionCount(Integer totalPredictionCount) {
        this.totalPredictionCount = totalPredictionCount;
    }

    public Integer getProcessedPredictionCount() {
        return processedPredictionCount;
    }

    public void setProcessedPredictionCount(Integer processedPredictionCount) {
        this.processedPredictionCount = processedPredictionCount;
    }

    public Integer getRewardedPredictionCount() {
        return rewardedPredictionCount;
    }

    public void setRewardedPredictionCount(Integer rewardedPredictionCount) {
        this.rewardedPredictionCount = rewardedPredictionCount;
    }

    public Integer getTotalRewardPoints() {
        return totalRewardPoints;
    }

    public void setTotalRewardPoints(Integer totalRewardPoints) {
        this.totalRewardPoints = totalRewardPoints;
    }
}

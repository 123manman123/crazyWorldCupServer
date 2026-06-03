package com.crazyworldcup.server.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "批量竞猜结算结果")
public class BatchPredictionSettlementResultVO {

    @Schema(description = "扫描到可结算的比赛场次")
    private Integer eligibleMatchCount;

    @Schema(description = "实际处理的比赛场次")
    private Integer processedMatchCount;

    @Schema(description = "实际处理的竞猜条数")
    private Integer processedPredictionCount;

    @Schema(description = "命中的竞猜条数")
    private Integer rewardedPredictionCount;

    @Schema(description = "本次累计奖励积分")
    private Integer totalRewardPoints;

    @Schema(description = "各比赛结算结果")
    private List<PredictionSettlementResultVO> matchResults;

    public Integer getEligibleMatchCount() {
        return eligibleMatchCount;
    }

    public void setEligibleMatchCount(Integer eligibleMatchCount) {
        this.eligibleMatchCount = eligibleMatchCount;
    }

    public Integer getProcessedMatchCount() {
        return processedMatchCount;
    }

    public void setProcessedMatchCount(Integer processedMatchCount) {
        this.processedMatchCount = processedMatchCount;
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

    public List<PredictionSettlementResultVO> getMatchResults() {
        return matchResults;
    }

    public void setMatchResults(List<PredictionSettlementResultVO> matchResults) {
        this.matchResults = matchResults;
    }
}

package com.crazyworldcup.server.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "管理员竞猜结算比赛概览")
public class AdminPredictionSettlementMatchVO {

    @Schema(description = "比赛 ID")
    private Long matchId;

    @Schema(description = "比赛编号")
    private String matchNo;

    @Schema(description = "比赛阶段")
    private String stage;

    @Schema(description = "小组名称")
    private String groupName;

    @Schema(description = "主队名称")
    private String homeTeamName;

    @Schema(description = "客队名称")
    private String awayTeamName;

    @Schema(description = "主队得分")
    private Integer homeScore;

    @Schema(description = "客队得分")
    private Integer awayScore;

    @Schema(description = "比赛状态")
    private Integer status;

    @Schema(description = "开赛时间")
    private Long kickoffTime;

    @Schema(description = "竞猜总数")
    private Integer totalPredictionCount;

    @Schema(description = "待结算竞猜数")
    private Integer pendingPredictionCount;

    @Schema(description = "已结算竞猜数")
    private Integer settledPredictionCount;

    @Schema(description = "命中竞猜数")
    private Integer rewardedPredictionCount;

    @Schema(description = "当前累计奖励积分")
    private Integer totalRewardPoints;

    @Schema(description = "是否具备结算条件")
    private Boolean canSettle;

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

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getHomeTeamName() {
        return homeTeamName;
    }

    public void setHomeTeamName(String homeTeamName) {
        this.homeTeamName = homeTeamName;
    }

    public String getAwayTeamName() {
        return awayTeamName;
    }

    public void setAwayTeamName(String awayTeamName) {
        this.awayTeamName = awayTeamName;
    }

    public Integer getHomeScore() {
        return homeScore;
    }

    public void setHomeScore(Integer homeScore) {
        this.homeScore = homeScore;
    }

    public Integer getAwayScore() {
        return awayScore;
    }

    public void setAwayScore(Integer awayScore) {
        this.awayScore = awayScore;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getKickoffTime() {
        return kickoffTime;
    }

    public void setKickoffTime(Long kickoffTime) {
        this.kickoffTime = kickoffTime;
    }

    public Integer getTotalPredictionCount() {
        return totalPredictionCount;
    }

    public void setTotalPredictionCount(Integer totalPredictionCount) {
        this.totalPredictionCount = totalPredictionCount;
    }

    public Integer getPendingPredictionCount() {
        return pendingPredictionCount;
    }

    public void setPendingPredictionCount(Integer pendingPredictionCount) {
        this.pendingPredictionCount = pendingPredictionCount;
    }

    public Integer getSettledPredictionCount() {
        return settledPredictionCount;
    }

    public void setSettledPredictionCount(Integer settledPredictionCount) {
        this.settledPredictionCount = settledPredictionCount;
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

    public Boolean getCanSettle() {
        return canSettle;
    }

    public void setCanSettle(Boolean canSettle) {
        this.canSettle = canSettle;
    }
}

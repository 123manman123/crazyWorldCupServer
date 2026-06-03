package com.crazyworldcup.server.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "竞猜记录")
public class PredictionRecordVO {

    @Schema(description = "竞猜记录 ID")
    private Long id;

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "比赛 ID")
    private Long matchId;

    @Schema(description = "比赛编号")
    private String matchNo;

    @Schema(description = "主队名称")
    private String homeTeamName;

    @Schema(description = "客队名称")
    private String awayTeamName;

    @Schema(description = "开赛时间")
    private Long kickoffTime;

    @Schema(description = "竞猜类型，1-比分竞猜，2-胜平负竞猜")
    private Integer predictType;

    @Schema(description = "预测主队比分")
    private Integer predictHomeScore;

    @Schema(description = "预测客队比分")
    private Integer predictAwayScore;

    @Schema(description = "预测结果，HOME_WIN、DRAW、AWAY_WIN")
    private String predictOutcome;

    @Schema(description = "结算状态，0-待结算，1-已结算")
    private Integer settleStatus;

    @Schema(description = "奖励积分")
    private Integer rewardPoints;

    @Schema(description = "实际比分-主队")
    private Integer actualHomeScore;

    @Schema(description = "实际比分-客队")
    private Integer actualAwayScore;

    @Schema(description = "结算说明")
    private String settleRemark;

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

    public Long getKickoffTime() {
        return kickoffTime;
    }

    public void setKickoffTime(Long kickoffTime) {
        this.kickoffTime = kickoffTime;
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

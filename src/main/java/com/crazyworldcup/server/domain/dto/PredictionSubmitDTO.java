package com.crazyworldcup.server.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "提交竞猜参数")
public class PredictionSubmitDTO {

    @Schema(description = "用户 ID，可选，默认使用当前登录用户")
    private Long userId;

    @Schema(description = "比赛 ID")
    @javax.validation.constraints.NotNull(message = "比赛 ID 不能为空")
    private Long matchId;

    @Schema(description = "竞猜类型，1-比分竞猜，2-胜平负竞猜")
    @javax.validation.constraints.NotNull(message = "竞猜类型不能为空")
    private Integer predictType;

    @Schema(description = "预测主队比分，比分竞猜时必填")
    private Integer predictHomeScore;

    @Schema(description = "预测客队比分，比分竞猜时必填")
    private Integer predictAwayScore;

    @Schema(description = "预测结果，胜平负竞猜时传 HOME_WIN、DRAW、AWAY_WIN")
    private String predictOutcome;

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
}

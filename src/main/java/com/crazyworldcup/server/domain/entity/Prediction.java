package com.crazyworldcup.server.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "竞猜记录实体")
@TableName("prediction")
public class Prediction {

    @Schema(description = "竞猜主键 ID")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "比赛 ID")
    private Long matchId;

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

    @Schema(description = "创建时间")
    private Long createdAt;

    @Schema(description = "更新时间")
    private Long updatedAt;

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

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    public Long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Long updatedAt) {
        this.updatedAt = updatedAt;
    }
}

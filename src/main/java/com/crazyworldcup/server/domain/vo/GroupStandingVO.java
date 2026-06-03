package com.crazyworldcup.server.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "积分榜条目")
public class GroupStandingVO {

    @Schema(description = "积分榜记录 ID")
    private Long id;

    @Schema(description = "小组名称")
    private String groupName;

    @Schema(description = "球队 ID")
    private Long teamId;

    @Schema(description = "球队名称")
    private String teamName;

    @Schema(description = "已赛场次")
    private Integer played;

    @Schema(description = "胜场数")
    private Integer winCount;

    @Schema(description = "平局场数")
    private Integer drawCount;

    @Schema(description = "负场数")
    private Integer loseCount;

    @Schema(description = "进球数")
    private Integer goalsFor;

    @Schema(description = "失球数")
    private Integer goalsAgainst;

    @Schema(description = "净胜球")
    private Integer goalDifference;

    @Schema(description = "积分")
    private Integer points;

    @Schema(description = "小组排名")
    private Integer rankNo;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Long getTeamId() {
        return teamId;
    }

    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public Integer getPlayed() {
        return played;
    }

    public void setPlayed(Integer played) {
        this.played = played;
    }

    public Integer getWinCount() {
        return winCount;
    }

    public void setWinCount(Integer winCount) {
        this.winCount = winCount;
    }

    public Integer getDrawCount() {
        return drawCount;
    }

    public void setDrawCount(Integer drawCount) {
        this.drawCount = drawCount;
    }

    public Integer getLoseCount() {
        return loseCount;
    }

    public void setLoseCount(Integer loseCount) {
        this.loseCount = loseCount;
    }

    public Integer getGoalsFor() {
        return goalsFor;
    }

    public void setGoalsFor(Integer goalsFor) {
        this.goalsFor = goalsFor;
    }

    public Integer getGoalsAgainst() {
        return goalsAgainst;
    }

    public void setGoalsAgainst(Integer goalsAgainst) {
        this.goalsAgainst = goalsAgainst;
    }

    public Integer getGoalDifference() {
        return goalDifference;
    }

    public void setGoalDifference(Integer goalDifference) {
        this.goalDifference = goalDifference;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public Integer getRankNo() {
        return rankNo;
    }

    public void setRankNo(Integer rankNo) {
        this.rankNo = rankNo;
    }
}

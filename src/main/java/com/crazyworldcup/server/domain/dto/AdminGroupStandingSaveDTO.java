package com.crazyworldcup.server.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Schema(description = "后台积分榜保存参数")
public class AdminGroupStandingSaveDTO {

    @NotBlank(message = "小组名称不能为空")
    @Size(max = 32, message = "小组名称长度不能超过 32")
    private String groupName;

    @Schema(description = "球队 ID，可选")
    private Long teamId;

    @NotBlank(message = "球队名称不能为空")
    @Size(max = 64, message = "球队名称长度不能超过 64")
    private String teamName;

    @NotNull(message = "已赛场次不能为空")
    @Min(value = 0, message = "已赛场次不能小于 0")
    private Integer played;

    @NotNull(message = "胜场数不能为空")
    @Min(value = 0, message = "胜场数不能小于 0")
    private Integer winCount;

    @NotNull(message = "平局场数不能为空")
    @Min(value = 0, message = "平局场数不能小于 0")
    private Integer drawCount;

    @NotNull(message = "负场数不能为空")
    @Min(value = 0, message = "负场数不能小于 0")
    private Integer loseCount;

    @NotNull(message = "进球数不能为空")
    @Min(value = 0, message = "进球数不能小于 0")
    private Integer goalsFor;

    @NotNull(message = "失球数不能为空")
    @Min(value = 0, message = "失球数不能小于 0")
    private Integer goalsAgainst;

    @NotNull(message = "小组排名不能为空")
    @Min(value = 1, message = "小组排名不能小于 1")
    private Integer rankNo;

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

    public Integer getRankNo() {
        return rankNo;
    }

    public void setRankNo(Integer rankNo) {
        this.rankNo = rankNo;
    }
}

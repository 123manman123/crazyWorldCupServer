package com.crazyworldcup.server.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "比赛详情")
public class MatchDetailVO {

    @Schema(description = "比赛 ID")
    private Long id;

    @Schema(description = "比赛编号")
    private String matchNo;

    @Schema(description = "比赛阶段")
    private String stage;

    @Schema(description = "所属小组")
    private String groupName;

    @Schema(description = "主队名称")
    private String homeTeamName;

    @Schema(description = "客队名称")
    private String awayTeamName;

    @Schema(description = "主队得分")
    private Integer homeScore;

    @Schema(description = "客队得分")
    private Integer awayScore;

    @Schema(description = "比赛状态，0-未开始，1-进行中，2-已结束")
    private Integer status;

    @Schema(description = "开赛时间")
    private Long kickoffTime;

    @Schema(description = "球场名称")
    private String stadium;

    @Schema(description = "比赛城市")
    private String city;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getStadium() {
        return stadium;
    }

    public void setStadium(String stadium) {
        this.stadium = stadium;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}

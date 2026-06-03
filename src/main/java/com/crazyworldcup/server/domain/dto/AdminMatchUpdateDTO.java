package com.crazyworldcup.server.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Schema(description = "管理员更新比赛信息参数")
public class AdminMatchUpdateDTO {

    @Schema(description = "比赛编号")
    @NotBlank(message = "比赛编号不能为空")
    @Size(max = 64, message = "比赛编号长度不能超过 64")
    private String matchNo;

    @Schema(description = "比赛阶段")
    @NotBlank(message = "比赛阶段不能为空")
    @Size(max = 64, message = "比赛阶段长度不能超过 64")
    private String stage;

    @Schema(description = "小组名称")
    @Size(max = 32, message = "小组名称长度不能超过 32")
    private String groupName;

    @Schema(description = "主队名称")
    @NotBlank(message = "主队名称不能为空")
    @Size(max = 64, message = "主队名称长度不能超过 64")
    private String homeTeamName;

    @Schema(description = "客队名称")
    @NotBlank(message = "客队名称不能为空")
    @Size(max = 64, message = "客队名称长度不能超过 64")
    private String awayTeamName;

    @Schema(description = "主队得分")
    private Integer homeScore;

    @Schema(description = "客队得分")
    private Integer awayScore;

    @Schema(description = "比赛状态，0-未开始，1-进行中，2-已结束")
    @NotNull(message = "比赛状态不能为空")
    private Integer status;

    @Schema(description = "开赛时间，毫秒时间戳")
    @NotNull(message = "开赛时间不能为空")
    private Long kickoffTime;

    @Schema(description = "球场名称")
    @Size(max = 128, message = "球场名称长度不能超过 128")
    private String stadium;

    @Schema(description = "比赛城市")
    @Size(max = 64, message = "比赛城市长度不能超过 64")
    private String city;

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

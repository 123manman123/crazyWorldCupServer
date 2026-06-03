package com.crazyworldcup.server.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.time.LocalDate;

@Schema(description = "比赛列表查询参数")
public class MatchQueryDTO {

    @Schema(description = "当前页码")
    @Min(value = 1, message = "当前页码不能小于 1")
    private long current = 1;

    @Schema(description = "每页条数")
    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 100, message = "每页条数不能大于 100")
    private long size = 10;

    @Schema(description = "比赛阶段，例如 Group Stage、Round of 16")
    private String stage;

    @Schema(description = "小组名称，例如 Group A")
    private String groupName;

    @Schema(description = "比赛状态，0-未开始，1-进行中，2-已结束")
    private Integer status;

    @Schema(description = "球队名称，支持主客队模糊匹配")
    private String teamName;

    @Schema(description = "比赛日期，格式 yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate matchDate;

    public long getCurrent() {
        return current;
    }

    public void setCurrent(long current) {
        this.current = current;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public LocalDate getMatchDate() {
        return matchDate;
    }

    public void setMatchDate(LocalDate matchDate) {
        this.matchDate = matchDate;
    }
}

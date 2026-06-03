package com.crazyworldcup.server.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "积分榜查询参数")
public class GroupStandingQueryDTO {

    @Schema(description = "小组名称，例如 Group A")
    private String groupName;

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
}

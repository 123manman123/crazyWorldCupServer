package com.crazyworldcup.server.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@Schema(description = "后台积分流水查询参数")
public class AdminPointLogQueryDTO {

    @Min(value = 1, message = "当前页码不能小于 1")
    private long current = 1;

    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 100, message = "每页条数不能大于 100")
    private long size = 10;

    @Schema(description = "用户关键字，支持昵称和手机号")
    private String keyword;

    @Schema(description = "变更类型，1-增加，2-扣减")
    private Integer changeType;

    @Schema(description = "来源类型")
    private String sourceType;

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

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer getChangeType() {
        return changeType;
    }

    public void setChangeType(Integer changeType) {
        this.changeType = changeType;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }
}

package com.crazyworldcup.server.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@Schema(description = "资讯列表查询参数")
public class NewsQueryDTO {

    @Schema(description = "当前页码")
    @Min(value = 1, message = "当前页码不能小于 1")
    private long current = 1;

    @Schema(description = "每页条数")
    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 100, message = "每页条数不能大于 100")
    private long size = 10;

    @Schema(description = "资讯分类，例如 赛事战报、焦点冷门")
    private String category;

    @Schema(description = "关键词，支持标题和摘要模糊搜索")
    private String keyword;

    @Schema(description = "资讯状态，1 表示已发布")
    private Integer status;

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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}

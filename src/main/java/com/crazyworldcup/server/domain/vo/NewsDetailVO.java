package com.crazyworldcup.server.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;


@Schema(description = "资讯详情")
public class NewsDetailVO {

    @Schema(description = "资讯 ID")
    private Long id;

    @Schema(description = "资讯标题")
    private String title;

    @Schema(description = "资讯摘要")
    private String summary;

    @Schema(description = "资讯正文")
    private String content;

    @Schema(description = "资讯分类")
    private String category;

    @Schema(description = "封面图地址")
    private String coverImage;

    @Schema(description = "资讯状态，1-已发布")
    private Integer status;

    @Schema(description = "是否置顶，0-否，1-是")
    private Integer isTop;

    @Schema(description = "发布时间")
    private Long publishTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getIsTop() {
        return isTop;
    }

    public void setIsTop(Integer isTop) {
        this.isTop = isTop;
    }

    public Long getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(Long publishTime) {
        this.publishTime = publishTime;
    }
}

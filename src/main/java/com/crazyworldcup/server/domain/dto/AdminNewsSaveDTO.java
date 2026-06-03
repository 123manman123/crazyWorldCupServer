package com.crazyworldcup.server.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Schema(description = "管理员保存资讯参数")
public class AdminNewsSaveDTO {

    @Schema(description = "资讯标题")
    @NotBlank(message = "资讯标题不能为空")
    @Size(max = 255, message = "资讯标题长度不能超过 255")
    private String title;

    @Schema(description = "资讯摘要")
    @Size(max = 500, message = "资讯摘要长度不能超过 500")
    private String summary;

    @Schema(description = "资讯正文")
    private String content;

    @Schema(description = "资讯分类")
    @Size(max = 64, message = "资讯分类长度不能超过 64")
    private String category;

    @Schema(description = "封面图地址")
    @Size(max = 255, message = "封面图地址长度不能超过 255")
    private String coverImage;

    @Schema(description = "资讯状态，0-草稿，1-已发布")
    @NotNull(message = "资讯状态不能为空")
    private Integer status;

    @Schema(description = "是否置顶，0-否，1-是")
    @NotNull(message = "置顶状态不能为空")
    private Integer isTop;

    @Schema(description = "发布时间，毫秒时间戳")
    private Long publishTime;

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

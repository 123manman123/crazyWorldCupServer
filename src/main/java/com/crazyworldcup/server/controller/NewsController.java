package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.NewsQueryDTO;
import com.crazyworldcup.server.domain.vo.NewsDetailVO;
import com.crazyworldcup.server.domain.vo.NewsListItemVO;
import com.crazyworldcup.server.service.NewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@ApiAccess
@Tag(name = "资讯接口", description = "提供世界杯资讯列表和资讯详情查询能力")
@Validated
@RestController
@RequestMapping("/news")
public class NewsController {

    private final NewsService newsService;

    public NewsController(NewsService newsService) {
        this.newsService = newsService;
    }

    @Operation(summary = "分页查询资讯列表", description = "支持按分类、关键词和状态筛选资讯内容")
    @GetMapping
    public ApiResponse<PageResponse<NewsListItemVO>> pageNews(@ParameterObject @Validated NewsQueryDTO queryDTO) {
        return ApiResponse.success(newsService.pageNews(queryDTO));
    }

    @Operation(summary = "查询资讯详情", description = "根据资讯 ID 获取新闻正文和发布时间等详细内容")
    @GetMapping("/{id}")
    public ApiResponse<NewsDetailVO> getNewsDetail(@Parameter(description = "资讯 ID") @PathVariable Long id) {
        return ApiResponse.success(newsService.getNewsDetail(id));
    }
}

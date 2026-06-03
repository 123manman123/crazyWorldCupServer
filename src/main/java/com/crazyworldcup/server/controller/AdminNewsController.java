package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.constant.RoleConstant;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminNewsSaveDTO;
import com.crazyworldcup.server.domain.dto.NewsQueryDTO;
import com.crazyworldcup.server.domain.vo.NewsDetailVO;
import com.crazyworldcup.server.domain.vo.NewsListItemVO;
import com.crazyworldcup.server.service.NewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@ApiAccess(login = true, role = RoleConstant.ADMIN)
@Tag(name = "后台资讯管理接口", description = "提供管理员对资讯进行查询、创建、编辑和删除能力")
@Validated
@RestController
@RequestMapping("/admin/news")
public class AdminNewsController {

    private final NewsService newsService;

    public AdminNewsController(NewsService newsService) {
        this.newsService = newsService;
    }

    @Operation(summary = "分页查询资讯列表", description = "管理员可按分类、关键字和状态筛选资讯")
    @GetMapping
    public ApiResponse<PageResponse<NewsListItemVO>> pageNews(@ParameterObject @Validated NewsQueryDTO queryDTO) {
        return ApiResponse.success(newsService.pageNews(queryDTO));
    }

    @Operation(summary = "查询资讯详情", description = "管理员查看资讯详情")
    @GetMapping("/{id}")
    public ApiResponse<NewsDetailVO> getNewsDetail(@Parameter(description = "资讯 ID") @PathVariable Long id) {
        return ApiResponse.success(newsService.getNewsDetail(id));
    }

    @Operation(summary = "创建资讯", description = "管理员新增资讯")
    @PostMapping
    public ApiResponse<Long> createNews(@Validated @RequestBody AdminNewsSaveDTO saveDTO) {
        return ApiResponse.success("资讯创建成功", newsService.createNews(saveDTO));
    }

    @Operation(summary = "更新资讯", description = "管理员编辑资讯")
    @PutMapping("/{id}")
    public ApiResponse<Void> updateNews(@Parameter(description = "资讯 ID") @PathVariable Long id,
                                        @Validated @RequestBody AdminNewsSaveDTO saveDTO) {
        newsService.updateNews(id, saveDTO);
        return ApiResponse.success("资讯更新成功", null);
    }

    @Operation(summary = "删除资讯", description = "管理员删除资讯")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteNews(@Parameter(description = "资讯 ID") @PathVariable Long id) {
        newsService.deleteNews(id);
        return ApiResponse.success("资讯删除成功", null);
    }
}

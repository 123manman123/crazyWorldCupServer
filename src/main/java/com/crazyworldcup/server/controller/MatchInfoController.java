package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.MatchQueryDTO;
import com.crazyworldcup.server.domain.vo.MatchDetailVO;
import com.crazyworldcup.server.domain.vo.MatchListItemVO;
import com.crazyworldcup.server.service.MatchInfoService;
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
@Tag(name = "比赛接口", description = "提供世界杯赛程列表和比赛详情查询能力")
@Validated
@RestController
@RequestMapping("/matches")
public class MatchInfoController {

    private final MatchInfoService matchInfoService;

    public MatchInfoController(MatchInfoService matchInfoService) {
        this.matchInfoService = matchInfoService;
    }

    @Operation(summary = "分页查询比赛列表", description = "支持按阶段、小组、状态、球队名称和比赛日期筛选比赛")
    @GetMapping
    public ApiResponse<PageResponse<MatchListItemVO>> pageMatches(@ParameterObject @Validated MatchQueryDTO queryDTO) {
        return ApiResponse.success(matchInfoService.pageMatches(queryDTO));
    }

    @Operation(summary = "查询比赛详情", description = "根据比赛 ID 获取单场比赛的详细信息")
    @GetMapping("/{id}")
    public ApiResponse<MatchDetailVO> getMatchDetail(@Parameter(description = "比赛 ID") @PathVariable Long id) {
        return ApiResponse.success(matchInfoService.getMatchDetail(id));
    }
}

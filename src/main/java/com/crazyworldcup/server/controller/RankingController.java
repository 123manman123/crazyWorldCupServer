package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.RankingQueryDTO;
import com.crazyworldcup.server.domain.vo.RankingItemVO;
import com.crazyworldcup.server.service.PointAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@ApiAccess
@Tag(name = "排行榜接口", description = "提供积分排行榜分页查询能力")
@Validated
@RestController
@RequestMapping("/rankings")
public class RankingController {

    private final PointAccountService pointAccountService;

    public RankingController(PointAccountService pointAccountService) {
        this.pointAccountService = pointAccountService;
    }

    @Operation(summary = "分页查询排行榜", description = "按总积分和可用积分倒序返回排行榜数据")
    @GetMapping
    public ApiResponse<PageResponse<RankingItemVO>> pageRanking(@ParameterObject @Validated RankingQueryDTO queryDTO) {
        return ApiResponse.success(pointAccountService.pageRanking(queryDTO));
    }
}

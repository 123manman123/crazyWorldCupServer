package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.constant.RoleConstant;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminMatchUpdateDTO;
import com.crazyworldcup.server.domain.dto.MatchQueryDTO;
import com.crazyworldcup.server.domain.vo.MatchListItemVO;
import com.crazyworldcup.server.service.MatchInfoService;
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
@Tag(name = "后台比赛管理接口", description = "提供管理员查询比赛列表和编辑比赛信息能力")
@Validated
@RestController
@RequestMapping("/admin/matches")
public class AdminMatchController {

    private final MatchInfoService matchInfoService;

    public AdminMatchController(MatchInfoService matchInfoService) {
        this.matchInfoService = matchInfoService;
    }

    @Operation(summary = "分页查询比赛列表", description = "管理员可按阶段、小组、状态、球队和日期筛选比赛")
    @GetMapping
    public ApiResponse<PageResponse<MatchListItemVO>> pageMatches(@ParameterObject @Validated MatchQueryDTO queryDTO) {
        return ApiResponse.success(matchInfoService.pageMatches(queryDTO));
    }

    @Operation(summary = "新增比赛", description = "管理员可新增比赛基础信息、状态、比分和开赛时间")
    @PostMapping
    public ApiResponse<Long> createMatch(@Validated @RequestBody AdminMatchUpdateDTO createDTO) {
        return ApiResponse.success("比赛创建成功", matchInfoService.createMatch(createDTO));
    }

    @Operation(summary = "更新比赛信息", description = "管理员可修改比赛基础信息、比分、状态、开赛时间和场地信息")
    @PutMapping("/{matchId}")
    public ApiResponse<Void> updateMatch(
            @Parameter(description = "比赛 ID") @PathVariable Long matchId,
            @Validated @RequestBody AdminMatchUpdateDTO updateDTO) {
        matchInfoService.updateMatch(matchId, updateDTO);
        return ApiResponse.success("比赛信息更新成功", null);
    }

    @Operation(summary = "删除比赛", description = "管理员可删除没有竞猜记录关联的比赛")
    @DeleteMapping("/{matchId}")
    public ApiResponse<Void> deleteMatch(@Parameter(description = "比赛 ID") @PathVariable Long matchId) {
        matchInfoService.deleteMatch(matchId);
        return ApiResponse.success("比赛删除成功", null);
    }
}

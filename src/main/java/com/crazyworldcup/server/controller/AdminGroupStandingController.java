package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.constant.RoleConstant;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminGroupStandingQueryDTO;
import com.crazyworldcup.server.domain.dto.AdminGroupStandingSaveDTO;
import com.crazyworldcup.server.domain.vo.GroupStandingVO;
import com.crazyworldcup.server.service.GroupStandingService;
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
@Tag(name = "后台积分榜管理接口", description = "提供管理员维护小组积分榜的能力")
@Validated
@RestController
@RequestMapping("/admin/standings")
public class AdminGroupStandingController {

    private final GroupStandingService groupStandingService;

    public AdminGroupStandingController(GroupStandingService groupStandingService) {
        this.groupStandingService = groupStandingService;
    }

    @Operation(summary = "分页查询积分榜", description = "按小组和球队名称筛选后台积分榜数据")
    @GetMapping
    public ApiResponse<PageResponse<GroupStandingVO>> pageStandings(
            @ParameterObject @Validated AdminGroupStandingQueryDTO queryDTO) {
        return ApiResponse.success(groupStandingService.pageAdminStandings(queryDTO));
    }

    @Operation(summary = "新增积分榜记录", description = "管理员新增小组球队积分榜数据，积分和净胜球自动计算")
    @PostMapping
    public ApiResponse<Long> createStanding(@Validated @RequestBody AdminGroupStandingSaveDTO saveDTO) {
        return ApiResponse.success("积分榜记录创建成功", groupStandingService.createStanding(saveDTO));
    }

    @Operation(summary = "更新积分榜记录", description = "管理员更新小组球队积分榜数据，积分和净胜球自动计算")
    @PutMapping("/{id}")
    public ApiResponse<Void> updateStanding(
            @Parameter(description = "积分榜记录 ID") @PathVariable Long id,
            @Validated @RequestBody AdminGroupStandingSaveDTO saveDTO) {
        groupStandingService.updateStanding(id, saveDTO);
        return ApiResponse.success("积分榜记录更新成功", null);
    }

    @Operation(summary = "删除积分榜记录", description = "管理员删除小组球队积分榜记录")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteStanding(@Parameter(description = "积分榜记录 ID") @PathVariable Long id) {
        groupStandingService.deleteStanding(id);
        return ApiResponse.success("积分榜记录删除成功", null);
    }
}

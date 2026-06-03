package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.constant.RoleConstant;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminPointLogQueryDTO;
import com.crazyworldcup.server.domain.vo.AdminPointLogItemVO;
import com.crazyworldcup.server.service.PointLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@ApiAccess(login = true, role = RoleConstant.ADMIN)
@Tag(name = "后台积分流水接口", description = "提供管理员查看积分流水台账的能力")
@Validated
@RestController
@RequestMapping("/admin/point-logs")
public class AdminPointLogController {

    private final PointLogService pointLogService;

    public AdminPointLogController(PointLogService pointLogService) {
        this.pointLogService = pointLogService;
    }

    @Operation(summary = "分页查询积分流水", description = "管理员可按用户、变更类型和来源类型筛选积分流水")
    @GetMapping
    public ApiResponse<PageResponse<AdminPointLogItemVO>> pagePointLogs(
            @ParameterObject @Validated AdminPointLogQueryDTO queryDTO) {
        return ApiResponse.success(pointLogService.pageAdminPointLogs(queryDTO));
    }
}

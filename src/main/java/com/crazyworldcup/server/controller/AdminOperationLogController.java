package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.constant.RoleConstant;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminOperationLogQueryDTO;
import com.crazyworldcup.server.domain.vo.AdminOperationLogItemVO;
import com.crazyworldcup.server.service.AdminOperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@ApiAccess(login = true, role = RoleConstant.ADMIN)
@Tag(name = "后台操作日志接口", description = "提供管理员查看后台关键操作记录的能力")
@Validated
@RestController
@RequestMapping("/admin/operation-logs")
public class AdminOperationLogController {

    private final AdminOperationLogService adminOperationLogService;

    public AdminOperationLogController(AdminOperationLogService adminOperationLogService) {
        this.adminOperationLogService = adminOperationLogService;
    }

    @Operation(summary = "分页查询后台操作日志", description = "按操作类型、目标类型和关键字筛选后台操作日志")
    @GetMapping
    public ApiResponse<PageResponse<AdminOperationLogItemVO>> pageOperationLogs(
            @ParameterObject @Validated AdminOperationLogQueryDTO queryDTO) {
        return ApiResponse.success(adminOperationLogService.pageAdminOperationLogs(queryDTO));
    }
}

package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.domain.vo.SystemStatusVO;
import com.crazyworldcup.server.service.SystemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@ApiAccess
@Tag(name = "系统接口", description = "提供系统运行状态检查能力")
@RestController
@RequestMapping("/system")
public class SystemController {

    private final SystemService systemService;

    public SystemController(SystemService systemService) {
        this.systemService = systemService;
    }

    @Operation(summary = "系统健康检查", description = "返回项目名称、当前环境和服务状态")
    @GetMapping("/health")
    public ApiResponse<SystemStatusVO> health() {
        return ApiResponse.success(systemService.getSystemStatus());
    }
}

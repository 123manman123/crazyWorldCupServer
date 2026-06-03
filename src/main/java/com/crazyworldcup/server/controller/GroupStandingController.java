package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.domain.dto.GroupStandingQueryDTO;
import com.crazyworldcup.server.domain.vo.GroupStandingVO;
import com.crazyworldcup.server.service.GroupStandingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@ApiAccess
@Tag(name = "积分榜接口", description = "提供世界杯小组积分榜查询能力")
@RestController
@RequestMapping("/standings")
public class GroupStandingController {

    private final GroupStandingService groupStandingService;

    public GroupStandingController(GroupStandingService groupStandingService) {
        this.groupStandingService = groupStandingService;
    }

    @Operation(summary = "查询积分榜列表", description = "支持按小组名称筛选积分榜数据")
    @GetMapping
    public ApiResponse<List<GroupStandingVO>> listStandings(@ParameterObject GroupStandingQueryDTO queryDTO) {
        return ApiResponse.success(groupStandingService.listStandings(queryDTO));
    }
}

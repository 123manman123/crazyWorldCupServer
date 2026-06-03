package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.constant.RoleConstant;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.PredictionQueryDTO;
import com.crazyworldcup.server.domain.dto.PredictionSubmitDTO;
import com.crazyworldcup.server.domain.vo.PredictionRecordVO;
import com.crazyworldcup.server.service.PredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "竞猜接口", description = "提供竞猜提交和竞猜记录查询能力")
@Validated
@RestController
@RequestMapping("/predictions")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @ApiAccess(login = true, role = RoleConstant.GUEST)
    @Operation(summary = "提交竞猜", description = "登录后可提交比分竞猜或胜平负竞猜")
    @PostMapping
    public ApiResponse<Long> createPrediction(@Validated @RequestBody PredictionSubmitDTO submitDTO) {
        return ApiResponse.success("竞猜提交成功", predictionService.createPrediction(submitDTO));
    }

    @ApiAccess(login = true, role = RoleConstant.GUEST)
    @Operation(summary = "分页查询竞猜记录", description = "登录后可根据用户 ID 查询竞猜记录")
    @GetMapping
    public ApiResponse<PageResponse<PredictionRecordVO>> pagePredictions(@ParameterObject @Validated PredictionQueryDTO queryDTO) {
        return ApiResponse.success(predictionService.pagePredictions(queryDTO));
    }
}

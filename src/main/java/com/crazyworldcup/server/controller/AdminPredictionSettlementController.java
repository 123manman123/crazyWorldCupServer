package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.constant.RoleConstant;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.domain.dto.AdminPredictionSettlementDTO;
import com.crazyworldcup.server.domain.vo.AdminPredictionSettlementMatchVO;
import com.crazyworldcup.server.domain.vo.AdminPredictionSettlementRecordVO;
import com.crazyworldcup.server.domain.vo.BatchPredictionSettlementResultVO;
import com.crazyworldcup.server.domain.vo.PredictionSettlementResultVO;
import com.crazyworldcup.server.service.PredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@ApiAccess(login = true, role = RoleConstant.ADMIN)
@Tag(name = "后台竞猜结算接口", description = "提供管理员查看竞猜结算概览、明细、执行结算和批量结算能力")
@Validated
@RestController
@RequestMapping("/admin/predictions/settlements")
public class AdminPredictionSettlementController {

    private final PredictionService predictionService;

    public AdminPredictionSettlementController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @Operation(summary = "查询竞猜结算比赛概览", description = "返回比赛与竞猜结算状态汇总，供管理端展示")
    @GetMapping("/matches")
    public ApiResponse<List<AdminPredictionSettlementMatchVO>> listSettlementMatches() {
        return ApiResponse.success(predictionService.listSettlementMatches());
    }

    @Operation(summary = "批量结算全部待结算比赛", description = "管理员可一次性结算所有已结束且仍有待结算竞猜的比赛")
    @PostMapping("/batch")
    public ApiResponse<BatchPredictionSettlementResultVO> batchSettlePendingMatches(
            @RequestBody(required = false) AdminPredictionSettlementDTO settlementDTO) {
        AdminPredictionSettlementDTO requestDTO = settlementDTO == null ? new AdminPredictionSettlementDTO() : settlementDTO;
        BatchPredictionSettlementResultVO resultVO = predictionService.batchSettlePendingMatches(requestDTO.getOperatorUserId());
        return ApiResponse.success("批量竞猜结算完成", resultVO);
    }

    @Operation(summary = "查询单场比赛竞猜结算明细", description = "返回当前比赛下的所有竞猜明细和结算结果")
    @GetMapping("/{matchId}/records")
    public ApiResponse<List<AdminPredictionSettlementRecordVO>> listSettlementRecords(
            @Parameter(description = "比赛 ID") @PathVariable Long matchId,
            @Parameter(description = "管理员用户 ID，可选") @RequestParam(required = false) Long operatorUserId) {
        return ApiResponse.success(predictionService.listSettlementRecords(matchId, operatorUserId));
    }

    @Operation(summary = "执行竞猜结算", description = "管理员可对单场比赛执行结算，必要时可强制重算")
    @PostMapping("/{matchId}")
    public ApiResponse<PredictionSettlementResultVO> settleMatchPredictions(
            @Parameter(description = "比赛 ID") @PathVariable Long matchId,
            @RequestBody(required = false) AdminPredictionSettlementDTO settlementDTO) {
        AdminPredictionSettlementDTO requestDTO = settlementDTO == null ? new AdminPredictionSettlementDTO() : settlementDTO;
        PredictionSettlementResultVO resultVO = predictionService.settleMatchPredictions(
                matchId,
                requestDTO.getOperatorUserId(),
                Boolean.TRUE.equals(requestDTO.getForceResettle())
        );
        return ApiResponse.success("竞猜结算完成", resultVO);
    }
}

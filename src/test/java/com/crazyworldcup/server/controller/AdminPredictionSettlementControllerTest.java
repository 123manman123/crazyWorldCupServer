package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.domain.vo.AdminPredictionSettlementMatchVO;
import com.crazyworldcup.server.domain.vo.AdminPredictionSettlementRecordVO;
import com.crazyworldcup.server.domain.vo.BatchPredictionSettlementResultVO;
import com.crazyworldcup.server.domain.vo.PredictionSettlementResultVO;
import com.crazyworldcup.server.service.PredictionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AdminPredictionSettlementControllerTest {

    @Mock
    private PredictionService predictionService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = ControllerTestSupport.buildMockMvc(new AdminPredictionSettlementController(predictionService));
    }

    @Test
    void listSettlementMatchesReturnsWrappedRecords() throws Exception {
        AdminPredictionSettlementMatchVO matchVO = new AdminPredictionSettlementMatchVO();
        matchVO.setMatchId(100L);
        matchVO.setHomeTeamName("Argentina");
        matchVO.setAwayTeamName("Poland");
        matchVO.setPendingPredictionCount(3);
        matchVO.setCanSettle(true);
        when(predictionService.listSettlementMatches()).thenReturn(Collections.singletonList(matchVO));

        mockMvc.perform(get("/admin/predictions/settlements/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].matchId").value(100))
                .andExpect(jsonPath("$.data[0].homeTeamName").value("Argentina"))
                .andExpect(jsonPath("$.data[0].pendingPredictionCount").value(3))
                .andExpect(jsonPath("$.data[0].canSettle").value(true));
    }

    @Test
    void settleMatchPredictionsPassesOperatorAndForceFlag() throws Exception {
        PredictionSettlementResultVO resultVO = new PredictionSettlementResultVO();
        resultVO.setMatchId(100L);
        resultVO.setProcessedPredictionCount(2);
        resultVO.setRewardedPredictionCount(1);
        resultVO.setTotalRewardPoints(5);
        when(predictionService.settleMatchPredictions(eq(100L), eq(1L), eq(true))).thenReturn(resultVO);

        String requestBody = "{"
                + "\"operatorUserId\":1,"
                + "\"forceResettle\":true"
                + "}";

        mockMvc.perform(post("/admin/predictions/settlements/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.matchId").value(100))
                .andExpect(jsonPath("$.data.processedPredictionCount").value(2))
                .andExpect(jsonPath("$.data.totalRewardPoints").value(5));
    }

    @Test
    void batchSettlePendingMatchesReturnsAggregatedResult() throws Exception {
        BatchPredictionSettlementResultVO resultVO = new BatchPredictionSettlementResultVO();
        resultVO.setEligibleMatchCount(2);
        resultVO.setProcessedMatchCount(1);
        resultVO.setProcessedPredictionCount(3);
        resultVO.setRewardedPredictionCount(2);
        resultVO.setTotalRewardPoints(8);
        when(predictionService.batchSettlePendingMatches(1L)).thenReturn(resultVO);

        String requestBody = "{"
                + "\"operatorUserId\":1"
                + "}";

        mockMvc.perform(post("/admin/predictions/settlements/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.eligibleMatchCount").value(2))
                .andExpect(jsonPath("$.data.processedMatchCount").value(1))
                .andExpect(jsonPath("$.data.processedPredictionCount").value(3))
                .andExpect(jsonPath("$.data.totalRewardPoints").value(8));
    }

    @Test
    void listSettlementRecordsReturnsWrappedDetails() throws Exception {
        AdminPredictionSettlementRecordVO recordVO = new AdminPredictionSettlementRecordVO();
        recordVO.setId(501L);
        recordVO.setUserId(2001L);
        recordVO.setNickname("messi");
        recordVO.setRewardPoints(5);
        recordVO.setSettleStatus(1);
        when(predictionService.listSettlementRecords(100L, 1L)).thenReturn(Collections.singletonList(recordVO));

        mockMvc.perform(get("/admin/predictions/settlements/100/records")
                        .param("operatorUserId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].id").value(501))
                .andExpect(jsonPath("$.data[0].nickname").value("messi"))
                .andExpect(jsonPath("$.data[0].rewardPoints").value(5))
                .andExpect(jsonPath("$.data[0].settleStatus").value(1));
    }
}

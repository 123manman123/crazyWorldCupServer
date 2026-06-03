package com.crazyworldcup.server.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.crazyworldcup.server.common.constant.UserConstant;
import com.crazyworldcup.server.domain.entity.MatchInfo;
import com.crazyworldcup.server.domain.entity.PointAccount;
import com.crazyworldcup.server.domain.entity.PointLog;
import com.crazyworldcup.server.domain.entity.Prediction;
import com.crazyworldcup.server.domain.entity.User;
import com.crazyworldcup.server.domain.vo.AdminPredictionSettlementMatchVO;
import com.crazyworldcup.server.domain.vo.BatchPredictionSettlementResultVO;
import com.crazyworldcup.server.domain.vo.PredictionSettlementResultVO;
import com.crazyworldcup.server.mapper.PointAccountMapper;
import com.crazyworldcup.server.mapper.PointLogMapper;
import com.crazyworldcup.server.mapper.PredictionMapper;
import com.crazyworldcup.server.mapper.UserMapper;
import com.crazyworldcup.server.service.AdminOperationLogService;
import com.crazyworldcup.server.service.MatchInfoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PredictionServiceImplTest {

    @Mock
    private MatchInfoService matchInfoService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PointAccountMapper pointAccountMapper;

    @Mock
    private PointLogMapper pointLogMapper;

    @Mock
    private PredictionMapper predictionMapper;

    @Mock
    private AdminOperationLogService adminOperationLogService;

    private TestablePredictionServiceImpl predictionService;
    private LambdaQueryChainWrapper<Prediction> predictionQueryWrapper;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        predictionService = new TestablePredictionServiceImpl(
                matchInfoService,
                userMapper,
                pointAccountMapper,
                pointLogMapper,
                adminOperationLogService
        );
        predictionQueryWrapper = org.mockito.Mockito.mock(LambdaQueryChainWrapper.class, Answers.RETURNS_SELF);
        predictionService.setQueryWrapper(predictionQueryWrapper);
    }

    @Test
    void settleMatchPredictionsAwardsExactScoreAndWritesPointLog() {
        MatchInfo matchInfo = buildFinishedMatch(100L, "M001", 2, 1, "Argentina", "Poland");
        Prediction prediction = buildPrediction(501L, 2001L, 100L, 1, 2, 1, null, 0, 0);

        when(userMapper.selectById(1L)).thenReturn(buildAdminUser(1L));
        when(matchInfoService.getById(100L)).thenReturn(matchInfo);
        when(predictionQueryWrapper.list()).thenReturn(Collections.singletonList(prediction));
        when(pointAccountMapper.selectOne(any())).thenReturn(null);

        PredictionSettlementResultVO result = predictionService.settleMatchPredictions(100L, 1L, false);

        assertEquals(Integer.valueOf(1), result.getProcessedPredictionCount());
        assertEquals(Integer.valueOf(1), result.getRewardedPredictionCount());
        assertEquals(Integer.valueOf(5), result.getTotalRewardPoints());
        assertFalse(Boolean.TRUE.equals(result.getForceResettle()));
        assertEquals(1, predictionService.getUpdatedPredictions().size());
        assertEquals(Integer.valueOf(1), predictionService.getUpdatedPredictions().get(0).getSettleStatus());
        assertEquals(Integer.valueOf(5), predictionService.getUpdatedPredictions().get(0).getRewardPoints());

        ArgumentCaptor<PointLog> pointLogCaptor = ArgumentCaptor.forClass(PointLog.class);
        verify(pointLogMapper).insert(pointLogCaptor.capture());
        assertEquals(Integer.valueOf(5), pointLogCaptor.getValue().getChangePoints());
        assertEquals(Integer.valueOf(1), pointLogCaptor.getValue().getChangeType());
        assertEquals("PREDICTION", pointLogCaptor.getValue().getSourceType());

        ArgumentCaptor<PointAccount> pointAccountCaptor = ArgumentCaptor.forClass(PointAccount.class);
        verify(pointAccountMapper).insert(pointAccountCaptor.capture());
        assertEquals(Integer.valueOf(5), pointAccountCaptor.getValue().getTotalPoints());
        assertEquals(Integer.valueOf(5), pointAccountCaptor.getValue().getAvailablePoints());

        verify(adminOperationLogService).record(
                eq(1L),
                eq("PREDICTION_SETTLE"),
                eq("MATCH"),
                eq(100L),
                argThat(value -> value.contains("Argentina vs Poland") && value.contains("处理 1 条"))
        );
    }

    @Test
    void forceResettleUsesDeltaPointsWhenRewardChanges() {
        MatchInfo matchInfo = buildFinishedMatch(101L, "M002", 3, 1, "Brazil", "Serbia");
        Prediction prediction = buildPrediction(502L, 2002L, 101L, 1, 2, 1, null, 1, 5);
        PointAccount pointAccount = new PointAccount();
        pointAccount.setId(9001L);
        pointAccount.setUserId(2002L);
        pointAccount.setTotalPoints(20);
        pointAccount.setAvailablePoints(20);

        when(userMapper.selectById(1L)).thenReturn(buildAdminUser(1L));
        when(matchInfoService.getById(101L)).thenReturn(matchInfo);
        when(predictionQueryWrapper.list()).thenReturn(Collections.singletonList(prediction));
        when(pointAccountMapper.selectOne(any())).thenReturn(pointAccount);

        PredictionSettlementResultVO result = predictionService.settleMatchPredictions(101L, 1L, true);

        assertTrue(Boolean.TRUE.equals(result.getForceResettle()));
        assertEquals(Integer.valueOf(1), result.getProcessedPredictionCount());
        assertEquals(Integer.valueOf(1), result.getRewardedPredictionCount());
        assertEquals(Integer.valueOf(-3), result.getTotalRewardPoints());
        assertEquals(Integer.valueOf(2), predictionService.getUpdatedPredictions().get(0).getRewardPoints());

        ArgumentCaptor<PointLog> pointLogCaptor = ArgumentCaptor.forClass(PointLog.class);
        verify(pointLogMapper).insert(pointLogCaptor.capture());
        assertEquals(Integer.valueOf(-3), pointLogCaptor.getValue().getChangePoints());
        assertEquals(Integer.valueOf(2), pointLogCaptor.getValue().getChangeType());

        ArgumentCaptor<PointAccount> pointAccountCaptor = ArgumentCaptor.forClass(PointAccount.class);
        verify(pointAccountMapper).updateById(pointAccountCaptor.capture());
        assertEquals(Integer.valueOf(17), pointAccountCaptor.getValue().getTotalPoints());
        assertEquals(Integer.valueOf(17), pointAccountCaptor.getValue().getAvailablePoints());

        verify(adminOperationLogService).record(
                eq(1L),
                eq("PREDICTION_FORCE_RESETTLE"),
                eq("MATCH"),
                eq(101L),
                argThat(value -> value.contains("Brazil vs Serbia") && value.contains("发放积分 -3"))
        );
    }

    @Test
    void batchSettlePendingMatchesProcessesOnlyEligibleMatches() {
        AdminPredictionSettlementMatchVO eligible = new AdminPredictionSettlementMatchVO();
        eligible.setMatchId(102L);
        eligible.setCanSettle(true);
        eligible.setPendingPredictionCount(2);

        AdminPredictionSettlementMatchVO skipped = new AdminPredictionSettlementMatchVO();
        skipped.setMatchId(103L);
        skipped.setCanSettle(false);
        skipped.setPendingPredictionCount(3);

        MatchInfo matchInfo = buildFinishedMatch(102L, "M003", 1, 0, "France", "Denmark");
        Prediction rewardedPrediction = buildPrediction(503L, 3001L, 102L, 1, 1, 0, null, 0, 0);
        Prediction missedPrediction = buildPrediction(504L, 3002L, 102L, 2, null, null, "DRAW", 0, 0);

        predictionService.setSettlementMatches(Arrays.asList(eligible, skipped));
        when(userMapper.selectById(1L)).thenReturn(buildAdminUser(1L));
        when(matchInfoService.getById(102L)).thenReturn(matchInfo);
        when(predictionQueryWrapper.list()).thenReturn(Arrays.asList(rewardedPrediction, missedPrediction));
        when(pointAccountMapper.selectOne(any())).thenReturn(null);

        BatchPredictionSettlementResultVO result = predictionService.batchSettlePendingMatches(1L);

        assertEquals(Integer.valueOf(1), result.getEligibleMatchCount());
        assertEquals(Integer.valueOf(1), result.getProcessedMatchCount());
        assertEquals(Integer.valueOf(2), result.getProcessedPredictionCount());
        assertEquals(Integer.valueOf(1), result.getRewardedPredictionCount());
        assertEquals(Integer.valueOf(5), result.getTotalRewardPoints());
        assertEquals(1, result.getMatchResults().size());
        assertEquals(Long.valueOf(102L), result.getMatchResults().get(0).getMatchId());

        verify(pointLogMapper, times(1)).insert(any(PointLog.class));
        verify(adminOperationLogService).record(
                eq(1L),
                eq("PREDICTION_BATCH_SETTLE"),
                eq("MATCH"),
                eq(null),
                argThat(value -> value.contains("处理比赛 1 场") && value.contains("处理竞猜 2 条"))
        );
    }

    private MatchInfo buildFinishedMatch(Long matchId, String matchNo, int homeScore, int awayScore,
                                         String homeTeamName, String awayTeamName) {
        MatchInfo matchInfo = new MatchInfo();
        matchInfo.setId(matchId);
        matchInfo.setMatchNo(matchNo);
        matchInfo.setStatus(2);
        matchInfo.setHomeScore(homeScore);
        matchInfo.setAwayScore(awayScore);
        matchInfo.setHomeTeamName(homeTeamName);
        matchInfo.setAwayTeamName(awayTeamName);
        return matchInfo;
    }

    private Prediction buildPrediction(Long predictionId, Long userId, Long matchId, Integer predictType,
                                       Integer predictHomeScore, Integer predictAwayScore, String predictOutcome,
                                       Integer settleStatus, Integer rewardPoints) {
        Prediction prediction = new Prediction();
        prediction.setId(predictionId);
        prediction.setUserId(userId);
        prediction.setMatchId(matchId);
        prediction.setPredictType(predictType);
        prediction.setPredictHomeScore(predictHomeScore);
        prediction.setPredictAwayScore(predictAwayScore);
        prediction.setPredictOutcome(predictOutcome);
        prediction.setSettleStatus(settleStatus);
        prediction.setRewardPoints(rewardPoints);
        return prediction;
    }

    private User buildAdminUser(Long userId) {
        User user = new User();
        user.setId(userId);
        user.setNickname("admin");
        user.setUserType(UserConstant.USER_TYPE_ADMIN);
        user.setStatus(UserConstant.USER_STATUS_NORMAL);
        return user;
    }

    private static class TestablePredictionServiceImpl extends PredictionServiceImpl {

        private LambdaQueryChainWrapper<Prediction> queryWrapper;
        private List<AdminPredictionSettlementMatchVO> settlementMatches;
        private final List<Prediction> updatedPredictions = new ArrayList<>();

        TestablePredictionServiceImpl(MatchInfoService matchInfoService,
                                      UserMapper userMapper,
                                      PointAccountMapper pointAccountMapper,
                                      PointLogMapper pointLogMapper,
                                      AdminOperationLogService adminOperationLogService) {
            super(matchInfoService, userMapper, pointAccountMapper, pointLogMapper, adminOperationLogService, false);
        }

        void setQueryWrapper(LambdaQueryChainWrapper<Prediction> queryWrapper) {
            this.queryWrapper = queryWrapper;
        }

        void setSettlementMatches(List<AdminPredictionSettlementMatchVO> settlementMatches) {
            this.settlementMatches = settlementMatches;
        }

        List<Prediction> getUpdatedPredictions() {
            return updatedPredictions;
        }

        @Override
        public LambdaQueryChainWrapper<Prediction> lambdaQuery() {
            return queryWrapper;
        }

        @Override
        public boolean updateById(Prediction entity) {
            updatedPredictions.add(copyPrediction(entity));
            return true;
        }

        @Override
        public List<AdminPredictionSettlementMatchVO> listSettlementMatches() {
            return settlementMatches == null ? super.listSettlementMatches() : settlementMatches;
        }

        private Prediction copyPrediction(Prediction source) {
            Prediction prediction = new Prediction();
            prediction.setId(source.getId());
            prediction.setUserId(source.getUserId());
            prediction.setMatchId(source.getMatchId());
            prediction.setPredictType(source.getPredictType());
            prediction.setPredictHomeScore(source.getPredictHomeScore());
            prediction.setPredictAwayScore(source.getPredictAwayScore());
            prediction.setPredictOutcome(source.getPredictOutcome());
            prediction.setSettleStatus(source.getSettleStatus());
            prediction.setRewardPoints(source.getRewardPoints());
            prediction.setCreatedAt(source.getCreatedAt());
            prediction.setUpdatedAt(source.getUpdatedAt());
            return prediction;
        }
    }
}

package com.crazyworldcup.server.common.util;

import com.crazyworldcup.server.domain.entity.MatchInfo;
import com.crazyworldcup.server.domain.entity.Prediction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PredictionSettlementCalculatorTest {

    @Test
    void exactScorePredictionGetsFivePoints() {
        MatchInfo matchInfo = buildFinishedMatch(2, 1);
        Prediction prediction = buildScorePrediction(2, 1);

        int rewardPoints = PredictionSettlementCalculator.calculateRewardPoints(prediction, matchInfo);

        assertEquals(5, rewardPoints);
        assertEquals("比分命中，奖励 5 分",
                PredictionSettlementCalculator.buildSettleRemark(prediction, matchInfo, rewardPoints));
    }

    @Test
    void scorePredictionWithCorrectOutcomeGetsTwoPoints() {
        MatchInfo matchInfo = buildFinishedMatch(3, 1);
        Prediction prediction = buildScorePrediction(2, 0);

        int rewardPoints = PredictionSettlementCalculator.calculateRewardPoints(prediction, matchInfo);

        assertEquals(2, rewardPoints);
        assertEquals("赛果命中，奖励 2 分",
                PredictionSettlementCalculator.buildSettleRemark(prediction, matchInfo, rewardPoints));
    }

    @Test
    void outcomePredictionWithCorrectOutcomeGetsTwoPoints() {
        MatchInfo matchInfo = buildFinishedMatch(1, 1);
        Prediction prediction = new Prediction();
        prediction.setPredictType(PredictionSettlementCalculator.PREDICT_TYPE_OUTCOME);
        prediction.setPredictOutcome("DRAW");

        int rewardPoints = PredictionSettlementCalculator.calculateRewardPoints(prediction, matchInfo);

        assertEquals(2, rewardPoints);
        assertEquals("胜平负命中，奖励 2 分",
                PredictionSettlementCalculator.buildSettleRemark(prediction, matchInfo, rewardPoints));
    }

    @Test
    void missedPredictionGetsZeroPointsAndMissRemark() {
        MatchInfo matchInfo = buildFinishedMatch(0, 2);
        Prediction prediction = buildScorePrediction(1, 1);

        int rewardPoints = PredictionSettlementCalculator.calculateRewardPoints(prediction, matchInfo);

        assertEquals(0, rewardPoints);
        assertEquals("未命中，实际结果为 客胜",
                PredictionSettlementCalculator.buildSettleRemark(prediction, matchInfo, rewardPoints));
    }

    @Test
    void canSettleOnlyWhenFinishedAndScoreExists() {
        MatchInfo finishedMatch = buildFinishedMatch(2, 0);
        MatchInfo playingMatch = buildFinishedMatch(2, 0);
        playingMatch.setStatus(1);
        MatchInfo noScoreMatch = buildFinishedMatch(null, null);

        assertTrue(PredictionSettlementCalculator.canSettle(finishedMatch));
        assertFalse(PredictionSettlementCalculator.canSettle(playingMatch));
        assertFalse(PredictionSettlementCalculator.canSettle(noScoreMatch));
    }

    @Test
    void pointLogRemarkIncludesTeamsAndSettleRemark() {
        MatchInfo matchInfo = buildFinishedMatch(1, 0);
        matchInfo.setHomeTeamName("Argentina");
        matchInfo.setAwayTeamName("Poland");
        Prediction prediction = buildScorePrediction(1, 0);

        String remark = PredictionSettlementCalculator.buildPointLogRemark(prediction, matchInfo, 5);

        assertEquals("竞猜结算：Argentina vs Poland，比分命中，奖励 5 分", remark);
    }

    private MatchInfo buildFinishedMatch(Integer homeScore, Integer awayScore) {
        MatchInfo matchInfo = new MatchInfo();
        matchInfo.setStatus(PredictionSettlementCalculator.MATCH_STATUS_FINISHED);
        matchInfo.setHomeScore(homeScore);
        matchInfo.setAwayScore(awayScore);
        matchInfo.setHomeTeamName("Home");
        matchInfo.setAwayTeamName("Away");
        return matchInfo;
    }

    private Prediction buildScorePrediction(Integer homeScore, Integer awayScore) {
        Prediction prediction = new Prediction();
        prediction.setPredictType(PredictionSettlementCalculator.PREDICT_TYPE_SCORE);
        prediction.setPredictHomeScore(homeScore);
        prediction.setPredictAwayScore(awayScore);
        return prediction;
    }
}

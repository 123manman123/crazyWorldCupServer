package com.crazyworldcup.server.common.util;

import com.crazyworldcup.server.domain.entity.MatchInfo;
import com.crazyworldcup.server.domain.entity.Prediction;
import org.springframework.util.StringUtils;

import java.util.Objects;

public final class PredictionSettlementCalculator {

    public static final int MATCH_STATUS_FINISHED = 2;
    public static final int PREDICT_TYPE_SCORE = 1;
    public static final int PREDICT_TYPE_OUTCOME = 2;
    public static final int REWARD_POINTS_EXACT_SCORE = 5;
    public static final int REWARD_POINTS_CORRECT_OUTCOME = 2;

    private PredictionSettlementCalculator() {
    }

    public static boolean canSettle(MatchInfo matchInfo) {
        return matchInfo != null
                && matchInfo.getStatus() != null
                && matchInfo.getStatus() == MATCH_STATUS_FINISHED
                && matchInfo.getHomeScore() != null
                && matchInfo.getAwayScore() != null;
    }

    public static int calculateRewardPoints(Prediction prediction, MatchInfo matchInfo) {
        String actualOutcome = resolveMatchOutcome(matchInfo == null ? null : matchInfo.getHomeScore(),
                matchInfo == null ? null : matchInfo.getAwayScore());
        if (Objects.equals(prediction.getPredictType(), PREDICT_TYPE_SCORE)) {
            boolean exactScoreMatched = Objects.equals(prediction.getPredictHomeScore(), matchInfo.getHomeScore())
                    && Objects.equals(prediction.getPredictAwayScore(), matchInfo.getAwayScore());
            if (exactScoreMatched) {
                return REWARD_POINTS_EXACT_SCORE;
            }

            String predictedOutcome = resolveMatchOutcome(prediction.getPredictHomeScore(), prediction.getPredictAwayScore());
            if (Objects.equals(predictedOutcome, actualOutcome)) {
                return REWARD_POINTS_CORRECT_OUTCOME;
            }
            return 0;
        }

        if (Objects.equals(prediction.getPredictType(), PREDICT_TYPE_OUTCOME)
                && StringUtils.hasText(prediction.getPredictOutcome())
                && Objects.equals(prediction.getPredictOutcome(), actualOutcome)) {
            return REWARD_POINTS_CORRECT_OUTCOME;
        }
        return 0;
    }

    public static String buildSettleRemark(Prediction prediction, MatchInfo matchInfo, int rewardPoints) {
        String actualOutcome = resolveMatchOutcome(matchInfo == null ? null : matchInfo.getHomeScore(),
                matchInfo == null ? null : matchInfo.getAwayScore());
        if (rewardPoints >= REWARD_POINTS_EXACT_SCORE
                && Objects.equals(prediction.getPredictType(), PREDICT_TYPE_SCORE)
                && Objects.equals(prediction.getPredictHomeScore(), matchInfo.getHomeScore())
                && Objects.equals(prediction.getPredictAwayScore(), matchInfo.getAwayScore())) {
            return "比分命中，奖励 " + rewardPoints + " 分";
        }
        if (rewardPoints > 0) {
            if (Objects.equals(prediction.getPredictType(), PREDICT_TYPE_SCORE)) {
                return "赛果命中，奖励 " + rewardPoints + " 分";
            }
            return "胜平负命中，奖励 " + rewardPoints + " 分";
        }
        return "未命中，实际结果为 " + displayOutcome(actualOutcome);
    }

    public static String buildPointLogRemark(Prediction prediction, MatchInfo matchInfo, int rewardPoints) {
        String teams = safeText(matchInfo == null ? null : matchInfo.getHomeTeamName())
                + " vs "
                + safeText(matchInfo == null ? null : matchInfo.getAwayTeamName());
        return "竞猜结算：" + teams + "，" + buildSettleRemark(prediction, matchInfo, rewardPoints);
    }

    public static String resolveMatchOutcome(Integer homeScore, Integer awayScore) {
        if (homeScore == null || awayScore == null) {
            return null;
        }
        if (homeScore > awayScore) {
            return "HOME_WIN";
        }
        if (homeScore < awayScore) {
            return "AWAY_WIN";
        }
        return "DRAW";
    }

    public static String displayOutcome(String outcome) {
        if ("HOME_WIN".equals(outcome)) {
            return "主胜";
        }
        if ("AWAY_WIN".equals(outcome)) {
            return "客胜";
        }
        if ("DRAW".equals(outcome)) {
            return "平局";
        }
        return "-";
    }

    private static String safeText(String value) {
        return value == null ? "-" : value;
    }
}

package com.crazyworldcup.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crazyworldcup.server.common.constant.UserConstant;
import com.crazyworldcup.server.common.context.AuthUserContext;
import com.crazyworldcup.server.common.enums.ResultCode;
import com.crazyworldcup.server.common.exception.BusinessException;
import com.crazyworldcup.server.common.model.AuthUser;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.common.util.PredictionSettlementCalculator;
import com.crazyworldcup.server.domain.dto.PredictionQueryDTO;
import com.crazyworldcup.server.domain.dto.PredictionSubmitDTO;
import com.crazyworldcup.server.domain.entity.MatchInfo;
import com.crazyworldcup.server.domain.entity.PointAccount;
import com.crazyworldcup.server.domain.entity.PointLog;
import com.crazyworldcup.server.domain.entity.Prediction;
import com.crazyworldcup.server.domain.entity.User;
import com.crazyworldcup.server.domain.vo.AdminPredictionSettlementMatchVO;
import com.crazyworldcup.server.domain.vo.AdminPredictionSettlementRecordVO;
import com.crazyworldcup.server.domain.vo.BatchPredictionSettlementResultVO;
import com.crazyworldcup.server.domain.vo.PredictionRecordVO;
import com.crazyworldcup.server.domain.vo.PredictionSettlementResultVO;
import com.crazyworldcup.server.mapper.PointAccountMapper;
import com.crazyworldcup.server.mapper.PointLogMapper;
import com.crazyworldcup.server.mapper.PredictionMapper;
import com.crazyworldcup.server.mapper.UserMapper;
import com.crazyworldcup.server.service.AdminOperationLogService;
import com.crazyworldcup.server.service.MatchInfoService;
import com.crazyworldcup.server.service.PredictionService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PredictionServiceImpl extends ServiceImpl<PredictionMapper, Prediction> implements PredictionService {

    private static final int SETTLE_STATUS_PENDING = 0;
    private static final int SETTLE_STATUS_DONE = 1;
    private static final int POINT_CHANGE_INCREASE = 1;
    private static final int POINT_CHANGE_DECREASE = 2;
    private static final int PREDICT_TYPE_SCORE = PredictionSettlementCalculator.PREDICT_TYPE_SCORE;
    private static final int PREDICT_TYPE_OUTCOME = PredictionSettlementCalculator.PREDICT_TYPE_OUTCOME;

    private final MatchInfoService matchInfoService;
    private final UserMapper userMapper;
    private final PointAccountMapper pointAccountMapper;
    private final PointLogMapper pointLogMapper;
    private final AdminOperationLogService adminOperationLogService;
    private final boolean allowHistorySubmit;

    public PredictionServiceImpl(MatchInfoService matchInfoService,
                                 UserMapper userMapper,
                                 PointAccountMapper pointAccountMapper,
                                 PointLogMapper pointLogMapper,
                                 AdminOperationLogService adminOperationLogService,
                                 @Value("${app.prediction.allow-history-submit:false}") boolean allowHistorySubmit) {
        this.matchInfoService = matchInfoService;
        this.userMapper = userMapper;
        this.pointAccountMapper = pointAccountMapper;
        this.pointLogMapper = pointLogMapper;
        this.adminOperationLogService = adminOperationLogService;
        this.allowHistorySubmit = allowHistorySubmit;
    }

    @Override
    public Long createPrediction(PredictionSubmitDTO submitDTO) {
        Long userId = resolveUserId(submitDTO.getUserId());
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户不存在");
        }
        if (!isNormalUser(user)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "当前用户已被禁用，无法提交竞猜");
        }

        MatchInfo matchInfo = matchInfoService.getById(submitDTO.getMatchId());
        if (matchInfo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "比赛不存在");
        }
        if (!allowHistorySubmit
                && matchInfo.getKickoffTime() != null
                && matchInfo.getKickoffTime() <= System.currentTimeMillis()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "比赛已开始，无法继续竞猜");
        }

        validatePrediction(submitDTO);

        long now = System.currentTimeMillis();
        Prediction prediction = new Prediction();
        prediction.setUserId(userId);
        prediction.setMatchId(submitDTO.getMatchId());
        prediction.setPredictType(submitDTO.getPredictType());
        prediction.setPredictHomeScore(submitDTO.getPredictHomeScore());
        prediction.setPredictAwayScore(submitDTO.getPredictAwayScore());
        prediction.setPredictOutcome(submitDTO.getPredictOutcome());
        prediction.setSettleStatus(SETTLE_STATUS_PENDING);
        prediction.setRewardPoints(0);
        prediction.setCreatedAt(now);
        prediction.setUpdatedAt(now);
        save(prediction);
        return prediction.getId();
    }

    @Override
    public PageResponse<PredictionRecordVO> pagePredictions(PredictionQueryDTO queryDTO) {
        Long userId = resolveUserId(queryDTO.getUserId());
        Page<Prediction> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<Prediction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Prediction::getUserId, userId)
                .eq(queryDTO.getSettleStatus() != null, Prediction::getSettleStatus, queryDTO.getSettleStatus())
                .orderByDesc(Prediction::getCreatedAt);

        Page<Prediction> predictionPage = page(page, wrapper);
        List<Prediction> predictions = predictionPage.getRecords();
        Map<Long, MatchInfo> matchMap = getMatchMap(predictions.stream()
                .map(Prediction::getMatchId)
                .collect(Collectors.toSet()));
        List<PredictionRecordVO> records = predictions.stream()
                .map(item -> toVO(item, matchMap.get(item.getMatchId())))
                .collect(Collectors.toList());
        return PageResponse.of(predictionPage.getCurrent(), predictionPage.getSize(), predictionPage.getTotal(), records);
    }

    @Override
    public List<AdminPredictionSettlementMatchVO> listSettlementMatches() {
        List<MatchInfo> matches = matchInfoService.lambdaQuery()
                .orderByDesc(MatchInfo::getKickoffTime)
                .list();
        if (matches == null || matches.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> matchIds = matches.stream().map(MatchInfo::getId).collect(Collectors.toSet());
        List<Prediction> predictions = lambdaQuery()
                .in(Prediction::getMatchId, matchIds)
                .list();

        Map<Long, MatchSettlementSummary> summaryMap = new HashMap<>();
        for (Prediction prediction : predictions) {
            MatchSettlementSummary summary = summaryMap.computeIfAbsent(prediction.getMatchId(), key -> new MatchSettlementSummary());
            summary.totalPredictionCount++;
            if (Objects.equals(prediction.getSettleStatus(), SETTLE_STATUS_DONE)) {
                summary.settledPredictionCount++;
                int rewardPoints = safeInt(prediction.getRewardPoints());
                if (rewardPoints > 0) {
                    summary.rewardedPredictionCount++;
                }
                summary.totalRewardPoints += rewardPoints;
            } else {
                summary.pendingPredictionCount++;
            }
        }

        List<AdminPredictionSettlementMatchVO> result = new ArrayList<>();
        for (MatchInfo matchInfo : matches) {
            MatchSettlementSummary summary = summaryMap.getOrDefault(matchInfo.getId(), new MatchSettlementSummary());
            AdminPredictionSettlementMatchVO item = new AdminPredictionSettlementMatchVO();
            item.setMatchId(matchInfo.getId());
            item.setMatchNo(matchInfo.getMatchNo());
            item.setStage(matchInfo.getStage());
            item.setGroupName(matchInfo.getGroupName());
            item.setHomeTeamName(matchInfo.getHomeTeamName());
            item.setAwayTeamName(matchInfo.getAwayTeamName());
            item.setHomeScore(matchInfo.getHomeScore());
            item.setAwayScore(matchInfo.getAwayScore());
            item.setStatus(matchInfo.getStatus());
            item.setKickoffTime(matchInfo.getKickoffTime());
            item.setTotalPredictionCount(summary.totalPredictionCount);
            item.setPendingPredictionCount(summary.pendingPredictionCount);
            item.setSettledPredictionCount(summary.settledPredictionCount);
            item.setRewardedPredictionCount(summary.rewardedPredictionCount);
            item.setTotalRewardPoints(summary.totalRewardPoints);
            item.setCanSettle(PredictionSettlementCalculator.canSettle(matchInfo));
            result.add(item);
        }
        return result;
    }

    @Override
    public List<AdminPredictionSettlementRecordVO> listSettlementRecords(Long matchId, Long operatorUserId) {
        assertAdminOperator(operatorUserId);

        MatchInfo matchInfo = matchInfoService.getById(matchId);
        if (matchInfo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "比赛不存在");
        }

        List<Prediction> predictions = lambdaQuery()
                .eq(Prediction::getMatchId, matchId)
                .orderByAsc(Prediction::getCreatedAt)
                .list();
        if (predictions == null || predictions.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> userIds = predictions.stream()
                .map(Prediction::getUserId)
                .collect(Collectors.toSet());
        Map<Long, User> userMap = userIds.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, item -> item));

        String actualOutcome = PredictionSettlementCalculator.resolveMatchOutcome(matchInfo.getHomeScore(), matchInfo.getAwayScore());
        return predictions.stream()
                .map(item -> toSettlementRecordVO(item, matchInfo, actualOutcome, userMap.get(item.getUserId())))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PredictionSettlementResultVO settleMatchPredictions(Long matchId, Long operatorUserId, boolean forceResettle) {
        User adminUser = assertAdminOperator(operatorUserId);
        return settleMatchPredictionsInternal(matchId, adminUser, forceResettle);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchPredictionSettlementResultVO batchSettlePendingMatches(Long operatorUserId) {
        User adminUser = assertAdminOperator(operatorUserId);
        List<AdminPredictionSettlementMatchVO> matches = listSettlementMatches();
        List<AdminPredictionSettlementMatchVO> eligibleMatches = matches.stream()
                .filter(item -> Boolean.TRUE.equals(item.getCanSettle()) && safeInt(item.getPendingPredictionCount()) > 0)
                .collect(Collectors.toList());

        List<PredictionSettlementResultVO> matchResults = new ArrayList<>();
        int processedPredictionCount = 0;
        int rewardedPredictionCount = 0;
        int totalRewardPoints = 0;

        for (AdminPredictionSettlementMatchVO item : eligibleMatches) {
            PredictionSettlementResultVO result = settleMatchPredictionsInternal(item.getMatchId(), adminUser, false);
            matchResults.add(result);
            processedPredictionCount += safeInt(result.getProcessedPredictionCount());
            rewardedPredictionCount += safeInt(result.getRewardedPredictionCount());
            totalRewardPoints += safeInt(result.getTotalRewardPoints());
        }

        BatchPredictionSettlementResultVO resultVO = new BatchPredictionSettlementResultVO();
        resultVO.setEligibleMatchCount(eligibleMatches.size());
        resultVO.setProcessedMatchCount(matchResults.size());
        resultVO.setProcessedPredictionCount(processedPredictionCount);
        resultVO.setRewardedPredictionCount(rewardedPredictionCount);
        resultVO.setTotalRewardPoints(totalRewardPoints);
        resultVO.setMatchResults(matchResults);
        adminOperationLogService.record(
                adminUser.getId(),
                "PREDICTION_BATCH_SETTLE",
                "MATCH",
                null,
                "批量结算竞猜：处理比赛 " + matchResults.size()
                        + " 场，处理竞猜 " + processedPredictionCount
                        + " 条，发放积分 " + totalRewardPoints
        );
        return resultVO;
    }

    private PredictionSettlementResultVO settleMatchPredictionsInternal(Long matchId, User adminUser, boolean forceResettle) {
        if (adminUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "当前接口需要管理员登录后访问");
        }

        MatchInfo matchInfo = matchInfoService.getById(matchId);
        if (matchInfo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "比赛不存在");
        }
        if (!PredictionSettlementCalculator.canSettle(matchInfo)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "当前比赛还不满足结算条件");
        }

        List<Prediction> predictions = lambdaQuery()
                .eq(Prediction::getMatchId, matchId)
                .orderByAsc(Prediction::getCreatedAt)
                .list();

        PredictionSettlementResultVO resultVO = new PredictionSettlementResultVO();
        resultVO.setMatchId(matchId);
        resultVO.setMatchNo(matchInfo.getMatchNo());
        resultVO.setForceResettle(forceResettle);
        resultVO.setTotalPredictionCount(predictions.size());

        if (predictions.isEmpty()) {
            resultVO.setProcessedPredictionCount(0);
            resultVO.setRewardedPredictionCount(0);
            resultVO.setTotalRewardPoints(0);
            return resultVO;
        }

        long now = System.currentTimeMillis();
        int processedPredictionCount = 0;
        int rewardedPredictionCount = 0;
        int totalRewardPoints = 0;
        String actualOutcome = PredictionSettlementCalculator.resolveMatchOutcome(matchInfo.getHomeScore(), matchInfo.getAwayScore());

        for (Prediction prediction : predictions) {
            boolean alreadySettled = Objects.equals(prediction.getSettleStatus(), SETTLE_STATUS_DONE);
            if (!forceResettle && alreadySettled) {
                continue;
            }

            int oldRewardPoints = safeInt(prediction.getRewardPoints());
            int newRewardPoints = PredictionSettlementCalculator.calculateRewardPoints(prediction, matchInfo);
            int deltaPoints = forceResettle ? (newRewardPoints - oldRewardPoints) : newRewardPoints;

            if (deltaPoints != 0) {
                applyPointDelta(
                        prediction.getUserId(),
                        prediction.getId(),
                        deltaPoints,
                        PredictionSettlementCalculator.buildPointLogRemark(prediction, matchInfo, newRewardPoints),
                        now
                );
            }

            prediction.setSettleStatus(SETTLE_STATUS_DONE);
            prediction.setRewardPoints(newRewardPoints);
            prediction.setUpdatedAt(now);
            updateById(prediction);

            processedPredictionCount++;
            if (newRewardPoints > 0) {
                rewardedPredictionCount++;
            }
            totalRewardPoints += deltaPoints;
        }

        resultVO.setProcessedPredictionCount(processedPredictionCount);
        resultVO.setRewardedPredictionCount(rewardedPredictionCount);
        resultVO.setTotalRewardPoints(totalRewardPoints);
        adminOperationLogService.record(
                adminUser.getId(),
                forceResettle ? "PREDICTION_FORCE_RESETTLE" : "PREDICTION_SETTLE",
                "MATCH",
                matchId,
                (forceResettle ? "强制重算竞猜：" : "结算竞猜：")
                        + safeValue(matchInfo.getHomeTeamName()) + " vs " + safeValue(matchInfo.getAwayTeamName())
                        + "，处理 " + processedPredictionCount + " 条，发放积分 " + totalRewardPoints
        );
        return resultVO;
    }

    private void validatePrediction(PredictionSubmitDTO submitDTO) {
        if (Objects.equals(submitDTO.getPredictType(), PREDICT_TYPE_SCORE)) {
            if (submitDTO.getPredictHomeScore() == null || submitDTO.getPredictAwayScore() == null) {
                throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "比分竞猜需要填写双方比分");
            }
            return;
        }
        if (!Objects.equals(submitDTO.getPredictType(), PREDICT_TYPE_OUTCOME)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "不支持的竞猜类型");
        }
        if (!StringUtils.hasText(submitDTO.getPredictOutcome())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "胜平负竞猜需要填写预测结果");
        }
    }

    private PredictionRecordVO toVO(Prediction prediction, MatchInfo matchInfo) {
        PredictionRecordVO vo = new PredictionRecordVO();
        BeanUtils.copyProperties(prediction, vo);
        if (matchInfo != null) {
            vo.setMatchNo(matchInfo.getMatchNo());
            vo.setHomeTeamName(matchInfo.getHomeTeamName());
            vo.setAwayTeamName(matchInfo.getAwayTeamName());
            vo.setKickoffTime(matchInfo.getKickoffTime());
            vo.setActualHomeScore(matchInfo.getHomeScore());
            vo.setActualAwayScore(matchInfo.getAwayScore());
            if (Objects.equals(prediction.getSettleStatus(), SETTLE_STATUS_DONE)) {
                vo.setSettleRemark(PredictionSettlementCalculator.buildSettleRemark(
                        prediction, matchInfo, safeInt(prediction.getRewardPoints())));
            }
        }
        return vo;
    }

    private AdminPredictionSettlementRecordVO toSettlementRecordVO(Prediction prediction,
                                                                  MatchInfo matchInfo,
                                                                  String actualOutcome,
                                                                  User user) {
        AdminPredictionSettlementRecordVO vo = new AdminPredictionSettlementRecordVO();
        vo.setId(prediction.getId());
        vo.setUserId(prediction.getUserId());
        vo.setNickname(user == null ? "-" : user.getNickname());
        vo.setPhone(user == null ? null : user.getPhone());
        vo.setPredictType(prediction.getPredictType());
        vo.setPredictHomeScore(prediction.getPredictHomeScore());
        vo.setPredictAwayScore(prediction.getPredictAwayScore());
        vo.setPredictOutcome(prediction.getPredictOutcome());
        vo.setSettleStatus(prediction.getSettleStatus());
        vo.setRewardPoints(prediction.getRewardPoints());
        vo.setActualHomeScore(matchInfo.getHomeScore());
        vo.setActualAwayScore(matchInfo.getAwayScore());
        vo.setCreatedAt(prediction.getCreatedAt());
        if (Objects.equals(prediction.getSettleStatus(), SETTLE_STATUS_DONE)) {
            vo.setSettleRemark(PredictionSettlementCalculator.buildSettleRemark(
                    prediction, matchInfo, safeInt(prediction.getRewardPoints())));
        } else {
            vo.setSettleRemark("待结算");
        }
        return vo;
    }

    private Map<Long, MatchInfo> getMatchMap(Set<Long> matchIds) {
        if (matchIds == null || matchIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<MatchInfo> matches = matchInfoService.listByIds(matchIds);
        Map<Long, MatchInfo> matchMap = new LinkedHashMap<>();
        for (MatchInfo matchInfo : matches) {
            matchMap.put(matchInfo.getId(), matchInfo);
        }
        return matchMap;
    }

    private void applyPointDelta(Long userId, Long predictionId, int deltaPoints, String remark, long now) {
        PointAccount pointAccount = pointAccountMapper.selectOne(new LambdaQueryWrapper<PointAccount>()
                .eq(PointAccount::getUserId, userId)
                .last("limit 1"));
        if (pointAccount == null) {
            pointAccount = new PointAccount();
            pointAccount.setUserId(userId);
            pointAccount.setTotalPoints(0);
            pointAccount.setAvailablePoints(0);
            pointAccount.setCreatedAt(now);
        }

        int newTotalPoints = safeInt(pointAccount.getTotalPoints()) + deltaPoints;
        int newAvailablePoints = safeInt(pointAccount.getAvailablePoints()) + deltaPoints;
        if (newTotalPoints < 0 || newAvailablePoints < 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "结算后用户积分不能小于 0");
        }

        pointAccount.setTotalPoints(newTotalPoints);
        pointAccount.setAvailablePoints(newAvailablePoints);
        pointAccount.setUpdatedAt(now);
        if (pointAccount.getId() == null) {
            pointAccountMapper.insert(pointAccount);
        } else {
            pointAccountMapper.updateById(pointAccount);
        }

        PointLog pointLog = new PointLog();
        pointLog.setUserId(userId);
        pointLog.setChangeType(deltaPoints > 0 ? POINT_CHANGE_INCREASE : POINT_CHANGE_DECREASE);
        pointLog.setChangePoints(deltaPoints);
        pointLog.setBalanceAfter(newAvailablePoints);
        pointLog.setSourceType("PREDICTION");
        pointLog.setSourceId(predictionId);
        pointLog.setRemark(remark);
        pointLog.setCreatedAt(now);
        pointLog.setUpdatedAt(now);
        pointLogMapper.insert(pointLog);
    }

    private User assertAdminOperator(Long operatorUserId) {
        Long resolvedOperatorUserId = operatorUserId;
        if (resolvedOperatorUserId == null) {
            AuthUser authUser = AuthUserContext.get();
            resolvedOperatorUserId = authUser == null ? null : authUser.getUserId();
        }
        if (resolvedOperatorUserId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "当前接口需要管理员登录后访问");
        }

        User adminUser = userMapper.selectById(resolvedOperatorUserId);
        if (adminUser == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "管理员用户不存在");
        }
        if (!Objects.equals(adminUser.getUserType(), UserConstant.USER_TYPE_ADMIN)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "当前用户没有管理员权限");
        }
        if (!isNormalUser(adminUser)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "当前管理员账号已被禁用");
        }
        return adminUser;
    }

    private boolean isNormalUser(User user) {
        return user.getStatus() != null && user.getStatus() == UserConstant.USER_STATUS_NORMAL;
    }

    private Long resolveUserId(Long requestUserId) {
        AuthUser authUser = AuthUserContext.get();
        if (authUser == null || authUser.getUserId() == null) {
            return requestUserId;
        }
        if (authUser.getRole() != null && authUser.getRole() >= UserConstant.USER_TYPE_ADMIN && requestUserId != null) {
            return requestUserId;
        }
        return authUser.getUserId();
    }

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    private String safeValue(String value) {
        return value == null ? "-" : value;
    }

    private static class MatchSettlementSummary {
        private int totalPredictionCount;
        private int pendingPredictionCount;
        private int settledPredictionCount;
        private int rewardedPredictionCount;
        private int totalRewardPoints;
    }
}

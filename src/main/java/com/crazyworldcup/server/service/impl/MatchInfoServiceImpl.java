package com.crazyworldcup.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crazyworldcup.server.common.enums.ResultCode;
import com.crazyworldcup.server.common.exception.BusinessException;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminMatchUpdateDTO;
import com.crazyworldcup.server.domain.dto.MatchQueryDTO;
import com.crazyworldcup.server.domain.entity.MatchInfo;
import com.crazyworldcup.server.domain.entity.Prediction;
import com.crazyworldcup.server.domain.vo.MatchDetailVO;
import com.crazyworldcup.server.domain.vo.MatchListItemVO;
import com.crazyworldcup.server.mapper.MatchInfoMapper;
import com.crazyworldcup.server.mapper.PredictionMapper;
import com.crazyworldcup.server.service.AdminOperationLogService;
import com.crazyworldcup.server.service.MatchInfoService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MatchInfoServiceImpl extends ServiceImpl<MatchInfoMapper, MatchInfo> implements MatchInfoService {

    private static final int STATUS_NOT_STARTED = 0;
    private static final int STATUS_PLAYING = 1;
    private static final int STATUS_FINISHED = 2;

    private final AdminOperationLogService adminOperationLogService;
    private final PredictionMapper predictionMapper;

    public MatchInfoServiceImpl(AdminOperationLogService adminOperationLogService,
                                PredictionMapper predictionMapper) {
        this.adminOperationLogService = adminOperationLogService;
        this.predictionMapper = predictionMapper;
    }

    @Override
    public PageResponse<MatchListItemVO> pageMatches(MatchQueryDTO queryDTO) {
        Page<MatchInfo> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<MatchInfo> wrapper = buildQueryWrapper(queryDTO);
        wrapper.orderByAsc(MatchInfo::getKickoffTime);

        Page<MatchInfo> matchPage = page(page, wrapper);
        List<MatchListItemVO> records = matchPage.getRecords().stream()
                .map(this::toListItemVO)
                .collect(Collectors.toList());

        return PageResponse.of(matchPage.getCurrent(), matchPage.getSize(), matchPage.getTotal(), records);
    }

    @Override
    public MatchDetailVO getMatchDetail(Long id) {
        MatchInfo matchInfo = getById(id);
        if (matchInfo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "比赛不存在");
        }
        return toDetailVO(matchInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createMatch(AdminMatchUpdateDTO createDTO) {
        validateMatchUpdate(createDTO);
        assertMatchNoUnique(createDTO.getMatchNo(), null);

        long now = System.currentTimeMillis();
        MatchInfo matchInfo = new MatchInfo();
        fillMatch(matchInfo, createDTO, now);
        matchInfo.setCreatedAt(now);
        matchInfo.setUpdatedAt(now);
        save(matchInfo);
        adminOperationLogService.record(
                null,
                "MATCH_CREATE",
                "MATCH",
                matchInfo.getId(),
                "新增比赛：" + matchInfo.getHomeTeamName() + " vs " + matchInfo.getAwayTeamName()
                        + "，状态：" + displayMatchStatus(matchInfo.getStatus())
                        + "，比分：" + displayScore(matchInfo.getHomeScore(), matchInfo.getAwayScore())
        );
        return matchInfo.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMatch(Long matchId, AdminMatchUpdateDTO updateDTO) {
        MatchInfo matchInfo = getById(matchId);
        if (matchInfo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "比赛不存在");
        }

        validateMatchUpdate(updateDTO);
        assertMatchNoUnique(updateDTO.getMatchNo(), matchId);

        fillMatch(matchInfo, updateDTO, System.currentTimeMillis());
        updateById(matchInfo);
        adminOperationLogService.record(
                null,
                "MATCH_UPDATE",
                "MATCH",
                matchInfo.getId(),
                "更新比赛：" + matchInfo.getHomeTeamName() + " vs " + matchInfo.getAwayTeamName()
                        + "，状态：" + displayMatchStatus(matchInfo.getStatus())
                        + "，比分：" + displayScore(matchInfo.getHomeScore(), matchInfo.getAwayScore())
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMatch(Long matchId) {
        MatchInfo matchInfo = getById(matchId);
        if (matchInfo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "比赛不存在");
        }

        Long predictionCount = predictionMapper.selectCount(new LambdaQueryWrapper<Prediction>()
                .eq(Prediction::getMatchId, matchId));
        if (predictionCount != null && predictionCount > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "当前比赛已有竞猜记录，不能直接删除");
        }

        removeById(matchId);
        adminOperationLogService.record(
                null,
                "MATCH_DELETE",
                "MATCH",
                matchId,
                "删除比赛：" + matchInfo.getHomeTeamName() + " vs " + matchInfo.getAwayTeamName()
        );
    }

    private void validateMatchUpdate(AdminMatchUpdateDTO updateDTO) {
        if (updateDTO.getHomeTeamName().trim().equalsIgnoreCase(updateDTO.getAwayTeamName().trim())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "主队和客队不能相同");
        }

        Integer status = updateDTO.getStatus();
        if (status == null || (status != STATUS_NOT_STARTED && status != STATUS_PLAYING && status != STATUS_FINISHED)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "比赛状态不合法");
        }

        Integer homeScore = updateDTO.getHomeScore();
        Integer awayScore = updateDTO.getAwayScore();
        if ((homeScore == null) != (awayScore == null)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "主客队比分需要同时填写或同时留空");
        }
        if (homeScore != null && homeScore < 0 || awayScore != null && awayScore < 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "比赛比分不能小于 0");
        }

        if (status == STATUS_FINISHED && (homeScore == null || awayScore == null)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "比赛已结束时必须填写完整比分");
        }

        if (status == STATUS_NOT_STARTED && (homeScore != null || awayScore != null)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "未开始比赛不应填写比分");
        }

        if (updateDTO.getKickoffTime() == null || updateDTO.getKickoffTime() <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "开赛时间不合法");
        }
    }

    private LambdaQueryWrapper<MatchInfo> buildQueryWrapper(MatchQueryDTO queryDTO) {
        LambdaQueryWrapper<MatchInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(queryDTO.getStage()), MatchInfo::getStage, queryDTO.getStage());
        wrapper.eq(StringUtils.hasText(queryDTO.getGroupName()), MatchInfo::getGroupName, queryDTO.getGroupName());
        wrapper.eq(queryDTO.getStatus() != null, MatchInfo::getStatus, queryDTO.getStatus());
        wrapper.and(StringUtils.hasText(queryDTO.getTeamName()), item ->
                item.like(MatchInfo::getHomeTeamName, queryDTO.getTeamName())
                        .or()
                        .like(MatchInfo::getAwayTeamName, queryDTO.getTeamName()));

        if (queryDTO.getMatchDate() != null) {
            long start = queryDTO.getMatchDate()
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();
            long end = start + 24 * 60 * 60 * 1000L;
            wrapper.ge(MatchInfo::getKickoffTime, start)
                    .lt(MatchInfo::getKickoffTime, end);
        }
        return wrapper;
    }

    private MatchListItemVO toListItemVO(MatchInfo matchInfo) {
        MatchListItemVO itemVO = new MatchListItemVO();
        BeanUtils.copyProperties(matchInfo, itemVO);
        return itemVO;
    }

    private MatchDetailVO toDetailVO(MatchInfo matchInfo) {
        MatchDetailVO detailVO = new MatchDetailVO();
        BeanUtils.copyProperties(matchInfo, detailVO);
        return detailVO;
    }

    private void fillMatch(MatchInfo matchInfo, AdminMatchUpdateDTO updateDTO, long now) {
        matchInfo.setMatchNo(updateDTO.getMatchNo().trim());
        matchInfo.setStage(updateDTO.getStage().trim());
        matchInfo.setGroupName(normalizeText(updateDTO.getGroupName()));
        matchInfo.setHomeTeamName(updateDTO.getHomeTeamName().trim());
        matchInfo.setAwayTeamName(updateDTO.getAwayTeamName().trim());
        matchInfo.setHomeScore(updateDTO.getHomeScore());
        matchInfo.setAwayScore(updateDTO.getAwayScore());
        matchInfo.setStatus(updateDTO.getStatus());
        matchInfo.setKickoffTime(updateDTO.getKickoffTime());
        matchInfo.setStadium(normalizeText(updateDTO.getStadium()));
        matchInfo.setCity(normalizeText(updateDTO.getCity()));
        matchInfo.setUpdatedAt(now);
    }

    private String normalizeText(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private void assertMatchNoUnique(String matchNo, Long excludeId) {
        MatchInfo existing = lambdaQuery()
                .eq(MatchInfo::getMatchNo, matchNo.trim())
                .ne(excludeId != null, MatchInfo::getId, excludeId)
                .last("limit 1")
                .one();
        if (existing != null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "比赛编号已存在");
        }
    }

    private String displayMatchStatus(Integer status) {
        if (status == null) {
            return "-";
        }
        if (status == STATUS_NOT_STARTED) {
            return "未开始";
        }
        if (status == STATUS_PLAYING) {
            return "进行中";
        }
        if (status == STATUS_FINISHED) {
            return "已结束";
        }
        return String.valueOf(status);
    }

    private String displayScore(Integer homeScore, Integer awayScore) {
        if (homeScore == null || awayScore == null) {
            return "-";
        }
        return homeScore + ":" + awayScore;
    }
}

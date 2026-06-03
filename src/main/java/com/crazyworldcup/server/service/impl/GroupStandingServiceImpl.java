package com.crazyworldcup.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crazyworldcup.server.common.enums.ResultCode;
import com.crazyworldcup.server.common.exception.BusinessException;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminGroupStandingQueryDTO;
import com.crazyworldcup.server.domain.dto.AdminGroupStandingSaveDTO;
import com.crazyworldcup.server.domain.dto.GroupStandingQueryDTO;
import com.crazyworldcup.server.domain.entity.GroupStanding;
import com.crazyworldcup.server.domain.vo.GroupStandingVO;
import com.crazyworldcup.server.mapper.GroupStandingMapper;
import com.crazyworldcup.server.service.AdminOperationLogService;
import com.crazyworldcup.server.service.GroupStandingService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GroupStandingServiceImpl extends ServiceImpl<GroupStandingMapper, GroupStanding> implements GroupStandingService {

    private final AdminOperationLogService adminOperationLogService;

    public GroupStandingServiceImpl(AdminOperationLogService adminOperationLogService) {
        this.adminOperationLogService = adminOperationLogService;
    }

    @Override
    public List<GroupStandingVO> listStandings(GroupStandingQueryDTO queryDTO) {
        LambdaQueryWrapper<GroupStanding> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(queryDTO.getGroupName()), GroupStanding::getGroupName, queryDTO.getGroupName())
                .orderByAsc(GroupStanding::getGroupName)
                .orderByAsc(GroupStanding::getRankNo);

        return list(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public PageResponse<GroupStandingVO> pageAdminStandings(AdminGroupStandingQueryDTO queryDTO) {
        Page<GroupStanding> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<GroupStanding> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(queryDTO.getGroupName()), GroupStanding::getGroupName, queryDTO.getGroupName())
                .like(StringUtils.hasText(queryDTO.getTeamName()), GroupStanding::getTeamName, queryDTO.getTeamName())
                .orderByAsc(GroupStanding::getGroupName)
                .orderByAsc(GroupStanding::getRankNo);

        Page<GroupStanding> standingPage = page(page, wrapper);
        List<GroupStandingVO> records = standingPage.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return PageResponse.of(standingPage.getCurrent(), standingPage.getSize(), standingPage.getTotal(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createStanding(AdminGroupStandingSaveDTO saveDTO) {
        validateSaveDTO(saveDTO);
        assertUniqueGroupRanking(saveDTO.getGroupName(), saveDTO.getRankNo(), null);
        assertUniqueGroupTeam(saveDTO.getGroupName(), saveDTO.getTeamName(), null);

        long now = System.currentTimeMillis();
        GroupStanding standing = new GroupStanding();
        fillStanding(standing, saveDTO, now);
        standing.setCreatedAt(now);
        standing.setUpdatedAt(now);
        save(standing);
        adminOperationLogService.record(
                null,
                "STANDING_CREATE",
                "STANDING",
                standing.getId(),
                "新增积分榜记录：" + standing.getGroupName() + " - " + standing.getTeamName()
        );
        return standing.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStanding(Long id, AdminGroupStandingSaveDTO saveDTO) {
        GroupStanding standing = getById(id);
        if (standing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "积分榜记录不存在");
        }

        validateSaveDTO(saveDTO);
        assertUniqueGroupRanking(saveDTO.getGroupName(), saveDTO.getRankNo(), id);
        assertUniqueGroupTeam(saveDTO.getGroupName(), saveDTO.getTeamName(), id);

        fillStanding(standing, saveDTO, System.currentTimeMillis());
        updateById(standing);
        adminOperationLogService.record(
                null,
                "STANDING_UPDATE",
                "STANDING",
                standing.getId(),
                "更新积分榜记录：" + standing.getGroupName() + " - " + standing.getTeamName()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStanding(Long id) {
        GroupStanding standing = getById(id);
        if (standing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "积分榜记录不存在");
        }
        removeById(id);
        adminOperationLogService.record(
                null,
                "STANDING_DELETE",
                "STANDING",
                id,
                "删除积分榜记录：" + standing.getGroupName() + " - " + standing.getTeamName()
        );
    }

    private GroupStandingVO toVO(GroupStanding standing) {
        GroupStandingVO vo = new GroupStandingVO();
        BeanUtils.copyProperties(standing, vo);
        return vo;
    }

    private void fillStanding(GroupStanding standing, AdminGroupStandingSaveDTO saveDTO, long now) {
        standing.setGroupName(saveDTO.getGroupName().trim());
        standing.setTeamId(saveDTO.getTeamId());
        standing.setTeamName(saveDTO.getTeamName().trim());
        standing.setPlayed(saveDTO.getPlayed());
        standing.setWinCount(saveDTO.getWinCount());
        standing.setDrawCount(saveDTO.getDrawCount());
        standing.setLoseCount(saveDTO.getLoseCount());
        standing.setGoalsFor(saveDTO.getGoalsFor());
        standing.setGoalsAgainst(saveDTO.getGoalsAgainst());
        standing.setGoalDifference(saveDTO.getGoalsFor() - saveDTO.getGoalsAgainst());
        standing.setPoints(saveDTO.getWinCount() * 3 + saveDTO.getDrawCount());
        standing.setRankNo(saveDTO.getRankNo());
        standing.setUpdatedAt(now);
    }

    private void validateSaveDTO(AdminGroupStandingSaveDTO saveDTO) {
        int played = safeInt(saveDTO.getPlayed());
        int winCount = safeInt(saveDTO.getWinCount());
        int drawCount = safeInt(saveDTO.getDrawCount());
        int loseCount = safeInt(saveDTO.getLoseCount());
        if (played != winCount + drawCount + loseCount) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "已赛场次必须等于胜平负之和");
        }
    }

    private void assertUniqueGroupRanking(String groupName, Integer rankNo, Long excludeId) {
        GroupStanding existing = lambdaQuery()
                .eq(GroupStanding::getGroupName, groupName.trim())
                .eq(GroupStanding::getRankNo, rankNo)
                .ne(excludeId != null, GroupStanding::getId, excludeId)
                .last("limit 1")
                .one();
        if (existing != null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "同一小组内排名不能重复");
        }
    }

    private void assertUniqueGroupTeam(String groupName, String teamName, Long excludeId) {
        GroupStanding existing = lambdaQuery()
                .eq(GroupStanding::getGroupName, groupName.trim())
                .eq(GroupStanding::getTeamName, teamName.trim())
                .ne(excludeId != null, GroupStanding::getId, excludeId)
                .last("limit 1")
                .one();
        if (existing != null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "同一小组内球队不能重复");
        }
    }

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }
}

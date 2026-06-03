package com.crazyworldcup.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminPointLogQueryDTO;
import com.crazyworldcup.server.domain.entity.PointLog;
import com.crazyworldcup.server.domain.entity.User;
import com.crazyworldcup.server.domain.vo.AdminPointLogItemVO;
import com.crazyworldcup.server.domain.vo.PointLogVO;
import com.crazyworldcup.server.mapper.PointLogMapper;
import com.crazyworldcup.server.mapper.UserMapper;
import com.crazyworldcup.server.service.PointLogService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PointLogServiceImpl extends ServiceImpl<PointLogMapper, PointLog> implements PointLogService {

    private final UserMapper userMapper;

    public PointLogServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public List<PointLogVO> listUserPointLogs(Long userId) {
        return lambdaQuery()
                .eq(PointLog::getUserId, userId)
                .orderByDesc(PointLog::getCreatedAt)
                .list()
                .stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public PageResponse<AdminPointLogItemVO> pageAdminPointLogs(AdminPointLogQueryDTO queryDTO) {
        Page<PointLog> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<PointLog> wrapper = new LambdaQueryWrapper<>();

        Set<Long> userIds = findUserIdsByKeyword(queryDTO.getKeyword());
        if (StringUtils.hasText(queryDTO.getKeyword()) && userIds.isEmpty()) {
            return PageResponse.of(queryDTO.getCurrent(), queryDTO.getSize(), 0, Collections.emptyList());
        }

        wrapper.in(userIds != null && !userIds.isEmpty(), PointLog::getUserId, userIds)
                .eq(queryDTO.getChangeType() != null, PointLog::getChangeType, queryDTO.getChangeType())
                .eq(StringUtils.hasText(queryDTO.getSourceType()), PointLog::getSourceType, queryDTO.getSourceType())
                .orderByDesc(PointLog::getCreatedAt);

        Page<PointLog> pointLogPage = page(page, wrapper);
        List<PointLog> logs = pointLogPage.getRecords();
        Set<Long> recordUserIds = logs.stream().map(PointLog::getUserId).collect(Collectors.toSet());
        Map<Long, User> userMap = recordUserIds.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectBatchIds(recordUserIds).stream()
                .collect(Collectors.toMap(User::getId, item -> item));

        List<AdminPointLogItemVO> records = logs.stream()
                .map(item -> toAdminVO(item, userMap.get(item.getUserId())))
                .collect(Collectors.toList());
        return PageResponse.of(pointLogPage.getCurrent(), pointLogPage.getSize(), pointLogPage.getTotal(), records);
    }

    private PointLogVO toVO(PointLog pointLog) {
        PointLogVO pointLogVO = new PointLogVO();
        BeanUtils.copyProperties(pointLog, pointLogVO);
        return pointLogVO;
    }

    private AdminPointLogItemVO toAdminVO(PointLog pointLog, User user) {
        AdminPointLogItemVO itemVO = new AdminPointLogItemVO();
        itemVO.setId(pointLog.getId());
        itemVO.setNickname(user == null ? "-" : user.getNickname());
        itemVO.setPhone(user == null ? null : user.getPhone());
        itemVO.setChangeType(pointLog.getChangeType());
        itemVO.setChangePoints(pointLog.getChangePoints());
        itemVO.setBalanceAfter(pointLog.getBalanceAfter());
        itemVO.setSourceType(pointLog.getSourceType());
        itemVO.setRemark(pointLog.getRemark());
        itemVO.setCreatedAt(pointLog.getCreatedAt());
        return itemVO;
    }

    private Set<Long> findUserIdsByKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return Collections.emptySet();
        }
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                        .like(User::getNickname, keyword)
                        .or()
                        .like(User::getPhone, keyword))
                .stream()
                .map(User::getId)
                .collect(Collectors.toSet());
    }
}

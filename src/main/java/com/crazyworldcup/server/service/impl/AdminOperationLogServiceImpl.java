package com.crazyworldcup.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crazyworldcup.server.common.context.AuthUserContext;
import com.crazyworldcup.server.common.model.AuthUser;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminOperationLogQueryDTO;
import com.crazyworldcup.server.domain.entity.AdminOperationLog;
import com.crazyworldcup.server.domain.entity.User;
import com.crazyworldcup.server.domain.vo.AdminOperationLogItemVO;
import com.crazyworldcup.server.mapper.AdminOperationLogMapper;
import com.crazyworldcup.server.mapper.UserMapper;
import com.crazyworldcup.server.service.AdminOperationLogService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AdminOperationLogServiceImpl extends ServiceImpl<AdminOperationLogMapper, AdminOperationLog>
        implements AdminOperationLogService {

    private static final int CONTENT_MAX_LENGTH = 500;

    private final UserMapper userMapper;

    public AdminOperationLogServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public PageResponse<AdminOperationLogItemVO> pageAdminOperationLogs(AdminOperationLogQueryDTO queryDTO) {
        Page<AdminOperationLog> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<AdminOperationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(queryDTO.getOperationType()), AdminOperationLog::getOperationType, queryDTO.getOperationType())
                .eq(StringUtils.hasText(queryDTO.getTargetType()), AdminOperationLog::getTargetType, queryDTO.getTargetType())
                .like(StringUtils.hasText(queryDTO.getKeyword()), AdminOperationLog::getContent, queryDTO.getKeyword())
                .orderByDesc(AdminOperationLog::getCreatedAt);

        Page<AdminOperationLog> logPage = page(page, wrapper);
        List<AdminOperationLog> logs = logPage.getRecords();
        Set<Long> operatorIds = logs.stream()
                .map(AdminOperationLog::getOperatorUserId)
                .collect(Collectors.toSet());
        Map<Long, User> userMap = operatorIds.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectBatchIds(operatorIds).stream()
                .collect(Collectors.toMap(User::getId, item -> item));

        List<AdminOperationLogItemVO> records = logs.stream()
                .map(item -> toVO(item, userMap.get(item.getOperatorUserId())))
                .collect(Collectors.toList());
        return PageResponse.of(logPage.getCurrent(), logPage.getSize(), logPage.getTotal(), records);
    }

    @Override
    public void record(Long operatorUserId, String operationType, String targetType, Long targetId, String content) {
        Long resolvedOperatorUserId = operatorUserId;
        if (resolvedOperatorUserId == null) {
            AuthUser authUser = AuthUserContext.get();
            resolvedOperatorUserId = authUser == null ? null : authUser.getUserId();
        }
        if (resolvedOperatorUserId == null || !StringUtils.hasText(operationType)
                || !StringUtils.hasText(targetType) || !StringUtils.hasText(content)) {
            return;
        }

        long now = System.currentTimeMillis();
        AdminOperationLog operationLog = new AdminOperationLog();
        operationLog.setOperatorUserId(resolvedOperatorUserId);
        operationLog.setOperationType(operationType.trim());
        operationLog.setTargetType(targetType.trim());
        operationLog.setTargetId(targetId);
        operationLog.setContent(truncateContent(content.trim()));
        operationLog.setCreatedAt(now);
        operationLog.setUpdatedAt(now);
        save(operationLog);
    }

    private AdminOperationLogItemVO toVO(AdminOperationLog operationLog, User user) {
        AdminOperationLogItemVO itemVO = new AdminOperationLogItemVO();
        BeanUtils.copyProperties(operationLog, itemVO);
        itemVO.setOperatorNickname(resolveOperatorNickname(user));
        return itemVO;
    }

    private String resolveOperatorNickname(User user) {
        if (user == null) {
            return "-";
        }
        if (StringUtils.hasText(user.getNickname())) {
            return user.getNickname();
        }
        if (StringUtils.hasText(user.getUsername())) {
            return user.getUsername();
        }
        return "-";
    }

    private String truncateContent(String content) {
        if (content.length() <= CONTENT_MAX_LENGTH) {
            return content;
        }
        return content.substring(0, CONTENT_MAX_LENGTH);
    }
}

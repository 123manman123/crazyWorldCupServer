package com.crazyworldcup.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminOperationLogQueryDTO;
import com.crazyworldcup.server.domain.entity.AdminOperationLog;
import com.crazyworldcup.server.domain.vo.AdminOperationLogItemVO;

public interface AdminOperationLogService extends IService<AdminOperationLog> {

    PageResponse<AdminOperationLogItemVO> pageAdminOperationLogs(AdminOperationLogQueryDTO queryDTO);

    void record(Long operatorUserId, String operationType, String targetType, Long targetId, String content);
}

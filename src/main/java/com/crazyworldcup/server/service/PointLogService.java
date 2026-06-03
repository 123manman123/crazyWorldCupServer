package com.crazyworldcup.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminPointLogQueryDTO;
import com.crazyworldcup.server.domain.entity.PointLog;
import com.crazyworldcup.server.domain.vo.AdminPointLogItemVO;
import com.crazyworldcup.server.domain.vo.PointLogVO;

import java.util.List;

public interface PointLogService extends IService<PointLog> {

    List<PointLogVO> listUserPointLogs(Long userId);

    PageResponse<AdminPointLogItemVO> pageAdminPointLogs(AdminPointLogQueryDTO queryDTO);
}

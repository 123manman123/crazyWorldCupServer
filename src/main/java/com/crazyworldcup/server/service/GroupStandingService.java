package com.crazyworldcup.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminGroupStandingQueryDTO;
import com.crazyworldcup.server.domain.dto.AdminGroupStandingSaveDTO;
import com.crazyworldcup.server.domain.dto.GroupStandingQueryDTO;
import com.crazyworldcup.server.domain.entity.GroupStanding;
import com.crazyworldcup.server.domain.vo.GroupStandingVO;

import java.util.List;

public interface GroupStandingService extends IService<GroupStanding> {

    List<GroupStandingVO> listStandings(GroupStandingQueryDTO queryDTO);

    PageResponse<GroupStandingVO> pageAdminStandings(AdminGroupStandingQueryDTO queryDTO);

    Long createStanding(AdminGroupStandingSaveDTO saveDTO);

    void updateStanding(Long id, AdminGroupStandingSaveDTO saveDTO);

    void deleteStanding(Long id);
}

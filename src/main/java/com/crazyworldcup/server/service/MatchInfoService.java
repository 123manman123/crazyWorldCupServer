package com.crazyworldcup.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminMatchUpdateDTO;
import com.crazyworldcup.server.domain.dto.MatchQueryDTO;
import com.crazyworldcup.server.domain.entity.MatchInfo;
import com.crazyworldcup.server.domain.vo.MatchDetailVO;
import com.crazyworldcup.server.domain.vo.MatchListItemVO;

public interface MatchInfoService extends IService<MatchInfo> {

    PageResponse<MatchListItemVO> pageMatches(MatchQueryDTO queryDTO);

    MatchDetailVO getMatchDetail(Long id);

    Long createMatch(AdminMatchUpdateDTO createDTO);

    void updateMatch(Long matchId, AdminMatchUpdateDTO updateDTO);

    void deleteMatch(Long matchId);
}

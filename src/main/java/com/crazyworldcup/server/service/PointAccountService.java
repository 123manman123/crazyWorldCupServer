package com.crazyworldcup.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.RankingQueryDTO;
import com.crazyworldcup.server.domain.entity.PointAccount;
import com.crazyworldcup.server.domain.vo.RankingItemVO;

public interface PointAccountService extends IService<PointAccount> {

    PageResponse<RankingItemVO> pageRanking(RankingQueryDTO queryDTO);
}

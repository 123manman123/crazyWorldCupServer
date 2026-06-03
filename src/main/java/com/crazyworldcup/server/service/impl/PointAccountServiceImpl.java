package com.crazyworldcup.server.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.RankingQueryDTO;
import com.crazyworldcup.server.domain.entity.PointAccount;
import com.crazyworldcup.server.domain.entity.User;
import com.crazyworldcup.server.domain.vo.RankingItemVO;
import com.crazyworldcup.server.mapper.PointAccountMapper;
import com.crazyworldcup.server.mapper.UserMapper;
import com.crazyworldcup.server.service.PointAccountService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PointAccountServiceImpl extends ServiceImpl<PointAccountMapper, PointAccount> implements PointAccountService {

    private final UserMapper userMapper;

    public PointAccountServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public PageResponse<RankingItemVO> pageRanking(RankingQueryDTO queryDTO) {
        Page<PointAccount> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        Page<PointAccount> accountPage = lambdaQuery()
                .orderByDesc(PointAccount::getTotalPoints)
                .orderByDesc(PointAccount::getAvailablePoints)
                .page(page);

        List<RankingItemVO> records = new ArrayList<>();
        long startRank = (accountPage.getCurrent() - 1) * accountPage.getSize() + 1;
        for (int index = 0; index < accountPage.getRecords().size(); index++) {
            PointAccount account = accountPage.getRecords().get(index);
            User user = userMapper.selectById(account.getUserId());

            RankingItemVO itemVO = new RankingItemVO();
            itemVO.setUserId(account.getUserId());
            itemVO.setNickname(user == null ? "匿名用户" : user.getNickname());
            itemVO.setAvatar(user == null ? null : user.getAvatar());
            itemVO.setTotalPoints(account.getTotalPoints());
            itemVO.setAvailablePoints(account.getAvailablePoints());
            itemVO.setRankNo((int) (startRank + index));
            records.add(itemVO);
        }
        return PageResponse.of(accountPage.getCurrent(), accountPage.getSize(), accountPage.getTotal(), records);
    }
}

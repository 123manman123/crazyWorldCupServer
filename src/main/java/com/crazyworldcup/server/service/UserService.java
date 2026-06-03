package com.crazyworldcup.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminUserPointAdjustDTO;
import com.crazyworldcup.server.domain.dto.AdminUserQueryDTO;
import com.crazyworldcup.server.domain.dto.AdminUserStatusUpdateDTO;
import com.crazyworldcup.server.domain.entity.User;
import com.crazyworldcup.server.domain.vo.AdminUserItemVO;
import com.crazyworldcup.server.domain.vo.UserProfileVO;

public interface UserService extends IService<User> {

    UserProfileVO getUserProfile(Long userId);

    PageResponse<AdminUserItemVO> pageAdminUsers(AdminUserQueryDTO queryDTO);

    void updateUserStatus(Long userId, AdminUserStatusUpdateDTO updateDTO);

    void adjustUserPoints(Long userId, AdminUserPointAdjustDTO adjustDTO);

    void deleteGuestUser(Long operatorUserId, Long userId);
}

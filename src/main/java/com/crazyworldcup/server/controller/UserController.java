package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.constant.RoleConstant;
import com.crazyworldcup.server.common.context.AuthUserContext;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.common.model.AuthUser;
import com.crazyworldcup.server.domain.vo.PointLogVO;
import com.crazyworldcup.server.domain.vo.UserProfileVO;
import com.crazyworldcup.server.service.PointLogService;
import com.crazyworldcup.server.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "用户接口", description = "提供用户资料和积分流水查询能力")
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final PointLogService pointLogService;

    public UserController(UserService userService, PointLogService pointLogService) {
        this.userService = userService;
        this.pointLogService = pointLogService;
    }

    @ApiAccess(login = true, role = RoleConstant.GUEST)
    @Operation(summary = "查询用户资料", description = "登录后可根据用户 ID 查询个人资料和积分账户信息")
    @GetMapping("/{userId}/profile")
    public ApiResponse<UserProfileVO> getUserProfile(@Parameter(description = "用户 ID") @PathVariable Long userId) {
        return ApiResponse.success(userService.getUserProfile(resolveTargetUserId(userId)));
    }

    @ApiAccess(login = true, role = RoleConstant.GUEST)
    @Operation(summary = "查询用户积分流水", description = "登录后可根据用户 ID 查询积分变动明细")
    @GetMapping("/{userId}/point-logs")
    public ApiResponse<List<PointLogVO>> listPointLogs(@Parameter(description = "用户 ID") @PathVariable Long userId) {
        return ApiResponse.success(pointLogService.listUserPointLogs(resolveTargetUserId(userId)));
    }

    @ApiAccess(login = true, role = RoleConstant.GUEST)
    @Operation(summary = "查询当前登录用户资料", description = "登录后直接返回当前登录用户资料")
    @GetMapping("/me/profile")
    public ApiResponse<UserProfileVO> getCurrentUserProfile() {
        return ApiResponse.success(userService.getUserProfile(resolveTargetUserId(null)));
    }

    @ApiAccess(login = true, role = RoleConstant.GUEST)
    @Operation(summary = "查询当前登录用户积分流水", description = "登录后直接返回当前登录用户积分流水")
    @GetMapping("/me/point-logs")
    public ApiResponse<List<PointLogVO>> listCurrentUserPointLogs() {
        return ApiResponse.success(pointLogService.listUserPointLogs(resolveTargetUserId(null)));
    }

    private Long resolveTargetUserId(Long requestUserId) {
        AuthUser authUser = AuthUserContext.get();
        if (authUser == null || authUser.getUserId() == null) {
            return requestUserId;
        }
        if (authUser.getRole() != null && authUser.getRole() >= RoleConstant.ADMIN && requestUserId != null) {
            return requestUserId;
        }
        return authUser.getUserId();
    }
}

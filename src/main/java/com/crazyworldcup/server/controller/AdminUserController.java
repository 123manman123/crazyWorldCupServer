package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.constant.RoleConstant;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminUserPointAdjustDTO;
import com.crazyworldcup.server.domain.dto.AdminUserQueryDTO;
import com.crazyworldcup.server.domain.dto.AdminUserStatusUpdateDTO;
import com.crazyworldcup.server.domain.vo.AdminUserItemVO;
import com.crazyworldcup.server.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@ApiAccess(login = true, role = RoleConstant.ADMIN)
@Tag(name = "后台用户管理接口", description = "提供管理员对游客用户的查询、禁用、积分管理和删除能力")
@Validated
@RestController
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "分页查询用户列表", description = "仅管理员可调用，默认返回游客用户列表")
    @GetMapping
    public ApiResponse<PageResponse<AdminUserItemVO>> pageUsers(@ParameterObject @Validated AdminUserQueryDTO queryDTO) {
        return ApiResponse.success(userService.pageAdminUsers(queryDTO));
    }

    @Operation(summary = "更新用户状态", description = "仅管理员可调用，可禁用或启用游客用户")
    @PatchMapping("/{userId}/status")
    public ApiResponse<Void> updateUserStatus(@Parameter(description = "目标用户 ID") @PathVariable Long userId,
                                              @Validated @RequestBody AdminUserStatusUpdateDTO updateDTO) {
        userService.updateUserStatus(userId, updateDTO);
        return ApiResponse.success("用户状态更新成功", null);
    }

    @Operation(summary = "调整用户积分", description = "仅管理员可调用，正数加分，负数扣分")
    @PatchMapping("/{userId}/points")
    public ApiResponse<Void> adjustUserPoints(@Parameter(description = "目标用户 ID") @PathVariable Long userId,
                                              @Validated @RequestBody AdminUserPointAdjustDTO adjustDTO) {
        userService.adjustUserPoints(userId, adjustDTO);
        return ApiResponse.success("用户积分调整成功", null);
    }

    @Operation(summary = "删除用户", description = "仅管理员可调用，会同步删除游客用户的积分账户、积分流水和竞猜记录")
    @DeleteMapping("/{userId}")
    public ApiResponse<Void> deleteUser(@Parameter(description = "目标用户 ID") @PathVariable Long userId,
                                        @Parameter(description = "管理员用户 ID") @RequestParam Long operatorUserId) {
        userService.deleteGuestUser(operatorUserId, userId);
        return ApiResponse.success("用户删除成功", null);
    }
}

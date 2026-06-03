package com.crazyworldcup.server.controller;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.constant.RoleConstant;
import com.crazyworldcup.server.common.model.ApiResponse;
import com.crazyworldcup.server.domain.dto.AdminLoginDTO;
import com.crazyworldcup.server.domain.dto.ForgotPasswordDTO;
import com.crazyworldcup.server.domain.dto.PasswordChangeDTO;
import com.crazyworldcup.server.domain.dto.UserLoginDTO;
import com.crazyworldcup.server.domain.dto.UserRegisterDTO;
import com.crazyworldcup.server.domain.vo.CurrentUserVO;
import com.crazyworldcup.server.domain.vo.LoginResultVO;
import com.crazyworldcup.server.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "登录接口", description = "提供普通用户注册登录、找回密码、管理员登录、当前登录用户查询、改密和退出登录能力")
@Validated
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "普通用户注册", description = "普通用户通过昵称和密码自主注册，注册后默认是游客身份")
    @PostMapping("/register")
    public ApiResponse<LoginResultVO> register(@Validated @RequestBody UserRegisterDTO registerDTO) {
        return ApiResponse.success("注册成功", authService.register(registerDTO));
    }

    @Operation(summary = "普通用户登录", description = "普通用户使用昵称和密码登录")
    @PostMapping("/login")
    public ApiResponse<LoginResultVO> userLogin(@Validated @RequestBody UserLoginDTO loginDTO) {
        return ApiResponse.success("登录成功", authService.userLogin(loginDTO));
    }

    @Operation(summary = "普通用户找回密码", description = "通过昵称和已绑定手机号或邮箱重置普通用户密码")
    @PostMapping("/forgot-password")
    public ApiResponse<Void> forgotPassword(@Validated @RequestBody ForgotPasswordDTO forgotPasswordDTO) {
        authService.forgotPassword(forgotPasswordDTO);
        return ApiResponse.success("密码重置成功", null);
    }

    @Operation(summary = "管理员登录", description = "使用管理员账号和密码完成登录")
    @PostMapping("/admin-login")
    public ApiResponse<LoginResultVO> adminLogin(@Validated @RequestBody AdminLoginDTO loginDTO) {
        return ApiResponse.success("管理员登录成功", authService.adminLogin(loginDTO));
    }

    @ApiAccess(login = true, role = RoleConstant.GUEST)
    @Operation(summary = "查询当前登录用户", description = "根据当前登录态返回用户基本信息")
    @GetMapping("/me")
    public ApiResponse<CurrentUserVO> getCurrentUser() {
        return ApiResponse.success(authService.getCurrentUser());
    }

    @ApiAccess(login = true, role = RoleConstant.GUEST)
    @Operation(summary = "退出登录", description = "清理当前登录 token 对应的服务端会话")
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authService.logout();
        return ApiResponse.success("退出登录成功", null);
    }

    @ApiAccess(login = true, role = RoleConstant.GUEST)
    @Operation(summary = "当前登录用户修改密码", description = "普通用户和管理员登录后都可以修改自己的密码")
    @PostMapping("/change-password")
    public ApiResponse<Void> changePassword(@Validated @RequestBody PasswordChangeDTO changeDTO) {
        authService.changePassword(changeDTO);
        return ApiResponse.success("密码修改成功", null);
    }
}

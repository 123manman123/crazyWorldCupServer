package com.crazyworldcup.server.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.crazyworldcup.server.common.constant.UserConstant;
import com.crazyworldcup.server.common.context.AuthUserContext;
import com.crazyworldcup.server.common.exception.BusinessException;
import com.crazyworldcup.server.common.model.AuthUser;
import com.crazyworldcup.server.common.util.PasswordUtil;
import com.crazyworldcup.server.domain.dto.AdminLoginDTO;
import com.crazyworldcup.server.domain.dto.ForgotPasswordDTO;
import com.crazyworldcup.server.domain.dto.PasswordChangeDTO;
import com.crazyworldcup.server.domain.dto.UserLoginDTO;
import com.crazyworldcup.server.domain.dto.UserRegisterDTO;
import com.crazyworldcup.server.domain.entity.PointAccount;
import com.crazyworldcup.server.domain.entity.User;
import com.crazyworldcup.server.domain.vo.CurrentUserVO;
import com.crazyworldcup.server.domain.vo.LoginResultVO;
import com.crazyworldcup.server.service.AuthSessionService;
import com.crazyworldcup.server.service.PointAccountService;
import com.crazyworldcup.server.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    private static final long GUEST_USER_ID = 2049010789781417985L;

    @Mock
    private UserService userService;

    @Mock
    private PointAccountService pointAccountService;

    @Mock
    private AuthSessionService authSessionService;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(userService, pointAccountService, authSessionService);
    }

    @AfterEach
    void tearDown() {
        AuthUserContext.clear();
    }

    @Test
    void registerCreatesGuestUserPointAccountAndSession() {
        LambdaQueryChainWrapper<User> nicknameWrapper = mockUserQueryResult(null);
        LambdaQueryChainWrapper<User> phoneWrapper = mockUserQueryResult(null);
        LambdaQueryChainWrapper<User> emailWrapper = mockUserQueryResult(null);
        when(userService.lambdaQuery()).thenReturn(
                nicknameWrapper,
                phoneWrapper,
                emailWrapper
        );
        when(userService.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(GUEST_USER_ID);
            return true;
        });
        when(authSessionService.createSession(any(User.class))).thenReturn("token-register");
        when(authSessionService.getExpireSeconds()).thenReturn(7200L);

        UserRegisterDTO registerDTO = new UserRegisterDTO();
        registerDTO.setNickname("  messi  ");
        registerDTO.setPassword(" 123456 ");
        registerDTO.setPhone("13800000000");
        registerDTO.setEmail("messi@example.com");

        LoginResultVO resultVO = authService.register(registerDTO);

        assertEquals(Long.valueOf(GUEST_USER_ID), resultVO.getUserId());
        assertEquals("messi", resultVO.getNickname());
        assertEquals("token-register", resultVO.getAccessToken());
        assertEquals(Long.valueOf(7200L), resultVO.getExpiresIn());

        ArgumentCaptor<User> savedUserCaptor = ArgumentCaptor.forClass(User.class);
        verify(userService).save(savedUserCaptor.capture());
        assertEquals("messi", savedUserCaptor.getValue().getNickname());
        assertEquals("13800000000", savedUserCaptor.getValue().getPhone());
        assertEquals("messi@example.com", savedUserCaptor.getValue().getEmail());
        assertEquals(Integer.valueOf(UserConstant.USER_TYPE_GUEST), savedUserCaptor.getValue().getUserType());
        assertEquals(Integer.valueOf(UserConstant.USER_STATUS_NORMAL), savedUserCaptor.getValue().getStatus());

        ArgumentCaptor<User> updatedUserCaptor = ArgumentCaptor.forClass(User.class);
        verify(userService).updateById(updatedUserCaptor.capture());
        assertEquals(
                PasswordUtil.hash("123456", GUEST_USER_ID),
                updatedUserCaptor.getValue().getPasswordHash()
        );

        ArgumentCaptor<PointAccount> pointAccountCaptor = ArgumentCaptor.forClass(PointAccount.class);
        verify(pointAccountService).save(pointAccountCaptor.capture());
        assertEquals(Long.valueOf(GUEST_USER_ID), pointAccountCaptor.getValue().getUserId());
        assertEquals(Integer.valueOf(0), pointAccountCaptor.getValue().getTotalPoints());
        assertEquals(Integer.valueOf(0), pointAccountCaptor.getValue().getAvailablePoints());
    }

    @Test
    void userLoginReturnsTokenForGuestUser() {
        User guestUser = buildGuestUser(GUEST_USER_ID, "messi", PasswordUtil.hash("123456", GUEST_USER_ID));
        LambdaQueryChainWrapper<User> guestWrapper = mockUserQueryResult(guestUser);
        when(userService.lambdaQuery()).thenReturn(guestWrapper);
        when(authSessionService.createSession(guestUser)).thenReturn("token-login");
        when(authSessionService.getExpireSeconds()).thenReturn(7200L);

        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setNickname("messi");
        loginDTO.setPassword("123456");

        LoginResultVO resultVO = authService.userLogin(loginDTO);

        assertEquals("token-login", resultVO.getAccessToken());
        assertEquals(Long.valueOf(GUEST_USER_ID), resultVO.getUserId());
        assertEquals(Integer.valueOf(UserConstant.USER_TYPE_GUEST), resultVO.getUserType());
    }

    @Test
    void adminLoginReturnsTokenForAdminUser() {
        User adminUser = new User();
        adminUser.setId(9001L);
        adminUser.setUsername("admin");
        adminUser.setNickname("系统管理员");
        adminUser.setPasswordHash(PasswordUtil.hash("123456", 9001L));
        adminUser.setUserType(UserConstant.USER_TYPE_ADMIN);
        adminUser.setStatus(UserConstant.USER_STATUS_NORMAL);

        LambdaQueryChainWrapper<User> adminWrapper = mockUserQueryResult(adminUser);
        when(userService.lambdaQuery()).thenReturn(adminWrapper);
        when(authSessionService.createSession(adminUser)).thenReturn("token-admin");
        when(authSessionService.getExpireSeconds()).thenReturn(7200L);

        AdminLoginDTO loginDTO = new AdminLoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("123456");

        LoginResultVO resultVO = authService.adminLogin(loginDTO);

        assertEquals("token-admin", resultVO.getAccessToken());
        assertEquals(Long.valueOf(9001L), resultVO.getUserId());
        assertEquals(Integer.valueOf(UserConstant.USER_TYPE_ADMIN), resultVO.getUserType());
    }

    @Test
    void forgotPasswordResetsHashWhenPhoneMatches() {
        User guestUser = buildGuestUser(GUEST_USER_ID, "messi", PasswordUtil.hash("old-pass", GUEST_USER_ID));
        guestUser.setPhone("13800000000");
        guestUser.setEmail("messi@example.com");
        LambdaQueryChainWrapper<User> guestWrapper = mockUserQueryResult(guestUser);
        when(userService.lambdaQuery()).thenReturn(guestWrapper);

        ForgotPasswordDTO forgotPasswordDTO = new ForgotPasswordDTO();
        forgotPasswordDTO.setNickname("messi");
        forgotPasswordDTO.setPhone("13800000000");
        forgotPasswordDTO.setNewPassword("new-pass");

        authService.forgotPassword(forgotPasswordDTO);

        ArgumentCaptor<User> updatedUserCaptor = ArgumentCaptor.forClass(User.class);
        verify(userService).updateById(updatedUserCaptor.capture());
        assertEquals(
                PasswordUtil.hash("new-pass", GUEST_USER_ID),
                updatedUserCaptor.getValue().getPasswordHash()
        );
    }

    @Test
    void changePasswordUpdatesCurrentUserPasswordHash() {
        User currentUser = buildGuestUser(GUEST_USER_ID, "messi", PasswordUtil.hash("old-pass", GUEST_USER_ID));
        when(userService.getById(GUEST_USER_ID)).thenReturn(currentUser);
        AuthUserContext.set(buildAuthUser(GUEST_USER_ID, UserConstant.USER_TYPE_GUEST, "token-change"));

        PasswordChangeDTO changeDTO = new PasswordChangeDTO();
        changeDTO.setCurrentPassword("old-pass");
        changeDTO.setNewPassword("new-pass");

        authService.changePassword(changeDTO);

        ArgumentCaptor<User> updatedUserCaptor = ArgumentCaptor.forClass(User.class);
        verify(userService).updateById(updatedUserCaptor.capture());
        assertEquals(
                PasswordUtil.hash("new-pass", GUEST_USER_ID),
                updatedUserCaptor.getValue().getPasswordHash()
        );
        assertTrue(updatedUserCaptor.getValue().getUpdatedAt() != null && updatedUserCaptor.getValue().getUpdatedAt() > 0);
    }

    @Test
    void changePasswordRejectsSameNewPassword() {
        User currentUser = buildGuestUser(GUEST_USER_ID, "messi", PasswordUtil.hash("same-pass", GUEST_USER_ID));
        when(userService.getById(GUEST_USER_ID)).thenReturn(currentUser);
        AuthUserContext.set(buildAuthUser(GUEST_USER_ID, UserConstant.USER_TYPE_GUEST, "token-change"));

        PasswordChangeDTO changeDTO = new PasswordChangeDTO();
        changeDTO.setCurrentPassword("same-pass");
        changeDTO.setNewPassword("same-pass");

        BusinessException exception = assertThrows(BusinessException.class, () -> authService.changePassword(changeDTO));
        assertNotNull(exception);
        verify(userService, never()).updateById(any(User.class));
    }

    @Test
    void getCurrentUserReturnsCurrentProfile() {
        User currentUser = buildGuestUser(GUEST_USER_ID, "messi", PasswordUtil.hash("123456", GUEST_USER_ID));
        currentUser.setPhone("13800000000");
        currentUser.setEmail("messi@example.com");
        when(userService.getById(GUEST_USER_ID)).thenReturn(currentUser);
        AuthUserContext.set(buildAuthUser(GUEST_USER_ID, UserConstant.USER_TYPE_GUEST, "token-profile"));

        CurrentUserVO currentUserVO = authService.getCurrentUser();

        assertEquals(Long.valueOf(GUEST_USER_ID), currentUserVO.getUserId());
        assertEquals("messi", currentUserVO.getNickname());
        assertEquals("13800000000", currentUserVO.getPhone());
        assertEquals("messi@example.com", currentUserVO.getEmail());
    }

    @Test
    void logoutDeletesCurrentSessionToken() {
        AuthUserContext.set(buildAuthUser(GUEST_USER_ID, UserConstant.USER_TYPE_GUEST, "token-logout"));

        authService.logout();

        verify(authSessionService).deleteSession("token-logout");
    }

    @SuppressWarnings("unchecked")
    private LambdaQueryChainWrapper<User> mockUserQueryResult(User user) {
        LambdaQueryChainWrapper<User> wrapper =
                org.mockito.Mockito.mock(LambdaQueryChainWrapper.class, Answers.RETURNS_SELF);
        doReturn(user).when(wrapper).one();
        return wrapper;
    }

    private User buildGuestUser(Long userId, String nickname, String passwordHash) {
        User user = new User();
        user.setId(userId);
        user.setNickname(nickname);
        user.setPasswordHash(passwordHash);
        user.setUserType(UserConstant.USER_TYPE_GUEST);
        user.setStatus(UserConstant.USER_STATUS_NORMAL);
        return user;
    }

    private AuthUser buildAuthUser(Long userId, Integer role, String accessToken) {
        AuthUser authUser = new AuthUser();
        authUser.setUserId(userId);
        authUser.setRole(role);
        authUser.setAccessToken(accessToken);
        return authUser;
    }
}

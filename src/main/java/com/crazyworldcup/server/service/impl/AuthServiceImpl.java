package com.crazyworldcup.server.service.impl;

import com.crazyworldcup.server.common.constant.UserConstant;
import com.crazyworldcup.server.common.context.AuthUserContext;
import com.crazyworldcup.server.common.enums.ResultCode;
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
import com.crazyworldcup.server.service.AuthService;
import com.crazyworldcup.server.service.AuthSessionService;
import com.crazyworldcup.server.service.PointAccountService;
import com.crazyworldcup.server.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final PointAccountService pointAccountService;
    private final AuthSessionService authSessionService;

    public AuthServiceImpl(UserService userService,
                           PointAccountService pointAccountService,
                           AuthSessionService authSessionService) {
        this.userService = userService;
        this.pointAccountService = pointAccountService;
        this.authSessionService = authSessionService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResultVO register(UserRegisterDTO registerDTO) {
        String nickname = registerDTO.getNickname().trim();
        String phone = normalizeText(registerDTO.getPhone());
        String email = normalizeText(registerDTO.getEmail());
        if (findGuestUserByNickname(nickname) != null) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该昵称已被注册");
        }
        validateRecoverContact(phone, email);
        assertContactUnique(phone, email, null);

        User user = createGuestUser(nickname, registerDTO.getPassword().trim(), phone, email);
        assertUserAvailable(user, "当前游客账号已被禁用");
        return buildLoginResult(user);
    }

    @Override
    public LoginResultVO userLogin(UserLoginDTO loginDTO) {
        String nickname = loginDTO.getNickname().trim();
        User user = findGuestUserByNickname(nickname);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户不存在，请先注册");
        }
        if (!PasswordUtil.matches(loginDTO.getPassword().trim(), user.getId(), user.getPasswordHash())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "密码不正确");
        }

        assertUserAvailable(user, "当前账号已被禁用");
        return buildLoginResult(user);
    }

    @Override
    public LoginResultVO adminLogin(AdminLoginDTO loginDTO) {
        String username = normalizeText(loginDTO.getUsername());
        User adminUser = userService.lambdaQuery()
                .eq(User::getUsername, username)
                .eq(User::getUserType, UserConstant.USER_TYPE_ADMIN)
                .last("limit 1")
                .one();
        if (adminUser == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "管理员账号不存在");
        }
        if (!PasswordUtil.matches(loginDTO.getPassword().trim(), adminUser.getId(), adminUser.getPasswordHash())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "管理员密码不正确");
        }

        assertUserAvailable(adminUser, "当前管理员账号已被禁用");
        return buildLoginResult(adminUser);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forgotPassword(ForgotPasswordDTO forgotPasswordDTO) {
        String nickname = forgotPasswordDTO.getNickname().trim();
        String phone = normalizeText(forgotPasswordDTO.getPhone());
        String email = normalizeText(forgotPasswordDTO.getEmail());
        validateRecoverContact(phone, email);

        User user = findGuestUserByNickname(nickname);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户不存在");
        }
        if (!matchRecoverContact(user, phone, email)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "昵称与找回信息不匹配");
        }

        user.setPasswordHash(PasswordUtil.hash(forgotPasswordDTO.getNewPassword().trim(), user.getId()));
        user.setUpdatedAt(System.currentTimeMillis());
        userService.updateById(user);
    }

    @Override
    public CurrentUserVO getCurrentUser() {
        AuthUser authUser = AuthUserContext.get();
        if (authUser == null || authUser.getUserId() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "当前未登录");
        }

        User user = userService.getById(authUser.getUserId());
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "当前登录用户不存在");
        }

        assertUserAvailable(user, "当前登录用户已被禁用");
        return toCurrentUserVO(user);
    }

    @Override
    public void logout() {
        AuthUser authUser = AuthUserContext.get();
        if (authUser != null) {
            authSessionService.deleteSession(authUser.getAccessToken());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(PasswordChangeDTO changeDTO) {
        User currentUser = getCurrentLoginUser();
        if (!PasswordUtil.matches(changeDTO.getCurrentPassword().trim(), currentUser.getId(), currentUser.getPasswordHash())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "当前密码不正确");
        }
        if (changeDTO.getCurrentPassword().trim().equals(changeDTO.getNewPassword().trim())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "新密码不能与当前密码相同");
        }

        currentUser.setPasswordHash(PasswordUtil.hash(changeDTO.getNewPassword().trim(), currentUser.getId()));
        currentUser.setUpdatedAt(System.currentTimeMillis());
        userService.updateById(currentUser);
    }

    private User findGuestUserByNickname(String nickname) {
        return userService.lambdaQuery()
                .eq(User::getNickname, nickname)
                .eq(User::getUserType, UserConstant.USER_TYPE_GUEST)
                .last("limit 1")
                .one();
    }

    private User createGuestUser(String nickname, String rawPassword, String phone, String email) {
        long now = System.currentTimeMillis();

        User user = new User();
        user.setNickname(nickname);
        user.setPhone(phone);
        user.setEmail(email);
        user.setUserType(UserConstant.USER_TYPE_GUEST);
        user.setStatus(UserConstant.USER_STATUS_NORMAL);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        userService.save(user);
        user.setPasswordHash(PasswordUtil.hash(rawPassword, user.getId()));
        userService.updateById(user);

        PointAccount pointAccount = new PointAccount();
        pointAccount.setUserId(user.getId());
        pointAccount.setTotalPoints(0);
        pointAccount.setAvailablePoints(0);
        pointAccount.setCreatedAt(now);
        pointAccount.setUpdatedAt(now);
        pointAccountService.save(pointAccount);
        return user;
    }

    private void assertUserAvailable(User user, String disabledMessage) {
        if (user.getStatus() == null || user.getStatus() != UserConstant.USER_STATUS_NORMAL) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), disabledMessage);
        }
    }

    private LoginResultVO buildLoginResult(User user) {
        String accessToken = authSessionService.createSession(user);

        LoginResultVO resultVO = new LoginResultVO();
        resultVO.setAccessToken(accessToken);
        resultVO.setExpiresIn(authSessionService.getExpireSeconds());
        resultVO.setUserId(user.getId());
        resultVO.setNickname(user.getNickname());
        resultVO.setUsername(user.getUsername());
        resultVO.setPhone(user.getPhone());
        resultVO.setEmail(user.getEmail());
        resultVO.setUserType(user.getUserType());
        resultVO.setStatus(user.getStatus());
        return resultVO;
    }

    private CurrentUserVO toCurrentUserVO(User user) {
        CurrentUserVO currentUserVO = new CurrentUserVO();
        currentUserVO.setUserId(user.getId());
        currentUserVO.setNickname(user.getNickname());
        currentUserVO.setUsername(user.getUsername());
        currentUserVO.setPhone(user.getPhone());
        currentUserVO.setEmail(user.getEmail());
        currentUserVO.setUserType(user.getUserType());
        currentUserVO.setStatus(user.getStatus());
        return currentUserVO;
    }

    private User getCurrentLoginUser() {
        AuthUser authUser = AuthUserContext.get();
        if (authUser == null || authUser.getUserId() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "当前未登录");
        }
        User currentUser = userService.getById(authUser.getUserId());
        if (currentUser == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "当前登录用户不存在");
        }
        assertUserAvailable(currentUser, "当前登录用户已被禁用");
        return currentUser;
    }

    private void validateRecoverContact(String phone, String email) {
        if (!StringUtils.hasText(phone) && !StringUtils.hasText(email)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "请至少填写手机号或邮箱中的一项");
        }
    }

    private void assertContactUnique(String phone, String email, Long excludeUserId) {
        if (StringUtils.hasText(phone)) {
            User phoneUser = userService.lambdaQuery()
                    .eq(User::getPhone, phone)
                    .ne(excludeUserId != null, User::getId, excludeUserId)
                    .last("limit 1")
                    .one();
            if (phoneUser != null) {
                throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该手机号已被其他账号使用");
            }
        }
        if (StringUtils.hasText(email)) {
            User emailUser = userService.lambdaQuery()
                    .eq(User::getEmail, email)
                    .ne(excludeUserId != null, User::getId, excludeUserId)
                    .last("limit 1")
                    .one();
            if (emailUser != null) {
                throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该邮箱已被其他账号使用");
            }
        }
    }

    private boolean matchRecoverContact(User user, String phone, String email) {
        boolean hasBoundPhone = StringUtils.hasText(user.getPhone());
        boolean hasBoundEmail = StringUtils.hasText(user.getEmail());
        if (!hasBoundPhone && !hasBoundEmail) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "当前账号未绑定手机号或邮箱，暂不支持找回密码");
        }

        boolean phoneMatched = StringUtils.hasText(phone) && hasBoundPhone && phone.equals(user.getPhone());
        boolean emailMatched = StringUtils.hasText(email) && hasBoundEmail && email.equalsIgnoreCase(user.getEmail());
        return phoneMatched || emailMatched;
    }

    private String normalizeText(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}

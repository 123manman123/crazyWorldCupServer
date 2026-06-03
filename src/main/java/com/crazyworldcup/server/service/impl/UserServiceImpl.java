package com.crazyworldcup.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crazyworldcup.server.common.constant.UserConstant;
import com.crazyworldcup.server.common.context.AuthUserContext;
import com.crazyworldcup.server.common.enums.ResultCode;
import com.crazyworldcup.server.common.exception.BusinessException;
import com.crazyworldcup.server.common.model.AuthUser;
import com.crazyworldcup.server.common.model.PageResponse;
import com.crazyworldcup.server.domain.dto.AdminUserPointAdjustDTO;
import com.crazyworldcup.server.domain.dto.AdminUserQueryDTO;
import com.crazyworldcup.server.domain.dto.AdminUserStatusUpdateDTO;
import com.crazyworldcup.server.domain.entity.PointAccount;
import com.crazyworldcup.server.domain.entity.PointLog;
import com.crazyworldcup.server.domain.entity.Prediction;
import com.crazyworldcup.server.domain.entity.User;
import com.crazyworldcup.server.domain.vo.AdminUserItemVO;
import com.crazyworldcup.server.domain.vo.UserProfileVO;
import com.crazyworldcup.server.mapper.PointAccountMapper;
import com.crazyworldcup.server.mapper.PointLogMapper;
import com.crazyworldcup.server.mapper.PredictionMapper;
import com.crazyworldcup.server.mapper.UserMapper;
import com.crazyworldcup.server.service.AdminOperationLogService;
import com.crazyworldcup.server.service.PointAccountService;
import com.crazyworldcup.server.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final PointAccountService pointAccountService;
    private final PointAccountMapper pointAccountMapper;
    private final PointLogMapper pointLogMapper;
    private final PredictionMapper predictionMapper;
    private final AdminOperationLogService adminOperationLogService;

    public UserServiceImpl(PointAccountService pointAccountService,
                           PointAccountMapper pointAccountMapper,
                           PointLogMapper pointLogMapper,
                           PredictionMapper predictionMapper,
                           AdminOperationLogService adminOperationLogService) {
        this.pointAccountService = pointAccountService;
        this.pointAccountMapper = pointAccountMapper;
        this.pointLogMapper = pointLogMapper;
        this.predictionMapper = predictionMapper;
        this.adminOperationLogService = adminOperationLogService;
    }

    @Override
    public UserProfileVO getUserProfile(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户不存在");
        }
        if (user.getStatus() == null || user.getStatus() != UserConstant.USER_STATUS_NORMAL) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "当前用户已被禁用");
        }

        PointAccount pointAccount = getPointAccount(userId);

        UserProfileVO profileVO = new UserProfileVO();
        profileVO.setUserId(user.getId());
        profileVO.setNickname(user.getNickname());
        profileVO.setUsername(user.getUsername());
        profileVO.setAvatar(user.getAvatar());
        profileVO.setPhone(user.getPhone());
        profileVO.setEmail(user.getEmail());
        profileVO.setUserType(user.getUserType());
        profileVO.setStatus(user.getStatus());
        profileVO.setTotalPoints(pointAccount == null ? 0 : pointAccount.getTotalPoints());
        profileVO.setAvailablePoints(pointAccount == null ? 0 : pointAccount.getAvailablePoints());
        return profileVO;
    }

    @Override
    public PageResponse<AdminUserItemVO> pageAdminUsers(AdminUserQueryDTO queryDTO) {
        assertAdminOperator(queryDTO.getOperatorUserId());

        Page<User> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queryDTO.getUserType() != null, User::getUserType, queryDTO.getUserType())
                .eq(queryDTO.getStatus() != null, User::getStatus, queryDTO.getStatus())
                .and(StringUtils.hasText(queryDTO.getKeyword()), item ->
                        item.like(User::getNickname, queryDTO.getKeyword())
                                .or()
                                .like(User::getPhone, queryDTO.getKeyword()))
                .orderByDesc(User::getCreatedAt);

        Page<User> userPage = page(page, wrapper);
        List<AdminUserItemVO> records = userPage.getRecords().stream()
                .map(this::toAdminUserItemVO)
                .collect(Collectors.toList());
        return PageResponse.of(userPage.getCurrent(), userPage.getSize(), userPage.getTotal(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Long userId, AdminUserStatusUpdateDTO updateDTO) {
        User adminUser = assertAdminOperator(updateDTO.getOperatorUserId());
        User guestUser = assertGuestTarget(userId);
        guestUser.setStatus(updateDTO.getStatus());
        guestUser.setUpdatedAt(System.currentTimeMillis());
        updateById(guestUser);
        adminOperationLogService.record(
                adminUser.getId(),
                "USER_STATUS_UPDATE",
                "USER",
                guestUser.getId(),
                (guestUser.getStatus() != null && guestUser.getStatus() == UserConstant.USER_STATUS_NORMAL ? "启用" : "禁用")
                        + "游客用户：" + guestUser.getNickname()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustUserPoints(Long userId, AdminUserPointAdjustDTO adjustDTO) {
        User adminUser = assertAdminOperator(adjustDTO.getOperatorUserId());
        User guestUser = assertGuestTarget(userId);

        Integer changePoints = adjustDTO.getChangePoints();
        if (changePoints == null || changePoints == 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "积分变动值不能为 0");
        }

        PointAccount pointAccount = getPointAccount(userId);
        long now = System.currentTimeMillis();
        if (pointAccount == null) {
            pointAccount = new PointAccount();
            pointAccount.setUserId(userId);
            pointAccount.setTotalPoints(0);
            pointAccount.setAvailablePoints(0);
            pointAccount.setCreatedAt(now);
        }

        int newTotalPoints = pointAccount.getTotalPoints() + changePoints;
        int newAvailablePoints = pointAccount.getAvailablePoints() + changePoints;
        if (newTotalPoints < 0 || newAvailablePoints < 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "扣减后积分不能小于 0");
        }

        pointAccount.setTotalPoints(newTotalPoints);
        pointAccount.setAvailablePoints(newAvailablePoints);
        pointAccount.setUpdatedAt(now);
        if (pointAccount.getId() == null) {
            pointAccountMapper.insert(pointAccount);
        } else {
            pointAccountMapper.updateById(pointAccount);
        }

        PointLog pointLog = new PointLog();
        pointLog.setUserId(userId);
        pointLog.setChangeType(changePoints > 0 ? 1 : 2);
        pointLog.setChangePoints(changePoints);
        pointLog.setBalanceAfter(newAvailablePoints);
        pointLog.setSourceType("ADMIN");
        pointLog.setSourceId(adminUser.getId());
        pointLog.setRemark(StringUtils.hasText(adjustDTO.getRemark()) ? adjustDTO.getRemark() : "管理员手动调整积分");
        pointLog.setCreatedAt(now);
        pointLog.setUpdatedAt(now);
        pointLogMapper.insert(pointLog);
        adminOperationLogService.record(
                adminUser.getId(),
                "USER_POINTS_ADJUST",
                "USER",
                guestUser.getId(),
                "调整用户积分：" + guestUser.getNickname()
                        + "，变动 " + (changePoints > 0 ? "+" : "") + changePoints
                        + (StringUtils.hasText(adjustDTO.getRemark()) ? "，备注：" + adjustDTO.getRemark().trim() : "")
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGuestUser(Long operatorUserId, Long userId) {
        User adminUser = assertAdminOperator(operatorUserId);
        User guestUser = assertGuestTarget(userId);

        pointLogMapper.delete(new LambdaQueryWrapper<PointLog>().eq(PointLog::getUserId, userId));
        pointAccountMapper.delete(new LambdaQueryWrapper<PointAccount>().eq(PointAccount::getUserId, userId));
        predictionMapper.delete(new LambdaQueryWrapper<Prediction>().eq(Prediction::getUserId, userId));
        removeById(userId);
        adminOperationLogService.record(
                adminUser.getId(),
                "USER_DELETE",
                "USER",
                guestUser.getId(),
                "删除游客用户：" + guestUser.getNickname()
        );
    }

    private AdminUserItemVO toAdminUserItemVO(User user) {
        PointAccount pointAccount = getPointAccount(user.getId());

        AdminUserItemVO itemVO = new AdminUserItemVO();
        itemVO.setUserId(user.getId());
        itemVO.setNickname(user.getNickname());
        itemVO.setUsername(user.getUsername());
        itemVO.setAvatar(user.getAvatar());
        itemVO.setPhone(user.getPhone());
        itemVO.setEmail(user.getEmail());
        itemVO.setUserType(user.getUserType());
        itemVO.setStatus(user.getStatus());
        itemVO.setTotalPoints(pointAccount == null ? 0 : pointAccount.getTotalPoints());
        itemVO.setAvailablePoints(pointAccount == null ? 0 : pointAccount.getAvailablePoints());
        itemVO.setCreatedAt(user.getCreatedAt());
        return itemVO;
    }

    private User assertAdminOperator(Long operatorUserId) {
        Long resolvedOperatorUserId = resolveOperatorUserId(operatorUserId);
        if (resolvedOperatorUserId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "当前接口需要管理员登录后访问");
        }

        User adminUser = getById(resolvedOperatorUserId);
        if (adminUser == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "管理员用户不存在");
        }
        if (adminUser.getUserType() == null || adminUser.getUserType() != UserConstant.USER_TYPE_ADMIN) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "当前用户没有管理员权限");
        }
        if (adminUser.getStatus() == null || adminUser.getStatus() != UserConstant.USER_STATUS_NORMAL) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "当前管理员账号已被禁用");
        }
        return adminUser;
    }

    private Long resolveOperatorUserId(Long operatorUserId) {
        if (operatorUserId != null) {
            return operatorUserId;
        }

        AuthUser authUser = AuthUserContext.get();
        if (authUser == null) {
            return null;
        }
        return authUser.getUserId();
    }

    private User assertGuestTarget(Long userId) {
        User targetUser = getById(userId);
        if (targetUser == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "目标用户不存在");
        }
        if (targetUser.getUserType() == null || targetUser.getUserType() != UserConstant.USER_TYPE_GUEST) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "当前操作仅支持游客用户");
        }
        return targetUser;
    }

    private PointAccount getPointAccount(Long userId) {
        return pointAccountService.lambdaQuery()
                .eq(PointAccount::getUserId, userId)
                .one();
    }
}

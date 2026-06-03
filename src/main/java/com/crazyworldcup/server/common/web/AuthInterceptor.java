package com.crazyworldcup.server.common.web;

import com.crazyworldcup.server.common.annotation.ApiAccess;
import com.crazyworldcup.server.common.constant.UserConstant;
import com.crazyworldcup.server.common.context.AuthUserContext;
import com.crazyworldcup.server.common.enums.ResultCode;
import com.crazyworldcup.server.common.exception.BusinessException;
import com.crazyworldcup.server.common.model.AuthUser;
import com.crazyworldcup.server.domain.entity.User;
import com.crazyworldcup.server.service.AuthSessionService;
import com.crazyworldcup.server.service.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final String HEADER_AUTHORIZATION = "Authorization";
    private static final String HEADER_USER_ID = "X-User-Id";

    private final UserService userService;
    private final AuthSessionService authSessionService;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(UserService userService,
                           AuthSessionService authSessionService,
                           ObjectMapper objectMapper) {
        this.userService = userService;
        this.authSessionService = authSessionService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        ApiAccess apiAccess = AnnotationUtils.findAnnotation(handlerMethod.getMethod(), ApiAccess.class);
        if (apiAccess == null) {
            apiAccess = AnnotationUtils.findAnnotation(handlerMethod.getBeanType(), ApiAccess.class);
        }
        if (apiAccess == null || !apiAccess.login()) {
            return true;
        }

        String accessToken = authSessionService.extractToken(request.getHeader(HEADER_AUTHORIZATION));
        Long currentUserId = resolveCurrentUserId(request, accessToken);
        if (currentUserId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "当前接口需要登录后访问");
        }

        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "当前登录用户不存在");
        }
        if (currentUser.getStatus() == null || currentUser.getStatus() != UserConstant.USER_STATUS_NORMAL) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "当前用户已被禁用");
        }
        if (currentUser.getUserType() == null || currentUser.getUserType() < apiAccess.role()) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "当前用户没有访问权限");
        }

        AuthUserContext.set(new AuthUser(currentUser.getId(), currentUser.getUserType(), currentUser.getStatus(), accessToken));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthUserContext.clear();
    }

    private Long resolveCurrentUserId(HttpServletRequest request, String accessToken) {
        if (StringUtils.hasText(accessToken)) {
            Long userId = authSessionService.getUserIdByToken(accessToken);
            if (userId != null) {
                return userId;
            }
        }

        Long userId = parseLong(request.getHeader(HEADER_USER_ID));
        if (userId != null) {
            return userId;
        }

        userId = parseLong(request.getParameter("operatorUserId"));
        if (userId != null) {
            return userId;
        }

        userId = parseLong(request.getParameter("userId"));
        if (userId != null) {
            return userId;
        }

        Object pathVariables = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if (pathVariables instanceof Map) {
            Map<?, ?> variables = (Map<?, ?>) pathVariables;
            userId = parseLong(variables.get("operatorUserId"));
            if (userId != null) {
                return userId;
            }
            userId = parseLong(variables.get("userId"));
            if (userId != null) {
                return userId;
            }
        }

        if (request instanceof CachedBodyHttpServletRequest) {
            String body = ((CachedBodyHttpServletRequest) request).getCachedBodyAsString();
            if (body != null && !body.trim().isEmpty()) {
                try {
                    JsonNode jsonNode = objectMapper.readTree(body);
                    userId = parseLong(jsonNode.path("operatorUserId").asText(null));
                    if (userId != null) {
                        return userId;
                    }
                    userId = parseLong(jsonNode.path("userId").asText(null));
                    if (userId != null) {
                        return userId;
                    }
                } catch (Exception ignored) {
                }
            }
        }

        return null;
    }

    private Long parseLong(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty() || "null".equalsIgnoreCase(text)) {
            return null;
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}

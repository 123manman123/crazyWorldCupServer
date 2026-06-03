package com.crazyworldcup.server.service.impl;

import com.crazyworldcup.server.domain.entity.User;
import com.crazyworldcup.server.service.AuthSessionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class AuthSessionServiceImpl implements AuthSessionService {

    private static final String BEARER_PREFIX = "Bearer ";

    private final StringRedisTemplate stringRedisTemplate;
    private final String tokenPrefix;
    private final long expireSeconds;

    public AuthSessionServiceImpl(StringRedisTemplate stringRedisTemplate,
                                  @Value("${app.auth.token-prefix:crazy-world-cup:token:}") String tokenPrefix,
                                  @Value("${app.auth.expire-seconds:604800}") long expireSeconds) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.tokenPrefix = tokenPrefix;
        this.expireSeconds = expireSeconds;
    }

    @Override
    public String createSession(User user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        stringRedisTemplate.opsForValue().set(buildTokenKey(token), String.valueOf(user.getId()), expireSeconds, TimeUnit.SECONDS);
        return token;
    }

    @Override
    public Long getUserIdByToken(String token) {
        if (!StringUtils.hasText(token)) {
            return null;
        }

        String key = buildTokenKey(token);
        String value = stringRedisTemplate.opsForValue().get(key);
        if (!StringUtils.hasText(value)) {
            return null;
        }

        stringRedisTemplate.expire(key, expireSeconds, TimeUnit.SECONDS);
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    @Override
    public void deleteSession(String token) {
        if (!StringUtils.hasText(token)) {
            return;
        }
        stringRedisTemplate.delete(buildTokenKey(token));
    }

    @Override
    public String extractToken(String authorizationHeader) {
        if (!StringUtils.hasText(authorizationHeader)) {
            return null;
        }

        String value = authorizationHeader.trim();
        if (value.startsWith(BEARER_PREFIX)) {
            return value.substring(BEARER_PREFIX.length()).trim();
        }
        return value;
    }

    @Override
    public long getExpireSeconds() {
        return expireSeconds;
    }

    private String buildTokenKey(String token) {
        return tokenPrefix + token;
    }
}

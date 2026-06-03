package com.crazyworldcup.server.service;

import com.crazyworldcup.server.domain.entity.User;

public interface AuthSessionService {

    String createSession(User user);

    Long getUserIdByToken(String token);

    void deleteSession(String token);

    String extractToken(String authorizationHeader);

    long getExpireSeconds();
}

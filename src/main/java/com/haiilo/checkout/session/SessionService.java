package com.haiilo.checkout.session;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionService {

    private final Set<String> activeSessions = ConcurrentHashMap.newKeySet();

    public String createSession() {
        String sessionId = UUID.randomUUID().toString();
        activeSessions.add(sessionId);
        return sessionId;
    }

    public void requireSession(String sessionId) {
        if (!StringUtils.hasText(sessionId) || !activeSessions.contains(sessionId)) {
            throw new SessionNotFoundException(sessionId);
        }
    }
}

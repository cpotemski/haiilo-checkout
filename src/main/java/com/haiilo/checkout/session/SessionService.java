package com.haiilo.checkout.session;

import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static com.haiilo.checkout.common.validation.Preconditions.requireHasText;

@Service
public class SessionService {

    private final Set<String> activeSessions = ConcurrentHashMap.newKeySet();

    public String createSession() {
        String sessionId = UUID.randomUUID().toString();
        activeSessions.add(sessionId);
        return sessionId;
    }

    public void requireSession(String sessionId) {
        String normalizedSessionId = requireHasText(sessionId, () -> new SessionNotFoundException(sessionId));
        if (!activeSessions.contains(normalizedSessionId)) {
            throw new SessionNotFoundException(normalizedSessionId);
        }
    }
}

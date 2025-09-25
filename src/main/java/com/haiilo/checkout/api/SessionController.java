package com.haiilo.checkout.api;

import com.haiilo.checkout.api.generated.SessionApi;
import com.haiilo.checkout.api.generated.model.SessionResponse;
import com.haiilo.checkout.session.SessionService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SessionController implements SessionApi {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Override
    public ResponseEntity<SessionResponse> createSession() {
        String sessionId = sessionService.createSession();
        SessionResponse response = new SessionResponse();
        response.setSessionId(sessionId);

        ResponseCookie sessionCookie = ResponseCookie.from("sessionId", sessionId)
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                .build();

        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, sessionCookie.toString())
                .body(response);
    }
}

package com.haiilo.checkout.api;

import com.haiilo.checkout.api.generated.SessionApi;
import com.haiilo.checkout.api.generated.model.SessionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SessionController implements SessionApi {

    @Override
    public ResponseEntity<SessionResponse> createSession() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}

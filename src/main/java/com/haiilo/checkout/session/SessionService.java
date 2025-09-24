package com.haiilo.checkout.session;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class SessionService {

    public String createSession() {
        return UUID.randomUUID().toString();
    }
}

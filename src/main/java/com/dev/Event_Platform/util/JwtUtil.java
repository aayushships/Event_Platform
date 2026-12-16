package com.dev.Event_Platform.util;

import java.util.UUID;

import org.springframework.security.oauth2.jwt.Jwt;

public final class JwtUtil {
    private JwtUtil(){}

 public static UUID parserUserId(Jwt jwt){
            return UUID.fromString(jwt.getSubject());
        }

}

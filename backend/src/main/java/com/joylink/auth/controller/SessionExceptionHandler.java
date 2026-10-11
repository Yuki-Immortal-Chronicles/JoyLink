package com.joylink.auth.controller;

import com.joylink.auth.dto.AuthError;
import com.joylink.auth.exception.AuthenticationRequiredException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class SessionExceptionHandler {
    @ExceptionHandler(AuthenticationRequiredException.class)
    public ResponseEntity<AuthError> unauthenticated() {
        return ResponseEntity.status(401)
                .body(new AuthError("AUTHENTICATION_REQUIRED", "登录状态已失效，请重新登录"));
    }
}

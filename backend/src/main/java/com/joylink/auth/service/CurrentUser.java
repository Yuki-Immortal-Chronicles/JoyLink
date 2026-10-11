package com.joylink.auth.service;

import com.joylink.auth.controller.AuthController;
import com.joylink.auth.exception.AuthenticationRequiredException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

/** 所有受保护接口共用的会话检查；每次请求重新确认账户有效。 */
@Service
public class CurrentUser {
    private final AuthService authService;

    public CurrentUser(AuthService authService) {
        this.authService = authService;
    }

    public long requireId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object value = session.getAttribute(AuthController.SESSION_USER_ID);
            if (value instanceof Long id && id > 0 && authService.findActiveUser(id).isPresent()) {
                return id;
            }
            session.invalidate();
        }
        throw new AuthenticationRequiredException();
    }
}

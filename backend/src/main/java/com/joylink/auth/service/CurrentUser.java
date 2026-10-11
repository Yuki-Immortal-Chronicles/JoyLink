package com.joylink.auth.service;

import com.joylink.auth.controller.AuthController;
import com.joylink.auth.exception.AuthenticationRequiredException;
import com.joylink.auth.exception.AdminRequiredException;
import com.joylink.auth.dto.AuthUserResponse;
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
        return requireUser(request).id();
    }

    public long requireAdminId(HttpServletRequest request) {
        AuthUserResponse user = requireUser(request);
        if (!"ADMIN".equals(user.role())) {
            throw new AdminRequiredException();
        }
        return user.id();
    }

    private AuthUserResponse requireUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object value = session.getAttribute(AuthController.SESSION_USER_ID);
            if (value instanceof Long id && id > 0) {
                var user = authService.findActiveUser(id);
                if (user.isPresent()) {
                    return user.get();
                }
            }
            session.invalidate();
        }
        throw new AuthenticationRequiredException();
    }
}

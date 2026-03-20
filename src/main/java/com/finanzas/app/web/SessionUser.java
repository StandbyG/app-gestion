package com.finanzas.app.web;

import com.finanzas.app.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

@Component
public class SessionUser {
    public static final String SESSION_USER_ID = "SESSION_USER_ID";

    public void login(HttpSession session, User user) {
        session.setAttribute(SESSION_USER_ID, user.getId());
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }

    public Long getUserId(HttpSession session) {
        Object value = session.getAttribute(SESSION_USER_ID);
        return value instanceof Long userId ? userId : null;
    }
}
package com.pm.frontend.security;

import com.pm.frontend.service.AuthService;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.VaadinServletResponse;
import jakarta.servlet.http.Cookie;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class SecurityService {

    private final AuthService authService;

    public SecurityService(AuthService authService) {
        this.authService = authService;
    }

    public UserDetails getAuthenticatedUser() {
        var context = SecurityContextHolder.getContext();
        var principal = context.getAuthentication().getPrincipal();

        if (principal instanceof UserDetails) {
            return (UserDetails) principal;
        }

        return null;
    }

    public void logout() {
        // Extract JWT token from cookie
        VaadinServletRequest request = VaadinServletRequest.getCurrent();
        Cookie[] cookies = request.getCookies();
        String token = null;

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("jwt".equals(cookie.getName())) {
                    token = cookie.getValue();
                    break;
                }
            }
        }

        // Call backend logout
        if (token != null) {
            authService.logout(token);
        }

        // Clear JWT cookie
        VaadinServletResponse response = VaadinServletResponse.getCurrent();
        Cookie jwtCookie = new Cookie("jwt", null);
        jwtCookie.setMaxAge(0);
        jwtCookie.setPath("/");
        response.addCookie(jwtCookie);

        // Clear security context
        SecurityContextHolder.clearContext();

        // Redirect to login
        request.getSession().invalidate();
        response.setHeader("Location", "/login");
    }
}


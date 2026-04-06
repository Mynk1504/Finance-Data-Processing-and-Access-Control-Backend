package com.finance.system.config;

import com.finance.system.model.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // Check method first, then class
        AllowedRoles allowedRoles = handlerMethod.getMethodAnnotation(AllowedRoles.class);
        if (allowedRoles == null) {
            allowedRoles = handlerMethod.getBeanType().getAnnotation(AllowedRoles.class);
        }

        // If no annotation is present, allow access
        if (allowedRoles == null) {
            return true;
        }

        String roleHeader = request.getHeader("X-USER-ROLE");

        if (roleHeader == null || roleHeader.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Missing X-USER-ROLE header");
            return false;
        }

        try {
            Role userRole = Role.valueOf(roleHeader.toUpperCase());
            boolean hasAccess = Arrays.asList(allowedRoles.value()).contains(userRole);

            if (!hasAccess) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("Insufficient permissions");
                return false;
            }

            return true;
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Invalid user role");
            return false;
        }
    }
}

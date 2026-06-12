package com.campus.delivery.config;

import com.campus.delivery.common.Constants;
import com.campus.delivery.common.UnauthorizedException;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;

    public AuthInterceptor(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            throw new UnauthorizedException("未登录或Token无效");
        }
        token = token.substring(7);
        if (!jwtUtils.validateToken(token)) {
            throw new UnauthorizedException("Token已过期");
        }
        Long userId = jwtUtils.getUserIdFromToken(token);
        Integer userType = jwtUtils.getUserTypeFromToken(token);
        request.setAttribute("userId", userId);
        request.setAttribute("userType", userType);
        return true;
    }
}

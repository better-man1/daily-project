package com.dailytracker.common;

import com.dailytracker.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            Long userId = JwtUtils.getUserId(token);
            if (userId != null) {
                UserContext.setUserId(userId);
                UserContext.setRole(JwtUtils.getRole(token));
                return true;
            }
        }
        
        // Options request should pass
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        
        response.setStatus(401);
        return false;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}

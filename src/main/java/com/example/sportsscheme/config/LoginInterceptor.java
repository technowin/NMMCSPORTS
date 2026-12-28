package com.example.sportsscheme.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true; // not a controller method
        }
        HandlerMethod method = (HandlerMethod) handler;

        boolean methodHas = method.hasMethodAnnotation(LoginRequired.class);
        boolean classHas = method.getBeanType().isAnnotationPresent(LoginRequired.class);

        if (methodHas || classHas) {
            HttpSession session = request.getSession(false);
            if (session == null || session.getAttribute("userId") == null) {
                response.sendRedirect("/login");
                return false;
            }
        }
        return true;
    }
}
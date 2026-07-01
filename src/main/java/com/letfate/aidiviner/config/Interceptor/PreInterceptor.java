package com.letfate.aidiviner.config.Interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class PreInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        System.out.println(">>>>>> PreInterceptor: " + request.getMethod() + " " + request.getRequestURI());
        System.err.println(">>>>>> PreInterceptor: " + request.getMethod() + " " + request.getRequestURI());
        
        // 允许 OPTIONS 预检请求通过，这是 CORS 请求所必需的
        if (request.getMethod().equalsIgnoreCase("OPTIONS")) {
            System.out.println("PreInterceptor: 允许OPTIONS请求");
            return true;
        }
        System.out.println("PreInterceptor: 继续处理POST请求");
        return true;
    }
}
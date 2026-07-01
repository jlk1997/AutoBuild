package com.letfate.aidiviner.config.Interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.beans.factory.annotation.Autowired;

import com.letfate.aidiviner.redis.CaptchaRedis;
import com.letfate.aidiviner.util.response.ExceptionResponse;
import com.letfate.aidiviner.util.response.ExceptionResponseCode;

@Component
public class CaptchaInterceptor implements HandlerInterceptor {
    @Autowired
    private CaptchaRedis captcha;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 强制输出，确保能看到
        System.out.println("!!!!!!! 验证码拦截器被调用 !!!!!!!");
        System.err.println("!!!!!!! 验证码拦截器被调用 !!!!!!!");
        
        String requestId = request.getRequestId();
        String method = request.getMethod();
        
        System.out.println("=== 验证码拦截器 === RequestID: " + requestId + " Method: " + method + " URI: " + request.getRequestURI());
        
        // 忽略OPTIONS预检请求，只处理实际的POST请求
        if ("OPTIONS".equalsIgnoreCase(method)) {
            System.out.println("忽略OPTIONS预检请求");
            return true;
        }
        
        String key = request.getParameter("captchaKey");
        String code = request.getParameter("captchaCode");
        System.out.println("验证码验证 - Key: " + key + ", 输入的Code: " + code);
        
        if (key == null || key.isEmpty() || code == null || code.isEmpty()) {
            System.out.println("验证码参数为空");
            throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, "验证码参数不能为空");
        }

        String correctCaptchaCode = this.captcha.get(key);
        System.out.println("从Redis获取的验证码: " + correctCaptchaCode);
        if (correctCaptchaCode == null) {
            System.out.println("验证码不存在或已过期 - Key: " + key);
            throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, "验证码已过期或不存在");
        }
        
        if (!code.equalsIgnoreCase(correctCaptchaCode)) {
            System.out.println("验证码不匹配 - 输入: " + code + ", 期望: " + correctCaptchaCode);
            this.captcha.delete(key); // 验证失败时删除验证码
            throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, "验证码错误");
        }
        
        System.out.println("验证码验证成功 - 删除验证码: " + key);
        // 验证成功后删除验证码，防止重复使用
        this.captcha.delete(key);
        System.out.println("=== 验证码拦截器结束 ===");
        return true;
    }
}
package com.letfate.aidiviner.config.Interceptor.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import io.jsonwebtoken.Claims;

import com.letfate.aidiviner.redis.AccessTokenRedis;
import com.letfate.aidiviner.mapper.UserMapper;
import com.letfate.aidiviner.service.UtilService;
import com.letfate.aidiviner.util.response.ExceptionResponse;
import com.letfate.aidiviner.util.response.ExceptionResponseCode;
import com.letfate.aidiviner.entity.Special;
import com.letfate.aidiviner.entity.Auth;
import com.letfate.aidiviner.config.Interceptor.auth.JWTUtil;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Autowired
    private AccessTokenRedis accessToken;
    @Autowired
    private UserMapper user;
    @Autowired
    private UtilService util;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 规则1：始终允许CORS预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            System.out.println("AuthInterceptor: 忽略OPTIONS预检请求");
            return true;
        }
        
        String authHeader = request.getHeader("Authorization");
        System.out.println("AuthInterceptor: 收到Authorization头: " + authHeader);
        
        // 规则2：如果完全没有认证头，则认为是公开访问（例如静态构建），直接放行
        // 后续的服务层将负责处理匿名用户的情况
        if (authHeader == null || authHeader.trim().isEmpty()) {
            System.out.println("AuthInterceptor: 无Authorization头，按公开访问处理，放行。");
            return true;
        }

        // 规则3：如果存在认证头，但格式不正确，则报错
        if (!authHeader.startsWith("Bearer ")) {
            System.out.println("AuthInterceptor: Authorization头格式错误，缺少Bearer前缀");
            throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, "无效的认证格式");
        }

        // 提取token部分（去除"Bearer "前缀）
        String token = authHeader.substring(7).trim();
        
        if (token.isEmpty()) {
            System.out.println("AuthInterceptor: Bearer后的token为空");
            throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, "无效的认证令牌");
        }

        try {
            System.out.println("AuthInterceptor: 开始解析JWT token");
            // 解析JWT
            Claims payload = JWTUtil.parser(token);
            if (payload == null) {
                System.out.println("AuthInterceptor: JWT解析结果为空");
                throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "登录已过期，请重新登录");
            }

            // 获取Redis中的token
            String redisToken = (String) payload.get("token");
            if (redisToken == null) {
                System.out.println("AuthInterceptor: Payload中无token");
                throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "登录信息无效，请重新登录");
            }

            System.out.println("AuthInterceptor: 从Redis获取认证信息");
            // 获取用户认证信息
            Auth auth = this.accessToken.get(redisToken);
            if (auth == null) {
                System.out.println("AuthInterceptor: Redis中找不到token");
                throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "登录已过期，请重新登录");
            }

            System.out.println("AuthInterceptor: 验证用户是否存在");
            // 验证用户是否存在
            if (this.user.selectById(auth.getId()) == null) {
                System.out.println("AuthInterceptor: 用户不存在，ID: " + auth.getId());
                this.accessToken.delete(redisToken);
                throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "用户不存在，请重新登录");
            }

            // 设置认证信息
            this.util.setAttribute(Special.AttributeName.user, auth);
            System.out.println("AuthInterceptor: 认证成功");
            
            return true;

        } catch (ExceptionResponse e) {
            throw e;
        } catch (Exception error) {
            System.out.println("AuthInterceptor: 未预期的错误: " + error.getMessage());
            error.printStackTrace();
            throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "登录验证失败，请重新登录");
        }
    }
}
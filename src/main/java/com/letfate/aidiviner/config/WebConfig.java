package com.letfate.aidiviner.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.beans.factory.annotation.Autowired;

import com.letfate.aidiviner.config.Interceptor.CaptchaInterceptor;
import com.letfate.aidiviner.config.Interceptor.auth.AuthInterceptor;
import com.letfate.aidiviner.config.Interceptor.ToolInterceptor;
import com.letfate.aidiviner.config.Interceptor.PreInterceptor;

import java.util.Arrays;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Autowired
    private PreInterceptor pre;
    @Autowired
    private CaptchaInterceptor captcha;
    @Autowired
    private AuthInterceptor auth;
    @Autowired
    private ToolInterceptor tool;

    // 使用更高优先级的CorsFilter Bean来替代addCorsMappings
    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        // 允许所有来源，方便开发和测试。生产环境建议收紧。
        config.addAllowedOriginPattern("*");
        config.addAllowedHeader("*");
        config.addAllowedMethod("*"); // 允许所有方法，包括OPTIONS
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this.pre)
               .addPathPatterns("/**")
               .order(1);

        registry.addInterceptor(this.captcha)
               .addPathPatterns("/user/register_login")
               .order(2);

        registry.addInterceptor(this.auth)
               .addPathPatterns("/**")
               .excludePathPatterns(
                   "/gacha/check",
                   "/common/get_captcha",
                   "/common/get_captcha_mobile",
                   "/user/register_login",
                   "/user/admin/**",
                   "/user/login",
                   "/user/register",
                   "/user/captcha",
                   "/user/verify",
                   "/payment/alipay/notify",
                   "/payment/alipay/test",
                   "/error",
                   // 新增：API接口路径，跳过权限验证
                   "/api/**"
               )
               .order(3);

        registry.addInterceptor(this.tool)
               .addPathPatterns("/tool/**")
               .excludePathPatterns(
                   // 新增：API接口路径，跳过收费检查
                   "/api/**"
               )
               .order(4);
    }
}
package com.letfate.aidiviner.redis;

import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;

import com.letfate.aidiviner.entity.Special;

@Component
public class CaptchaRedis {
    @Autowired
    @Qualifier("captchaRedisBean")
    private RedisTemplate<String, String> template;

    public void set(String key, String code) {
        try {
            System.out.println("CaptchaRedis - 尝试存储: key=" + key + ", code=" + code);
            this.template.opsForValue().set(key, code, Special.RedisSurvivalTime.captcha, TimeUnit.MINUTES);
            System.out.println("CaptchaRedis - 存储成功");
            // 立即验证存储是否成功
            String verify = this.template.opsForValue().get(key);
            System.out.println("CaptchaRedis - 验证存储: 获取到的值=" + verify);
        } catch (Exception e) {
            System.out.println("CaptchaRedis - 存储失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public String get(String key) {
        try {
            System.out.println("CaptchaRedis - 尝试获取: key=" + key);
            String result = this.template.opsForValue().get(key);
            System.out.println("CaptchaRedis - 获取结果: " + result);
            return result;
        } catch (Exception e) {
            System.out.println("CaptchaRedis - 获取失败: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public boolean delete(String key) {
        return this.template.delete(key);
    }
}
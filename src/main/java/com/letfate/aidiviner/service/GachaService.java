package com.letfate.aidiviner.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import com.letfate.aidiviner.mapper.GachaConfigMapper;
import com.letfate.aidiviner.mapper.GachaRecordMapper;
import com.letfate.aidiviner.mapper.UserMapper;
import com.letfate.aidiviner.entity.database.GachaConfig;
import com.letfate.aidiviner.entity.database.GachaRecord;
import com.letfate.aidiviner.entity.database.User;
import com.letfate.aidiviner.util.response.GenerateResponse;
import com.letfate.aidiviner.util.response.ExceptionResponse;
import com.letfate.aidiviner.util.response.ExceptionResponseCode;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class GachaService {
    @Value("${spring.profiles.active:prod}")
    private String activeProfile;

    @Autowired
    private GachaConfigMapper gachaConfigMapper;
    
    @Autowired
    private GachaRecordMapper gachaRecordMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private UtilService utilService;

    /**
     * 检查当前是否可以抽奖
     * 在开发环境下始终返回true，生产环境下只在整点返回true
     */
    public boolean isGachaAvailable() {
        // 在开发环境下始终允许抽奖
        if ("dev".equals(activeProfile)) {
            return true;
        }
        
        // 生产环境下只在整点允许抽奖
        LocalTime now = LocalTime.now();
        return now.getMinute() == 0;
    }

    /**
     * 获取下次扭蛋时间
     */
    public GenerateResponse<Map<String, Object>> getNextGachaTime() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextHour = now.plusHours(1).withMinute(0).withSecond(0).withNano(0);
        
        // 在开发环境下，倒计时设为1分钟
        if ("dev".equals(activeProfile)) {
            nextHour = now.plusMinutes(1).withSecond(0).withNano(0);
        }
        
        // 计算距离下次扭蛋的时间（毫秒）
        long millisUntilNextGacha = java.time.Duration.between(now, nextHour).toMillis();
        
        // 检查用户在当前小时是否已经抽过奖
        int userId = utilService.getUserId();
        boolean hasDrawnThisHour = false;
        
        LocalDateTime hourStart = now.withMinute(0).withSecond(0).withNano(0);
        LocalDateTime hourEnd = "dev".equals(activeProfile) ? now.plusMinutes(1) : hourStart.plusHours(1);
        
        QueryWrapper<GachaRecord> recordQuery = new QueryWrapper<>();
        recordQuery.eq("user_id", userId)
                  .between("create_time", hourStart, hourEnd);
        
        hasDrawnThisHour = gachaRecordMapper.selectCount(recordQuery) > 0;
        
        Map<String, Object> result = new HashMap<>();
        result.put("nextTime", nextHour.toString());
        result.put("countdown", millisUntilNextGacha);
        result.put("hasDrawnThisHour", hasDrawnThisHour);
        
        return new GenerateResponse<>(result);
    }

    /**
     * 抽奖
     */
    public GenerateResponse<Map<String, Object>> drawGacha() {
        // 检查是否可以抽奖
        if (!isGachaAvailable()) {
            throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, 
                "dev".equals(activeProfile) ? "测试环境：请等待1分钟后再抽奖" : "只能在整点时进行扭蛋");
        }

        // 获取当前用户
        int userId = utilService.getUserId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new ExceptionResponse(ExceptionResponseCode.NOT_LOGIN, "用户不存在");
        }

        // 检查用户是否已经在这个时间段抽过奖
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime periodStart = now.withMinute(0).withSecond(0).withNano(0);
        LocalDateTime periodEnd = "dev".equals(activeProfile) ? now.plusMinutes(1) : periodStart.plusHours(1);
        
        QueryWrapper<GachaRecord> recordQuery = new QueryWrapper<>();
        recordQuery.eq("user_id", userId)
                  .between("create_time", periodStart, periodEnd);
        
        if (gachaRecordMapper.selectCount(recordQuery) > 0) {
            throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, 
                "dev".equals(activeProfile) ? "本分钟已经抽过奖了" : "本小时已经抽过奖了");
        }

        // 获取奖励配置
        List<GachaConfig> configs = gachaConfigMapper.selectList(null);
        if (configs.isEmpty()) {
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "奖励配置未设置");
        }

        // 随机抽取奖励
        Random random = new Random();
        double randomValue = random.nextDouble() * 100;
        double accumulator = 0;
        GachaConfig selectedConfig = configs.get(0); // 默认第一个

        for (GachaConfig config : configs) {
            accumulator += config.getProbability().doubleValue();
            if (randomValue <= accumulator) {
                selectedConfig = config;
                break;
            }
        }

        // 记录抽奖结果
        GachaRecord record = new GachaRecord();
        record.setUserId(userId);
        record.setRewardAmount(selectedConfig.getRewardAmount());
        gachaRecordMapper.insert(record);

        // 增加用户奖励余额
        user.setRewardBalance(user.getRewardBalance() + selectedConfig.getRewardAmount());
        userMapper.updateById(user);

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("rewardAmount", selectedConfig.getRewardAmount());
        result.put("newBalance", user.getRewardBalance());
        
        return new GenerateResponse<>(result);
    }
} 
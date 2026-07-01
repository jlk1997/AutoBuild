package com.letfate.aidiviner.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.letfate.aidiviner.dto.incense.IncenseRequest;
import com.letfate.aidiviner.dto.incense.IncenseResponse;
import com.letfate.aidiviner.entity.database.DivinationRating;
import com.letfate.aidiviner.entity.database.IncenseType;
import com.letfate.aidiviner.entity.database.Record;
import com.letfate.aidiviner.entity.database.User;
import com.letfate.aidiviner.entity.database.UserIncenseRecord;
import com.letfate.aidiviner.entity.PayType;
import com.letfate.aidiviner.entity.Pay;
import com.letfate.aidiviner.mapper.DivinationRatingMapper;
import com.letfate.aidiviner.mapper.IncenseTypeMapper;
import com.letfate.aidiviner.mapper.RecordMapper;
import com.letfate.aidiviner.mapper.UserIncenseRecordMapper;
import com.letfate.aidiviner.mapper.UserMapper;
import com.letfate.aidiviner.util.response.ExceptionResponse;
import com.letfate.aidiviner.util.response.ExceptionResponseCode;
import com.letfate.aidiviner.util.response.GenerateResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class IncenseService {
    
    @Autowired
    private IncenseTypeMapper incenseTypeMapper;
    
    @Autowired
    private UserIncenseRecordMapper userIncenseRecordMapper;
    
    @Autowired
    private DivinationRatingMapper divinationRatingMapper;
    
    @Autowired
    private RecordMapper recordMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private UtilService util;

    /**
     * 获取所有上香类型
     */
    public GenerateResponse<List<IncenseType>> getAllIncenseTypes() {
        try {
            List<IncenseType> incenseTypes = incenseTypeMapper.selectList(null);
            return new GenerateResponse<>(incenseTypes);
        } catch (Exception e) {
            System.err.println("获取上香类型异常: " + e.getMessage());
            e.printStackTrace();
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "获取上香类型失败");
        }
    }

    /**
     * 用户上香
     */
    public GenerateResponse<IncenseResponse> lightIncense(IncenseRequest request) {
        int userId = 0;
        Pay payment = null;
        
        try {
            // 获取用户信息
            userId = this.util.getUserId();
            User user = userMapper.selectById(userId);
            
            // 验证上香类型
            IncenseType incenseType = incenseTypeMapper.selectById(request.getIncenseTypeId());
            if (incenseType == null) {
                throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, "上香类型不存在");
            }
            
            // 检查用户余额并扣费
            payment = this.util.pay(PayType.BALANCE, incenseType.getPrice());
            if (!payment.isState()) {
                throw new ExceptionResponse(ExceptionResponseCode.USER_ERROR, "余额不足");
            }
            
            // 创建上香记录
            UserIncenseRecord record = new UserIncenseRecord();
            record.setUserPhone(user.getPhoneNumber());
            record.setIncenseTypeId(request.getIncenseTypeId());
            record.setWishContent(request.getWishContent());
            record.setRelatedDivinationId(request.getRelatedDivinationId());
            record.setCost(incenseType.getPrice());
            record.setStatus("active");
            record.setBlessingStartTime(LocalDateTime.now());
            record.setBlessingEndTime(LocalDateTime.now().plusMinutes(incenseType.getDuration()));
            
            userIncenseRecordMapper.insert(record);
            
            // 构建响应
            IncenseResponse response = new IncenseResponse();
            response.setRecordId(record.getId());
            response.setIncenseName(incenseType.getName());
            response.setBlessingMessage(generateBlessingMessage(incenseType, request.getWishContent()));
            response.setDuration(incenseType.getDuration());
            response.setColor(incenseType.getColor());
            response.setParticleEffect(incenseType.getParticleEffect());
            response.setModelPath(incenseType.getModelPath());
            response.setBlessingStartTime(record.getBlessingStartTime());
            response.setBlessingEndTime(record.getBlessingEndTime());
            response.setStatus("active");
            
            return new GenerateResponse<>(response);
            
        } catch (ExceptionResponse e) {
            throw e;
        } catch (Exception e) {
            // 发生异常时退款 - 上香功能的自定义退款逻辑
            try {
                if (payment != null && payment.isState()) {
                    User user = userMapper.selectById(userId);
                    user.setRewardBalance(user.getRewardBalance() + payment.getReward());
                    user.setRechargeBalance(user.getRechargeBalance() + payment.getRecharge());
                    userMapper.updateById(user);
                }
            } catch (Exception refundException) {
                System.err.println("上香退款异常: " + refundException.getMessage());
            }
            
            System.err.println("上香异常: " + e.getMessage());
            e.printStackTrace();
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "上香失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户当前有效的上香记录
     */
    public GenerateResponse<List<UserIncenseRecord>> getUserActiveIncense() {
        try {
            int userId = this.util.getUserId();
            User user = userMapper.selectById(userId);
            
            QueryWrapper<UserIncenseRecord> wrapper = new QueryWrapper<>();
            wrapper.eq("user_phone", user.getPhoneNumber())
                   .eq("status", "active")
                   .gt("blessing_end_time", LocalDateTime.now())
                   .orderByDesc("created_at");
            
            List<UserIncenseRecord> records = userIncenseRecordMapper.selectList(wrapper);
            
            return new GenerateResponse<>(records);
        } catch (Exception e) {
            System.err.println("获取用户上香记录异常: " + e.getMessage());
            e.printStackTrace();
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "获取上香记录失败");
        }
    }

    /**
     * 分析算命结果并给出上香建议
     */
    public GenerateResponse<DivinationRating> analyzeDivinationResult(Integer recordId, String content) {
        try {
            // 使用AI分析算命结果的好坏程度
            String analysisPrompt = buildAnalysisPrompt(content);
            // 这里可以调用AI接口分析，暂时用简单逻辑
            
            DivinationRating rating = new DivinationRating();
            rating.setRecordId(recordId);
            
            // 简单的关键词分析（实际应该用AI）
            int score = analyzeContentScore(content);
            rating.setRatingScore(score);
            
            if (score <= 4) {
                rating.setNegativeAspects(extractNegativeAspects(content));
                rating.setSuggestedIncenseTypes(suggestIncenseTypesBasedOnContent(content));
            }
            
            divinationRatingMapper.insert(rating);
            
            return new GenerateResponse<>(rating);
        } catch (Exception e) {
            System.err.println("分析算命结果异常: " + e.getMessage());
            e.printStackTrace();
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "分析失败");
        }
    }

    private String generateBlessingMessage(IncenseType incenseType, String wishContent) {
        return String.format("您已点燃%s，祈求%s。\n\n%s\n\n愿您的心愿能够实现，%s将保佑您%s。\n\n此次祈福将持续%d分钟，请保持心诚则灵。",
                incenseType.getName(),
                wishContent != null ? wishContent : incenseType.getDescription(),
                incenseType.getEffectDescription(),
                incenseType.getName(),
                incenseType.getBlessingType().equals("safety") ? "平安顺遂" :
                incenseType.getBlessingType().equals("wealth") ? "财源广进" :
                incenseType.getBlessingType().equals("love") ? "姻缘美满" :
                incenseType.getBlessingType().equals("study") ? "学业进步" :
                incenseType.getBlessingType().equals("health") ? "身体健康" : "逢凶化吉",
                incenseType.getDuration());
    }

    private String buildAnalysisPrompt(String content) {
        return "请分析以下算命结果的好坏程度，给出1-10的评分（1最差，10最好），并提取负面因素：\n\n" + content;
    }

    private int analyzeContentScore(String content) {
        // 简单的关键词分析
        String lowerContent = content.toLowerCase();
        int negativeCount = 0;
        int positiveCount = 0;
        
        String[] negativeWords = {"凶", "险", "危", "难", "破", "败", "病", "死", "穷", "孤", "刑", "冲", "害", "不利", "阻碍", "困难"};
        String[] positiveWords = {"吉", "利", "好", "顺", "成", "富", "贵", "康", "福", "喜", "财", "禄", "寿", "有利", "顺利", "成功"};
        
        for (String word : negativeWords) {
            if (lowerContent.contains(word)) {
                negativeCount++;
            }
        }
        
        for (String word : positiveWords) {
            if (lowerContent.contains(word)) {
                positiveCount++;
            }
        }
        
        // 基于正负面词汇计算评分
        if (negativeCount > positiveCount) {
            return Math.max(1, 5 - negativeCount);
        } else if (positiveCount > negativeCount) {
            return Math.min(10, 6 + positiveCount);
        } else {
            return 5; // 中性
        }
    }

    private String extractNegativeAspects(String content) {
        // 简单提取负面方面，实际应该用AI
        return "根据分析，当前运势可能存在一些挑战和阻碍，建议通过上香祈福来化解。";
    }

    private String suggestIncenseTypesBasedOnContent(String content) {
        // 根据内容推荐香型
        String lowerContent = content.toLowerCase();
        
        if (lowerContent.contains("财") || lowerContent.contains("钱") || lowerContent.contains("工作")) {
            return "财运香";
        } else if (lowerContent.contains("感情") || lowerContent.contains("爱情") || lowerContent.contains("婚姻")) {
            return "姻缘香";
        } else if (lowerContent.contains("健康") || lowerContent.contains("身体") || lowerContent.contains("病")) {
            return "健康香";
        } else if (lowerContent.contains("学") || lowerContent.contains("考试") || lowerContent.contains("学业")) {
            return "学业香";
        } else if (lowerContent.contains("凶") || lowerContent.contains("危") || lowerContent.contains("灾")) {
            return "化解香";
        } else {
            return "平安香";
        }
    }
} 
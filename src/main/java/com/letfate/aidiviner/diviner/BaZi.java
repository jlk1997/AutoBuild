package com.letfate.aidiviner.diviner;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import com.letfate.aidiviner.diviner.ai.AIModel;
import com.letfate.aidiviner.diviner.ai.AIRequestUtil;
import com.letfate.aidiviner.diviner.bazi.BaZiSetting;
import com.letfate.aidiviner.diviner.bazi.BaZiTool;
import com.letfate.aidiviner.dto.tool.bazi.BaZiArrangeParameter;
import com.letfate.aidiviner.dto.tool.bazi.BaZiSolveParameter;

/**
 * @author Coaixy
 * @createTime 2025-01-23
 * @packageName fun.diviner.diviner
 **/


public class BaZi {
    public static String getAIResponse(BaZiSolveParameter obj) {
        String prompt = buildBaZiPrompt(obj);
        return AIRequestUtil.getAIResponse(prompt, AIModel.GLM_FLASH).getContent();
    }

    private static String buildBaZiPrompt(BaZiSolveParameter obj) {
        StringBuilder prompt = new StringBuilder();
        
        // 基础身份设定
        prompt.append("你是一位精通子平八字命理学的大师，拥有数十年的实战经验。请严格按照八字命理理论进行分析：\n\n");
        
        // 核心信息提取
        prompt.append("【命主信息】\n");
        prompt.append("八字：").append(obj.getBazi()).append("\n");
        prompt.append("性别：").append(obj.getGender()).append("\n");
        
        if (!obj.getDayun().isEmpty() && !obj.getLiunian().isEmpty()) {
            prompt.append("当前大运：").append(obj.getDayun()).append("\n");
            prompt.append("当前流年：").append(obj.getLiunian()).append("\n\n");
            
            prompt.append("【分析要求】\n");
            prompt.append("1. 首先分析八字的基本格局：\n");
            prompt.append("   - 日干强弱（身强/身弱）\n");
            prompt.append("   - 用神、忌神确定\n");
            prompt.append("   - 格局判断（正格/特殊格局）\n\n");
            
            prompt.append("2. 大运流年分析：\n");
            prompt.append("   - 当前大运").append(obj.getDayun()).append("对命局的影响\n");
            prompt.append("   - 流年").append(obj.getLiunian()).append("与大运的关系\n");
            prompt.append("   - 分析本年在财运、事业、感情、健康方面的具体运势\n\n");
            
            prompt.append("3. 实用建议：\n");
            prompt.append("   - 根据五行喜忌给出具体的开运建议\n");
            prompt.append("   - 需要注意的月份和事项\n");
            prompt.append("   - 适合的行业、方位、颜色等\n\n");
            
        } else {
            prompt.append("\n【分析要求】\n");
            prompt.append("1. 八字基本分析：\n");
            prompt.append("   - 分析日干在四柱中的强弱状态\n");
            prompt.append("   - 确定用神、忌神、喜神、仇神、闲神\n");
            prompt.append("   - 判断命局格局层次（富贵、中等、贫贱）\n\n");
            
            prompt.append("2. 人生总论：\n");
            prompt.append("   - 性格特征分析（基于日干和整体格局）\n");
            prompt.append("   - 天赋才能和适合发展的领域\n");
            prompt.append("   - 一生财运、事业、婚姻、健康总体趋势\n\n");
            
            prompt.append("3. 大运概览：\n");
            prompt.append("   - 分析一生各个大运的吉凶\n");
            prompt.append("   - 指出最佳发展阶段和需要注意的时期\n");
            prompt.append("   - 重要流年提醒\n\n");
            
            prompt.append("4. 开运指导：\n");
            prompt.append("   - 根据五行喜忌提供开运方法\n");
            prompt.append("   - 适合的职业方向、居住方位\n");
            prompt.append("   - 幸运颜色、数字、饰品建议\n\n");
            
            prompt.append("最后，请根据命局特点作一首七言律诗作为总结。\n\n");
        }
        
        prompt.append("【注意事项】\n");
        prompt.append("- 分析必须基于传统八字命理理论，不可胡编乱造\n");
        prompt.append("- 语言要专业但易懂，避免过于艰涩的术语\n");
        prompt.append("- 给出的建议要具体可行，不要泛泛而谈\n");
        prompt.append("- 保持客观理性，既不过分悲观也不过分乐观\n");
        prompt.append("- 字数控制在800-1200字之间\n");
        
        return prompt.toString();
    }

    public static BaZiTool getBaZiObj(BaZiArrangeParameter parameter) {
        BaZiSetting baZiSetting = new BaZiSetting();

        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Shanghai"));
        calendar.set(parameter.getYear(), parameter.getMonth() - 1, parameter.getDay(),
                parameter.getHour(), parameter.getMinute());
        Date date = calendar.getTime();

        baZiSetting.setName(null);
        baZiSetting.setDateType(0);
        baZiSetting.setDate(date);
        baZiSetting.setSex("男".equals(parameter.getGender()) ? 1 : 0);

        BaZiTool baZiTool = new BaZiTool(baZiSetting);
        baZiTool.setLunar(null);
        baZiTool.setSolar(null);
        return baZiTool;
    }
}
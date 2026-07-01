package com.letfate.aidiviner.service.tool;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.letfate.aidiviner.entity.database.ToolConstellation;
import com.letfate.aidiviner.mapper.ToolConstellationMapper;
import com.letfate.aidiviner.dto.tool.constellation.ConstellationParameter;
import com.letfate.aidiviner.dto.tool.constellation.ConstellationResponse;
import com.letfate.aidiviner.service.UtilService;
import com.letfate.aidiviner.util.response.ExceptionResponse;
import com.letfate.aidiviner.util.response.ExceptionResponseCode;
import com.letfate.aidiviner.util.response.GenerateResponse;
import com.letfate.aidiviner.diviner.ai.AIRequestUtil;
import com.letfate.aidiviner.diviner.ai.AIModel;



@Service
public class ConstellationService {
    
    @Autowired
    private ToolConstellationMapper constellationMapper;
    
    @Autowired
    private UtilService util;
    
    public GenerateResponse<ConstellationResponse> getConstellation(ConstellationParameter parameter) {
        try {
            // 验证星座名称
            LambdaQueryWrapper<ToolConstellation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ToolConstellation::getNameCn, parameter.getConstellation())
                   .or()
                   .eq(ToolConstellation::getName, parameter.getConstellation());
            
            ToolConstellation constellation = constellationMapper.selectOne(wrapper);
            if (constellation == null) {
                throw new ExceptionResponse(ExceptionResponseCode.PARAMETER_ERROR, "星座名称不正确");
            }
            
            // 生成AI分析
            String prompt = buildPrompt(constellation, parameter);
            String analysis = AIRequestUtil.getAIResponse(prompt, AIModel.GLM_FLASH).getContent();
            
            // 生成运势预测
            String dailyHoroscope = generateDailyHoroscope(constellation);
            String weeklyHoroscope = generateWeeklyHoroscope(constellation);  
            String monthlyHoroscope = generateMonthlyHoroscope(constellation);
            
            ConstellationResponse response = new ConstellationResponse(
                constellation, analysis, dailyHoroscope, weeklyHoroscope, monthlyHoroscope
            );
            
            // 防止返回空，以后可以去掉
            if (analysis == null || analysis.isEmpty()) {
                throw new Exception("AI分析结果为空");
            }
            
            // 保存记录
            util.record(parameter.getQuestion(), analysis);
            
            return new GenerateResponse<>(response);
        } catch (ExceptionResponse e) {
            // 如果是业务异常，直接抛出
            throw e;
        } catch (Exception e) {
            // 记录异常信息
            System.err.println("星座占卜异常: " + e.getMessage());
            e.printStackTrace();
            util.refund();
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "星座占卜出错: " + e.getMessage());
        }
    }

    
    private String buildPrompt(ToolConstellation constellation, ConstellationParameter parameter) {
        StringBuilder prompt = new StringBuilder();
        
        // 身份设定
        prompt.append("你是一位精通西方占星学的专业星座分析师，具有深厚的天体运动和星座特质研究背景。请基于准确的占星学理论为用户提供专业分析：\n\n");
        
        // 用户基本信息
        prompt.append("【用户档案】\n");
        prompt.append("星座：").append(constellation.getNameCn()).append("座（").append(constellation.getName()).append("）\n");
        prompt.append("出生日期：").append(parameter.getBirthYear()).append("年").append(parameter.getBirthMonth()).append("月").append(parameter.getBirthDay()).append("日\n");
        prompt.append("日期范围：").append(constellation.getDateRange()).append("\n");
        prompt.append("咨询问题：").append(parameter.getQuestion()).append("\n\n");
        
        // 星座核心特质
        prompt.append("【星座核心特质】\n");
        prompt.append("象征符号：").append(constellation.getSymbol()).append("\n");
        prompt.append("主导元素：").append(constellation.getElement()).append("\n");
        prompt.append("守护星体：").append(constellation.getRulingPlanet()).append("\n");
        prompt.append("性格特征：").append(constellation.getCharacteristics()).append("\n");
        prompt.append("天赋优势：").append(constellation.getStrengths()).append("\n");
        prompt.append("需要改善：").append(constellation.getWeaknesses()).append("\n");
        prompt.append("爱情兼容：").append(constellation.getLoveCompatibility()).append("\n");
        prompt.append("事业方向：").append(constellation.getCareerGuidance()).append("\n");
        prompt.append("幸运数字：").append(constellation.getLuckyNumbers()).append("\n");
        prompt.append("幸运颜色：").append(constellation.getLuckyColors()).append("\n\n");
        
        // 分析要求
        prompt.append("【专业分析要求】\n");
        prompt.append("1. 问题针对性解答：\n");
        prompt.append("   - 深入分析用户提出的具体问题\n");
        prompt.append("   - 结合该星座的核心特质给出专业建议\n");
        prompt.append("   - 提供可操作的解决方案\n\n");
        
        prompt.append("2. 星座特质分析：\n");
        prompt.append("   - 详细解读该星座的性格模式\n");
        prompt.append("   - 分析优势如何发挥，劣势如何改善\n");
        prompt.append("   - 指出个人成长的关键方向\n\n");
        
        prompt.append("3. 运势趋势分析：\n");
        prompt.append("   - 爱情运势：结合星座特质分析情感模式\n");
        prompt.append("   - 事业运势：基于星座天赋提供职业建议\n");
        prompt.append("   - 财运分析：从星座角度解读财富观念\n");
        prompt.append("   - 健康提醒：结合元素特性给出健康建议\n\n");
        
        prompt.append("4. 实用指导建议：\n");
        prompt.append("   - 利用幸运元素的具体方法\n");
        prompt.append("   - 人际关系改善建议\n");
        prompt.append("   - 近期需要注意的时间节点\n");
        prompt.append("   - 开运行动指南\n\n");
        
        prompt.append("【回答标准】\n");
        prompt.append("- 严格基于该星座的真实特征进行分析\n");
        prompt.append("- 语言温和专业，富有同理心和指导性\n");
        prompt.append("- 给出的建议要具体可行，避免空泛描述\n");
        prompt.append("- 保持客观理性，既不过分乐观也不悲观\n");
        prompt.append("- 字数控制在800-1000字，结构清晰\n");
        
        return prompt.toString();
    }
    
    private String generateDailyHoroscope(ToolConstellation constellation) {
        String prompt = String.format(
            "请为%s座提供今日运势预测，包括整体运势、爱情运势、事业运势和健康运势，" +
            "结合星座特征%s，给出简洁明了的建议，字数控制在200字以内。",
            constellation.getNameCn(),
            constellation.getCharacteristics()
        );
        return AIRequestUtil.getAIResponse(prompt, AIModel.GLM_FLASH).getContent();
    }
    
    private String generateWeeklyHoroscope(ToolConstellation constellation) {
        String prompt = String.format(
            "请为%s座提供本周运势预测，分析一周内的重要趋势和需要注意的事项，" +
            "结合守护星%s的影响，字数控制在300字以内。",
            constellation.getNameCn(),
            constellation.getRulingPlanet()
        );
        return AIRequestUtil.getAIResponse(prompt, AIModel.GLM_FLASH).getContent();
    }
    
    private String generateMonthlyHoroscope(ToolConstellation constellation) {
        String prompt = String.format(
            "请为%s座提供本月运势预测，从整体发展、重要机遇、需要注意的挑战等方面分析，" +
            "结合%s元素的特性，给出月度规划建议，字数控制在400字以内。",
            constellation.getNameCn(),
            constellation.getElement()
        );
        return AIRequestUtil.getAIResponse(prompt, AIModel.GLM_FLASH).getContent();
    }
} 
package com.letfate.aidiviner.diviner;

import com.letfate.aidiviner.diviner.ai.AIModel;
import com.letfate.aidiviner.diviner.ai.AIRequestUtil;
import com.letfate.aidiviner.diviner.type.MeiHuaArrangeResponse;

/**
 * @author Coaixy
 * @createTime 2025-01-25
 * @packageName fun.diviner.diviner
 **/

public class MeiHua {
    public static String getAIResponse(MeiHuaArrangeResponse arrangeResponse, String question) {
        String prompt = buildMeiHuaPrompt(arrangeResponse, question);
        return AIRequestUtil.getAIResponse(prompt, AIModel.GLM_FLASH).getContent();
    }

    private static String buildMeiHuaPrompt(MeiHuaArrangeResponse arrangeResponse, String question) {
        StringBuilder prompt = new StringBuilder();
        
        // 身份设定
        prompt.append("你是一位精通梅花易数的易学大师，擅长用象数理论解卦。请严格按照梅花易数的断卦法则进行分析：\n\n");
        
        // 排盘信息
        prompt.append("【卦象信息】\n");
        prompt.append("起卦时间：").append(arrangeResponse.getBazi()).append("\n");
        prompt.append("本卦：").append(arrangeResponse.getBen().getName()).append("（").append(arrangeResponse.getBen().getGuaci()).append("）\n");
        prompt.append("变卦：").append(arrangeResponse.getBian().getName()).append("（").append(arrangeResponse.getBian().getGuaci()).append("）\n");
        
        // 添加更多卦象信息
        if (arrangeResponse.getHu() != null) {
            prompt.append("互卦：").append(arrangeResponse.getHu().getName()).append("（").append(arrangeResponse.getHu().getGuaci()).append("）\n");
        }
        
        prompt.append("动爻：第").append(arrangeResponse.getDong()).append("爻\n");
        prompt.append("问事：").append(question).append("\n\n");
        
        // 断卦要求
        prompt.append("【断卦要求】\n");
        prompt.append("1. 体用分析：\n");
        prompt.append("   - 明确体卦（代表求测者）和用卦（代表所测之事）\n");
        prompt.append("   - 分析体用之间的生克关系\n");
        prompt.append("   - 判断体卦强弱，决定吉凶\n\n");
        
        prompt.append("2. 五行生克：\n");
        prompt.append("   - 分析本卦、变卦的五行属性\n");
        prompt.append("   - 重点关注用卦生克体卦的关系\n");
        prompt.append("   - 用生体为吉，用克体为凶，体生用耗损，体克用有制\n\n");
        
        prompt.append("3. 卦象分析：\n");
        prompt.append("   - 解读本卦的卦意和象征\n");
        prompt.append("   - 分析变卦的趋势和变化\n");
        prompt.append("   - 结合互卦看中间过程\n\n");
        
        prompt.append("4. 时间要素：\n");
        prompt.append("   - 结合起卦时间的时空因素\n");
        prompt.append("   - 考虑应期的推算\n");
        prompt.append("   - 给出具体的时间建议\n\n");
        
        prompt.append("5. 针对性解答：\n");
        prompt.append("   - 根据具体问题给出明确答案\n");
        prompt.append("   - 如问财运，重点分析财爻；问感情，重点分析相关卦象\n");
        prompt.append("   - 给出实用的行动建议\n\n");
        
        prompt.append("【注意事项】\n");
        prompt.append("- 严格按照梅花易数的体用理论进行分析\n");
        prompt.append("- 语言简洁明了，避免模糊表述\n");
        prompt.append("- 结合现代实际情况给出可行建议\n");
        prompt.append("- 保持客观理性，不夸大其词\n");
        prompt.append("- 字数控制在600-800字以内\n");
        
        return prompt.toString();
    }
}
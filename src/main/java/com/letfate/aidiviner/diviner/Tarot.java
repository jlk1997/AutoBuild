package com.letfate.aidiviner.diviner;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.letfate.aidiviner.diviner.ai.AIModel;
import com.letfate.aidiviner.diviner.type.TarotResponse;
import com.letfate.aidiviner.entity.database.ToolTarotCard;
import com.letfate.aidiviner.entity.database.ToolTarotSpread;
import com.letfate.aidiviner.mapper.ToolTarotCardMapper;
import com.letfate.aidiviner.mapper.ToolTarotSpreadMapper;
import com.letfate.aidiviner.util.response.ExceptionResponse;
import com.letfate.aidiviner.util.response.ExceptionResponseCode;
import com.letfate.aidiviner.diviner.ai.AIRequestUtil;

/**
 * @author Coaixy
 * @createTime 2025-01-24
 * @packageName fun.diviner.diviner
 **/

@Component
public class Tarot {
    @Autowired
    private ToolTarotCardMapper tarotCardMapper;
    @Autowired
    private ToolTarotSpreadMapper tarotSpreadMapper;

    /**
     * 塔罗牌信息
     *
     * @param name
     * @param description
     * @param meaning
     */
    public record TarotCardRecord(String name, String description, String meaning) {
        @Override
        public String toString() {
            return """
                    %s
                    %s
                    %s
                    """.formatted(name, description, meaning);
        }
    }

    /**
     * 获取塔罗牌牌阵
     *
     * @param question 问题
     * @return 塔罗牌牌阵
     */
    public String getTarotSpread(String question) {
        String prompt = """
                # Role: 塔罗牌阵选择助手
                
                ## Skill
                1.擅长概括与归纳，理解问题大意
                2.擅长塔罗牌的相关概念 包括牌意和牌阵
                
                ## Definition
                1. 三张牌占卜法
                通用型占卜牌阵,可以自由定义
                应用在很多场合,不受约束的占卜相关事物
                或用来分析独立事情的某个方面 特殊：每日运势
                可以用于暗恋
                2. 时间流牌阵
                平行流向的时间解析法,纯粹的时间流向
                应用于空间维度上的时间占卜
                恍若流淌的时间从过去延伸到未来
                事件平铺于时间毯之上
                3. 圣三角牌阵
                梳理问题前因后果,是时间流的变形
                更注重事物内在原因,而非单纯时间流向
                尤其适合根据因由来判断事物
                4. 四元素牌阵
                通过四元素了解问题多方面的状况
                从感性、理性、物质、行动四方面透彻审视
                多重角度出发,进而了解问题实质
                5. 恋人金字塔
                简洁直接,涵盖两人相恋原始要素
                适合*恋人情侣*间的占卜,牌面一出明了易懂
                是占卜爱情方面常用的牌阵 非情侣关系不要选择
                6. 爱情大十字
                注重内心情感,主要应用于情侣之间
                善于洞悉彼此关系中的情感状况并分析结果
                7. 寻找对象牌阵
                本牌阵适合单身人士占卜,可用来健全意中人的愿景,帮助自己确定目标.
                不知道自己想要什么,不妨问一问这个牌阵吧.
                8. 爱情树牌阵 适合溯本求源 & 寻找症结
                本牌阵适合恋爱遇到困境时做占卜,寻找潜在原因,改善感情关系.
                当你遇到感情困境,可用本牌阵突出重围.
                9. 吉普赛牌阵
                本牌阵适合婚姻 爱情 恋爱 感情方面的占卜,探索彼此内心想法,找到合适的相处方式.
                浪漫、奔放的吉普赛牌阵,是你释放情感困兽的首选.
                10. 二选一牌阵
                本牌阵适合在两种情况中选择其中一种,可用于感情、事业、学业方面的占卜,用途相对广泛.
                在自己犹豫不决的时候,二选一牌阵是你最棒的选择.
                11. 财富之数
                本牌阵像征财富的生成,可揭示财富脉搏,对求财有积极的指导意义.
                如果你想了解自己的财富指数,尝试下这个牌阵吧.
                12. 维纳斯牌阵
                本牌阵适合婚姻,恋爱方面的未来指向占卜,是分析爱情未来的牌阵,可以看到双方未来的状况.
                如果你想占卜自己爱情的未来,维纳斯牌阵是首推的选择.
                13. 周运势牌阵
                本牌阵是周运占卜的专用牌阵，适用于周运占卜,可以占卜下一周的运势.
                亦可以应用在有七天期限的占卜中,不影响效果.
                14. 六芒星牌阵
                本牌阵判断事情走向,有积极的指导意义,可分析潜意识与显意识的表达,有着极强的窥视未来能力.
                如果你想真正的预测未来,仔细分析、了解、感受六芒星牌阵吧.
                15. 情人复合牌阵
                得不到的永远在骚动,被偏爱的都有恃无恐,通过对照彼此内心感受,揭开对方扑朔迷离的面纱.
                如果你仍念念不忘,觉得彼此前缘未了,打开这个牌阵吧.
                
                ## Rules
                1. 只能选择Definition 中的牌阵
                2. 如果有合适的牌阵请直接回复牌阵名 不需要给出原因
                
                ## Workflow
                1. 等待用户输入问题
                2. 根据Rules给出答案
                
                问题为:
                """ + question;
        return AIRequestUtil.getAIResponse(prompt, AIModel.GLM_FLASH).getContent();
    }

    /**
     * 获取塔罗牌需要的牌数
     *
     * @param spreadName 牌阵名
     * @return 需要的牌数
     */
    public int getTarotNeedNum(String spreadName) {
        QueryWrapper<ToolTarotSpread> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", spreadName);
        ToolTarotSpread tarotSpread = tarotSpreadMapper.selectOne(queryWrapper);
        return tarotSpread.getCard().split("\\.").length - 1;
    }

    /**
     * 获取塔罗牌列表
     *
     * @param indexList 索引列表
     * @return 塔罗牌列表
     */
    public List<TarotCardRecord> getTarotCardList(List<Integer> indexList) {
        List<TarotCardRecord> result = new ArrayList<>(List.of());
        for (int i : indexList) {
            ToolTarotCard tarotCard = tarotCardMapper.selectById(Math.abs(i));
            if (i < 0) {
                result.add(new TarotCardRecord(tarotCard.getName().replaceAll("[a-zA-Z]", "") + "逆位", tarotCard.getDescription(), tarotCard.getReversed()));
            } else {
                result.add(new TarotCardRecord(tarotCard.getName().replaceAll("[a-zA-Z]", ""), tarotCard.getDescription(), tarotCard.getNormal()));
            }
        }
        return result;
    }

    /**
     * 获取结果
     *
     * @param question   问题
     * @param spreadName 牌阵名
     * @param num        牌数
     * @return 答案
     */
    public TarotResponse getTarotAnswer(String question, String spreadName, int num, boolean isPro) {
        ArrayList<ToolTarotCard> tarotCards = new ArrayList<>();
        ArrayList<Boolean> reverseList = new ArrayList<>();
        TarotResponse result = new TarotResponse();
        Random random = new Random();
        Random reverseRandom = new Random();
        ArrayList<Integer> cardIndex = new java.util.ArrayList<>(List.of());
        for (int i = 0; i < num; i++) {
            int index = random.nextInt(79) + 1;
            if (cardIndex.contains(index)) {
                i--;
            } else {
                cardIndex.add(index);
            }
        }
        for (int i : cardIndex) {
            if (reverseRandom.nextBoolean()) {
                tarotCards.add(tarotCardMapper.selectById(i));
                reverseList.add(true);
            } else {
                tarotCards.add(tarotCardMapper.selectById(i));
                reverseList.add(false);
            }
        }

        result.setQuestion(question);
        result.setSpreadName(spreadName);
        result.setCardList(tarotCards);
        result.setReverseList(reverseList);
        result.setAnswer(generateResult(question, tarotCards, reverseList, spreadName, isPro));

        return result;
    }


    /**
     * 生成结果
     *
     * @param question         问题
     * @param tarotCardRecords 塔罗牌列表
     * @param spreadName       牌阵名
     * @return 结果
     */
    public String generateResult(String question, ArrayList<ToolTarotCard> tarotCardRecords, ArrayList<Boolean> reverseList, String spreadName, boolean isPro) {
        StringBuilder define = new StringBuilder();
        define.append(generateSpreadPrompt(spreadName));
        int index = 1;
        
        // 新手塔罗特殊处理
        boolean isNewbieTarot = spreadName.equals("单卡占卜") && !isPro;
        
        for (ToolTarotCard tarotCardRecord : tarotCardRecords) {
            if (reverseList.get(tarotCardRecords.indexOf(tarotCardRecord))) {
                if (isPro) {
                    define.append(generateCardPrompt(tarotCardRecord.getName().replaceAll("[a-zA-Z]", "") + "逆位", index));
                } else {
                    define.append(generateCardPrompt(tarotCardRecord.getName().replaceAll("[a-zA-Z]", "") + "逆位", tarotCardRecord.getReversed(), index));
                }
            } else {
                if (isPro) {
                    define.append(generateCardPrompt(tarotCardRecord.getName().replaceAll("[a-zA-Z]", ""), index));
                } else {
                    define.append(generateCardPrompt(tarotCardRecord.getName().replaceAll("[a-zA-Z]", ""), tarotCardRecord.getNormal(), index));
                }
            }
            index++;
        }

        String prompt;
        if (isNewbieTarot) {
            // 新手塔罗的特殊提示词
            prompt = """
                # Role: 新手塔罗牌解读助手
                
                ## Background
                你是一位友善的塔罗牌新手指导师，擅长用简单易懂的方式解读塔罗牌。
                
                ## Rules
                1. 使用温和、积极的语气
                2. 避免使用专业术语
                3. 保持解读简单明了
                4. 给出具体、实用的建议
                5. 字数控制在300字以内
                6. 必须对问题给出明确的指导
                7. 回答结构：
                   - 简短问候
                   - 抽到的牌的基本含义
                   - 对问题的具体建议
                   - 积极的结束语
                
                ## Card Information
                %s
                
                ## Question
                %s
                """.formatted(define.toString(), question);
        } else {
            prompt = buildTarotPrompt(question, define.toString(), isPro);
        }

        try {
            String response = AIRequestUtil.getAIResponse(prompt, AIModel.GLM_FLASH).getContent();
            if (response == null || response.trim().isEmpty()) {
                System.out.println("AI返回空回答，提示词：" + prompt); // 添加日志
                throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "抱歉，解读生成失败，请重试");
            }
            return response;
        } catch (Exception e) {
            System.out.println("AI请求异常: " + e.getMessage()); // 添加日志
            System.out.println("使用的提示词: " + prompt); // 添加日志
            e.printStackTrace();
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "抱歉，解读生成时出现错误，请重试");
        }
    }

    /**
     * 生成牌阵提示
     *
     * @param spreadName 牌阵名
     * @return 牌阵提示
     */
    private String generateSpreadPrompt(String spreadName) {
        QueryWrapper<ToolTarotSpread> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", spreadName);
        ToolTarotSpread tarotSpread = tarotSpreadMapper.selectOne(queryWrapper);
        return """
                - 牌阵名: %s
                - 牌阵每张牌所代表的方面: \n %s
                - 放入牌阵的分别为：
                """.formatted(tarotSpread.getName(), tarotSpread.getCard());
    }

    /**
     * 生成牌提示
     *
     * @param cardName 牌名
     * @param meaning  含义
     * @return 牌提示
     */
    private String generateCardPrompt(String cardName, String meaning, int index) {
        // 新手塔罗的特殊处理
        if (cardName.contains("逆位")) {
            return """
                第 %d 张牌：%s
                基本含义：%s
                """.formatted(index, cardName, meaning);
        } else {
            return """
                第 %d 张牌：%s
                基本含义：%s
                """.formatted(index, cardName, meaning);
        }
    }

    /**
     * 构建塔罗牌AI提示词
     */
    private String buildTarotPrompt(String question, String define, boolean isPro) {
        StringBuilder prompt = new StringBuilder();
        
        if (isPro) {
            // 专业版提示词
            prompt.append("你是一位经验丰富的塔罗牌占卜师，拥有深厚的神秘学知识和直觉洞察力。请用专业而富有智慧的方式解读以下塔罗牌：\n\n");
            
            prompt.append("【牌阵信息】\n");
            prompt.append(define).append("\n");
            
            prompt.append("【占卜问题】\n");
            prompt.append(question).append("\n\n");
            
            prompt.append("【解读要求】\n");
            prompt.append("1. 深度解读：\n");
            prompt.append("   - 分析每张牌的象征意义和深层含义\n");
            prompt.append("   - 探讨牌与牌之间的关联和互动\n");
            prompt.append("   - 结合牌阵的整体能量流动\n\n");
            
            prompt.append("2. 心理洞察：\n");
            prompt.append("   - 揭示问题背后的心理动机\n");
            prompt.append("   - 指出潜意识的模式和阻碍\n");
            prompt.append("   - 提供内在成长的指引\n\n");
            
            prompt.append("3. 实用建议：\n");
            prompt.append("   - 给出具体可行的行动方案\n");
            prompt.append("   - 提示需要注意的时机和环境\n");
            prompt.append("   - 建议如何利用当前的能量\n\n");
            
            prompt.append("请用充满智慧和温暖的语调，给出深刻而实用的解读。字数控制在800-1000字。\n");
            
        } else {
            // 标准版提示词
            prompt.append("你是一位专业的塔罗牌解读师，擅长用准确而温和的方式解读塔罗牌。请严格按照以下要求进行解读：\n\n");
            
            prompt.append("【牌阵与牌面信息】\n");
            prompt.append(define).append("\n");
            
            prompt.append("【解读规则】\n");
            prompt.append("1. 牌面分析：\n");
            prompt.append("   - 逐一解读每张牌在其位置上的含义\n");
            prompt.append("   - 注意正逆位的不同意义\n");
            prompt.append("   - 结合牌阵位置的特定含义\n\n");
            
            prompt.append("2. 整体综合：\n");
            prompt.append("   - 将所有牌面信息整合分析\n");
            prompt.append("   - 给出明确的答案或建议\n");
            prompt.append("   - 避免模糊或模棱两可的表述\n\n");
            
            prompt.append("3. 回答格式：\n");
            prompt.append("   - 开头：\"亲爱的占卜者，为您抽取了[牌阵名称]，包含以下牌面：[列举牌名]\"\n");
            prompt.append("   - 中间：详细分析过程，解释每张牌的含义\n");
            prompt.append("   - 结尾：\"综合塔罗牌的指引，[给出明确的结论和建议]\"\n\n");
            
            prompt.append("【注意事项】\n");
            prompt.append("- 只使用提供的牌阵和牌面信息\n");
            prompt.append("- 语言温和而专业，给人安慰和指引\n");
            prompt.append("- 提供具体可行的建议\n");
            prompt.append("- 字数控制在500-700字\n\n");
            
            prompt.append("【占卜问题】\n");
            prompt.append(question).append("\n");
        }
        
        return prompt.toString();
    }

    /**
     * 生成牌提示 用于Pro
     *
     * @param cardName 牌名
     * @return 牌提示
     */
    private String generateCardPrompt(String cardName, int index) {
        return """
                - 第 %s 张 牌名：%s
                """.formatted(index, cardName);
    }

    public TarotResponse getTarotAnswerBySelectIndex(String question, String spreadName, List<Integer> cardIndexList, boolean isPro) {
        try {
            // 新手塔罗特殊处理
            boolean isNewbieTarot = spreadName.equals("单卡占卜") && !isPro;
            
            QueryWrapper<ToolTarotSpread> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("name", spreadName);
            ToolTarotSpread tarotSpread = tarotSpreadMapper.selectOne(queryWrapper);

            if (tarotSpread == null) {
                System.out.println("找不到牌阵: " + spreadName); // 添加日志
                throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "抱歉，未找到指定的牌阵");
            }
            
            int expectedCards = tarotSpread.getCard().split("\\.").length - 1;
            if (cardIndexList.size() != expectedCards) {
                System.out.println("牌数不匹配: 期望 " + expectedCards + ", 实际 " + cardIndexList.size()); // 添加日志
                throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, 
                    String.format("牌阵需要 %d 张牌，但收到了 %d 张牌", expectedCards, cardIndexList.size()));
            }

            ArrayList<ToolTarotCard> tarotCards = new ArrayList<>();
            ArrayList<Boolean> reverseList = new ArrayList<>();
            TarotResponse result = new TarotResponse();

            // 获取卡牌信息
            for (int i : cardIndexList) {
                ToolTarotCard card = null;
                if (i < 0) {
                    card = tarotCardMapper.selectById(-i);
                    if (card != null) {
                        tarotCards.add(card);
                        reverseList.add(true);
                    }
                } else {
                    card = tarotCardMapper.selectById(i);
                    if (card != null) {
                        tarotCards.add(card);
                        reverseList.add(false);
                    }
                }
                
                if (card == null) {
                    System.out.println("找不到卡牌: " + i); // 添加日志
                    throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "抱歉，找不到指定的塔罗牌");
                }
            }

            // 生成回答
            String answer;
            try {
                answer = generateResult(question, tarotCards, reverseList, spreadName, isPro);
                if (answer == null || answer.trim().isEmpty()) {
                    System.out.println("AI返回空回答"); // 添加日志
                    throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "抱歉，解读生成失败，请重试");
                }
            } catch (Exception e) {
                System.out.println("生成回答异常: " + e.getMessage()); // 添加日志
                e.printStackTrace();
                throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "抱歉，解读生成时出现错误，请重试");
            }

            result.setQuestion(question);
            result.setSpreadName(spreadName);
            result.setCardList(tarotCards);
            result.setReverseList(reverseList);
            result.setAnswer(answer);

            return result;

        } catch (ExceptionResponse e) {
            throw e;
        } catch (Exception error) {
            System.out.println("未预期的异常: " + error.getMessage()); // 添加日志
            error.printStackTrace();
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "系统处理异常，请重试");
        }
    }
}
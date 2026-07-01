package com.letfate.aidiviner.service.tool;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.letfate.aidiviner.diviner.Tarot;
import com.letfate.aidiviner.diviner.type.TarotResponse;
import com.letfate.aidiviner.dto.tool.tarot.TarotCommonParameter;
import com.letfate.aidiviner.dto.tool.tarot.TarotSelectParameter;
import com.letfate.aidiviner.service.UtilService;
import com.letfate.aidiviner.util.response.ExceptionResponse;
import com.letfate.aidiviner.util.response.ExceptionResponseCode;
import com.letfate.aidiviner.util.response.GenerateResponse;

/**
 * @author Coaixy
 * @createTime 2025-01-24
 * @packageName fun.diviner.service.tool
 **/

@Service
public class TarotService {
    @Autowired
    private Tarot tarot;
    @Autowired
    private UtilService util;

    public GenerateResponse<TarotResponse> common(TarotCommonParameter parameter, boolean isPro) {
        try {
            String question = parameter.getQuestion();
            
            // 新手塔罗特殊处理
            if (!isPro && question.startsWith("新手塔罗:")) {
                // 直接使用单卡占卜
                String spread = "单卡占卜";
                int needNum = this.tarot.getTarotNeedNum(spread);
                TarotResponse result = this.tarot.getTarotAnswer(question, spread, needNum, false);
                
                if (result.getAnswer() == null || result.getAnswer().isEmpty()) {
                    throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "抱歉，解读生成失败，请重试");
                }
                
                this.util.record(question, result.getAnswer());
                return new GenerateResponse<>(result);
            }
            
            // 普通塔罗处理
            String spread = this.tarot.getTarotSpread(question);
            spread = formatSpreadName(spread);
            int needNum = this.tarot.getTarotNeedNum(spread);
            TarotResponse result = this.tarot.getTarotAnswer(question, spread, needNum, isPro);

            if (result.getAnswer() == null || result.getAnswer().isEmpty()) {
                throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "抱歉，解读生成失败，请重试");
            }

            this.util.record(question, result.getAnswer());
            return new GenerateResponse<>(result);
        } catch (ExceptionResponse e) {
            this.util.refund();
            throw e;
        } catch (Exception error) {
            error.printStackTrace(); // 添加日志
            this.util.refund();
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "抱歉，塔罗牌解读遇到问题，请重试");
        }
    }

    private String formatSpreadName(String spreadName) {
        if (spreadName == null || spreadName.trim().isEmpty()) {
            return "三张牌占卜法"; // 默认使用三张牌占卜法
        }
        if (spreadName.equals("foundations")) {
            return "foundation";
        }
        if (spreadName.contains(":")) {
            return spreadName.split(":")[1];
        }
        if (spreadName.contains("：")) {
            return spreadName.split("：")[1];
        }
        return spreadName;
    }

    public GenerateResponse<TarotResponse> select(TarotSelectParameter parameter, boolean isPro) {
        try {
            TarotResponse result = this.tarot.getTarotAnswerBySelectIndex(parameter.getQuestion(), parameter.getSpreadName(), parameter.getCardIndexList(), isPro);

            if (result.getAnswer() == null || result.getAnswer().isEmpty()) {
                throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "抱歉，解读生成失败，请重试");
            }

            this.util.record(parameter.getQuestion(), result.getAnswer());
            return new GenerateResponse<>(result);
        } catch (ExceptionResponse e) {
            this.util.refund();
            throw e;
        } catch (Exception error) {
            error.printStackTrace(); // 添加日志
            this.util.refund();
            throw new ExceptionResponse(ExceptionResponseCode.RUN_ERROR, "抱歉，塔罗牌解读遇到问题，请重试");
        }
    }
}
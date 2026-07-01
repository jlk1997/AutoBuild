package com.letfate.aidiviner.diviner.ai;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.core.JsonField;
import com.openai.core.http.StreamResponse;
import com.openai.credential.BearerTokenCredential;
import com.openai.models.*;

/**
 * @author Coaixy
 * @createTime 2025-01-23
 * @packageName fun.diviner.diviner.util
 **/

public class AIRequestUtil {
    public static ReasoningResponse getAIResponse(String userPrompt, AIModel model) {
        StringBuilder content = new StringBuilder();
        StringBuilder reasoning_content = new StringBuilder();
        
        try {
            OpenAIOkHttpClient.Builder clientBuilder = OpenAIOkHttpClient.builder();
            clientBuilder
                    .baseUrl(model.getBaseApi())
                    .credential(BearerTokenCredential.create(model.getKey()));
            
            OpenAIClient client = clientBuilder.build();
            
            ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                    .addMessage(ChatCompletionMessageParam.ofChatCompletionUserMessageParam(
                            ChatCompletionUserMessageParam.builder()
                                    .content(ChatCompletionUserMessageParam.Content.ofTextContent(userPrompt))
                                    .build()))
                    .model(model.getModelName())
                    .maxTokens(2000)  // 添加token限制
                    .temperature(0.7)  // 添加温度参数
                    .build();
            
            StreamResponse<ChatCompletionChunk> chatCompletion = client.chat().completions().createStreaming(params);
            
            chatCompletion.stream().forEach(chunk -> {
                try {
                    if (chunk.choices() != null && !chunk.choices().isEmpty()) {
                        ChatCompletionChunk.Choice choice = chunk.choices().get(0);
                        
                        if (choice.delta() != null && choice.delta().content().isPresent()) {
                            String tempContent = choice.delta().content().get();
                            if (tempContent != null && !tempContent.isEmpty()) {
                                content.append(tempContent);
                            }
                        }
                        
                        // 处理DeepSeek的推理内容
                        if (model == AIModel.DEEPSEEK_REPONSER) {
                            JsonField<ChatCompletionChunk.Choice.Delta> delta = choice._delta();
                            if (delta.asObject().isPresent()) {
                                var deltaObj = delta.asObject().get();
                                if (deltaObj.get("reasoning_content") != null) {
                                    String tempReasoningContent = deltaObj.get("reasoning_content").toString();
                                    if (tempReasoningContent != null && !tempReasoningContent.isEmpty()) {
                                        reasoning_content.append(tempReasoningContent);
                                    }
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    System.err.println("处理流式响应块时出错: " + e.getMessage());
                }
            });
            
        } catch (Exception e) {
            System.err.println("AI请求失败: " + e.getMessage());
            e.printStackTrace();
            
            // 返回错误信息
            return new ReasoningResponse(
                "AI服务暂时不可用，请稍后重试。错误：" + e.getMessage(),
                ""
            );
        }

        // 如果没有获取到内容，返回默认消息
        if (content.length() == 0) {
            return new ReasoningResponse(
                "AI服务暂时不可用，请检查网络连接和API密钥配置。",
                ""
            );
        }

        return new ReasoningResponse(
                formatStr(content.toString()),
                formatStr(reasoning_content.toString())
        );
    }

    private static String formatStr(String str) {
        if (str == null) return "";
        return str.replaceAll("null", "")
                  .replaceAll("\\*", "")
                  .replaceAll("#", "")
                  .trim();
    }
}
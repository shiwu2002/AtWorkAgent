package com.at_work.agent.ChatModel.Impl;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.at_work.agent.ChatModel.baseModel;

@Component
public class DashScopeModelModel implements baseModel {
    
    @Value("${springai.dashscope.api-key}")
    private String apikey;
    
    private DashScopeApi dashScopeApi; // 缓存API实例

    @Override
    public ChatModel getChatModel(ToolCallingChatOptions defaultOptions) {
        
        // 初始化API实例（仅一次）
        if (dashScopeApi == null) {
            dashScopeApi = DashScopeApi.builder()
                .apiKey(apikey)
                .build();
        }

        // 将ToolCallingChatOptions转换为DashScopeChatOptions
        DashScopeChatOptions dashScopeOptions = new DashScopeChatOptions();
        if (defaultOptions != null) {
            // 验证并设置模型参数
            if (defaultOptions.getModel() != null) {
                dashScopeOptions.setModel(defaultOptions.getModel());
            }
            
            Double temperature = defaultOptions.getTemperature();
            if (temperature != null && temperature >= 0.0 && temperature <= 2.0) {
                dashScopeOptions.setTemperature(temperature);
            }
            
            Integer maxTokens = defaultOptions.getMaxTokens();
            if (maxTokens != null && maxTokens > 0) {
                dashScopeOptions.setMaxTokens(maxTokens);
            }
            
            Double topP = defaultOptions.getTopP();
            if (topP != null && topP >= 0.0 && topP <= 1.0) {
                dashScopeOptions.setTopP(topP);
            }
        }

        ChatModel chatModel = DashScopeChatModel.builder()
            .dashScopeApi(dashScopeApi)
            .defaultOptions(dashScopeOptions)
            .build();
        return chatModel;
    }
}
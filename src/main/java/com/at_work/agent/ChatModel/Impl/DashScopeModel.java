package com.at_work.agent.chatModel.Impl;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.at_work.agent.chatModel.baseModel;
import com.at_work.agent.config.OptionsConfig;

@Component
public class DashScopeModel implements baseModel {
    
    @Autowired
    private OptionsConfig optionsConfig;
    
    private DashScopeApi dashScopeApi; // 缓存API实例

    @Override
    public ChatModel getChatModel() {

        // 初始化API实例（仅一次）
        if (dashScopeApi == null) {
            dashScopeApi = DashScopeApi.builder()
                .apiKey(optionsConfig.getApiKey())
                .build();
        }

        // 将ToolCallingChatOptions转换为DashScopeChatOptions
        DashScopeChatOptions dashScopeOptions = new DashScopeChatOptions();
        
        // 优先使用OptionsConfig中的配置
        if (optionsConfig.getModel() != null && !optionsConfig.getModel().isEmpty()) {
            dashScopeOptions.setModel(optionsConfig.getModel());
        }
        
        // 如果配置了top参数，尝试设置topP
        if (optionsConfig.getTop() != null && !optionsConfig.getTop().isEmpty()) {
            try {
                Double topP = Double.parseDouble(optionsConfig.getTop());
                if (topP >= 0.0 && topP <= 1.0) {
                    dashScopeOptions.setTopP(topP);
                }
            } catch (NumberFormatException e) {
                // 忽略无效的top值
            }
        }
        if (optionsConfig.getMaxToken() != null && !optionsConfig.getMaxToken().isEmpty()) {
            try {
                Integer maxTokens = Integer.parseInt(optionsConfig.getMaxToken());
                if (maxTokens > 0) {
                    dashScopeOptions.setMaxTokens(maxTokens);
                }
            } catch (NumberFormatException e) {
                // 忽略无效的maxTokens值
            }
        }

        ChatModel chatModel = DashScopeChatModel.builder()
            .dashScopeApi(dashScopeApi)
            .defaultOptions(dashScopeOptions)
            .build();
        return chatModel;
    }
}

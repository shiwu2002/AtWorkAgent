package com.at_work.agent.actAgent;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.at_work.agent.config.OptionsConfig;

@Component
public class Agent {

    @Autowired
    private OptionsConfig optionsConfig;

    private DashScopeApi dashScopeApi; // 缓存API实例

    private String prompt = "你是一名学术写作助手。请基于提供的论文标题和已解析的文献内容，生成一段有关于标题关键词的浓缩段落（200-300字）。要求：\n" + //
            "1、内容可直接回应标题提出的问题或主题；\n" + //
            "2、提取出和论文标题可能有关的一切；\n" + //
            "3、语言正式、简洁、逻辑清晰；\n" + //
            "4、可直接在论文中使用。";

    public ReactAgent getAgent() {
        return ReactAgent.builder()
                .name("my_agent")
                .model(getChatModel())
                .instruction(prompt)
                .build();
    }
          
    public ReactAgent AgentSummary() {
        return ReactAgent.builder()
                .name("my_agent")
                .model(getChatModel())
                .instruction("请为以下内容生成总结：")
                .build();
    }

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
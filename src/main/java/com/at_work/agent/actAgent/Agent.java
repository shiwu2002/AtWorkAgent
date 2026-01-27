package com.at_work.agent.actAgent;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.at_work.agent.chatModel.Impl.DashScopeModel;

@Component
public class Agent {
    
    @Autowired
    private DashScopeModel dashScopeModel;

    private String prompt = "你是一名学术写作助手。请基于提供的论文标题和已解析的文献内容，生成一段有关于标题关键词的浓缩段落（200-300字）。要求：\n" + //
                "1、内容可直接回应标题提出的问题或主题；\n" + //
                "2、提取出和论文标题可能有关的一切；\n" + //
                "3、语言正式、简洁、逻辑清晰；\n" + //
                "4、可直接在论文中使用。";

    public ReactAgent getAgent() {
        return ReactAgent.builder()
                .name("my_agent")
                .model(dashScopeModel.getChatModel())
                .instruction(prompt)
                .build();
    }


        public ReactAgent AgentSummary() {
        return ReactAgent.builder()
                .name("my_agent")
                .model(dashScopeModel.getChatModel())
                .instruction("请为以下内容生成总结：")
                .build();
    }

}
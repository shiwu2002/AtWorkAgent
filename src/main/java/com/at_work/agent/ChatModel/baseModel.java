package com.at_work.agent.ChatModel;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.tool.ToolCallingChatOptions;

public interface baseModel {
    ChatModel getChatModel(ToolCallingChatOptions defaultOptions);
    
}

package com.at_work.agent.service;

import com.at_work.agent.dto.SemanticAnalysisResult;
import com.at_work.agent.ChatModel.baseModel;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文档语义理解服务
 */
@Service
public class DocumentSemanticService {

    @Autowired
    private baseModel dashScopeModel;

    public SemanticAnalysisResult analyzeDocument(String documentText, String fileName) {
        SemanticAnalysisResult result = new SemanticAnalysisResult();
        result.setFileName(fileName);
        
        try {
            String keyPoints = extractKeyPoints(documentText);
            result.setKeyPoints(keyPoints);
            
            String summary = generateSummary(documentText);
            result.setSummary(summary);
            
            String topics = identifyTopics(documentText);
            result.setTopics(topics);
            
            String entities = extractEntities(documentText);
            result.setEntities(entities);
            
            result.setSuccess(true);
            
        } catch (Exception e) {
            result.setSuccess(false);
            result.setErrorMessage("语义分析失败: " + e.getMessage());
        }
        
        return result;
    }
    
    private String extractKeyPoints(String text) {
        String prompt = String.format(
            "请分析以下文档内容，提取出3-5个最重要的信息点。每个信息点用一句话概括，以数字列表形式呈现。\n\n文档内容：\n%s",
            truncateText(text, 2000)
        );
        return callAI(prompt);
    }
    
    private String generateSummary(String text) {
        String prompt = String.format(
            "请为以下文档生成一个200字以内的摘要，概括文档的主要内容和核心观点。\n\n文档内容：\n%s",
            truncateText(text, 2000)
        );
        return callAI(prompt);
    }
    
    private String identifyTopics(String text) {
        String prompt = String.format(
            "请识别以下文档的主要主题和所属类别，用简短的词语或短语列出。\n\n文档内容：\n%s",
            truncateText(text, 2000)
        );
        return callAI(prompt);
    }
    
    private String extractEntities(String text) {
        String prompt = String.format(
            "请从以下文档中提取关键实体和重要术语，包括人名、地名、组织名、专业术语等。\n\n文档内容：\n%s",
            truncateText(text, 2000)
        );
        return callAI(prompt);
    }
    
    private String callAI(String prompt) {
        try {
            ChatModel chatModel = dashScopeModel.getChatModel(null);
            Prompt aiPrompt = new Prompt(new UserMessage(prompt));
            ChatResponse response = chatModel.call(aiPrompt);
            return response.getResult().getOutput().getText();
        } catch (Exception e) {
            return "分析失败: " + e.getMessage();
        }
    }
    
    private String truncateText(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }
}

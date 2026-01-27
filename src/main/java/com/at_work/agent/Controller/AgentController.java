package com.at_work.agent.controller;

import java.util.List;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.at_work.agent.actAgent.Agent;
import com.at_work.agent.chatModel.Impl.DashScopeModel;
import com.at_work.agent.common.ApiResponse;
import com.at_work.agent.dto.FileUploadResult;
import com.at_work.agent.process.AgentProcess;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    @Autowired
    private DashScopeModel dashScopeModel;

    @Autowired
    private Agent agent;


    @Autowired
    private AgentProcess agentProcess;

    @GetMapping("/{text}")
    public String listAgents(@PathVariable String text) {
        ChatModel chatModel = dashScopeModel.getChatModel();
        ReactAgent agent = ReactAgent.builder()
                .name("my_agent")
                .model(chatModel)
                .systemPrompt("你是一个专业的技术助手。请准确、简洁地回答问题。")
                .build();
        try {
            AssistantMessage call = agent.call(text);
            return call.getText();
        } catch (Exception e) {
            return "分析失败: " + e.getMessage();
        }
    }

    @PostMapping("/upload")
    public ApiResponse<FileUploadResult> uploadFiles(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam("thesis") String thesis) {

                StringBuilder prompt = new StringBuilder();
        for (MultipartFile file : files) {
            System.out.println("Received file: " + file.getOriginalFilename() + ", size: " + file.getSize());
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !isSupportedFormat(originalFilename)) {
                return ApiResponse.error("不支持的文件格式。支持的格式：TXT, PDF, DOC, DOCX");
            }
            String processResult = agentProcess.process(file, thesis);
            prompt.append(processResult).append("\n");

        }
        ReactAgent agentSummary = agent.AgentSummary();
        AssistantMessage call;
        try {
            call = agentSummary.call(prompt.toString());
            return ApiResponse.success(call.getText());
        } catch (Exception e) {
            return ApiResponse.error("处理总结失败: " + e.getMessage());
        }

    }

    /**
     * 检查文件格式是否支持
     */
    private boolean isSupportedFormat(String filename) {
        String lowerName = filename.toLowerCase();
        return lowerName.endsWith(".txt") ||
                lowerName.endsWith(".pdf") ||
                lowerName.endsWith(".doc") ||
                lowerName.endsWith(".docx");
    }
}

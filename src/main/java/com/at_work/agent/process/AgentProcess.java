package com.at_work.agent.process;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.at_work.agent.actAgent.Agent;
import com.at_work.agent.dto.DocumentParseResult;
import com.at_work.agent.service.DocumentParserService;

public class AgentProcess {

    @Autowired
    private Agent agent;

    @Autowired
    private DocumentParserService documentParserService;

    public String process(MultipartFile file, String thesis) {
        try {
            DocumentParseResult document = documentParserService.parseDocument(file, true);
            if (document == null) {
                return "文档解析失败";
            }
            ReactAgent reactAgent = agent.getAgent();

            String extractedText = document.getExtractedText();
            StringBuilder prompt = new StringBuilder();
            prompt.append("这是论文标题：");
            prompt.append(thesis).append("\n");
            prompt.append("这是文献内容：");
            prompt.append(extractedText);
            return reactAgent.call(prompt.toString()).getText();
        } catch (Exception e) {
            e.printStackTrace();
            return "处理失败: " + e.getMessage();
        }

    }
}
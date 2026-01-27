package com.at_work.agent.process;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.at_work.agent.actAgent.Agent;
import com.at_work.agent.dto.DocumentParseResult;
import com.at_work.agent.service.DocumentParserService;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class AgentProcess {

    @Autowired
    private Agent agent;

    @Autowired
    private DocumentParserService documentParserService;

    public String process(MultipartFile file, String thesis) {
        try {
            DocumentParseResult document = documentParserService.parseDocument(file, true);
            if (document == null || document.getParagraphs() == null || document.getParagraphs().isEmpty()) {
                return "文档解析失败或文档无内容";
            }
            
            List<String> paragraphs = document.getParagraphs();
            
            // 创建固定大小的线程池，线程数量为CPU核心数和段落数量的最小值
            int processors = Math.min(Runtime.getRuntime().availableProcessors(), paragraphs.size());
            ExecutorService executorService = Executors.newFixedThreadPool(processors);
            
            // 创建任务列表，每个任务负责处理一个段落并调用AI
            List<Callable<String>> tasks = new ArrayList<>();
            for (String paragraph : paragraphs) {
                tasks.add(() -> {
                    ReactAgent reactAgent = agent.getAgent(); // 每个线程获取自己的ReactAgent实例
                    StringBuilder prompt = new StringBuilder();
                    prompt.append("这是论文标题：");
                    prompt.append(thesis).append("\n");
                    prompt.append("文献内容我会分段给你，这是文献内容：");
                    prompt.append("\n\n").append(paragraph);
                    
                    // 调用AI并返回结果
                    String text = reactAgent.call(prompt.toString()).getText();
                    log.info("结果：{}", text);
                    return text;
                });
            }
            
            try {
                // 并行执行所有任务
                List<Future<String>> futures = executorService.invokeAll(tasks);
                
                // 收集结果，保持原始顺序
                StringBuilder result = new StringBuilder();
                for (Future<String> future : futures) {
                    result.append(future.get()); // 使用get()方法获取结果，这会阻塞直到任务完成
                }
                
                // 关闭线程池
                executorService.shutdown();
                
                return result.toString();
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
                
                // 关闭线程池
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
                
                return "处理失败: " + e.getMessage();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "处理失败: " + e.getMessage();
        }
    }
}
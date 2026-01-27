package com.at_work.agent.util;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * Markdown文件操作工具类
 * 提供Markdown文件的读取、写入和编辑功能
 * 
 * 支持的文件格式：
 * - Markdown: .md
 * 
 * @author AI Commander
 * @version 2.0
 */
@Slf4j
public class MarkdownFileUtil {

    /**
     * 读取Markdown文件内容
     * 
     * @param filePath 文件路径
     * @return Markdown内容
     * @throws IOException 读取失败
     */
    public static String readMarkdown(String filePath) throws IOException {
        return Files.readString(Paths.get(filePath), StandardCharsets.UTF_8);
    }

    /**
     * 创建Markdown文件
     * 
     * @param filePath 保存路径
     * @param content Markdown内容
     * @throws IOException 创建失败
     */
    public static void createMarkdown(String filePath, String content) throws IOException {
        Files.writeString(Paths.get(filePath), content, StandardCharsets.UTF_8);
        log.info("Markdown文件创建成功: {}", filePath);
    }

    /**
     * 追加内容到Markdown文件
     * 
     * @param filePath 文件路径
     * @param content 要追加的内容
     * @throws IOException 操作失败
     */
    public static void appendToMarkdown(String filePath, String content) throws IOException {
        String existingContent = readMarkdown(filePath);
        String newContent = existingContent + "\n" + content;
        Files.writeString(Paths.get(filePath), newContent, StandardCharsets.UTF_8);
        log.info("Markdown文件追加成功: {}", filePath);
    }

    /**
     * 创建带标题的Markdown文档
     * 
     * @param filePath 保存路径
     * @param title 文档标题
     * @param sections 章节列表（Map: 章节标题 -> 章节内容）
     * @throws IOException 创建失败
     */
    public static void createMarkdownWithSections(String filePath, String title, Map<String, String> sections) throws IOException {
        StringBuilder content = new StringBuilder();
        
        // 添加主标题
        if (title != null && !title.isEmpty()) {
            content.append("# ").append(title).append("\n\n");
        }
        
        // 添加章节
        if (sections != null) {
            for (Map.Entry<String, String> entry : sections.entrySet()) {
                content.append("## ").append(entry.getKey()).append("\n\n");
                content.append(entry.getValue()).append("\n\n");
            }
        }
        
        Files.writeString(Paths.get(filePath), content.toString(), StandardCharsets.UTF_8);
        log.info("Markdown文档创建成功: {}", filePath);
    }

    /**
     * 在Markdown中插入表格
     * 
     * @param filePath 文件路径
     * @param tableData 表格数据（第一行为表头）
     * @throws IOException 操作失败
     */
    public static void insertTableToMarkdown(String filePath, List<List<String>> tableData) throws IOException {
        if (tableData == null || tableData.isEmpty()) {
            return;
        }
        
        StringBuilder table = new StringBuilder("\n\n");
        
        // 表头
        table.append("| ").append(String.join(" | ", tableData.get(0))).append(" |\n");
        
        // 分隔线
        table.append("|");
        for (int i = 0; i < tableData.get(0).size(); i++) {
            table.append(" --- |");
        }
        table.append("\n");
        
        // 数据行
        for (int i = 1; i < tableData.size(); i++) {
            table.append("| ").append(String.join(" | ", tableData.get(i))).append(" |\n");
        }
        
        table.append("\n");
        
        appendToMarkdown(filePath, table.toString());
        log.info("Markdown表格插入成功: {}", filePath);
    }

    /**
     * 替换Markdown文件中的文本
     * 
     * @param filePath 文件路径
     * @param searchText 要查找的文本
     * @param replaceText 替换的文本
     * @throws IOException 操作失败
     */
    public static void replaceTextInMarkdown(String filePath, String searchText, String replaceText) throws IOException {
        String content = readMarkdown(filePath);
        content = content.replace(searchText, replaceText);
        Files.writeString(Paths.get(filePath), content, StandardCharsets.UTF_8);
        log.info("Markdown文本替换成功: {} -> {}", searchText, replaceText);
    }
}
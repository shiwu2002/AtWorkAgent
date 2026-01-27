package com.at_work.agent.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.List;

/**
 * Word文件操作工具类
 * 提供Word文件的读取、写入和编辑功能
 * 
 * 支持的文件格式：
 * - Word: .docx
 * 
 * @author AI Commander
 * @version 2.0
 */
@Slf4j
@Component
public class WordFileUtil {

    /**
     * 读取Word文档内容（DOCX格式）
     * 
     * @param filePath 文件路径
     * @return 文档文本内容
     * @throws IOException 读取失败
     */
    public static String readWordDocx(String filePath) throws IOException {
        try (FileInputStream fis = new FileInputStream(filePath);
             XWPFDocument document = new XWPFDocument(fis)) {
            return extractWordContent(document);
        }
    }

    /**
     * 读取Word文档内容（从输入流）
     * 
     * @param inputStream 输入流
     * @return 文档文本内容
     * @throws IOException 读取失败
     */
    public static String readWordDocx(InputStream inputStream) throws IOException {
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            return extractWordContent(document);
        }
    }

    /**
     * 提取Word文档内容（内部方法）
     */
    private static String extractWordContent(XWPFDocument document) {
        StringBuilder content = new StringBuilder();
        
        // 读取段落
        for (XWPFParagraph paragraph : document.getParagraphs()) {
            content.append(paragraph.getText()).append("\n");
        }
        
        // 读取表格
        for (XWPFTable table : document.getTables()) {
            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    content.append(cell.getText()).append("\t");
                }
                content.append("\n");
            }
            content.append("\n");
        }
        
        return content.toString();
    }

    /**
     * 创建新的Word文档（DOCX格式）
     * 
     * @param filePath 保存路径
     * @param title 文档标题（可为null）
     * @param paragraphs 段落内容列表
     * @throws IOException 创建失败
     */
    public static void createWordDocx(String filePath, String title, List<String> paragraphs) throws IOException {
        try (XWPFDocument document = new XWPFDocument()) {
            
            // 添加标题
            if (title != null && !title.isEmpty()) {
                XWPFParagraph titleParagraph = document.createParagraph();
                titleParagraph.setAlignment(ParagraphAlignment.CENTER);
                XWPFRun titleRun = titleParagraph.createRun();
                titleRun.setText(title);
                titleRun.setBold(true);
                titleRun.setFontSize(18);
                titleRun.setFontFamily("宋体");
                titleRun.addBreak();
            }
            
            // 添加段落
            if (paragraphs != null) {
                for (String paragraphText : paragraphs) {
                    XWPFParagraph paragraph = document.createParagraph();
                    XWPFRun run = paragraph.createRun();
                    run.setText(paragraphText);
                    run.setFontSize(12);
                    run.setFontFamily("宋体");
                }
            }
            
            // 保存文档
            saveWordDocument(document, filePath);
            log.info("Word文档创建成功: {}", filePath);
        }
    }

    /**
     * 向Word文档追加内容
     * 
     * @param filePath 文件路径
     * @param paragraphs 要追加的段落
     * @throws IOException 操作失败
     */
    public static void appendToWordDocx(String filePath, List<String> paragraphs) throws IOException {
        try (FileInputStream fis = new FileInputStream(filePath);
             XWPFDocument document = new XWPFDocument(fis)) {
            
            // 添加新段落
            if (paragraphs != null) {
                for (String paragraphText : paragraphs) {
                    XWPFParagraph paragraph = document.createParagraph();
                    XWPFRun run = paragraph.createRun();
                    run.setText(paragraphText);
                    run.setFontSize(12);
                    run.setFontFamily("宋体");
                }
            }
            
            // 保存文档
            saveWordDocument(document, filePath);
            log.info("Word文档追加成功: {}", filePath);
        }
    }

    /**
     * 创建带表格的Word文档
     * 
     * @param filePath 保存路径
     * @param title 文档标题（可为null）
     * @param tableData 表格数据（二维列表）
     * @throws IOException 创建失败
     */
    public static void createWordWithTable(String filePath, String title, List<List<String>> tableData) throws IOException {
        try (XWPFDocument document = new XWPFDocument()) {
            
            // 添加标题
            if (title != null && !title.isEmpty()) {
                XWPFParagraph titleParagraph = document.createParagraph();
                titleParagraph.setAlignment(ParagraphAlignment.CENTER);
                XWPFRun titleRun = titleParagraph.createRun();
                titleRun.setText(title);
                titleRun.setBold(true);
                titleRun.setFontSize(18);
                titleRun.setFontFamily("宋体");
                titleRun.addBreak();
            }
            
            // 添加表格
            if (tableData != null && !tableData.isEmpty()) {
                int rows = tableData.size();
                int cols = tableData.get(0).size();
                
                XWPFTable table = document.createTable(rows, cols);
                table.setWidth("100%");
                
                // 填充表格数据
                for (int i = 0; i < rows; i++) {
                    XWPFTableRow row = table.getRow(i);
                    List<String> rowData = tableData.get(i);
                    
                    for (int j = 0; j < cols && j < rowData.size(); j++) {
                        XWPFTableCell cell = row.getCell(j);
                        cell.setText(rowData.get(j));
                        
                        // 设置第一行为表头样式
                        if (i == 0) {
                            cell.setColor("E0E0E0");
                            for (XWPFParagraph cellParagraph : cell.getParagraphs()) {
                                for (XWPFRun cellRun : cellParagraph.getRuns()) {
                                    cellRun.setBold(true);
                                    cellRun.setFontFamily("宋体");
                                }
                            }
                        }
                    }
                }
            }
            
            // 保存文档
            saveWordDocument(document, filePath);
            log.info("带表格的Word文档创建成功: {}", filePath);
        }
    }

    /**
     * 在Word文档中插入表格
     * 
     * @param filePath 文件路径
     * @param tableData 表格数据
     * @throws IOException 操作失败
     */
    public static void insertTableToWord(String filePath, List<List<String>> tableData) throws IOException {
        try (FileInputStream fis = new FileInputStream(filePath);
             XWPFDocument document = new XWPFDocument(fis)) {
            
            if (tableData != null && !tableData.isEmpty()) {
                int rows = tableData.size();
                int cols = tableData.get(0).size();
                
                // 添加空行
                document.createParagraph();
                
                XWPFTable table = document.createTable(rows, cols);
                table.setWidth("100%");
                
                // 填充表格数据
                for (int i = 0; i < rows; i++) {
                    XWPFTableRow row = table.getRow(i);
                    List<String> rowData = tableData.get(i);
                    
                    for (int j = 0; j < cols && j < rowData.size(); j++) {
                        XWPFTableCell cell = row.getCell(j);
                        cell.setText(rowData.get(j));
                    }
                }
            }
            
            // 保存文档
            saveWordDocument(document, filePath);
            log.info("表格插入成功: {}", filePath);
        }
    }

    /**
     * 替换Word文档中的文本
     * 
     * @param filePath 文件路径
     * @param searchText 要查找的文本
     * @param replaceText 替换的文本
     * @throws IOException 操作失败
     */
    public static void replaceTextInWord(String filePath, String searchText, String replaceText) throws IOException {
        try (FileInputStream fis = new FileInputStream(filePath);
             XWPFDocument document = new XWPFDocument(fis)) {
            
            // 替换段落中的文本
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                List<XWPFRun> runs = paragraph.getRuns();
                for (XWPFRun run : runs) {
                    String text = run.getText(0);
                    if (text != null && text.contains(searchText)) {
                        text = text.replace(searchText, replaceText);
                        run.setText(text, 0);
                    }
                }
            }
            
            // 替换表格中的文本
            for (XWPFTable table : document.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        for (XWPFParagraph paragraph : cell.getParagraphs()) {
                            for (XWPFRun run : paragraph.getRuns()) {
                                String text = run.getText(0);
                                if (text != null && text.contains(searchText)) {
                                    text = text.replace(searchText, replaceText);
                                    run.setText(text, 0);
                                }
                            }
                        }
                    }
                }
            }
            
            // 保存文档
            saveWordDocument(document, filePath);
            log.info("文本替换成功: {} -> {}", searchText, replaceText);
        }
    }

    /**
     * 保存Word文档
     */
    private static void saveWordDocument(XWPFDocument document, String filePath) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            document.write(fos);
        }
    }
}
package com.at_work.agent.service;

import com.at_work.agent.dto.DocumentParseResult;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 文档解析服务
 * 负责解析不同格式的文档（TXT, PDF, DOCX等）并提取文本内容
 * 提供灵活的文本格式化选项
 */
@Service
public class DocumentParserService {

    // 编译正则表达式模式以提高性能
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("\\s+");
    private static final Pattern CONTROL_CHAR_PATTERN = Pattern.compile("\\p{Cntrl}");
    private static final Pattern LINE_BREAK_PATTERN = Pattern.compile("[\\r\\n\\t]");
    private static final Pattern MULTIPLE_SPACES_PATTERN = Pattern.compile(" {2,}");
    private static final Pattern SPECIAL_CHARS_PATTERN = Pattern.compile("[\\u200B-\\u200D\\uFEFF]");

    /**
     * 解析文档并提取文本内容
     */
    public DocumentParseResult parseDocument(MultipartFile file) throws IOException {
        return parseDocument(file, false);
    }
    
    /**
     * 解析文档并提取文本内容
     * @param file 上传的文件
     * @param plainTextOnly 是否只保留纯文本（移除所有格式）
     */
    public DocumentParseResult parseDocument(MultipartFile file, boolean plainTextOnly) throws IOException {
        String fileName = file.getOriginalFilename();
        String contentType = file.getContentType();
        
        DocumentParseResult result = new DocumentParseResult();
        result.setFileName(fileName);
        result.setFileSize(file.getSize());
        result.setContentType(contentType);
        
        try {
            String fileExtension = getFileExtension(fileName);
            String extractedText;
            
            switch (fileExtension.toLowerCase()) {
                case "txt":
                    extractedText = parseTxtFile(file.getInputStream());
                    break;
                case "pdf":
                    extractedText = parsePdfFile(file.getInputStream());
                    break;
                case "docx":
                    extractedText = parseDocxFile(file.getInputStream());
                    break;
                case "doc":
                    extractedText = parseDocFile(file.getInputStream());
                    break;
                default:
                    throw new IOException("不支持的文件格式: " + fileExtension);
            }
            
      
            
            result.setSuccess(true);
            result.setParagraphs(splitIntoTextBlocks(extractedText,2000));
                  // 如果需要纯文本，则清理所有格式
            if (plainTextOnly) {
                extractedText = cleanTextFormat(extractedText);
            }
            result.setExtractedText(extractedText);
            result.setWordCount(countWords(extractedText));
            
        } catch (Exception e) {
            result.setSuccess(false);
            result.setErrorMessage("文档解析失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 解析TXT文件
     */
    private String parseTxtFile(InputStream inputStream) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }
    
    /**
     * 解析PDF文件
     */
    private String parsePdfFile(InputStream inputStream) throws IOException {
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }
    
    /**
     * 解析DOCX文件
     */
    private String parseDocxFile(InputStream inputStream) throws IOException {
        StringBuilder content = new StringBuilder();
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            for (XWPFParagraph paragraph : paragraphs) {
                content.append(paragraph.getText()).append("\n");
            }
        }
        return content.toString();
    }
    
    /**
     * 解析DOC文件
     */
    private String parseDocFile(InputStream inputStream) throws IOException {
        try (HWPFDocument document = new HWPFDocument(inputStream);
             WordExtractor extractor = new WordExtractor(document)) {
            return extractor.getText();
        }
    }
    
    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
    
    /**
     * 将文本分割成段落
     */
    private List<String> splitIntoParagraphs(String text) {
        // 这个方法现在改为使用文本块分割功能
        return splitIntoTextBlocks(text, 500); // 默认块大小为500字符
    }
    
    /**
     * 将文本分割成指定大小的文本块
     * 
     * @param text 输入文本
     * @param maxChunkSize 最大块大小，默认为500字符
     * @return 分割后的文本块列表
     */
    public List<String> splitIntoTextBlocks(String text, int maxChunkSize) {
        List<String> blocks = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return blocks;
        }
        
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + maxChunkSize, text.length());
            
            // 如果不是在文本末尾，尝试找到合适的句子边界
            if (end < text.length()) {
                int boundary = findBestSplitBoundary(text, start, end);
                if (boundary != -1) {
                    end = boundary;
                }
            }
            
            String chunk = text.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                blocks.add(chunk);
            }
            
            start = end;
        }
        
        return blocks;
    }
    
    /**
     * 查找最佳分割边界
     *
     * @param text 文本
     * @param start 开始位置
     * @param preferredEnd 首选结束位置
     * @return 最佳分割位置，如果找不到则返回preferredEnd
     */
    private int findBestSplitBoundary(String text, int start, int preferredEnd) {
        // 优先在句子边界处分割（句号、感叹号、问号）
        for (int i = preferredEnd; i > start; i--) {
            char ch = text.charAt(i - 1);
            if (ch == '.' || ch == '!' || ch == '?' || ch == '。' || ch == '！' || ch == '？') {
                return i; // 在句子结束符后分割
            }
        }
        
        // 如果没找到句子结束符，在标点符号后分割
        for (int i = preferredEnd; i > start; i--) {
            char ch = text.charAt(i - 1);
            if (ch == ',' || ch == ';' || ch == ':' || ch == '，' || ch == '；' || ch == '：') {
                return i; // 在标点符号后分割
            }
        }
        
        // 如果还没找到，在单词边界（空格）后分割
        for (int i = preferredEnd; i > start; i--) {
            char ch = text.charAt(i - 1);
            if (Character.isWhitespace(ch)) {
                return i; // 在空格后分割
            }
        }
        
        // 如果实在找不到合适的边界，就按原计划在preferredEnd处分割
        return preferredEnd;
    }
    
    /**
     * 统计字数
     */
    private int countWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        String[] words = text.trim().split("\\s+");
        return words.length;
    }
    
    /**
     * 清理文本格式，只保留纯文本内容（优化版）
     * 使用预编译的正则表达式模式提高性能
     * 
     * 处理步骤：
     * 1. 移除零宽字符和不可见字符
     * 2. 移除所有换行符、回车符和制表符
     * 3. 移除其他控制字符
     * 4. 压缩连续的空白字符为单个空格
     * 5. 移除首尾空白
     * 6. 智能处理中英文混排
     * 
     * @param text 原始文本
     * @return 清理后的纯文本
     */
    private String cleanTextFormat(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        // 1. 移除零宽字符（Zero-Width Space等不可见字符）
        String cleaned = SPECIAL_CHARS_PATTERN.matcher(text).replaceAll("");
        
        // 2. 移除所有换行符、回车符和制表符，替换为空格
        cleaned = LINE_BREAK_PATTERN.matcher(cleaned).replaceAll(" ");
        
        // 3. 移除其他控制字符（如\u0000-\u001F等）
        cleaned = CONTROL_CHAR_PATTERN.matcher(cleaned).replaceAll(" ");
        
        // 4. 压缩连续的空白字符为单个空格
        cleaned = WHITESPACE_PATTERN.matcher(cleaned).replaceAll(" ");
        
        // 5. 移除首尾空白
        cleaned = cleaned.trim();
        
        return cleaned;
    }
    
    /**
     * 高级文本清理（保留段落结构的纯文本）
     * 适用于需要保持基本段落结构但移除其他格式的场景
     * 
     * @param text 原始文本
     * @return 保留段落的纯文本
     */
    public String cleanTextWithParagraphs(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        // 1. 移除零宽字符
        String cleaned = SPECIAL_CHARS_PATTERN.matcher(text).replaceAll("");
        
        // 2. 统一换行符为\n
        cleaned = cleaned.replaceAll("\\r\\n", "\n").replaceAll("\\r", "\n");
        
        // 3. 移除制表符
        cleaned = cleaned.replaceAll("\\t", " ");
        
        // 4. 移除其他控制字符
        cleaned = CONTROL_CHAR_PATTERN.matcher(cleaned).replaceAll("");
        
        // 5. 压缩每行内的多余空格
        String[] lines = cleaned.split("\n");
        StringBuilder result = new StringBuilder();
        
        for (String line : lines) {
            String trimmedLine = MULTIPLE_SPACES_PATTERN.matcher(line.trim()).replaceAll(" ");
            if (!trimmedLine.isEmpty()) {
                result.append(trimmedLine).append("\n");
            }
        }
        
        // 6. 移除多余的连续空行（保留最多一个空行）
        String finalText = result.toString().replaceAll("\n{3,}", "\n\n");
        
        return finalText.trim();
    }
    
    /**
     * 智能文本清理（针对中文优化）
     * 专门优化中文文档的格式清理，处理常见的中文格式问题
     * 
     * @param text 原始文本
     * @return 优化后的中文文本
     */
    public String cleanChineseText(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        // 先执行基本清理
        String cleaned = cleanTextFormat(text);
        
        // 针对中文的特殊处理
        // 1. 移除中文字符间的多余空格（保留中英文之间的空格）
        cleaned = cleaned.replaceAll("([\\u4e00-\\u9fa5])\\s+([\\u4e00-\\u9fa5])", "$1$2");
        
        // 2. 统一中文标点符号
        cleaned = cleaned.replace("，", "，")
                        .replace("。", "。")
                        .replace("！", "！")
                        .replace("？", "？")
                        .replace("；", "；")
                        .replace("：", "：");
        
        // 3. 移除标点符号前的空格
        cleaned = cleaned.replaceAll("\\s+([，。！？；：、])", "$1");
        
        // 4. 确保中英文之间有空格（可选，根据需求开启）
        // cleaned = cleaned.replaceAll("([\\u4e00-\\u9fa5])([a-zA-Z0-9])", "$1 $2");
        // cleaned = cleaned.replaceAll("([a-zA-Z0-9])([\\u4e00-\\u9fa5])", "$1 $2");
        
        return cleaned.trim();
    }
    
    /**
     * 移除所有标点符号（保留字母、数字和中文）
     * 适用于需要纯文本内容进行分析的场景
     * 
     * @param text 原始文本
     * @return 移除标点后的文本
     */
    public String removeAllPunctuation(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        // 先清理格式
        String cleaned = cleanTextFormat(text);
        
        // 移除所有标点符号，只保留字母、数字、中文和空格
        cleaned = cleaned.replaceAll("[^\\w\\s\\u4e00-\\u9fa5]", " ");
        
        // 压缩多余空格
        cleaned = WHITESPACE_PATTERN.matcher(cleaned).replaceAll(" ");
        
        return cleaned.trim();
    }
    
    /**
     * 文本规范化（统一格式）
     * 将文本转换为标准格式，便于后续处理
     * 
     * @param text 原始文本
     * @param toLowerCase 是否转为小写
     * @return 规范化后的文本
     */
    public String normalizeText(String text, boolean toLowerCase) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        // 清理格式
        String normalized = cleanTextFormat(text);
        
        // 转换为小写（如果需要）
        if (toLowerCase) {
            normalized = normalized.toLowerCase();
        }
        
        // 统一数字格式（将全角数字转为半角）
        normalized = convertFullWidthToHalfWidth(normalized, true, false);
        
        // 统一英文字母格式（将全角字母转为半角）
        normalized = convertFullWidthToHalfWidth(normalized, false, true);
        
        return normalized;
    }
    
    /**
     * 全角半角转换辅助方法
     * 
     * @param text 原始文本
     * @param convertDigits 是否转换数字
     * @param convertLetters 是否转换字母
     * @return 转换后的文本
     */
    private String convertFullWidthToHalfWidth(String text, boolean convertDigits, boolean convertLetters) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            
            // 全角数字转半角：０-９ -> 0-9
            if (convertDigits && c >= '０' && c <= '９') {
                result.append((char)(c - '０' + '0'));
            }
            // 全角大写字母转半角：Ａ-Ｚ -> A-Z
            else if (convertLetters && c >= 'Ａ' && c <= 'Ｚ') {
                result.append((char)(c - 'Ａ' + 'A'));
            }
            // 全角小写字母转半角：ａ-ｚ -> a-z
            else if (convertLetters && c >= 'ａ' && c <= 'ｚ') {
                result.append((char)(c - 'ａ' + 'a'));
            }
            else {
                result.append(c);
            }
        }
        
        return result.toString();
    }
}

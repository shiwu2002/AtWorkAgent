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

/**
 * 文档解析服务
 * 负责解析不同格式的文档（TXT, PDF, DOCX等）并提取文本内容
 */
@Service
public class DocumentParserService {

    /**
     * 解析文档并提取文本内容
     */
    public DocumentParseResult parseDocument(MultipartFile file) throws IOException {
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
            
            result.setExtractedText(extractedText);
            result.setSuccess(true);
            result.setParagraphs(splitIntoParagraphs(extractedText));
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
        List<String> paragraphs = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return paragraphs;
        }
        
        String[] lines = text.split("\n");
        StringBuilder currentParagraph = new StringBuilder();
        
        for (String line : lines) {
            String trimmedLine = line.trim();
            if (trimmedLine.isEmpty()) {
                if (currentParagraph.length() > 0) {
                    paragraphs.add(currentParagraph.toString().trim());
                    currentParagraph = new StringBuilder();
                }
            } else {
                currentParagraph.append(line).append(" ");
            }
        }
        
        if (currentParagraph.length() > 0) {
            paragraphs.add(currentParagraph.toString().trim());
        }
        
        return paragraphs;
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
}

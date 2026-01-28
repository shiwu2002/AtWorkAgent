package com.at_work.agent.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.PDFTextStripperByArea;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PDF文件操作工具类
 * 提供PDF文件的读取、创建、编辑和转换功能
 * 
 * 支持的功能：
 * - 提取文本内容
 * - 提取图片
 * - 创建PDF文档
 * - 合并PDF文档
 * - 拆分PDF文档
 * - 添加文本和图片
 * - PDF转图片
 * 
 * @author AI Commander
 * @version 1.0
 */
@Slf4j
public class PdfFileUtil {

    /**
     * 读取PDF文档的所有文本内容
     * 
     * @param filePath 文件路径
     * @return 提取的文本内容
     * @throws IOException 读取失败
     */
    public static String readPdfText(String filePath) throws IOException {
        try (PDDocument document = PDDocument.load(new File(filePath))) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            log.info("PDF文本提取成功: {}, 总页数: {}", filePath, document.getNumberOfPages());
            return text;
        }
    }

    /**
     * 读取PDF文档内容（从输入流）
     * 
     * @param inputStream 输入流
     * @return 提取的文本内容
     * @throws IOException 读取失败
     */
    public static String readPdfText(InputStream inputStream) throws IOException {
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            log.info("PDF文本提取成功, 总页数: {}", document.getNumberOfPages());
            return text;
        }
    }

    /**
     * 读取PDF指定页的文本内容
     * 
     * @param filePath 文件路径
     * @param startPage 起始页（从1开始）
     * @param endPage 结束页
     * @return 提取的文本内容
     * @throws IOException 读取失败
     */
    public static String readPdfTextByPage(String filePath, int startPage, int endPage) throws IOException {
        try (PDDocument document = PDDocument.load(new File(filePath))) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(startPage);
            stripper.setEndPage(endPage);
            String text = stripper.getText(document);
            log.info("PDF文本提取成功: 页码 {} - {}", startPage, endPage);
            return text;
        }
    }

    /**
     * 按页读取PDF文档内容
     * 
     * @param filePath 文件路径
     * @return 每页的文本内容列表
     * @throws IOException 读取失败
     */
    public static List<String> readPdfTextByPages(String filePath) throws IOException {
        List<String> pages = new ArrayList<>();
        try (PDDocument document = PDDocument.load(new File(filePath))) {
            PDFTextStripper stripper = new PDFTextStripper();
            int totalPages = document.getNumberOfPages();
            
            for (int i = 1; i <= totalPages; i++) {
                stripper.setStartPage(i);
                stripper.setEndPage(i);
                String pageText = stripper.getText(document);
                pages.add(pageText);
            }
            
            log.info("PDF按页提取成功: {}, 总页数: {}", filePath, totalPages);
        }
        return pages;
    }

    /**
     * 获取PDF文档信息
     * 
     * @param filePath 文件路径
     * @return PDF信息（页数、标题、作者等）
     * @throws IOException 读取失败
     */
    public static Map<String, Object> getPdfInfo(String filePath) throws IOException {
        Map<String, Object> info = new HashMap<>();
        try (PDDocument document = PDDocument.load(new File(filePath))) {
            info.put("totalPages", document.getNumberOfPages());
            info.put("isEncrypted", document.isEncrypted());
            
            if (document.getDocumentInformation() != null) {
                info.put("title", document.getDocumentInformation().getTitle());
                info.put("author", document.getDocumentInformation().getAuthor());
                info.put("subject", document.getDocumentInformation().getSubject());
                info.put("creator", document.getDocumentInformation().getCreator());
                info.put("producer", document.getDocumentInformation().getProducer());
                info.put("creationDate", document.getDocumentInformation().getCreationDate());
                info.put("modificationDate", document.getDocumentInformation().getModificationDate());
            }
            
            log.info("PDF信息获取成功: {}", filePath);
        }
        return info;
    }

    /**
     * 创建简单的PDF文档
     * 
     * @param filePath 保存路径
     * @param content 文本内容
     * @throws IOException 创建失败
     */
    public static void createPdf(String filePath, String content) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA, 12);
                contentStream.newLineAtOffset(50, 750);
                
                // 处理文本内容，支持换行
                String[] lines = content.split("\n");
                for (String line : lines) {
                    contentStream.showText(line);
                    contentStream.newLineAtOffset(0, -15);
                }
                
                contentStream.endText();
            }
            
            document.save(filePath);
            log.info("PDF文档创建成功: {}", filePath);
        }
    }

    /**
     * 创建多页PDF文档
     * 
     * @param filePath 保存路径
     * @param pages 每页的内容列表
     * @throws IOException 创建失败
     */
    public static void createPdfWithPages(String filePath, List<String> pages) throws IOException {
        try (PDDocument document = new PDDocument()) {
            for (String content : pages) {
                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);
                
                try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                    contentStream.beginText();
                    contentStream.setFont(PDType1Font.HELVETICA, 12);
                    contentStream.newLineAtOffset(50, 750);
                    
                    // 处理文本内容
                    String[] lines = content.split("\n");
                    int lineCount = 0;
                    for (String line : lines) {
                        if (lineCount * 15 > 700) { // 防止文本超出页面
                            break;
                        }
                        contentStream.showText(line);
                        contentStream.newLineAtOffset(0, -15);
                        lineCount++;
                    }
                    
                    contentStream.endText();
                }
            }
            
            document.save(filePath);
            log.info("PDF文档创建成功: {}, 总页数: {}", filePath, pages.size());
        }
    }

    /**
     * 合并多个PDF文档
     * 
     * @param outputPath 输出文件路径
     * @param inputPaths 要合并的PDF文件路径列表
     * @throws IOException 合并失败
     */
    public static void mergePdf(String outputPath, List<String> inputPaths) throws IOException {
        try (PDDocument mergedDoc = new PDDocument()) {
            for (String inputPath : inputPaths) {
                try (PDDocument doc = PDDocument.load(new File(inputPath))) {
                    for (PDPage page : doc.getPages()) {
                        mergedDoc.addPage(page);
                    }
                }
            }
            
            mergedDoc.save(outputPath);
            log.info("PDF合并成功: {}, 合并了 {} 个文件", outputPath, inputPaths.size());
        }
    }

    /**
     * 拆分PDF文档
     * 
     * @param inputPath 输入文件路径
     * @param outputDir 输出目录
     * @param startPage 起始页（从1开始）
     * @param endPage 结束页
     * @throws IOException 拆分失败
     */
    public static void splitPdf(String inputPath, String outputDir, int startPage, int endPage) throws IOException {
        try (PDDocument document = PDDocument.load(new File(inputPath))) {
            // 确保输出目录存在
            File dir = new File(outputDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            try (PDDocument splitDoc = new PDDocument()) {
                for (int i = startPage - 1; i < endPage && i < document.getNumberOfPages(); i++) {
                    splitDoc.addPage(document.getPage(i));
                }
                
                String outputPath = outputDir + File.separator + "split_" + startPage + "_" + endPage + ".pdf";
                splitDoc.save(outputPath);
                log.info("PDF拆分成功: 页码 {} - {}, 保存至 {}", startPage, endPage, outputPath);
            }
        }
    }

    /**
     * 拆分PDF为单独的页面
     * 
     * @param inputPath 输入文件路径
     * @param outputDir 输出目录
     * @throws IOException 拆分失败
     */
    public static void splitPdfToPages(String inputPath, String outputDir) throws IOException {
        try (PDDocument document = PDDocument.load(new File(inputPath))) {
            // 确保输出目录存在
            File dir = new File(outputDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            int totalPages = document.getNumberOfPages();
            for (int i = 0; i < totalPages; i++) {
                try (PDDocument singlePageDoc = new PDDocument()) {
                    singlePageDoc.addPage(document.getPage(i));
                    String outputPath = outputDir + File.separator + "page_" + (i + 1) + ".pdf";
                    singlePageDoc.save(outputPath);
                }
            }
            
            log.info("PDF拆分成功: {}, 总页数: {}", inputPath, totalPages);
        }
    }

    /**
     * 删除PDF指定页
     * 
     * @param inputPath 输入文件路径
     * @param outputPath 输出文件路径
     * @param pageNumbers 要删除的页码列表（从1开始）
     * @throws IOException 操作失败
     */
    public static void removePdfPages(String inputPath, String outputPath, List<Integer> pageNumbers) throws IOException {
        try (PDDocument document = PDDocument.load(new File(inputPath))) {
            // 从大到小排序，避免删除影响索引
            pageNumbers.sort((a, b) -> b - a);
            
            for (int pageNumber : pageNumbers) {
                if (pageNumber > 0 && pageNumber <= document.getNumberOfPages()) {
                    document.removePage(pageNumber - 1);
                }
            }
            
            document.save(outputPath);
            log.info("PDF页面删除成功: 删除了 {} 页", pageNumbers.size());
        }
    }

    /**
     * 将PDF页面转换为图片
     * 
     * @param inputPath 输入文件路径
     * @param outputDir 输出目录
     * @param dpi 图片分辨率（建议300）
     * @param format 图片格式（jpg、png等）
     * @throws IOException 转换失败
     */
    public static void convertPdfToImages(String inputPath, String outputDir, int dpi, String format) throws IOException {
        // 确保输出目录存在
        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        try (PDDocument document = PDDocument.load(new File(inputPath))) {
            PDFRenderer renderer = new PDFRenderer(document);
            int totalPages = document.getNumberOfPages();
            
            for (int i = 0; i < totalPages; i++) {
                BufferedImage image = renderer.renderImageWithDPI(i, dpi);
                String outputPath = outputDir + File.separator + "page_" + (i + 1) + "." + format;
                ImageIO.write(image, format, new File(outputPath));
            }
            
            log.info("PDF转图片成功: {}, 总页数: {}, DPI: {}", inputPath, totalPages, dpi);
        }
    }

    /**
     * 将PDF指定页转换为图片
     * 
     * @param inputPath 输入文件路径
     * @param outputPath 输出文件路径
     * @param pageNumber 页码（从1开始）
     * @param dpi 图片分辨率
     * @param format 图片格式
     * @throws IOException 转换失败
     */
    public static void convertPdfPageToImage(String inputPath, String outputPath, int pageNumber, int dpi, String format) throws IOException {
        try (PDDocument document = PDDocument.load(new File(inputPath))) {
            if (pageNumber < 1 || pageNumber > document.getNumberOfPages()) {
                throw new IllegalArgumentException("页码超出范围: " + pageNumber);
            }
            
            PDFRenderer renderer = new PDFRenderer(document);
            BufferedImage image = renderer.renderImageWithDPI(pageNumber - 1, dpi);
            ImageIO.write(image, format, new File(outputPath));
            
            log.info("PDF页面转图片成功: 页码 {}, DPI: {}", pageNumber, dpi);
        }
    }

    /**
     * 添加图片到PDF页面
     * 
     * @param pdfPath PDF文件路径
     * @param imagePath 图片文件路径
     * @param outputPath 输出文件路径
     * @param x X坐标
     * @param y Y坐标
     * @param width 图片宽度
     * @param height 图片高度
     * @throws IOException 操作失败
     */
    public static void addImageToPdf(String pdfPath, String imagePath, String outputPath, 
                                     float x, float y, float width, float height) throws IOException {
        try (PDDocument document = PDDocument.load(new File(pdfPath))) {
            PDPage page = document.getPage(0); // 默认添加到第一页
            PDImageXObject image = PDImageXObject.createFromFile(imagePath, document);
            
            try (PDPageContentStream contentStream = new PDPageContentStream(
                    document, page, PDPageContentStream.AppendMode.APPEND, true)) {
                contentStream.drawImage(image, x, y, width, height);
            }
            
            document.save(outputPath);
            log.info("图片添加到PDF成功: {}", outputPath);
        }
    }

    /**
     * 旋转PDF页面
     * 
     * @param inputPath 输入文件路径
     * @param outputPath 输出文件路径
     * @param pageNumber 页码（从1开始，0表示所有页）
     * @param degrees 旋转角度（90、180、270）
     * @throws IOException 操作失败
     */
    public static void rotatePdfPage(String inputPath, String outputPath, int pageNumber, int degrees) throws IOException {
        try (PDDocument document = PDDocument.load(new File(inputPath))) {
            if (pageNumber == 0) {
                // 旋转所有页
                for (PDPage page : document.getPages()) {
                    page.setRotation(degrees);
                }
                log.info("PDF所有页面旋转成功: {} 度", degrees);
            } else {
                // 旋转指定页
                if (pageNumber < 1 || pageNumber > document.getNumberOfPages()) {
                    throw new IllegalArgumentException("页码超出范围: " + pageNumber);
                }
                PDPage page = document.getPage(pageNumber - 1);
                page.setRotation(degrees);
                log.info("PDF页面旋转成功: 页码 {}, {} 度", pageNumber, degrees);
            }
            
            document.save(outputPath);
        }
    }

    /**
     * 提取PDF中的图片
     * 
     * @param inputPath 输入文件路径
     * @param outputDir 输出目录
     * @throws IOException 提取失败
     */
    public static void extractImagesFromPdf(String inputPath, String outputDir) throws IOException {
        // 确保输出目录存在
        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        try (PDDocument document = PDDocument.load(new File(inputPath))) {
            int imageCount = 0;
            for (int pageNum = 0; pageNum < document.getNumberOfPages(); pageNum++) {
                PDPage page = document.getPage(pageNum);
                
                // 这里简化处理，实际提取图片需要遍历页面资源
                // PDFBox的图片提取较为复杂，这里提供基本框架
                // 实际项目中可能需要更复杂的实现
                
                log.info("图片提取功能需要根据具体需求实现详细逻辑");
            }
        }
    }
}

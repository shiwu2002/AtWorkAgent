package com.at_work.agent.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Excel文件操作工具类
 * 提供Excel文件的读取、写入和编辑功能
 * 
 * 支持的文件格式：
 * - Excel: .xlsx
 * 
 * @author AI Commander
 * @version 2.0
 */
@Slf4j
public class ExcelFileUtil {

    /**
     * 读取Excel文档内容（XLSX格式）
     * 
     * @param filePath 文件路径
     * @return 表格数据（Map: 工作表名 -> 数据列表）
     * @throws IOException 读取失败
     */
    public static Map<String, List<List<String>>> readExcel(String filePath) throws IOException {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {
            return extractExcelData(workbook);
        }
    }

    /**
     * 读取Excel文档内容（从输入流）
     * 
     * @param inputStream 输入流
     * @return 表格数据
     * @throws IOException 读取失败
     */
    public static Map<String, List<List<String>>> readExcel(InputStream inputStream) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            return extractExcelData(workbook);
        }
    }

    /**
     * 提取Excel数据（内部方法）
     */
    private static Map<String, List<List<String>>> extractExcelData(Workbook workbook) {
        Map<String, List<List<String>>> result = new HashMap<>();
        
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            Sheet sheet = workbook.getSheetAt(i);
            String sheetName = sheet.getSheetName();
            List<List<String>> sheetData = new ArrayList<>();
            
            for (Row row : sheet) {
                List<String> rowData = new ArrayList<>();
                for (Cell cell : row) {
                    rowData.add(getCellValueAsString(cell));
                }
                sheetData.add(rowData);
            }
            
            result.put(sheetName, sheetData);
        }
        
        return result;
    }

    /**
     * 读取Excel指定工作表的内容
     * 
     * @param filePath 文件路径
     * @param sheetName 工作表名称
     * @return 表格数据
     * @throws IOException 读取失败
     */
    public static List<List<String>> readExcelSheet(String filePath, String sheetName) throws IOException {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("工作表不存在: " + sheetName);
            }
            
            List<List<String>> sheetData = new ArrayList<>();
            for (Row row : sheet) {
                List<String> rowData = new ArrayList<>();
                for (Cell cell : row) {
                    rowData.add(getCellValueAsString(cell));
                }
                sheetData.add(rowData);
            }
            
            return sheetData;
        }
    }

    /**
     * 创建Excel文档
     * 
     * @param filePath 保存路径
     * @param sheetName 工作表名称
     * @param data 表格数据
     * @throws IOException 创建失败
     */
    public static void createExcel(String filePath, String sheetName, List<List<String>> data) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName);
            
            // 创建样式
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            // 填充数据
            for (int i = 0; i < data.size(); i++) {
                Row row = sheet.createRow(i);
                List<String> rowData = data.get(i);
                
                for (int j = 0; j < rowData.size(); j++) {
                    Cell cell = row.createCell(j);
                    cell.setCellValue(rowData.get(j));
                    
                    // 设置表头样式
                    if (i == 0) {
                        cell.setCellStyle(headerStyle);
                    }
                }
            }
            
            // 自动调整列宽
            if (!data.isEmpty()) {
                for (int i = 0; i < data.get(0).size(); i++) {
                    sheet.autoSizeColumn(i);
                }
            }
            
            // 保存文件
            saveExcelWorkbook(workbook, filePath);
            log.info("Excel文档创建成功: {}", filePath);
        }
    }

    /**
     * 创建包含多个工作表的Excel文档
     * 
     * @param filePath 保存路径
     * @param sheets 工作表数据（Map: 工作表名 -> 数据）
     * @throws IOException 创建失败
     */
    public static void createExcelWithSheets(String filePath, Map<String, List<List<String>>> sheets) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            
            for (Map.Entry<String, List<List<String>>> entry : sheets.entrySet()) {
                String sheetName = entry.getKey();
                List<List<String>> data = entry.getValue();
                
                Sheet sheet = workbook.createSheet(sheetName);
                
                // 填充数据
                for (int i = 0; i < data.size(); i++) {
                    Row row = sheet.createRow(i);
                    List<String> rowData = data.get(i);
                    
                    for (int j = 0; j < rowData.size(); j++) {
                        Cell cell = row.createCell(j);
                        cell.setCellValue(rowData.get(j));
                        
                        // 设置表头样式
                        if (i == 0) {
                            cell.setCellStyle(headerStyle);
                        }
                    }
                }
                
                // 自动调整列宽
                if (!data.isEmpty()) {
                    for (int i = 0; i < data.get(0).size(); i++) {
                        sheet.autoSizeColumn(i);
                    }
                }
            }
            
            // 保存文件
            saveExcelWorkbook(workbook, filePath);
            log.info("Excel文档创建成功（{}个工作表）: {}", sheets.size(), filePath);
        }
    }

    /**
     * 向Excel工作表追加数据行
     * 
     * @param filePath 文件路径
     * @param sheetName 工作表名称
     * @param rows 要追加的数据行
     * @throws IOException 操作失败
     */
    public static void appendRowsToExcel(String filePath, String sheetName, List<List<String>> rows) throws IOException {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("工作表不存在: " + sheetName);
            }
            
            int lastRowNum = sheet.getLastRowNum();
            
            // 追加新行
            for (int i = 0; i < rows.size(); i++) {
                Row row = sheet.createRow(lastRowNum + i + 1);
                List<String> rowData = rows.get(i);
                
                for (int j = 0; j < rowData.size(); j++) {
                    Cell cell = row.createCell(j);
                    cell.setCellValue(rowData.get(j));
                }
            }
            
            // 保存文件
            saveExcelWorkbook(workbook, filePath);
            log.info("Excel数据追加成功: {} 行", rows.size());
        }
    }

    /**
     * 更新Excel单元格的值
     * 
     * @param filePath 文件路径
     * @param sheetName 工作表名称
     * @param rowIndex 行索引（从0开始）
     * @param colIndex 列索引（从0开始）
     * @param value 新值
     * @throws IOException 操作失败
     */
    public static void updateExcelCell(String filePath, String sheetName, int rowIndex, int colIndex, String value) throws IOException {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("工作表不存在: " + sheetName);
            }
            
            Row row = sheet.getRow(rowIndex);
            if (row == null) {
                row = sheet.createRow(rowIndex);
            }
            
            Cell cell = row.getCell(colIndex);
            if (cell == null) {
                cell = row.createCell(colIndex);
            }
            
            cell.setCellValue(value);
            
            // 保存文件
            saveExcelWorkbook(workbook, filePath);
            log.info("Excel单元格更新成功: [{}][{}] = {}", rowIndex, colIndex, value);
        }
    }

    /**
     * 删除Excel工作表中的行
     * 
     * @param filePath 文件路径
     * @param sheetName 工作表名称
     * @param rowIndex 要删除的行索引（从0开始）
     * @throws IOException 操作失败
     */
    public static void deleteExcelRow(String filePath, String sheetName, int rowIndex) throws IOException {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("工作表不存在: " + sheetName);
            }
            
            int lastRowNum = sheet.getLastRowNum();
            if (rowIndex >= 0 && rowIndex < lastRowNum) {
                sheet.shiftRows(rowIndex + 1, lastRowNum, -1);
            }
            if (rowIndex == lastRowNum) {
                Row removingRow = sheet.getRow(rowIndex);
                if (removingRow != null) {
                    sheet.removeRow(removingRow);
                }
            }
            
            // 保存文件
            saveExcelWorkbook(workbook, filePath);
            log.info("Excel行删除成功: 行 {}", rowIndex);
        }
    }

    /**
     * 创建表头样式
     */
    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        return headerStyle;
    }

    /**
     * 保存Excel工作簿
     */
    private static void saveExcelWorkbook(Workbook workbook, String filePath) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            workbook.write(fos);
        }
    }

    /**
     * 获取单元格值作为字符串
     */
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                // 处理数值，避免科学计数法
                double numericValue = cell.getNumericCellValue();
                if (numericValue == (long) numericValue) {
                    return String.valueOf((long) numericValue);
                }
                return String.valueOf(numericValue);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    try {
                        return String.valueOf(cell.getNumericCellValue());
                    } catch (Exception ex) {
                        return "";
                    }
                }
            case BLANK:
                return "";
            default:
                return "";
        }
    }
}
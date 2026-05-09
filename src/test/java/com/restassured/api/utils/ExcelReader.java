package com.restassured.api.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.InputStream;
import java.util.*;

public final class ExcelReader {
    private ExcelReader() {}

    public static List<Map<String, String>> readSheet(String resourcePath, String sheetName) {
        try (InputStream inputStream = ExcelReader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IllegalArgumentException("Resource not found: " + resourcePath);
            }
            try (Workbook workbook = new XSSFWorkbook(inputStream)) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) {
                    throw new IllegalArgumentException("Sheet not found: " + sheetName);
                }
                DataFormatter formatter = new DataFormatter();
                Row headerRow = sheet.getRow(0);
                List<String> headers = new ArrayList<>();
                for (Cell cell : headerRow) {
                    headers.add(formatter.formatCellValue(cell).trim());
                }

                List<Map<String, String>> rows = new ArrayList<>();
                for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                    Row currentRow = sheet.getRow(rowIndex);
                    if (currentRow == null) continue;

                    Map<String, String> rowData = new LinkedHashMap<>();
                    boolean hasData = false;
                    for (int colIndex = 0; colIndex < headers.size(); colIndex++) {
                        String value = formatter.formatCellValue(currentRow.getCell(colIndex)).trim();
                        if (!value.isEmpty()) hasData = true;
                        rowData.put(headers.get(colIndex), value);
                    }
                    if (hasData) rows.add(rowData);
                }
                return rows;
            }
        } catch (Exception exception) {
            throw new RuntimeException("Failed to read Excel data from " + resourcePath, exception);
        }
    }
}

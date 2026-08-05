package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

@Component
public class ExcelApplicationHandler implements ApplicationHandler {

    @Override
    public boolean canHandle(String fileExtension) {
        return "xls".equalsIgnoreCase(fileExtension) || "xlsx".equalsIgnoreCase(fileExtension);
    }

    @Override
    public String parse(InputStream inputStream) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                sb.append("Sheet: ").append(sheet.getSheetName()).append("\n");
                for (Row row : sheet) {
                    for (Cell cell : row) {
                        switch (cell.getCellType()) {
                            case STRING -> sb.append(cell.getStringCellValue()).append("\t");
                            case NUMERIC -> sb.append(cell.getNumericCellValue()).append("\t");
                            case BOOLEAN -> sb.append(cell.getBooleanCellValue()).append("\t");
                            default -> sb.append("").append("\t");
                        }
                    }
                    sb.append("\n");
                }
            }
        }
        return sb.toString();
    }

    @Override
    public void processFile(File file, Document document) throws Exception {
        try (InputStream is = new FileInputStream(file)) {
            String content = parse(is);
            document.setFileType("Excel");
            document.setDescription(content.length() > 500 ? content.substring(0, 500) + "..." : content);
        }
    }
}

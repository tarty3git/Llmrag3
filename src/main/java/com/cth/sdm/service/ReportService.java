package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Table;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class ReportService {

    @Autowired
    private DocumentService documentService;

    public byte[] generateExcelReport() throws IOException {
        List<Document> documents = documentService.getAllDocuments();
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Approvals Report");

            // Header Row
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Document ID");
            headerRow.createCell(1).setCellValue("Title");
            headerRow.createCell(2).setCellValue("Phase");
            headerRow.createCell(3).setCellValue("Version");
            headerRow.createCell(4).setCellValue("Document Code");
            headerRow.createCell(5).setCellValue("Status");
            headerRow.createCell(6).setCellValue("Maker");
            headerRow.createCell(7).setCellValue("Checker / Approver");
            headerRow.createCell(8).setCellValue("Comments");

            int rowIdx = 1;
            for (Document doc : documents) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(doc.getDocumentId());
                row.createCell(1).setCellValue(doc.getTitle());
                row.createCell(2).setCellValue("Phase " + doc.getPhaseNumber());
                row.createCell(3).setCellValue(doc.getVersionNumber());
                row.createCell(4).setCellValue(doc.getDocumentCode());
                row.createCell(5).setCellValue(doc.getStatus());
                row.createCell(6).setCellValue(doc.getMakerUsername() != null ? doc.getMakerUsername() : "N/A");
                row.createCell(7).setCellValue(doc.getCheckerUsername() != null ? doc.getCheckerUsername() : "N/A");
                row.createCell(8).setCellValue(doc.getCheckerComments() != null ? doc.getCheckerComments() : "");
            }

            for (int i = 0; i < 9; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            workbook.write(bos);
            return bos.toByteArray();
        }
    }

    public byte[] generatePdfReport() throws DocumentException, IOException {
        List<Document> documents = documentService.getAllDocuments();
        com.lowagie.text.Document pdfDoc = new com.lowagie.text.Document();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        PdfWriter.getInstance(pdfDoc, bos);

        pdfDoc.open();

        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
        Font bodyFont = new Font(Font.HELVETICA, 10, Font.NORMAL);

        pdfDoc.add(new Paragraph("Software Development Document Environment", titleFont));
        pdfDoc.add(new Paragraph("Approver & Checker Status Report\n\n", bodyFont));

        Table table = new Table(5);
        table.setPadding(3);
        table.addCell("Doc ID");
        table.addCell("Title");
        table.addCell("Status");
        table.addCell("Maker");
        table.addCell("Approver");

        for (Document doc : documents) {
            table.addCell(doc.getDocumentId());
            table.addCell(doc.getTitle());
            table.addCell(doc.getStatus());
            table.addCell(doc.getMakerUsername() != null ? doc.getMakerUsername() : "N/A");
            table.addCell(doc.getCheckerUsername() != null ? doc.getCheckerUsername() : "N/A");
        }

        pdfDoc.add(table);
        pdfDoc.close();

        return bos.toByteArray();
    }
}

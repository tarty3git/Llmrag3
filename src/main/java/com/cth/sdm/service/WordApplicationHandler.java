package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

@Component
public class WordApplicationHandler implements ApplicationHandler {

    @Override
    public boolean canHandle(String fileExtension) {
        return "doc".equalsIgnoreCase(fileExtension) || "docx".equalsIgnoreCase(fileExtension);
    }

    @Override
    public String parse(InputStream inputStream) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (XWPFDocument doc = new XWPFDocument(inputStream)) {
            for (XWPFParagraph para : doc.getParagraphs()) {
                sb.append(para.getText()).append("\n");
            }
        }
        return sb.toString();
    }

    @Override
    public void processFile(File file, Document document) throws Exception {
        try (InputStream is = new FileInputStream(file)) {
            String content = parse(is);
            document.setFileType("Word");
            document.setDescription(content.length() > 500 ? content.substring(0, 500) + "..." : content);
        }
    }
}

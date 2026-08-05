package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import org.springframework.stereotype.Component;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

@Component
public class XmlApplicationHandler implements ApplicationHandler {

    @Override
    public boolean canHandle(String fileExtension) {
        return "xml".equalsIgnoreCase(fileExtension);
    }

    @Override
    public String parse(InputStream inputStream) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        org.w3c.dom.Document doc = builder.parse(inputStream);
        doc.getDocumentElement().normalize();
        return "XML Root Element: " + doc.getDocumentElement().getNodeName();
    }

    @Override
    public void processFile(File file, Document document) throws Exception {
        try (InputStream is = new FileInputStream(file)) {
            String content = parse(is);
            document.setFileType("XML");
            document.setDescription(content);
        }
    }
}

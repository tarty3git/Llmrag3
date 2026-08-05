package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

@Component
public class PowerPointApplicationHandler implements ApplicationHandler {

    @Override
    public boolean canHandle(String fileExtension) {
        return "ppt".equalsIgnoreCase(fileExtension) || "pptx".equalsIgnoreCase(fileExtension);
    }

    @Override
    public String parse(InputStream inputStream) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (XMLSlideShow ppt = new XMLSlideShow(inputStream)) {
            int slideIndex = 1;
            for (XSLFSlide slide : ppt.getSlides()) {
                sb.append("Slide ").append(slideIndex++).append(":\n");
                for (XSLFShape shape : slide.getShapes()) {
                    if (shape instanceof XSLFTextShape textShape) {
                        sb.append(textShape.getText()).append("\n");
                    }
                }
            }
        }
        return sb.toString();
    }

    @Override
    public void processFile(File file, Document document) throws Exception {
        try (InputStream is = new FileInputStream(file)) {
            String content = parse(is);
            document.setFileType("PowerPoint");
            document.setDescription(content.length() > 500 ? content.substring(0, 500) + "..." : content);
        }
    }
}

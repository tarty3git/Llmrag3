package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Component
public class GenericApplicationHandler implements ApplicationHandler {

    @Override
    public boolean canHandle(String fileExtension) {
        // Fallback for all other files
        return true;
    }

    @Override
    public String parse(InputStream inputStream) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            int count = 0;
            while ((line = reader.readLine()) != null && count < 100) {
                sb.append(line).append("\n");
                count++;
            }
        }
        return sb.toString();
    }

    @Override
    public void processFile(File file, Document document) throws Exception {
        try (InputStream is = new FileInputStream(file)) {
            String content = parse(is);
            document.setFileType("Generic Document");
            document.setDescription(content.length() > 500 ? content.substring(0, 500) + "..." : content);
        }
    }
}

package com.cth.sdm.service;

import com.cth.sdm.model.Document;

import java.io.File;
import java.io.InputStream;

public interface ApplicationHandler {
    boolean canHandle(String fileExtension);
    String parse(InputStream inputStream) throws Exception;
    void processFile(File file, Document document) throws Exception;
}

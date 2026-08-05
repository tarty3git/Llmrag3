package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Optional;

@Service
@EnableScheduling
public class DocumentWatcherService {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private AppConfigService configService;

    @Autowired
    private AuditTrailService auditTrailService;

    @Scheduled(fixedDelay = 10000) // Polls every 10 seconds or configurable interval
    public void pollDirectory() {
        String pollingFolderStr = configService.get("POLLING_FOLDER", "./polling_folder");
        File pollingFolder = new File(pollingFolderStr);

        if (!pollingFolder.exists()) {
            pollingFolder.mkdirs();
            return;
        }

        File[] files = pollingFolder.listFiles();
        if (files == null || files.length == 0) {
            return;
        }

        for (File file : files) {
            if (file.isFile() && !file.getName().startsWith(".")) {
                try {
                    // Try to match file name pattern: e.g. P101_myfile.xlsx
                    String fileName = file.getName();
                    String docId = null;

                    if (fileName.length() >= 4 && fileName.substring(0, 4).toUpperCase().matches("P\\d{3}")) {
                        docId = fileName.substring(0, 4).toUpperCase();
                    }

                    if (docId != null) {
                        try (InputStream is = new FileInputStream(file)) {
                            documentService.uploadDocument(docId, fileName, is, "SYSTEM_WATCHER");
                        }
                        // Delete original file from polling folder after pickup
                        file.delete();
                        auditTrailService.log("SYSTEM_WATCHER", "FILE_POLLING_PICKUP", "Successfully picked up and processed polling document: " + fileName);
                    } else {
                        // Move to error or ignore
                        auditTrailService.log("SYSTEM_WATCHER", "FILE_POLLING_ERROR", "Ignoring polled file because it did not match P[phase][sequence] (e.g., P101) pattern: " + fileName);
                        file.delete(); // clear out
                    }
                } catch (Exception e) {
                    auditTrailService.log("SYSTEM_WATCHER", "FILE_POLLING_FAILURE", "Failed to process polled document " + file.getName() + ": " + e.getMessage());
                    file.delete(); // delete anyway to avoid infinite loop
                }
            }
        }
    }
}

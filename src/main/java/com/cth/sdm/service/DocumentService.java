package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import com.cth.sdm.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class DocumentService {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private List<ApplicationHandler> applicationHandlers;

    @Autowired
    private AppConfigService configService;

    @Autowired
    private AuditTrailService auditTrailService;

    // Phases list with the predefined deliverables shown in excel
    private static final Map<Integer, List<String>> PHASE_DELIVERABLES = new LinkedHashMap<>();

    static {
        PHASE_DELIVERABLES.put(1, Arrays.asList("Project Charter", "Feasibility Study", "Business Case"));
        PHASE_DELIVERABLES.put(2, Arrays.asList("Requirement Specification Document", "Use Case Document", "System Architecture Document"));
        PHASE_DELIVERABLES.put(3, Arrays.asList("High Level Design", "Low Level Design", "Database Schema Design"));
        PHASE_DELIVERABLES.put(4, Arrays.asList("Source Code Delivery", "Unit Test Plan", "Build Walkthrough Instructions"));
        PHASE_DELIVERABLES.put(5, Arrays.asList("System Integration Test Report", "User Acceptance Test Plan", "UAT Signoff"));
        PHASE_DELIVERABLES.put(6, Arrays.asList("Deployment Plan", "User Manual / Walkthrough", "Operations Support Guide"));
        PHASE_DELIVERABLES.put(7, Arrays.asList("Post Implementation Review", "Project Sign-off", "Lessons Learned Report"));
    }

    public List<Document> initializePhaseDocuments() {
        String appCode = configService.get("DEFAULT_APP_CODE", "SDM");
        List<Document> created = new ArrayList<>();

        for (Map.Entry<Integer, List<String>> entry : PHASE_DELIVERABLES.entrySet()) {
            int phase = entry.getKey();
            List<String> docs = entry.getValue();
            for (int i = 0; i < docs.size(); i++) {
                String title = docs.get(i);
                String docId = "P" + phase + String.format("%02d", i + 1); // e.g. P101, P201, P202
                String docCode = appCode + "-" + docId;

                if (documentRepository.findByDocumentId(docId).isEmpty()) {
                    Document document = new Document();
                    document.setDocumentId(docId);
                    document.setTitle(title);
                    document.setPhaseNumber(phase);
                    document.setAppCode(appCode);
                    document.setDocumentCode(docCode);
                    document.setVersionNumber("1.0");
                    document.setStatus("PENDING_SUBMISSION");
                    document.setDescription("Predefined deliverable document for " + title);
                    created.add(documentRepository.save(document));
                }
            }
        }
        return created;
    }

    public Document uploadDocument(String documentId, String fileName, InputStream fileStream, String makerUsername) throws Exception {
        Optional<Document> docOpt = documentRepository.findByDocumentId(documentId);
        if (docOpt.isEmpty()) {
            throw new IllegalArgumentException("Document template ID not found: " + documentId);
        }

        Document doc = docOpt.get();

        // Save the file in a local storage directory
        String uploadDirStr = "./uploaded_documents";
        File uploadDir = new File(uploadDirStr);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        File targetFile = new File(uploadDir, System.currentTimeMillis() + "_" + fileName);
        try (FileOutputStream fos = new FileOutputStream(targetFile)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fileStream.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }

        doc.setFilePath(targetFile.getAbsolutePath());
        doc.setFileName(fileName);
        doc.setMakerUsername(makerUsername);
        doc.setSubmittedAt(LocalDateTime.now());
        doc.setStatus("PENDING_APPROVAL");

        // Parse file dynamically using appropriate application handlers
        String extension = getFileExtension(fileName);
        ApplicationHandler selectedHandler = null;

        // Try handlers in order, find the best fit, fallback to Generic last
        for (ApplicationHandler handler : applicationHandlers) {
            if (!(handler instanceof GenericApplicationHandler) && handler.canHandle(extension)) {
                selectedHandler = handler;
                break;
            }
        }

        if (selectedHandler == null) {
            // Find generic handler
            for (ApplicationHandler handler : applicationHandlers) {
                if (handler instanceof GenericApplicationHandler) {
                    selectedHandler = handler;
                    break;
                }
            }
        }

        if (selectedHandler != null) {
            selectedHandler.processFile(targetFile, doc);
        }

        Document saved = documentRepository.save(doc);

        // Simulated SMS/Email Notification alert
        boolean notifyApprovers = configService.getBoolean("NOTIFY_APPROVERS_ENABLED", false);
        String notifyMsg = "";
        if (notifyApprovers) {
            notifyMsg = " [Notification Simulated: Sent SMS and Email alerts to Checkers/Approvers successfully]";
        }

        auditTrailService.log(makerUsername, "DOCUMENT_SUBMISSION", "Submitted document " + doc.getDocumentCode() + " (" + fileName + ")." + notifyMsg);
        return saved;
    }

    public Document approveDocument(String documentId, String checkerUsername, String comments) {
        Document doc = documentRepository.findByDocumentId(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found: " + documentId));

        doc.setStatus("APPROVED");
        doc.setCheckerUsername(checkerUsername);
        doc.setCheckerComments(comments);
        doc.setApprovedAt(LocalDateTime.now());

        Document saved = documentRepository.save(doc);
        auditTrailService.log(checkerUsername, "DOCUMENT_APPROVAL", "Approved document " + doc.getDocumentCode() + " with comments: " + comments);
        return saved;
    }

    public Document rejectDocument(String documentId, String checkerUsername, String comments) {
        Document doc = documentRepository.findByDocumentId(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found: " + documentId));

        doc.setStatus("REJECTED");
        doc.setCheckerUsername(checkerUsername);
        doc.setCheckerComments(comments);

        Document saved = documentRepository.save(doc);
        auditTrailService.log(checkerUsername, "DOCUMENT_REJECTION", "Rejected document " + doc.getDocumentCode() + " with comments: " + comments);
        return saved;
    }

    public List<Document> getAllDocuments() {
        // Run init if DB is empty
        if (documentRepository.count() == 0) {
            initializePhaseDocuments();
        }
        return documentRepository.findAll();
    }

    public List<Document> getDocumentsByPhase(int phaseNumber) {
        return documentRepository.findAllByPhaseNumber(phaseNumber);
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }
}

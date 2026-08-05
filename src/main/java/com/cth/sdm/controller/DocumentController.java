package com.cth.sdm.controller;

import com.cth.sdm.model.Document;
import com.cth.sdm.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @GetMapping
    public ResponseEntity<List<Document>> getAllDocuments() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    @GetMapping("/phase/{phaseNumber}")
    public ResponseEntity<List<Document>> getByPhase(@PathVariable int phaseNumber) {
        return ResponseEntity.ok(documentService.getDocumentsByPhase(phaseNumber));
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(
            @RequestParam("documentId") String documentId,
            @RequestParam("makerUsername") String makerUsername,
            @RequestParam("file") MultipartFile file) {
        try {
            Document doc = documentService.uploadDocument(documentId, file.getOriginalFilename(), file.getInputStream(), makerUsername);
            return ResponseEntity.ok(doc);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/approve")
    public ResponseEntity<?> approve(
            @RequestParam("documentId") String documentId,
            @RequestParam("checkerUsername") String checkerUsername,
            @RequestParam(value = "comments", defaultValue = "") String comments) {
        try {
            Document doc = documentService.approveDocument(documentId, checkerUsername, comments);
            return ResponseEntity.ok(doc);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/reject")
    public ResponseEntity<?> reject(
            @RequestParam("documentId") String documentId,
            @RequestParam("checkerUsername") String checkerUsername,
            @RequestParam(value = "comments", defaultValue = "") String comments) {
        try {
            Document doc = documentService.rejectDocument(documentId, checkerUsername, comments);
            return ResponseEntity.ok(doc);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}

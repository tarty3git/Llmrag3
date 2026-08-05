package com.cth.sdm.controller;

import com.cth.sdm.model.AuditTrail;
import com.cth.sdm.service.AuditTrailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audits")
public class AuditTrailController {

    @Autowired
    private AuditTrailService auditTrailService;

    @GetMapping
    public ResponseEntity<List<AuditTrail>> getAuditTrails() {
        return ResponseEntity.ok(auditTrailService.getAuditTrails());
    }
}

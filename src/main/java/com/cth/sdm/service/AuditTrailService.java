package com.cth.sdm.service;

import com.cth.sdm.model.AuditTrail;
import com.cth.sdm.repository.AuditTrailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditTrailService {

    @Autowired
    private AuditTrailRepository auditTrailRepository;

    public void log(String username, String action, String details) {
        AuditTrail audit = new AuditTrail(username, action, details);
        auditTrailRepository.save(audit);
    }

    public List<AuditTrail> getAuditTrails() {
        return auditTrailRepository.findAllByOrderByTimestampDesc();
    }
}

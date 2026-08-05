package com.cth.sdm.controller;

import com.cth.sdm.service.AppConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/configs")
public class AppConfigController {

    @Autowired
    private AppConfigService configService;

    @GetMapping
    public ResponseEntity<Map<String, String>> getAllConfigs() {
        return ResponseEntity.ok(configService.getAllConfigs());
    }

    @PostMapping
    public ResponseEntity<?> updateConfigs(@RequestBody Map<String, String> updates) {
        configService.saveAllConfigs(updates);
        return ResponseEntity.ok(Map.of("message", "Configurations updated successfully."));
    }
}

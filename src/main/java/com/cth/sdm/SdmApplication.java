package com.cth.sdm;

import com.cth.sdm.service.AppUserService;
import com.cth.sdm.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SdmApplication {

    public static void main(String[] args) {
        SpringApplication.run(SdmApplication.class, args);
    }

    @Bean
    public CommandLineRunner initData(AppUserService userService, DocumentService documentService) {
        return args -> {
            // Seed sample users if empty
            if (userService.getAllUsers().isEmpty()) {
                userService.register("admin", "admin123", "System Administrator", "ADMIN", false);
                userService.register("maker", "maker123", "Document Maker", "MAKER", false);
                userService.register("checker", "checker123", "Document Checker", "CHECKER", false);
            }

            // Seed sample document deliverables templates if empty
            documentService.initializePhaseDocuments();
        };
    }
}

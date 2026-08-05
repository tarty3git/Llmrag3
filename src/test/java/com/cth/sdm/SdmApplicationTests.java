package com.cth.sdm;

import com.cth.sdm.model.AppUser;
import com.cth.sdm.model.Document;
import com.cth.sdm.service.AppConfigService;
import com.cth.sdm.service.AppUserService;
import com.cth.sdm.service.DocumentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.ByteArrayInputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SdmApplicationTests {

    @Autowired
    private AppUserService userService;

    @Autowired
    private AppConfigService configService;

    @Autowired
    private DocumentService documentService;

    @BeforeEach
    void setUp() {
        // Seed configs if not present in test memory DB
        if (configService.getAllConfigs().isEmpty()) {
            configService.set("APPLICATION_NAME", "Software Development Document Environment", "The display name");
            configService.set("DEFAULT_APP_CODE", "SDM", "App code");
        }
    }

    @Test
    void contextLoads() {
        assertNotNull(userService);
        assertNotNull(configService);
        assertNotNull(documentService);
    }

    @Test
    void testAppConfigRetrieval() {
        String appName = configService.get("APPLICATION_NAME", "Default App Name");
        assertEquals("Software Development Document Environment", appName);

        configService.set("TEST_KEY", "TestValue", "Test description");
        assertEquals("TestValue", configService.get("TEST_KEY", ""));
    }

    @Test
    void testUserMaintenanceFlow() {
        String username = "testuser_" + System.currentTimeMillis();
        AppUser registered = userService.register(username, "testpass", "Test User Details", "MAKER", false);

        assertNotNull(registered);
        assertEquals(username, registered.getUsername());
        assertFalse(registered.isLocked());

        boolean authSuccess = userService.authenticate(username, "testpass");
        assertTrue(authSuccess);

        boolean authFailed = userService.authenticate(username, "wrongpass");
        assertFalse(authFailed);

        userService.lockUser(username);
        boolean authLocked = userService.authenticate(username, "testpass");
        assertFalse(authLocked);

        userService.unlockUser(username);
        boolean authUnlocked = userService.authenticate(username, "testpass");
        assertTrue(authUnlocked);
    }

    @Test
    void testMakerCheckerWorkflow() throws Exception {
        List<Document> documents = documentService.getAllDocuments();
        assertFalse(documents.isEmpty());

        String targetDocId = "P101";
        Document target = documents.stream()
                .filter(d -> d.getDocumentId().equals(targetDocId))
                .findFirst()
                .orElseThrow();

        // Simulate Maker uploading deliverable file
        String simulatedExcelText = "This is a project charter deliverable template text mock details.";
        ByteArrayInputStream is = new ByteArrayInputStream(simulatedExcelText.getBytes());
        Document submitted = documentService.uploadDocument(targetDocId, "P101_project_charter.txt", is, "maker");

        assertNotNull(submitted);
        assertEquals("PENDING_APPROVAL", submitted.getStatus());
        assertEquals("maker", submitted.getMakerUsername());

        // Simulate Checker approving deliverable
        Document approved = documentService.approveDocument(targetDocId, "checker", "Looks complete and valid.");
        assertEquals("APPROVED", approved.getStatus());
        assertEquals("checker", approved.getCheckerUsername());
        assertEquals("Looks complete and valid.", approved.getCheckerComments());
    }
}

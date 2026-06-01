package ru.netology.logger;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TransferLoggerTest {

    @TempDir
    Path tempDir;

    @Test
    void logTransfer_CreatesLogEntry() throws IOException {
        Path logFile = tempDir.resolve("test.log");
        TransferLogger logger = new TransferLogger(logFile.toString());

        logger.logTransfer(
                "1234567890123456",
                "6543210987654321",
                new BigDecimal("100.00"),
                new BigDecimal("1.00"),
                "SUCCESS",
                "test-id"
        );

        String content = Files.readString(logFile);
        assertTrue(content.contains("From: 123456******3456"));
        assertTrue(content.contains("To: 654321******4321"));
        assertTrue(content.contains("Amount: 100.00"));
        assertTrue(content.contains("Commission: 1.00"));
        assertTrue(content.contains("Result: SUCCESS"));
    }

    @Test
    void logError_CreatesErrorEntry() throws IOException {
        Path logFile = tempDir.resolve("test.log");
        TransferLogger logger = new TransferLogger(logFile.toString());

        logger.logError("test-id", "Test error message");

        String content = Files.readString(logFile);
        assertTrue(content.contains("ERROR"));
        assertTrue(content.contains("OperationId: test-id"));
        assertTrue(content.contains("Test error message"));
    }

    @Test
    void maskCardNumber_ValidCard() {
        TransferLogger logger = new TransferLogger("test.log");
        String masked = ReflectionTestUtils.invokeMethod(logger, "maskCardNumber", "1234567890123456");
        assertEquals("123456******3456", masked);
    }

    @Test
    void maskCardNumber_ShortCard() {
        TransferLogger logger = new TransferLogger("test.log");
        String masked = ReflectionTestUtils.invokeMethod(logger, "maskCardNumber", "1234");
        assertEquals("1234", masked);
    }

    @Test
    void maskCardNumber_NullCard() {
        TransferLogger logger = new TransferLogger("test.log");
        String masked = ReflectionTestUtils.invokeMethod(logger, "maskCardNumber", null);
        assertNull(masked);
    }
}
package ru.netology.logger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;

@Component
public class TransferLogger {
    private static final Logger logger = LoggerFactory.getLogger(TransferLogger.class);
    private final String logFile;

    public TransferLogger(@Value("${transfer.log.file:logs/transfers.log}") String logFile) {
        this.logFile = logFile;
    }

    public void logTransfer(String cardFrom, String cardTo, BigDecimal amount,
                            BigDecimal commission, String result, String operationId) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        String logEntry = String.format(
                "[%s] Date: %s, Time: %s, From: %s, To: %s, Amount: %.2f, Commission: %.2f, Result: %s, OperationId: %s%n",
                timestamp,
                date,
                time,
                maskCardNumber(cardFrom),
                maskCardNumber(cardTo),
                amount,
                commission,
                result,
                operationId
        );

        // Запись в файл
        try (PrintWriter writer = new PrintWriter(new FileWriter(logFile, true))) {
            writer.print(logEntry);
        } catch (IOException e) {
            logger.error("Failed to write to log file", e);
        }

        // Также логируем в SLF4J
        logger.info(logEntry.trim());
    }

    public void logError(String operationId, String errorMessage) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String logEntry = String.format(
                "[%s] ERROR - OperationId: %s, Message: %s%n",
                timestamp,
                operationId,
                errorMessage
        );

        try (PrintWriter writer = new PrintWriter(new FileWriter(logFile, true))) {
            writer.print(logEntry);
        } catch (IOException e) {
            logger.error("Failed to write error to log file", e);
        }

        logger.error(logEntry.trim());
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 16) {
            return cardNumber;
        }
        return cardNumber.substring(0, 6) + "******" + cardNumber.substring(12);
    }
}
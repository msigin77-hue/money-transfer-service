package ru.netology.integation;

import ru.netology.model.TransferRequest;
import ru.netology.model.ConfirmRequest;
import ru.netology.model.OperationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TransferIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:6-alpine")
            .withExposedPorts(6379);

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/transfer";
    }

    @Test
    void testFullTransferFlow() {
        // 1. Создание перевода
        TransferRequest request = new TransferRequest();
        request.setCardFromNumber("1234567890123456");
        request.setCardFromValidTill("12/25");
        request.setCardFromCVV("123");
        request.setCardToNumber("6543210987654321");

        TransferRequest.Amount amount = new TransferRequest.Amount();
        amount.setValue(5000);
        amount.setCurrency("RUB");
        request.setAmount(amount);

        ResponseEntity<OperationResponse> transferResponse = restTemplate.postForEntity(
                baseUrl,
                request,
                OperationResponse.class
        );

        assertEquals(HttpStatus.OK, transferResponse.getStatusCode());
        assertNotNull(transferResponse.getBody());
        String operationId = transferResponse.getBody().getOperationId();
        assertNotNull(operationId);

        // 2. Подтверждение перевода
        ConfirmRequest confirmRequest = new ConfirmRequest();
        confirmRequest.setOperationId(operationId);
        confirmRequest.setCode("0000");

        ResponseEntity<OperationResponse> confirmResponse = restTemplate.postForEntity(
                baseUrl + "/confirmOperation",
                confirmRequest,
                OperationResponse.class
        );

        assertEquals(HttpStatus.OK, confirmResponse.getStatusCode());
        assertNotNull(confirmResponse.getBody());
        assertEquals(operationId, confirmResponse.getBody().getOperationId());
    }

    @Test
    void testTransferWithInvalidCard() {
        TransferRequest request = new TransferRequest();
        request.setCardFromNumber("9999999999999999");
        request.setCardFromValidTill("12/25");
        request.setCardFromCVV("123");
        request.setCardToNumber("6543210987654321");

        TransferRequest.Amount amount = new TransferRequest.Amount();
        amount.setValue(1000);
        amount.setCurrency("RUB");
        request.setAmount(amount);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl,
                request,
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().contains("Card from not found"));
    }

    @Test
    void testTransferWithInvalidCVV() {
        TransferRequest request = new TransferRequest();
        request.setCardFromNumber("1234567890123456");
        request.setCardFromValidTill("12/25");
        request.setCardFromCVV("999");
        request.setCardToNumber("6543210987654321");

        TransferRequest.Amount amount = new TransferRequest.Amount();
        amount.setValue(1000);
        amount.setCurrency("RUB");
        request.setAmount(amount);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl,
                request,
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().contains("Invalid CVV code"));
    }

    @Test
    void testConfirmWithInvalidCode() {
        // Сначала создаем перевод
        TransferRequest request = new TransferRequest();
        request.setCardFromNumber("1234567890123456");
        request.setCardFromValidTill("12/25");
        request.setCardFromCVV("123");
        request.setCardToNumber("6543210987654321");

        TransferRequest.Amount amount = new TransferRequest.Amount();
        amount.setValue(1000);
        amount.setCurrency("RUB");
        request.setAmount(amount);

        ResponseEntity<OperationResponse> transferResponse = restTemplate.postForEntity(
                baseUrl,
                request,
                OperationResponse.class
        );

        String operationId = transferResponse.getBody().getOperationId();

        // Пытаемся подтвердить с неверным кодом
        ConfirmRequest confirmRequest = new ConfirmRequest();
        confirmRequest.setOperationId(operationId);
        confirmRequest.setCode("1111");

        ResponseEntity<String> confirmResponse = restTemplate.postForEntity(
                baseUrl + "/confirmOperation",
                confirmRequest,
                String.class
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, confirmResponse.getStatusCode());
        assertTrue(confirmResponse.getBody().contains("Invalid confirmation code"));
    }

    @Test
    void testInsufficientFunds() {
        TransferRequest request = new TransferRequest();
        request.setCardFromNumber("5555666677778888"); // Карта с балансом 1500 RUB
        request.setCardFromValidTill("09/25");
        request.setCardFromCVV("321");
        request.setCardToNumber("6543210987654321");

        TransferRequest.Amount amount = new TransferRequest.Amount();
        amount.setValue(200000); // 2000 RUB (больше чем 1500)
        amount.setCurrency("RUB");
        request.setAmount(amount);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl,
                request,
                String.class
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Insufficient funds"));
    }

    @Test
    void testTransferWithInvalidAmount() {
        TransferRequest request = new TransferRequest();
        request.setCardFromNumber("1234567890123456");
        request.setCardFromValidTill("12/25");
        request.setCardFromCVV("123");
        request.setCardToNumber("6543210987654321");

        TransferRequest.Amount amount = new TransferRequest.Amount();
        amount.setValue(-100); // Отрицательная сумма
        amount.setCurrency("RUB");
        request.setAmount(amount);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl,
                request,
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
package ru.netology.controller;

import ru.netology.model.TransferRequest;
import ru.netology.model.ConfirmRequest;
import ru.netology.model.OperationResponse;
import ru.netology.service.TransferService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@WebMvcTest(TransferController.class)
class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransferService transferService;

    @Autowired
    private ObjectMapper objectMapper;

    private TransferRequest validTransferRequest;
    private ConfirmRequest validConfirmRequest;

    @BeforeEach
    void setUp() {
        // Подготовка валидного запроса на перевод
        validTransferRequest = new TransferRequest();
        validTransferRequest.setCardFromNumber("1234567890123456");
        validTransferRequest.setCardFromValidTill("12/25");
        validTransferRequest.setCardFromCVV("123");
        validTransferRequest.setCardToNumber("6543210987654321");

        TransferRequest.Amount amount = new TransferRequest.Amount();
        amount.setValue(10000);
        amount.setCurrency("RUB");
        validTransferRequest.setAmount(amount);

        // Подготовка запроса на подтверждение
        validConfirmRequest = new ConfirmRequest();
        validConfirmRequest.setOperationId("test-operation-id");
        validConfirmRequest.setCode("0000");
    }

    @Test
    void transferMoney_Success() throws Exception {
        String expectedOperationId = "550e8400-e29b-41d4-a716-446655440000";
        when(transferService.transferMoney(any(TransferRequest.class)))
                .thenReturn(expectedOperationId);

        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validTransferRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.operationId").value(expectedOperationId));
    }

    @Test
    void transferMoney_InvalidCardNumber() throws Exception {
        validTransferRequest.setCardFromNumber("1234"); // Неверный номер

        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validTransferRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void transferMoney_InvalidCVV() throws Exception {
        validTransferRequest.setCardFromCVV("12"); // Неверный CVV

        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validTransferRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void confirmOperation_Success() throws Exception {
        when(transferService.confirmOperation(any(ConfirmRequest.class)))
                .thenReturn("test-operation-id");

        mockMvc.perform(post("/transfer/confirmOperation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validConfirmRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.operationId").value("test-operation-id"));
    }

    @Test
    void confirmOperation_MissingOperationId() throws Exception {
        validConfirmRequest.setOperationId(null);

        mockMvc.perform(post("/transfer/confirmOperation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validConfirmRequest)))
                .andExpect(status().isBadRequest());
    }
}
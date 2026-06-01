package ru.netology.service;

import ru.netology.model.*;
import ru.netology.repository.TransferRepository;
import ru.netology.exception.ErrorConfirmationException;
import ru.netology.exception.ErrorInputDataException;
import ru.netology.exception.ErrorTransferException;
import ru.netology.logger.TransferLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceImplTest {

    @Mock
    private TransferRepository repository;

    @Mock
    private TransferLogger logger;

    @InjectMocks
    private TransferServiceImpl transferService;

    private TransferRequest validRequest;
    private Card validCardFrom;
    private Card validCardTo;

    @BeforeEach
    void setUp() {
        // Настройка тестовых данных
        validRequest = new TransferRequest();
        validRequest.setCardFromNumber("1234567890123456");
        validRequest.setCardFromValidTill("12/25");
        validRequest.setCardFromCVV("123");
        validRequest.setCardToNumber("6543210987654321");

        TransferRequest.Amount amount = new TransferRequest.Amount();
        amount.setValue(10000);
        amount.setCurrency("RUB");
        validRequest.setAmount(amount);

        validCardFrom = new Card("1234567890123456", "12/25", "123",
                new BigDecimal("10000.00"), "RUB");
        validCardTo = new Card("6543210987654321", "12/25", "456",
                new BigDecimal("5000.00"), "RUB");

        // Установка значений через reflection
        ReflectionTestUtils.setField(transferService, "commissionRate", new BigDecimal("0.01"));
        ReflectionTestUtils.setField(transferService, "confirmationCode", "0000");
    }

    @Test
    void transferMoney_Success() {
        when(repository.getCard("1234567890123456")).thenReturn(validCardFrom);
        when(repository.getCard("6543210987654321")).thenReturn(validCardTo);
        when(repository.getPendingTransfer(anyString())).thenReturn(null);

        String operationId = transferService.transferMoney(validRequest);

        assertNotNull(operationId);
        verify(repository, times(1)).savePendingTransfer(eq(operationId), eq(validRequest));
        verify(logger, times(1)).logTransfer(anyString(), anyString(), any(), any(), eq("PENDING"), eq(operationId));
    }

    @Test
    void transferMoney_CardFromNotFound() {
        when(repository.getCard("1234567890123456")).thenReturn(null);

        ErrorInputDataException exception = assertThrows(ErrorInputDataException.class,
                () -> transferService.transferMoney(validRequest));

        assertEquals("Card from not found: 1234567890123456", exception.getMessage());
        assertEquals(1, exception.getId());
    }

    @Test
    void transferMoney_CardToNotFound() {
        when(repository.getCard("1234567890123456")).thenReturn(validCardFrom);
        when(repository.getCard("6543210987654321")).thenReturn(null);

        ErrorInputDataException exception = assertThrows(ErrorInputDataException.class,
                () -> transferService.transferMoney(validRequest));

        assertEquals("Card to not found: 6543210987654321", exception.getMessage());
        assertEquals(2, exception.getId());
    }

    @Test
    void transferMoney_InvalidExpirationDate() {
        validRequest.setCardFromValidTill("01/20");
        when(repository.getCard("1234567890123456")).thenReturn(validCardFrom);
        when(repository.getCard("6543210987654321")).thenReturn(validCardTo);

        ErrorInputDataException exception = assertThrows(ErrorInputDataException.class,
                () -> transferService.transferMoney(validRequest));

        assertEquals("Invalid card expiration date", exception.getMessage());
        assertEquals(3, exception.getId());
    }

    @Test
    void transferMoney_InvalidCVV() {
        validRequest.setCardFromCVV("999");
        when(repository.getCard("1234567890123456")).thenReturn(validCardFrom);
        when(repository.getCard("6543210987654321")).thenReturn(validCardTo);

        ErrorInputDataException exception = assertThrows(ErrorInputDataException.class,
                () -> transferService.transferMoney(validRequest));

        assertEquals("Invalid CVV code", exception.getMessage());
        assertEquals(4, exception.getId());
    }

    @Test
    void transferMoney_CurrencyMismatch() {
        validRequest.getAmount().setCurrency("USD");
        when(repository.getCard("1234567890123456")).thenReturn(validCardFrom);
        when(repository.getCard("6543210987654321")).thenReturn(validCardTo);

        ErrorInputDataException exception = assertThrows(ErrorInputDataException.class,
                () -> transferService.transferMoney(validRequest));

        assertEquals("Currency mismatch", exception.getMessage());
        assertEquals(5, exception.getId());
    }

    @Test
    void transferMoney_InsufficientFunds() {
        validRequest.getAmount().setValue(2000000); // 20,000 RUB (больше чем 10,000)
        when(repository.getCard("1234567890123456")).thenReturn(validCardFrom);
        when(repository.getCard("6543210987654321")).thenReturn(validCardTo);

        ErrorTransferException exception = assertThrows(ErrorTransferException.class,
                () -> transferService.transferMoney(validRequest));

        assertTrue(exception.getMessage().contains("Insufficient funds"));
        assertEquals(6, exception.getId());
    }

    @Test
    void confirmOperation_Success() {
        String operationId = "test-id";
        ConfirmRequest confirmRequest = new ConfirmRequest();
        confirmRequest.setOperationId(operationId);
        confirmRequest.setCode("0000");

        when(repository.getPendingTransfer(operationId)).thenReturn(validRequest);
        when(repository.getCard("1234567890123456")).thenReturn(validCardFrom);
        when(repository.getCard("6543210987654321")).thenReturn(validCardTo);

        String result = transferService.confirmOperation(confirmRequest);

        assertEquals(operationId, result);
        verify(repository, times(1)).updateCard(validCardFrom);
        verify(repository, times(1)).updateCard(validCardTo);
        verify(repository, times(1)).removePendingTransfer(operationId);
        verify(logger, times(1)).logTransfer(anyString(), anyString(), any(), any(), eq("SUCCESS"), eq(operationId));
    }

    @Test
    void confirmOperation_OperationNotFound() {
        String operationId = "non-existent-id";
        ConfirmRequest confirmRequest = new ConfirmRequest();
        confirmRequest.setOperationId(operationId);
        confirmRequest.setCode("0000");

        when(repository.getPendingTransfer(operationId)).thenReturn(null);

        ErrorConfirmationException exception = assertThrows(ErrorConfirmationException.class,
                () -> transferService.confirmOperation(confirmRequest));

        assertEquals("Operation not found: " + operationId, exception.getMessage());
        assertEquals(7, exception.getId());
    }

    @Test
    void confirmOperation_InvalidCode() {
        String operationId = "test-id";
        ConfirmRequest confirmRequest = new ConfirmRequest();
        confirmRequest.setOperationId(operationId);
        confirmRequest.setCode("1111");

        when(repository.getPendingTransfer(operationId)).thenReturn(validRequest);

        ErrorConfirmationException exception = assertThrows(ErrorConfirmationException.class,
                () -> transferService.confirmOperation(confirmRequest));

        assertEquals("Invalid confirmation code", exception.getMessage());
        assertEquals(8, exception.getId());
    }

    @Test
    void transferMoney_WithCommission() {
        validRequest.getAmount().setValue(10000); // 100.00 RUB
        when(repository.getCard("1234567890123456")).thenReturn(validCardFrom);
        when(repository.getCard("6543210987654321")).thenReturn(validCardTo);

        // Баланс карты: 10000 RUB
        // Сумма перевода: 100 RUB
        // Комиссия: 1 RUB
        // Итого списание: 101 RUB
        // Остаток: 9899 RUB

        String operationId = transferService.transferMoney(validRequest);

        assertNotNull(operationId);

        // Подтверждаем перевод
        ConfirmRequest confirmRequest = new ConfirmRequest();
        confirmRequest.setOperationId(operationId);
        confirmRequest.setCode("0000");

        when(repository.getPendingTransfer(operationId)).thenReturn(validRequest);

        transferService.confirmOperation(confirmRequest);

        // Проверяем, что сумма списана с комиссией
        verify(repository, times(1)).updateCard(any(Card.class));
        // Баланс должен уменьшиться на 101 RUB
        assertEquals(new BigDecimal("9899.00"), validCardFrom.getBalance());
    }
}
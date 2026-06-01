package ru.netology.repository;

import ru.netology.model.Card;
import ru.netology.model.TransferRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TransferRepositoryTest {

    private TransferRepository repository;

    @BeforeEach
    void setUp() {
        repository = new TransferRepository();
    }

    @Test
    void getCard_ExistingCard() {
        Card card = repository.getCard("1234567890123456");
        assertNotNull(card);
        assertEquals("1234567890123456", card.getNumber());
        assertEquals(new BigDecimal("10000.00"), card.getBalance());
    }

    @Test
    void getCard_NonExistingCard() {
        Card card = repository.getCard("9999999999999999");
        assertNull(card);
    }

    @Test
    void updateCard() {
        Card card = repository.getCard("1234567890123456");
        card.setBalance(new BigDecimal("5000.00"));
        repository.updateCard(card);

        Card updatedCard = repository.getCard("1234567890123456");
        assertEquals(new BigDecimal("5000.00"), updatedCard.getBalance());
    }

    @Test
    void saveAndGetPendingTransfer() {
        String operationId = "test-id";
        TransferRequest request = new TransferRequest();

        repository.savePendingTransfer(operationId, request);
        TransferRequest retrieved = repository.getPendingTransfer(operationId);

        assertNotNull(retrieved);
        assertSame(request, retrieved);
    }

    @Test
    void removePendingTransfer() {
        String operationId = "test-id";
        TransferRequest request = new TransferRequest();

        repository.savePendingTransfer(operationId, request);
        assertTrue(repository.hasPendingTransfer(operationId));

        repository.removePendingTransfer(operationId);
        assertFalse(repository.hasPendingTransfer(operationId));
    }

    @Test
    void hasPendingTransfer() {
        String operationId = "test-id";
        assertFalse(repository.hasPendingTransfer(operationId));

        repository.savePendingTransfer(operationId, new TransferRequest());
        assertTrue(repository.hasPendingTransfer(operationId));
    }
}
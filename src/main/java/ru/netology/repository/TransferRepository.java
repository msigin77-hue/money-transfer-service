package ru.netology.repository;

import ru.netology.model.Card;
import ru.netology.model.TransferRequest;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class TransferRepository {
    private final Map<String, Card> cards = new ConcurrentHashMap<>();
    private final Map<String, TransferRequest> pendingTransfers = new ConcurrentHashMap<>();

    public TransferRepository() {
        // Инициализация тестовых карт
        cards.put("1234567890123456", new Card("1234567890123456", "12/25", "123",
                new BigDecimal("10000.00"), "RUB"));
        cards.put("6543210987654321", new Card("6543210987654321", "12/25", "456",
                new BigDecimal("5000.00"), "RUB"));
        cards.put("1111222233334444", new Card("1111222233334444", "11/26", "789",
                new BigDecimal("25000.00"), "RUB"));
        cards.put("5555666677778888", new Card("5555666677778888", "09/25", "321",
                new BigDecimal("1500.00"), "RUB"));
    }

    public Card getCard(String cardNumber) {
        return cards.get(cardNumber);
    }

    public void updateCard(Card card) {
        cards.put(card.getNumber(), card);
    }

    public void savePendingTransfer(String operationId, TransferRequest request) {
        pendingTransfers.put(operationId, request);
    }

    public TransferRequest getPendingTransfer(String operationId) {
        return pendingTransfers.get(operationId);
    }

    public void removePendingTransfer(String operationId) {
        pendingTransfers.remove(operationId);
    }

    public boolean hasPendingTransfer(String operationId) {
        return pendingTransfers.containsKey(operationId);
    }
}
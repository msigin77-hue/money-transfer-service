package ru.netology.service;

import ru.netology.model.*;
import ru.netology.repository.TransferRepository;
import ru.netology.exception.ErrorConfirmationException;
import ru.netology.exception.ErrorInputDataException;
import ru.netology.exception.ErrorTransferException;
import ru.netology.logger.TransferLogger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
public class TransferServiceImpl implements TransferService {

    @Value("${transfer.commission.rate:0.01}")
    private BigDecimal commissionRate;

    @Value("${transfer.confirmation.code:0000}")
    private String confirmationCode;

    private final TransferRepository repository;
    private final TransferLogger logger;

    public TransferServiceImpl(TransferRepository repository, TransferLogger logger) {
        this.repository = repository;
        this.logger = logger;
    }

    @Override
    public String transferMoney(TransferRequest request) {
        try {
            // Валидация карт
            Card cardFrom = repository.getCard(request.getCardFromNumber());
            Card cardTo = repository.getCard(request.getCardToNumber());

            if (cardFrom == null) {
                throw new ErrorInputDataException("Card from not found: " + request.getCardFromNumber(), 1);
            }

            if (cardTo == null) {
                throw new ErrorInputDataException("Card to not found: " + request.getCardToNumber(), 2);
            }

            // Валидация срока действия и CVV
            if (!cardFrom.getValidTill().equals(request.getCardFromValidTill())) {
                throw new ErrorInputDataException("Invalid card expiration date", 3);
            }

            if (!cardFrom.getCvv().equals(request.getCardFromCVV())) {
                throw new ErrorInputDataException("Invalid CVV code", 4);
            }

            // Проверка валюты
            if (!cardFrom.getCurrency().equals(request.getAmount().getCurrency())) {
                throw new ErrorInputDataException("Currency mismatch", 5);
            }

            BigDecimal amount = new BigDecimal(request.getAmount().getValue())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            BigDecimal commission = amount.multiply(commissionRate);
            BigDecimal totalAmount = amount.add(commission);

            // Проверка баланса
            if (cardFrom.getBalance().compareTo(totalAmount) < 0) {
                throw new ErrorTransferException("Insufficient funds. Required: " + totalAmount +
                        ", Available: " + cardFrom.getBalance(), 6);
            }

            // Создание операции
            String operationId = UUID.randomUUID().toString();
            repository.savePendingTransfer(operationId, request);

            // Логирование
            logger.logTransfer(
                    request.getCardFromNumber(),
                    request.getCardToNumber(),
                    amount,
                    commission,
                    "PENDING",
                    operationId
            );

            return operationId;

        } catch (ErrorInputDataException | ErrorTransferException e) {
            logger.logError("TRANSFER_ERROR", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.logError("UNKNOWN_ERROR", e.getMessage());
            throw new ErrorTransferException("Transfer error: " + e.getMessage(), 999);
        }
    }

    @Override
    public String confirmOperation(ConfirmRequest confirmRequest) {
        try {
            TransferRequest request = repository.getPendingTransfer(confirmRequest.getOperationId());

            if (request == null) {
                throw new ErrorConfirmationException("Operation not found: " + confirmRequest.getOperationId(), 7);
            }

            if (!confirmationCode.equals(confirmRequest.getCode())) {
                throw new ErrorConfirmationException("Invalid confirmation code", 8);
            }

            // Выполнение перевода
            Card cardFrom = repository.getCard(request.getCardFromNumber());
            Card cardTo = repository.getCard(request.getCardToNumber());

            BigDecimal amount = new BigDecimal(request.getAmount().getValue())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            BigDecimal commission = amount.multiply(commissionRate);
            BigDecimal totalAmount = amount.add(commission);

            // Списание и зачисление
            cardFrom.setBalance(cardFrom.getBalance().subtract(totalAmount));
            cardTo.setBalance(cardTo.getBalance().add(amount));

            repository.updateCard(cardFrom);
            repository.updateCard(cardTo);

            // Логирование успеха
            logger.logTransfer(
                    request.getCardFromNumber(),
                    request.getCardToNumber(),
                    amount,
                    commission,
                    "SUCCESS",
                    confirmRequest.getOperationId()
            );

            repository.removePendingTransfer(confirmRequest.getOperationId());

            return confirmRequest.getOperationId();

        } catch (ErrorConfirmationException e) {
            logger.logError(confirmRequest.getOperationId(), e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.logError(confirmRequest.getOperationId(), "Confirmation error: " + e.getMessage());
            throw new ErrorConfirmationException("Confirmation error: " + e.getMessage(), 999);
        }
    }
}
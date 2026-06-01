package ru.netology.service;

import ru.netology.model.TransferRequest;
import ru.netology.model.ConfirmRequest;

public interface TransferService {
    String transferMoney(TransferRequest request);
    String confirmOperation(ConfirmRequest confirmRequest);
}
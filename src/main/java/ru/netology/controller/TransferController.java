package ru.netology.controller;

import ru.netology.model.TransferRequest;
import ru.netology.model.ConfirmRequest;
import ru.netology.model.OperationResponse;
import ru.netology.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transfer")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<OperationResponse> transferMoney(@Valid @RequestBody TransferRequest request) {
        String operationId = transferService.transferMoney(request);
        return ResponseEntity.ok(new OperationResponse(operationId));
    }

    @PostMapping("/confirmOperation")
    public ResponseEntity<OperationResponse> confirmOperation(@Valid @RequestBody ConfirmRequest request) {
        String operationId = transferService.confirmOperation(request);
        return ResponseEntity.ok(new OperationResponse(operationId));
    }
}
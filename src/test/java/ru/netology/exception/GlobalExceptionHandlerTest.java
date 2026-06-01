package ru.netology.exception;

import ru.netology.model.ErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleErrorInputData() {
        ErrorInputDataException exception = new ErrorInputDataException("Test error", 1);

        ResponseEntity<ErrorResponse> response = handler.handleErrorInputData(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Test error", response.getBody().getMessage());
        assertEquals(1, response.getBody().getId());
    }

    @Test
    void handleErrorTransfer() {
        ErrorTransferException exception = new ErrorTransferException("Transfer error", 2);

        ResponseEntity<ErrorResponse> response = handler.handleErrorTransfer(exception);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Transfer error", response.getBody().getMessage());
        assertEquals(2, response.getBody().getId());
    }

    @Test
    void handleErrorConfirmation() {
        ErrorConfirmationException exception = new ErrorConfirmationException("Confirmation error", 3);

        ResponseEntity<ErrorResponse> response = handler.handleErrorConfirmation(exception);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Confirmation error", response.getBody().getMessage());
        assertEquals(3, response.getBody().getId());
    }

    @Test
    void handleGenericException() {
        Exception exception = new RuntimeException("Generic error");

        ResponseEntity<ErrorResponse> response = handler.handleGenericException(exception);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().getMessage().contains("Internal server error"));
        assertEquals(999, response.getBody().getId());
    }
}
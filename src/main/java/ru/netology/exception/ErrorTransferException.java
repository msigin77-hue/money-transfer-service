package ru.netology.exception;

public class ErrorTransferException extends RuntimeException {
    private final int id;

    public ErrorTransferException(String message, int id) {
        super(message);
        this.id = id;
    }

    public int getId() {
        return id;
    }
}
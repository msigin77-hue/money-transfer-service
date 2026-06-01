package ru.netology.exception;

public class ErrorConfirmationException extends RuntimeException {
    private final int id;

    public ErrorConfirmationException(String message, int id) {
        super(message);
        this.id = id;
    }

    public int getId() {
        return id;
    }
}
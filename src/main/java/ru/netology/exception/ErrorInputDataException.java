package ru.netology.exception;

public class ErrorInputDataException extends RuntimeException {
    private final int id;

    public ErrorInputDataException(String message, int id) {
        super(message);
        this.id = id;
    }

    public int getId() {
        return id;
    }
}
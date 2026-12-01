package com.example.apartment.exception;

public class ReferencedEntityException extends RuntimeException {
    public ReferencedEntityException(String message) {
        super(message);
    }
}

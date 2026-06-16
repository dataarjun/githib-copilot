package com.example.catalog.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) { super(message); }
    public ResourceNotFoundException(String entity, Long id) {
        super(entity + " with id " + id + " was not found");
    }
}

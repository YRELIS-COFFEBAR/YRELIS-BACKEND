package com.yrelis.coffeebar.exception;

/** Recurso solicitado no encontrado. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

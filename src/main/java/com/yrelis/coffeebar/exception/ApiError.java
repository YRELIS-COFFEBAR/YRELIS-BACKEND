package com.yrelis.coffeebar.exception;

import java.time.LocalDateTime;
import java.util.Map;

/** Cuerpo de error estándar devuelto por la API. */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String, String> fieldErrors) {

    public static ApiError of(int status, String error, String message) {
        return new ApiError(LocalDateTime.now(), status, error, message, null);
    }
}

package com.yrelis.coffeebar.exception;

/** Error devuelto por el proveedor de pagos (Izipay). */
public class PaymentProcessingException extends RuntimeException {

    public PaymentProcessingException(String message) {
        super(message);
    }

    public PaymentProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}

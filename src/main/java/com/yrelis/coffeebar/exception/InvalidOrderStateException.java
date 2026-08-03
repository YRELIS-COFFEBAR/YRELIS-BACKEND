package com.yrelis.coffeebar.exception;

/** El pedido no se encuentra en el estado requerido para la operación. */
public class InvalidOrderStateException extends RuntimeException {

    public InvalidOrderStateException(String message) {
        super(message);
    }
}

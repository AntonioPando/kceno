package com.kceno.common;

/** Datos que pasan la validación de campos pero no tienen sentido juntos. La API responde 400. */
public class PeticionNoValidaException extends RuntimeException {

    public PeticionNoValidaException(String mensaje) {
        super(mensaje);
    }
}

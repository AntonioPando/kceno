package com.kceno.common;

/** La petición choca con datos que ya existen, como un nombre repetido. La API responde 409. */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}

package com.kceno.common;

/** El recurso no existe o pertenece a otro usuario. En ambos casos la API responde 404. */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String recurso, Long id) {
        super("No existe " + recurso + " con id " + id);
    }
}

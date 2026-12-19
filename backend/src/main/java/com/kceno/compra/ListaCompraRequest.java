package com.kceno.compra;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Alta o modificación de una lista. {@code estado} solo se usa al modificar; si falta, no cambia. */
public record ListaCompraRequest(@NotBlank @Size(max = 100) String nombre, EstadoListaCompra estado) {
}

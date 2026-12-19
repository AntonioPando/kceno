package com.kceno.compra;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Alta o modificación de un item de la lista. Hace falta {@code productoId} o {@code nombre}: con el producto, el nombre
 * por defecto es el suyo; con solo el nombre, se enlaza al producto que el usuario ve con ese nombre, si lo hay.
 * {@code cantidad} y {@code unidadId} son opcionales; sin unidad se usa la del producto, si tiene.
 * {@code comprado} solo se usa al modificar; si falta, no cambia.
 */
public record ListaCompraItemRequest(
        Long productoId,
        @Size(max = 150) String nombre,
        @Positive @Digits(integer = 8, fraction = 2) BigDecimal cantidad,
        Long unidadId,
        Boolean comprado) {
}

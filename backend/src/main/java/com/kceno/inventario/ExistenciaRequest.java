package com.kceno.inventario;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Alta o modificación de una existencia. El producto se indica con {@code productoId} o con {@code nombreProducto}
 * (uno de los dos): si se da el nombre y el usuario no tiene ya un producto con él, ni lo hay en el catálogo común,
 * se crea un producto propio, opcionalmente en {@code categoriaId}. Si falta {@code unidadId} se usa la unidad por
 * defecto del producto.
 */
public record ExistenciaRequest(
        Long productoId,
        @Size(max = 150) String nombreProducto,
        Long categoriaId,
        @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal cantidad,
        Long unidadId,
        Long ubicacionId,
        LocalDate fechaCaducidad,
        LocalDate fechaCompra,
        Boolean abierto,
        @Size(max = 255) String notas) {
}

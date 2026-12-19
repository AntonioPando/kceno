package com.kceno.inventario;

import com.kceno.catalogo.ProductoResponse;
import com.kceno.catalogo.UnidadMedidaResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ExistenciaResponse(Long id, ProductoResponse producto, BigDecimal cantidad, UnidadMedidaResponse unidad,
                                 UbicacionResponse ubicacion, LocalDate fechaCaducidad, LocalDate fechaCompra,
                                 boolean abierto, String notas, LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static ExistenciaResponse de(Existencia e) {
        return new ExistenciaResponse(e.getId(), ProductoResponse.de(e.getProducto()), e.getCantidad(),
                UnidadMedidaResponse.de(e.getUnidad()), UbicacionResponse.de(e.getUbicacion()), e.getFechaCaducidad(),
                e.getFechaCompra(), e.isAbierto(), e.getNotas(), e.getCreatedAt(), e.getUpdatedAt());
    }
}

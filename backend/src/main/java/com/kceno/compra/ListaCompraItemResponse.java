package com.kceno.compra;

import com.kceno.catalogo.ProductoResponse;
import com.kceno.catalogo.UnidadMedidaResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ListaCompraItemResponse(Long id, String nombre, ProductoResponse producto, BigDecimal cantidad,
                                      UnidadMedidaResponse unidad, boolean comprado, OrigenItem origen,
                                      Long recomendacionId, LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static ListaCompraItemResponse de(ListaCompraItem i) {
        return new ListaCompraItemResponse(i.getId(), i.getNombre(),
                i.getProducto() == null ? null : ProductoResponse.de(i.getProducto()), i.getCantidad(),
                UnidadMedidaResponse.de(i.getUnidad()), i.isComprado(), i.getOrigen(),
                i.getRecomendacion() == null ? null : i.getRecomendacion().getId(), i.getCreatedAt(), i.getUpdatedAt());
    }
}

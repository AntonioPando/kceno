package com.kceno.catalogo;

public record UnidadMedidaResponse(Long id, String codigo, String nombre, TipoUnidad tipo) {

    public static UnidadMedidaResponse de(UnidadMedida unidad) {
        return unidad == null ? null
                : new UnidadMedidaResponse(unidad.getId(), unidad.getCodigo(), unidad.getNombre(), unidad.getTipo());
    }
}

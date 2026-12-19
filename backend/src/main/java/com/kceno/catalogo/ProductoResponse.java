package com.kceno.catalogo;

/** {@code propio} indica si el producto lo creó el usuario o es del catálogo común. */
public record ProductoResponse(Long id, String nombre, CategoriaResponse categoria,
                               UnidadMedidaResponse unidadDefecto, String codigoBarras, boolean propio) {

    public static ProductoResponse de(Producto producto) {
        return new ProductoResponse(producto.getId(), producto.getNombre(), CategoriaResponse.de(producto.getCategoria()),
                UnidadMedidaResponse.de(producto.getUnidadDefecto()), producto.getCodigoBarras(),
                !producto.esDelCatalogoComun());
    }
}

package com.kceno.catalogo;

public record CategoriaResponse(Long id, String nombre, String icono) {

    public static CategoriaResponse de(Categoria categoria) {
        return categoria == null ? null : new CategoriaResponse(categoria.getId(), categoria.getNombre(), categoria.getIcono());
    }
}

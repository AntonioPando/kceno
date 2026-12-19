package com.kceno.inventario;

public record UbicacionResponse(Long id, String nombre, TipoUbicacion tipo) {

    public static UbicacionResponse de(Ubicacion ubicacion) {
        return ubicacion == null ? null : new UbicacionResponse(ubicacion.getId(), ubicacion.getNombre(), ubicacion.getTipo());
    }
}

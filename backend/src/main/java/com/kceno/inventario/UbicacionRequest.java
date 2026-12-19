package com.kceno.inventario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UbicacionRequest(@NotBlank @Size(max = 80) String nombre, @NotNull TipoUbicacion tipo) {
}

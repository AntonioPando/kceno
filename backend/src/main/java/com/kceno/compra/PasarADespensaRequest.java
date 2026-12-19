package com.kceno.compra;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/**
 * Qué items comprados pasan a la despensa y dónde. Todo es opcional: sin {@code items} pasan todos los comprados.
 * {@code ubicacionId} es la ubicación por defecto; cada item puede indicar la suya y su fecha de caducidad.
 */
public record PasarADespensaRequest(Long ubicacionId, @Valid List<Item> items) {

    public record Item(@NotNull Long itemId, Long ubicacionId, LocalDate fechaCaducidad) {
    }
}

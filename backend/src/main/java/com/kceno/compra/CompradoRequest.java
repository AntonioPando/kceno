package com.kceno.compra;

import jakarta.validation.constraints.NotNull;

public record CompradoRequest(@NotNull Boolean comprado) {
}

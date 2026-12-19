package com.kceno.usuario;

import java.time.LocalDateTime;

public record UsuarioResponse(Long id, String email, String nombre, LocalDateTime createdAt) {

    public static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getEmail(), usuario.getNombre(), usuario.getCreatedAt());
    }
}

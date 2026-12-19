package com.kceno.auth;

import com.kceno.usuario.UsuarioResponse;

import java.time.Instant;

public record AuthResponse(String token, String tipo, Instant expiraEn, UsuarioResponse usuario) {
}

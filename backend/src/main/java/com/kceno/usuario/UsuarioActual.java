package com.kceno.usuario;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

/** Resuelve el usuario dueño del JWT de la petición. */
@Component
public class UsuarioActual {

    private final UsuarioRepository usuarios;

    public UsuarioActual(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public Long id(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }

    public Usuario de(Jwt jwt) {
        return usuarios.findById(id(jwt))
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "La cuenta ya no existe o está desactivada"));
    }
}

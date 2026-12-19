package com.kceno.inventario;

import com.kceno.usuario.UsuarioActual;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ubicaciones")
public class UbicacionController {

    private final UbicacionService servicio;
    private final UsuarioActual usuarioActual;

    public UbicacionController(UbicacionService servicio, UsuarioActual usuarioActual) {
        this.servicio = servicio;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    public List<UbicacionResponse> listar(@AuthenticationPrincipal Jwt jwt) {
        return servicio.listar(usuarioActual.de(jwt).getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UbicacionResponse crear(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UbicacionRequest request) {
        return servicio.crear(usuarioActual.de(jwt).getId(), request);
    }

    @PutMapping("/{id}")
    public UbicacionResponse actualizar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                        @Valid @RequestBody UbicacionRequest request) {
        return servicio.actualizar(usuarioActual.de(jwt).getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        servicio.borrar(usuarioActual.de(jwt).getId(), id);
    }
}

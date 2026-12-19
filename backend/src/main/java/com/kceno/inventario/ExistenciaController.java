package com.kceno.inventario;

import com.kceno.usuario.UsuarioActual;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** Los alimentos que tiene el usuario que ha iniciado sesión. Nunca se ven ni se tocan los de otro usuario. */
@RestController
@RequestMapping("/api/existencias")
public class ExistenciaController {

    private final ExistenciaService servicio;
    private final UsuarioActual usuarioActual;

    public ExistenciaController(ExistenciaService servicio, UsuarioActual usuarioActual) {
        this.servicio = servicio;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    public List<ExistenciaResponse> listar(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) Long ubicacionId,
            @RequestParam(required = false) TipoUbicacion tipoUbicacion,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate caducaAntesDe,
            @RequestParam(required = false) String q) {
        return servicio.listar(usuarioActual.de(jwt).getId(),
                new ExistenciaService.Filtro(ubicacionId, tipoUbicacion, caducaAntesDe, q));
    }

    @GetMapping("/{id}")
    public ExistenciaResponse obtener(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return servicio.obtener(usuarioActual.de(jwt).getId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExistenciaResponse crear(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ExistenciaRequest request) {
        return servicio.crear(usuarioActual.de(jwt).getId(), request);
    }

    @PutMapping("/{id}")
    public ExistenciaResponse actualizar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                         @Valid @RequestBody ExistenciaRequest request) {
        return servicio.actualizar(usuarioActual.de(jwt).getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        servicio.borrar(usuarioActual.de(jwt).getId(), id);
    }
}

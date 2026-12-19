package com.kceno.compra;

import com.kceno.usuario.UsuarioActual;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Las listas de la compra del usuario que ha iniciado sesión y sus items. Nunca se ven ni se tocan las de otro. */
@RestController
@RequestMapping("/api/listas-compra")
public class ListaCompraController {

    private final ListaCompraService servicio;
    private final UsuarioActual usuarioActual;

    public ListaCompraController(ListaCompraService servicio, UsuarioActual usuarioActual) {
        this.servicio = servicio;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    public List<ListaCompraResponse> listar(@AuthenticationPrincipal Jwt jwt,
                                            @RequestParam(required = false) EstadoListaCompra estado) {
        return servicio.listar(usuarioActual.de(jwt).getId(), estado);
    }

    @GetMapping("/{id}")
    public ListaCompraResponse obtener(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return servicio.obtener(usuarioActual.de(jwt).getId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ListaCompraResponse crear(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ListaCompraRequest request) {
        return servicio.crear(usuarioActual.de(jwt).getId(), request);
    }

    @PutMapping("/{id}")
    public ListaCompraResponse actualizar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                          @Valid @RequestBody ListaCompraRequest request) {
        return servicio.actualizar(usuarioActual.de(jwt).getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        servicio.borrar(usuarioActual.de(jwt).getId(), id);
    }

    @PostMapping("/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ListaCompraItemResponse anadirItem(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                              @Valid @RequestBody ListaCompraItemRequest request) {
        return servicio.anadirItem(usuarioActual.de(jwt).getId(), id, request);
    }

    @PutMapping("/{id}/items/{itemId}")
    public ListaCompraItemResponse actualizarItem(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                                  @PathVariable Long itemId,
                                                  @Valid @RequestBody ListaCompraItemRequest request) {
        return servicio.actualizarItem(usuarioActual.de(jwt).getId(), id, itemId, request);
    }

    @PutMapping("/{id}/items/{itemId}/comprado")
    public ListaCompraItemResponse marcarComprado(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                                  @PathVariable Long itemId,
                                                  @Valid @RequestBody CompradoRequest request) {
        return servicio.marcarComprado(usuarioActual.de(jwt).getId(), id, itemId, request.comprado());
    }

    @DeleteMapping("/{id}/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitarItem(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id, @PathVariable Long itemId) {
        servicio.quitarItem(usuarioActual.de(jwt).getId(), id, itemId);
    }

    @PostMapping("/{id}/pasar-a-despensa")
    public PasarADespensaResponse pasarADespensa(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                                 @Valid @RequestBody(required = false) PasarADespensaRequest request) {
        return servicio.pasarADespensa(usuarioActual.de(jwt).getId(), id, request);
    }
}

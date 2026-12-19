package com.kceno.catalogo;

import com.kceno.usuario.UsuarioActual;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Datos de consulta para rellenar los formularios de la despensa. */
@RestController
@RequestMapping("/api")
public class CatalogoController {

    private static final int MAX_PRODUCTOS = 50;

    private final CategoriaRepository categorias;
    private final UnidadMedidaRepository unidades;
    private final ProductoRepository productos;
    private final UsuarioActual usuarioActual;

    public CatalogoController(CategoriaRepository categorias, UnidadMedidaRepository unidades,
                              ProductoRepository productos, UsuarioActual usuarioActual) {
        this.categorias = categorias;
        this.unidades = unidades;
        this.productos = productos;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping("/categorias")
    public List<CategoriaResponse> categorias() {
        return categorias.findAll(Sort.by("nombre")).stream().map(CategoriaResponse::de).toList();
    }

    @GetMapping("/unidades")
    public List<UnidadMedidaResponse> unidades() {
        return unidades.findAll(Sort.by("id")).stream().map(UnidadMedidaResponse::de).toList();
    }

    /** Productos del catálogo común y propios del usuario; {@code q} filtra por nombre. Como mucho 50. */
    @GetMapping("/productos")
    @Transactional(readOnly = true)
    public List<ProductoResponse> productos(@AuthenticationPrincipal Jwt jwt, @RequestParam(required = false) String q) {
        String texto = q == null || q.isBlank() ? null : q.trim();
        return productos.buscarVisibles(usuarioActual.de(jwt).getId(), texto, PageRequest.of(0, MAX_PRODUCTOS)).stream()
                .map(ProductoResponse::de).toList();
    }
}

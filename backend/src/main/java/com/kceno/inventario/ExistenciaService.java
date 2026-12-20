package com.kceno.inventario;

import com.kceno.catalogo.CategoriaRepository;
import com.kceno.catalogo.Producto;
import com.kceno.catalogo.ProductoRepository;
import com.kceno.catalogo.UnidadMedida;
import com.kceno.catalogo.UnidadMedidaRepository;
import com.kceno.common.PeticionNoValidaException;
import com.kceno.common.RecursoNoEncontradoException;
import com.kceno.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ExistenciaService {

    private final ExistenciaRepository existencias;
    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final UnidadMedidaRepository unidades;
    private final UbicacionService ubicaciones;
    private final UsuarioRepository usuarios;

    public ExistenciaService(ExistenciaRepository existencias, ProductoRepository productos,
                             CategoriaRepository categorias, UnidadMedidaRepository unidades,
                             UbicacionService ubicaciones, UsuarioRepository usuarios) {
        this.existencias = existencias;
        this.productos = productos;
        this.categorias = categorias;
        this.unidades = unidades;
        this.ubicaciones = ubicaciones;
        this.usuarios = usuarios;
    }

    public record Filtro(Long ubicacionId, TipoUbicacion tipo, LocalDate caducaAntesDe, String texto) {
    }

    @Transactional(readOnly = true)
    public List<ExistenciaResponse> listar(Long usuarioId, Filtro filtro) {
        String texto = filtro.texto() == null || filtro.texto().isBlank() ? null : filtro.texto().trim();
        return existencias.buscar(usuarioId, filtro.ubicacionId(), filtro.tipo(), filtro.caducaAntesDe(), texto)
                .stream().map(ExistenciaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ExistenciaResponse obtener(Long usuarioId, Long id) {
        return ExistenciaResponse.de(buscar(usuarioId, id));
    }

    @Transactional
    public ExistenciaResponse crear(Long usuarioId, ExistenciaRequest request) {
        Existencia existencia = new Existencia();
        existencia.setUsuario(usuarios.getReferenceById(usuarioId));
        aplicar(usuarioId, existencia, request);
        return ExistenciaResponse.de(existencias.saveAndFlush(existencia));
    }

    @Transactional
    public ExistenciaResponse actualizar(Long usuarioId, Long id, ExistenciaRequest request) {
        Existencia existencia = buscar(usuarioId, id);
        aplicar(usuarioId, existencia, request);
        return ExistenciaResponse.de(existencias.saveAndFlush(existencia));
    }

    /**
     * Lo que se busca para sumar una compra a una existencia que ya hay. {@code ubicacionId} y {@code fechaCaducidad}
     * nulos valen para cualquiera; {@code ubicacionPreferida} solo decide entre varias que coinciden.
     */
    public record Coincidencia(Long productoId, Long unidadId, Long ubicacionId, LocalDate fechaCaducidad,
                               Long ubicacionPreferida) {
    }

    /**
     * Suma {@code cantidad} a la existencia sin abrir que coincide, si la hay, y apunta {@code fechaCompra} como su
     * última compra. Así comprar lo que ya está en la despensa no crea una segunda línea.
     */
    @Transactional
    public Optional<ExistenciaResponse> sumarSiYaHay(Long usuarioId, Coincidencia c, BigDecimal cantidad,
                                                     LocalDate fechaCompra) {
        // Una ubicación ajena es un 404, aunque al final no haga falta para sumar.
        for (Long ubicacionId : new Long[]{c.ubicacionId(), c.ubicacionPreferida()}) {
            if (ubicacionId != null) {
                ubicaciones.buscar(usuarioId, ubicacionId);
            }
        }
        return existencias.buscarParaSumar(usuarioId, c.productoId(), c.unidadId(), c.ubicacionId(),
                        c.fechaCaducidad(), c.ubicacionPreferida())
                .stream().findFirst()
                .map(existencia -> {
                    existencia.setCantidad(existencia.getCantidad().add(cantidad));
                    existencia.setFechaCompra(fechaCompra);
                    return ExistenciaResponse.de(existencias.saveAndFlush(existencia));
                });
    }

    @Transactional
    public void borrar(Long usuarioId, Long id) {
        existencias.delete(buscar(usuarioId, id));
    }

    private Existencia buscar(Long usuarioId, Long id) {
        return existencias.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("ninguna existencia", id));
    }

    private void aplicar(Long usuarioId, Existencia existencia, ExistenciaRequest request) {
        Producto producto = resolverProducto(usuarioId, request);
        existencia.setProducto(producto);
        existencia.setUnidad(resolverUnidad(request.unidadId(), producto));
        existencia.setUbicacion(request.ubicacionId() == null ? null : ubicaciones.buscar(usuarioId, request.ubicacionId()));
        existencia.setCantidad(request.cantidad());
        existencia.setFechaCaducidad(request.fechaCaducidad());
        existencia.setFechaCompra(request.fechaCompra());
        existencia.setAbierto(Boolean.TRUE.equals(request.abierto()));
        existencia.setNotas(request.notas() == null || request.notas().isBlank() ? null : request.notas().trim());
    }

    private Producto resolverProducto(Long usuarioId, ExistenciaRequest request) {
        boolean hayNombre = request.nombreProducto() != null && !request.nombreProducto().isBlank();
        if ((request.productoId() == null) == !hayNombre) {
            throw new PeticionNoValidaException("Indica el producto con productoId o con nombreProducto, solo uno de los dos");
        }
        if (request.productoId() != null) {
            return productos.findVisible(request.productoId(), usuarioId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("ningún producto", request.productoId()));
        }
        String nombre = request.nombreProducto().trim();
        return productos.findVisiblesPorNombre(nombre, usuarioId).stream().findFirst()
                .orElseGet(() -> crearProductoPropio(usuarioId, nombre, request.categoriaId(), request.unidadId()));
    }

    private Producto crearProductoPropio(Long usuarioId, String nombre, Long categoriaId, Long unidadId) {
        Producto producto = new Producto();
        producto.setUsuario(usuarios.getReferenceById(usuarioId));
        producto.setNombre(nombre);
        if (categoriaId != null) {
            producto.setCategoria(categorias.findById(categoriaId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("ninguna categoría", categoriaId)));
        }
        if (unidadId != null) {
            producto.setUnidadDefecto(buscarUnidad(unidadId));
        }
        return productos.save(producto);
    }

    private UnidadMedida resolverUnidad(Long unidadId, Producto producto) {
        if (unidadId != null) {
            return buscarUnidad(unidadId);
        }
        if (producto.getUnidadDefecto() == null) {
            throw new PeticionNoValidaException("Indica unidadId: el producto no tiene unidad por defecto");
        }
        return producto.getUnidadDefecto();
    }

    private UnidadMedida buscarUnidad(Long unidadId) {
        return unidades.findById(unidadId)
                .orElseThrow(() -> new RecursoNoEncontradoException("ninguna unidad", unidadId));
    }
}

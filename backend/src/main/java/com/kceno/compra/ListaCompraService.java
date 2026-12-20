package com.kceno.compra;

import com.kceno.catalogo.Producto;
import com.kceno.catalogo.ProductoRepository;
import com.kceno.catalogo.UnidadMedida;
import com.kceno.catalogo.UnidadMedidaRepository;
import com.kceno.common.PeticionNoValidaException;
import com.kceno.common.RecursoNoEncontradoException;
import com.kceno.inventario.ExistenciaRequest;
import com.kceno.inventario.ExistenciaResponse;
import com.kceno.inventario.ExistenciaService;
import com.kceno.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ListaCompraService {

    /** Unidad que se usa al pasar a la despensa un item que no tiene unidad ni la tiene su producto. */
    static final String UNIDAD_POR_DEFECTO = "ud";

    private final ListaCompraRepository listas;
    private final ProductoRepository productos;
    private final UnidadMedidaRepository unidades;
    private final UsuarioRepository usuarios;
    private final ExistenciaService existencias;

    public ListaCompraService(ListaCompraRepository listas, ProductoRepository productos,
                              UnidadMedidaRepository unidades, UsuarioRepository usuarios,
                              ExistenciaService existencias) {
        this.listas = listas;
        this.productos = productos;
        this.unidades = unidades;
        this.usuarios = usuarios;
        this.existencias = existencias;
    }

    // ---------- Listas ----------

    @Transactional(readOnly = true)
    public List<ListaCompraResponse> listar(Long usuarioId, EstadoListaCompra estado) {
        return listas.buscar(usuarioId, estado).stream().map(ListaCompraResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ListaCompraResponse obtener(Long usuarioId, Long id) {
        return ListaCompraResponse.de(buscar(usuarioId, id));
    }

    @Transactional
    public ListaCompraResponse crear(Long usuarioId, ListaCompraRequest request) {
        ListaCompra lista = new ListaCompra();
        lista.setUsuario(usuarios.getReferenceById(usuarioId));
        lista.setNombre(request.nombre().trim());
        return ListaCompraResponse.de(listas.saveAndFlush(lista));
    }

    @Transactional
    public ListaCompraResponse actualizar(Long usuarioId, Long id, ListaCompraRequest request) {
        ListaCompra lista = buscar(usuarioId, id);
        lista.setNombre(request.nombre().trim());
        if (request.estado() != null) {
            cambiarEstado(lista, request.estado());
        }
        listas.flush();
        return ListaCompraResponse.de(lista);
    }

    /** Borra la lista con todos sus items. */
    @Transactional
    public void borrar(Long usuarioId, Long id) {
        listas.delete(buscar(usuarioId, id));
    }

    // ---------- Items ----------

    @Transactional
    public ListaCompraItemResponse anadirItem(Long usuarioId, Long listaId, ListaCompraItemRequest request) {
        ListaCompra lista = buscar(usuarioId, listaId);
        ListaCompraItem item = new ListaCompraItem();
        aplicar(usuarioId, item, request);
        lista.addItem(item);
        listas.flush(); // La lista ya está gestionada: el flush inserta el item y le da id.
        return ListaCompraItemResponse.de(item);
    }

    @Transactional
    public ListaCompraItemResponse actualizarItem(Long usuarioId, Long listaId, Long itemId, ListaCompraItemRequest request) {
        ListaCompra lista = buscar(usuarioId, listaId);
        ListaCompraItem item = buscarItem(lista, itemId);
        aplicar(usuarioId, item, request);
        if (request.comprado() != null) {
            item.setComprado(request.comprado());
        }
        listas.flush();
        return ListaCompraItemResponse.de(item);
    }

    @Transactional
    public ListaCompraItemResponse marcarComprado(Long usuarioId, Long listaId, Long itemId, boolean comprado) {
        ListaCompra lista = buscar(usuarioId, listaId);
        ListaCompraItem item = buscarItem(lista, itemId);
        item.setComprado(comprado);
        listas.flush();
        return ListaCompraItemResponse.de(item);
    }

    @Transactional
    public void quitarItem(Long usuarioId, Long listaId, Long itemId) {
        ListaCompra lista = buscar(usuarioId, listaId);
        lista.getItems().remove(buscarItem(lista, itemId));
    }

    // ---------- Pasar a la despensa ----------

    /**
     * Crea una existencia por cada item comprado elegido (todos los comprados si no se elige ninguno) y los quita de la
     * lista. Si la lista se queda vacía y estaba activa, pasa a completada.
     */
    @Transactional
    public PasarADespensaResponse pasarADespensa(Long usuarioId, Long listaId, PasarADespensaRequest request) {
        ListaCompra lista = buscar(usuarioId, listaId);
        Long ubicacionPorDefecto = request == null ? null : request.ubicacionId();
        List<PasarADespensaRequest.Item> elegidos = request == null || request.items() == null || request.items().isEmpty()
                ? lista.getItems().stream().filter(ListaCompraItem::isComprado).sorted(Comparator.comparing(ListaCompraItem::getId))
                        .map(i -> new PasarADespensaRequest.Item(i.getId(), null, null)).toList()
                : request.items();
        if (elegidos.isEmpty()) {
            throw new PeticionNoValidaException("No hay nada marcado como comprado que pasar a la despensa");
        }
        Set<Long> vistos = new HashSet<>();
        LocalDate hoy = LocalDate.now();
        List<ListaCompraItem> pasados = new ArrayList<>();
        List<ExistenciaResponse> creadas = new ArrayList<>();
        for (PasarADespensaRequest.Item elegido : elegidos) {
            if (!vistos.add(elegido.itemId())) {
                throw new PeticionNoValidaException("El item " + elegido.itemId() + " está repetido");
            }
            ListaCompraItem item = buscarItem(lista, elegido.itemId());
            if (!item.isComprado()) {
                throw new PeticionNoValidaException("El item " + item.getId() + " (" + item.getNombre()
                        + ") no está marcado como comprado");
            }
            creadas.add(pasar(usuarioId, item, elegido, ubicacionPorDefecto, hoy));
            pasados.add(item);
        }

        lista.getItems().removeAll(pasados);
        if (lista.getItems().isEmpty() && lista.getEstado() == EstadoListaCompra.ACTIVA) {
            cambiarEstado(lista, EstadoListaCompra.COMPLETADA);
        }
        listas.flush();
        return new PasarADespensaResponse(ListaCompraResponse.de(lista), creadas);
    }

    /**
     * Si ya hay en la despensa una existencia sin abrir del mismo producto y unidad, le suma la cantidad; si no, crea una.
     * Para buscarla solo cuentan la ubicación y la caducidad indicadas en el propio item: la ubicación por defecto de la
     * petición es para lo nuevo, aunque entre varias coincidencias se prefiere la que está en ella.
     */
    private ExistenciaResponse pasar(Long usuarioId, ListaCompraItem item, PasarADespensaRequest.Item elegido,
                                     Long ubicacionPorDefecto, LocalDate hoy) {
        Producto producto = item.getProducto() != null ? item.getProducto() : productoPorNombre(usuarioId, item.getNombre());
        UnidadMedida unidad = item.getUnidad() != null ? item.getUnidad()
                : producto != null && producto.getUnidadDefecto() != null ? producto.getUnidadDefecto()
                : unidades.findByCodigo(UNIDAD_POR_DEFECTO)
                        .orElseThrow(() -> new IllegalStateException("Falta la unidad " + UNIDAD_POR_DEFECTO));
        BigDecimal cantidad = item.getCantidad() != null ? item.getCantidad() : BigDecimal.ONE;
        Long ubicacionId = elegido.ubicacionId() != null ? elegido.ubicacionId() : ubicacionPorDefecto;

        if (producto != null) {
            var coincidencia = new ExistenciaService.Coincidencia(producto.getId(), unidad.getId(),
                    elegido.ubicacionId(), elegido.fechaCaducidad(), ubicacionPorDefecto);
            var sumada = existencias.sumarSiYaHay(usuarioId, coincidencia, cantidad, hoy);
            if (sumada.isPresent()) {
                return sumada.get();
            }
        }
        // Sin producto se pasa el nombre y la despensa crea un producto propio con él.
        return existencias.crear(usuarioId, new ExistenciaRequest(producto == null ? null : producto.getId(),
                producto == null ? item.getNombre() : null, null, cantidad, unidad.getId(), ubicacionId,
                elegido.fechaCaducidad(), hoy, false, null));
    }

    // ---------- Auxiliares ----------

    private ListaCompra buscar(Long usuarioId, Long id) {
        return listas.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("ninguna lista de la compra", id));
    }

    private static ListaCompraItem buscarItem(ListaCompra lista, Long itemId) {
        return lista.getItems().stream().filter(i -> i.getId().equals(itemId)).findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("ningún item en esta lista", itemId));
    }

    private static void cambiarEstado(ListaCompra lista, EstadoListaCompra estado) {
        if (lista.getEstado() == estado) {
            return;
        }
        lista.setEstado(estado);
        lista.setCompletadaAt(estado == EstadoListaCompra.COMPLETADA ? LocalDateTime.now() : null);
    }

    private void aplicar(Long usuarioId, ListaCompraItem item, ListaCompraItemRequest request) {
        boolean hayNombre = request.nombre() != null && !request.nombre().isBlank();
        if (request.productoId() == null && !hayNombre) {
            throw new PeticionNoValidaException("Indica el producto con productoId o con nombre");
        }
        Producto producto;
        if (request.productoId() != null) {
            producto = productos.findVisible(request.productoId(), usuarioId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("ningún producto", request.productoId()));
        } else {
            producto = productoPorNombre(usuarioId, request.nombre().trim());
        }
        item.setProducto(producto);
        item.setNombre(hayNombre ? request.nombre().trim() : producto.getNombre());
        item.setCantidad(request.cantidad());
        if (request.unidadId() != null) {
            item.setUnidad(unidades.findById(request.unidadId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("ninguna unidad", request.unidadId())));
        } else {
            item.setUnidad(producto == null ? null : producto.getUnidadDefecto());
        }
    }

    private Producto productoPorNombre(Long usuarioId, String nombre) {
        return productos.findVisiblesPorNombre(nombre, usuarioId).stream().findFirst().orElse(null);
    }
}

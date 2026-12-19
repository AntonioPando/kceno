package com.kceno.compra;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/** La lista con sus items: primero los que faltan por comprar y después los comprados, cada grupo por orden de alta. */
public record ListaCompraResponse(Long id, String nombre, EstadoListaCompra estado, int totalItems, int itemsComprados,
                                  List<ListaCompraItemResponse> items, LocalDateTime completadaAt,
                                  LocalDateTime createdAt, LocalDateTime updatedAt) {

    private static final Comparator<ListaCompraItem> ORDEN =
            Comparator.comparing(ListaCompraItem::isComprado).thenComparing(ListaCompraItem::getId);

    public static ListaCompraResponse de(ListaCompra l) {
        List<ListaCompraItemResponse> items = l.getItems().stream().sorted(ORDEN).map(ListaCompraItemResponse::de).toList();
        int comprados = (int) items.stream().filter(ListaCompraItemResponse::comprado).count();
        return new ListaCompraResponse(l.getId(), l.getNombre(), l.getEstado(), items.size(), comprados, items,
                l.getCompletadaAt(), l.getCreatedAt(), l.getUpdatedAt());
    }
}

package com.kceno.compra;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ListaCompraRepository extends JpaRepository<ListaCompra, Long> {

    /** Listas del usuario, las más recientes primero. Con {@code estado} nulo se devuelven todas. */
    @Query("""
            select distinct l from ListaCompra l
            left join fetch l.items
            where l.usuario.id = :usuarioId and (:estado is null or l.estado = :estado)
            order by l.createdAt desc, l.id desc
            """)
    List<ListaCompra> buscar(@Param("usuarioId") Long usuarioId, @Param("estado") EstadoListaCompra estado);

    Optional<ListaCompra> findByIdAndUsuarioId(Long id, Long usuarioId);
}

package com.kceno.catalogo;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /** Productos que ve un usuario: los del catálogo común y los suyos propios. */
    @Query("""
            select p from Producto p
            left join fetch p.categoria
            left join fetch p.unidadDefecto
            where (p.usuario is null or p.usuario.id = :usuarioId)
              and (:texto is null or lower(p.nombre) like lower(concat('%', :texto, '%')))
            order by p.nombre
            """)
    List<Producto> buscarVisibles(@Param("usuarioId") Long usuarioId, @Param("texto") String texto, Pageable pagina);

    @Query("select p from Producto p where p.id = :id and (p.usuario is null or p.usuario.id = :usuarioId)")
    Optional<Producto> findVisible(@Param("id") Long id, @Param("usuarioId") Long usuarioId);

    /** Busca por nombre exacto (sin distinguir mayúsculas), dando preferencia al producto propio sobre el común. */
    @Query("""
            select p from Producto p
            where lower(p.nombre) = lower(:nombre) and (p.usuario is null or p.usuario.id = :usuarioId)
            order by case when p.usuario is null then 1 else 0 end
            """)
    List<Producto> findVisiblesPorNombre(@Param("nombre") String nombre, @Param("usuarioId") Long usuarioId);
}

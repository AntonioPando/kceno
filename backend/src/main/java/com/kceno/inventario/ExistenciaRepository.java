package com.kceno.inventario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExistenciaRepository extends JpaRepository<Existencia, Long> {

    /** Existencias del usuario, las que caducan antes primero y las que no tienen fecha al final. Los filtros nulos no se aplican. */
    @Query("""
            select e from Existencia e
            join fetch e.producto p
            left join fetch p.categoria
            left join fetch p.unidadDefecto
            join fetch e.unidad
            left join fetch e.ubicacion u
            where e.usuario.id = :usuarioId
              and (:ubicacionId is null or u.id = :ubicacionId)
              and (:tipo is null or u.tipo = :tipo)
              and (:caducaAntesDe is null or e.fechaCaducidad <= :caducaAntesDe)
              and (:texto is null or lower(p.nombre) like lower(concat('%', :texto, '%')))
            order by e.fechaCaducidad asc nulls last, p.nombre asc, e.id asc
            """)
    List<Existencia> buscar(@Param("usuarioId") Long usuarioId,
                            @Param("ubicacionId") Long ubicacionId,
                            @Param("tipo") TipoUbicacion tipo,
                            @Param("caducaAntesDe") LocalDate caducaAntesDe,
                            @Param("texto") String texto);

    Optional<Existencia> findByIdAndUsuarioId(Long id, Long usuarioId);
}

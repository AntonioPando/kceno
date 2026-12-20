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

    /**
     * Existencias sin abrir del mismo producto y unidad a las que se puede sumar lo comprado. Una ubicación o una fecha
     * de caducidad nulas no restringen. Primero las que están en {@code ubicacionPreferida}, después las que no tienen
     * fecha de caducidad y luego las que caducan antes.
     */
    @Query("""
            select e from Existencia e
            left join e.ubicacion u
            where e.usuario.id = :usuarioId
              and e.producto.id = :productoId
              and e.unidad.id = :unidadId
              and e.abierto = false
              and (:ubicacionId is null or u.id = :ubicacionId)
              and (:fechaCaducidad is null or e.fechaCaducidad = :fechaCaducidad)
            order by case when :ubicacionPreferida is not null and u.id = :ubicacionPreferida then 0 else 1 end,
                     e.fechaCaducidad asc nulls first, e.id asc
            """)
    List<Existencia> buscarParaSumar(@Param("usuarioId") Long usuarioId,
                                     @Param("productoId") Long productoId,
                                     @Param("unidadId") Long unidadId,
                                     @Param("ubicacionId") Long ubicacionId,
                                     @Param("fechaCaducidad") LocalDate fechaCaducidad,
                                     @Param("ubicacionPreferida") Long ubicacionPreferida);
}

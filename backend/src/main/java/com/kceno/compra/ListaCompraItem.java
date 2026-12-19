package com.kceno.compra;

import com.kceno.catalogo.Producto;
import com.kceno.catalogo.UnidadMedida;
import com.kceno.recomendacion.Recomendacion;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "lista_compra_item")
@Getter
@Setter
@NoArgsConstructor
public class ListaCompraItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lista_compra_id", nullable = false)
    private ListaCompra listaCompra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidad_id")
    private UnidadMedida unidad;

    /** Recomendación de la que sale este item, si su origen es RECOMENDACION. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recomendacion_id")
    private Recomendacion recomendacion;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(precision = 10, scale = 2)
    private BigDecimal cantidad;

    @Column(nullable = false)
    private boolean comprado = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrigenItem origen = OrigenItem.MANUAL;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}

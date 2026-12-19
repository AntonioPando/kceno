package com.kceno.recomendacion;

import com.kceno.usuario.Usuario;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Plato propuesto por la IA para un tipo de comida. */
@Entity
@Table(name = "recomendacion")
@Getter
@Setter
@NoArgsConstructor
public class Recomendacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_comida", nullable = false)
    private TipoComida tipoComida;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(columnDefinition = "TEXT")
    private String instrucciones;

    @Column(name = "tiempo_min")
    private Short tiempoMin;

    @JdbcTypeCode(SqlTypes.TINYINT)
    private Integer raciones;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoRecomendacion estado = EstadoRecomendacion.SUGERIDA;

    @JdbcTypeCode(SqlTypes.TINYINT)
    private Integer valoracion;

    @Column(name = "modelo_ia", length = 100)
    private String modeloIa;

    /** Inventario y preferencias que se enviaron a la IA, en JSON. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "contexto_json")
    private String contextoJson;

    @OneToMany(mappedBy = "recomendacion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecomendacionIngrediente> ingredientes = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public void addIngrediente(RecomendacionIngrediente ingrediente) {
        ingrediente.setRecomendacion(this);
        ingredientes.add(ingrediente);
    }
}

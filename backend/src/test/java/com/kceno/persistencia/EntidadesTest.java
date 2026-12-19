package com.kceno.persistencia;

import com.kceno.TestcontainersConfiguration;
import com.kceno.catalogo.*;
import com.kceno.compra.*;
import com.kceno.inventario.*;
import com.kceno.recomendacion.*;
import com.kceno.usuario.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/** Guarda y relee un caso completo para comprobar que las entidades encajan con el esquema de MySQL. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class EntidadesTest {

    @Autowired
    EntityManager em;
    @Autowired
    UnidadMedidaRepository unidades;
    @Autowired
    CategoriaRepository categorias;

    @Test
    void losDatosInicialesEstanCargados() {
        assertThat(unidades.count()).isEqualTo(6);
        assertThat(categorias.count()).isEqualTo(15);
    }

    @Test
    void despensaRecomendacionYListaDeLaCompra() {
        Usuario usuario = new Usuario();
        usuario.setEmail("entidades@kceno.test");
        usuario.setNombre("Antonio");
        usuario.setPasswordHash("{noop}x");
        em.persist(usuario);

        PreferenciaAlimentaria pref = new PreferenciaAlimentaria();
        pref.setUsuario(usuario);
        pref.setTipo(TipoPreferencia.ALERGIA);
        pref.setValor("frutos secos");
        em.persist(pref);

        UnidadMedida gramos = unidades.findAll().stream().filter(u -> u.getCodigo().equals("g")).findFirst().orElseThrow();
        Categoria lacteos = categorias.findAll().stream().filter(c -> c.getNombre().startsWith("Lácteos")).findFirst().orElseThrow();

        Producto queso = new Producto();
        queso.setUsuario(usuario);
        queso.setCategoria(lacteos);
        queso.setUnidadDefecto(gramos);
        queso.setNombre("Queso manchego");
        em.persist(queso);

        Ubicacion nevera = new Ubicacion();
        nevera.setUsuario(usuario);
        nevera.setNombre("Nevera");
        nevera.setTipo(TipoUbicacion.NEVERA);
        em.persist(nevera);

        Existencia existencia = new Existencia();
        existencia.setUsuario(usuario);
        existencia.setProducto(queso);
        existencia.setUbicacion(nevera);
        existencia.setUnidad(gramos);
        existencia.setCantidad(new BigDecimal("250.00"));
        existencia.setFechaCaducidad(LocalDate.now().plusDays(10));
        em.persist(existencia);

        Recomendacion rec = new Recomendacion();
        rec.setUsuario(usuario);
        rec.setTipoComida(TipoComida.CENA);
        rec.setTitulo("Tortilla con queso");
        rec.setRaciones(2);
        rec.setTiempoMin((short) 15);
        rec.setContextoJson("{\"existencias\": [\"Queso manchego\"]}");
        RecomendacionIngrediente ing = new RecomendacionIngrediente();
        ing.setNombre("Queso manchego");
        ing.setProducto(queso);
        ing.setUnidad(gramos);
        ing.setCantidad(new BigDecimal("50"));
        ing.setDisponible(true);
        rec.addIngrediente(ing);
        RecomendacionIngrediente huevos = new RecomendacionIngrediente();
        huevos.setNombre("Huevos");
        rec.addIngrediente(huevos);
        em.persist(rec);

        ListaCompra lista = new ListaCompra();
        lista.setUsuario(usuario);
        lista.setNombre("Semana");
        ListaCompraItem item = new ListaCompraItem();
        item.setNombre("Huevos");
        item.setOrigen(OrigenItem.RECOMENDACION);
        item.setRecomendacion(rec);
        lista.addItem(item);
        em.persist(lista);

        em.flush();
        em.clear();

        Recomendacion leida = em.find(Recomendacion.class, rec.getId());
        assertThat(leida.getEstado()).isEqualTo(EstadoRecomendacion.SUGERIDA);
        assertThat(leida.getRaciones()).isEqualTo(2);
        assertThat(leida.getContextoJson()).contains("Queso manchego");
        assertThat(leida.getIngredientes()).hasSize(2);
        assertThat(leida.getCreatedAt()).isNotNull();

        ListaCompra listaLeida = em.find(ListaCompra.class, lista.getId());
        assertThat(listaLeida.getEstado()).isEqualTo(EstadoListaCompra.ACTIVA);
        assertThat(listaLeida.getItems()).singleElement()
                .satisfies(i -> assertThat(i.getRecomendacion().getId()).isEqualTo(rec.getId()));

        Existencia existenciaLeida = em.find(Existencia.class, existencia.getId());
        assertThat(existenciaLeida.getCantidad()).isEqualByComparingTo("250");
        assertThat(existenciaLeida.getUbicacion().getTipo()).isEqualTo(TipoUbicacion.NEVERA);
    }
}

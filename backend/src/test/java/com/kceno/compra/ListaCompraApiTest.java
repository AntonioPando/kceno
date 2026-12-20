package com.kceno.compra;

import com.jayway.jsonpath.JsonPath;
import com.kceno.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ListaCompraApiTest {

    @Autowired
    MockMvc mvc;

    String token;

    @BeforeEach
    void registrarUsuario() throws Exception {
        token = registrar();
    }

    private String registrar() throws Exception {
        String body = """
                {"email": "compra-%s@kceno.test", "password": "contraseña-segura", "nombre": "Antonio"}
                """.formatted(UUID.randomUUID());
        String respuesta = mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    private ResultActions hacer(MockHttpServletRequestBuilder peticion, String token, String json) throws Exception {
        if (token != null) {
            peticion.header("Authorization", "Bearer " + token);
        }
        if (json != null) {
            peticion.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(peticion);
    }

    private ResultActions hacer(MockHttpServletRequestBuilder peticion, String json) throws Exception {
        return hacer(peticion, token, json);
    }

    private Integer idDe(ResultActions resultado) throws Exception {
        return JsonPath.read(resultado.andReturn().getResponse().getContentAsString(), "$.id");
    }

    private Integer ubicacion(String tipo) throws Exception {
        String json = hacer(get("/api/ubicaciones"), null).andReturn().getResponse().getContentAsString();
        List<Integer> ids = JsonPath.read(json, "$[?(@.tipo == '" + tipo + "')].id");
        return ids.getFirst();
    }

    private Integer unidad(String codigo) throws Exception {
        String json = hacer(get("/api/unidades"), null).andReturn().getResponse().getContentAsString();
        List<Integer> ids = JsonPath.read(json, "$[?(@.codigo == '" + codigo + "')].id");
        return ids.getFirst();
    }

    private Integer nuevaLista(String nombre) throws Exception {
        return idDe(hacer(post("/api/listas-compra"), "{\"nombre\": \"" + nombre + "\"}").andExpect(status().isCreated()));
    }

    private Integer anadir(Integer lista, String json) throws Exception {
        return idDe(hacer(post("/api/listas-compra/" + lista + "/items"), json).andExpect(status().isCreated()));
    }

    @Test
    void crudDeListas() throws Exception {
        Integer id = idDe(hacer(post("/api/listas-compra"), """
                {"nombre": "  Mercadona  "}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Mercadona"))
                .andExpect(jsonPath("$.estado").value("ACTIVA"))
                .andExpect(jsonPath("$.totalItems").value(0))
                .andExpect(jsonPath("$.items", hasSize(0))));
        Integer otra = nuevaLista("Frutería");

        hacer(put("/api/listas-compra/" + otra), """
                {"nombre": "Frutería del barrio", "estado": "ARCHIVADA"}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Frutería del barrio"))
                .andExpect(jsonPath("$.estado").value("ARCHIVADA"));

        hacer(get("/api/listas-compra"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nombre", contains("Frutería del barrio", "Mercadona")));
        hacer(get("/api/listas-compra").param("estado", "ACTIVA"), null)
                .andExpect(jsonPath("$[*].id", contains(id)));

        hacer(put("/api/listas-compra/" + id), """
                {"nombre": "Mercadona", "estado": "COMPLETADA"}
                """).andExpect(jsonPath("$.completadaAt", notNullValue()));
        hacer(put("/api/listas-compra/" + id), """
                {"nombre": "Mercadona", "estado": "ACTIVA"}
                """).andExpect(jsonPath("$.completadaAt").value(nullValue()));

        anadir(id, "{\"nombre\": \"Pan\"}");
        hacer(delete("/api/listas-compra/" + id), null).andExpect(status().isNoContent());
        hacer(get("/api/listas-compra/" + id), null).andExpect(status().isNotFound());
    }

    @Test
    void anadirEditarMarcarYQuitarItems() throws Exception {
        Integer lista = nuevaLista("Semana");
        Integer kg = unidad("kg");

        // Un producto que ya tiene el usuario en la despensa: el item se enlaza a él por el nombre.
        Integer arroz = JsonPath.read(hacer(post("/api/existencias"), """
                {"nombreProducto": "Arroz", "cantidad": 1, "unidadId": %d}
                """.formatted(kg)).andReturn().getResponse().getContentAsString(), "$.producto.id");

        Integer pan = idDe(hacer(post("/api/listas-compra/" + lista + "/items"), """
                {"nombre": "  Pan de pueblo  "}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Pan de pueblo"))
                .andExpect(jsonPath("$.producto").value(nullValue()))
                .andExpect(jsonPath("$.cantidad").value(nullValue()))
                .andExpect(jsonPath("$.comprado").value(false))
                .andExpect(jsonPath("$.origen").value("MANUAL")));

        Integer item = idDe(hacer(post("/api/listas-compra/" + lista + "/items"), """
                {"nombre": "arroz", "cantidad": 2, "unidadId": %d}
                """.formatted(kg))
                .andExpect(jsonPath("$.producto.id").value(arroz))
                .andExpect(jsonPath("$.unidad.codigo").value("kg")));

        hacer(put("/api/listas-compra/" + lista + "/items/" + item), """
                {"productoId": %d, "cantidad": 3}
                """.formatted(arroz))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Arroz"))
                .andExpect(jsonPath("$.cantidad").value(3))
                .andExpect(jsonPath("$.comprado").value(false));

        hacer(put("/api/listas-compra/" + lista + "/items/" + pan + "/comprado"), """
                {"comprado": true}
                """).andExpect(status().isOk()).andExpect(jsonPath("$.comprado").value(true));

        // Los pendientes van primero y los comprados al final.
        hacer(get("/api/listas-compra/" + lista), null)
                .andExpect(jsonPath("$.totalItems").value(2))
                .andExpect(jsonPath("$.itemsComprados").value(1))
                .andExpect(jsonPath("$.items[*].nombre", contains("Arroz", "Pan de pueblo")));

        hacer(put("/api/listas-compra/" + lista + "/items/" + pan + "/comprado"), """
                {"comprado": false}
                """).andExpect(jsonPath("$.comprado").value(false));

        hacer(delete("/api/listas-compra/" + lista + "/items/" + pan), null).andExpect(status().isNoContent());
        hacer(get("/api/listas-compra/" + lista), null).andExpect(jsonPath("$.items[*].id", contains(item)));
        hacer(delete("/api/listas-compra/" + lista + "/items/" + pan), null).andExpect(status().isNotFound());
    }

    @Test
    void pasarLoCompradoALaDespensa() throws Exception {
        Integer lista = nuevaLista("Súper");
        Integer nevera = ubicacion("NEVERA");
        Integer despensa = ubicacion("DESPENSA");
        Integer litros = unidad("l");

        Integer leche = anadir(lista, "{\"nombre\": \"Leche\", \"cantidad\": 6, \"unidadId\": %d}".formatted(litros));
        Integer huevos = anadir(lista, "{\"nombre\": \"Huevos\"}");
        Integer tomates = anadir(lista, "{\"nombre\": \"Tomates\", \"cantidad\": 1}");
        for (Integer item : List.of(leche, huevos)) {
            hacer(put("/api/listas-compra/" + lista + "/items/" + item + "/comprado"), "{\"comprado\": true}");
        }

        String hoy = LocalDate.now().toString();
        hacer(post("/api/listas-compra/" + lista + "/pasar-a-despensa"), """
                {"ubicacionId": %d, "items": [
                    {"itemId": %d, "ubicacionId": %d, "fechaCaducidad": "2027-01-15"},
                    {"itemId": %d}
                ]}
                """.formatted(despensa, leche, nevera, huevos))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.existencias", hasSize(2)))
                .andExpect(jsonPath("$.existencias[0].producto.nombre").value("Leche"))
                .andExpect(jsonPath("$.existencias[0].cantidad").value(6))
                .andExpect(jsonPath("$.existencias[0].unidad.codigo").value("l"))
                .andExpect(jsonPath("$.existencias[0].ubicacion.id").value(nevera))
                .andExpect(jsonPath("$.existencias[0].fechaCaducidad").value("2027-01-15"))
                .andExpect(jsonPath("$.existencias[0].fechaCompra").value(hoy))
                // Sin cantidad ni unidad: 1 unidad, en la ubicación por defecto de la petición.
                .andExpect(jsonPath("$.existencias[1].producto.nombre").value("Huevos"))
                .andExpect(jsonPath("$.existencias[1].cantidad").value(1))
                .andExpect(jsonPath("$.existencias[1].unidad.codigo").value("ud"))
                .andExpect(jsonPath("$.existencias[1].ubicacion.id").value(despensa))
                .andExpect(jsonPath("$.lista.items[*].nombre", contains("Tomates")))
                .andExpect(jsonPath("$.lista.estado").value("ACTIVA"));

        hacer(get("/api/existencias"), null)
                .andExpect(jsonPath("$[*].producto.nombre", containsInAnyOrder("Leche", "Huevos")));

        // Lo que no está comprado no se puede pasar, y sin nada comprado no hay nada que pasar.
        hacer(post("/api/listas-compra/" + lista + "/pasar-a-despensa"), """
                {"items": [{"itemId": %d}]}
                """.formatted(tomates)).andExpect(status().isBadRequest());
        hacer(post("/api/listas-compra/" + lista + "/pasar-a-despensa"), null).andExpect(status().isBadRequest());

        // Sin cuerpo pasan todos los comprados; la lista se queda vacía y se da por completada.
        hacer(put("/api/listas-compra/" + lista + "/items/" + tomates + "/comprado"), "{\"comprado\": true}");
        hacer(post("/api/listas-compra/" + lista + "/pasar-a-despensa"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.existencias[*].producto.nombre", contains("Tomates")))
                .andExpect(jsonPath("$.existencias[0].ubicacion").value(nullValue()))
                .andExpect(jsonPath("$.lista.items", hasSize(0)))
                .andExpect(jsonPath("$.lista.estado").value("COMPLETADA"))
                .andExpect(jsonPath("$.lista.completadaAt", notNullValue()));

        // El segundo paso reutiliza el producto creado la primera vez en lugar de duplicarlo.
        Integer otraLista = nuevaLista("Otra");
        Integer masLeche = anadir(otraLista, "{\"nombre\": \"leche\"}");
        hacer(get("/api/listas-compra/" + otraLista), null)
                .andExpect(jsonPath("$.items[0].producto.nombre").value("Leche"));
        hacer(put("/api/listas-compra/" + otraLista + "/items/" + masLeche + "/comprado"), "{\"comprado\": true}");
        hacer(post("/api/listas-compra/" + otraLista + "/pasar-a-despensa"), "{}")
                .andExpect(jsonPath("$.existencias[0].producto.nombre").value("Leche"));
        String productos = hacer(get("/api/productos").param("q", "leche"), null)
                .andReturn().getResponse().getContentAsString();
        List<Object> propios = JsonPath.read(productos, "$[?(@.propio == true)]");
        org.assertj.core.api.Assertions.assertThat(propios).hasSize(1);
    }

    private Integer comprar(String itemJson) throws Exception {
        Integer lista = nuevaLista("Compra " + UUID.randomUUID());
        Integer item = anadir(lista, itemJson);
        hacer(put("/api/listas-compra/" + lista + "/items/" + item + "/comprado"), "{\"comprado\": true}");
        return lista;
    }

    @Test
    void loQueYaEstaEnLaDespensaSeSumaEnLugarDeDuplicarse() throws Exception {
        Integer nevera = ubicacion("NEVERA");
        Integer despensa = ubicacion("DESPENSA");
        Integer litros = unidad("l");
        Integer leche = idDe(hacer(post("/api/existencias"), """
                {"nombreProducto": "Leche", "cantidad": 2, "unidadId": %d, "ubicacionId": %d,
                 "fechaCaducidad": "2027-01-10"}
                """.formatted(litros, nevera)));

        // Como hace el front: ubicación general Despensa y nada indicado en el item. Se suma a la de la nevera.
        Integer lista = comprar("{\"nombre\": \"leche\", \"cantidad\": 6, \"unidadId\": %d}".formatted(litros));
        String item = JsonPath.read(hacer(get("/api/listas-compra/" + lista), null).andReturn().getResponse()
                .getContentAsString(), "$.items[0].id").toString();
        hacer(post("/api/listas-compra/" + lista + "/pasar-a-despensa"), """
                {"ubicacionId": %d, "items": [{"itemId": %s}]}
                """.formatted(despensa, item))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.existencias[0].id").value(leche))
                .andExpect(jsonPath("$.existencias[0].cantidad").value(8))
                .andExpect(jsonPath("$.existencias[0].ubicacion.id").value(nevera))
                .andExpect(jsonPath("$.existencias[0].fechaCaducidad").value("2027-01-10"))
                .andExpect(jsonPath("$.existencias[0].fechaCompra").value(LocalDate.now().toString()));
        hacer(get("/api/existencias"), null).andExpect(jsonPath("$", hasSize(1)));

        // Otra caducidad, otra ubicación indicada en el item u otra unidad son otra línea.
        lista = comprar("{\"nombre\": \"Leche\", \"cantidad\": 1, \"unidadId\": %d}".formatted(litros));
        hacer(post("/api/listas-compra/" + lista + "/pasar-a-despensa"), """
                {"items": [{"itemId": %s, "fechaCaducidad": "2027-02-01"}]}
                """.formatted(JsonPath.read(hacer(get("/api/listas-compra/" + lista), null).andReturn().getResponse()
                .getContentAsString(), "$.items[0].id").toString()))
                .andExpect(jsonPath("$.existencias[0].id", not(leche)));
        lista = comprar("{\"nombre\": \"Leche\", \"cantidad\": 1, \"unidadId\": %d}".formatted(litros));
        hacer(post("/api/listas-compra/" + lista + "/pasar-a-despensa"), """
                {"items": [{"itemId": %s, "ubicacionId": %d}]}
                """.formatted(JsonPath.read(hacer(get("/api/listas-compra/" + lista), null).andReturn().getResponse()
                .getContentAsString(), "$.items[0].id").toString(), despensa))
                .andExpect(jsonPath("$.existencias[0].ubicacion.id").value(despensa))
                .andExpect(jsonPath("$.existencias[0].cantidad").value(1));
        lista = comprar("{\"nombre\": \"Leche\", \"cantidad\": 500, \"unidadId\": %d}".formatted(unidad("ml")));
        hacer(post("/api/listas-compra/" + lista + "/pasar-a-despensa"), null)
                .andExpect(jsonPath("$.existencias[0].unidad.codigo").value("ml"));
        hacer(get("/api/existencias"), null).andExpect(jsonPath("$", hasSize(4)));

        // Un envase abierto no absorbe lo nuevo; sin él, se suma al que coincide.
        hacer(put("/api/existencias/" + leche), """
                {"nombreProducto": "Leche", "cantidad": 8, "unidadId": %d, "ubicacionId": %d,
                 "fechaCaducidad": "2027-01-10", "abierto": true}
                """.formatted(litros, nevera));
        lista = comprar("{\"nombre\": \"Leche\", \"cantidad\": 3, \"unidadId\": %d}".formatted(litros));
        hacer(post("/api/listas-compra/" + lista + "/pasar-a-despensa"), """
                {"ubicacionId": %d}
                """.formatted(nevera))
                .andExpect(jsonPath("$.existencias[0].id", not(leche)));
        hacer(get("/api/existencias/" + leche), null).andExpect(jsonPath("$.cantidad").value(8));
        hacer(get("/api/existencias"), null).andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    void siFallaUnItemNoSePasaNinguno() throws Exception {
        Integer lista = nuevaLista("Súper");
        Integer pan = anadir(lista, "{\"nombre\": \"Pan\"}");
        hacer(put("/api/listas-compra/" + lista + "/items/" + pan + "/comprado"), "{\"comprado\": true}");

        hacer(post("/api/listas-compra/" + lista + "/pasar-a-despensa"), """
                {"ubicacionId": 999999}
                """).andExpect(status().isNotFound());
        hacer(get("/api/listas-compra/" + lista), null).andExpect(jsonPath("$.items", hasSize(1)));
        hacer(get("/api/existencias"), null).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void nadieVeNiTocaLasListasDeOtro() throws Exception {
        Integer lista = nuevaLista("Mía");
        Integer item = anadir(lista, "{\"nombre\": \"Café\"}");
        hacer(put("/api/listas-compra/" + lista + "/items/" + item + "/comprado"), "{\"comprado\": true}");

        String otro = registrar();
        hacer(get("/api/listas-compra"), otro, null).andExpect(jsonPath("$", hasSize(0)));
        hacer(get("/api/listas-compra/" + lista), otro, null).andExpect(status().isNotFound());
        hacer(put("/api/listas-compra/" + lista), otro, "{\"nombre\": \"Robada\"}").andExpect(status().isNotFound());
        hacer(post("/api/listas-compra/" + lista + "/items"), otro, "{\"nombre\": \"Té\"}").andExpect(status().isNotFound());
        hacer(put("/api/listas-compra/" + lista + "/items/" + item + "/comprado"), otro, "{\"comprado\": false}")
                .andExpect(status().isNotFound());
        hacer(post("/api/listas-compra/" + lista + "/pasar-a-despensa"), otro, null).andExpect(status().isNotFound());
        hacer(delete("/api/listas-compra/" + lista + "/items/" + item), otro, null).andExpect(status().isNotFound());
        hacer(delete("/api/listas-compra/" + lista), otro, null).andExpect(status().isNotFound());

        // Tampoco puede usar un item de mi lista desde una lista suya, ni pasar lo mío a una ubicación ajena.
        Integer suya = idDe(hacer(post("/api/listas-compra"), otro, "{\"nombre\": \"Suya\"}"));
        hacer(put("/api/listas-compra/" + suya + "/items/" + item), otro, "{\"nombre\": \"Té\"}")
                .andExpect(status().isNotFound());
        String ubicacionesOtro = hacer(get("/api/ubicaciones"), otro, null).andReturn().getResponse().getContentAsString();
        Integer neveraOtro = JsonPath.<List<Integer>>read(ubicacionesOtro, "$[*].id").getFirst();
        hacer(post("/api/listas-compra/" + lista + "/pasar-a-despensa"), "{\"ubicacionId\": %d}".formatted(neveraOtro))
                .andExpect(status().isNotFound());

        hacer(get("/api/listas-compra/" + lista), null)
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].nombre").value("Café"));
        hacer(get("/api/listas-compra"), null, null).andExpect(status().isUnauthorized());
    }

    @Test
    void validaLosDatos() throws Exception {
        hacer(post("/api/listas-compra"), "{\"nombre\": \"  \"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errores.nombre", notNullValue()));
        Integer lista = nuevaLista("Pruebas");
        hacer(post("/api/listas-compra/" + lista + "/items"), "{\"cantidad\": 1}").andExpect(status().isBadRequest());
        hacer(post("/api/listas-compra/" + lista + "/items"), "{\"nombre\": \"Pan\", \"cantidad\": 0}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errores.cantidad", notNullValue()));
        hacer(post("/api/listas-compra/" + lista + "/items"), "{\"productoId\": 999999}").andExpect(status().isNotFound());
        hacer(post("/api/listas-compra/" + lista + "/items"), "{\"nombre\": \"Pan\", \"unidadId\": 999999}")
                .andExpect(status().isNotFound());
        Integer item = anadir(lista, "{\"nombre\": \"Pan\"}");
        hacer(put("/api/listas-compra/" + lista + "/items/" + item + "/comprado"), "{}").andExpect(status().isBadRequest());
        hacer(post("/api/listas-compra/999999/items"), "{\"nombre\": \"Pan\"}").andExpect(status().isNotFound());
    }
}

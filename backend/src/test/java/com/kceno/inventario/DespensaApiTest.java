package com.kceno.inventario;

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

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class DespensaApiTest {

    @Autowired
    MockMvc mvc;

    String token;

    @BeforeEach
    void registrarUsuario() throws Exception {
        token = registrar();
    }

    private String registrar() throws Exception {
        String body = """
                {"email": "despensa-%s@kceno.test", "password": "contraseña-segura", "nombre": "Antonio"}
                """.formatted(UUID.randomUUID());
        String respuesta = mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    private ResultActions hacer(MockHttpServletRequestBuilder peticion, String token, String json) throws Exception {
        peticion.header("Authorization", "Bearer " + token);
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

    @Test
    void unUsuarioNuevoTieneDespensaNeveraYCongelador() throws Exception {
        hacer(get("/api/ubicaciones"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].tipo", contains("DESPENSA", "NEVERA", "CONGELADOR")));
    }

    @Test
    void crudCompletoDeUnaExistencia() throws Exception {
        Integer nevera = ubicacion("NEVERA");
        Integer despensa = ubicacion("DESPENSA");
        Integer litros = unidad("l");

        Integer id = idDe(hacer(post("/api/existencias"), """
                {"nombreProducto": "Leche entera", "cantidad": 2, "unidadId": %d, "ubicacionId": %d,
                 "fechaCaducidad": "2027-01-10", "notas": "  semidesnatada no  "}
                """.formatted(litros, nevera))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.producto.nombre").value("Leche entera"))
                .andExpect(jsonPath("$.producto.propio").value(true))
                .andExpect(jsonPath("$.cantidad").value(2))
                .andExpect(jsonPath("$.unidad.codigo").value("l"))
                .andExpect(jsonPath("$.ubicacion.tipo").value("NEVERA"))
                .andExpect(jsonPath("$.fechaCaducidad").value("2027-01-10"))
                .andExpect(jsonPath("$.abierto").value(false))
                .andExpect(jsonPath("$.notas").value("semidesnatada no")));

        hacer(get("/api/existencias/" + id), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.producto.nombre").value("Leche entera"));

        hacer(put("/api/existencias/" + id), """
                {"nombreProducto": "leche ENTERA", "cantidad": 1.5, "ubicacionId": %d, "abierto": true}
                """.formatted(despensa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.cantidad").value(1.5))
                // Reutiliza el producto ya creado y su unidad por defecto.
                .andExpect(jsonPath("$.producto.nombre").value("Leche entera"))
                .andExpect(jsonPath("$.unidad.codigo").value("l"))
                .andExpect(jsonPath("$.ubicacion.tipo").value("DESPENSA"))
                .andExpect(jsonPath("$.fechaCaducidad").value(nullValue()))
                .andExpect(jsonPath("$.abierto").value(true));

        hacer(get("/api/productos").param("q", "leche"), null)
                .andExpect(jsonPath("$[?(@.propio == true)].nombre", contains("Leche entera")));

        hacer(delete("/api/existencias/" + id), null).andExpect(status().isNoContent());
        hacer(get("/api/existencias/" + id), null).andExpect(status().isNotFound());
    }

    @Test
    void listadoOrdenadoPorCaducidadYConFiltros() throws Exception {
        Integer nevera = ubicacion("NEVERA");
        Integer despensa = ubicacion("DESPENSA");
        Integer unidades = unidad("ud");

        String plantilla = """
                {"nombreProducto": "%s", "cantidad": 1, "unidadId": %d, "ubicacionId": %d %s}
                """;
        hacer(post("/api/existencias"), plantilla.formatted("Arroz", unidades, despensa, "")).andExpect(status().isCreated());
        hacer(post("/api/existencias"), plantilla.formatted("Yogur", unidades, nevera, ", \"fechaCaducidad\": \"2027-01-05\""))
                .andExpect(status().isCreated());
        hacer(post("/api/existencias"), plantilla.formatted("Huevos", unidades, nevera, ", \"fechaCaducidad\": \"2027-01-02\""))
                .andExpect(status().isCreated());

        hacer(get("/api/existencias"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].producto.nombre", contains("Huevos", "Yogur", "Arroz")));
        hacer(get("/api/existencias").param("tipoUbicacion", "NEVERA"), null)
                .andExpect(jsonPath("$[*].producto.nombre", contains("Huevos", "Yogur")));
        hacer(get("/api/existencias").param("ubicacionId", despensa.toString()), null)
                .andExpect(jsonPath("$[*].producto.nombre", contains("Arroz")));
        hacer(get("/api/existencias").param("caducaAntesDe", "2027-01-03"), null)
                .andExpect(jsonPath("$[*].producto.nombre", contains("Huevos")));
        hacer(get("/api/existencias").param("q", "yog"), null)
                .andExpect(jsonPath("$[*].producto.nombre", contains("Yogur")));
    }

    @Test
    void nadieVeNiTocaLaDespensaDeOtro() throws Exception {
        Integer id = idDe(hacer(post("/api/existencias"), """
                {"nombreProducto": "Queso", "cantidad": 250, "unidadId": %d}
                """.formatted(unidad("g"))).andExpect(status().isCreated()));
        Integer miNevera = ubicacion("NEVERA");

        String otro = registrar();
        hacer(get("/api/existencias"), otro, null).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        hacer(get("/api/existencias/" + id), otro, null).andExpect(status().isNotFound());
        hacer(put("/api/existencias/" + id), otro, """
                {"nombreProducto": "Queso", "cantidad": 0, "unidadId": 1}
                """).andExpect(status().isNotFound());
        hacer(delete("/api/existencias/" + id), otro, null).andExpect(status().isNotFound());
        // Tampoco puede guardar en una ubicación ajena.
        hacer(post("/api/existencias"), otro, """
                {"nombreProducto": "Pan", "cantidad": 1, "unidadId": 1, "ubicacionId": %d}
                """.formatted(miNevera)).andExpect(status().isNotFound());

        hacer(get("/api/existencias/" + id), null).andExpect(status().isOk());
        hacer(get("/api/existencias"), null, null).andExpect(status().isUnauthorized());
    }

    @Test
    void validaLosDatos() throws Exception {
        hacer(post("/api/existencias"), """
                {"nombreProducto": "Pan", "cantidad": -1, "unidadId": 1}
                """).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errores.cantidad", notNullValue()));
        hacer(post("/api/existencias"), """
                {"cantidad": 1, "unidadId": 1}
                """).andExpect(status().isBadRequest());
        hacer(post("/api/existencias"), """
                {"nombreProducto": "Algo sin unidad", "cantidad": 1}
                """).andExpect(status().isBadRequest());
        hacer(post("/api/existencias"), """
                {"productoId": 999999, "cantidad": 1, "unidadId": 1}
                """).andExpect(status().isNotFound());
    }

    @Test
    void gestionDeUbicaciones() throws Exception {
        Integer id = idDe(hacer(post("/api/ubicaciones"), """
                {"nombre": "Armario de la cocina", "tipo": "DESPENSA"}
                """).andExpect(status().isCreated()));
        hacer(post("/api/ubicaciones"), """
                {"nombre": "armario de la cocina", "tipo": "OTRO"}
                """).andExpect(status().isConflict());
        hacer(put("/api/ubicaciones/" + id), """
                {"nombre": "Alacena", "tipo": "DESPENSA"}
                """).andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Alacena"));

        Integer existencia = idDe(hacer(post("/api/existencias"), """
                {"nombreProducto": "Lentejas", "cantidad": 1, "unidadId": %d, "ubicacionId": %d}
                """.formatted(unidad("kg"), id)));
        hacer(delete("/api/ubicaciones/" + id), null).andExpect(status().isNoContent());
        hacer(get("/api/existencias/" + existencia), null)
                .andExpect(status().isOk()).andExpect(jsonPath("$.ubicacion").value(nullValue()));
    }

    @Test
    void catalogos() throws Exception {
        hacer(get("/api/unidades"), null).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(6)));
        hacer(get("/api/categorias"), null).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(15)));
    }
}
